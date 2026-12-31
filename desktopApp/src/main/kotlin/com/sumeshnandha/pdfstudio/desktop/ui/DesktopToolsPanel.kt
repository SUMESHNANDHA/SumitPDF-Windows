package com.sumeshnandha.pdfstudio.desktop.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sumeshnandha.pdfstudio.desktop.CanvasOverlayMode
import com.sumeshnandha.pdfstudio.desktop.DesktopToolId
import com.sumeshnandha.pdfstudio.desktop.DesktopWorkspaceState
import com.sumeshnandha.pdfstudio.domain.model.BatesNumberOptions
import com.sumeshnandha.pdfstudio.domain.model.CompressionLevel
import com.sumeshnandha.pdfstudio.domain.model.CropScope
import com.sumeshnandha.pdfstudio.domain.model.ExportFormat
import com.sumeshnandha.pdfstudio.domain.model.HeaderFooterOptions
import com.sumeshnandha.pdfstudio.domain.model.ImagePageSize
import com.sumeshnandha.pdfstudio.domain.model.MacroChain
import com.sumeshnandha.pdfstudio.domain.model.MacroStepType
import com.sumeshnandha.pdfstudio.domain.model.PageNumberOptions
import com.sumeshnandha.pdfstudio.domain.model.PaperLineSpacingMm
import com.sumeshnandha.pdfstudio.domain.model.PaperTemplateType
import com.sumeshnandha.pdfstudio.domain.model.PaperTint
import com.sumeshnandha.pdfstudio.domain.model.PdfCommentSummaryItem
import com.sumeshnandha.pdfstudio.domain.model.PdfPermissionOptions
import com.sumeshnandha.pdfstudio.domain.model.PlatformRect
import com.sumeshnandha.pdfstudio.domain.model.WatermarkOptions
import com.sumeshnandha.pdfstudio.ui.theme.LocalBorderColor
import com.sumeshnandha.pdfstudio.ui.theme.LocalToolPalette
import com.sumeshnandha.pdfstudio.ui.theme.ToolFamilyPair
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import javax.swing.JFileChooser

@Composable
fun DesktopToolsPanel(state: DesktopWorkspaceState) {
    val palette = LocalToolPalette.current
    val borderColor = LocalBorderColor.current

    Column(modifier = Modifier.fillMaxSize()) {
        if (state.isBusyTool) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        val activeTool = state.activeTool
        if (activeTool == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SectionLabel("SCAN & CREATE")
                ToolEntryCard("Create Blank PDF", "Start from templates or notes", palette.scanCreate) {
                    state.activeTool = DesktopToolId.CREATE_PDF
                }
                ToolEntryCard("Photos to PDF", "PNG / JPG images to PDF", palette.scanCreate) {
                    state.activeTool = DesktopToolId.IMAGES_TO_PDF
                }

                SectionLabel("COMBINE & ARRANGE")
                ToolEntryCard("Merge PDFs", "Combine files into one", palette.combineArrange) {
                    state.activeTool = DesktopToolId.MERGE
                }
                ToolEntryCard("Split PDF", "Extract pages or split files", palette.combineArrange) {
                    state.activeTool = DesktopToolId.SPLIT_EXTRACT
                }
                ToolEntryCard("Crop & Resize", "Trim margins, A4 or lock edits", palette.combineArrange) {
                    state.activeTool = DesktopToolId.CROP_TRIM
                }

                SectionLabel("SIGN, MARKUP & FORMS")
                ToolEntryCard("Annotate, Sign & Redact", "Add text, signatures & blackout", palette.signCoral) {
                    state.activeTool = DesktopToolId.SIGN_MARKUP_REDACT
                }
                ToolEntryCard("Fillable Forms (Beta)", "Fill out or create form fields", palette.signCoral) {
                    state.inspectActiveForms()
                    state.activeTool = DesktopToolId.FORMS_DESIGNER
                }

                SectionLabel("EXTRACT & CONVERT")
                ToolEntryCard("Make Scans Searchable", "Recognize text in scanned PDFs", palette.textViolet) {
                    state.refreshInstalledOcrPacks()
                    state.activeTool = DesktopToolId.OCR_SEARCHABLE
                }
                ToolEntryCard("Convert PDF", "Export to Word, Excel & Text", palette.textViolet) {
                    state.activeTool = DesktopToolId.EXTRACT_CONVERT
                }
                ToolEntryCard("PDF to Images", "Save pages as PNG or JPG", palette.textViolet) {
                    state.activeTool = DesktopToolId.PDF_TO_IMAGES
                }

                SectionLabel("SHRINK, PROTECT & BATCH")
                ToolEntryCard("Compress PDF", "Reduce file size (KB / MB)", palette.shrinkProtect) {
                    state.activeTool = DesktopToolId.COMPRESS
                }
                ToolEntryCard("Lock / Unlock PDF", "Add or remove a PDF password", palette.shrinkProtect) {
                    state.activeTool = DesktopToolId.LOCK_UNLOCK
                }
                ToolEntryCard("Clean & Archive", "Remove hidden data & archive", palette.shrinkProtect) {
                    state.activeTool = DesktopToolId.METADATA_PDFA_REPAIR
                }

                SectionLabel("UTILITIES & PRO TOOLS")
                ToolEntryCard("Page Numbers & Watermark", "Add headers, footers & stamps", palette.combineArrange) {
                    state.activeTool = DesktopToolId.WATERMARK_NUMBERS
                }
                ToolEntryCard("Compare Two PDFs", "Highlight differences side-by-side", palette.textViolet) {
                    state.activeTool = DesktopToolId.COMPARE_PDFS
                }
                ToolEntryCard("QR Code Studio", "Generate offline QR images", palette.scanCreate) {
                    state.activeTool = DesktopToolId.QR_STUDIO
                }
                ToolEntryCard("Batch Process", "Run tools on entire folders", palette.shrinkProtect) {
                    state.activeTool = DesktopToolId.BATCH_WIZARD
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    state.activeTool = null
                    state.overlayMode = CanvasOverlayMode.NONE
                }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = activeTool.displayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            HorizontalDivider(color = borderColor)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ActiveToolBody(state, activeTool)
            }
        }
    }
}

@Composable
private fun ActiveToolBody(state: DesktopWorkspaceState, tool: DesktopToolId) {
    val activeFile = state.activeDoc?.uriString?.let { File(it) }
    val requiresOpenPdf = tool !in setOf(
        DesktopToolId.MERGE,
        DesktopToolId.OFFICE_TO_PDF,
        DesktopToolId.CREATE_PDF,
        DesktopToolId.IMAGES_TO_PDF,
        DesktopToolId.LOCK_UNLOCK,
        DesktopToolId.QR_STUDIO,
        DesktopToolId.BATCH_WIZARD
    )
    if (activeFile == null && requiresOpenPdf) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, LocalBorderColor.current),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Open a PDF to use ${tool.displayTitle}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
                Button(
                    onClick = { pickFile("Open PDF", "pdf")?.let { state.openFile(it) } },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open PDF")
                }
            }
        }
    }

    when (tool) {
        DesktopToolId.MERGE -> {
            var queue by remember { mutableStateOf(listOfNotNull(activeFile)) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Queued PDFs (${queue.size}):", style = MaterialTheme.typography.labelMedium)
                if (queue.isNotEmpty()) {
                    TextButton(onClick = { queue = emptyList() }) { Text("Clear") }
                }
            }
            queue.forEachIndexed { idx, f ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${idx + 1}. ${f.name}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(onClick = {
                        if (idx > 0) {
                            val m = queue.toMutableList()
                            val tmp = m[idx]; m[idx] = m[idx - 1]; m[idx - 1] = tmp
                            queue = m
                        }
                    }, enabled = idx > 0) { Text("↑") }
                    OutlinedButton(onClick = {
                        if (idx < queue.lastIndex) {
                            val m = queue.toMutableList()
                            val tmp = m[idx]; m[idx] = m[idx + 1]; m[idx + 1] = tmp
                            queue = m
                        }
                    }, enabled = idx < queue.lastIndex) { Text("↓") }
                    OutlinedButton(onClick = {
                        queue = queue.filterIndexed { i, _ -> i != idx }
                    }) { Text("×") }
                }
            }
            OutlinedButton(onClick = {
                val picked = DesktopFileDialogs.pickMultipleFiles("Add PDFs to Merge", "pdf")
                if (picked.isNotEmpty()) queue = queue + picked
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Add PDFs...")
            }
            Button(
                onClick = {
                    val out = saveFile("Save Merged PDF", "merged.pdf") ?: return@Button
                    state.runToolJob("Merge PDFs", openOutputOnSuccess = out) {
                        state.manipulator.mergePdfs(queue, out).map { "Merged ${queue.size} PDFs -> ${out.name}" }
                    }
                },
                enabled = queue.size >= 2,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Merge & Open") }
        }

        DesktopToolId.SPLIT_EXTRACT -> {
            var rangeSpec by remember { mutableStateOf("1-2") }
            OutlinedTextField(
                value = rangeSpec,
                onValueChange = { rangeSpec = it },
                label = { Text("Pages (e.g. 1-3, 5)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val src = activeFile ?: return@Button
                    val out = saveFile("Save Extracted PDF", "${src.nameWithoutExtension}_extract.pdf") ?: return@Button
                    val indices = parsePageRanges(rangeSpec, state.activeDoc?.pageCount ?: 1)
                    state.runToolJob("Extract Pages", openOutputOnSuccess = out) {
                        state.manipulator.extractPages(src, indices, out).map { "Extracted ${indices.size} pages -> ${out.name}" }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Extract Pages") }
            OutlinedButton(
                onClick = {
                    val src = activeFile ?: return@OutlinedButton
                    val dir = pickFolder("Select Output Folder for Burst") ?: return@OutlinedButton
                    state.runToolJob("Burst PDF") {
                        state.manipulator.burstPdfToDirectory(src, dir).map { count -> "Burst $count pages into ${dir.name}" }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Split Into Single Pages") }

            var pagesPerSplit by remember { mutableStateOf("2") }
            OutlinedTextField(
                value = pagesPerSplit,
                onValueChange = { pagesPerSplit = it },
                label = { Text("Pages per chunk") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        pickFolder("Select Output Folder")?.let { dir ->
                            val n = (pagesPerSplit.toIntOrNull() ?: 2).coerceAtLeast(1)
                            state.runToolJob("Split by Page Count") {
                                state.manipulator.splitByPageCount(src, dir, n).map { c -> "Created $c split PDFs in ${dir.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Split Every N Pages") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        pickFolder("Select Output Folder")?.let { dir ->
                            state.runToolJob("Split by Top-Level Bookmarks") {
                                state.manipulator.splitByTopLevelBookmarks(src, dir).map { c ->
                                    if (c == 0) "No top-level bookmarks found in PDF." else "Split into $c bookmark chapters"
                                }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Split by Bookmarks") }

            var maxSplitKb by remember { mutableStateOf("500") }
            OutlinedTextField(value = maxSplitKb, onValueChange = { maxSplitKb = it }, label = { Text("Max size per file (KB)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        pickFolder("Select Output Folder")?.let { dir ->
                            val kb = (maxSplitKb.toLongOrNull() ?: 500L).coerceAtLeast(32L)
                            state.runToolJob("Split by Max File Size") {
                                state.waveCEngine.splitByMaxSizeBytes(src, dir, kb * 1024L).map { c -> "Split into $c files (<= $kb KB)" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Split by File Size") }
        }

        DesktopToolId.PAGE_ORGANIZER -> {
            Text("Pages (${state.organizerPages.size}):", style = MaterialTheme.typography.labelMedium)
            state.organizerPages.forEachIndexed { listIdx, (origIdx, rot) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (origIdx == -1) "Blank" else "P${origIdx + 1} (${rot}°)",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(onClick = {
                        if (listIdx > 0) {
                            val m = state.organizerPages.toMutableList()
                            val tmp = m[listIdx]; m[listIdx] = m[listIdx - 1]; m[listIdx - 1] = tmp
                            state.organizerPages = m
                        }
                    }, enabled = listIdx > 0) { Text("↑") }
                    OutlinedButton(onClick = {
                        if (listIdx < state.organizerPages.lastIndex) {
                            val m = state.organizerPages.toMutableList()
                            val tmp = m[listIdx]; m[listIdx] = m[listIdx + 1]; m[listIdx + 1] = tmp
                            state.organizerPages = m
                        }
                    }, enabled = listIdx < state.organizerPages.lastIndex) { Text("↓") }
                    OutlinedButton(onClick = {
                        val m = state.organizerPages.toMutableList()
                        m[listIdx] = origIdx to ((rot + 90) % 360)
                        state.organizerPages = m
                    }) { Text("↻") }
                    OutlinedButton(onClick = {
                        val m = state.organizerPages.toMutableList()
                        m.add(listIdx + 1, origIdx to rot)
                        state.organizerPages = m
                    }) { Text("+") }
                    OutlinedButton(onClick = {
                        if (state.organizerPages.size > 1) {
                            val m = state.organizerPages.toMutableList()
                            m.removeAt(listIdx)
                            state.organizerPages = m
                        }
                    }) { Text("×") }
                }
            }
            OutlinedButton(
                onClick = { state.organizerPages = state.organizerPages + (-1 to 0) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("+ Insert Blank Page") }
            Button(
                onClick = {
                    activeFile?.let {
                        saveFile("Save Organized PDF", "${it.nameWithoutExtension}_organized.pdf")?.let { out ->
                            state.applyOrganizedPagesAndSave(out)
                        }
                    }
                },
                enabled = activeFile != null && state.organizerPages.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Apply & Save Pages") }
        }

        DesktopToolId.CROP_TRIM -> {
            var marginPct by remember { mutableStateOf("5") }
            OutlinedTextField(
                value = marginPct,
                onValueChange = { marginPct = it },
                label = { Text("Inset Margin % (each side)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val src = activeFile ?: return@Button
                    val out = saveFile("Save Cropped PDF", "${src.nameWithoutExtension}_cropped.pdf") ?: return@Button
                    val inset = (marginPct.toFloatOrNull() ?: 5f).coerceIn(0f, 35f) / 100f
                    val rect = PlatformRect(inset, inset, 1f - inset, 1f - inset)
                    state.runToolJob("Crop Pages", openOutputOnSuccess = out) {
                        state.manipulator.cropPdf(src, out, rect, CropScope.ALL_PAGES, state.activeDoc?.currentPage ?: 0)
                            .map { "Cropped -> ${out.name}" }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Crop All Pages") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Save Auto-Trimmed PDF", "${src.nameWithoutExtension}_trimmed.pdf")?.let { out ->
                            state.runToolJob("Auto-Trim White Margins", openOutputOnSuccess = out) {
                                state.manipulator.autoTrimWhiteMargins(src, out).map { "Auto-trimmed -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Auto-Trim White Margins") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Normalize Pages to A4", "${src.nameWithoutExtension}_a4.pdf")?.let { out ->
                            state.runToolJob("Normalize Pages to A4", openOutputOnSuccess = out) {
                                state.manipulator.normalizePageSizes(src, out, ImagePageSize.A4).map { "Normalized to A4 -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Make All Pages A4 Size") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Lock Edits Permanently", "${src.nameWithoutExtension}_flat.pdf")?.let { out ->
                            state.runToolJob("Lock Edits Permanently", openOutputOnSuccess = out) {
                                state.manipulator.flattenExistingPdf(src, out).map { "Locked edits -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Lock Edits Permanently") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Save Cream Background PDF", "${src.nameWithoutExtension}_cream.pdf")?.let { out ->
                            state.runToolJob("Apply Warm Cream Background", openOutputOnSuccess = out) {
                                state.waveCEngine.applyPageBackgroundColor(src, out, 0xFFFBF8F1).map { "Applied cream tint -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Apply Warm Cream Background") }

            HorizontalDivider()
            SectionLabel("Multiple Pages per Sheet (N-up PDF)")
            var nUpCols by remember { mutableStateOf(2) }
            var nUpRows by remember { mutableStateOf(2) }
            var nUpLandscape by remember { mutableStateOf(false) }
            var nUpColsText by remember { mutableStateOf("2") }
            var nUpRowsText by remember { mutableStateOf("2") }
            FluentSegmentedRow(
                options = listOf((2 to 1) to "2-up", (2 to 2) to "4-up", (3 to 2) to "6-up", (3 to 3) to "9-up"),
                selected = nUpCols to nUpRows,
                onSelect = { (c, r) ->
                    nUpCols = c
                    nUpRows = r
                    nUpColsText = c.toString()
                    nUpRowsText = r.toString()
                    nUpLandscape = c > r
                }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = nUpColsText,
                    onValueChange = { v ->
                        nUpColsText = v.filter { it.isDigit() }.take(1)
                        nUpColsText.toIntOrNull()?.let { nUpCols = it.coerceIn(1, 6) }
                    },
                    label = { Text("Cols") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = nUpRowsText,
                    onValueChange = { v ->
                        nUpRowsText = v.filter { it.isDigit() }.take(1)
                        nUpRowsText.toIntOrNull()?.let { nUpRows = it.coerceIn(1, 6) }
                    },
                    label = { Text("Rows") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            FluentSegmentedRow(
                options = listOf(false to "Portrait A4", true to "Landscape A4"),
                selected = nUpLandscape,
                onSelect = { nUpLandscape = it }
            )
            Button(
                onClick = {
                    val src = activeFile ?: return@Button
                    val out = saveFile("Save N-up PDF", "${src.nameWithoutExtension}_${nUpCols * nUpRows}up.pdf") ?: return@Button
                    state.runToolJob("Create ${nUpCols * nUpRows}-up PDF", openOutputOnSuccess = out) {
                        state.highDemandEngine.createNUpPdf(src, out, nUpCols, nUpRows, landscape = nUpLandscape)
                            .map { sheets -> "Created $sheets sheet(s) -> ${out.name}" }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Create ${nUpCols * nUpRows}-up PDF") }
        }

        DesktopToolId.WATERMARK_NUMBERS -> {
            var wmText by remember { mutableStateOf("CONFIDENTIAL") }
            OutlinedTextField(
                value = wmText,
                onValueChange = { wmText = it },
                label = { Text("Watermark Text") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val src = activeFile ?: return@Button
                    val out = saveFile("Save Watermarked PDF", "${src.nameWithoutExtension}_wm.pdf") ?: return@Button
                    state.runToolJob("Add Watermark", openOutputOnSuccess = out) {
                        state.manipulator.addWatermark(src, out, WatermarkOptions(wmText)).map { "Watermarked -> ${out.name}" }
                    }
                },
                enabled = activeFile != null && wmText.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Apply Diagonal Watermark") }

            HorizontalDivider()

            Button(
                onClick = {
                    val src = activeFile ?: return@Button
                    val out = saveFile("Save Numbered PDF", "${src.nameWithoutExtension}_numbered.pdf") ?: return@Button
                    state.runToolJob("Add Page Numbers", openOutputOnSuccess = out) {
                        state.manipulator.addPageNumbers(src, out, PageNumberOptions()).map { "Added page # -> ${out.name}" }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Add Page Numbers") }

            var batesPrefix by remember { mutableStateOf("CASE-") }
            OutlinedTextField(
                value = batesPrefix,
                onValueChange = { batesPrefix = it },
                label = { Text("Legal Numbering Prefix (Bates)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Save Numbered PDF", "${src.nameWithoutExtension}_bates.pdf")?.let { out ->
                            state.runToolJob("Legal Numbering (Bates)", openOutputOnSuccess = out) {
                                state.manipulator.addBatesNumbers(src, out, BatesNumberOptions(prefix = batesPrefix))
                                    .map { "Added legal numbering -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Apply Legal Numbering (Bates)") }

            HorizontalDivider()
            var headerText by remember { mutableStateOf("CONFIDENTIAL") }
            var footerText by remember { mutableStateOf("Page {page} of {total}") }
            OutlinedTextField(value = headerText, onValueChange = { headerText = it }, label = { Text("Header Center") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = footerText, onValueChange = { footerText = it }, label = { Text("Footer Right") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Save Header/Footer PDF", "${src.nameWithoutExtension}_hf.pdf")?.let { out ->
                            state.runToolJob("Add Headers & Footers", openOutputOnSuccess = out) {
                                state.manipulator.addHeadersAndFooters(
                                    src,
                                    out,
                                    HeaderFooterOptions(headerCenter = headerText, footerRight = footerText)
                                ).map { "Added headers/footers -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Apply Headers & Footers") }
        }

        DesktopToolId.COMPRESS -> {
            var level by remember { mutableStateOf(CompressionLevel.UNDER_1MB) }
            var customValue by remember { mutableStateOf("1.5") }
            var customUnit by remember { mutableStateOf("MB") }

            val presetLabels = mapOf(
                CompressionLevel.BALANCED to ("Balanced (Auto)" to "Smart shrink with sharp text"),
                CompressionLevel.UNDER_500KB to ("Extra Small (< 500 KB)" to "For strict upload portals"),
                CompressionLevel.UNDER_1MB to ("Email Friendly (< 1 MB)" to "Best for Gmail & Outlook"),
                CompressionLevel.UNDER_2MB to ("Standard Share (< 2 MB)" to "Great quality & smaller size"),
                CompressionLevel.UNDER_5MB to ("High Quality (< 5 MB)" to "Light compression for big files"),
                CompressionLevel.CUSTOM to ("Custom Target Size" to "Pick your own MB or KB limit")
            )

            CompressionLevel.entries.forEach { lvl ->
                val selected = level == lvl
                val (title, desc) = presetLabels[lvl] ?: (lvl.label to "")
                Surface(
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else LocalBorderColor.current),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { level = lvl }
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                        Text(
                            text = if (selected) "✓ $title" else title,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        if (desc.isNotEmpty()) {
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            if (level == CompressionLevel.CUSTOM) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customValue,
                        onValueChange = { customValue = it },
                        label = { Text("Target Size ($customUnit)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("MB", "KB").forEach { unit ->
                            val activeUnit = customUnit == unit
                            Surface(
                                color = if (activeUnit) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, if (activeUnit) MaterialTheme.colorScheme.primary else LocalBorderColor.current),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        if (customUnit != unit) {
                                            customUnit = unit
                                            customValue = if (unit == "MB") "1.5" else "500"
                                        }
                                    }
                            ) {
                                Text(
                                    text = unit,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (activeUnit) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
            Button(
                onClick = {
                    val src = activeFile ?: return@Button
                    val out = saveFile("Save Compressed PDF", "${src.nameWithoutExtension}_compressed.pdf") ?: return@Button
                    val target = if (level == CompressionLevel.CUSTOM) {
                        computeTargetSizeBytes(customValue, customUnit)
                    } else {
                        level.targetBytes
                    }
                    val jobLabel = if (target != null) "Sampling 2 pages & compressing PDF" else "Compress PDF"
                    state.runToolJob(jobLabel, openOutputOnSuccess = out) {
                        state.compressionAndCompare.compressPdf(src, out, target).map { rep ->
                            state.lastCompressionReport = rep
                            "Compressed: ${formatHumanSize(rep.originalBytes)} → ${formatHumanSize(rep.compressedBytes)} (${rep.savingsPercent}% smaller)"
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Compress PDF") }

            state.lastCompressionReport?.let { rep ->
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "Before → After: ${formatHumanSize(rep.originalBytes)} → ${formatHumanSize(rep.compressedBytes)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            "${rep.savingsPercent}% size reduction",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        DesktopToolId.LOCK_UNLOCK -> {
            val preloaded = state.pendingUnlockTargetFile
            var unlockMode by remember(preloaded) { mutableStateOf(preloaded != null) }
            var pickedPdf by remember(activeFile, preloaded) { mutableStateOf(preloaded ?: activeFile) }
            var pwd by remember { mutableStateOf("") }
            var allowPrint by remember { mutableStateOf(true) }
            var allowCopy by remember { mutableStateOf(false) }
            var allowModify by remember { mutableStateOf(false) }

            FluentSegmentedRow(
                options = listOf(false to "Lock PDF", true to "Remove Password"),
                selected = unlockMode,
                onSelect = { unlockMode = it }
            )
            OutlinedButton(
                onClick = { pickFile("Choose PDF", "pdf")?.let { pickedPdf = it } },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(pickedPdf?.name?.let { "File: $it" } ?: "Choose PDF File...", maxLines = 1)
            }
            OutlinedTextField(
                value = pwd,
                onValueChange = { pwd = it },
                label = { Text("Password") },
                supportingText = if (pwd.isBlank()) ({
                    Text(
                        if (unlockMode) "Enter the current password (e.g. bank statement) to save an unlocked copy"
                        else "Enter a password to protect this PDF"
                    )
                }) else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (unlockMode) {
                Button(
                    onClick = {
                        val src = pickedPdf ?: return@Button
                        saveFile("Save Unlocked PDF", "${src.nameWithoutExtension}_unlocked.pdf")?.let { out ->
                            state.runToolJob("Remove Password", openOutputOnSuccess = out) {
                                state.manipulator.unlockPdf(src, out, pwd).map { "Unlocked -> ${out.name}" }
                            }
                        }
                    },
                    enabled = pickedPdf != null && pwd.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Remove Password & Save") }
            } else {
                OutlinedButton(onClick = { allowPrint = !allowPrint }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (allowPrint) "✓ Allow Print" else "Block Print")
                }
                OutlinedButton(onClick = { allowCopy = !allowCopy }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (allowCopy) "✓ Allow Copy Text" else "Block Copy Text")
                }
                OutlinedButton(onClick = { allowModify = !allowModify }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (allowModify) "✓ Allow Modify" else "Block Modify")
                }
                Button(
                    onClick = {
                        val src = pickedPdf ?: return@Button
                        val out = saveFile("Password Protect PDF", "${src.nameWithoutExtension}_locked.pdf") ?: return@Button
                        state.runToolJob("Password Protect", openOutputOnSuccess = out) {
                            state.manipulator.protectPdf(
                                src, out, pwd, pwd, PdfPermissionOptions(allowPrint, allowCopy, allowModify)
                            ).map { "Password protected -> ${out.name}" }
                        }
                    },
                    enabled = pickedPdf != null && pwd.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Password Protect (256-bit)") }
            }
        }

        DesktopToolId.METADATA_PDFA_REPAIR -> {
            Button(
                onClick = {
                    val src = activeFile ?: return@Button
                    val out = saveFile("Save Clean PDF", "${src.nameWithoutExtension}_clean.pdf") ?: return@Button
                    state.runToolJob("Strip Metadata", openOutputOnSuccess = out) {
                        state.manipulator.stripMetadata(src, out).map { "Cleaned metadata -> ${out.name}" }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Clean Hidden Metadata") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Remove All Hidden Data", "${src.nameWithoutExtension}_sanitized.pdf")?.let { out ->
                            state.runToolJob("Remove All Hidden Data", openOutputOnSuccess = out) {
                                state.manipulator.sanitizeDocument(src, out)
                                    .map { "Removed author info, comments & scripts -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Remove All Hidden Data") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Long-Term Archive (PDF/A)", "${src.nameWithoutExtension}_pdfa.pdf")?.let { out ->
                            state.runToolJob("Long-Term Archive (PDF/A)", openOutputOnSuccess = out) {
                                state.manipulator.pdfToPdfA(src, out).map { "Archived PDF/A -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Long-Term Archive (PDF/A)") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Save Repaired PDF", "${src.nameWithoutExtension}_repaired.pdf")?.let { out ->
                            state.runToolJob("Repair PDF", openOutputOnSuccess = out) {
                                state.manipulator.repairPdf(src, out).map { rep ->
                                    "Recovered ${rep.recoveredPages} pages (${rep.issuesFixed.firstOrNull().orEmpty()})"
                                }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Repair Damaged PDF") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Deep Clean File Size", "${src.nameWithoutExtension}_purged.pdf")?.let { out ->
                            state.runToolJob("Deep Clean File Size", openOutputOnSuccess = out) {
                                state.highDemandEngine.optimizePurgeUnusedObjects(src, out)
                                    .map { saved -> "Deep cleaned (saved ${saved / 1024} KB)" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Deep Clean File Size") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        state.runToolJob("Validate PDF/A-1b") {
                            state.highDemandEngine.validatePdfA1b(src).map { rep ->
                                state.lastPdfAReport = rep
                                if (rep.isCompliant) "PDF/A Compliant!" else "PDF/A: ${rep.issues.size} issue(s) found"
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Validate PDF/A-1b Compliance") }
            state.lastPdfAReport?.let { rep ->
                Text(
                    if (rep.isCompliant) "✓ PDF/A-1b Compliant" else "Issues: ${rep.issues.joinToString("; ")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (rep.isCompliant) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }
        }

        DesktopToolId.SIGN_MARKUP_REDACT -> {
            val modeLabel = when (state.overlayMode) {
                CanvasOverlayMode.HAND -> "Hand (Drag to Pan Page)"
                CanvasOverlayMode.NONE -> "Select (Drag Text)"
                CanvasOverlayMode.TEXT_NOTE -> "Add Text (Click Page)"
                CanvasOverlayMode.HIGHLIGHT -> "Highlight (Drag Box)"
                CanvasOverlayMode.UNDERLINE -> "Underline (Drag Box)"
                CanvasOverlayMode.STRIKETHROUGH -> "Strike (Drag Box)"
                CanvasOverlayMode.SQUIGGLY -> "Squiggly (Drag Box)"
                CanvasOverlayMode.INK_PENCIL -> "Pencil (Freehand Drag)"
                CanvasOverlayMode.INK_ERASER -> "Eraser (Click Markup)"
                CanvasOverlayMode.STAMP -> "Stamp (Click Page)"
                CanvasOverlayMode.SIGNATURE_IMAGE -> "Signature (Click Page)"
                CanvasOverlayMode.SHAPE_RECT -> "Rectangle (Drag Box)"
                CanvasOverlayMode.SHAPE_OVAL -> "Oval (Drag Box)"
                CanvasOverlayMode.SHAPE_ARROW -> "Arrow (Drag Line)"
                CanvasOverlayMode.SHAPE_CALLOUT -> "Callout (Drag Box)"
                CanvasOverlayMode.SHAPE_POLYGON -> "Polygon (Click, Double-Click Finish)"
                CanvasOverlayMode.SHAPE_CLOUD -> "Cloud (Drag Box)"
                CanvasOverlayMode.STICKY_NOTE -> "Sticky Note (Click Page)"
                CanvasOverlayMode.REDACT_BOX -> "True Redact (Drag Blackout Box)"
                CanvasOverlayMode.MEASURE_DISTANCE -> "Measure Distance (2 Clicks)"
                CanvasOverlayMode.MEASURE_PERIMETER, CanvasOverlayMode.MEASURE_AREA -> "Measure Area (Click, Double-Click Finish)"
                CanvasOverlayMode.FORM_FIELD -> "Form Field (Click Page)"
            }
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Active Tool", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(modeLabel, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Pick any tool from the Annotate & Sign ribbon.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            OutlinedTextField(
                value = state.overlayLabelText,
                onValueChange = { state.overlayLabelText = it },
                label = { Text("Stamp / Text / Note Content") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            val pendingCount = state.pendingTextEdits.size + state.pendingMarkups.size +
                state.pendingInkStrokes.size + state.pendingShapes.size +
                state.pendingStickyNotes.size + state.pendingAnnotations.size +
                state.pendingRedactions.values.sumOf { it.size }
            if (pendingCount > 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { state.undoLastPendingEdit() }, modifier = Modifier.weight(1f)) {
                        Text("Undo (Ctrl+Z)", maxLines = 1)
                    }
                    OutlinedButton(onClick = { state.clearPendingEdits() }, modifier = Modifier.weight(1f)) {
                        Text("Clear ($pendingCount)", maxLines = 1)
                    }
                }
            }
            state.selectedOverlayId?.let { selId ->
                val isEditable = state.pendingTextEdits.any { it.id == selId } || state.pendingStickyNotes.any { it.id == selId }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    if (isEditable) {
                        OutlinedButton(
                            onClick = {
                                if (state.pendingTextEdits.any { it.id == selId }) state.editTextOverlayById(selId)
                                else state.editStickyNoteById(selId)
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Edit Text", maxLines = 1) }
                    }
                    OutlinedButton(
                        onClick = { state.deleteSelectedOverlay() },
                        modifier = Modifier.weight(1f)
                    ) { Text("Delete Selected", maxLines = 1) }
                }
            }
            HorizontalDivider()
            Text("Dynamic Date & Status Stamps:", style = MaterialTheme.typography.labelMedium)
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val today = java.time.LocalDate.now().toString()
                listOf(
                    "APPROVED" to "APPROVED — $today",
                    "CONFIDENTIAL" to "CONFIDENTIAL — $today",
                    "DRAFT" to "DRAFT — $today",
                    "PAID" to "PAID — $today",
                    "DATE" to today
                ).forEach { (chipLabel, stampText) ->
                    OutlinedButton(
                        onClick = {
                            state.overlayLabelText = stampText
                            state.overlayMode = CanvasOverlayMode.STAMP
                        }
                    ) { Text(chipLabel) }
                }
            }
            HorizontalDivider()
            Text("Signature Vault (${state.savedSignatures.size}):", style = MaterialTheme.typography.labelMedium)
            OutlinedButton(
                onClick = {
                    val img = pickFile("Import Signature Image", "png", "jpg", "jpeg")
                    if (img != null) {
                        state.runToolJob("Import Signature") {
                            state.signatureVault.importSignatureImage(img).map { saved ->
                                state.refreshSignatures()
                                state.selectedSignaturePath = saved.imagePath
                                state.overlayMode = CanvasOverlayMode.SIGNATURE_IMAGE
                                "Imported signature '${saved.name}' (click page to place)"
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("+ Import Signature (White-BG Removed)") }
            state.savedSignatures.forEach { sig ->
                OutlinedButton(
                    onClick = {
                        state.selectedSignaturePath = sig.imagePath
                        state.overlayMode = CanvasOverlayMode.SIGNATURE_IMAGE
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val isSel = state.overlayMode == CanvasOverlayMode.SIGNATURE_IMAGE && state.selectedSignaturePath == sig.imagePath
                    Text(if (isSel) "✓ Place: ${sig.name}" else "Place: ${sig.name}")
                }
            }
            Text("Pending edits: $pendingCount", style = MaterialTheme.typography.labelMedium)
            if (state.pendingRedactions.values.any { it.isNotEmpty() }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().clickable { state.redactStripMetadata = !state.redactStripMetadata }
                ) {
                    Checkbox(
                        checked = state.redactStripMetadata,
                        onCheckedChange = { state.redactStripMetadata = it }
                    )
                    Text("Strip document metadata on redact", style = MaterialTheme.typography.bodySmall)
                }
            }
            Button(
                onClick = {
                    val src = activeFile ?: return@Button
                    val out = saveFile("Save Annotated PDF", "${src.nameWithoutExtension}_edited.pdf") ?: return@Button
                    state.applyPendingOverlaysAndSave(out)
                },
                enabled = activeFile != null && pendingCount > 0,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Apply & Save Flattened") }
            OutlinedButton(
                onClick = { state.clearPendingOverlays() },
                enabled = pendingCount > 0,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Clear Pending") }
        }

        DesktopToolId.FORMS_DESIGNER -> {
            val fieldValues = remember(state.inspectedFormFields) {
                mutableStateMapOf<String, String>().apply {
                    state.inspectedFormFields.forEach { put(it.name, it.value) }
                }
            }
            if (state.inspectedFormFields.isEmpty()) {
                Text("No form fields detected.", style = MaterialTheme.typography.bodyMedium)
            } else {
                state.inspectedFormFields.forEach { field ->
                    OutlinedTextField(
                        value = fieldValues[field.name].orEmpty(),
                        onValueChange = { fieldValues[field.name] = it },
                        label = { Text(field.label) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Button(
                    onClick = {
                        val src = activeFile ?: return@Button
                        val out = saveFile("Save Filled Form", "${src.nameWithoutExtension}_filled.pdf") ?: return@Button
                        state.runToolJob("Save Form Values", openOutputOnSuccess = out) {
                            state.manipulator.saveAcroFormValues(src, out, fieldValues).map { "Saved form -> ${out.name}" }
                        }
                    },
                    enabled = activeFile != null,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save Filled Form") }
            }
            HorizontalDivider()
            Text("Create Fillable Form:", style = MaterialTheme.typography.labelMedium)
            OutlinedButton(
                onClick = {
                    state.overlayLabelText = "field_${System.currentTimeMillis() % 1000}"
                    state.overlayMode = CanvasOverlayMode.FORM_FIELD
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (state.overlayMode == CanvasOverlayMode.FORM_FIELD) "Click on Page to Place Field" else "+ Add Text Box") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Save Form with Checkbox", "${src.nameWithoutExtension}_chk.pdf")?.let { out ->
                            val p = state.activeDoc?.currentPage ?: 0
                            state.runToolJob("Add Checkbox", openOutputOnSuccess = out) {
                                state.waveCEngine.addCheckboxFormField(src, out, p, "agree_${System.currentTimeMillis() % 1000}", PlatformRect(0.1f, 0.2f, 0.14f, 0.24f))
                                    .map { "Added checkbox -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("+ Add Checkbox") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Save Form with Dropdown", "${src.nameWithoutExtension}_dd.pdf")?.let { out ->
                            val p = state.activeDoc?.currentPage ?: 0
                            state.runToolJob("Add Dropdown Menu", openOutputOnSuccess = out) {
                                state.waveCEngine.addDropdownFormField(src, out, p, "choice_${System.currentTimeMillis() % 1000}", listOf("Approved", "Pending", "Rejected"), PlatformRect(0.1f, 0.3f, 0.4f, 0.35f))
                                    .map { "Added dropdown menu -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("+ Add Dropdown Menu") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Export Form Data CSV", "${src.nameWithoutExtension}_form.csv")?.let { out ->
                            state.runToolJob("Export Form CSV") {
                                state.waveCEngine.exportFormDataCsv(src, out).map { n -> "Exported $n fields -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Export Form Data (.csv)") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Save Form with Radio Group", "${src.nameWithoutExtension}_radio.pdf")?.let { out ->
                            val p = state.activeDoc?.currentPage ?: 0
                            state.runToolJob("Add Radio Group", openOutputOnSuccess = out) {
                                state.highDemandEngine.addRadioGroupField(src, out, p, "choice_${System.currentTimeMillis() % 1000}", listOf("Yes", "No"), PlatformRect(0.1f, 0.35f, 0.14f, 0.39f))
                                    .map { "Added radio group -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("+ Add Radio Group") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Save Form with Selection List", "${src.nameWithoutExtension}_list.pdf")?.let { out ->
                            val p = state.activeDoc?.currentPage ?: 0
                            state.runToolJob("Add Selection List", openOutputOnSuccess = out) {
                                state.highDemandEngine.addListBoxField(src, out, p, "list_${System.currentTimeMillis() % 1000}", listOf("Option A", "Option B", "Option C"), PlatformRect(0.1f, 0.45f, 0.35f, 0.58f))
                                    .map { "Added Selection List -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("+ Add Selection List") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Save Form with Signature Field", "${src.nameWithoutExtension}_sigfield.pdf")?.let { out ->
                            val p = state.activeDoc?.currentPage ?: 0
                            state.runToolJob("Add Signature Field", openOutputOnSuccess = out) {
                                state.highDemandEngine.addSignatureFormField(src, out, p, "sig_${System.currentTimeMillis() % 1000}", PlatformRect(0.1f, 0.65f, 0.42f, 0.75f))
                                    .map { "Added Signature Field -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("+ Add Signature Field") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Export XFDF", "${src.nameWithoutExtension}.xfdf")?.let { out ->
                            state.runToolJob("Export XFDF") {
                                state.highDemandEngine.exportFormDataXfdf(src, out).map { n -> "Exported $n fields -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Export Form Data (.xfdf)") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        val xfdf = pickFile("Import XFDF Data", "xfdf")
                        if (xfdf != null) {
                            saveFile("Save Imported Form PDF", "${src.nameWithoutExtension}_xfdf.pdf")?.let { out ->
                                state.runToolJob("Import XFDF", openOutputOnSuccess = out) {
                                    state.highDemandEngine.importFormDataXfdf(src, xfdf, out).map { n -> "Imported $n fields -> ${out.name}" }
                                }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Import Form Data (.xfdf)") }
        }

        DesktopToolId.X509_SIGN -> {
            var pfxFile by remember { mutableStateOf<File?>(null) }
            var certPwd by remember { mutableStateOf("") }
            var reason by remember { mutableStateOf("Approved and digitally signed") }
            OutlinedButton(onClick = { pfxFile = pickFile("Select Digital Certificate (.pfx / .p12)", "pfx", "p12") }, modifier = Modifier.fillMaxWidth()) {
                Text(pfxFile?.name ?: "Pick .pfx / .p12 Certificate...")
            }
            OutlinedTextField(value = certPwd, onValueChange = { certPwd = it }, label = { Text("Certificate Password") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Signing Reason") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    val src = activeFile
                    val cert = pfxFile
                    if (src != null && cert != null) {
                        saveFile("Digital Certificate Sign", "${src.nameWithoutExtension}_signed.pdf")?.let { out ->
                            state.runToolJob("Digital Certificate Sign", openOutputOnSuccess = out) {
                                state.waveCEngine.signPdfWithPkcs12(src, out, cert, certPwd, reason)
                                    .map { "Digitally signed -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null && pfxFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Digital Certificate Sign (.pfx / .p12)") }
        }

        DesktopToolId.COMMENTS_MANAGER -> {
            var filterType by remember { mutableStateOf("All") }
            var sortByType by remember { mutableStateOf(false) }
            var newComment by remember { mutableStateOf("") }
            val pendingItems = remember(state.pendingStickyNotes, state.pendingTextEdits, state.pendingMarkups) {
                state.pendingStickyNotes.map {
                    PdfCommentSummaryItem(it.pageIndex, "Sticky Note (Pending)", "Note", it.body)
                } + state.pendingTextEdits.map {
                    PdfCommentSummaryItem(it.pageIndex, "Text (Pending)", "Overlay", it.replacementText)
                } + state.pendingMarkups.map {
                    PdfCommentSummaryItem(it.pageIndex, "${it.type.name} (Pending)", "Markup", "Page ${it.pageIndex + 1} ${it.type.name.lowercase()}")
                }
            }
            val allComments = pendingItems + state.activeComments
            val filtered = allComments
                .filter { filterType == "All" || it.type.contains(filterType, ignoreCase = true) }
                .let { list -> if (sortByType) list.sortedBy { it.type } else list.sortedBy { it.pageIndex } }

            OutlinedTextField(
                value = newComment,
                onValueChange = { newComment = it },
                label = { Text("Add Comment on Current Page") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    state.addQuickCommentOnCurrentPage(newComment)
                    newComment = ""
                },
                enabled = activeFile != null && newComment.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Add Sticky Note Comment") }
            Text("Comments (${filtered.size} / ${allComments.size}):", style = MaterialTheme.typography.labelMedium)
            FluentSegmentedRow(
                options = listOf("All" to "All", "Text" to "Text", "Highlight" to "Highlight"),
                selected = filterType,
                onSelect = { filterType = it }
            )
            OutlinedButton(onClick = { sortByType = !sortByType }, modifier = Modifier.fillMaxWidth()) {
                Text(if (sortByType) "Sort: By Type" else "Sort: By Page")
            }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Export Comments CSV", "${src.nameWithoutExtension}_comments.csv")?.let { out ->
                            state.runToolJob("Export Comments CSV") {
                                state.waveCEngine.exportCommentsCsv(src, out).map { n -> "Exported $n comments -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Export Comments (.csv)") }
            filtered.forEach { c ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().clickable { state.goToPage(c.pageIndex) }
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("Page ${c.pageIndex + 1} • ${c.type}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(c.contents, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        DesktopToolId.OFFICE_TO_PDF -> {
            var orientationOverride by remember { mutableStateOf<Boolean?>(null) } // null = Auto
            var drmWarning by remember { mutableStateOf<String?>(null) }
            Text(
                "Convert .docx, .xlsx, .pptx, .html, .csv, .md, or .txt to PDF offline:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text("Page Orientation (Auto: Landscape for Excel/PPT/CSV)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FluentSegmentedRow(
                options = listOf(null to "Auto", false to "Portrait", true to "Landscape"),
                selected = orientationOverride,
                onSelect = { orientationOverride = it }
            )
            drmWarning?.let { warn ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = warn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            Button(
                onClick = {
                    val src = pickFile("Pick Office/HTML/Text File", "docx", "xlsx", "pptx", "html", "htm", "csv", "md", "txt")
                    if (src != null) {
                        if (state.docToPdfConverter.isEncryptedOrDrmProtected(src)) {
                            drmWarning = "${src.name} is encrypted or DRM-protected. Remove protection in its original app before converting."
                            state.statusMessage = "Cannot convert encrypted/DRM-protected file."
                        } else {
                            drmWarning = null
                            saveFile("Save Converted PDF", "${src.nameWithoutExtension}.pdf")?.let { out ->
                                state.runToolJob("Convert ${src.name} -> PDF", openOutputOnSuccess = out) {
                                    state.docToPdfConverter.convertFileToPdf(src, out, orientationOverride).map { pages -> "Converted $pages-page PDF -> ${out.name}" }
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Pick Office / HTML File -> PDF") }

            OutlinedButton(
                onClick = {
                    saveFile("Save Clipboard PDF", "clipboard_capture.pdf")?.let { out ->
                        state.runToolJob("Clipboard -> PDF", openOutputOnSuccess = out) {
                            state.docToPdfConverter.convertClipboardToPdf(out)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Clipboard (Text / Image) -> PDF") }
        }

        DesktopToolId.MACRO_CHAINS -> {
            var chainName by remember { mutableStateOf("Archival Clean & Shrink") }
            var selectedSteps by remember { mutableStateOf(listOf(MacroStepType.SANITIZE, MacroStepType.WATERMARK, MacroStepType.COMPRESS_1MB)) }
            var wmText by remember { mutableStateOf("CONFIDENTIAL") }
            var macroPwd by remember { mutableStateOf("") }
            val needsPwd = MacroStepType.PROTECT_AES256 in selectedSteps
            OutlinedTextField(value = chainName, onValueChange = { chainName = it }, label = { Text("Macro Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = wmText, onValueChange = { wmText = it }, label = { Text("Watermark (if enabled)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            if (needsPwd) {
                OutlinedTextField(
                    value = macroPwd,
                    onValueChange = { macroPwd = it },
                    label = { Text("Protection Password") },
                    supportingText = if (macroPwd.isBlank()) ({ Text("Enter a password to protect files") }) else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            MacroStepType.entries.forEach { step ->
                val active = step in selectedSteps
                OutlinedButton(
                    onClick = {
                        selectedSteps = if (active) selectedSteps - step else selectedSteps + step
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (active) "✓ ${step.label}" else step.label)
                }
            }
            Button(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Save Workflow Output", "${src.nameWithoutExtension}_workflow.pdf")?.let { out ->
                            val chain = MacroChain(name = chainName, steps = selectedSteps, watermarkText = wmText, password = macroPwd)
                            state.runToolJob("Run Workflow '$chainName'", openOutputOnSuccess = out) {
                                state.waveCEngine.runMacroChain(src, out, chain)
                            }
                        }
                    }
                },
                enabled = activeFile != null && selectedSteps.isNotEmpty() && (!needsPwd || macroPwd.isNotBlank()),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Run Automated Workflow (${selectedSteps.size})") }
        }

        DesktopToolId.EXTRACT_CONVERT -> {
            var scannedWarning by remember(activeFile) { mutableStateOf(false) }
            LaunchedEffect(activeFile) {
                scannedWarning = if (activeFile != null) {
                    state.exporter.inspectTextDensity(activeFile).getOrDefault(0) < 20
                } else {
                    false
                }
            }
            if (scannedWarning && activeFile != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, LocalBorderColor.current),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "This PDF looks like a scanned image with very little selectable text.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        Button(
                            onClick = {
                                state.refreshInstalledOcrPacks()
                                state.activeTool = DesktopToolId.OCR_SEARCHABLE
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Run Searchable OCR First")
                        }
                    }
                }
            }
            ExportFormat.entries.forEach { fmt ->
                OutlinedButton(
                    onClick = {
                        activeFile?.let { src ->
                            saveFile("Export ${fmt.label}", "${src.nameWithoutExtension}.${fmt.extension}")?.let { out ->
                                state.runToolJob("Export ${fmt.extension.uppercase()}", outputTarget = out) {
                                    val chars = state.exporter.inspectTextDensity(src).getOrDefault(0)
                                    state.exporter.export(src, out, fmt).map {
                                        if (chars < 20) "Exported ${out.name} (Warning: low selectable text — consider OCR)"
                                        else "Exported -> ${out.name}"
                                    }
                                }
                            }
                        }
                    },
                    enabled = activeFile != null,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(fmt.label) }
            }
        }

        DesktopToolId.CREATE_PDF -> {
            var title by remember { mutableStateOf("Untitled Note") }
            var body by remember { mutableStateOf("Write Markdown or notes here...") }
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Body") }, minLines = 4, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    val out = saveFile("Create Rich Text PDF", "note.pdf") ?: return@Button
                    state.runToolJob("Create PDF", openOutputOnSuccess = out) {
                        state.manipulator.createRichTextPdf(out, title, body).map { pages -> "Created $pages-page PDF -> ${out.name}" }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Create Notes PDF") }

            HorizontalDivider()
            var selectedTint by remember { mutableStateOf(PaperTint.WHITE) }
            var selectedSpacing by remember { mutableStateOf(PaperLineSpacingMm.COLLEGE) }
            Text("Paper Tint", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FluentSegmentedRow(
                options = listOf(PaperTint.WHITE to "White", PaperTint.CREAM to "Warm Cream"),
                selected = selectedTint,
                onSelect = { selectedTint = it }
            )
            Text("Line Spacing", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FluentSegmentedRow(
                options = PaperLineSpacingMm.entries.map { it to it.label },
                selected = selectedSpacing,
                onSelect = { selectedSpacing = it }
            )
            PaperTemplateType.entries.forEach { tmpl ->
                OutlinedButton(
                    onClick = {
                        saveFile("Save ${tmpl.label} Paper", "${tmpl.name.lowercase()}.pdf")?.let { out ->
                            state.runToolJob("Create ${tmpl.label}", openOutputOnSuccess = out) {
                                state.manipulator.createPaperTemplatePdf(
                                    out, 3, tmpl, ImagePageSize.A4, selectedTint, selectedSpacing
                                ).map { "Created ${tmpl.label} template -> ${out.name}" }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("${tmpl.label} Template (3p)") }
            }
        }

        DesktopToolId.IMAGES_TO_PDF -> {
            var images by remember { mutableStateOf<List<File>>(emptyList()) }
            Text("Images selected: ${images.size}", style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(onClick = {
                val picked = DesktopFileDialogs.pickMultipleFiles("Add Images", "png", "jpg", "jpeg")
                if (picked.isNotEmpty()) images = images + picked
            }, modifier = Modifier.fillMaxWidth()) { Text("Add Images...") }
            Button(
                onClick = {
                    val out = saveFile("Save Images PDF", "photos.pdf") ?: return@Button
                    state.runToolJob("Images to PDF", openOutputOnSuccess = out) {
                        state.manipulator.imagesToPdf(images, out, ImagePageSize.A4).map { "Created -> ${out.name}" }
                    }
                },
                enabled = images.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Create PDF from Images") }

            HorizontalDivider()
            SectionLabel("IMAGE LAB (RESIZE & CONVERT)")
            var targetFmt by remember { mutableStateOf("jpg") }
            var maxWidthPx by remember { mutableStateOf<Int?>(1920) }
            var jpgQuality by remember { mutableStateOf(0.85f) }
            FluentSegmentedRow(
                options = listOf("png" to "PNG", "jpg" to "JPG"),
                selected = targetFmt,
                onSelect = { targetFmt = it }
            )
            FluentSegmentedRow(
                options = listOf(null to "Original", 1920 to "1920px", 1280 to "1280px"),
                selected = maxWidthPx,
                onSelect = { maxWidthPx = it }
            )
            if (targetFmt == "jpg") {
                FluentSegmentedRow(
                    options = listOf(0.90f to "90%", 0.75f to "75%", 0.60f to "60%"),
                    selected = jpgQuality,
                    onSelect = { jpgQuality = it }
                )
            }
            OutlinedButton(
                onClick = {
                    val dir = pickFolder("Select Output Folder for Converted Images") ?: return@OutlinedButton
                    state.runToolJob("Batch Convert Images", outputTarget = dir) {
                        state.manipulator.batchConvertImages(images, dir, targetFmt, maxWidthPx, jpgQuality)
                            .map { n -> "Converted $n image(s) -> ${dir.name}" }
                    }
                },
                enabled = images.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Batch Resize / Convert Images") }
        }

        DesktopToolId.PDF_TO_IMAGES -> {
            Button(
                onClick = {
                    val src = activeFile ?: return@Button
                    val dir = pickFolder("Select Output Folder") ?: return@Button
                    state.runToolJob("Export PNGs", outputTarget = dir) {
                        state.manipulator.pdfToImages(src, dir, asPng = true).map { n -> "Exported $n PNGs to ${dir.name}" }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Export Pages as PNG") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        pickFolder("Select Output Folder")?.let { dir ->
                            state.runToolJob("Export JPEGs", outputTarget = dir) {
                                state.manipulator.pdfToImages(src, dir, asPng = false).map { n -> "Exported $n JPEGs to ${dir.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Export Pages as JPEG") }

            HorizontalDivider()
            SectionLabel("Stitch Pages into One Image")
            var stitchCols by remember { mutableStateOf(1) }
            var stitchFormat by remember { mutableStateOf("png") }
            FluentSegmentedRow(
                options = listOf(1 to "1 Col", 2 to "2 Col", 3 to "3 Col", 4 to "4 Col"),
                selected = stitchCols,
                onSelect = { stitchCols = it }
            )
            FluentSegmentedRow(
                options = listOf("png" to "PNG", "jpg" to "JPG"),
                selected = stitchFormat,
                onSelect = { stitchFormat = it }
            )
            OutlinedButton(
                onClick = {
                    val src = activeFile ?: return@OutlinedButton
                    val out = saveFile(
                        "Save Stitched Image",
                        "${src.nameWithoutExtension}_sheet.$stitchFormat"
                    ) ?: return@OutlinedButton
                    state.runToolJob("Stitch Pages to Image", outputTarget = out.parentFile) {
                        state.exporter.exportPagesToSingleImage(src, out, cols = stitchCols, format = stitchFormat)
                            .map { "Saved sheet -> ${it.name}" }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Export All Pages as 1 Image") }
        }

        DesktopToolId.COMPARE_PDFS -> {
            Button(
                onClick = {
                    val orig = activeFile ?: return@Button
                    val rev = pickFile("Select Revised PDF", "pdf") ?: return@Button
                    state.runToolJob("Compare PDFs") {
                        state.compressionAndCompare.comparePdfs(orig, rev).map { res ->
                            state.lastCompareResult = res
                            "Compared ${res.pagesCompared}p • ${"%.1f".format(res.averageDiffPercent)}% visual diff"
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Pick Revised PDF & Compare") }

            state.lastCompareResult?.let { res ->
                Text(
                    "Changed pages: ${res.changedPages.map { it + 1 }.ifEmpty { listOf("None") }}",
                    style = MaterialTheme.typography.labelMedium
                )
                res.diffPreviewBitmap?.let { bmp ->
                    Image(
                        bitmap = bmp.toComposeImageBitmap(),
                        contentDescription = "Visual Diff",
                        modifier = Modifier.fillMaxWidth().height(200.dp)
                    )
                }
                res.textDiffLines.take(8).forEach { line ->
                    Text(line, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        DesktopToolId.OCR_SEARCHABLE -> {
            var selectedLang by remember { mutableStateOf("eng") }
            Text("OCR Language Packs (tessdata_fast):", style = MaterialTheme.typography.labelMedium)
            state.ocrLanguageManager.supportedPacks.forEach { pack ->
                val installed = pack.code in state.installedOcrPacks
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (selectedLang == pack.code) "● ${pack.displayName} (${pack.code})" else "${pack.displayName} (${pack.code})",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f).clickable { selectedLang = pack.code }
                    )
                    if (installed) {
                        OutlinedButton(onClick = {
                            state.ocrLanguageManager.deletePack(pack.code)
                            state.refreshInstalledOcrPacks()
                        }) { Text("Remove") }
                    } else {
                        OutlinedButton(onClick = {
                            state.runToolJob("Download ${pack.code}.traineddata") {
                                state.ocrLanguageManager.downloadPack(pack.code).map {
                                    state.refreshInstalledOcrPacks()
                                    "Installed ${pack.displayName} OCR pack"
                                }
                            }
                        }) { Text("Get") }
                    }
                }
            }
            OutlinedButton(
                onClick = {
                    val f = pickFile("Import .traineddata Pack", "traineddata")
                    if (f != null) {
                        state.runToolJob("Import OCR Pack") {
                            state.ocrLanguageManager.importLocalPack(f, selectedLang).map {
                                state.refreshInstalledOcrPacks()
                                "Imported $selectedLang pack"
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Import Local .traineddata...") }
            Button(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Save Searchable OCR PDF", "${src.nameWithoutExtension}_ocr.pdf")?.let { out ->
                            state.runToolJob("Run Searchable OCR ($selectedLang)", openOutputOnSuccess = out) {
                                state.ocrEngine.makePdfSearchableOcr(src, out, selectedLang)
                                    .map { pages -> "OCR completed on $pages pages -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null && selectedLang in state.installedOcrPacks,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Run Searchable OCR") }
        }

        DesktopToolId.QR_STUDIO -> {
            var qrMode by remember { mutableStateOf("TEXT") } // TEXT, WIFI, VCARD
            var payload by remember { mutableStateOf("https://github.com/SUMESHNANDHA/SumitPDF-Windows") }
            var wifiSsid by remember { mutableStateOf("") }
            var wifiPass by remember { mutableStateOf("") }
            var wifiSec by remember { mutableStateOf("WPA") }
            var vName by remember { mutableStateOf("") }
            var vPhone by remember { mutableStateOf("") }
            var vEmail by remember { mutableStateOf("") }

            FluentSegmentedRow(
                options = listOf("TEXT" to "Text/URL", "WIFI" to "Wi-Fi", "VCARD" to "vCard"),
                selected = qrMode,
                onSelect = { qrMode = it }
            )

            when (qrMode) {
                "WIFI" -> {
                    OutlinedTextField(value = wifiSsid, onValueChange = { wifiSsid = it }, label = { Text("Network Name (SSID)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = wifiPass, onValueChange = { wifiPass = it }, label = { Text("Wi-Fi Password") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    FluentSegmentedRow(
                        options = listOf("WPA" to "WPA", "WEP" to "WEP", "nopass" to "Open"),
                        selected = wifiSec,
                        onSelect = { wifiSec = it }
                    )
                }
                "VCARD" -> {
                    OutlinedTextField(value = vName, onValueChange = { vName = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = vPhone, onValueChange = { vPhone = it }, label = { Text("Phone Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = vEmail, onValueChange = { vEmail = it }, label = { Text("Email Address") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                else -> {
                    OutlinedTextField(value = payload, onValueChange = { payload = it }, label = { Text("Text or URL") }, modifier = Modifier.fillMaxWidth())
                }
            }

            val resolvedPayload = when (qrMode) {
                "WIFI" -> buildWifiQrPayload(wifiSsid, wifiPass, wifiSec)
                "VCARD" -> buildVCardQrPayload(vName, vPhone, vEmail)
                else -> payload
            }

            Button(
                onClick = {
                    val out = saveFile("Save QR PNG", "qr_code.png") ?: return@Button
                    state.runToolJob("Generate QR Code", outputTarget = out) {
                        state.compressionAndCompare.generateQrCodePng(resolvedPayload, out).map { "Saved QR -> ${out.name}" }
                    }
                },
                enabled = when (qrMode) {
                    "WIFI" -> wifiSsid.isNotBlank()
                    "VCARD" -> vName.isNotBlank()
                    else -> payload.isNotBlank()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save QR Code PNG") }
        }

        DesktopToolId.BATCH_WIZARD -> {
            var inDir by remember { mutableStateOf<File?>(null) }
            var outDir by remember { mutableStateOf<File?>(null) }
            OutlinedButton(onClick = { inDir = pickFolder("Select Source Folder") }, modifier = Modifier.fillMaxWidth()) {
                Text(inDir?.name?.let { "In: $it" } ?: "Pick Input Folder...")
            }
            OutlinedButton(onClick = { outDir = pickFolder("Select Output Folder") }, modifier = Modifier.fillMaxWidth()) {
                Text(outDir?.name?.let { "Out: $it" } ?: "Pick Output Folder...")
            }
            Button(
                onClick = {
                    val i = inDir ?: return@Button
                    val o = outDir ?: return@Button
                    state.runToolJob("Batch Compress", outputTarget = o) {
                        Result.success(state.batchRunner.runBatchCompress(i, o, 1024L * 1024L).summary)
                    }
                },
                enabled = inDir != null && outDir != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Batch Compress (< 1 MB)") }
            OutlinedButton(
                onClick = {
                    val i = inDir
                    val o = outDir
                    if (i != null && o != null) {
                        state.runToolJob("Batch Clean Metadata") {
                            Result.success(state.batchRunner.runBatchMetadataStrip(i, o).summary)
                        }
                    }
                },
                enabled = inDir != null && outDir != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Batch Clean Metadata") }
            OutlinedButton(
                onClick = {
                    val i = inDir
                    val o = outDir
                    if (i != null && o != null) {
                        state.runToolJob("Batch Export Markdown") {
                            Result.success(state.batchRunner.runBatchExport(i, o, ExportFormat.MARKDOWN).summary)
                        }
                    }
                },
                enabled = inDir != null && outDir != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Batch Export to Markdown") }
            OutlinedButton(
                onClick = {
                    val i = inDir
                    val o = outDir
                    if (i != null && o != null) {
                        state.runToolJob("Batch Bates Numbering") {
                            Result.success(state.batchRunner.runBatchBates(i, o, "BATCH-").summary)
                        }
                    }
                },
                enabled = inDir != null && outDir != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Batch Continuous Bates #") }
            OutlinedButton(
                onClick = {
                    val i = inDir
                    val o = outDir
                    if (i != null && o != null) {
                        state.runToolJob("Batch Searchable OCR (eng)") {
                            Result.success(state.batchRunner.runBatchOcr(i, o, state.ocrEngine, "eng").summary)
                        }
                    }
                },
                enabled = inDir != null && outDir != null && "eng" in state.installedOcrPacks,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Batch Searchable OCR (eng)") }
            OutlinedButton(
                onClick = {
                    val i = inDir
                    val o = outDir
                    if (i != null && o != null) {
                        state.runToolJob("Batch Watermark") {
                            Result.success(state.batchRunner.runBatchWatermark(i, o, WatermarkOptions("CONFIDENTIAL")).summary)
                        }
                    }
                },
                enabled = inDir != null && outDir != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Batch Watermark (CONFIDENTIAL)") }
            var batchPwd by remember { mutableStateOf("") }
            OutlinedTextField(
                value = batchPwd,
                onValueChange = { batchPwd = it },
                label = { Text("Batch Protection Password") },
                supportingText = if (batchPwd.isBlank()) ({ Text("Enter a password to protect files") }) else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = {
                    val i = inDir
                    val o = outDir
                    if (i != null && o != null && batchPwd.isNotBlank()) {
                        state.runToolJob("Batch Encrypt (AES-256)", outputTarget = o) {
                            Result.success(state.batchRunner.runBatchProtect(i, o, batchPwd).summary)
                        }
                    }
                },
                enabled = inDir != null && outDir != null && batchPwd.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Password Protect Folder (256-bit)") }
            OutlinedButton(
                onClick = {
                    val i = inDir
                    val o = outDir
                    if (i != null && o != null && batchPwd.isNotBlank()) {
                        state.runToolJob("Batch Remove Password", outputTarget = o) {
                            Result.success(state.batchRunner.runBatchUnlock(i, o, batchPwd).summary)
                        }
                    }
                },
                enabled = inDir != null && outDir != null && batchPwd.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Remove Passwords from Folder") }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun ToolEntryCard(title: String, subtitle: String, pair: ToolFamilyPair, onClick: () -> Unit) {
    val borderColor = LocalBorderColor.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(30.dp).clip(RoundedCornerShape(6.dp)).background(pair.container),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(pair.accent))
            }
            Column {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun parsePageRanges(spec: String, maxPages: Int): List<Int> {
    val out = mutableListOf<Int>()
    spec.split(',').map { it.trim() }.filter { it.isNotEmpty() }.forEach { part ->
        if ('-' in part) {
            val bounds = part.split('-')
            val s = (bounds.getOrNull(0)?.toIntOrNull() ?: 1).coerceIn(1, maxPages)
            val e = (bounds.getOrNull(1)?.toIntOrNull() ?: s).coerceIn(s, maxPages)
            for (p in s..e) out += (p - 1)
        } else {
            part.toIntOrNull()?.let { p ->
                if (p in 1..maxPages) out += (p - 1)
            }
        }
    }
    return out.distinct()
}

private fun pickFile(title: String, vararg extensions: String): File? =
    DesktopFileDialogs.pickFile(title, *extensions)

private fun saveFile(title: String, defaultName: String): File? =
    DesktopFileDialogs.saveFile(title, defaultName, defaultName.substringAfterLast('.', "pdf"))

private fun pickFolder(title: String): File? =
    DesktopFileDialogs.pickFolder(title)

internal fun computeTargetSizeBytes(amountText: String, unit: String): Long {
    val parsed = amountText.trim().toDoubleOrNull()?.coerceAtLeast(0.05) ?: 1.0
    return if (unit.equals("MB", ignoreCase = true)) {
        (parsed * 1024.0 * 1024.0).toLong()
    } else {
        (parsed * 1024.0).toLong()
    }
}

internal fun formatHumanSize(bytes: Long): String {
    val kb = bytes / 1024.0
    return if (kb >= 1024.0) {
        "${"%.2f".format(kb / 1024.0)} MB"
    } else {
        "${bytes / 1024} KB"
    }
}

internal fun buildWifiQrPayload(ssid: String, password: String, security: String = "WPA"): String =
    "WIFI:T:$security;S:$ssid;P:$password;;"

internal fun buildVCardQrPayload(name: String, phone: String, email: String): String =
    buildString {
        appendLine("BEGIN:VCARD")
        appendLine("VERSION:3.0")
        appendLine("FN:$name")
        if (phone.isNotBlank()) appendLine("TEL:$phone")
        if (email.isNotBlank()) appendLine("EMAIL:$email")
        append("END:VCARD")
    }

@Composable
private fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    androidx.compose.material3.Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 34.dp),
        enabled = enabled,
        shape = RoundedCornerShape(6.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
        content = content
    )
}

@Composable
private fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    androidx.compose.material3.OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 34.dp),
        enabled = enabled,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, LocalBorderColor.current),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
        content = content
    )
}

@Composable
private fun <T> FluentSegmentedRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    val borderColor = LocalBorderColor.current
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            options.forEach { (value, label) ->
                val active = selected == value
                Surface(
                    color = if (active) MaterialTheme.colorScheme.surface else Color.Transparent,
                    shape = RoundedCornerShape(4.dp),
                    border = if (active) BorderStroke(1.dp, borderColor) else null,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { onSelect(value) }
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
