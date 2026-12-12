package com.sumeshnandha.pdfstudio.data.desktop

import com.sumeshnandha.pdfstudio.domain.model.ExportFormat
import com.sumeshnandha.pdfstudio.domain.model.HeaderFooterOptions
import com.sumeshnandha.pdfstudio.domain.model.ImagePageSize
import com.sumeshnandha.pdfstudio.domain.model.PdfPermissionOptions
import com.sumeshnandha.pdfstudio.domain.model.PlatformRect
import kotlinx.coroutines.runBlocking
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.font.PDType1Font
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

class WaveABToolsTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val manipulator = DesktopPdfManipulator()
    private val exporter = DesktopPdfExporter()
    private val batchRunner = DesktopBatchRunner(manipulator, DesktopCompressionAndCompare(), exporter)

    private fun createSamplePdf(name: String, pageCount: Int = 3): File {
        val file = File(tempFolder.root, name)
        PDDocument().use { doc ->
            doc.documentInformation.author = "TestAuthor"
            repeat(pageCount) { idx ->
                val page = PDPage()
                doc.addPage(page)
                PDPageContentStream(doc, page).use { cs ->
                    cs.beginText()
                    cs.setFont(PDType1Font.HELVETICA, 12f)
                    cs.newLineAtOffset(72f, 700f)
                    cs.showText("Sample Line Page ${idx + 1}")
                    cs.endText()
                }
            }
            doc.save(file)
        }
        return file
    }

    @Test
    fun granularPermissionsSanitizeFlattenSplitNormalizeHeadersWork() = runBlocking {
        val src = createSamplePdf("src.pdf", pageCount = 3)

        // Split by page count
        val splitDir = File(tempFolder.root, "split_out")
        val splitCount = manipulator.splitByPageCount(src, splitDir, pagesPerSplit = 2).getOrThrow()
        assertEquals(2, splitCount)

        // Headers & Footers
        val hfOut = File(tempFolder.root, "hf.pdf")
        manipulator.addHeadersAndFooters(src, hfOut, HeaderFooterOptions(headerCenter = "HDR", footerRight = "{page}/{total}")).getOrThrow()
        assertTrue(hfOut.exists())

        // Normalize to A4
        val normOut = File(tempFolder.root, "norm.pdf")
        manipulator.normalizePageSizes(hfOut, normOut, ImagePageSize.A4).getOrThrow()
        PDDocument.load(normOut).use { assertEquals(3, it.numberOfPages) }

        // Add field then flatten
        val formOut = File(tempFolder.root, "form.pdf")
        manipulator.addTextFormField(src, formOut, 0, "f1", PlatformRect(0.1f, 0.1f, 0.4f, 0.2f)).getOrThrow()
        val flatOut = File(tempFolder.root, "flat.pdf")
        manipulator.flattenExistingPdf(formOut, flatOut).getOrThrow()
        PDDocument.load(flatOut).use { doc ->
            assertEquals(0, doc.getPage(0).annotations.size)
        }

        // Full Sanitize
        val sanOut = File(tempFolder.root, "sanitized.pdf")
        manipulator.sanitizeDocument(formOut, sanOut).getOrThrow()
        PDDocument.load(sanOut).use { doc ->
            assertTrue(doc.documentInformation.author.isNullOrEmpty())
            assertEquals(0, doc.getPage(0).annotations.size)
        }

        // Granular Permissions
        val encOut = File(tempFolder.root, "perm.pdf")
        manipulator.protectPdf(src, encOut, "pw", "pw", PdfPermissionOptions(allowPrint = true, allowCopy = false, allowModify = false)).getOrThrow()
        PDDocument.load(encOut, "pw").use { assertTrue(it.isEncrypted) }
    }

    @Test
    fun htmlXmlExportsSignatureVaultAndBatchBatesWork() = runBlocking {
        val src = createSamplePdf("export_src.pdf", pageCount = 2)
        val html = File(tempFolder.root, "out.html")
        val xml = File(tempFolder.root, "out.xml")

        exporter.export(src, html, ExportFormat.HTML).getOrThrow()
        assertTrue(html.readText().contains("<!DOCTYPE html>"))

        exporter.export(src, xml, ExportFormat.XML).getOrThrow()
        assertTrue(xml.readText().contains("<document"))

        // Signature Vault white-bg removal
        val rawSig = File(tempFolder.root, "raw_sig.png")
        val bi = BufferedImage(40, 20, BufferedImage.TYPE_INT_RGB).apply {
            val g = createGraphics()
            g.color = Color.WHITE
            g.fillRect(0, 0, 40, 20)
            g.color = Color.BLACK
            g.drawLine(5, 10, 35, 10)
            g.dispose()
        }
        ImageIO.write(bi, "png", rawSig)

        val vault = DesktopSignatureVault(DesktopIndexedCache(baseDir = File(tempFolder.root, "appdata")))
        val saved = vault.importSignatureImage(rawSig, "MySig").getOrThrow()
        val processedImg = ImageIO.read(File(saved.imagePath))
        assertEquals(0, (processedImg.getRGB(0, 0) ushr 24) and 0xFF) // corner white became transparent
        assertEquals(1, vault.listSignatures().size)
        assertTrue(vault.deleteSignature(saved.imagePath))
        assertFalse(File(saved.imagePath).exists())

        // Batch Bates
        val bIn = File(tempFolder.root, "b_in").apply { mkdirs() }
        val bOut = File(tempFolder.root, "b_out")
        src.copyTo(File(bIn, "one.pdf"))
        src.copyTo(File(bIn, "two.pdf"))
        val res = batchRunner.runBatchBates(bIn, bOut, "LEG-")
        assertEquals(2, res.succeeded)
    }
}
