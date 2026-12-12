package com.sumeshnandha.pdfstudio.domain.model

enum class ViewerLayoutMode {
    CONTINUOUS,
    READER,
    BOOK_SPREAD
}

data class ReadingStateItem(
    val documentHash: String,
    val activePage: Int = 0,
    val zoomFactor: Float = 1.0f,
    val layoutMode: ViewerLayoutMode = ViewerLayoutMode.CONTINUOUS,
    val rotationDegrees: Int = 0,
    val updatedAtEpochMs: Long = 0L
)
