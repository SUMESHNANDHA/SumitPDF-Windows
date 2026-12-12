package com.sumeshnandha.pdfstudio.domain.model

enum class CompressionLevel(val label: String, val targetBytes: Long?) {
    BALANCED("Balanced", null),
    UNDER_500KB("< 500 KB", 500L * 1024L),
    UNDER_1MB("< 1 MB", 1024L * 1024L),
    UNDER_2MB("< 2 MB", 2L * 1024L * 1024L),
    UNDER_5MB("< 5 MB", 5L * 1024L * 1024L),
    CUSTOM("Custom KB", null)
}

enum class ImagePageSize(val label: String) {
    FIT_IMAGE("Fit Image"),
    A4("A4"),
    LETTER("US Letter")
}

enum class CropScope(val label: String) {
    CURRENT_PAGE("Current Page"),
    ALL_PAGES("All Pages"),
    ODD_PAGES("Odd Pages"),
    EVEN_PAGES("Even Pages")
}

enum class PaperTemplateType(val label: String) {
    BLANK("Blank"),
    LINED("Lined"),
    GRID("Grid"),
    DOTTED("Dotted"),
    CORNELL("Cornell Notes"),
    MUSIC_STAFF("Music Staff")
}

enum class PaperTint(val label: String, val argb: Long) {
    WHITE("Pure White", 0xFFFFFFFF),
    CREAM("Warm Cream", 0xFFFBF8F1),
    ARCHIVAL("Archival Stone", 0xFFF7F5F0)
}

enum class PaperLineSpacingMm(val label: String, val mm: Float) {
    NARROW("6 mm", 6f),
    COLLEGE("7.1 mm", 7.1f),
    WIDE("8.7 mm", 8.7f)
}

data class WatermarkOptions(
    val text: String,
    val fontSizePt: Float = 42f,
    val opacity: Float = 0.25f,
    val angleDegrees: Float = 45f,
    val colorArgb: Long = 0xFF64748B
)

data class PageNumberOptions(
    val prefix: String = "Page ",
    val startNumber: Int = 1,
    val fontSizePt: Float = 11f,
    val bottomMarginPt: Float = 24f,
    val alignCenter: Boolean = true
)

data class BatesNumberOptions(
    val prefix: String = "DOC-",
    val startNumber: Int = 1,
    val digits: Int = 5,
    val fontSizePt: Float = 10f,
    val topHeader: Boolean = false
)

enum class AcroFormFieldType {
    TEXT,
    CHECKBOX,
    RADIO,
    OTHER
}

data class AcroFormFieldItem(
    val name: String,
    val label: String,
    val type: AcroFormFieldType,
    val value: String,
    val isChecked: Boolean = false
)

enum class ExportFormat(val extension: String, val label: String) {
    TXT("txt", "Plain Text (.txt)"),
    MARKDOWN("md", "Markdown (.md)"),
    HTML("html", "HTML (.html)"),
    XML("xml", "XML (.xml)"),
    CSV("csv", "Table CSV (.csv)"),
    XLSX("xlsx", "Excel (.xlsx)"),
    DOCX("docx", "Word (.docx)"),
    EPUB("epub", "EPUB (.epub)"),
    RTF("rtf", "Rich Text (.rtf)")
}

enum class MarkupType {
    HIGHLIGHT,
    UNDERLINE,
    STRIKETHROUGH,
    SQUIGGLY
}

enum class ShapeKind {
    RECTANGLE,
    ARROW,
    LINE,
    OVAL,
    CALLOUT,
    POLYGON,
    CLOUD
}

data class NormalizedPoint(val x: Float, val y: Float)

data class PdfTextEditItem(
    val id: String,
    val pageIndex: Int,
    val normalizedX: Float,
    val normalizedY: Float,
    val normalizedWidth: Float,
    val normalizedHeight: Float,
    val replacementText: String,
    val fontSizeSp: Float = 14f,
    val textColorArgb: Long = 0xFF181614,
    val backgroundColorArgb: Long? = 0xFFFFFFFF,
    val isBold: Boolean = false
)

data class PdfTextMarkupItem(
    val id: String,
    val pageIndex: Int,
    val type: MarkupType,
    val normalizedX: Float,
    val normalizedY: Float,
    val normalizedWidth: Float,
    val normalizedHeight: Float,
    val colorArgb: Long = 0xFFFFEB3B,
    val opacity: Float = 0.35f
)

data class PdfInkStrokeItem(
    val id: String,
    val pageIndex: Int,
    val points: List<NormalizedPoint>,
    val colorArgb: Long = 0xFFBE123C,
    val strokeWidthPt: Float = 2.5f
)

data class PdfShapeAnnotation(
    val id: String,
    val pageIndex: Int,
    val kind: ShapeKind,
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val colorArgb: Long = 0xFFBE123C,
    val strokeWidthPt: Float = 2.5f,
    val vertices: List<NormalizedPoint> = emptyList()
)

data class PdfStickyNote(
    val id: String,
    val pageIndex: Int,
    val normalizedX: Float,
    val normalizedY: Float,
    val title: String,
    val body: String,
    val colorArgb: Long = 0xFFFCD34D
)

sealed interface PdfAnnotationItem {
    val id: String
    val pageIndex: Int

    data class TextStamp(
        override val id: String,
        override val pageIndex: Int,
        val normalizedX: Float,
        val normalizedY: Float,
        val text: String,
        val colorArgb: Long = 0xFFBE123C
    ) : PdfAnnotationItem

    data class SignatureStamp(
        override val id: String,
        override val pageIndex: Int,
        val normalizedX: Float,
        val normalizedY: Float,
        val normalizedWidth: Float,
        val normalizedHeight: Float,
        val imagePath: String
    ) : PdfAnnotationItem
}

data class CompressionReport(
    val originalBytes: Long,
    val compressedBytes: Long,
    val usedVectorSafe: Boolean
) {
    val savingsPercent: Int
        get() = if (originalBytes <= 0L) 0 else (((originalBytes - compressedBytes) * 100L) / originalBytes).toInt()
}

data class RepairReport(
    val recoveredPages: Int,
    val issuesFixed: List<String>
)

data class CompareResult(
    val pagesCompared: Int,
    val changedPages: List<Int>,
    val averageDiffPercent: Float,
    val textDiffLines: List<String>,
    val diffPreviewBitmap: PlatformBitmap?
)

data class HeaderFooterOptions(
    val headerLeft: String = "",
    val headerCenter: String = "",
    val headerRight: String = "",
    val footerLeft: String = "",
    val footerCenter: String = "",
    val footerRight: String = "",
    val fontSizePt: Float = 9.5f
)

data class PdfPermissionOptions(
    val allowPrint: Boolean = true,
    val allowCopy: Boolean = false,
    val allowModify: Boolean = false
)

data class SavedSignatureItem(
    val id: String,
    val name: String,
    val imagePath: String
)

data class PdfLayerItem(
    val name: String,
    val visible: Boolean
)

data class PdfAttachmentItem(
    val name: String,
    val sizeBytes: Long
)

data class PdfCommentSummaryItem(
    val pageIndex: Int,
    val type: String,
    val author: String,
    val contents: String
)

data class MeasurementSegment(
    val id: String,
    val pageIndex: Int,
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val label: String
)

enum class MacroStepType(val label: String) {
    SANITIZE("Remove All Hidden Data"),
    STRIP_METADATA("Clean Author & File Info"),
    WATERMARK("Add Diagonal Watermark"),
    BATES_NUMBER("Add Legal Numbering (Bates)"),
    COMPRESS_1MB("Shrink File Size (< 1 MB)"),
    PDF_A("Long-Term Archive (PDF/A)"),
    PROTECT_AES256("Password Protect")
}

data class MacroChain(
    val name: String,
    val steps: List<MacroStepType>,
    val watermarkText: String = "CONFIDENTIAL",
    val batesPrefix: String = "DOC-",
    val password: String = ""
)

data class PdfAValidationReport(
    val isCompliant: Boolean,
    val checksPassed: List<String>,
    val issues: List<String>
)

data class BatchJobResult(
    val totalFiles: Int,
    val succeeded: Int,
    val failed: Int,
    val summary: String
)
