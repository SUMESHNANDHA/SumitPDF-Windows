package com.sumeshnandha.pdfstudio.data.desktop

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.sourceforge.tess4j.ITessAPI
import net.sourceforge.tess4j.Tesseract
import org.apache.pdfbox.io.MemoryUsageSetting
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.font.PDFont
import org.apache.pdfbox.pdmodel.font.PDType0Font
import org.apache.pdfbox.pdmodel.font.PDType1Font
import org.apache.pdfbox.pdmodel.graphics.image.JPEGFactory
import org.apache.pdfbox.pdmodel.graphics.state.RenderingMode
import org.apache.pdfbox.rendering.ImageType
import org.apache.pdfbox.rendering.PDFRenderer
import java.io.File
import java.text.Bidi

class DesktopOcrEngine(
    private val languageManager: DesktopOcrLanguageManager = DesktopOcrLanguageManager()
) {
    suspend fun makePdfSearchableOcr(
        sourceFile: File,
        outputFile: File,
        languageCode: String = "eng"
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            require(languageManager.isPackInstalled(languageCode)) {
                "OCR language pack '$languageCode' is not installed. Download or import $languageCode.traineddata first."
            }
            outputFile.parentFile?.mkdirs()

            val tesseract = Tesseract().apply {
                setDatapath(languageManager.tessdataDir.absolutePath)
                setLanguage(languageCode)
            }

            var processedPages = 0
            PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { src ->
                val renderer = PDFRenderer(src)
                PDDocument(MemoryUsageSetting.setupTempFileOnly()).use { dst ->
                    val unicodeFont = loadSystemUnicodeFont(dst)

                    for (i in 0 until src.numberOfPages) {
                        val origPage = src.getPage(i)
                        val pageRect = origPage.cropBox ?: origPage.mediaBox
                        val targetDpi = (1440f / (pageRect.width / 72f)).coerceIn(110f, 220f)
                        val rendered = renderer.renderImageWithDPI(i, targetDpi, ImageType.RGB)

                        val newPage = PDPage(pageRect)
                        dst.addPage(newPage)

                        val words = tesseract.getWords(rendered, ITessAPI.TessPageIteratorLevel.RIL_TEXTLINE)
                        val scaleX = pageRect.width / rendered.width.toFloat()
                        val scaleY = pageRect.height / rendered.height.toFloat()

                        val imgXObj = JPEGFactory.createFromImage(dst, rendered, 0.88f)
                        PDPageContentStream(dst, newPage).use { cs ->
                            cs.drawImage(imgXObj, pageRect.lowerLeftX, pageRect.lowerLeftY, pageRect.width, pageRect.height)
                            cs.setRenderingMode(RenderingMode.NEITHER)

                            for (word in words) {
                                val rawText = word.text?.trim().orEmpty()
                                if (rawText.isEmpty()) continue
                                val box = word.boundingBox
                                val pdfX = pageRect.lowerLeftX + box.x * scaleX
                                val pdfY = pageRect.lowerLeftY + pageRect.height - ((box.y + box.height) * scaleY)
                                val fontSize = (box.height * scaleY * 0.85f).coerceIn(6f, 48f)

                                val isAscii = rawText.all { it.code in 32..126 }
                                val ordered = if (isAscii) rawText else reorderBidiVisual(rawText)
                                val font: PDFont = if (isAscii || unicodeFont == null) PDType1Font.HELVETICA else unicodeFont
                                val safeText = filterEncodable(ordered, font)
                                if (safeText.isBlank()) continue

                                cs.beginText()
                                cs.setFont(font, fontSize)
                                cs.newLineAtOffset(pdfX, pdfY)
                                runCatching { cs.showText(safeText) }
                                cs.endText()
                            }
                        }
                        rendered.flush()
                        processedPages++
                    }
                    dst.save(outputFile)
                }
            }
            processedPages
        }
    }

    fun reorderBidiVisual(text: String): String {
        val bidi = Bidi(text, Bidi.DIRECTION_DEFAULT_LEFT_TO_RIGHT)
        if (bidi.isLeftToRight) return text
        val runCount = bidi.runCount
        val levels = ByteArray(runCount)
        val runs = Array(runCount) { idx ->
            levels[idx] = bidi.getRunLevel(idx).toByte()
            text.substring(bidi.getRunStart(idx), bidi.getRunLimit(idx))
        }
        Bidi.reorderVisually(levels, 0, runs, 0, runCount)
        return runs.joinToString("")
    }

    private fun loadSystemUnicodeFont(doc: PDDocument): PDFont? {
        val windir = System.getenv("WINDIR") ?: "C:\\Windows"
        val candidates = listOf("arial.ttf", "segoeui.ttf", "tahoma.ttf", "times.ttf")
        for (name in candidates) {
            val f = File(windir, "Fonts\\$name")
            if (f.exists()) {
                return runCatching { PDType0Font.load(doc, f) }.getOrNull()
            }
        }
        return null
    }

    private fun filterEncodable(text: String, font: PDFont): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            val s = ch.toString()
            val ok = runCatching {
                font.encode(s)
                true
            }.getOrDefault(false)
            if (ok) sb.append(ch)
        }
        return sb.toString()
    }
}
