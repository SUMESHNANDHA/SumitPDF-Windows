package com.sumeshnandha.pdfstudio.desktop.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.sumeshnandha.pdfstudio.desktop.DesktopWorkspaceState
import com.sumeshnandha.pdfstudio.ui.theme.LocalBorderColor
import java.io.File

@Composable
fun VisualPageOrganizerView(
    state: DesktopWorkspaceState,
    modifier: Modifier = Modifier
) {
    val doc = state.activeDoc ?: return
    val borderColor = LocalBorderColor.current
    var selectedIndices by remember(doc.uriString) { mutableStateOf(setOf<Int>()) }
    var draggedIndex by remember(doc.uriString) { mutableStateOf<Int?>(null) }
    var dragOffset by remember(doc.uriString) { mutableStateOf(Offset.Zero) }
    val itemBounds = remember(doc.uriString) { mutableStateMapOf<Int, Rect>() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column {
                    Text("Page Organizer (${state.organizerPages.size} pages)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Drag and drop any page card to rearrange",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.weight(1f, fill = false))

                OutlinedButton(onClick = {
                    val idx = selectedIndices.firstOrNull() ?: return@OutlinedButton
                    if (idx > 0) {
                        val m = state.organizerPages.toMutableList()
                        val tmp = m[idx]; m[idx] = m[idx - 1]; m[idx - 1] = tmp
                        state.organizerPages = m
                        selectedIndices = setOf(idx - 1)
                    }
                }, enabled = selectedIndices.size == 1, shape = RoundedCornerShape(6.dp)) { Text("← Move") }

                OutlinedButton(onClick = {
                    val idx = selectedIndices.firstOrNull() ?: return@OutlinedButton
                    if (idx < state.organizerPages.lastIndex) {
                        val m = state.organizerPages.toMutableList()
                        val tmp = m[idx]; m[idx] = m[idx + 1]; m[idx + 1] = tmp
                        state.organizerPages = m
                        selectedIndices = setOf(idx + 1)
                    }
                }, enabled = selectedIndices.size == 1, shape = RoundedCornerShape(6.dp)) { Text("Move →") }

                OutlinedButton(onClick = {
                    val m = state.organizerPages.toMutableList()
                    selectedIndices.forEach { i ->
                        if (i in m.indices) {
                            val (orig, rot) = m[i]
                            m[i] = orig to ((rot + 90) % 360)
                        }
                    }
                    state.organizerPages = m
                }, enabled = selectedIndices.isNotEmpty(), shape = RoundedCornerShape(6.dp)) { Text("↻ Rotate") }

                OutlinedButton(onClick = {
                    val idx = selectedIndices.firstOrNull() ?: return@OutlinedButton
                    if (idx in state.organizerPages.indices) {
                        val m = state.organizerPages.toMutableList()
                        m.add(idx + 1, m[idx])
                        state.organizerPages = m
                    }
                }, enabled = selectedIndices.size == 1, shape = RoundedCornerShape(6.dp)) { Text("Duplicate") }

                OutlinedButton(onClick = {
                    if (state.organizerPages.size - selectedIndices.size >= 1) {
                        state.organizerPages = state.organizerPages.filterIndexed { i, _ -> i !in selectedIndices }
                        selectedIndices = emptySet()
                    }
                }, enabled = selectedIndices.isNotEmpty(), shape = RoundedCornerShape(6.dp)) { Text("Delete") }

                OutlinedButton(onClick = {
                    state.organizerPages = state.organizerPages + (-1 to 0)
                }, shape = RoundedCornerShape(6.dp)) { Text("+ Blank") }

                OutlinedButton(onClick = {
                    val src = File(doc.uriString)
                    val ext = DesktopFileDialogs.pickFile("Insert External PDF", "pdf")
                    if (ext != null) {
                        val out = DesktopFileDialogs.saveFile("Save Merged PDF", "${src.nameWithoutExtension}_inserted.pdf", "pdf")
                        if (out != null) {
                            val at = selectedIndices.firstOrNull()?.plus(1) ?: doc.pageCount
                            state.runToolJob("Insert PDF Pages", openOutputOnSuccess = out) {
                                state.highDemandEngine.insertExternalPdfPages(src, ext, at, out)
                                    .map { total -> "Inserted ${ext.name} (total $total pages)" }
                            }
                            state.isVisualPageGridOpen = false
                        }
                    }
                }, shape = RoundedCornerShape(6.dp)) { Text("+ Insert PDF") }

                Button(onClick = {
                    val src = File(doc.uriString)
                    val out = DesktopFileDialogs.saveFile("Save Organized PDF", "${src.nameWithoutExtension}_organized.pdf", "pdf")
                    if (out != null) {
                        state.applyOrganizedPagesAndSave(out)
                        state.isVisualPageGridOpen = false
                    }
                }, shape = RoundedCornerShape(6.dp)) { Text("Apply & Save") }

                OutlinedButton(onClick = { state.isVisualPageGridOpen = false }, shape = RoundedCornerShape(6.dp)) { Text("Done") }
            }
        }
        HorizontalDivider(color = borderColor)

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 170.dp),
            contentPadding = PaddingValues(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(state.organizerPages) { gridIdx, (origIdx, rot) ->
                if (origIdx >= 0) {
                    LaunchedEffect(doc.uriString, origIdx) {
                        state.requestThumbnail(doc.uriString, origIdx)
                    }
                }
                val thumb = if (origIdx >= 0) state.thumbnailCache["${doc.uriString}#$origIdx"] else null
                val isSelected = gridIdx in selectedIndices
                val isDragged = draggedIndex == gridIdx

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(10.dp),
                    shadowElevation = if (isDragged) 10.dp else 0.dp,
                    border = BorderStroke(
                        if (isSelected || isDragged) 2.5.dp else 1.dp,
                        if (isSelected || isDragged) MaterialTheme.colorScheme.primary else borderColor
                    ),
                    modifier = Modifier
                        .zIndex(if (isDragged) 10f else 0f)
                        .onGloballyPositioned { coords ->
                            itemBounds[gridIdx] = coords.boundsInParent()
                        }
                        .graphicsLayer {
                            if (isDragged) {
                                translationX = dragOffset.x
                                translationY = dragOffset.y
                                scaleX = 1.04f
                                scaleY = 1.04f
                            }
                        }
                        .clip(RoundedCornerShape(10.dp))
                        .pointerInput(gridIdx, state.organizerPages.size) {
                            detectDragGestures(
                                onDragStart = {
                                    draggedIndex = gridIdx
                                    dragOffset = Offset.Zero
                                    selectedIndices = setOf(gridIdx)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val curIdx = draggedIndex ?: return@detectDragGestures
                                    dragOffset += dragAmount
                                    val curBounds = itemBounds[curIdx] ?: return@detectDragGestures
                                    val draggedCenter = curBounds.center + dragOffset
                                    val targetEntry = itemBounds.entries.firstOrNull { (idx, rect) ->
                                        idx != curIdx && idx in state.organizerPages.indices && rect.contains(draggedCenter)
                                    }
                                    if (targetEntry != null) {
                                        val targetIdx = targetEntry.key
                                        val m = state.organizerPages.toMutableList()
                                        val moved = m.removeAt(curIdx)
                                        m.add(targetIdx, moved)
                                        state.organizerPages = m
                                        val oldTopLeft = curBounds.topLeft
                                        val newTopLeft = targetEntry.value.topLeft
                                        dragOffset += (oldTopLeft - newTopLeft)
                                        draggedIndex = targetIdx
                                        selectedIndices = setOf(targetIdx)
                                    }
                                },
                                onDragEnd = {
                                    draggedIndex = null
                                    dragOffset = Offset.Zero
                                },
                                onDragCancel = {
                                    draggedIndex = null
                                    dragOffset = Offset.Zero
                                }
                            )
                        }
                        .clickable {
                            selectedIndices = if (isSelected) selectedIndices - gridIdx else selectedIndices + gridIdx
                        }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        if (thumb != null) {
                            Image(
                                bitmap = thumb,
                                contentDescription = "Page ${origIdx + 1}",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(0.75f)
                                    .graphicsLayer { rotationZ = rot.toFloat() }
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(0.75f)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (origIdx == -1) "Blank Page" else "P${origIdx + 1}")
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (origIdx == -1) "#${gridIdx + 1} • Blank" else "#${gridIdx + 1} (Orig P${origIdx + 1}) • ${rot}°",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
