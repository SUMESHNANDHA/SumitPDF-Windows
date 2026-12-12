package com.sumeshnandha.pdfstudio.data.desktop

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.Desktop
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

data class UpdateCheckResult(
    val currentVersion: String,
    val latestTag: String,
    val releaseUrl: String,
    val updateAvailable: Boolean
)

class DesktopUpdateChecker(
    private val currentVersion: String = System.getProperty("sumitpdf.version", "1.0.0")
) {
    private val apiUrl = "https://api.github.com/repos/SUMESHNANDHA/SumitPDF-Windows/releases/latest"
    private val releasesFallbackUrl = "https://github.com/SUMESHNANDHA/SumitPDF-Windows/releases"

    suspend fun checkForUpdates(): Result<UpdateCheckResult> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 15_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "SumitPDF-Windows/$currentVersion")
            }
            try {
                val status = conn.responseCode
                if (status == 404) {
                    return@runCatching UpdateCheckResult(
                        currentVersion = currentVersion,
                        latestTag = "v$currentVersion",
                        releaseUrl = releasesFallbackUrl,
                        updateAvailable = false
                    )
                }
                require(status in 200..299) { "GitHub API returned HTTP $status" }
                val body = conn.inputStream.bufferedReader().readText()
                val tag = Regex("\"tag_name\"\\s*:\\s*\"([^\"]+)\"").find(body)?.groupValues?.get(1) ?: "v$currentVersion"
                val htmlUrl = Regex("\"html_url\"\\s*:\\s*\"([^\"]+)\"").find(body)?.groupValues?.get(1) ?: releasesFallbackUrl
                val isNewer = isRemoteNewer(currentVersion, tag)
                UpdateCheckResult(
                    currentVersion = currentVersion,
                    latestTag = tag,
                    releaseUrl = htmlUrl,
                    updateAvailable = isNewer
                )
            } finally {
                conn.disconnect()
            }
        }
    }

    fun openReleasePageInBrowser(url: String) {
        if (Desktop.isDesktopSupported()) {
            runCatching { Desktop.getDesktop().browse(URI(url)) }
        }
    }

    fun isRemoteNewer(current: String, remoteTag: String): Boolean {
        val curParts = current.removePrefix("v").split('.').map { it.toIntOrNull() ?: 0 }
        val remParts = remoteTag.removePrefix("v").split('.').map { it.toIntOrNull() ?: 0 }
        val len = maxOf(curParts.size, remParts.size)
        for (i in 0 until len) {
            val c = curParts.getOrElse(i) { 0 }
            val r = remParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }
}
