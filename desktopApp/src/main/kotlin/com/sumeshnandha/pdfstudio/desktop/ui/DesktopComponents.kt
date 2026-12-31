package com.sumeshnandha.pdfstudio.desktop.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NavigateBefore
import androidx.compose.material.icons.rounded.NavigateNext
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.SaveAs
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewSidebar
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sumeshnandha.pdfstudio.desktop.CanvasOverlayMode
import com.sumeshnandha.pdfstudio.desktop.DesktopWorkspaceState
import com.sumeshnandha.pdfstudio.desktop.InspectorSection
import com.sumeshnandha.pdfstudio.desktop.LeftRailTab
import com.sumeshnandha.pdfstudio.desktop.TabDocumentState
import com.sumeshnandha.pdfstudio.domain.model.MarkupType
import com.sumeshnandha.pdfstudio.domain.model.NormalizedPoint
import com.sumeshnandha.pdfstudio.domain.model.ShapeKind
import com.sumeshnandha.pdfstudio.ui.theme.LocalBorderColor
import com.sumeshnandha.pdfstudio.ui.theme.LocalToolPalette
import com.sumeshnandha.pdfstudio.ui.theme.ToolFamilyPair
import java.io.File
import kotlin.math.roundToInt

@Composable
fun TopWorkstationBar(
    state: DesktopWorkspaceState,
    onOpenFileClick: () -> Unit,
    onSaveAsClick: () -> Unit
) {
    val borderColor = LocalBorderColor.current
    val doc = state.activeDoc

    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().height(52.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(onClick = { state.showLeftRail = !state.showLeftRail }) {
                Icon(Icons.Rounded.ViewSidebar, contentDescription = "Toggle Left Rail")
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "S",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = "SumitPDF",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            ToolbarActionButton(
                icon = Icons.Rounded.FolderOpen,
                label = "Open",
                onClick = onOpenFileClick
            )
            ToolbarActionButton(
                icon = Icons.Rounded.SaveAs,
                label = "Save As",
                enabled = doc != null && !doc.isPasswordProtected,
                onClick = onSaveAsClick
            )
            ToolbarActionButton(
                icon = Icons.Rounded.Print,
                label = "Print",
                enabled = doc != null && !doc.isPasswordProtected,
                onClick = { state.printActive() }
            )

            VerticalDivider(
                modifier = Modifier.height(24.dp).padding(horizontal = 6.dp),
                color = borderColor
            )

            ToolbarActionButton(
                icon = Icons.AutoMirrored.Rounded.RotateRight,
                label = "Rotate",
                enabled = doc != null && !doc.isPasswordProtected,
                onClick = { state.rotate90() }
            )
            ToolbarActionButton(
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                label = if (doc?.isBookSpread == true) "Spread On" else "Spread",
                enabled = doc != null && !doc.isPasswordProtected,
                highlighted = doc?.isBookSpread == true,
                onClick = { state.toggleBookSpread() }
            )
            ToolbarActionButton(
                icon = Icons.Rounded.DarkMode,
                label = "Night",
                enabled = doc != null && !doc.isPasswordProtected,
                highlighted = doc?.isNightFilter == true,
                onClick = { state.toggleNightFilter() }
            )
            ToolbarActionButton(
                icon = Icons.Rounded.BookmarkAdd,
                label = "Bookmark",
                enabled = doc != null && !doc.isPasswordProtected,
                onClick = { state.addBookmarkForCurrentPage() }
            )

            Spacer(Modifier.weight(1f))

            state.statusMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }

            TextButton(onClick = { state.cycleTheme() }) {
                Text(
                    text = state.themeMode.label,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            IconButton(onClick = { state.showRightInspector = !state.showRightInspector }) {
                Icon(Icons.Rounded.ViewSidebar, contentDescription = "Toggle Inspector")
            }
        }
    }
    HorizontalDivider(color = borderColor)
}

@Composable
private fun ToolbarActionButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean = true,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    val bg = if (highlighted) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val fg = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        highlighted -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(17.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = fg)
        }
    }
}

@Composable
fun TabStripBar(state: DesktopWorkspaceState) {
    val tabs by state.tabsManager.tabs.collectAsState()
    val activeUri by state.tabsManager.activeUri.collectAsState()
    val borderColor = LocalBorderColor.current

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().height(36.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Pinned Home / All Tools Tab
            val homeSelected = state.isHomeTabActive
            Surface(
                color = if (homeSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                border = if (homeSelected) BorderStroke(1.dp, borderColor) else null,
                modifier = Modifier
                    .height(30.dp)
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .clickable { state.selectHomeTab() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Home / Tools",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (homeSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (homeSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            tabs.forEach { tab ->
                val selected = !state.isHomeTabActive && tab.uriString == activeUri
                Surface(
                    color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                    border = if (selected) BorderStroke(1.dp, borderColor) else null,
                    modifier = Modifier
                        .height(32.dp)
                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .clickable { state.selectTab(tab.uriString) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Description,
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        val hasUnsaved = tab.uriString == activeUri && state.hasPendingEdits()
                        Text(
                            text = if (hasUnsaved) "• ${tab.title}" else tab.title,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.width(140.dp)
                        )
                        IconButton(
                            onClick = { state.closeTab(tab.uriString) },
                            modifier = Modifier.size(18.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Close Tab",
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
    HorizontalDivider(color = borderColor)
}

@Composable
fun LeftDocumentRail(state: DesktopWorkspaceState) {
    val borderColor = LocalBorderColor.current
    val doc = state.activeDoc

    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.width(284.dp).fillMaxHeight()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                LeftRailTab.entries.forEach { tab ->
                    val selected = state.leftRailTab == tab
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { state.leftRailTab = tab }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                maxLines = 1,
                                softWrap = false,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = borderColor)

            if (doc == null || doc.isPasswordProtected) {
                Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Open a PDF to browse pages, contents, and bookmarks.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                when (state.leftRailTab) {
                    LeftRailTab.THUMBNAILS -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(doc.pageCount) { pageIdx ->
                                LaunchedEffect(doc.uriString, pageIdx, doc.rotationDegrees) {
                                    state.requestThumbnail(doc.uriString, pageIdx)
                                }
                                val thumb = state.thumbnailCache["${doc.uriString}#$pageIdx"]
                                val isCurrent = pageIdx == doc.currentPage
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(
                                            width = if (isCurrent) 2.dp else 1.dp,
                                            color = if (isCurrent) MaterialTheme.colorScheme.primary else borderColor,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { state.goToPage(pageIdx) }
                                        .padding(6.dp)
                                ) {
                                    if (thumb != null) {
                                        Image(
                                            bitmap = thumb,
                                            contentDescription = "Page ${pageIdx + 1}",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxWidth().aspectRatio(0.75f)
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(0.75f)
                                                .background(MaterialTheme.colorScheme.surfaceVariant),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("${pageIdx + 1}", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Page ${pageIdx + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    LeftRailTab.OUTLINE -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            var newTocTitle by remember { mutableStateOf("") }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = newTocTitle,
                                    onValueChange = { newTocTitle = it },
                                    placeholder = { Text("Add to Table of Contents...") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = {
                                    if (newTocTitle.isNotBlank()) {
                                        state.addTocBookmark(newTocTitle.trim())
                                        newTocTitle = ""
                                    }
                                }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Add TOC Bookmark")
                                }
                            }
                            HorizontalDivider(color = borderColor)
                            if (doc.outline.isEmpty()) {
                                Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        "No Table of Contents embedded in this PDF.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    items(doc.outline) { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { state.goToPage(item.pageIndex) }
                                                .padding(start = (8 + item.level * 12).dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "${item.pageIndex + 1}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    LeftRailTab.BOOKMARKS -> {
                        val bookmarks = state.bookmarksByUri[doc.uriString].orEmpty()
                        if (bookmarks.isEmpty()) {
                            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    "Click Bookmark in the top bar to save pages here.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(bookmarks, key = { it.id }) { bm ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth().clickable { state.goToPage(bm.pageIndex) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(bm.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                            IconButton(
                                                onClick = { state.removeBookmark(bm) },
                                                modifier = Modifier.size(20.dp)
                                            ) {
                                                Icon(Icons.Rounded.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    LeftRailTab.LAYERS -> {
                        if (state.activeLayers.isEmpty()) {
                            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                                Text("Show or hide PDF layers — none found in this document.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(state.activeLayers) { layer ->
                                    OutlinedButton(
                                        onClick = { state.toggleLayerVisibility(layer.name, !layer.visible) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(if (layer.visible) "✓ ${layer.name}" else "Hidden: ${layer.name}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }

                    LeftRailTab.ATTACHMENTS -> {
                        if (state.activeAttachments.isEmpty()) {
                            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                                Text("No embedded attachments in this PDF.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(state.activeAttachments) { att ->
                                    OutlinedButton(
                                        onClick = {
                                            DesktopFileDialogs.saveFile("Save Attachment", att.name, att.name.substringAfterLast('.', ""))?.let {
                                                state.extractAttachment(att.name, it)
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("${att.name} (${formatBytes(att.sizeBytes)})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    VerticalDivider(color = borderColor)
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CenterPdfCanvas(
    state: DesktopWorkspaceState,
    onOpenFileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val doc = state.activeDoc
    val borderColor = LocalBorderColor.current
    var panOffset by remember(doc?.uriString, doc?.currentPage) { mutableStateOf(Offset.Zero) }

    val nightFilter = remember {
        ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    -1f, 0f, 0f, 0f, 255f,
                    0f, -1f, 0f, 0f, 255f,
                    0f, 0f, -1f, 0f, 255f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clipToBounds()
            .background(MaterialTheme.colorScheme.background)
            .onPointerEvent(PointerEventType.Scroll) { event ->
                val scrollDelta = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                if (event.keyboardModifiers.isCtrlPressed && doc != null) {
                    state.adjustZoom(if (scrollDelta < 0) 0.12f else -0.12f)
                }
            }
    ) {
        if (state.isLoadingPage) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                color = MaterialTheme.colorScheme.primary
            )
        }

        when {
            doc == null -> {
                EmptyWorkspaceDropZone(
                    state = state,
                    onOpenFileClick = onOpenFileClick,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            doc.isPasswordProtected -> {
                PasswordUnlockCard(
                    doc = doc,
                    onUnlock = { pwd -> state.openFile(File(doc.uriString), pwd) },
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            state.isReaderReflowMode -> {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .width(740.dp)
                        .fillMaxHeight()
                        .padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Easy Reading View — Page ${doc.currentPage + 1}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        HorizontalDivider(color = borderColor)
                        Text(
                            text = state.readerPageText,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 27.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            else -> {
                var activeInkPoints by remember(doc.currentPage) { mutableStateOf<List<NormalizedPoint>>(emptyList()) }
                var dragSelStart by remember(doc.currentPage) { mutableStateOf<NormalizedPoint?>(null) }
                var dragSelEnd by remember(doc.currentPage) { mutableStateOf<NormalizedPoint?>(null) }
                var dragBoxStart by remember(doc.currentPage) { mutableStateOf<NormalizedPoint?>(null) }
                var dragBoxEnd by remember(doc.currentPage) { mutableStateOf<NormalizedPoint?>(null) }
                val textMeasurer = rememberTextMeasurer()
                val dragBoxModes = setOf(
                    CanvasOverlayMode.HIGHLIGHT,
                    CanvasOverlayMode.UNDERLINE,
                    CanvasOverlayMode.STRIKETHROUGH,
                    CanvasOverlayMode.SQUIGGLY,
                    CanvasOverlayMode.SHAPE_RECT,
                    CanvasOverlayMode.SHAPE_OVAL,
                    CanvasOverlayMode.SHAPE_CALLOUT,
                    CanvasOverlayMode.SHAPE_CLOUD,
                    CanvasOverlayMode.SHAPE_ARROW,
                    CanvasOverlayMode.REDACT_BOX
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(doc.uriString, doc.zoomFactor, state.overlayMode) {
                            if (state.overlayMode == CanvasOverlayMode.HAND) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    panOffset += dragAmount
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .offset { IntOffset(panOffset.x.roundToInt(), panOffset.y.roundToInt()) }
                            .graphicsLayer {
                                scaleX = doc.zoomFactor
                                scaleY = doc.zoomFactor
                            }
                            .padding(24.dp)
                    ) {
                        state.primaryPageBitmap?.let { bmp ->
                            Surface(
                                shadowElevation = 4.dp,
                                border = BorderStroke(1.dp, borderColor),
                                color = Color.White
                            ) {
                                val ratio = bmp.width.toFloat() / bmp.height.toFloat().coerceAtLeast(1f)
                                Box(
                                    modifier = Modifier
                                        .height(680.dp)
                                        .aspectRatio(ratio)
                                        .pointerInput(state.overlayMode, doc.currentPage) {
                                            if (state.overlayMode == CanvasOverlayMode.HAND) {
                                                // Let outer HAND pan handler move the page
                                            } else if (state.overlayMode == CanvasOverlayMode.INK_PENCIL) {
                                                detectDragGestures(
                                                    onDragStart = { start ->
                                                        activeInkPoints = listOf(
                                                            NormalizedPoint(
                                                                (start.x / size.width.toFloat()).coerceIn(0f, 1f),
                                                                (start.y / size.height.toFloat()).coerceIn(0f, 1f)
                                                            )
                                                        )
                                                    },
                                                    onDrag = { change, _ ->
                                                        change.consume()
                                                        val pt = NormalizedPoint(
                                                            (change.position.x / size.width.toFloat()).coerceIn(0f, 1f),
                                                            (change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                                                        )
                                                        activeInkPoints = activeInkPoints + pt
                                                    },
                                                    onDragEnd = {
                                                        state.addInkStroke(activeInkPoints)
                                                        activeInkPoints = emptyList()
                                                    },
                                                    onDragCancel = { activeInkPoints = emptyList() }
                                                )
                                            } else if (state.overlayMode in dragBoxModes) {
                                                detectDragGestures(
                                                    onDragStart = { start ->
                                                        val pt = NormalizedPoint(
                                                            (start.x / size.width.toFloat()).coerceIn(0f, 1f),
                                                            (start.y / size.height.toFloat()).coerceIn(0f, 1f)
                                                        )
                                                        dragBoxStart = pt
                                                        dragBoxEnd = pt
                                                    },
                                                    onDrag = { change, _ ->
                                                        change.consume()
                                                        dragBoxEnd = NormalizedPoint(
                                                            (change.position.x / size.width.toFloat()).coerceIn(0f, 1f),
                                                            (change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                                                        )
                                                    },
                                                    onDragEnd = {
                                                        val s = dragBoxStart
                                                        val e = dragBoxEnd
                                                        dragBoxStart = null
                                                        dragBoxEnd = null
                                                        if (s != null && e != null) {
                                                            if (kotlin.math.abs(e.x - s.x) < 0.012f && kotlin.math.abs(e.y - s.y) < 0.012f) {
                                                                state.addCanvasOverlayAt(s.x, s.y)
                                                            } else {
                                                                state.addDragOverlayBox(s.x, s.y, e.x, e.y)
                                                            }
                                                        }
                                                    },
                                                    onDragCancel = {
                                                        dragBoxStart = null
                                                        dragBoxEnd = null
                                                    }
                                                )
                                            } else if (state.overlayMode == CanvasOverlayMode.SHAPE_POLYGON ||
                                                state.overlayMode == CanvasOverlayMode.MEASURE_PERIMETER ||
                                                state.overlayMode == CanvasOverlayMode.MEASURE_AREA
                                            ) {
                                                detectTapGestures(
                                                    onTap = { offset ->
                                                        val nx = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                                        val ny = (offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                                                        state.addCanvasOverlayAt(nx, ny)
                                                    },
                                                    onDoubleTap = {
                                                        if (state.activePolygonPoints.size >= 3) {
                                                            state.finishPolygonOrArea()
                                                        }
                                                    }
                                                )
                                            } else if (state.overlayMode != CanvasOverlayMode.NONE) {
                                                detectTapGestures { offset ->
                                                    val nx = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                                    val ny = (offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                                                    state.addCanvasOverlayAt(nx, ny)
                                                }
                                            } else {
                                                var resizing = false
                                                var lastTapId: String? = null
                                                var lastTapAtMs = 0L
                                                detectDragGestures(
                                                    onDragStart = { start ->
                                                        state.clearTextSelection()
                                                        val nx = (start.x / size.width.toFloat()).coerceIn(0f, 1f)
                                                        val ny = (start.y / size.height.toFloat()).coerceIn(0f, 1f)
                                                        state.selectOverlayAt(nx, ny)
                                                        val selId = state.selectedOverlayId
                                                        if (selId == null) {
                                                            lastTapId = null
                                                            val pt = NormalizedPoint(nx, ny)
                                                            dragSelStart = pt
                                                            dragSelEnd = pt
                                                        } else {
                                                            val now = System.currentTimeMillis()
                                                            if (selId == lastTapId && now - lastTapAtMs <= 420L) {
                                                                lastTapId = null
                                                                when {
                                                                    state.pendingTextEdits.any { it.id == selId } -> state.editTextOverlayById(selId)
                                                                    state.pendingStickyNotes.any { it.id == selId } -> state.editStickyNoteById(selId)
                                                                }
                                                            } else {
                                                                lastTapId = selId
                                                                lastTapAtMs = now
                                                            }
                                                            dragSelStart = null
                                                            dragSelEnd = null
                                                            val selSig = state.pendingAnnotations.filterIsInstance<com.sumeshnandha.pdfstudio.domain.model.PdfAnnotationItem.SignatureStamp>().firstOrNull { it.id == selId }
                                                            val selEdit = state.pendingTextEdits.firstOrNull { it.id == selId }
                                                            resizing = (selSig != null && kotlin.math.abs(nx - (selSig.normalizedX + selSig.normalizedWidth)) < 0.03f &&
                                                                kotlin.math.abs(ny - (selSig.normalizedY + selSig.normalizedHeight)) < 0.03f) ||
                                                                (selEdit != null && kotlin.math.abs(nx - (selEdit.normalizedX + selEdit.normalizedWidth)) < 0.03f &&
                                                                    kotlin.math.abs(ny - (selEdit.normalizedY + selEdit.normalizedHeight)) < 0.03f)
                                                        }
                                                    },
                                                    onDrag = { change, dragAmount ->
                                                        if (state.selectedOverlayId != null) {
                                                            change.consume()
                                                            val dx = dragAmount.x / size.width.toFloat()
                                                            val dy = dragAmount.y / size.height.toFloat()
                                                            if (resizing) {
                                                                state.resizeSelectedOverlayBy(dx, dy)
                                                            } else {
                                                                state.moveSelectedOverlayBy(dx, dy)
                                                            }
                                                        } else if (dragSelStart != null) {
                                                            change.consume()
                                                            dragSelEnd = NormalizedPoint(
                                                                (change.position.x / size.width.toFloat()).coerceIn(0f, 1f),
                                                                (change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                                                            )
                                                        }
                                                    },
                                                    onDragEnd = {
                                                        val s = dragSelStart
                                                        val e = dragSelEnd
                                                        dragSelStart = null
                                                        dragSelEnd = null
                                                        if (s != null && e != null) {
                                                            val left = minOf(s.x, e.x)
                                                            val top = minOf(s.y, e.y)
                                                            val right = maxOf(s.x, e.x)
                                                            val bottom = maxOf(s.y, e.y)
                                                            if (right - left > 0.015f || bottom - top > 0.012f) {
                                                                state.selectTextInRegion(
                                                                    doc.currentPage,
                                                                    com.sumeshnandha.pdfstudio.domain.model.PlatformRect(left, top, right, bottom)
                                                                )
                                                            }
                                                        }
                                                    },
                                                    onDragCancel = {
                                                        dragSelStart = null
                                                        dragSelEnd = null
                                                    }
                                                )
                                            }
                                        }
                                ) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = "Page ${doc.currentPage + 1}",
                                        colorFilter = if (doc.isNightFilter) nightFilter else null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val page = doc.currentPage
                                        // Live drag selection or active text selection box
                                        val liveStart = dragSelStart
                                        val liveEnd = dragSelEnd
                                        if (liveStart != null && liveEnd != null) {
                                            val lx = minOf(liveStart.x, liveEnd.x) * size.width
                                            val ly = minOf(liveStart.y, liveEnd.y) * size.height
                                            val lw = kotlin.math.abs(liveEnd.x - liveStart.x) * size.width
                                            val lh = kotlin.math.abs(liveEnd.y - liveStart.y) * size.height
                                            drawRect(
                                                color = Color(0xFF0D9488).copy(alpha = 0.20f),
                                                topLeft = Offset(lx, ly),
                                                size = androidx.compose.ui.geometry.Size(lw, lh)
                                            )
                                        }
                                        state.textSelection?.takeIf { it.pageIndex == page }?.let { sel ->
                                            val lx = sel.rect.left * size.width
                                            val ly = sel.rect.top * size.height
                                            val lw = (sel.rect.right - sel.rect.left) * size.width
                                            val lh = (sel.rect.bottom - sel.rect.top) * size.height
                                            drawRect(
                                                color = Color(0xFF0D9488).copy(alpha = 0.24f),
                                                topLeft = Offset(lx, ly),
                                                size = androidx.compose.ui.geometry.Size(lw, lh)
                                            )
                                        }
                                        val boxStart = dragBoxStart
                                        val boxEnd = dragBoxEnd
                                        if (boxStart != null && boxEnd != null) {
                                            val lx = minOf(boxStart.x, boxEnd.x) * size.width
                                            val ly = minOf(boxStart.y, boxEnd.y) * size.height
                                            val lw = kotlin.math.abs(boxEnd.x - boxStart.x) * size.width
                                            val lh = kotlin.math.abs(boxEnd.y - boxStart.y) * size.height
                                            when (state.overlayMode) {
                                                CanvasOverlayMode.REDACT_BOX -> {
                                                    drawRect(Color(0xFFDC2626).copy(alpha = 0.25f), Offset(lx, ly), androidx.compose.ui.geometry.Size(lw, lh))
                                                    drawRect(Color(0xFFDC2626), Offset(lx, ly), androidx.compose.ui.geometry.Size(lw, lh), style = Stroke(width = 2f))
                                                }
                                                CanvasOverlayMode.HIGHLIGHT -> drawRect(Color(0x55FFEB3B), Offset(lx, ly), androidx.compose.ui.geometry.Size(lw, lh))
                                                CanvasOverlayMode.SHAPE_OVAL -> drawOval(Color(0xFFBE123C), Offset(lx, ly), androidx.compose.ui.geometry.Size(lw, lh), style = Stroke(width = 2.5f))
                                                CanvasOverlayMode.SHAPE_ARROW -> {
                                                    val sx = boxStart.x * size.width
                                                    val sy = boxStart.y * size.height
                                                    val ex = boxEnd.x * size.width
                                                    val ey = boxEnd.y * size.height
                                                    drawLine(Color(0xFFBE123C), Offset(sx, sy), Offset(ex, ey), strokeWidth = 2.5f)
                                                    val angle = kotlin.math.atan2((ey - sy).toDouble(), (ex - sx).toDouble())
                                                    val head = 14.0
                                                    drawLine(Color(0xFFBE123C), Offset(ex, ey), Offset((ex - head * kotlin.math.cos(angle - 0.45)).toFloat(), (ey - head * kotlin.math.sin(angle - 0.45)).toFloat()), strokeWidth = 2.5f)
                                                    drawLine(Color(0xFFBE123C), Offset(ex, ey), Offset((ex - head * kotlin.math.cos(angle + 0.45)).toFloat(), (ey - head * kotlin.math.sin(angle + 0.45)).toFloat()), strokeWidth = 2.5f)
                                                }
                                                else -> drawRect(Color(0xFF0D9488), Offset(lx, ly), androidx.compose.ui.geometry.Size(lw, lh), style = Stroke(width = 2f))
                                            }
                                        }
                                        state.pendingMarkups.filter { it.pageIndex == page }.forEach { m ->
                                            val lx = m.normalizedX * size.width
                                            val ly = m.normalizedY * size.height
                                            val lw = m.normalizedWidth * size.width
                                            val lh = m.normalizedHeight * size.height
                                            when (m.type) {
                                                MarkupType.HIGHLIGHT -> drawRect(Color(0x55FFEB3B), Offset(lx, ly), androidx.compose.ui.geometry.Size(lw, lh))
                                                MarkupType.UNDERLINE -> drawLine(Color(0xFF0D9488), Offset(lx, ly + lh), Offset(lx + lw, ly + lh), strokeWidth = 2.5f)
                                                MarkupType.STRIKETHROUGH -> drawLine(Color(0xFFBE123C), Offset(lx, ly + lh * 0.5f), Offset(lx + lw, ly + lh * 0.5f), strokeWidth = 2.5f)
                                                MarkupType.SQUIGGLY -> drawLine(Color(0xFF0D9488), Offset(lx, ly + lh), Offset(lx + lw, ly + lh), strokeWidth = 2.0f)
                                            }
                                        }
                                        state.pendingInkStrokes.filter { it.pageIndex == page }.forEach { st ->
                                            for (k in 0 until st.points.size - 1) {
                                                val p1 = st.points[k]
                                                val p2 = st.points[k + 1]
                                                drawLine(
                                                    color = Color(0xFFBE123C),
                                                    start = Offset(p1.x * size.width, p1.y * size.height),
                                                    end = Offset(p2.x * size.width, p2.y * size.height),
                                                    strokeWidth = 2.5f
                                                )
                                            }
                                        }
                                        for (k in 0 until activeInkPoints.size - 1) {
                                            val p1 = activeInkPoints[k]
                                            val p2 = activeInkPoints[k + 1]
                                            drawLine(
                                                color = Color(0xFFBE123C),
                                                start = Offset(p1.x * size.width, p1.y * size.height),
                                                end = Offset(p2.x * size.width, p2.y * size.height),
                                                strokeWidth = 2.5f
                                            )
                                        }
                                        state.pendingShapes.filter { it.pageIndex == page }.forEach { s ->
                                            val sx = s.startX * size.width
                                            val sy = s.startY * size.height
                                            val ex = s.endX * size.width
                                            val ey = s.endY * size.height
                                            when (s.kind) {
                                                ShapeKind.RECTANGLE, ShapeKind.CALLOUT -> drawRect(
                                                    color = Color(0xFFBE123C),
                                                    topLeft = Offset(minOf(sx, ex), minOf(sy, ey)),
                                                    size = androidx.compose.ui.geometry.Size(kotlin.math.abs(ex - sx), kotlin.math.abs(ey - sy)),
                                                    style = Stroke(width = 2.5f)
                                                )
                                                ShapeKind.OVAL -> drawOval(
                                                    color = Color(0xFFBE123C),
                                                    topLeft = Offset(minOf(sx, ex), minOf(sy, ey)),
                                                    size = androidx.compose.ui.geometry.Size(kotlin.math.abs(ex - sx), kotlin.math.abs(ey - sy)),
                                                    style = Stroke(width = 2.5f)
                                                )
                                                ShapeKind.POLYGON -> {
                                                    val pts = s.vertices
                                                    for (k in pts.indices) {
                                                        val a = pts[k]
                                                        val b = pts[(k + 1) % pts.size]
                                                        drawLine(
                                                            color = Color(0xFFBE123C),
                                                            start = Offset(a.x * size.width, a.y * size.height),
                                                            end = Offset(b.x * size.width, b.y * size.height),
                                                            strokeWidth = 2.5f
                                                        )
                                                    }
                                                }
                                                ShapeKind.CLOUD -> drawRect(
                                                    color = Color(0xFF4338CA),
                                                    topLeft = Offset(minOf(sx, ex), minOf(sy, ey)),
                                                    size = androidx.compose.ui.geometry.Size(kotlin.math.abs(ex - sx), kotlin.math.abs(ey - sy)),
                                                    style = Stroke(width = 2.5f)
                                                )
                                                ShapeKind.ARROW -> {
                                                    drawLine(Color(0xFFBE123C), Offset(sx, sy), Offset(ex, ey), strokeWidth = 2.5f)
                                                    val angle = kotlin.math.atan2((ey - sy).toDouble(), (ex - sx).toDouble())
                                                    val head = 14.0
                                                    drawLine(Color(0xFFBE123C), Offset(ex, ey), Offset((ex - head * kotlin.math.cos(angle - 0.45)).toFloat(), (ey - head * kotlin.math.sin(angle - 0.45)).toFloat()), strokeWidth = 2.5f)
                                                    drawLine(Color(0xFFBE123C), Offset(ex, ey), Offset((ex - head * kotlin.math.cos(angle + 0.45)).toFloat(), (ey - head * kotlin.math.sin(angle + 0.45)).toFloat()), strokeWidth = 2.5f)
                                                }
                                                else -> drawLine(
                                                    color = Color(0xFFBE123C),
                                                    start = Offset(sx, sy),
                                                    end = Offset(ex, ey),
                                                    strokeWidth = 2.5f
                                                )
                                            }
                                        }
                                        state.activePolygonPoints.forEachIndexed { idx, pt ->
                                            drawCircle(
                                                color = Color(0xFF0D9488),
                                                radius = 5f,
                                                center = Offset(pt.x * size.width, pt.y * size.height)
                                            )
                                            if (idx > 0) {
                                                val prev = state.activePolygonPoints[idx - 1]
                                                drawLine(
                                                    color = Color(0xFF0D9488),
                                                    start = Offset(prev.x * size.width, prev.y * size.height),
                                                    end = Offset(pt.x * size.width, pt.y * size.height),
                                                    strokeWidth = 2f
                                                )
                                            }
                                        }
                                        state.pendingStickyNotes.filter { it.pageIndex == page }.forEach { n ->
                                            val nx = n.normalizedX * size.width
                                            val ny = n.normalizedY * size.height
                                            drawRect(
                                                color = Color(0xFFFEF08A),
                                                topLeft = Offset(nx, ny),
                                                size = androidx.compose.ui.geometry.Size(24f, 24f)
                                            )
                                            drawRect(
                                                color = if (n.id == state.selectedOverlayId) Color(0xFF0D9488) else Color(0xFFB45309),
                                                topLeft = Offset(nx, ny),
                                                size = androidx.compose.ui.geometry.Size(24f, 24f),
                                                style = Stroke(width = if (n.id == state.selectedOverlayId) 2.5f else 1.5f)
                                            )
                                            drawLine(Color(0xFF92400E), Offset(nx + 5f, ny + 8f), Offset(nx + 19f, ny + 8f), strokeWidth = 1.6f)
                                            drawLine(Color(0xFF92400E), Offset(nx + 5f, ny + 13f), Offset(nx + 19f, ny + 13f), strokeWidth = 1.6f)
                                            drawLine(Color(0xFF92400E), Offset(nx + 5f, ny + 18f), Offset(nx + 14f, ny + 18f), strokeWidth = 1.6f)
                                        }
                                        state.pendingTextEdits.filter { it.pageIndex == page }.forEach { t ->
                                            val tl = Offset(t.normalizedX * size.width, t.normalizedY * size.height)
                                            val sz = androidx.compose.ui.geometry.Size(t.normalizedWidth * size.width, t.normalizedHeight * size.height)
                                            drawRect(
                                                color = Color.White.copy(alpha = 0.85f),
                                                topLeft = tl,
                                                size = sz
                                            )
                                            drawRect(
                                                color = if (t.id == state.selectedOverlayId) Color(0xFF0D9488) else Color(0xFF4338CA),
                                                topLeft = tl,
                                                size = sz,
                                                style = Stroke(width = 1.5f)
                                            )
                                            val measured = textMeasurer.measure(
                                                text = t.replacementText,
                                                style = TextStyle(color = Color(0xFF181614), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                            )
                                            drawText(measured, topLeft = Offset(tl.x + 4f, tl.y + 3f))
                                            if (t.id == state.selectedOverlayId) {
                                                drawRect(
                                                    color = Color(0xFF0D9488),
                                                    topLeft = Offset(tl.x + sz.width - 6f, tl.y + sz.height - 6f),
                                                    size = androidx.compose.ui.geometry.Size(12f, 12f)
                                                )
                                            }
                                        }
                                        state.pendingAnnotations.filter { it.pageIndex == page }.forEach { a ->
                                            when (a) {
                                                is com.sumeshnandha.pdfstudio.domain.model.PdfAnnotationItem.TextStamp -> {
                                                    val tl = Offset(a.normalizedX * size.width, a.normalizedY * size.height)
                                                    val measured = textMeasurer.measure(
                                                        text = a.text,
                                                        style = TextStyle(color = Color(0xFFBE123C), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    )
                                                    val w = (measured.size.width + 16f).coerceAtLeast(86f)
                                                    val h = (measured.size.height + 10f).coerceAtLeast(26f)
                                                    drawRect(
                                                        color = Color(0xFFFFE4E6).copy(alpha = 0.7f),
                                                        topLeft = tl,
                                                        size = androidx.compose.ui.geometry.Size(w, h)
                                                    )
                                                    drawRect(
                                                        color = if (a.id == state.selectedOverlayId) Color(0xFF0D9488) else Color(0xFFBE123C),
                                                        topLeft = tl,
                                                        size = androidx.compose.ui.geometry.Size(w, h),
                                                        style = Stroke(width = if (a.id == state.selectedOverlayId) 3f else 2f)
                                                    )
                                                    drawText(measured, topLeft = Offset(tl.x + 8f, tl.y + 5f))
                                                }
                                                is com.sumeshnandha.pdfstudio.domain.model.PdfAnnotationItem.SignatureStamp -> {
                                                    val tl = Offset(a.normalizedX * size.width, a.normalizedY * size.height)
                                                    val sz = androidx.compose.ui.geometry.Size(a.normalizedWidth * size.width, a.normalizedHeight * size.height)
                                                    drawRect(
                                                        color = Color(0xFF0D9488),
                                                        topLeft = tl,
                                                        size = sz,
                                                        style = Stroke(width = if (a.id == state.selectedOverlayId) 3f else 2f)
                                                    )
                                                    if (a.id == state.selectedOverlayId) {
                                                        drawRect(
                                                            color = Color(0xFF0D9488),
                                                            topLeft = Offset(tl.x + sz.width - 6f, tl.y + sz.height - 6f),
                                                            size = androidx.compose.ui.geometry.Size(12f, 12f)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        state.pendingRedactions[page].orEmpty().forEach { r ->
                                            val tl = Offset(r.left * size.width, r.top * size.height)
                                            val sz = androidx.compose.ui.geometry.Size(r.width * size.width, r.height * size.height)
                                            drawRect(
                                                color = Color(0xFFDC2626).copy(alpha = 0.25f),
                                                topLeft = tl,
                                                size = sz
                                            )
                                            drawRect(
                                                color = Color(0xFFDC2626),
                                                topLeft = tl,
                                                size = sz,
                                                style = Stroke(width = 2f)
                                            )
                                        }
                                        state.pendingMeasurements.filter { it.pageIndex == page }.forEach { m ->
                                            drawLine(
                                                color = Color(0xFF4338CA),
                                                start = Offset(m.startX * size.width, m.startY * size.height),
                                                end = Offset(m.endX * size.width, m.endY * size.height),
                                                strokeWidth = 3f
                                            )
                                        }
                                        state.measureStartPoint?.let { st ->
                                            drawCircle(
                                                color = Color(0xFF4338CA),
                                                radius = 5f,
                                                center = Offset(st.x * size.width, st.y * size.height)
                                            )
                                        }
                                    }

                                    state.textSelection?.takeIf { it.pageIndex == doc.currentPage }?.let { sel ->
                                        val pageWidthDp = 680f * ratio
                                        val barX = (sel.rect.left * pageWidthDp).coerceIn(8f, (pageWidthDp - 240f).coerceAtLeast(8f))
                                        val barY = (sel.rect.top * 680f - 40f).coerceAtLeast(6f)
                                        Surface(
                                            color = MaterialTheme.colorScheme.surface,
                                            shape = RoundedCornerShape(8.dp),
                                            shadowElevation = 6.dp,
                                            border = BorderStroke(1.dp, borderColor),
                                            modifier = Modifier.offset(x = barX.dp, y = barY.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp),
                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                TextButton(
                                                    onClick = {
                                                        if (sel.text.isNotEmpty()) {
                                                            state.copyToClipboard(sel.text)
                                                            state.statusMessage = "Copied selected text"
                                                        } else {
                                                            state.statusMessage = "No selectable text in region"
                                                        }
                                                        state.clearTextSelection()
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp)
                                                ) { Text("Copy", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), maxLines = 1) }
                                                TextButton(
                                                    onClick = { state.applySelectionMarkup(com.sumeshnandha.pdfstudio.domain.model.MarkupType.HIGHLIGHT) },
                                                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp)
                                                ) { Text("Highlight", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), maxLines = 1) }
                                                TextButton(
                                                    onClick = { state.applySelectionMarkup(com.sumeshnandha.pdfstudio.domain.model.MarkupType.UNDERLINE) },
                                                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp)
                                                ) { Text("Underline", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), maxLines = 1) }
                                                TextButton(
                                                    onClick = {
                                                        val q = sel.text.trim().take(64)
                                                        if (q.isNotEmpty()) {
                                                            state.searchQuery = q
                                                            state.inspectorSection = InspectorSection.SEARCH
                                                            state.showRightInspector = true
                                                            state.runSearch(q)
                                                        } else {
                                                            state.statusMessage = "No selectable text to search"
                                                        }
                                                        state.clearTextSelection()
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp)
                                                ) { Text("Find", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), maxLines = 1) }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        state.splitPageBitmap?.let { splitBmp ->
                            Surface(
                                shadowElevation = 4.dp,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                color = Color.White
                            ) {
                                Image(
                                    bitmap = splitBmp,
                                    contentDescription = "Split View Page 1",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.height(680.dp)
                                )
                            }
                        }
                        state.textBoxPrompt?.let { prompt ->
                            var draftText by remember(prompt) { mutableStateOf(prompt.initialText) }
                            val focusReq = remember { FocusRequester() }
                            LaunchedEffect(prompt) {
                                focusReq.requestFocus()
                            }
                            AlertDialog(
                                onDismissRequest = { state.textBoxPrompt = null },
                                shape = RoundedCornerShape(12.dp),
                                title = {
                                    Text(
                                        when {
                                            prompt.isStickyNote && prompt.existingId != null -> "Edit Sticky Note"
                                            prompt.isStickyNote -> "Add Sticky Note"
                                            prompt.existingId != null -> "Edit Text Box"
                                            else -> "Add Text to Page"
                                        }
                                    )
                                },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            if (prompt.isStickyNote) {
                                                "Type your comment note. Double-click the note badge anytime to edit it."
                                            } else {
                                                "Type the text to place on the page. You can drag, resize, or double-click it anytime."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        OutlinedTextField(
                                            value = draftText,
                                            onValueChange = { draftText = it },
                                            placeholder = { Text(if (prompt.isStickyNote) "Enter comment..." else "Enter text...") },
                                            singleLine = false,
                                            maxLines = 4,
                                            modifier = Modifier.fillMaxWidth().focusRequester(focusReq)
                                        )
                                    }
                                },
                                confirmButton = {
                                    Button(
                                        onClick = { state.confirmTextBoxPrompt(draftText) },
                                        enabled = draftText.isNotBlank(),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            when {
                                                prompt.existingId != null -> "Update"
                                                prompt.isStickyNote -> "Place Note"
                                                else -> "Place Text"
                                            }
                                        )
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { state.textBoxPrompt = null }) {
                                        Text("Cancel")
                                    }
                                }
                            )
                        }

                        if (doc.isBookSpread && state.secondaryPageBitmap != null) {
                            state.secondaryPageBitmap?.let { bmp ->
                                Surface(
                                    shadowElevation = 4.dp,
                                    border = BorderStroke(1.dp, borderColor),
                                    color = Color.White
                                ) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = "Page ${doc.currentPage + 2}",
                                        colorFilter = if (doc.isNightFilter) nightFilter else null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.height(680.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyWorkspaceDropZone(
    state: DesktopWorkspaceState,
    onOpenFileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = LocalBorderColor.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.width(460.dp).padding(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text("SumitPDF Offline Workstation", style = MaterialTheme.typography.titleLarge)
            Text(
                "Drop PDF files anywhere onto this window or click Open (Ctrl+O) to begin.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onOpenFileClick) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Open PDF")
            }

            if (state.recentFiles.isNotEmpty()) {
                HorizontalDivider(color = borderColor, modifier = Modifier.padding(top = 6.dp))
                Text(
                    "Recent Documents",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Start)
                )
                state.recentFiles.take(4).forEach { recent ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { state.openFile(File(recent.uriString)) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            recent.name,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "${recent.pageCount}p",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PasswordUnlockCard(
    doc: TabDocumentState,
    onUnlock: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var password by remember { mutableStateOf("") }
    val borderColor = LocalBorderColor.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.width(360.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Password Protected PDF", style = MaterialTheme.typography.titleMedium)
            }
            Text(doc.title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Enter password") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            doc.passwordError?.let {
                Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = { onUnlock(password) },
                enabled = password.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Unlock PDF")
            }
        }
    }
}

@Composable
fun RightInspectorPanel(state: DesktopWorkspaceState) {
    val borderColor = LocalBorderColor.current
    val doc = state.activeDoc
    val palette = LocalToolPalette.current

    VerticalDivider(color = borderColor)
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.width(280.dp).fillMaxHeight()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                InspectorSection.entries.forEach { section ->
                    val selected = state.inspectorSection == section
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else borderColor),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { state.inspectorSection = section }
                    ) {
                        Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = section.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = borderColor)

            when (state.inspectorSection) {
                InspectorSection.INSPECT -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (doc == null) {
                            Text(
                                "No active document.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text("Document Properties", style = MaterialTheme.typography.titleMedium)
                            PropertyRow("Name", doc.title)
                            PropertyRow("Pages", "${doc.pageCount}")
                            PropertyRow("Size", formatBytes(doc.fileSizeBytes))
                            PropertyRow("Rotation", "${doc.rotationDegrees}°")
                            PropertyRow("SHA-256", doc.documentHash.take(12).ifEmpty { "-" })

                            HorizontalDivider(color = borderColor)

                            OutlinedButton(
                                onClick = { state.deleteCurrentPage() },
                                enabled = doc.pageCount > 1 && !doc.isPasswordProtected,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Delete Page ${doc.currentPage + 1} (Del)")
                            }
                        }
                    }
                }

                InspectorSection.SEARCH -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = { state.searchQuery = it },
                            placeholder = { Text("Find text in PDF...") },
                            trailingIcon = {
                                IconButton(onClick = { state.runSearch(state.searchQuery) }) {
                                    Icon(Icons.Rounded.Search, contentDescription = "Search")
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { state.runSearch(state.searchQuery) },
                            enabled = doc != null && state.searchQuery.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (state.isSearching) "Searching..." else "Find Matches")
                        }

                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(state.searchMatches) { match ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth().clickable { state.goToPage(match.pageIndex) }
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            "Page ${match.pageIndex + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            match.snippet,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                InspectorSection.TOOL_OPTIONS -> {
                    if (state.activeTool != null) {
                        DesktopToolsPanel(state)
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // 1. Appearance (2-segment Light | Dark selector)
                            Text("Appearance", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    listOf(
                                        com.sumeshnandha.pdfstudio.domain.model.AppThemeMode.LIGHT to "Light",
                                        com.sumeshnandha.pdfstudio.domain.model.AppThemeMode.DARK to "Dark"
                                    ).forEach { (mode, shortLabel) ->
                                        val selected = state.themeMode == mode
                                        Surface(
                                            color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                                            shape = RoundedCornerShape(4.dp),
                                            border = if (selected) BorderStroke(1.dp, borderColor) else null,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(4.dp))
                                                .clickable { state.setTheme(mode) }
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = shortLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 2. Security & Behavior
                            Text("Security & Behavior", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    FluentSwitchRow(
                                        title = "Simple Mode",
                                        subtitle = "Show only essential everyday tools",
                                        checked = state.isSimpleMode,
                                        onCheckedChange = { state.updateSimpleMode(it) }
                                    )
                                    HorizontalDivider(color = borderColor)
                                    FluentSwitchRow(
                                        title = "Windows Hello Lock",
                                        subtitle = "Require Windows sign-in on startup",
                                        checked = state.windowsHelloLockEnabled,
                                        onCheckedChange = { state.toggleWindowsHelloLock() }
                                    )
                                    HorizontalDivider(color = borderColor)
                                    FluentSwitchRow(
                                        title = "Ask Before Downloading OCR Packs",
                                        subtitle = "Confirm before fetching language data",
                                        checked = state.askBeforeDownload,
                                        onCheckedChange = { state.toggleAskBeforeDownload() }
                                    )
                                }
                            }

                            // 3. Maintenance & System
                            Text("Maintenance & System", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { state.clearTemporaryCache() },
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Clear Cache")
                                }
                                OutlinedButton(
                                    onClick = { state.checkForUpdates() },
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Check for Updates")
                                }
                                OutlinedButton(
                                    onClick = {
                                        val exePath = ProcessHandle.current().info().command().orElse("")
                                        if (exePath.endsWith("SumitPDF.exe", ignoreCase = true)) {
                                            state.runToolJob("Register .pdf Association") {
                                                state.shellIntegration.registerPerUserPdfAssociation(exePath)
                                                    .map { "Registered SumitPDF for .pdf files" }
                                            }
                                        } else {
                                            state.statusMessage = "Run from installed SumitPDF.exe to set as default PDF app."
                                        }
                                    },
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Set as Default PDF App")
                                }
                            }

                            // 4. Help & Legal
                            Text("Help & Legal", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    FluentLinkRow("Send Feedback") { state.openFeedbackEmail() }
                                    HorizontalDivider(color = borderColor)
                                    FluentLinkRow("Report an Issue") { state.openGitHubIssues() }
                                    HorizontalDivider(color = borderColor)
                                    FluentLinkRow("Privacy Policy") {
                                        state.activeLegalDialog = com.sumeshnandha.pdfstudio.desktop.LegalDialogType.PRIVACY
                                    }
                                    HorizontalDivider(color = borderColor)
                                    FluentLinkRow("About SumitPDF") {
                                        state.activeLegalDialog = com.sumeshnandha.pdfstudio.desktop.LegalDialogType.ABOUT
                                    }
                                    HorizontalDivider(color = borderColor)
                                    FluentLinkRow("Save Error Report") {
                                        DesktopFileDialogs.saveFile("Save Error Report", "sumitpdf_error_report.txt", "txt")?.let {
                                            state.exportDiagnosticsLog(it)
                                        }
                                    }
                                }
                            }

                            Text(
                                text = com.sumeshnandha.pdfstudio.domain.model.DesktopLegalContent.COPYRIGHT_LINE,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FluentSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun FluentLinkRow(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
        Icon(
            Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun BottomStatusBar(state: DesktopWorkspaceState) {
    val borderColor = LocalBorderColor.current
    val doc = state.activeDoc

    HorizontalDivider(color = borderColor)
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().height(30.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "100% Offline • Local Only",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (doc != null && !state.isHomeTabActive && !doc.isPasswordProtected) {
                VerticalDivider(modifier = Modifier.height(14.dp), color = borderColor)
                Text(
                    text = formatBytes(doc.fileSizeBytes),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.weight(1f))

            state.statusMessage?.let { msg ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val out = state.lastOutputFile
                    if (out != null && out.exists()) {
                        if (out.isFile) {
                            Text(
                                text = "Open File",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable { state.openOutputFile(out) }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "Show in Folder",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { state.showInFolder(out) }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (doc != null && !state.isHomeTabActive && !doc.isPasswordProtected) {
                if (doc.pageDimensionsLabel.isNotEmpty()) {
                    VerticalDivider(modifier = Modifier.height(14.dp), color = borderColor)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, borderColor)
                    ) {
                        Text(
                            text = doc.pageDimensionsLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                VerticalDivider(modifier = Modifier.height(14.dp), color = borderColor)
                IconButton(onClick = { state.previousPage() }, modifier = Modifier.size(22.dp)) {
                    Icon(Icons.Rounded.NavigateBefore, contentDescription = "Previous Page", modifier = Modifier.size(16.dp))
                }
                Text(
                    text = "Page ${doc.currentPage + 1} of ${doc.pageCount}",
                    style = MaterialTheme.typography.labelMedium
                )
                IconButton(onClick = { state.nextPage() }, modifier = Modifier.size(22.dp)) {
                    Icon(Icons.Rounded.NavigateNext, contentDescription = "Next Page", modifier = Modifier.size(16.dp))
                }
                VerticalDivider(modifier = Modifier.height(14.dp), color = borderColor)
                IconButton(onClick = { state.adjustZoom(-0.15f) }, modifier = Modifier.size(22.dp)) {
                    Icon(Icons.Rounded.ZoomOut, contentDescription = "Zoom Out", modifier = Modifier.size(15.dp))
                }
                Text(
                    text = "${(doc.zoomFactor * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.clickable { state.resetZoom() }
                )
                IconButton(onClick = { state.adjustZoom(0.15f) }, modifier = Modifier.size(22.dp)) {
                    Icon(Icons.Rounded.ZoomIn, contentDescription = "Zoom In", modifier = Modifier.size(15.dp))
                }
                Text(
                    text = "Fit Width",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (kotlin.math.abs(doc.zoomFactor - 1.0f) < 0.02f) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (kotlin.math.abs(doc.zoomFactor - 1.0f) < 0.02f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { state.fitWidthZoom() }
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun PropertyRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(160.dp)
        )
    }
}

@Composable
private fun ToolFamilyCard(title: String, subtitle: String, pair: ToolFamilyPair) {
    val borderColor = LocalBorderColor.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(pair.container),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(pair.accent)
                )
            }
            Column {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return "%.1f KB".format(kb)
    return "%.2f MB".format(kb / 1024.0)
}
