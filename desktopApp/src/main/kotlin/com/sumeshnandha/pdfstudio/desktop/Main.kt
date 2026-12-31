package com.sumeshnandha.pdfstudio.desktop

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.sumeshnandha.pdfstudio.desktop.ui.BottomStatusBar
import com.sumeshnandha.pdfstudio.desktop.ui.CenterPdfCanvas
import com.sumeshnandha.pdfstudio.desktop.ui.DesktopFileDialogs
import com.sumeshnandha.pdfstudio.desktop.ui.DesktopRibbonBar
import com.sumeshnandha.pdfstudio.desktop.ui.HomeToolsDashboard
import com.sumeshnandha.pdfstudio.desktop.ui.LeftDocumentRail
import com.sumeshnandha.pdfstudio.desktop.ui.RightInspectorPanel
import com.sumeshnandha.pdfstudio.desktop.ui.SumitPdfSplashScreen
import com.sumeshnandha.pdfstudio.desktop.ui.TabStripBar
import com.sumeshnandha.pdfstudio.desktop.ui.VisualPageOrganizerView
import com.sumeshnandha.pdfstudio.ui.theme.PdfStudioTheme
import java.awt.FileDialog
import java.awt.datatransfer.DataFlavor
import java.awt.dnd.DnDConstants
import java.awt.dnd.DropTarget
import java.awt.dnd.DropTargetAdapter
import java.awt.dnd.DropTargetDropEvent
import java.io.File

fun main(args: Array<String>) = application {
    val workspaceState = remember { DesktopWorkspaceState() }
    val windowState = rememberWindowState(
        size = DpSize(workspaceState.initialWindowWidthDp.dp, workspaceState.initialWindowHeightDp.dp)
    )

    DisposableEffect(Unit) {
        var pendingTool: DesktopToolId? = null
        val filesToOpen = mutableListOf<File>()
        for (arg in args) {
            if (arg.startsWith("--tool=", ignoreCase = true)) {
                pendingTool = when (arg.substringAfter('=').lowercase()) {
                    "compress" -> DesktopToolId.COMPRESS
                    "unlock", "unprotect" -> DesktopToolId.LOCK_UNLOCK
                    "ocr" -> DesktopToolId.OCR_SEARCHABLE
                    "merge" -> DesktopToolId.MERGE
                    else -> null
                }
            } else {
                val f = File(arg)
                if (f.exists() && f.extension.equals("pdf", ignoreCase = true)) {
                    filesToOpen += f
                }
            }
        }
        val tool = pendingTool
        if (tool != null && filesToOpen.isNotEmpty()) {
            workspaceState.openFileForTool(filesToOpen.first(), tool)
            filesToOpen.drop(1).forEach { workspaceState.openFile(it) }
        } else {
            filesToOpen.forEach { workspaceState.openFile(it) }
            if (tool != null) workspaceState.openToolInInspector(tool)
        }
        onDispose {
            workspaceState.persistWindowSize(
                windowState.size.width.value.toInt(),
                windowState.size.height.value.toInt()
            )
            workspaceState.disposeAll()
        }
    }

    val windowIcon = remember {
        runCatching {
            val stream = Thread.currentThread().contextClassLoader.getResourceAsStream("sumitpdf.png")
            stream?.use { javax.imageio.ImageIO.read(it)?.toComposeImageBitmap()?.let(::BitmapPainter) }
        }.getOrNull()
    }

    val activeTitle = workspaceState.activeDoc?.title
    val windowTitle = if (workspaceState.isHomeTabActive || activeTitle.isNullOrBlank()) {
        "SumitPDF"
    } else {
        "$activeTitle — SumitPDF"
    }

    Window(
        onCloseRequest = ::exitApplication,
        state = windowState,
        title = windowTitle,
        icon = windowIcon,
        onPreviewKeyEvent = { event ->
            if (event.type != KeyEventType.KeyDown) return@Window false
            when {
                event.isCtrlPressed && event.key == Key.O -> {
                    pickPdfFile()?.let { workspaceState.openFile(it) }
                    true
                }
                event.isCtrlPressed && event.isShiftPressed && event.key == Key.S -> {
                    savePdfFile(workspaceState.activeDoc?.title)?.let { workspaceState.saveActiveCopy(it) }
                    true
                }
                event.isCtrlPressed && event.key == Key.S -> {
                    workspaceState.activeDoc?.let { doc ->
                        val target = File(doc.uriString)
                        if (workspaceState.hasPendingEdits()) {
                            workspaceState.applyPendingOverlaysAndSave(target)
                        } else {
                            workspaceState.saveActiveCopy(target)
                        }
                    }
                    true
                }
                event.isCtrlPressed && event.key == Key.F -> {
                    workspaceState.showRightInspector = true
                    workspaceState.inspectorSection = InspectorSection.SEARCH
                    true
                }
                event.isCtrlPressed && event.key == Key.P -> {
                    workspaceState.printActive()
                    true
                }
                event.isCtrlPressed && event.key == Key.W -> {
                    workspaceState.activeTabUri?.let { workspaceState.closeTab(it) }
                    true
                }
                event.isCtrlPressed && event.key == Key.Tab -> {
                    workspaceState.switchToNextTab(reverse = event.isShiftPressed)
                    true
                }
                event.key == Key.F11 -> {
                    workspaceState.isPresentationMode = !workspaceState.isPresentationMode
                    true
                }
                event.key == Key.Escape && workspaceState.isPresentationMode -> {
                    workspaceState.isPresentationMode = false
                    true
                }
                else -> false
            }
        },
        onKeyEvent = { event ->
            if (event.type != KeyEventType.KeyDown) return@Window false
            when {
                event.isCtrlPressed && event.key == Key.Z -> {
                    workspaceState.undoLastPendingEdit()
                    true
                }
                event.key == Key.Delete -> {
                    if (!workspaceState.deleteSelectedOverlay() && workspaceState.activeDoc != null && !workspaceState.isHomeTabActive) {
                        workspaceState.pendingDeletePageConfirm = true
                    }
                    true
                }
                event.key == Key.PageDown -> {
                    workspaceState.nextPage()
                    true
                }
                event.key == Key.PageUp -> {
                    workspaceState.previousPage()
                    true
                }
                else -> false
            }
        }
    ) {
        DisposableEffect(window) {
            installFileDropTarget(window) { droppedFiles ->
                droppedFiles
                    .filter { it.isFile && it.extension.equals("pdf", ignoreCase = true) }
                    .forEach { workspaceState.openFile(it) }
            }
            onDispose { }
        }

        PdfStudioTheme(themeMode = workspaceState.themeMode) {
            var showSplash by remember { mutableStateOf(true) }
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(450L)
                showSplash = false
            }

            Crossfade(targetState = showSplash) { splashing ->
                if (workspaceState.pendingDeletePageConfirm && workspaceState.activeDoc != null) {
                    val pageNum = (workspaceState.activeDoc?.currentPage ?: 0) + 1
                    AlertDialog(
                        onDismissRequest = { workspaceState.pendingDeletePageConfirm = false },
                        shape = RoundedCornerShape(12.dp),
                        title = { Text("Delete Page $pageNum?") },
                        text = { Text("This removes page $pageNum from the active PDF copy. You can cancel to keep it.") },
                        confirmButton = {
                            Button(
                                onClick = {
                                    workspaceState.pendingDeletePageConfirm = false
                                    workspaceState.deleteCurrentPage()
                                },
                                shape = RoundedCornerShape(6.dp)
                            ) { Text("Delete Page") }
                        },
                        dismissButton = {
                            TextButton(onClick = { workspaceState.pendingDeletePageConfirm = false }) {
                                Text("Cancel")
                            }
                        }
                    )
                }
                if (splashing) {
                    SumitPdfSplashScreen()
                } else if (workspaceState.isLockedByHello) {
                LaunchedEffect(Unit) {
                    workspaceState.unlockWithWindowsHello()
                }
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = androidx.compose.ui.Modifier.fillMaxSize()
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = androidx.compose.ui.Modifier.fillMaxSize()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = androidx.compose.ui.Modifier.padding(24.dp)
                        ) {
                            Text("SumitPDF Locked", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                workspaceState.helloLockMessage ?: "Verify with Windows Hello to open your offline workspace.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = { workspaceState.unlockWithWindowsHello() }) {
                                Text("Unlock with Windows Hello")
                            }
                        }
                    }
                }
            } else {
                Column(modifier = androidx.compose.ui.Modifier.fillMaxSize()) {
                    if (!workspaceState.isPresentationMode) {
                        DesktopRibbonBar(
                            state = workspaceState,
                            onOpenFileClick = {
                                pickPdfFile(window)?.let { workspaceState.openFile(it) }
                            },
                            onSaveAsClick = {
                                savePdfFile(workspaceState.activeDoc?.title, window)?.let {
                                    workspaceState.saveActiveCopy(it)
                                }
                            },
                            onSaveAnnotatedClick = { srcFile ->
                                savePdfFile("${srcFile.nameWithoutExtension}_edited.pdf", window)?.let { out ->
                                    workspaceState.applyPendingOverlaysAndSave(out)
                                }
                            }
                        )
                        TabStripBar(state = workspaceState)
                    }

                    Row(modifier = androidx.compose.ui.Modifier.weight(1f)) {
                        if (!workspaceState.isPresentationMode && workspaceState.showLeftRail && !workspaceState.isHomeTabActive) {
                            LeftDocumentRail(state = workspaceState)
                        }
                        if (workspaceState.isHomeTabActive && !workspaceState.isPresentationMode) {
                            HomeToolsDashboard(
                                state = workspaceState,
                                onOpenFileClick = {
                                    pickPdfFile(window)?.let { workspaceState.openFile(it) }
                                },
                                modifier = androidx.compose.ui.Modifier.weight(1f)
                            )
                        } else if (workspaceState.isVisualPageGridOpen) {
                            VisualPageOrganizerView(
                                state = workspaceState,
                                modifier = androidx.compose.ui.Modifier.weight(1f)
                            )
                        } else {
                            CenterPdfCanvas(
                                state = workspaceState,
                                onOpenFileClick = {
                                    pickPdfFile(window)?.let { workspaceState.openFile(it) }
                                },
                                modifier = androidx.compose.ui.Modifier.weight(1f)
                            )
                        }
                        if (!workspaceState.isPresentationMode && workspaceState.showRightInspector) {
                            RightInspectorPanel(state = workspaceState)
                        }
                    }

                    if (!workspaceState.isPresentationMode) {
                        BottomStatusBar(state = workspaceState)
                    }

                    workspaceState.activeLegalDialog?.let { dlg ->
                        val body = when (dlg) {
                            LegalDialogType.ABOUT -> com.sumeshnandha.pdfstudio.domain.model.DesktopLegalContent.ABOUT_TEXT
                            LegalDialogType.PRIVACY -> com.sumeshnandha.pdfstudio.domain.model.DesktopLegalContent.PRIVACY_POLICY
                            LegalDialogType.TERMS -> com.sumeshnandha.pdfstudio.domain.model.DesktopLegalContent.TERMS_AND_CONDITIONS
                            LegalDialogType.LICENSES -> com.sumeshnandha.pdfstudio.domain.model.DesktopLegalContent.OPEN_SOURCE_LICENSES
                        }
                        AlertDialog(
                            onDismissRequest = { workspaceState.activeLegalDialog = null },
                            shape = RoundedCornerShape(12.dp),
                            title = { Text(dlg.title) },
                            text = {
                                Column(
                                    modifier = Modifier.verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(body, style = MaterialTheme.typography.bodyMedium)
                                    if (dlg == LegalDialogType.ABOUT || dlg == LegalDialogType.PRIVACY) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            TextButton(
                                                onClick = {
                                                    if (!workspaceState.openExternalUrl(com.sumeshnandha.pdfstudio.domain.model.DesktopLegalContent.GITHUB_URL)) {
                                                        workspaceState.copyToClipboard(com.sumeshnandha.pdfstudio.domain.model.DesktopLegalContent.GITHUB_URL)
                                                        workspaceState.statusMessage = "Copied GitHub URL to clipboard"
                                                    }
                                                }
                                            ) {
                                                Text("Open GitHub")
                                            }
                                            TextButton(
                                                onClick = {
                                                    workspaceState.copyToClipboard(com.sumeshnandha.pdfstudio.domain.model.DesktopLegalContent.GITHUB_URL)
                                                    workspaceState.statusMessage = "Copied GitHub link"
                                                }
                                            ) {
                                                Text("Copy Link")
                                            }
                                            TextButton(onClick = { workspaceState.openFeedbackEmail() }) {
                                                Text("Email Support")
                                            }
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                Button(
                                    onClick = { workspaceState.activeLegalDialog = null },
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("Close")
                                }
                            }
                        )
                    }
                }
            }
            }
        }
    }
}

private fun pickPdfFile(parent: ComposeWindow? = null): File? =
    DesktopFileDialogs.pickFile("Open PDF", "pdf")

private fun savePdfFile(suggestedName: String?, parent: ComposeWindow? = null): File? =
    DesktopFileDialogs.saveFile("Save PDF As", suggestedName ?: "document.pdf", "pdf")

private fun installFileDropTarget(window: ComposeWindow, onFilesDropped: (List<File>) -> Unit) {
    DropTarget(window.contentPane, object : DropTargetAdapter() {
        override fun drop(dtde: DropTargetDropEvent) {
            try {
                dtde.acceptDrop(DnDConstants.ACTION_COPY)
                val transferable = dtde.transferable
                if (transferable.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                    @Suppress("UNCHECKED_CAST")
                    val files = transferable.getTransferData(DataFlavor.javaFileListFlavor) as? List<File>
                    if (!files.isNullOrEmpty()) {
                        onFilesDropped(files)
                    }
                }
                dtde.dropComplete(true)
            } catch (_: Exception) {
                dtde.dropComplete(false)
            }
        }
    })
}
