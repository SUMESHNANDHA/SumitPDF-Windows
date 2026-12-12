package com.sumeshnandha.pdfstudio.domain.repository

import com.sumeshnandha.pdfstudio.domain.model.DocumentSource
import com.sumeshnandha.pdfstudio.domain.model.PdfOutlineItem
import com.sumeshnandha.pdfstudio.domain.model.PdfSearchMatch
import com.sumeshnandha.pdfstudio.domain.model.PlatformBitmap

data class PdfOpenResult(
    val documentHash: String,
    val title: String,
    val pageCount: Int,
    val fileSizeBytes: Long,
    val outline: List<PdfOutlineItem>,
    val isPasswordProtected: Boolean = false
)

interface DesktopPdfSession {
    suspend fun open(source: DocumentSource, password: String? = null): Result<PdfOpenResult>
    suspend fun renderPage(pageIndex: Int, dpi: Float = 144f, rotationDegrees: Int = 0): Result<PlatformBitmap>
    suspend fun renderThumbnail(pageIndex: Int, targetWidthPx: Int = 180, rotationDegrees: Int = 0): Result<PlatformBitmap>
    suspend fun search(query: String): Result<List<PdfSearchMatch>>
    suspend fun deletePage(pageIndex: Int, outputPath: String): Result<Unit>
    suspend fun saveCopy(outputPath: String): Result<Unit>
    suspend fun printDocument(): Result<Unit>
    fun close()
}
