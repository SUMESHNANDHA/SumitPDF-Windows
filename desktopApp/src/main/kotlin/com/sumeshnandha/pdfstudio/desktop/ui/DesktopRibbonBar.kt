package com.sumeshnandha.pdfstudio.desktop.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.Undo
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
import androidx.compose.material.icons.rounded.PanTool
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
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SquareFoot
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VerticalSplit
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

@OptIn(ExperimentalMaterial3Api::class)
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

                // Simple | Advanced Mode Toggle
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier.padding(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(true to "Simple", false to "Advanced").forEach { (simple, label) ->
                            val activeMode = state.isSimpleMode == simple
                            Surface(
                                color = if (activeMode) MaterialTheme.colorScheme.surface else Color.Transparent,
                                shape = RoundedCornerShape(4.dp),
                                border = if (activeMode) BorderStroke(1.dp, borderColor) else null,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable { state.updateSimpleMode(simple) }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (activeMode) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (activeMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.width(6.dp))

                // Light | Dark 2-State Theme Toggle
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier.padding(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        com.sumeshnandha.pdfstudio.domain.model.AppThemeMode.entries.forEach { mode ->
                            val activeMode = state.themeMode == mode
                            Surface(
                                color = if (activeMode) MaterialTheme.colorScheme.surface else Color.Transparent,
                                shape = RoundedCornerShape(4.dp),
                                border = if (activeMode) BorderStroke(1.dp, borderColor) else null,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable { state.setTheme(mode) }
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (activeMode) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (activeMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                val leftTooltipState = rememberTooltipState()
                val rightTooltipState = rememberTooltipState()
                TooltipBox(
                    positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                    tooltip = { PlainTooltip { Text("Toggle Left Navigation Pane") } },
                    state = leftTooltipState
                ) {
                    IconButton(onClick = { state.showLeftRail = !state.showLeftRail }, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ViewSidebar,
                            contentDescription = "Toggle Left Navigation Pane",
                            tint = if (state.showLeftRail) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                TooltipBox(
                    positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                    tooltip = { PlainTooltip { Text("Toggle Right Inspector Pane") } },
                    state = rightTooltipState
                ) {
                    IconButton(onClick = { state.showRightInspector = !state.showRightInspector }, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ViewSidebar,
                            contentDescription = "Toggle Right Inspector Pane",
                            tint = if (state.showRightInspector) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = borderColor)

        // Row 2: Contextual Tool Ribbon Strip with Fluent Groups
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().height(76.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                when (state.activeRibbonTab) {
                    RibbonTab.HOME -> {
                        RibbonGroup("File", borderColor, showDivider = hasDoc || !state.isHomeTabActive) {
                            RibbonToolButton(Icons.Rounded.FolderOpen, "Open", palette.scanCreate, true, tooltip = "Open PDF (Ctrl+O)", onClick = onOpenFileClick)
                            if (hasDoc || !state.isHomeTabActive) {
                                RibbonToolButton(Icons.Rounded.SaveAs, "Save As", palette.scanCreate, hasDoc, tooltip = "Save PDF As (Ctrl+Shift+S)", onClick = onSaveAsClick)
                                RibbonToolButton(Icons.Rounded.Print, "Print", palette.slateNeutral, hasDoc, tooltip = "Print PDF (Ctrl+P)") { state.printActive() }
                            }
                        }
                        if (hasDoc || !state.isHomeTabActive) {
                            RibbonGroup("View", borderColor) {
                                RibbonToolButton(
                                    Icons.Rounded.PanTool,
                                    "Hand",
                                    palette.slateNeutral,
                                    hasDoc,
                                    active = state.overlayMode == CanvasOverlayMode.HAND,
                                    tooltip = "Drag to pan page"
                                ) { state.overlayMode = CanvasOverlayMode.HAND }
                                RibbonToolButton(
                                    Icons.Rounded.NearMe,
                                    "Select",
                                    palette.slateNeutral,
                                    hasDoc,
                                    active = state.overlayMode == CanvasOverlayMode.NONE,
                                    tooltip = "Drag to select text"
                                ) { state.overlayMode = CanvasOverlayMode.NONE }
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
                                    "Dark Page",
                                    palette.textViolet,
                                    hasDoc,
                                    active = doc?.isNightFilter == true,
                                    tooltip = "Invert page colors for comfortable night reading"
                                ) { state.toggleNightFilter() }
                                RibbonToolButton(
                                    Icons.Rounded.Description,
                                    "Easy Read",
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
                                    "Full Screen (F11)",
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
                            }
                        }
                        RibbonGroup("Tools", borderColor, showDivider = false) {
                            if (hasDoc || !state.isHomeTabActive) {
                                RibbonToolButton(Icons.Rounded.Search, "Find", palette.textViolet, hasDoc, tooltip = "Find Text in PDF (Ctrl+F)") {
                                    state.inspectorSection = InspectorSection.SEARCH
                                    state.showRightInspector = true
                                }
                            }
                            RibbonToolButton(Icons.Rounded.MergeType, "Merge PDFs", palette.combineArrange, true) {
                                state.openToolInInspector(DesktopToolId.MERGE)
                            }
                            if (hasDoc || !state.isHomeTabActive) {
                                RibbonToolButton(Icons.Rounded.Compress, "Compress PDF", palette.shrinkProtect, hasDoc) {
                                    state.openToolInInspector(DesktopToolId.COMPRESS)
                                }
                            }
                        }
                    }

                    RibbonTab.COMMENT_EDIT -> {
                        RibbonToolButton(
                            Icons.Rounded.PanTool,
                            "Hand",
                            palette.slateNeutral,
                            hasDoc,
                            active = hasDoc && state.overlayMode == CanvasOverlayMode.HAND,
                            tooltip = "Drag to pan page"
                        ) { state.overlayMode = CanvasOverlayMode.HAND }
                        RibbonToolButton(
                            Icons.Rounded.NearMe,
                            "Select",
                            palette.slateNeutral,
                            hasDoc,
                            active = hasDoc && state.overlayMode == CanvasOverlayMode.NONE,
                            tooltip = "Select text or move annotations"
                        ) { state.overlayMode = CanvasOverlayMode.NONE }
                        RibbonDivider(borderColor)
                        RibbonToolButton(
                            Icons.Rounded.TextFields,
                            "Add Text",
                            palette.signCoral,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.TEXT_NOTE,
                            tooltip = "Click anywhere on page to type text"
                        ) {
                            state.overlayMode = CanvasOverlayMode.TEXT_NOTE
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        RibbonToolButton(
                            Icons.Rounded.Highlight,
                            "Highlight",
                            palette.scanCreate,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.HIGHLIGHT,
                            tooltip = "Drag to highlight text"
                        ) {
                            state.overlayMode = CanvasOverlayMode.HIGHLIGHT
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        RibbonToolButton(
                            Icons.Rounded.Draw,
                            "Pencil",
                            palette.signCoral,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.INK_PENCIL,
                            tooltip = "Freehand ink drawing"
                        ) {
                            state.overlayMode = CanvasOverlayMode.INK_PENCIL
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        RibbonToolButton(
                            Icons.Rounded.Verified,
                            "Stamp / Sign",
                            palette.signCoral,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.STAMP || state.overlayMode == CanvasOverlayMode.SIGNATURE_IMAGE,
                            tooltip = "Place stamp or signature"
                        ) {
                            state.refreshSignatures()
                            state.overlayMode = CanvasOverlayMode.STAMP
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        RibbonToolButton(
                            Icons.AutoMirrored.Rounded.StickyNote2,
                            "Sticky Note",
                            palette.scanCreate,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.STICKY_NOTE,
                            tooltip = "Add a sticky note comment"
                        ) {
                            state.overlayMode = CanvasOverlayMode.STICKY_NOTE
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        RibbonToolButton(
                            Icons.Rounded.Security,
                            "True Redact",
                            palette.shrinkProtect,
                            hasDoc,
                            active = state.overlayMode == CanvasOverlayMode.REDACT_BOX,
                            tooltip = "Permanently black out and strip content"
                        ) {
                            state.overlayMode = CanvasOverlayMode.REDACT_BOX
                            state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
                        }
                        if (!state.isSimpleMode) {
                            RibbonDivider(borderColor)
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
                                Icons.Rounded.CleaningServices,
                                "Eraser",
                                palette.slateNeutral,
                                hasDoc,
                                active = state.overlayMode == CanvasOverlayMode.INK_ERASER
                            ) { state.overlayMode = CanvasOverlayMode.INK_ERASER }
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
                            RibbonToolButton(Icons.Rounded.Comment, "Comments", palette.scanCreate, hasDoc) {
                                state.refreshComments()
                                state.openToolInInspector(DesktopToolId.COMMENTS_MANAGER)
                            }
                            var betaMenuOpen by remember { mutableStateOf(false) }
                            val isBetaMode = state.overlayMode == CanvasOverlayMode.SHAPE_POLYGON ||
                                state.overlayMode == CanvasOverlayMode.SHAPE_CLOUD ||
                                state.overlayMode == CanvasOverlayMode.MEASURE_DISTANCE ||
                                state.overlayMode == CanvasOverlayMode.MEASURE_AREA
                            Box {
                                RibbonToolButton(
                                    Icons.Rounded.MoreHoriz,
                                    "More (Beta)",
                                    palette.slateNeutral,
                                    hasDoc,
                                    active = isBetaMode,
                                    tooltip = "Experimental shapes, measurement & fillable forms"
                                ) { betaMenuOpen = true }
                                DropdownMenu(
                                    expanded = betaMenuOpen,
                                    onDismissRequest = { betaMenuOpen = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Polygon (Beta)") },
                                        leadingIcon = { Icon(Icons.Rounded.Pentagon, contentDescription = null) },
                                        onClick = {
                                            state.overlayMode = CanvasOverlayMode.SHAPE_POLYGON
                                            betaMenuOpen = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Cloud (Beta)") },
                                        leadingIcon = { Icon(Icons.Rounded.Cloud, contentDescription = null) },
                                        onClick = {
                                            state.overlayMode = CanvasOverlayMode.SHAPE_CLOUD
                                            betaMenuOpen = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Measure Distance (Beta)") },
                                        leadingIcon = { Icon(Icons.Rounded.Straighten, contentDescription = null) },
                                        onClick = {
                                            state.overlayMode = CanvasOverlayMode.MEASURE_DISTANCE
                                            betaMenuOpen = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Measure Area (Beta)") },
                                        leadingIcon = { Icon(Icons.Rounded.SquareFoot, contentDescription = null) },
                                        onClick = {
                                            state.overlayMode = CanvasOverlayMode.MEASURE_AREA
                                            betaMenuOpen = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Fillable Forms (Beta)") },
                                        leadingIcon = { Icon(Icons.Rounded.DynamicForm, contentDescription = null) },
                                        onClick = {
                                            state.inspectActiveForms()
                                            state.openToolInInspector(DesktopToolId.FORMS_DESIGNER)
                                            betaMenuOpen = false
                                        }
                                    )
                                }
                            }
                            if (state.activePolygonPoints.size >= 3) {
                                RibbonToolButton(
                                    Icons.Rounded.CheckCircle,
                                    "Finish Shape",
                                    palette.shrinkProtect,
                                    hasDoc
                                ) { state.finishPolygonOrArea() }
                            }
                        }
                        val pendingCount = state.pendingTextEdits.size + state.pendingMarkups.size +
                            state.pendingInkStrokes.size +
                            state.pendingShapes.size + state.pendingStickyNotes.size +
                            state.pendingAnnotations.size + state.pendingRedactions.values.sumOf { it.size }
                        if (pendingCount > 0 && doc != null) {
                            RibbonToolButton(
                                Icons.AutoMirrored.Rounded.Undo,
                                "Undo",
                                palette.slateNeutral,
                                true,
                                tooltip = "Undo last edit (Ctrl+Z)"
                            ) { state.undoLastPendingEdit() }
                            Spacer(Modifier.width(6.dp))
                            Button(
                                onClick = { onSaveAnnotatedClick(File(doc.uriString)) },
                                shape = RoundedCornerShape(6.dp)
                            ) {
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
                        RibbonToolButton(Icons.Rounded.MergeType, "Merge PDFs", palette.combineArrange, true) {
                            state.openToolInInspector(DesktopToolId.MERGE)
                        }
                        RibbonToolButton(Icons.AutoMirrored.Rounded.CallSplit, "Split PDF", palette.combineArrange, true, tooltip = "Extract pages or split into single pages") {
                            state.openToolInInspector(DesktopToolId.SPLIT_EXTRACT)
                        }
                        RibbonToolButton(Icons.Rounded.DeleteOutline, "Delete Page", palette.signCoral, hasDoc && (doc?.pageCount ?: 0) > 1, tooltip = "Delete active page (Del)") {
                            state.deleteCurrentPage()
                        }
                        RibbonToolButton(Icons.Rounded.Crop, "Crop & Resize", palette.combineArrange, true, tooltip = "Crop margins or make all pages A4 size") {
                            state.openToolInInspector(DesktopToolId.CROP_TRIM)
                        }
                        if (!state.isSimpleMode) {
                            RibbonToolButton(Icons.Rounded.LayersClear, "Lock Edits", palette.shrinkProtect, true, tooltip = "Make forms & signatures uneditable (Flatten)") {
                                state.openToolInInspector(DesktopToolId.CROP_TRIM)
                            }
                        }
                        RibbonDivider(borderColor)
                        RibbonToolButton(Icons.Rounded.WaterDrop, "Watermark", palette.combineArrange, true) {
                            state.openToolInInspector(DesktopToolId.WATERMARK_NUMBERS)
                        }
                        if (!state.isSimpleMode) {
                            RibbonToolButton(Icons.Rounded.FormatListNumbered, "Headers & Legal #", palette.combineArrange, true, tooltip = "Headers, footers, page numbers, and legal numbering (Bates)") {
                                state.openToolInInspector(DesktopToolId.WATERMARK_NUMBERS)
                            }
                        }
                    }

                    RibbonTab.CONVERT_OCR -> {
                        RibbonGroup("Export", borderColor) {
                            RibbonToolButton(Icons.Rounded.DocumentScanner, "Make Scans Searchable", palette.textViolet, true, tooltip = "Recognize text in scanned PDFs (OCR)") {
                                state.refreshInstalledOcrPacks()
                                state.openToolInInspector(DesktopToolId.OCR_SEARCHABLE)
                            }
                            RibbonToolButton(Icons.Rounded.TableChart, "Convert PDF", palette.textViolet, true, tooltip = "Export to Word, Excel, CSV & Text") {
                                state.openToolInInspector(DesktopToolId.EXTRACT_CONVERT)
                            }
                            RibbonToolButton(Icons.Rounded.Image, "PDF to Images", palette.textViolet, true, tooltip = "Save pages as PNG or JPG") {
                                state.openToolInInspector(DesktopToolId.PDF_TO_IMAGES)
                            }
                        }
                        RibbonGroup("Create", borderColor, showDivider = false) {
                            RibbonToolButton(Icons.Rounded.ContentPaste, "Files & Clipboard to PDF", palette.scanCreate, true) {
                                state.openToolInInspector(DesktopToolId.OFFICE_TO_PDF)
                            }
                            RibbonToolButton(Icons.Rounded.PhotoLibrary, "Photos to PDF", palette.scanCreate, true) {
                                state.openToolInInspector(DesktopToolId.IMAGES_TO_PDF)
                            }
                            RibbonToolButton(Icons.Rounded.EditNote, "Create Blank PDF", palette.scanCreate, true) {
                                state.openToolInInspector(DesktopToolId.CREATE_PDF)
                            }
                        }
                    }

                    RibbonTab.PROTECT_BATCH -> {
                        RibbonGroup("Protect", borderColor, showDivider = !state.isSimpleMode) {
                            RibbonToolButton(Icons.Rounded.Compress, "Compress PDF", palette.shrinkProtect, true, tooltip = "Reduce file size (KB / MB)") {
                                state.openToolInInspector(DesktopToolId.COMPRESS)
                            }
                            RibbonToolButton(Icons.Rounded.Lock, "Lock / Unlock PDF", palette.shrinkProtect, true, tooltip = "Add or remove a PDF password (AES-256)") {
                                state.openToolInInspector(DesktopToolId.LOCK_UNLOCK)
                            }
                            RibbonToolButton(Icons.Rounded.CleaningServices, "Clean & Archive", palette.shrinkProtect, true, tooltip = "Remove hidden data & archive (PDF/A)") {
                                state.openToolInInspector(DesktopToolId.METADATA_PDFA_REPAIR)
                            }
                            if (!state.isSimpleMode) {
                                RibbonToolButton(Icons.Rounded.AutoFixHigh, "Repair Damaged PDF", palette.shrinkProtect, true, tooltip = "Fix corrupted or unreadable files") {
                                    state.openToolInInspector(DesktopToolId.METADATA_PDFA_REPAIR)
                                }
                            }
                        }
                        if (!state.isSimpleMode) {
                            RibbonGroup("Tools", borderColor, showDivider = false) {
                                RibbonToolButton(Icons.AutoMirrored.Rounded.CompareArrows, "Compare Two PDFs", palette.textViolet, true, tooltip = "Highlight differences side-by-side") {
                                    state.openToolInInspector(DesktopToolId.COMPARE_PDFS)
                                }
                                RibbonToolButton(Icons.Rounded.VerifiedUser, "Certificate Sign", palette.signCoral, true, tooltip = "Digital Certificate Sign (.pfx / .p12)") {
                                    state.openToolInInspector(DesktopToolId.X509_SIGN)
                                }
                                RibbonToolButton(Icons.Rounded.QrCode2, "QR Code Studio", palette.scanCreate, true, tooltip = "Generate offline QR images") {
                                    state.openToolInInspector(DesktopToolId.QR_STUDIO)
                                }
                                RibbonToolButton(Icons.Rounded.Build, "Batch Process", palette.shrinkProtect, true, tooltip = "Run tools on entire folders") {
                                    state.openToolInInspector(DesktopToolId.BATCH_WIZARD)
                                }
                                RibbonToolButton(Icons.Rounded.PlayArrow, "Automated Workflows", palette.textViolet, true, tooltip = "Run multi-step automated sequences") {
                                    state.openToolInInspector(DesktopToolId.MACRO_CHAINS)
                                }
                            }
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
                            Icons.Rounded.Settings,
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
private fun RibbonGroup(
    label: String,
    borderColor: Color,
    showDivider: Boolean = true,
    content: @Composable () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxHeight()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxHeight()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                content()
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        if (showDivider) {
            RibbonDivider(borderColor)
        }
    }
}

@Composable
private fun RibbonDivider(borderColor: Color) {
    VerticalDivider(
        modifier = Modifier.height(48.dp).padding(horizontal = 6.dp),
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
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier
                .fillMaxHeight()
                .clip(RoundedCornerShape(6.dp))
                .clickable(enabled = enabled, onClick = onClick)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(pair.container.copy(alpha = alpha)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = pair.accent.copy(alpha = alpha),
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(Modifier.height(2.dp))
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
