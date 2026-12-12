package com.sumeshnandha.pdfstudio.domain.model

data class PdfDocumentItem(
    val uriString: String,
    val name: String,
    val sizeBytes: Long,
    val pageCount: Int,
    val lastOpenedEpochMs: Long,
    val isPinned: Boolean = false,
    val documentHash: String = "",
    val cachedFilePath: String? = null
)
