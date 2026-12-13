package com.sumeshnandha.pdfstudio.data.desktop

import java.io.File
import java.security.MessageDigest

class DesktopIndexedCache(
    baseDir: File = defaultAppDataDir(),
    private val maxCacheBytes: Long = 250L * 1024L * 1024L
) {
    val indexedDocsDir: File = File(baseDir, "indexed_docs").apply { mkdirs() }
    val thumbnailsDir: File = File(baseDir, "thumbnails").apply { mkdirs() }
    val signaturesDir: File = File(baseDir, "signatures").apply { mkdirs() }
    val tessdataDir: File = File(baseDir, "tessdata").apply { mkdirs() }

    fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                digest.update(buf, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun mirrorToIndexedCache(sourceFile: File): Pair<String, File> {
        val hash = computeSha256(sourceFile)
        val cachedFile = File(indexedDocsDir, "$hash.pdf")
        if (!cachedFile.exists() || cachedFile.length() != sourceFile.length()) {
            sourceFile.copyTo(cachedFile, overwrite = true)
        }
        cachedFile.setLastModified(System.currentTimeMillis())
        trimIndexedCacheIfNeeded(excludeFile = cachedFile)
        return hash to cachedFile
    }

    fun trimIndexedCacheIfNeeded(excludeFile: File? = null) {
        val files = indexedDocsDir.listFiles()?.filter { it.isFile && it.absolutePath != excludeFile?.absolutePath } ?: return
        var total = files.sumOf { it.length() }
        if (total <= maxCacheBytes) return
        val sortedByOldest = files.sortedBy { it.lastModified() }
        for (file in sortedByOldest) {
            if (total <= maxCacheBytes) break
            val len = file.length()
            if (file.delete()) {
                total -= len
            }
        }
    }

    companion object {
        fun defaultAppDataDir(workingDir: File = File(System.getProperty("user.dir", "."))): File {
            val portableFlag = System.getProperty("sumitpdf.portable")?.toBoolean() == true
            val portableMarker = File(workingDir, "portable.txt").exists() ||
                File(workingDir, "app/portable.txt").exists()
            if (portableFlag || portableMarker) {
                return File(workingDir, "data").apply { mkdirs() }
            }
            val localAppData = System.getenv("LOCALAPPDATA")
                ?: File(System.getProperty("user.home"), "AppData/Local").absolutePath
            return File(localAppData, "SumitPDF").apply { mkdirs() }
        }
    }
}
