package com.sumeshnandha.pdfstudio.desktop.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
        // Hero Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SumitPdfBrandMark(size = 46.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "SumitPDF Offline Workstation",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            "100% private, zero-cloud PDF studio. Drop PDFs anywhere or pick a tool below.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Button(onClick = onOpenFileClick) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Open PDF (Ctrl+O)")
                }
            }
        }

        // All Tools Bento Grid + Synonym Search
        var toolQuery by remember { mutableStateOf("") }
        val allToolEntries = remember(palette) {
            listOf(
                Triple("Combine PDFs", "Merge multiple PDFs", "merge join combine") to (Icons.Rounded.MergeType to palette.combineArrange to { state.openToolInInspector(DesktopToolId.MERGE) }),
                Triple("Split PDF", "Ranges or single pages", "split extract burst pages") to (Icons.AutoMirrored.Rounded.CallSplit to palette.combineArrange to { state.openToolInInspector(DesktopToolId.SPLIT_EXTRACT) }),
                Triple("Shrink File Size", "Target KB / MB presets", "compress shrink reduce size") to (Icons.Rounded.Compress to palette.shrinkProtect to { state.openToolInInspector(DesktopToolId.COMPRESS) }),
                Triple("Recognize Text (OCR)", "Make scanned PDFs searchable", "ocr tess4j scan searchable text") to (Icons.Rounded.DocumentScanner to palette.textViolet to { state.refreshInstalledOcrPacks(); state.openToolInInspector(DesktopToolId.OCR_SEARCHABLE) }),
                Triple("Extract & Convert", "Word, Excel, CSV, EPUB, HTML", "export convert docx xlsx csv epub html xml") to (Icons.Rounded.TableChart to palette.textViolet to { state.openToolInInspector(DesktopToolId.EXTRACT_CONVERT) }),
                Triple("Office / Clipboard → PDF", "Convert documents or clipboard", "office docx xlsx pptx html clipboard") to (Icons.Rounded.ContentPaste to palette.scanCreate to { state.openToolInInspector(DesktopToolId.OFFICE_TO_PDF) }),
                Triple("Sign, Stamp & Redact", "Text, shapes, notes & black-out", "sign stamp markup highlight redact pencil") to (Icons.Rounded.Verified to palette.signCoral to { state.activeRibbonTab = RibbonTab.COMMENT_EDIT; state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT) }),
                Triple("Fillable Forms", "Fill or create form fields", "acroform form checkbox dropdown xfdf") to (Icons.Rounded.DynamicForm to palette.signCoral to { state.inspectActiveForms(); state.openToolInInspector(DesktopToolId.FORMS_DESIGNER) }),
                Triple("Crop, Resize & Lock Edits", "Trim margins, A4 or flatten", "crop trim flatten normalize a4") to (Icons.Rounded.Crop to palette.combineArrange to { state.openToolInInspector(DesktopToolId.CROP_TRIM) }),
                Triple("Headers & Legal #", "Watermarks, page # & Bates", "watermark header footer bates page numbers") to (Icons.Rounded.FormatListNumbered to palette.combineArrange to { state.openToolInInspector(DesktopToolId.WATERMARK_NUMBERS) }),
                Triple("Photos to PDF", "PNG / JPG images to PDF", "images photos jpg png") to (Icons.Rounded.PhotoLibrary to palette.scanCreate to { state.openToolInInspector(DesktopToolId.IMAGES_TO_PDF) }),
                Triple("Create PDF", "Notes & paper templates", "create blank lined grid cornell markdown") to (Icons.Rounded.EditNote to palette.scanCreate to { state.openToolInInspector(DesktopToolId.CREATE_PDF) }),
                Triple("PDF to Images", "Export pages as PNG / JPG", "images png jpg export") to (Icons.Rounded.Image to palette.textViolet to { state.openToolInInspector(DesktopToolId.PDF_TO_IMAGES) }),
                Triple("Password Protect", "Strong 256-bit encryption", "lock unlock password aes-256 permissions") to (Icons.Rounded.Lock to palette.shrinkProtect to { state.openToolInInspector(DesktopToolId.LOCK_UNLOCK) }),
                Triple("Digital Certificate Sign", "Sign with .pfx / .p12 file", "x509 pkcs12 pfx p12 certificate digital signature") to (Icons.Rounded.VerifiedUser to palette.signCoral to { state.openToolInInspector(DesktopToolId.X509_SIGN) }),
                Triple("Clean, Archive & Repair", "Hidden data, PDF/A & fix", "sanitize metadata purge pdf/a repair") to (Icons.Rounded.CleaningServices to palette.shrinkProtect to { state.openToolInInspector(DesktopToolId.METADATA_PDFA_REPAIR) }),
                Triple("Compare PDFs", "Visual & text diff", "compare diff changes") to (Icons.AutoMirrored.Rounded.CompareArrows to palette.textViolet to { state.openToolInInspector(DesktopToolId.COMPARE_PDFS) }),
                Triple("QR Code Studio", "Offline QR code PNG", "qr barcode") to (Icons.Rounded.QrCode2 to palette.scanCreate to { state.openToolInInspector(DesktopToolId.QR_STUDIO) }),
                Triple("Batch Folder Process", "Process whole folders at once", "batch folder bulk") to (Icons.Rounded.Build to palette.shrinkProtect to { state.openToolInInspector(DesktopToolId.BATCH_WIZARD) }),
                Triple("Automated Workflows", "Run multi-step sequences", "macro chain workflow automate") to (Icons.Rounded.PlayArrow to palette.textViolet to { state.openToolInInspector(DesktopToolId.MACRO_CHAINS) })
            )
        }
        val filteredTools = remember(toolQuery, allToolEntries) {
            val q = toolQuery.trim().lowercase()
            if (q.isEmpty()) allToolEntries else allToolEntries.filter { (meta, _) ->
                meta.first.lowercase().contains(q) || meta.second.lowercase().contains(q) || meta.third.contains(q)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("All Tools", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = toolQuery,
                onValueChange = { toolQuery = it },
                placeholder = { Text("Search tools (e.g. shrink, ocr, bates, flatten)...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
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

        // Recent Documents
        if (state.recentFiles.isNotEmpty()) {
            HorizontalDivider(color = borderColor)
            Text("Recent Documents", style = MaterialTheme.typography.titleLarge)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.recentFiles.forEach { doc ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { state.openFile(File(doc.uriString)) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(doc.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                Text(
                                    doc.uriString,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                "${doc.pageCount} pages",
                                style = MaterialTheme.typography.labelMedium,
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
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .width(230.dp)
            .height(74.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(pair.container),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = pair.accent, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}
