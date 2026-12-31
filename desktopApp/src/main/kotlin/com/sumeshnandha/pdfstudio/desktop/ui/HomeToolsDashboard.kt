package com.sumeshnandha.pdfstudio.desktop.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallSplit
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.DynamicForm
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MergeType
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sumeshnandha.pdfstudio.desktop.DesktopToolId
import com.sumeshnandha.pdfstudio.desktop.DesktopWorkspaceState
import com.sumeshnandha.pdfstudio.desktop.RibbonTab
import com.sumeshnandha.pdfstudio.ui.components.SumitPdfBrandMark
import com.sumeshnandha.pdfstudio.ui.theme.LocalBorderColor
import com.sumeshnandha.pdfstudio.ui.theme.LocalToolPalette
import com.sumeshnandha.pdfstudio.ui.theme.ToolFamilyPair
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeToolsDashboard(
    state: DesktopWorkspaceState,
    onOpenFileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = LocalBorderColor.current
    val palette = LocalToolPalette.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Interactive Drag-and-Drop Hero
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    SumitPdfBrandMark(size = 44.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            "Drop a PDF here to start",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "100% private & offline • Zero ads • Deterministic local PDF & OCR tools",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenFileClick,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Open PDF (Ctrl+O)")
                    }
                    TextButton(
                        onClick = {
                            DesktopFileDialogs.pickFolder("Browse Folder for PDFs")?.let { dir ->
                                val pdfs = dir.listFiles { f -> f.isFile && f.extension.equals("pdf", ignoreCase = true) }
                                    ?.sortedBy { it.name.lowercase() }
                                    .orEmpty()
                                if (pdfs.isNotEmpty()) {
                                    state.openFile(pdfs.first())
                                } else {
                                    state.statusMessage = "No PDF files found in ${dir.name}"
                                }
                            }
                        },
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("or Browse Folder")
                    }
                }
            }
        }

        // Recent Files Row (above All Tools when present)
        if (state.recentFiles.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Recent Files", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(state.recentFiles.take(8)) { doc ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier
                                .width(240.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { state.openFile(File(doc.uriString)) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        doc.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        if (doc.pageCount > 0) "${doc.pageCount} pages" else "Recent PDF",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            "Compress",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.clickable { state.openFileForTool(File(doc.uriString), DesktopToolId.COMPRESS) }
                                        )
                                        Text(
                                            "Unlock",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.clickable { state.openFileForTool(File(doc.uriString), DesktopToolId.LOCK_UNLOCK) }
                                        )
                                        Text(
                                            "OCR",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.clickable { state.refreshInstalledOcrPacks(); state.openFileForTool(File(doc.uriString), DesktopToolId.OCR_SEARCHABLE) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // All Tools Bento Grid + Synonym Search
        var toolQuery by remember { mutableStateOf("") }
        val allToolEntries = remember(palette) {
            listOf(
                Triple("Merge PDFs", "Combine files into one", "merge join combine") to (Icons.Rounded.MergeType to palette.combineArrange to { state.openToolInInspector(DesktopToolId.MERGE) }),
                Triple("Split PDF", "Extract pages or split files", "split extract burst pages") to (Icons.AutoMirrored.Rounded.CallSplit to palette.combineArrange to { state.openToolInInspector(DesktopToolId.SPLIT_EXTRACT) }),
                Triple("Compress PDF", "Reduce file size (KB / MB)", "compress shrink reduce size") to (Icons.Rounded.Compress to palette.shrinkProtect to { state.openToolInInspector(DesktopToolId.COMPRESS) }),
                Triple("Make Scans Searchable", "Recognize text in scanned PDFs", "ocr tess4j scan searchable text") to (Icons.Rounded.DocumentScanner to palette.textViolet to { state.refreshInstalledOcrPacks(); state.openToolInInspector(DesktopToolId.OCR_SEARCHABLE) }),
                Triple("Convert PDF", "Text-based Word, Excel & Text", "export convert docx xlsx csv epub html xml") to (Icons.Rounded.TableChart to palette.textViolet to { state.openToolInInspector(DesktopToolId.EXTRACT_CONVERT) }),
                Triple("Files & Clipboard to PDF", "Convert documents or clipboard", "office docx xlsx pptx html clipboard") to (Icons.Rounded.ContentPaste to palette.scanCreate to { state.openToolInInspector(DesktopToolId.OFFICE_TO_PDF) }),
                Triple("Annotate, Sign & Redact", "Add text, signatures & blackout", "annotate sign stamp markup highlight redact pencil") to (Icons.Rounded.Verified to palette.signCoral to { state.activeRibbonTab = RibbonTab.COMMENT_EDIT; state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT) }),
                Triple("Fillable Forms (Beta)", "Fill out or create form fields", "acroform form checkbox dropdown xfdf beta") to (Icons.Rounded.DynamicForm to palette.signCoral to { state.inspectActiveForms(); state.openToolInInspector(DesktopToolId.FORMS_DESIGNER) }),
                Triple("Crop & Resize", "Trim margins, A4 or lock edits", "crop trim flatten normalize a4") to (Icons.Rounded.Crop to palette.combineArrange to { state.openToolInInspector(DesktopToolId.CROP_TRIM) }),
                Triple("Page Numbers & Watermark", "Add headers, footers & stamps", "watermark header footer bates page numbers") to (Icons.Rounded.FormatListNumbered to palette.combineArrange to { state.openToolInInspector(DesktopToolId.WATERMARK_NUMBERS) }),
                Triple("Photos to PDF", "PNG / JPG images to PDF", "images photos jpg png") to (Icons.Rounded.PhotoLibrary to palette.scanCreate to { state.openToolInInspector(DesktopToolId.IMAGES_TO_PDF) }),
                Triple("Create Blank PDF", "Start from templates or notes", "create blank lined grid cornell markdown") to (Icons.Rounded.EditNote to palette.scanCreate to { state.openToolInInspector(DesktopToolId.CREATE_PDF) }),
                Triple("PDF to Images", "Save pages as PNG or JPG", "images png jpg export") to (Icons.Rounded.Image to palette.textViolet to { state.openToolInInspector(DesktopToolId.PDF_TO_IMAGES) }),
                Triple("Lock / Unlock PDF", "Add or remove a PDF password", "lock unlock remove password decrypt bank statement aes-256 permissions") to (Icons.Rounded.Lock to palette.shrinkProtect to { state.openToolInInspector(DesktopToolId.LOCK_UNLOCK) }),
                Triple("Digital Certificate Sign", "Sign with .pfx / .p12 file", "x509 pkcs12 pfx p12 certificate digital signature") to (Icons.Rounded.VerifiedUser to palette.signCoral to { state.openToolInInspector(DesktopToolId.X509_SIGN) }),
                Triple("Clean & Archive", "Remove hidden data & archive", "sanitize metadata purge pdf/a") to (Icons.Rounded.CleaningServices to palette.shrinkProtect to { state.openToolInInspector(DesktopToolId.METADATA_PDFA_REPAIR) }),
                Triple("Repair Damaged PDF", "Fix corrupted or unreadable files", "repair recover fix damaged corrupt") to (Icons.Rounded.AutoFixHigh to palette.shrinkProtect to { state.openToolInInspector(DesktopToolId.METADATA_PDFA_REPAIR) }),
                Triple("Compare Two PDFs", "Highlight differences side-by-side", "compare diff changes") to (Icons.AutoMirrored.Rounded.CompareArrows to palette.textViolet to { state.openToolInInspector(DesktopToolId.COMPARE_PDFS) }),
                Triple("QR Code Studio", "Generate offline QR images", "qr barcode") to (Icons.Rounded.QrCode2 to palette.scanCreate to { state.openToolInInspector(DesktopToolId.QR_STUDIO) }),
                Triple("Batch Process", "Run tools on entire folders", "batch folder bulk") to (Icons.Rounded.Build to palette.shrinkProtect to { state.openToolInInspector(DesktopToolId.BATCH_WIZARD) }),
                Triple("Automated Workflows", "Run multi-step sequences", "macro chain workflow automate") to (Icons.Rounded.PlayArrow to palette.textViolet to { state.openToolInInspector(DesktopToolId.MACRO_CHAINS) })
            )
        }
        val essentialTitles = remember {
            setOf(
                "Merge PDFs",
                "Split PDF",
                "Compress PDF",
                "Make Scans Searchable",
                "Convert PDF",
                "Annotate, Sign & Redact",
                "Photos to PDF",
                "Lock / Unlock PDF"
            )
        }
        val filteredTools = remember(toolQuery, allToolEntries, state.isSimpleMode) {
            val q = toolQuery.trim().lowercase()
            if (q.isNotEmpty()) {
                allToolEntries.filter { (meta, _) ->
                    meta.first.lowercase().contains(q) || meta.second.lowercase().contains(q) || meta.third.contains(q)
                }
            } else if (state.isSimpleMode) {
                allToolEntries.filter { (meta, _) -> meta.first in essentialTitles }
            } else {
                allToolEntries
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (state.isSimpleMode && toolQuery.isBlank()) "Essential Tools" else "All Tools",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (state.isSimpleMode && toolQuery.isBlank()) {
                    TextButton(onClick = { state.updateSimpleMode(false) }, shape = RoundedCornerShape(6.dp)) {
                        Text("Show all ${allToolEntries.size} tools (Advanced)")
                    }
                }
            }
            OutlinedTextField(
                value = toolQuery,
                onValueChange = { toolQuery = it },
                placeholder = { Text("Search tools (e.g. compress, ocr, bates, redact)...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.width(360.dp)
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            filteredTools.forEach { (meta, action) ->
                DashboardToolCard(meta.first, meta.second, action.first.first, action.first.second, action.second)
            }
        }

        // Recent Documents removed from bottom — now rendered above All Tools
    }
}

@Composable
private fun DashboardToolCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    pair: ToolFamilyPair,
    onClick: () -> Unit
) {
    val borderColor = LocalBorderColor.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .width(236.dp)
            .height(72.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(pair.container),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = pair.accent, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
