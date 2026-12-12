package com.sumeshnandha.pdfstudio.domain.model

data class PageThumbnailItem(
    val id: String,
    val originalIndex: Int,
    val rotationDegrees: Int = 0,
    val bitmap: PlatformBitmap? = null,
    val isSelected: Boolean = false,
    val sourceUriString: String? = null
)
