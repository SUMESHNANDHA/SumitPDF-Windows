package com.sumeshnandha.pdfstudio.data.desktop

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class OcrLanguagePack(
    val code: String,
    val displayName: String,
    val isRtl: Boolean = false
)

class DesktopOcrLanguageManager(
    private val indexedCache: DesktopIndexedCache = DesktopIndexedCache()
) {
    val supportedPacks: List<OcrLanguagePack> = listOf(
        OcrLanguagePack("eng", "English"),
        OcrLanguagePack("ara", "Arabic", isRtl = true),
        OcrLanguagePack("hin", "Hindi"),
        OcrLanguagePack("spa", "Spanish"),
        OcrLanguagePack("fra", "French"),
        OcrLanguagePack("deu", "German"),
        OcrLanguagePack("tam", "Tamil"),
        OcrLanguagePack("mal", "Malayalam"),
        OcrLanguagePack("ben", "Bengali"),
        OcrLanguagePack("chi_sim", "Chinese (Simplified)"),
        OcrLanguagePack("jpn", "Japanese")
    )

    val tessdataDir: File get() = indexedCache.tessdataDir

    fun isPackInstalled(code: String): Boolean {
        val f = File(tessdataDir, "$code.traineddata")
        return f.exists() && f.length() > 1024L
    }

    fun installedPackCodes(): List<String> =
        supportedPacks.filter { isPackInstalled(it.code) }.map { it.code }

    suspend fun downloadPack(code: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            tessdataDir.mkdirs()
            val target = File(tessdataDir, "$code.traineddata")
            val tmp = File(tessdataDir, "$code.traineddata.tmp")
            val url = URL("https://github.com/tesseract-ocr/tessdata_fast/raw/main/$code.traineddata")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = true
            }
            try {
                val status = conn.responseCode
                require(status in 200..299) { "Download failed with HTTP $status" }
                conn.inputStream.buffered().use { input ->
                    tmp.outputStream().buffered().use { output ->
                        input.copyTo(output)
                    }
                }
                if (target.exists()) target.delete()
                check(tmp.renameTo(target)) { "Failed to finalize $code.traineddata" }
                target
            } finally {
                if (tmp.exists()) tmp.delete()
                conn.disconnect()
            }
        }
    }

    suspend fun importLocalPack(sourceFile: File, code: String): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(sourceFile.exists() && sourceFile.isFile) { "Traineddata file not found." }
                tessdataDir.mkdirs()
                val target = File(tessdataDir, "$code.traineddata")
                sourceFile.copyTo(target, overwrite = true)
                target
            }
        }

    fun deletePack(code: String): Boolean {
        val target = File(tessdataDir, "$code.traineddata")
        return if (target.exists()) target.delete() else false
    }
}
