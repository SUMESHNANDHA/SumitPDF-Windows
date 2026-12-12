package com.sumeshnandha.pdfstudio.data.desktop

import com.sumeshnandha.pdfstudio.domain.model.SavedSignatureItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

class DesktopSignatureVault(
    private val indexedCache: DesktopIndexedCache = DesktopIndexedCache()
) {
    val signaturesDir: File get() = indexedCache.signaturesDir

    fun listSignatures(): List<SavedSignatureItem> {
        signaturesDir.mkdirs()
        return signaturesDir.listFiles()
            ?.filter { it.isFile && it.extension.equals("png", ignoreCase = true) }
            ?.sortedByDescending { it.lastModified() }
            ?.map { f ->
                SavedSignatureItem(
                    id = f.nameWithoutExtension,
                    name = f.nameWithoutExtension.removePrefix("sig_"),
                    imagePath = f.absolutePath
                )
            }
            .orEmpty()
    }

    suspend fun importSignatureImage(sourceFile: File, name: String = sourceFile.nameWithoutExtension): Result<SavedSignatureItem> =
        withContext(Dispatchers.IO) {
            runCatching {
                val src = ImageIO.read(sourceFile) ?: error("Could not read image: ${sourceFile.name}")
                val transparent = removeWhiteBackground(src)
                signaturesDir.mkdirs()
                val safeName = name.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "signature" }
                val outFile = File(signaturesDir, "sig_${safeName}_${System.currentTimeMillis()}.png")
                ImageIO.write(transparent, "png", outFile)
                SavedSignatureItem(
                    id = outFile.nameWithoutExtension,
                    name = safeName,
                    imagePath = outFile.absolutePath
                )
            }
        }

    fun deleteSignature(imagePath: String): Boolean {
        val f = File(imagePath)
        return f.exists() && f.delete()
    }

    private fun removeWhiteBackground(src: BufferedImage): BufferedImage {
        val out = BufferedImage(src.width, src.height, BufferedImage.TYPE_INT_ARGB)
        for (y in 0 until src.height) {
            for (x in 0 until src.width) {
                val rgb = src.getRGB(x, y)
                val r = (rgb shr 16) and 0xFF
                val g = (rgb shr 8) and 0xFF
                val b = rgb and 0xFF
                val isNearWhite = r > 228 && g > 228 && b > 228
                out.setRGB(x, y, if (isNearWhite) 0x00000000 else (0xFF shl 24) or (rgb and 0xFFFFFF))
            }
        }
        return out
    }
}
