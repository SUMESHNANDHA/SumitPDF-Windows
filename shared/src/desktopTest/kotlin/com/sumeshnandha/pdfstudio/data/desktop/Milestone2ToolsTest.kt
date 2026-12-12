package com.sumeshnandha.pdfstudio.data.desktop

import com.sumeshnandha.pdfstudio.domain.model.BatesNumberOptions
import com.sumeshnandha.pdfstudio.domain.model.ExportFormat
import com.sumeshnandha.pdfstudio.domain.model.PageNumberOptions
import com.sumeshnandha.pdfstudio.domain.model.PlatformRect
import com.sumeshnandha.pdfstudio.domain.model.WatermarkOptions
import kotlinx.coroutines.runBlocking
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.font.PDType1Font
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile

class Milestone2ToolsTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val manipulator = DesktopPdfManipulator()
    private val compression = DesktopCompressionAndCompare()
    private val exporter = DesktopPdfExporter()
    private val batchRunner = DesktopBatchRunner(manipulator, compression, exporter)

    private fun createSamplePdf(name: String, lines: List<String>, pageCount: Int = 1): File {
        val file = File(tempFolder.root, name)
        PDDocument().use { doc ->
            repeat(pageCount) { p ->
                val page = PDPage()
                doc.addPage(page)
                PDPageContentStream(doc, page).use { cs ->
                    cs.setFont(PDType1Font.HELVETICA, 12f)
                    var y = 720f
                    lines.forEach { line ->
                        cs.beginText()
                        cs.newLineAtOffset(72f, y)
                        cs.showText("$line (p${p + 1})")
                        cs.endText()
                        y -= 20f
                    }
                }
            }
            doc.save(file)
        }
        return file
    }

    @Test
    fun mergeSplitWatermarkBatesAndSecurityWorkEndToEnd() = runBlocking {
        val pdfA = createSamplePdf("a.pdf", listOf("Alpha Row1", "Alpha Row2"), pageCount = 1)
        val pdfB = createSamplePdf("b.pdf", listOf("Beta Row1"), pageCount = 2)
        val merged = File(tempFolder.root, "merged.pdf")

        manipulator.mergePdfs(listOf(pdfA, pdfB), merged).getOrThrow()
        PDDocument.load(merged).use { assertEquals(3, it.numberOfPages) }

        val extracted = File(tempFolder.root, "extracted.pdf")
        manipulator.extractPages(merged, listOf(0, 2), extracted).getOrThrow()
        PDDocument.load(extracted).use { assertEquals(2, it.numberOfPages) }

        val watermarked = File(tempFolder.root, "wm.pdf")
        manipulator.addWatermark(extracted, watermarked, WatermarkOptions("DRAFT")).getOrThrow()

        val numbered = File(tempFolder.root, "num.pdf")
        manipulator.addPageNumbers(watermarked, numbered, PageNumberOptions()).getOrThrow()

        val bates = File(tempFolder.root, "bates.pdf")
        manipulator.addBatesNumbers(numbered, bates, BatesNumberOptions(prefix = "EX-")).getOrThrow()

        val locked = File(tempFolder.root, "locked.pdf")
        manipulator.protectPdf(bates, locked, "secret123").getOrThrow()
        PDDocument.load(locked, "secret123").use { assertTrue(it.isEncrypted) }

        val unlocked = File(tempFolder.root, "unlocked.pdf")
        manipulator.unlockPdf(locked, unlocked, "secret123").getOrThrow()
        PDDocument.load(unlocked).use { assertEquals(2, it.numberOfPages) }
    }

    @Test
    fun exportFormatsAndEpubStoredMimetypeAreValid() = runBlocking {
        val pdf = createSamplePdf("table.pdf", listOf("Item   Qty   Price", "Widget   2   10.00"))
        val csv = File(tempFolder.root, "out.csv")
        val xlsx = File(tempFolder.root, "out.xlsx")
        val docx = File(tempFolder.root, "out.docx")
        val epub = File(tempFolder.root, "out.epub")

        exporter.export(pdf, csv, ExportFormat.CSV).getOrThrow()
        assertTrue(csv.readText().contains("Item"))

        exporter.export(pdf, xlsx, ExportFormat.XLSX).getOrThrow()
        assertTrue(xlsx.exists() && xlsx.length() > 0)

        exporter.export(pdf, docx, ExportFormat.DOCX).getOrThrow()
        assertTrue(docx.exists() && docx.length() > 0)

        exporter.export(pdf, epub, ExportFormat.EPUB).getOrThrow()
        ZipFile(epub).use { zip ->
            val firstEntry = zip.entries().nextElement()
            assertEquals("mimetype", firstEntry.name)
            assertEquals(ZipEntry.STORED, firstEntry.method)
        }
    }

    @Test
    fun formDesignerCompressCompareQrAndBatchWork() = runBlocking {
        val pdf1 = createSamplePdf("orig.pdf", listOf("Contract v1"))
        val pdf2 = createSamplePdf("rev.pdf", listOf("Contract v2"))

        val withField = File(tempFolder.root, "form.pdf")
        manipulator.addTextFormField(pdf1, withField, 0, "signer_name", PlatformRect(0.1f, 0.2f, 0.5f, 0.26f)).getOrThrow()
        val fields = manipulator.inspectAcroFormFields(withField).getOrThrow()
        assertEquals(1, fields.size)
        assertEquals("signer_name", fields.first().name)

        val filled = File(tempFolder.root, "filled.pdf")
        manipulator.saveAcroFormValues(withField, filled, mapOf("signer_name" to "Sumesh")).getOrThrow()

        val compressed = File(tempFolder.root, "compressed.pdf")
        val compReport = compression.compressPdf(filled, compressed, targetBytes = 50_000L).getOrThrow()
        assertTrue(compReport.compressedBytes > 0)

        val diff = compression.comparePdfs(pdf1, pdf2).getOrThrow()
        assertEquals(1, diff.pagesCompared)
        assertTrue(diff.textDiffLines.isNotEmpty())

        val qrPng = File(tempFolder.root, "qr.png")
        compression.generateQrCodePng("https://sumitpdf.local", qrPng).getOrThrow()
        assertTrue(qrPng.exists() && qrPng.length() > 0)

        val batchIn = File(tempFolder.root, "batch_in").apply { mkdirs() }
        val batchOut = File(tempFolder.root, "batch_out")
        pdf1.copyTo(File(batchIn, "doc1.pdf"))
        pdf2.copyTo(File(batchIn, "doc2.pdf"))
        val batchRes = batchRunner.runBatchMetadataStrip(batchIn, batchOut)
        assertEquals(2, batchRes.succeeded)
        assertEquals(0, batchRes.failed)
    }
}
