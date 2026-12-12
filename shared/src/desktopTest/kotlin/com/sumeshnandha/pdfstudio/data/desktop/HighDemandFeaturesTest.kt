package com.sumeshnandha.pdfstudio.data.desktop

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
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class HighDemandFeaturesTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val docConverter = DesktopDocToPdfConverter()
    private val highDemand = DesktopHighDemandEngine()
    private val manipulator = DesktopPdfManipulator()

    private fun createSamplePdf(name: String, pageCount: Int = 1): File {
        val file = File(tempFolder.root, name)
        PDDocument().use { doc ->
            repeat(pageCount) { idx ->
                val page = PDPage()
                doc.addPage(page)
                PDPageContentStream(doc, page).use { cs ->
                    cs.beginText()
                    cs.setFont(PDType1Font.HELVETICA, 12f)
                    cs.newLineAtOffset(72f, 700f)
                    cs.showText("High Demand Page ${idx + 1}")
                    cs.endText()
                }
            }
            doc.save(file)
        }
        return file
    }

    @Test
    fun officeAndHtmlToPdfConversionWorks() = runBlocking {
        val html = File(tempFolder.root, "page.html").apply {
            writeText("<html><body><h1>Hello World</h1><p>Offline HTML conversion</p></body></html>")
        }
        val htmlPdf = File(tempFolder.root, "html.pdf")
        assertEquals(1, docConverter.convertFileToPdf(html, htmlPdf).getOrThrow())
        assertTrue(htmlPdf.exists())

        val docx = File(tempFolder.root, "sample.docx")
        ZipOutputStream(docx.outputStream()).use { zos ->
            zos.putNextEntry(ZipEntry("word/document.xml"))
            zos.write("""<?xml version="1.0"?><w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body><w:p><w:r><w:t>Hello DOCX</w:t></w:r></w:p></w:body></w:document>""".toByteArray(StandardCharsets.UTF_8))
            zos.closeEntry()
        }
        val docxPdf = File(tempFolder.root, "docx.pdf")
        assertEquals(1, docConverter.convertFileToPdf(docx, docxPdf).getOrThrow())
        assertTrue(docxPdf.exists())
    }

    @Test
    fun radioListboxSigFieldsXfdfPurgePdfAAndInsertPagesWork() = runBlocking {
        val base = createSamplePdf("base.pdf", pageCount = 1)
        val ext = createSamplePdf("ext.pdf", pageCount = 2)

        // Insert external PDF pages
        val merged = File(tempFolder.root, "inserted.pdf")
        val totalPages = highDemand.insertExternalPdfPages(base, ext, 1, merged).getOrThrow()
        assertEquals(3, totalPages)

        // Radio + ListBox + Signature + Text field + XFDF roundtrip
        val f1 = File(tempFolder.root, "f1.pdf")
        manipulator.addTextFormField(base, f1, 0, "full_name", PlatformRect(0.1f, 0.1f, 0.4f, 0.15f)).getOrThrow()
        val f2 = File(tempFolder.root, "f2.pdf")
        highDemand.addRadioGroupField(f1, f2, 0, "agree", listOf("Yes", "No"), PlatformRect(0.1f, 0.2f, 0.14f, 0.24f)).getOrThrow()
        val f3 = File(tempFolder.root, "f3.pdf")
        highDemand.addListBoxField(f2, f3, 0, "dept", listOf("Eng", "Ops"), PlatformRect(0.1f, 0.3f, 0.3f, 0.42f)).getOrThrow()
        val f4 = File(tempFolder.root, "f4.pdf")
        highDemand.addSignatureFormField(f3, f4, 0, "sig_box", PlatformRect(0.1f, 0.5f, 0.4f, 0.6f)).getOrThrow()

        val xfdf = File(tempFolder.root, "data.xfdf")
        assertEquals(4, highDemand.exportFormDataXfdf(f4, xfdf).getOrThrow())
        assertTrue(xfdf.readText().contains("full_name"))

        // Import XFDF
        val customXfdf = File(tempFolder.root, "in.xfdf").apply {
            writeText("""<?xml version="1.0"?><xfdf><fields><field name="full_name"><value>Alice</value></field></fields></xfdf>""")
        }
        val filled = File(tempFolder.root, "filled_xfdf.pdf")
        assertEquals(1, highDemand.importFormDataXfdf(f1, customXfdf, filled).getOrThrow())
        val inspected = manipulator.inspectAcroFormFields(filled).getOrThrow()
        assertEquals("Alice", inspected.first().value)

        // Purge unused objects
        val purged = File(tempFolder.root, "purged.pdf")
        highDemand.optimizePurgeUnusedObjects(merged, purged).getOrThrow()
        assertTrue(purged.exists())

        // PDF/A validation
        val reportBefore = highDemand.validatePdfA1b(base).getOrThrow()
        assertFalse(reportBefore.isCompliant)
        val pdfA = File(tempFolder.root, "archival.pdf")
        manipulator.pdfToPdfA(base, pdfA).getOrThrow()
        val reportAfter = highDemand.validatePdfA1b(pdfA).getOrThrow()
        assertTrue(reportAfter.checksPassed.any { it.contains("OutputIntent") })
    }
}
