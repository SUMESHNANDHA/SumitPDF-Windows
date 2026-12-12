package com.sumeshnandha.pdfstudio.desktop.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sumeshnandha.pdfstudio.desktop.CanvasOverlayMode
import com.sumeshnandha.pdfstudio.desktop.DesktopToolId
import com.sumeshnandha.pdfstudio.desktop.DesktopWorkspaceState
import com.sumeshnandha.pdfstudio.domain.model.BatesNumberOptions
import com.sumeshnandha.pdfstudio.domain.model.CompressionLevel
import com.sumeshnandha.pdfstudio.domain.model.CropScope
import com.sumeshnandha.pdfstudio.domain.model.ExportFormat
import com.sumeshnandha.pdfstudio.domain.model.ImagePageSize
import com.sumeshnandha.pdfstudio.domain.model.PageNumberOptions
import com.sumeshnandha.pdfstudio.domain.model.PaperLineSpacingMm
import com.sumeshnandha.pdfstudio.domain.model.PaperTemplateType
import com.sumeshnandha.pdfstudio.domain.model.PaperTint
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
                ToolEntryCard("Create PDF", "Markdown or Paper Templates", palette.scanCreate) {
                    state.activeTool = DesktopToolId.CREATE_PDF
                }
                ToolEntryCard("Photos to PDF", "Convert PNG/JPG images", palette.scanCreate) {
                    state.activeTool = DesktopToolId.IMAGES_TO_PDF
                }

                SectionLabel("COMBINE & ARRANGE")
                ToolEntryCard("Combine PDFs", "Merge multiple PDFs", palette.combineArrange) {
                    state.activeTool = DesktopToolId.MERGE
                }
                ToolEntryCard("Split & Extract", "Page ranges or burst", palette.combineArrange) {
                    state.activeTool = DesktopToolId.SPLIT_EXTRACT
                }
                ToolEntryCard("Crop & Auto-Trim", "Margins & white trim", palette.combineArrange) {
                    state.activeTool = DesktopToolId.CROP_TRIM
                }

                SectionLabel("SIGN, MARKUP & FORMS")
                ToolEntryCard("Sign, Markup & Redact", "Text, Stamps, Shapes, Notes", palette.signCoral) {
                    state.activeTool = DesktopToolId.SIGN_MARKUP_REDACT
                }
                ToolEntryCard("Forms & Field Designer", "Fill or create AcroForm fields", palette.signCoral) {
                    state.inspectActiveForms()
                    state.activeTool = DesktopToolId.FORMS_DESIGNER
                }

                SectionLabel("EXTRACT & CONVERT")
                ToolEntryCard("Searchable OCR", "Tess4J multi-script + RTL", palette.textViolet) {
                    state.refreshInstalledOcrPacks()
                    state.activeTool = DesktopToolId.OCR_SEARCHABLE
                }
                ToolEntryCard("Extract & Convert", "DOCX, XLSX, CSV, EPUB, MD", palette.textViolet) {
                    state.activeTool = DesktopToolId.EXTRACT_CONVERT
                }
                ToolEntryCard("PDF to Images", "Export pages as PNG / JPG", palette.textViolet) {
                    state.activeTool = DesktopToolId.PDF_TO_IMAGES
                }

                SectionLabel("SHRINK, PROTECT & BATCH")
                ToolEntryCard("Shrink File Size", "Vector-safe & target KB/MB", palette.shrinkProtect) {
                    state.activeTool = DesktopToolId.COMPRESS
                }
                ToolEntryCard("Lock / Unlock PDF", "AES-256 password protection", palette.shrinkProtect) {
                    state.activeTool = DesktopToolId.LOCK_UNLOCK
                }
                ToolEntryCard("Clean, PDF/A & Repair", "Metadata strip, archival, fix", palette.shrinkProtect) {
                    state.activeTool = DesktopToolId.METADATA_PDFA_REPAIR
                }

                SectionLabel("UTILITIES & FOXIT EXTRAS")
                ToolEntryCard("Watermark, Page # & Bates", "Headers, footers, Bates IDs", palette.combineArrange) {
                    state.activeTool = DesktopToolId.WATERMARK_NUMBERS
                }
                ToolEntryCard("Compare PDFs", "Visual pixel + text diff", palette.textViolet) {
                    state.activeTool = DesktopToolId.COMPARE_PDFS
                }
                ToolEntryCard("QR Code Studio", "Generate offline QR PNG", palette.scanCreate) {
                    state.activeTool = DesktopToolId.QR_STUDIO
                }
                ToolEntryCard("Batch Folder Wizard", "Compress, Clean, Export folders", palette.shrinkProtect) {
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
                    text = activeTool.name.replace('_', ' '),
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

    when (tool) {
        DesktopToolId.MERGE -> {
            var queue by remember { mutableStateOf(listOfNotNull(activeFile)) }
            Text("Queued PDFs (${queue.size}):", style = MaterialTheme.typography.labelMedium)
            queue.forEachIndexed { idx, f ->
                Text("${idx + 1}. ${f.name}", style = MaterialTheme.typography.bodyMedium)
            }
            OutlinedButton(onClick = {
                pickFile("Add PDF to Merge", "pdf")?.let { queue = queue + it }
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Add PDF...")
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
            ) { Text("Burst All Pages to Folder") }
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
                label = { Text("Bates Prefix") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Save Bates PDF", "${src.nameWithoutExtension}_bates.pdf")?.let { out ->
                            state.runToolJob("Add Bates Numbers", openOutputOnSuccess = out) {
                                state.manipulator.addBatesNumbers(src, out, BatesNumberOptions(prefix = batesPrefix))
                                    .map { "Added Bates # -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Apply Bates Numbering") }
        }

        DesktopToolId.COMPRESS -> {
            var level by remember { mutableStateOf(CompressionLevel.UNDER_1MB) }
            var customKb by remember { mutableStateOf("750") }
            CompressionLevel.entries.forEach { lvl ->
                OutlinedButton(
                    onClick = { level = lvl },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (level == lvl) "✓ ${lvl.label}" else lvl.label)
                }
            }
            if (level == CompressionLevel.CUSTOM) {
                OutlinedTextField(
                    value = customKb,
                    onValueChange = { customKb = it },
                    label = { Text("Target Size (KB)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Button(
                onClick = {
                    val src = activeFile ?: return@Button
                    val out = saveFile("Save Compressed PDF", "${src.nameWithoutExtension}_compressed.pdf") ?: return@Button
                    val target = if (level == CompressionLevel.CUSTOM) (customKb.toLongOrNull() ?: 500L) * 1024L else level.targetBytes
                    state.runToolJob("Compress PDF", openOutputOnSuccess = out) {
                        state.compressionAndCompare.compressPdf(src, out, target).map { rep ->
                            state.lastCompressionReport = rep
                            "Saved ${rep.savingsPercent}% (${rep.compressedBytes / 1024} KB)"
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Compress Active PDF") }

            state.lastCompressionReport?.let { rep ->
                Text(
                    "Last: ${rep.originalBytes / 1024} KB → ${rep.compressedBytes / 1024} KB (${rep.savingsPercent}% saved)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        DesktopToolId.LOCK_UNLOCK -> {
            var pwd by remember { mutableStateOf("") }
            OutlinedTextField(
                value = pwd,
                onValueChange = { pwd = it },
                label = { Text("Password") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val src = activeFile ?: return@Button
                    val out = saveFile("Save Encrypted PDF", "${src.nameWithoutExtension}_locked.pdf") ?: return@Button
                    state.runToolJob("Lock PDF (AES-256)", openOutputOnSuccess = out) {
                        state.manipulator.protectPdf(src, out, pwd).map { "Locked -> ${out.name}" }
                    }
                },
                enabled = activeFile != null && pwd.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Lock with AES-256") }
            OutlinedButton(
                onClick = {
                    activeFile?.let { src ->
                        saveFile("Save Unlocked PDF", "${src.nameWithoutExtension}_unlocked.pdf")?.let { out ->
                            state.runToolJob("Unlock PDF", openOutputOnSuccess = out) {
                                state.manipulator.unlockPdf(src, out, pwd).map { "Unlocked -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null && pwd.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Remove Password") }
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
                        saveFile("Save PDF/A", "${src.nameWithoutExtension}_pdfa.pdf")?.let { out ->
                            state.runToolJob("Archive PDF/A", openOutputOnSuccess = out) {
                                state.manipulator.pdfToPdfA(src, out).map { "Archived PDF/A -> ${out.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Convert to PDF/A (sRGB)") }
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
        }

        DesktopToolId.SIGN_MARKUP_REDACT -> {
            Text(
                "Select a mode below, then click anywhere on the PDF page to place it:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = state.overlayLabelText,
                onValueChange = { state.overlayLabelText = it },
                label = { Text("Stamp / Text / Note Content") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            listOf(
                CanvasOverlayMode.STAMP to "Stamp Box",
                CanvasOverlayMode.TEXT_NOTE to "Text Overlay",
                CanvasOverlayMode.HIGHLIGHT to "Highlight Strip",
                CanvasOverlayMode.SHAPE_RECT to "Rectangle Shape",
                CanvasOverlayMode.SHAPE_ARROW to "Arrow Shape",
                CanvasOverlayMode.STICKY_NOTE to "Sticky Note",
                CanvasOverlayMode.REDACT_BOX to "True Redact Box"
            ).forEach { (mode, label) ->
                OutlinedButton(
                    onClick = { state.overlayMode = if (state.overlayMode == mode) CanvasOverlayMode.NONE else mode },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (state.overlayMode == mode) "✓ Active: $label" else label)
                }
            }
            val pendingCount = state.pendingTextEdits.size + state.pendingMarkups.size +
                state.pendingShapes.size + state.pendingStickyNotes.size +
                state.pendingAnnotations.size + state.pendingRedactions.values.sumOf { it.size }
            Text("Pending overlays: $pendingCount", style = MaterialTheme.typography.labelMedium)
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
            Text("Form Designer (Foxit Extra):", style = MaterialTheme.typography.labelMedium)
            OutlinedButton(
                onClick = {
                    state.overlayLabelText = "field_${System.currentTimeMillis() % 1000}"
                    state.overlayMode = CanvasOverlayMode.FORM_FIELD
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (state.overlayMode == CanvasOverlayMode.FORM_FIELD) "Click on Page to Place Field" else "+ Add Text Form Field") }
        }

        DesktopToolId.EXTRACT_CONVERT -> {
            ExportFormat.entries.forEach { fmt ->
                OutlinedButton(
                    onClick = {
                        activeFile?.let { src ->
                            saveFile("Export ${fmt.label}", "${src.nameWithoutExtension}.${fmt.extension}")?.let { out ->
                                state.runToolJob("Export ${fmt.extension.uppercase()}") {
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
            PaperTemplateType.entries.forEach { tmpl ->
                OutlinedButton(
                    onClick = {
                        saveFile("Save ${tmpl.label} Paper", "${tmpl.name.lowercase()}.pdf")?.let { out ->
                            state.runToolJob("Create ${tmpl.label}", openOutputOnSuccess = out) {
                                state.manipulator.createPaperTemplatePdf(
                                    out, 3, tmpl, ImagePageSize.A4, PaperTint.ARCHIVAL, PaperLineSpacingMm.COLLEGE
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
                pickFile("Add Image", "png", "jpg", "jpeg")?.let { images = images + it }
            }, modifier = Modifier.fillMaxWidth()) { Text("Add Image...") }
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
        }

        DesktopToolId.PDF_TO_IMAGES -> {
            Button(
                onClick = {
                    val src = activeFile ?: return@Button
                    val dir = pickFolder("Select Output Folder") ?: return@Button
                    state.runToolJob("Export PNGs") {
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
                            state.runToolJob("Export JPEGs") {
                                state.manipulator.pdfToImages(src, dir, asPng = false).map { n -> "Exported $n JPEGs to ${dir.name}" }
                            }
                        }
                    }
                },
                enabled = activeFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Export Pages as JPEG") }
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
            var payload by remember { mutableStateOf("https://sumitpdf.local") }
            OutlinedTextField(value = payload, onValueChange = { payload = it }, label = { Text("Text / URL / Wi-Fi") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    val out = saveFile("Save QR PNG", "qr_code.png") ?: return@Button
                    state.runToolJob("Generate QR Code") {
                        state.compressionAndCompare.generateQrCodePng(payload, out).map { "Saved QR -> ${out.name}" }
                    }
                },
                enabled = payload.isNotBlank(),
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
                    state.runToolJob("Batch Compress") {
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
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)).background(pair.container),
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

private fun pickFile(title: String, vararg extensions: String): File? {
    val dialog = FileDialog(null as Frame?, title, FileDialog.LOAD).apply {
        setFilenameFilter { _, name -> extensions.any { ext -> name.endsWith(".$ext", ignoreCase = true) } }
        isVisible = true
    }
    val dir = dialog.directory ?: return null
    val file = dialog.file ?: return null
    return File(dir, file)
}

private fun saveFile(title: String, defaultName: String): File? {
    val dialog = FileDialog(null as Frame?, title, FileDialog.SAVE).apply {
        file = defaultName
        isVisible = true
    }
    val dir = dialog.directory ?: return null
    val file = dialog.file ?: return null
    return File(dir, file)
}

private fun pickFolder(title: String): File? {
    val chooser = JFileChooser().apply {
        dialogTitle = title
        fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
        isAcceptAllFileFilterUsed = false
    }
    return if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null
}
