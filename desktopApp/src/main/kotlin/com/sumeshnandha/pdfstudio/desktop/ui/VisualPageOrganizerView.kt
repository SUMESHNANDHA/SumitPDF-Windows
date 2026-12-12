package com.sumeshnandha.pdfstudio.desktop.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sumeshnandha.pdfstudio.desktop.DesktopWorkspaceState
import com.sumeshnandha.pdfstudio.ui.theme.LocalBorderColor
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

@Composable
fun VisualPageOrganizerView(
    state: DesktopWorkspaceState,
    modifier: Modifier = Modifier
) {
    val doc = state.activeDoc ?: return
    val borderColor = LocalBorderColor.current
    var selectedIndices by remember(doc.uriString) { mutableStateOf(setOf<Int>()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Page Organizer (${state.organizerPages.size} pages)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.weight(1f))

                OutlinedButton(onClick = {
                    val idx = selectedIndices.firstOrNull() ?: return@OutlinedButton
                    if (idx > 0) {
                        val m = state.organizerPages.toMutableList()
                        val tmp = m[idx]; m[idx] = m[idx - 1]; m[idx - 1] = tmp
                        state.organizerPages = m
                        selectedIndices = setOf(idx - 1)
                    }
                }, enabled = selectedIndices.size == 1) { Text("← Move") }

                OutlinedButton(onClick = {
                    val idx = selectedIndices.firstOrNull() ?: return@OutlinedButton
                    if (idx < state.organizerPages.lastIndex) {
                        val m = state.organizerPages.toMutableList()
                        val tmp = m[idx]; m[idx] = m[idx + 1]; m[idx + 1] = tmp
                        state.organizerPages = m
                        selectedIndices = setOf(idx + 1)
                    }
                }, enabled = selectedIndices.size == 1) { Text("Move →") }

                OutlinedButton(onClick = {
                    val m = state.organizerPages.toMutableList()
                    selectedIndices.forEach { i ->
                        val (orig, rot) = m[i]
                        m[i] = orig to ((rot + 90) % 360)
                    }
                    state.organizerPages = m
                }, enabled = selectedIndices.isNotEmpty()) { Text("↻ Rotate") }

                OutlinedButton(onClick = {
                    val idx = selectedIndices.firstOrNull() ?: return@OutlinedButton
                    val m = state.organizerPages.toMutableList()
                    m.add(idx + 1, m[idx])
                    state.organizerPages = m
                }, enabled = selectedIndices.size == 1) { Text("Duplicate") }

                OutlinedButton(onClick = {
                    if (state.organizerPages.size - selectedIndices.size >= 1) {
                        state.organizerPages = state.organizerPages.filterIndexed { i, _ -> i !in selectedIndices }
                        selectedIndices = emptySet()
                    }
                }, enabled = selectedIndices.isNotEmpty()) { Text("Delete") }

                OutlinedButton(onClick = {
                    state.organizerPages = state.organizerPages + (-1 to 0)
                }) { Text("+ Blank") }

                OutlinedButton(onClick = {
                    val src = File(doc.uriString)
                    val pick = FileDialog(null as Frame?, "Insert External PDF", FileDialog.LOAD).apply {
                        setFilenameFilter { _, name -> name.endsWith(".pdf", ignoreCase = true) }
                        isVisible = true
                    }
                    val d = pick.directory
                    val f = pick.file
                    if (d != null && f != null) {
                        val ext = File(d, f)
                        val saveDlg = FileDialog(null as Frame?, "Save Merged PDF", FileDialog.SAVE).apply {
                            file = "${src.nameWithoutExtension}_inserted.pdf"
                            isVisible = true
                        }
                        val sd = saveDlg.directory
                        val sf = saveDlg.file
                        if (sd != null && sf != null) {
                            val out = File(sd, sf)
                            val at = selectedIndices.firstOrNull()?.plus(1) ?: doc.pageCount
                            state.runToolJob("Insert PDF Pages", openOutputOnSuccess = out) {
                                state.highDemandEngine.insertExternalPdfPages(src, ext, at, out)
                                    .map { total -> "Inserted ${ext.name} (total $total pages)" }
                            }
                            state.isVisualPageGridOpen = false
                        }
                    }
                }) { Text("+ Insert PDF") }

                Button(onClick = {
                    val src = File(doc.uriString)
                    val dlg = FileDialog(null as Frame?, "Save Organized PDF", FileDialog.SAVE).apply {
                        file = "${src.nameWithoutExtension}_organized.pdf"
                        isVisible = true
                    }
                    val d = dlg.directory
                    val f = dlg.file
                    if (d != null && f != null) {
                        val out = File(d, f)
                        state.runToolJob("Save Organized Pages", openOutputOnSuccess = out) {
                            state.manipulator.organizePages(src, state.organizerPages, out)
                                .map { "Saved organized PDF -> ${out.name}" }
                        }
                        state.isVisualPageGridOpen = false
                    }
                }) { Text("Apply & Save") }

                OutlinedButton(onClick = { state.isVisualPageGridOpen = false }) { Text("Done") }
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

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(if (isSelected) 2.5.dp else 1.dp, if (isSelected) MaterialTheme.colorScheme.primary else borderColor),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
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
                                    .graphicsLayer(rotationZ = rot.toFloat())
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
