package com.sumeshnandha.pdfstudio.data.desktop

import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.sumeshnandha.pdfstudio.domain.model.CompareResult
import com.sumeshnandha.pdfstudio.domain.model.CompressionReport
import com.sumeshnandha.pdfstudio.domain.model.PlatformBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.pdfbox.io.MemoryUsageSetting
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.graphics.image.JPEGFactory
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject
import org.apache.pdfbox.rendering.ImageType
import org.apache.pdfbox.rendering.PDFRenderer
import org.apache.pdfbox.text.PDFTextStripper
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.File
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam
import kotlin.math.abs

private data class CompressionCandidate(val dpi: Float, val jpegQuality: Float)

class DesktopCompressionAndCompare {

    private val candidates = listOf(
        CompressionCandidate(150f, 0.82f),
        CompressionCandidate(130f, 0.72f),
        CompressionCandidate(110f, 0.60f),
        CompressionCandidate(96f, 0.50f),
        CompressionCandidate(80f, 0.40f),
        CompressionCandidate(72f, 0.30f),
        CompressionCandidate(60f, 0.22f)
    )

    suspend fun compressPdf(
        sourceFile: File,
        outputFile: File,
        targetBytes: Long? = null
    ): Result<CompressionReport> = withContext(Dispatchers.IO) {
        runCatching {
            val originalBytes = sourceFile.length()
            outputFile.parentFile?.mkdirs()

            if (targetBytes == null) {
                compressVectorSafe(sourceFile, outputFile, targetDpi = 150f, jpegQuality = 0.82f)
                return@runCatching CompressionReport(
                    originalBytes = originalBytes,
                    compressedBytes = outputFile.length(),
                    usedVectorSafe = true
                )
            }

            val startIdx = estimateStartingCandidateIndex(sourceFile, targetBytes)
            for (idx in startIdx until candidates.size) {
                val c = candidates[idx]
                if (c.dpi >= 110f) {
                    compressVectorSafe(sourceFile, outputFile, c.dpi, c.jpegQuality)
                    if (outputFile.length() <= targetBytes) {
                        return@runCatching CompressionReport(originalBytes, outputFile.length(), usedVectorSafe = true)
                    }
                }
                compressRaster(sourceFile, outputFile, c.dpi, c.jpegQuality)
                if (outputFile.length() <= targetBytes || idx == candidates.lastIndex) {
                    return@runCatching CompressionReport(originalBytes, outputFile.length(), usedVectorSafe = false)
                }
            }
            CompressionReport(originalBytes, outputFile.length(), usedVectorSafe = false)
        }
    }

    private fun estimateStartingCandidateIndex(sourceFile: File, targetBytes: Long): Int {
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val totalPages = doc.numberOfPages
            if (totalPages <= 2) return 0
            val renderer = PDFRenderer(doc)
            val sampleIndices = listOf(0, totalPages / 2)
            for ((idx, c) in candidates.withIndex()) {
                var sampleBytes = 0L
                for (p in sampleIndices) {
                    val img = renderer.renderImageWithDPI(p, c.dpi, ImageType.RGB)
                    sampleBytes += encodeJpegBytes(img, c.jpegQuality).size
                    img.flush()
                }
                val estimatedTotal = (sampleBytes / sampleIndices.size) * totalPages + 8192L
                if (estimatedTotal <= targetBytes * 0.98) {
                    return idx
                }
            }
            return candidates.lastIndex
        }
    }

    private fun compressVectorSafe(sourceFile: File, outputFile: File, targetDpi: Float, jpegQuality: Float) {
        val scaleFactor = (targetDpi / 150f).coerceIn(0.3f, 1.0f)
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            for (page in doc.pages) {
                val resources = page.resources ?: continue
                for (name in resources.xObjectNames) {
                    val xObj = runCatching { resources.getXObject(name) }.getOrNull()
                    if (xObj is PDImageXObject) {
                        if (xObj.softMask != null) continue
                        val bi = runCatching { xObj.image }.getOrNull() ?: continue
                        if (bi.width < 96 || bi.height < 96 || bi.colorModel.hasAlpha()) {
                            bi.flush()
                            continue
                        }
                        val scaled = downscaleImage(bi, scaleFactor)
                        val reencoded = JPEGFactory.createFromImage(doc, scaled, jpegQuality)
                        if (scaled !== bi) scaled.flush()
                        bi.flush()
                        resources.put(name, reencoded)
                    }
                }
            }
            doc.save(outputFile)
        }
    }

    private fun compressRaster(sourceFile: File, outputFile: File, dpi: Float, jpegQuality: Float) {
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { src ->
            val renderer = PDFRenderer(src)
            PDDocument(MemoryUsageSetting.setupTempFileOnly()).use { dst ->
                for (i in 0 until src.numberOfPages) {
                    val origBox = src.getPage(i).cropBox ?: src.getPage(i).mediaBox
                    val newPage = PDPage(origBox)
                    dst.addPage(newPage)
                    val rendered = renderer.renderImageWithDPI(i, dpi, ImageType.RGB)
                    val imgXObj = JPEGFactory.createFromImage(dst, rendered, jpegQuality)
                    rendered.flush()
                    PDPageContentStream(dst, newPage).use { cs ->
                        cs.drawImage(imgXObj, origBox.lowerLeftX, origBox.lowerLeftY, origBox.width, origBox.height)
                    }
                }
                dst.save(outputFile)
            }
        }
    }

    private fun downscaleImage(src: BufferedImage, scale: Float): BufferedImage {
        if (scale >= 0.99f) return src
        val w = (src.width * scale).toInt().coerceAtLeast(16)
        val h = (src.height * scale).toInt().coerceAtLeast(16)
        val out = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
        val g: Graphics2D = out.createGraphics()
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
            g.drawImage(src, 0, 0, w, h, null)
        } finally {
            g.dispose()
        }
        return out
    }

    private fun encodeJpegBytes(img: BufferedImage, quality: Float): ByteArray {
        val baos = ByteArrayOutputStream()
        val writer = ImageIO.getImageWritersByFormatName("jpeg").next()
        try {
            val param = writer.defaultWriteParam.apply {
                compressionMode = ImageWriteParam.MODE_EXPLICIT
                compressionQuality = quality.coerceIn(0.1f, 1.0f)
            }
            ImageIO.createImageOutputStream(baos).use { ios ->
                writer.output = ios
                writer.write(null, IIOImage(img, null, null), param)
            }
        } finally {
            writer.dispose()
        }
        return baos.toByteArray()
    }

    suspend fun comparePdfs(originalFile: File, revisedFile: File): Result<CompareResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                PDDocument.load(originalFile, MemoryUsageSetting.setupTempFileOnly()).use { docA ->
                    PDDocument.load(revisedFile, MemoryUsageSetting.setupTempFileOnly()).use { docB ->
                        val pages = minOf(docA.numberOfPages, docB.numberOfPages)
                        val rendererA = PDFRenderer(docA)
                        val rendererB = PDFRenderer(docB)
                        val changedPages = mutableListOf<Int>()
                        var totalDiffPct = 0f
                        var firstDiffBitmap: PlatformBitmap? = null

                        for (i in 0 until pages) {
                            val imgA = rendererA.renderImageWithDPI(i, 96f, ImageType.RGB)
                            val imgB = rendererB.renderImageWithDPI(i, 96f, ImageType.RGB)
                            val (diffPct, diffImg) = buildVisualDiffBitmap(imgA, imgB)
                            imgA.flush()
                            imgB.flush()
                            totalDiffPct += diffPct
                            if (diffPct > 0.1f) {
                                changedPages += i
                            }
                            if (i == 0 || (firstDiffBitmap == null && diffPct > 0.1f)) {
                                firstDiffBitmap = PlatformBitmap(diffImg)
                            } else {
                                diffImg.flush()
                            }
                        }

                        val textA = PDFTextStripper().getText(docA).lines().map { it.trim() }.filter { it.isNotEmpty() }
                        val textB = PDFTextStripper().getText(docB).lines().map { it.trim() }.filter { it.isNotEmpty() }
                        val diffs = mutableListOf<String>()
                        val maxLines = maxOf(textA.size, textB.size)
                        for (idx in 0 until maxLines) {
                            val a = textA.getOrNull(idx)
                            val b = textB.getOrNull(idx)
                            if (a != b) {
                                if (a != null) diffs += "- L${idx + 1}: $a"
                                if (b != null) diffs += "+ L${idx + 1}: $b"
                            }
                            if (diffs.size >= 50) break
                        }

                        CompareResult(
                            pagesCompared = pages,
                            changedPages = changedPages,
                            averageDiffPercent = if (pages > 0) totalDiffPct / pages else 0f,
                            textDiffLines = diffs,
                            diffPreviewBitmap = firstDiffBitmap
                        )
                    }
                }
            }
        }

    private fun buildVisualDiffBitmap(imgA: BufferedImage, imgB: BufferedImage): Pair<Float, BufferedImage> {
        val w = minOf(imgA.width, imgB.width)
        val h = minOf(imgA.height, imgB.height)
        val out = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
        var changed = 0L
        val total = (w.toLong() * h.toLong()).coerceAtLeast(1L)

        for (y in 0 until h) {
            for (x in 0 until w) {
                val rgbA = imgA.getRGB(x, y)
                val rgbB = imgB.getRGB(x, y)
                val lumA = (30 * ((rgbA shr 16) and 0xFF) + 59 * ((rgbA shr 8) and 0xFF) + 11 * (rgbA and 0xFF)) / 100
                val lumB = (30 * ((rgbB shr 16) and 0xFF) + 59 * ((rgbB shr 8) and 0xFF) + 11 * (rgbB and 0xFF)) / 100
                val outRgb = if (abs(lumA - lumB) > 24) {
                    changed++
                    if (lumA < lumB) {
                        (225 shl 16) or (29 shl 8) or 72 // Red = Original only
                    } else {
                        (13 shl 16) or (148 shl 8) or 136 // Teal = Revised only
                    }
                } else {
                    val gray = (220 + lumA / 8).coerceAtMost(255)
                    (gray shl 16) or (gray shl 8) or gray
                }
                out.setRGB(x, y, outRgb)
            }
        }
        return (changed.toFloat() * 100f / total.toFloat()) to out
    }

    suspend fun generateQrCodePng(payload: String, outputPng: File, sizePx: Int = 512): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(payload.isNotBlank()) { "QR payload cannot be empty." }
                outputPng.parentFile?.mkdirs()
                val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, sizePx, sizePx)
                val img = BufferedImage(sizePx, sizePx, BufferedImage.TYPE_INT_RGB)
                for (y in 0 until sizePx) {
                    for (x in 0 until sizePx) {
                        img.setRGB(x, y, if (matrix.get(x, y)) 0x181614 else 0xFFFFFF)
                    }
                }
                ImageIO.write(img, "png", outputPng)
                outputPng
            }
        }
}
