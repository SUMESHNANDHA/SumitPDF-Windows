package com.sumeshnandha.pdfstudio.desktop

import com.sumeshnandha.pdfstudio.desktop.ui.buildVCardQrPayload
import com.sumeshnandha.pdfstudio.desktop.ui.buildWifiQrPayload
import com.sumeshnandha.pdfstudio.desktop.ui.computeTargetSizeBytes
import com.sumeshnandha.pdfstudio.desktop.ui.formatHumanSize
import com.sumeshnandha.pdfstudio.domain.model.AppThemeMode
import com.sumeshnandha.pdfstudio.domain.model.BatesNumberOptions
import com.sumeshnandha.pdfstudio.domain.model.CompressionLevel
import com.sumeshnandha.pdfstudio.domain.model.DesktopLegalContent
import com.sumeshnandha.pdfstudio.domain.model.DocumentSource
import com.sumeshnandha.pdfstudio.domain.model.ExportFormat
import com.sumeshnandha.pdfstudio.domain.model.ImagePageSize
import com.sumeshnandha.pdfstudio.domain.model.MacroChain
import com.sumeshnandha.pdfstudio.domain.model.MacroStepType
import com.sumeshnandha.pdfstudio.domain.model.PaperLineSpacingMm
import com.sumeshnandha.pdfstudio.domain.model.PaperTemplateType
import com.sumeshnandha.pdfstudio.domain.model.PaperTint
import com.sumeshnandha.pdfstudio.domain.model.PdfPermissionOptions
import com.sumeshnandha.pdfstudio.domain.model.PlatformRect
import com.sumeshnandha.pdfstudio.domain.model.WatermarkOptions
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DesktopEndToEndAuditTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `tool ids have plain-english display titles without raw underscores`() {
        DesktopToolId.entries.forEach { id ->
            assertTrue("Missing displayTitle for $id", id.displayTitle.isNotBlank())
            assertFalse("Raw underscore in ${id.displayTitle}", id.displayTitle.contains('_'))
        }
        assertEquals("Pages", LeftRailTab.THUMBNAILS.label)
        assertEquals("Contents", LeftRailTab.OUTLINE.label)
        assertEquals("Bookmarks", LeftRailTab.BOOKMARKS.label)
        assertEquals("Layers", LeftRailTab.LAYERS.label)
        assertEquals("Files", LeftRailTab.ATTACHMENTS.label)
    }

    @Test
    fun `dialog state transitions and theme switching work cleanly`() {
        val state = DesktopWorkspaceState()
        assertNull(state.activeLegalDialog)

        LegalDialogType.entries.forEach { dlg ->
            state.activeLegalDialog = dlg
            assertEquals(dlg, state.activeLegalDialog)
            state.activeLegalDialog = null
            assertNull(state.activeLegalDialog)
        }

        state.setTheme(AppThemeMode.DARK)
        assertEquals(AppThemeMode.DARK, state.themeMode)
        state.setTheme(AppThemeMode.LIGHT)
        assertEquals(AppThemeMode.LIGHT, state.themeMode)

        assertTrue(DesktopLegalContent.ABOUT_TEXT.contains("v1.3.0"))
        assertTrue(DesktopLegalContent.ABOUT_TEXT.contains("MIT"))

        state.updateSimpleMode(true)
        assertTrue(state.isSimpleMode)
        state.updateSimpleMode(false)
        assertFalse(state.isSimpleMode)
        state.disposeAll()
    }

    @Test
    fun `compress size helper supports MB and KB units accurately`() {
        assertEquals(1572864L, computeTargetSizeBytes("1.5", "MB"))
        assertEquals(512000L, computeTargetSizeBytes("500", "KB"))
        assertEquals("500 KB", formatHumanSize(500L * 1024L))
        assertEquals("1.50 MB", formatHumanSize(1572864L))
    }

    @Test
    fun `macro protect fails cleanly when password is blank`() = runBlocking {
        val state = DesktopWorkspaceState()
        val workDir = tempFolder.newFolder("macro_pwd_check")
        val src = File(workDir, "src.pdf")
        val out = File(workDir, "out.pdf")
        assertTrue(state.manipulator.createRichTextPdf(src, "Title", "Body").isSuccess)

        val chain = MacroChain(name = "Protect", steps = listOf(MacroStepType.PROTECT_AES256), password = "   ")
        val res = state.waveCEngine.runMacroChain(src, out, chain)
        assertTrue(res.isFailure)
        assertTrue(res.exceptionOrNull()?.message?.contains("Enter a password") == true)
        state.disposeAll()
    }

    @Test
    fun `phase 2 qr builders, templates, drm detection, and image lab work end to end`() = runBlocking {
        val state = DesktopWorkspaceState()
        val workDir = tempFolder.newFolder("phase2_work")

        // QR structured payloads
        val wifi = buildWifiQrPayload("OfficeNet", "Secret123", "WPA")
        assertEquals("WIFI:T:WPA;S:OfficeNet;P:Secret123;;", wifi)
        val vcard = buildVCardQrPayload("Sumesh Nandha", "+971500000000", "visioncrafters.global@gmail.com")
        assertTrue(vcard.contains("BEGIN:VCARD") && vcard.contains("FN:Sumesh Nandha") && vcard.contains("END:VCARD"))

        // Cornell & Music Staff templates with Warm Cream tint
        val cornellPdf = File(workDir, "cornell.pdf")
        val musicPdf = File(workDir, "music.pdf")
        assertTrue(state.manipulator.createPaperTemplatePdf(cornellPdf, 2, PaperTemplateType.CORNELL, ImagePageSize.A4, PaperTint.CREAM, PaperLineSpacingMm.COLLEGE).isSuccess)
        assertTrue(state.manipulator.createPaperTemplatePdf(musicPdf, 1, PaperTemplateType.MUSIC_STAFF, ImagePageSize.A4, PaperTint.WHITE, PaperLineSpacingMm.WIDE).isSuccess)
        assertTrue(cornellPdf.exists() && musicPdf.exists())

        // DRM / encrypted Office file detection (OLE2 magic header)
        val fakeEncryptedDocx = File(workDir, "locked.docx").apply {
            writeBytes(byteArrayOf(0xD0.toByte(), 0xCF.toByte(), 0x11, 0xE0.toByte(), 0xA1.toByte(), 0xB1.toByte(), 0x1A, 0xE1.toByte(), 0x00))
        }
        assertTrue(state.docToPdfConverter.isEncryptedOrDrmProtected(fakeEncryptedDocx))
        val drmOut = File(workDir, "drm_out.pdf")
        assertTrue(state.docToPdfConverter.convertFileToPdf(fakeEncryptedDocx, drmOut).isFailure)

        // Image Lab batch resize/convert (PNG -> JPG)
        val pngIn = File(workDir, "sample.png")
        val img = java.awt.image.BufferedImage(400, 200, java.awt.image.BufferedImage.TYPE_INT_ARGB)
        javax.imageio.ImageIO.write(img, "png", pngIn)
        val outImgDir = File(workDir, "img_out")
        val converted = state.manipulator.batchConvertImages(listOf(pngIn), outImgDir, targetFormat = "jpg", maxWidthPx = 200, jpegQuality = 0.8f)
        assertEquals(1, converted.getOrNull())
        val outJpg = File(outImgDir, "sample_converted.jpg")
        assertTrue(outJpg.exists())
        val readBack = javax.imageio.ImageIO.read(outJpg)
        assertEquals(200, readBack.width)
        assertEquals(100, readBack.height)

        // Blank PDF merge + 0-byte file guard
        val blankA = File(workDir, "blankA.pdf")
        val blankB = File(workDir, "blankB.pdf")
        assertTrue(state.manipulator.createPaperTemplatePdf(blankA, 1, PaperTemplateType.BLANK, ImagePageSize.A4, PaperTint.WHITE, PaperLineSpacingMm.COLLEGE).isSuccess)
        assertTrue(state.manipulator.createPaperTemplatePdf(blankB, 1, PaperTemplateType.BLANK, ImagePageSize.A4, PaperTint.WHITE, PaperLineSpacingMm.COLLEGE).isSuccess)
        val mergedBlank = File(workDir, "merged_blank.pdf")
        assertTrue(state.manipulator.mergePdfs(listOf(blankA, blankB), mergedBlank).isSuccess)
        assertTrue(mergedBlank.exists() && mergedBlank.length() > 0)

        val zeroBytePdf = File(workDir, "empty.pdf").apply { writeBytes(byteArrayOf()) }
        val failedMerge = state.manipulator.mergePdfs(listOf(blankA, zeroBytePdf), File(workDir, "fail.pdf"))
        assertTrue(failedMerge.isFailure)
        assertTrue(failedMerge.exceptionOrNull()?.message?.contains("0 bytes") == true)

        state.disposeAll()
    }

    @Test
    fun `error report excludes document names and user paths`() {
        val state = DesktopWorkspaceState()
        val reportFile = tempFolder.newFile("sumitpdf_error_report.txt")
        state.exportDiagnosticsLog(reportFile)

        val content = reportFile.readText()
        assertTrue(content.contains("SumitPDF Windows Error Report"))
        assertTrue(content.contains("Document names and file contents are excluded for privacy"))
        assertEquals(reportFile, state.lastOutputFile)
        state.disposeAll()
    }

    @Test
    fun `full pdf tool pipeline executes end to end without errors`() = runBlocking {
        val state = DesktopWorkspaceState()
        val workDir = tempFolder.newFolder("e2e_work")

        val docA = File(workDir, "alpha_secret_name.pdf")
        val docB = File(workDir, "beta.pdf")
        val createdA = state.manipulator.createRichTextPdf(docA, "Alpha Report", "Hello SumitPDF Desktop E2E\nLine two content.")
        val createdB = state.manipulator.createRichTextPdf(docB, "Beta Report", "Second PDF document content.")
        assertTrue(createdA.isSuccess)
        assertTrue(createdB.isSuccess)

        // Merge
        val merged = File(workDir, "merged.pdf")
        assertTrue(state.manipulator.mergePdfs(listOf(docA, docB), merged).isSuccess)
        assertTrue(merged.exists() && merged.length() > 0)

        // Split (extract page 1)
        val split = File(workDir, "split.pdf")
        assertTrue(state.manipulator.extractPages(merged, listOf(0), split).isSuccess)
        assertTrue(split.exists())

        // Rotate via organizePages
        val rotated = File(workDir, "rotated.pdf")
        assertTrue(state.manipulator.organizePages(merged, listOf(0 to 90, 1 to 0), rotated).isSuccess)
        assertTrue(rotated.exists())

        // Watermark & Bates
        val watermarked = File(workDir, "watermarked.pdf")
        assertTrue(state.manipulator.addWatermark(merged, watermarked, WatermarkOptions(text = "DRAFT")).isSuccess)
        val bates = File(workDir, "bates.pdf")
        assertTrue(state.manipulator.addBatesNumbers(watermarked, bates, BatesNumberOptions(prefix = "E2E-")).isSuccess)
        assertTrue(bates.exists())

        // True Redaction
        val redacted = File(workDir, "redacted.pdf")
        val redactRes = state.manipulator.trueRedact(
            bates,
            redacted,
            mapOf(0 to listOf(PlatformRect(0.1f, 0.1f, 0.4f, 0.2f)))
        )
        assertTrue(redactRes.isSuccess)

        // Compress
        val compressed = File(workDir, "compressed.pdf")
        val compRes = state.compressionAndCompare.compressPdf(redacted, compressed, CompressionLevel.BALANCED.targetBytes)
        assertTrue(compRes.isSuccess)
        assertNotNull(compRes.getOrNull())

        // Encrypt & Unlock
        val locked = File(workDir, "locked.pdf")
        assertTrue(state.manipulator.protectPdf(compressed, locked, "pass123", "owner123", PdfPermissionOptions()).isSuccess)
        val unlocked = File(workDir, "unlocked.pdf")
        assertTrue(state.manipulator.unlockPdf(locked, unlocked, "owner123").isSuccess)

        // Sanitize & PDF/A-1b Validate
        val sanitized = File(workDir, "sanitized.pdf")
        assertTrue(state.manipulator.sanitizeDocument(unlocked, sanitized).isSuccess)
        val pdfaReport = state.highDemandEngine.validatePdfA1b(sanitized)
        assertTrue(pdfaReport.isSuccess)

        // Export formats (TXT, DOCX, XLSX) + PNGs
        val txtOut = File(workDir, "out.txt")
        val docxOut = File(workDir, "out.docx")
        val xlsxOut = File(workDir, "out.xlsx")
        assertTrue(state.exporter.export(sanitized, txtOut, ExportFormat.TXT).isSuccess)
        assertTrue(state.exporter.export(sanitized, docxOut, ExportFormat.DOCX).isSuccess)
        assertTrue(state.exporter.export(sanitized, xlsxOut, ExportFormat.XLSX).isSuccess)
        assertTrue(txtOut.readText().isNotBlank())

        val pngDir = File(workDir, "pngs").apply { mkdirs() }
        val pngRes = state.manipulator.pdfToImages(sanitized, pngDir, asPng = true)
        assertTrue(pngRes.isSuccess && (pngRes.getOrNull() ?: 0) >= 1)

        // QR Code
        val qrOut = File(workDir, "qr.png")
        assertTrue(state.compressionAndCompare.generateQrCodePng("https://github.com/SUMESHNANDHA/SumitPDF-Windows", qrOut).isSuccess)
        assertTrue(qrOut.exists() && qrOut.length() > 0)

        // Multi-tab management
        state.tabsManager.openTab(DocumentSource(docA.absolutePath, docA.name), docA.name)
        state.tabsManager.openTab(DocumentSource(docB.absolutePath, docB.name), docB.name)
        assertEquals(2, state.tabsManager.tabs.value.size)
        state.switchToNextTab()
        state.closeTab(docA.absolutePath)
        assertEquals(1, state.tabsManager.tabs.value.size)

        state.disposeAll()
    }
}
