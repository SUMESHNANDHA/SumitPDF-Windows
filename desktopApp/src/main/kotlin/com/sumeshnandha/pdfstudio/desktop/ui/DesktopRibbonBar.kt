package com.sumeshnandha.pdfstudio.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallSplit
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.automirrored.rounded.StickyNote2
import androidx.compose.material.icons.automirrored.rounded.ViewSidebar
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Comment
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.DynamicForm
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.FormatStrikethrough
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MergeType
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Pentagon
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Rectangle
import androidx.compose.material.icons.rounded.SaveAs
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SquareFoot
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VerticalSplit
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sumeshnandha.pdfstudio.desktop.CanvasOverlayMode
import com.sumeshnandha.pdfstudio.desktop.DesktopToolId
import com.sumeshnandha.pdfstudio.desktop.DesktopWorkspaceState
import com.sumeshnandha.pdfstudio.desktop.InspectorSection
import com.sumeshnandha.pdfstudio.desktop.RibbonTab
import com.sumeshnandha.pdfstudio.ui.components.SumitPdfBrandMark
import com.sumeshnandha.pdfstudio.ui.theme.LocalBorderColor
import com.sumeshnandha.pdfstudio.ui.theme.LocalToolPalette
import com.sumeshnandha.pdfstudio.ui.theme.ToolFamilyPair
import java.io.File

@Composable
fun DesktopRibbonBar(
    state: DesktopWorkspaceState,
    onOpenFileClick: () -> Unit,
    onSaveAsClick: () -> Unit,
    onSaveAnnotatedClick: (File) -> Unit
) {
    val borderColor = LocalBorderColor.current
    val palette = LocalToolPalette.current
    val doc = state.activeDoc
    val hasDoc = doc != null && !doc.isPasswordProtected

    Column(modifier = Modifier.fillMaxWidth()) {
        // Row 1: Brand + Ribbon Tabs + Window Pane Toggles
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().height(40.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { state.selectHomeTab() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    SumitPdfBrandMark(size = 24.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "SumitPDF",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RibbonTab.entries.forEach { tab ->
                        val selected = state.activeRibbonTab == tab
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .clickable { state.activeRibbonTab = tab }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .width(if (selected) 28.dp else 0.dp)
                                    .height(2.dp)
                                    .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                TextButton(onClick = { state.cycleTheme() }) {
                    Text(state.themeMode.label, style = MaterialTheme.typography.labelMedium)
                }

                IconButton(onClick = { state.showLeftRail = !state.showLeftRail }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ViewSidebar, contentDescription = "Toggle Left Rail", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { state.showRightInspector = !state.showRightInspector }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ViewSidebar, contentDescription = "Toggle Right Inspector", modifier = Modifier.size(18.dp))
                }
            }
        }
        HorizontalDivider(color = borderColor)

        // Row 2: Contextual Tool Ribbon Strip
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().height(64.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                when (state.activeRibbonTab) {
                    RibbonTab.HOME -> {
                        RibbonToolButton(Icons.Rounded.FolderOpen, "Open", palette.scanCreate, true, tooltip = "Open PDF (Ctrl+O)", onClick = onOpenFileClick)
                        RibbonToolButton(Icons.Rounded.SaveAs, "Save As", palette.scanCreate, hasDoc, tooltip = "Save PDF As (Ctrl+Shift+S)", onClick = onSaveAsClick)
                        RibbonToolButton(Icons.Rounded.Print, "Print", palette.slateNeutral, hasDoc, tooltip = "Print PDF (Ctrl+P)") { state.printActive() }
                        RibbonDivider(borderColor)
                        RibbonToolButton(Icons.AutoMirrored.Rounded.RotateRight, "Rotate 90°", palette.combineArrange, hasDoc) { state.rotate90() }
                        RibbonToolButton(
                            Icons.AutoMirrored.Rounded.MenuBook,
                            "Two-Page View",
                            palette.combineArrange,
                            hasDoc,
                            active = doc?.isBookSpread == true,
                            tooltip = "Show two pages side-by-side"
                        ) { state.toggleBookSpread() }
                        RibbonToolButton(
                            Icons.Rounded.DarkMode,
                            "Dark Page Mode",
                            palette.textViolet,
                            hasDoc,
                            active = doc?.isNightFilter == true,
                            tooltip = "Invert page colors for comfortable night reading"
                        ) { state.toggleNightFilter() }
                        RibbonToolButton(
                            Icons.Rounded.Description,
                            "Easy Reading View",
                            palette.textViolet,
                            hasDoc,
                            active = state.isReaderReflowMode,
                            tooltip = "Reflow text to fit screen width"
                        ) { state.toggleReaderReflow() }
                        RibbonToolButton(
                            Icons.Rounded.RecordVoiceOver,
                            if (state.isSpeaking) "Stop Reading" else "Read Aloud",
                            palette.textViolet,
                            hasDoc,
                            active = state.isSpeaking,
                            tooltip = "Read current page out loud"
                        ) { state.toggleSpeaking() }
                        RibbonToolButton(
                            Icons.Rounded.Fullscreen,
                            "Present (F11)",
                            palette.slateNeutral,
                            hasDoc
                        ) { state.isPresentationMode = true }
                        RibbonToolButton(
                            Icons.Rounded.VerticalSplit,
                            "Split View",
                            palette.combineArrange,
                            hasDoc,
                            active = state.splitViewFile != null
                        ) {
                            if (state.splitViewFile != null) {
                                state.openSplitViewFile(null)
                            } else {
                                DesktopFileDialogs.pickFile("Open Second PDF for Split View", "pdf")?.let {
                                    state.openSplitViewFile(it)
                                }
                            }
                        }
                        RibbonToolButton(Icons.Rounded.BookmarkAdd, "Bookmark", palette.scanCreate, hasDoc) { state.addBookmarkForCurrentPage() }
                        RibbonDivider(borderColor)
                        RibbonToolButton(Icons.Rounded.Search, "Find", palette.textViolet, hasDoc, tooltip = "Find Text in PDF (Ctrl+F)") {
                            state.inspectorSection = InspectorSection.SEARCH
                            state.showRightInspector = true
                        }
                        RibbonToolButton(Icons.Rounded.MergeType, "Merge", palette.combineArrange, true) {
                            state.openToolInInspector(DesktopToolId.MERGE)
                        }
                        RibbonToolButton(Icons.Rounded.Compress, "Shrink PDF", palette.shrinkProtect, hasDoc) {
                            state.openToolInInspector(DesktopToolId.COMPRESS)
                        }
                    }

                    RibbonTab.COMMENT_EDIT -> {
                        RibbonToolButton(
                            Icons.Rounded.NearMe,
                            "Select",
                            palette.slateNeutral,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.NONE
                        ) { state.overlayMode = CanvasOverlayMode.NONE }
                        RibbonToolButton(
                            Icons.Rounded.TextFields,
                            "Add Text",
                            palette.signCoral,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.TEXT_NOTE
                        ) {
                            state.overlayMode = CanvasOverlayMode.TEXT_NOTE
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        RibbonToolButton(
                            Icons.Rounded.Highlight,
                            "Highlight",
                            palette.scanCreate,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.HIGHLIGHT
                        ) {
                            state.overlayMode = CanvasOverlayMode.HIGHLIGHT
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        RibbonToolButton(
                            Icons.Rounded.FormatUnderlined,
                            "Underline",
                            palette.shrinkProtect,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.UNDERLINE
                        ) {
                            state.overlayMode = CanvasOverlayMode.UNDERLINE
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        RibbonToolButton(
                            Icons.Rounded.FormatStrikethrough,
                            "Strike",
                            palette.signCoral,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.STRIKETHROUGH
                        ) {
                            state.overlayMode = CanvasOverlayMode.STRIKETHROUGH
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        RibbonToolButton(
                            Icons.Rounded.Draw,
                            "Pencil",
                            palette.signCoral,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.INK_PENCIL
                        ) {
                            state.overlayMode = CanvasOverlayMode.INK_PENCIL
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        RibbonToolButton(
                            Icons.Rounded.CleaningServices,
                            "Eraser",
                            palette.slateNeutral,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.INK_ERASER
                        ) { state.overlayMode = CanvasOverlayMode.INK_ERASER }
                        RibbonToolButton(
                            Icons.Rounded.Verified,
                            "Stamp / Sign",
                            palette.signCoral,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.STAMP || state.overlayMode == CanvasOverlayMode.SIGNATURE_IMAGE
                        ) {
                            state.refreshSignatures()
                            state.overlayMode = CanvasOverlayMode.STAMP
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        RibbonToolButton(
                            Icons.Rounded.Rectangle,
                            "Rectangle",
                            palette.combineArrange,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.SHAPE_RECT
                        ) {
                            state.overlayMode = CanvasOverlayMode.SHAPE_RECT
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        RibbonToolButton(
                            Icons.Rounded.RadioButtonUnchecked,
                            "Oval",
                            palette.combineArrange,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.SHAPE_OVAL
                        ) {
                            state.overlayMode = CanvasOverlayMode.SHAPE_OVAL
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        RibbonToolButton(
                            Icons.Rounded.NorthEast,
                            "Arrow",
                            palette.combineArrange,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.SHAPE_ARROW
                        ) {
                            state.overlayMode = CanvasOverlayMode.SHAPE_ARROW
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        RibbonToolButton(
                            Icons.Rounded.Pentagon,
                            "Polygon",
                            palette.combineArrange,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.SHAPE_POLYGON
                        ) { state.overlayMode = CanvasOverlayMode.SHAPE_POLYGON }
                        RibbonToolButton(
                            Icons.Rounded.Cloud,
                            "Cloud",
                            palette.combineArrange,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.SHAPE_CLOUD
                        ) { state.overlayMode = CanvasOverlayMode.SHAPE_CLOUD }
                        RibbonToolButton(
                            Icons.AutoMirrored.Rounded.StickyNote2,
                            "Sticky Note",
                            palette.scanCreate,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.STICKY_NOTE
                        ) {
                            state.overlayMode = CanvasOverlayMode.STICKY_NOTE
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        RibbonToolButton(
                            Icons.Rounded.Security,
                            "True Redact",
                            palette.shrinkProtect,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.REDACT_BOX
                        ) {
                            state.overlayMode = CanvasOverlayMode.REDACT_BOX
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        RibbonDivider(borderColor)
                        RibbonToolButton(
                            Icons.Rounded.Straighten,
                            "Distance",
                            palette.combineArrange,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.MEASURE_DISTANCE
                        ) { state.overlayMode = CanvasOverlayMode.MEASURE_DISTANCE }
                        RibbonToolButton(
                            Icons.Rounded.SquareFoot,
                            "Measure Area",
                            palette.combineArrange,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.MEASURE_AREA,
                            tooltip = "Measure perimeter and area on page"
                        ) { state.overlayMode = CanvasOverlayMode.MEASURE_AREA }
                        if (state.activePolygonPoints.size >= 3) {
                            RibbonToolButton(
                                Icons.Rounded.CheckCircle,
                                "Finish Shape",
                                palette.shrinkProtect,
                                hasDoc
                            ) { state.finishPolygonOrArea() }
                        }
                        RibbonToolButton(Icons.Rounded.Comment, "Comments", palette.scanCreate, hasDoc) {
                            state.refreshComments()
                            state.openToolInInspector(DesktopToolId.COMMENTS_MANAGER)
                        }
                        RibbonToolButton(Icons.Rounded.DynamicForm, "Fillable Forms", palette.signCoral, hasDoc, tooltip = "Fill or create fillable form fields") {
                            state.inspectActiveForms()
                            state.openToolInInspector(DesktopToolId.FORMS_DESIGNER)
                        }
                        val pendingCount = state.pendingTextEdits.size + state.pendingMarkups.size +
                            state.pendingInkStrokes.size +
                            state.pendingShapes.size + state.pendingStickyNotes.size +
                            state.pendingAnnotations.size + state.pendingRedactions.values.sumOf { it.size }
                        if (pendingCount > 0 && doc != null) {
                            Spacer(Modifier.width(6.dp))
                            Button(onClick = { onSaveAnnotatedClick(File(doc.uriString)) }) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Apply & Save ($pendingCount)")
                            }
                        }
                    }

                    RibbonTab.ORGANIZE -> {
                        RibbonToolButton(
                            Icons.Rounded.GridView,
                            "Page Grid",
                            palette.combineArrange,
                            hasDoc,
                            active = state.isVisualPageGridOpen
                        ) {
                            state.initOrganizerPages()
                            state.isVisualPageGridOpen = !state.isVisualPageGridOpen
                        }
                        RibbonToolButton(Icons.Rounded.MergeType, "Combine PDFs", palette.combineArrange, true) {
                            state.openToolInInspector(DesktopToolId.MERGE)
                        }
                        RibbonToolButton(Icons.AutoMirrored.Rounded.CallSplit, "Split PDF", palette.combineArrange, hasDoc, tooltip = "Extract pages or split into single pages") {
                            state.openToolInInspector(DesktopToolId.SPLIT_EXTRACT)
                        }
                        RibbonToolButton(Icons.Rounded.DeleteOutline, "Delete Page", palette.signCoral, hasDoc && (doc?.pageCount ?: 0) > 1, tooltip = "Delete active page (Del)") {
                            state.deleteCurrentPage()
                        }
                        RibbonToolButton(Icons.Rounded.Crop, "Crop & Resize", palette.combineArrange, hasDoc, tooltip = "Crop margins or make all pages A4 size") {
                            state.openToolInInspector(DesktopToolId.CROP_TRIM)
                        }
                        RibbonToolButton(Icons.Rounded.LayersClear, "Lock Edits", palette.shrinkProtect, hasDoc, tooltip = "Make forms & signatures uneditable (Flatten)") {
                            state.openToolInInspector(DesktopToolId.CROP_TRIM)
                        }
                        RibbonDivider(borderColor)
                        RibbonToolButton(Icons.Rounded.WaterDrop, "Watermark", palette.combineArrange, hasDoc) {
                            state.openToolInInspector(DesktopToolId.WATERMARK_NUMBERS)
                        }
                        RibbonToolButton(Icons.Rounded.FormatListNumbered, "Headers & Legal #", palette.combineArrange, hasDoc, tooltip = "Headers, footers, page numbers, and legal numbering (Bates)") {
                            state.openToolInInspector(DesktopToolId.WATERMARK_NUMBERS)
                        }
                    }

                    RibbonTab.CONVERT_OCR -> {
                        RibbonToolButton(Icons.Rounded.DocumentScanner, "Recognize Text", palette.textViolet, hasDoc, tooltip = "Make scanned PDFs searchable (OCR)") {
                            state.refreshInstalledOcrPacks()
                            state.openToolInInspector(DesktopToolId.OCR_SEARCHABLE)
                        }
                        RibbonToolButton(Icons.Rounded.TableChart, "Export Office", palette.textViolet, hasDoc) {
                            state.openToolInInspector(DesktopToolId.EXTRACT_CONVERT)
                        }
                        RibbonToolButton(Icons.Rounded.Image, "PDF to Images", palette.textViolet, hasDoc) {
                            state.openToolInInspector(DesktopToolId.PDF_TO_IMAGES)
                        }
                        RibbonDivider(borderColor)
                        RibbonToolButton(Icons.Rounded.ContentPaste, "Office/Clip->PDF", palette.scanCreate, true) {
                            state.openToolInInspector(DesktopToolId.OFFICE_TO_PDF)
                        }
                        RibbonToolButton(Icons.Rounded.PhotoLibrary, "Photos to PDF", palette.scanCreate, true) {
                            state.openToolInInspector(DesktopToolId.IMAGES_TO_PDF)
                        }
                        RibbonToolButton(Icons.Rounded.EditNote, "Create PDF", palette.scanCreate, true) {
                            state.openToolInInspector(DesktopToolId.CREATE_PDF)
                        }
                    }

                    RibbonTab.PROTECT_BATCH -> {
                        RibbonToolButton(Icons.Rounded.Compress, "Shrink Size", palette.shrinkProtect, hasDoc) {
                            state.openToolInInspector(DesktopToolId.COMPRESS)
                        }
                        RibbonToolButton(Icons.Rounded.Lock, "Password Protect", palette.shrinkProtect, hasDoc, tooltip = "Strong 256-bit encryption (AES-256)") {
                            state.openToolInInspector(DesktopToolId.LOCK_UNLOCK)
                        }
                        RibbonToolButton(Icons.Rounded.CleaningServices, "Clean & Archive", palette.shrinkProtect, hasDoc, tooltip = "Remove hidden data or convert to Long-Term Archive (PDF/A)") {
                            state.openToolInInspector(DesktopToolId.METADATA_PDFA_REPAIR)
                        }
                        RibbonToolButton(Icons.Rounded.AutoFixHigh, "Repair PDF", palette.shrinkProtect, hasDoc) {
                            state.openToolInInspector(DesktopToolId.METADATA_PDFA_REPAIR)
                        }
                        RibbonDivider(borderColor)
                        RibbonToolButton(Icons.AutoMirrored.Rounded.CompareArrows, "Compare PDFs", palette.textViolet, hasDoc) {
                            state.openToolInInspector(DesktopToolId.COMPARE_PDFS)
                        }
                        RibbonToolButton(Icons.Rounded.VerifiedUser, "Certificate Sign", palette.signCoral, hasDoc, tooltip = "Digital Certificate Sign (.pfx / .p12)") {
                            state.openToolInInspector(DesktopToolId.X509_SIGN)
                        }
                        RibbonToolButton(Icons.Rounded.QrCode2, "QR Studio", palette.scanCreate, true) {
                            state.openToolInInspector(DesktopToolId.QR_STUDIO)
                        }
                        RibbonToolButton(Icons.Rounded.Build, "Batch Process", palette.shrinkProtect, true, tooltip = "Run tools across entire folders") {
                            state.openToolInInspector(DesktopToolId.BATCH_WIZARD)
                        }
                        RibbonToolButton(Icons.Rounded.PlayArrow, "Workflows", palette.textViolet, hasDoc, tooltip = "Automated multi-step workflows (Macros)") {
                            state.openToolInInspector(DesktopToolId.MACRO_CHAINS)
                        }
                    }

                    RibbonTab.SETTINGS -> {
                        RibbonToolButton(
                            Icons.Rounded.DarkMode,
                            "Theme: ${state.themeMode.label}",
                            palette.slateNeutral,
                            true
                        ) { state.cycleTheme() }
                        RibbonToolButton(
                            Icons.Rounded.LockOpen,
                            if (state.windowsHelloLockEnabled) "Hello Lock: On" else "Hello Lock: Off",
                            palette.shrinkProtect,
                            true,
                            active = state.windowsHelloLockEnabled
                        ) { state.toggleWindowsHelloLock() }
                        RibbonToolButton(
                            Icons.Rounded.CleaningServices,
                            "Clear Cache",
                            palette.slateNeutral,
                            true
                        ) { state.clearTemporaryCache() }
                        RibbonToolButton(
                            Icons.Rounded.Update,
                            "Check Updates",
                            palette.combineArrange,
                            true
                        ) { state.checkForUpdates() }
                        RibbonDivider(borderColor)
                        RibbonToolButton(
                            Icons.Rounded.Email,
                            "Feedback",
                            palette.scanCreate,
                            true
                        ) { state.openFeedbackEmail() }
                        RibbonToolButton(
                            Icons.Rounded.Security,
                            "Privacy",
                            palette.shrinkProtect,
                            true
                        ) { state.activeLegalDialog = com.sumeshnandha.pdfstudio.desktop.LegalDialogType.PRIVACY }
                        RibbonToolButton(
                            Icons.Rounded.Info,
                            "About",
                            palette.textViolet,
                            true
                        ) { state.activeLegalDialog = com.sumeshnandha.pdfstudio.desktop.LegalDialogType.ABOUT }
                        RibbonToolButton(
                            Icons.Rounded.Add,
                            "All Settings",
                            palette.slateNeutral,
                            true
                        ) {
                            state.activeTool = null
                            state.inspectorSection = InspectorSection.TOOL_OPTIONS
                            state.showRightInspector = true
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = borderColor)
    }
}

@Composable
private fun RibbonDivider(borderColor: Color) {
    VerticalDivider(
        modifier = Modifier.height(36.dp).padding(horizontal = 4.dp),
        color = borderColor
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RibbonToolButton(
    icon: ImageVector,
    label: String,
    pair: ToolFamilyPair,
    enabled: Boolean,
    active: Boolean = false,
    tooltip: String = label,
    onClick: () -> Unit
) {
    val bg = when {
        active -> MaterialTheme.colorScheme.primaryContainer
        else -> Color.Transparent
    }
    val alpha = if (enabled) 1f else 0.38f

    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = { PlainTooltip { Text(tooltip) } },
        state = rememberTooltipState()
    ) {
        Surface(
            color = bg,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxHeight()
                .clip(RoundedCornerShape(8.dp))
                .clickable(enabled = enabled, onClick = onClick)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(pair.container.copy(alpha = alpha)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = pair.accent.copy(alpha = alpha),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
