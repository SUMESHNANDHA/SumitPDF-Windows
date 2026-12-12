package com.sumeshnandha.pdfstudio.domain.model

import androidx.compose.ui.graphics.ImageBitmap

data class DocumentSource(
    val uriOrPath: String,
    val displayName: String = uriOrPath.substringAfterLast('/').substringAfterLast('\\')
)

data class PlatformRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = (right - left).coerceAtLeast(0f)
    val height: Float get() = (bottom - top).coerceAtLeast(0f)
}

expect class PlatformBitmap {
    val width: Int
    val height: Int
    fun toComposeImageBitmap(): ImageBitmap
    fun recycle()
}

data class PdfOutlineItem(
    val title: String,
    val pageIndex: Int,
    val level: Int
)

data class PdfSearchMatch(
    val pageIndex: Int,
    val snippet: String,
    val rects: List<PlatformRect> = emptyList()
)

data class BookmarkItem(
    val id: Long = 0L,
    val documentUri: String,
    val pageIndex: Int,
    val label: String,
    val createdAtEpochMs: Long
)
