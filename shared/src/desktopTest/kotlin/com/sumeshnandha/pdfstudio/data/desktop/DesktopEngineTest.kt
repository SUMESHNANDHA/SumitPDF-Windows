package com.sumeshnandha.pdfstudio.data.desktop

import com.sumeshnandha.pdfstudio.domain.model.DocumentSource
import com.sumeshnandha.pdfstudio.ui.viewer.OpenTabsManager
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

class DesktopEngineTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun openTabsManager_cyclesAndClosesTabs() {
        val manager = OpenTabsManager()
        manager.openTab(DocumentSource("C:/a.pdf", "a.pdf"))
        manager.openTab(DocumentSource("C:/b.pdf", "b.pdf"))
        assertEquals(2, manager.tabs.value.size)
        assertEquals("C:/b.pdf", manager.activeUri.value)

        manager.switchToNextTab()
        assertEquals("C:/a.pdf", manager.activeUri.value)

        manager.closeTab("C:/a.pdf")
        assertEquals(1, manager.tabs.value.size)
        assertEquals("C:/b.pdf", manager.activeUri.value)
    }

    @Test
    fun pdfBoxDesktopSession_opensRendersSearchesAndDeletesPage() = runBlocking {
        val pdfFile = File(tempFolder.root, "sample.pdf")
        PDDocument().use { doc ->
            repeat(2) { idx ->
                val page = PDPage()
                doc.addPage(page)
                PDPageContentStream(doc, page).use { cs ->
                    cs.beginText()
                    cs.setFont(PDType1Font.HELVETICA_BOLD, 14f)
                    cs.newLineAtOffset(72f, 700f)
                    cs.showText("SumitPDF Page ${idx + 1} Keyword${idx + 1}")
                    cs.endText()
                }
            }
            doc.save(pdfFile)
        }

        val cache = DesktopIndexedCache(baseDir = File(tempFolder.root, "appdata"))
        val session = PdfBoxDesktopSession(cache)
        try {
            val openRes = session.open(DocumentSource(pdfFile.absolutePath)).getOrThrow()
            assertEquals(2, openRes.pageCount)
            assertTrue(openRes.documentHash.length == 64)

            val pageBmp = session.renderPage(0, dpi = 96f).getOrThrow()
            assertTrue(pageBmp.width > 0 && pageBmp.height > 0)

            val thumbBmp = session.renderThumbnail(1, targetWidthPx = 120).getOrThrow()
            assertTrue(thumbBmp.width in 100..140)

            val matches = session.search("Keyword2").getOrThrow()
            assertEquals(1, matches.size)
            assertEquals(1, matches.first().pageIndex)

            val outFile = File(tempFolder.root, "trimmed.pdf")
            session.deletePage(1, outFile.absolutePath).getOrThrow()
            PDDocument.load(outFile).use { trimmed ->
                assertEquals(1, trimmed.numberOfPages)
            }
        } finally {
            session.close()
        }
    }
}
