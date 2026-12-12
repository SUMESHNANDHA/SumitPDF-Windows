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
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

        // All Tools Bento Grid
        Text("All Tools", style = MaterialTheme.typography.titleLarge)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            DashboardToolCard("Combine PDFs", "Merge multiple PDFs", Icons.Rounded.MergeType, palette.combineArrange) {
                state.openToolInInspector(DesktopToolId.MERGE)
            }
            DashboardToolCard("Split & Extract", "Page ranges or burst", Icons.AutoMirrored.Rounded.CallSplit, palette.combineArrange) {
                state.openToolInInspector(DesktopToolId.SPLIT_EXTRACT)
            }
            DashboardToolCard("Shrink File Size", "Target KB/MB presets", Icons.Rounded.Compress, palette.shrinkProtect) {
                state.openToolInInspector(DesktopToolId.COMPRESS)
            }
            DashboardToolCard("Searchable OCR", "Tess4J multi-script", Icons.Rounded.DocumentScanner, palette.textViolet) {
                state.refreshInstalledOcrPacks()
                state.openToolInInspector(DesktopToolId.OCR_SEARCHABLE)
            }
            DashboardToolCard("Extract & Convert", "DOCX, XLSX, CSV, EPUB", Icons.Rounded.TableChart, palette.textViolet) {
                state.openToolInInspector(DesktopToolId.EXTRACT_CONVERT)
            }
            DashboardToolCard("Sign, Stamp & Markup", "Text, Shapes, Redact", Icons.Rounded.Verified, palette.signCoral) {
                state.activeRibbonTab = RibbonTab.COMMENT_EDIT
                state.openToolInInspector(DesktopToolId.SIGN_MARKUP_REDACT)
            }
            DashboardToolCard("Forms & Designer", "Fill or add fields", Icons.Rounded.DynamicForm, palette.signCoral) {
                state.inspectActiveForms()
                state.openToolInInspector(DesktopToolId.FORMS_DESIGNER)
            }
            DashboardToolCard("Crop & Auto-Trim", "Margins & white trim", Icons.Rounded.Crop, palette.combineArrange) {
                state.openToolInInspector(DesktopToolId.CROP_TRIM)
            }
            DashboardToolCard("Watermark & Bates", "Headers, Page #, Bates", Icons.Rounded.FormatListNumbered, palette.combineArrange) {
                state.openToolInInspector(DesktopToolId.WATERMARK_NUMBERS)
            }
            DashboardToolCard("Photos to PDF", "PNG / JPG to PDF", Icons.Rounded.PhotoLibrary, palette.scanCreate) {
                state.openToolInInspector(DesktopToolId.IMAGES_TO_PDF)
            }
            DashboardToolCard("Create PDF", "Markdown & templates", Icons.Rounded.EditNote, palette.scanCreate) {
                state.openToolInInspector(DesktopToolId.CREATE_PDF)
            }
            DashboardToolCard("PDF to Images", "Export PNG / JPEG", Icons.Rounded.Image, palette.textViolet) {
                state.openToolInInspector(DesktopToolId.PDF_TO_IMAGES)
            }
            DashboardToolCard("Lock / Unlock", "AES-256 encryption", Icons.Rounded.Lock, palette.shrinkProtect) {
                state.openToolInInspector(DesktopToolId.LOCK_UNLOCK)
            }
            DashboardToolCard("Clean, PDF/A & Repair", "Metadata, archival, fix", Icons.Rounded.CleaningServices, palette.shrinkProtect) {
                state.openToolInInspector(DesktopToolId.METADATA_PDFA_REPAIR)
            }
            DashboardToolCard("Compare PDFs", "Visual + text diff", Icons.AutoMirrored.Rounded.CompareArrows, palette.textViolet) {
                state.openToolInInspector(DesktopToolId.COMPARE_PDFS)
            }
            DashboardToolCard("QR Code Studio", "Offline QR PNG", Icons.Rounded.QrCode2, palette.scanCreate) {
                state.openToolInInspector(DesktopToolId.QR_STUDIO)
            }
            DashboardToolCard("Batch Wizard", "Process whole folders", Icons.Rounded.Build, palette.shrinkProtect) {
                state.openToolInInspector(DesktopToolId.BATCH_WIZARD)
            }
            DashboardToolCard("Repair PDF", "Recover damaged pages", Icons.Rounded.AutoFixHigh, palette.shrinkProtect) {
                state.openToolInInspector(DesktopToolId.METADATA_PDFA_REPAIR)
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
