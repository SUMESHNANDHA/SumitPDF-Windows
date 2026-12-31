package com.sumeshnandha.pdfstudio.desktop

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import com.sumeshnandha.pdfstudio.data.desktop.DesktopBatchRunner
import com.sumeshnandha.pdfstudio.data.desktop.DesktopCompressionAndCompare
import com.sumeshnandha.pdfstudio.data.desktop.DesktopDocToPdfConverter
import com.sumeshnandha.pdfstudio.data.desktop.DesktopHighDemandEngine
import com.sumeshnandha.pdfstudio.data.desktop.DesktopIndexedCache
import com.sumeshnandha.pdfstudio.data.desktop.DesktopOcrEngine
import com.sumeshnandha.pdfstudio.data.desktop.DesktopOcrLanguageManager
import com.sumeshnandha.pdfstudio.data.desktop.DesktopPdfExporter
import com.sumeshnandha.pdfstudio.data.desktop.DesktopPdfManipulator
import com.sumeshnandha.pdfstudio.data.desktop.DesktopPreferences
import com.sumeshnandha.pdfstudio.data.desktop.DesktopSettingsState
import com.sumeshnandha.pdfstudio.data.desktop.DesktopSignatureVault
import com.sumeshnandha.pdfstudio.data.desktop.DesktopTtsPlayer
import com.sumeshnandha.pdfstudio.data.desktop.DesktopUpdateChecker
import com.sumeshnandha.pdfstudio.data.desktop.DesktopWaveCEngine
import com.sumeshnandha.pdfstudio.data.desktop.PasswordRequiredException
import com.sumeshnandha.pdfstudio.data.desktop.PdfBoxDesktopSession
import com.sumeshnandha.pdfstudio.data.desktop.WindowsHelloGate
import com.sumeshnandha.pdfstudio.data.desktop.WindowsHelloResult
import com.sumeshnandha.pdfstudio.data.desktop.WindowsShellIntegration
import com.sumeshnandha.pdfstudio.domain.model.AcroFormFieldItem
import com.sumeshnandha.pdfstudio.domain.model.AppThemeMode
import com.sumeshnandha.pdfstudio.domain.model.BatesNumberOptions
import com.sumeshnandha.pdfstudio.domain.model.BookmarkItem
import com.sumeshnandha.pdfstudio.domain.model.CompareResult
import com.sumeshnandha.pdfstudio.domain.model.CompressionReport
import com.sumeshnandha.pdfstudio.domain.model.CropScope
import com.sumeshnandha.pdfstudio.domain.model.DesktopLegalContent
import com.sumeshnandha.pdfstudio.domain.model.DocumentSource
import com.sumeshnandha.pdfstudio.domain.model.ExportFormat
import com.sumeshnandha.pdfstudio.domain.model.HeaderFooterOptions
import com.sumeshnandha.pdfstudio.domain.model.ImagePageSize
import com.sumeshnandha.pdfstudio.domain.model.MacroChain
import com.sumeshnandha.pdfstudio.domain.model.MacroStepType
import com.sumeshnandha.pdfstudio.domain.model.MarkupType
import com.sumeshnandha.pdfstudio.domain.model.MeasurementSegment
import com.sumeshnandha.pdfstudio.domain.model.NormalizedPoint
import com.sumeshnandha.pdfstudio.domain.model.PageNumberOptions
import com.sumeshnandha.pdfstudio.domain.model.PaperLineSpacingMm
import com.sumeshnandha.pdfstudio.domain.model.PaperTemplateType
import com.sumeshnandha.pdfstudio.domain.model.PaperTint
import com.sumeshnandha.pdfstudio.domain.model.PdfAValidationReport
import com.sumeshnandha.pdfstudio.domain.model.PdfAnnotationItem
import com.sumeshnandha.pdfstudio.domain.model.PdfAttachmentItem
import com.sumeshnandha.pdfstudio.domain.model.PdfCommentSummaryItem
import com.sumeshnandha.pdfstudio.domain.model.PdfDocumentItem
import com.sumeshnandha.pdfstudio.domain.model.PdfInkStrokeItem
import com.sumeshnandha.pdfstudio.domain.model.PdfLayerItem
import com.sumeshnandha.pdfstudio.domain.model.PdfOutlineItem
import com.sumeshnandha.pdfstudio.domain.model.PdfPermissionOptions
import com.sumeshnandha.pdfstudio.domain.model.PdfSearchMatch
import com.sumeshnandha.pdfstudio.domain.model.PdfShapeAnnotation
import com.sumeshnandha.pdfstudio.domain.model.PdfStickyNote
import com.sumeshnandha.pdfstudio.domain.model.PdfTextEditItem
import com.sumeshnandha.pdfstudio.domain.model.PdfTextMarkupItem
import com.sumeshnandha.pdfstudio.domain.model.PlatformRect
import com.sumeshnandha.pdfstudio.domain.model.SavedSignatureItem
import com.sumeshnandha.pdfstudio.domain.model.ShapeKind
import com.sumeshnandha.pdfstudio.domain.model.WatermarkOptions
import com.sumeshnandha.pdfstudio.ui.viewer.OpenTabsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

enum class DesktopToolId(val displayTitle: String) {
    MERGE("Merge PDFs"),
    SPLIT_EXTRACT("Split PDF"),
    PAGE_ORGANIZER("Page Organizer"),
    CROP_TRIM("Crop & Resize"),
    WATERMARK_NUMBERS("Page Numbers & Watermark"),
    COMPRESS("Compress PDF"),
    LOCK_UNLOCK("Lock / Unlock PDF"),
    METADATA_PDFA_REPAIR("Clean & Archive"),
    SIGN_MARKUP_REDACT("Annotate, Sign & Redact"),
    X509_SIGN("Digital Certificate Sign"),
    FORMS_DESIGNER("Fillable Forms (Beta)"),
    COMMENTS_MANAGER("Comments"),
    EXTRACT_CONVERT("Convert PDF"),
    OFFICE_TO_PDF("Files & Clipboard to PDF"),
    CREATE_PDF("Create Blank PDF"),
    IMAGES_TO_PDF("Photos to PDF"),
    PDF_TO_IMAGES("PDF to Images"),
    COMPARE_PDFS("Compare Two PDFs"),
    OCR_SEARCHABLE("Make Scans Searchable"),
    QR_STUDIO("QR Code Studio"),
    BATCH_WIZARD("Batch Process"),
    MACRO_CHAINS("Automated Workflows")
}

enum class CanvasOverlayMode {
    NONE,
    HAND,
    TEXT_NOTE,
    HIGHLIGHT,
    UNDERLINE,
    STRIKETHROUGH,
    SQUIGGLY,
    STAMP,
    SIGNATURE_IMAGE,
    SHAPE_RECT,
    SHAPE_ARROW,
    SHAPE_OVAL,
    SHAPE_CALLOUT,
    SHAPE_POLYGON,
    SHAPE_CLOUD,
    INK_PENCIL,
    INK_ERASER,
    STICKY_NOTE,
    REDACT_BOX,
    MEASURE_DISTANCE,
    MEASURE_PERIMETER,
    MEASURE_AREA,
    FORM_FIELD
}

enum class LeftRailTab(val label: String) {
    THUMBNAILS("Pages"),
    OUTLINE("Contents"),
    BOOKMARKS("Bookmarks"),
    LAYERS("Layers"),
    ATTACHMENTS("Files")
}

enum class RibbonTab(val label: String) {
    HOME("Home"),
    COMMENT_EDIT("Annotate & Sign"),
    ORGANIZE("Organize"),
    CONVERT_OCR("Convert & OCR"),
    PROTECT_BATCH("Protect & Batch"),
    SETTINGS("Settings")
}

@Immutable
data class TextBoxPromptState(
    val pageIndex: Int,
    val normX: Float,
    val normY: Float,
    val existingId: String? = null,
    val initialText: String = "",
    val isStickyNote: Boolean = false
)

enum class InspectorSection(val label: String) {
    TOOL_OPTIONS("Options"),
    INSPECT("Properties"),
    SEARCH("Find")
}

enum class LegalDialogType(val title: String) {
    ABOUT("About SumitPDF"),
    PRIVACY("Privacy Policy"),
    TERMS("Terms & Conditions"),
    LICENSES("Open-Source Licenses")
}

@Immutable
data class TextSelectionState(
    val pageIndex: Int,
    val rect: PlatformRect,
    val text: String
)

@Immutable
data class TabDocumentState(
    val uriString: String,
    val title: String,
    val documentHash: String = "",
    val pageCount: Int = 0,
    val fileSizeBytes: Long = 0L,
    val currentPage: Int = 0,
    val zoomFactor: Float = 1.0f,
    val rotationDegrees: Int = 0,
    val isBookSpread: Boolean = false,
    val isNightFilter: Boolean = false,
    val outline: List<PdfOutlineItem> = emptyList(),
    val isPasswordProtected: Boolean = false,
    val passwordError: String? = null,
    val pageDimensionsLabel: String = ""
)

private class LruPageBitmapCache(private val maxBytes: Long) {
    private val map = LinkedHashMap<String, ImageBitmap>(32, 0.75f, true)
    private var currentBytes = 0L

    @Synchronized
    fun get(key: String): ImageBitmap? = map[key]

    @Synchronized
    fun put(key: String, bitmap: ImageBitmap) {
        val size = bitmap.width.toLong() * bitmap.height.toLong() * 4L
        if (size > maxBytes) return
        map.remove(key)?.let { prev ->
            currentBytes -= prev.width.toLong() * prev.height.toLong() * 4L
        }
        map[key] = bitmap
        currentBytes += size
        val it = map.entries.iterator()
        while (currentBytes > maxBytes && it.hasNext()) {
            val evicted = it.next()
            currentBytes -= evicted.value.width.toLong() * evicted.value.height.toLong() * 4L
            it.remove()
        }
    }

    @Synchronized
    fun evictPrefix(prefix: String) {
        val it = map.entries.iterator()
        while (it.hasNext()) {
            val entry = it.next()
            if (entry.key.startsWith(prefix)) {
                currentBytes -= entry.value.width.toLong() * entry.value.height.toLong() * 4L
                it.remove()
            }
        }
    }
}

class DesktopWorkspaceState(
    private val indexedCache: DesktopIndexedCache = DesktopIndexedCache(),
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
) {
    val manipulator = DesktopPdfManipulator()
    val compressionAndCompare = DesktopCompressionAndCompare()
    val exporter = DesktopPdfExporter()
    val batchRunner = DesktopBatchRunner(manipulator, compressionAndCompare, exporter)
    val ocrLanguageManager = DesktopOcrLanguageManager(indexedCache)
    val ocrEngine = DesktopOcrEngine(ocrLanguageManager)
    val preferences = DesktopPreferences()
    val helloGate = WindowsHelloGate()
    val shellIntegration = WindowsShellIntegration()
    val updateChecker = DesktopUpdateChecker()
    val signatureVault = DesktopSignatureVault(indexedCache)
    val ttsPlayer = DesktopTtsPlayer()
    val waveCEngine = DesktopWaveCEngine(manipulator, compressionAndCompare)
    val docToPdfConverter = DesktopDocToPdfConverter(manipulator)
    val highDemandEngine = DesktopHighDemandEngine(manipulator)

    var lastPdfAReport by mutableStateOf<PdfAValidationReport?>(null)
    var isVisualPageGridOpen by mutableStateOf(false)
    var activePolygonPoints by mutableStateOf<List<NormalizedPoint>>(emptyList())
    var selectedOverlayId by mutableStateOf<String?>(null)
    var textBoxPrompt by mutableStateOf<TextBoxPromptState?>(null)
    var textSelection by mutableStateOf<TextSelectionState?>(null)

    var activeLayers by mutableStateOf<List<PdfLayerItem>>(emptyList())
    var activeAttachments by mutableStateOf<List<PdfAttachmentItem>>(emptyList())
    var activeComments by mutableStateOf<List<PdfCommentSummaryItem>>(emptyList())
    var pendingMeasurements by mutableStateOf<List<MeasurementSegment>>(emptyList())
    var measureStartPoint by mutableStateOf<NormalizedPoint?>(null)
    var measureScalePerInch by mutableStateOf(1.0f)
    var measureUnit by mutableStateOf("in")
    var organizerPages by mutableStateOf<List<Pair<Int, Int>>>(emptyList())

    private var savedSettings by mutableStateOf(preferences.load())
    var windowsHelloLockEnabled by mutableStateOf(savedSettings.windowsHelloLockEnabled)
    var askBeforeDownload by mutableStateOf(savedSettings.askBeforeDownload)
    var isSimpleMode by mutableStateOf(savedSettings.isSimpleMode)
        private set
    var isLockedByHello by mutableStateOf(savedSettings.windowsHelloLockEnabled)
    var helloLockMessage by mutableStateOf<String?>(null)
    var installedOcrPacks by mutableStateOf<List<String>>(emptyList())
    var savedSignatures by mutableStateOf<List<SavedSignatureItem>>(emptyList())
    var selectedSignaturePath by mutableStateOf<String?>(null)
    var activeLegalDialog by mutableStateOf<LegalDialogType?>(null)
    var isPresentationMode by mutableStateOf(false)
    var isReaderReflowMode by mutableStateOf(false)
    var readerPageText by mutableStateOf("")
    var isSpeaking by mutableStateOf(false)
    var splitViewFile by mutableStateOf<File?>(null)
    var splitPageBitmap by mutableStateOf<ImageBitmap?>(null)
    var pendingInkStrokes by mutableStateOf<List<PdfInkStrokeItem>>(emptyList())

    val tabsManager = OpenTabsManager()
    private val sessions = mutableMapOf<String, PdfBoxDesktopSession>()
    private val tabStates = mutableStateMapOf<String, TabDocumentState>()
    private val pageBitmapCache = LruPageBitmapCache(180L * 1024L * 1024L)
    private var activeRenderJob: Job? = null
    private var zoomDebounceJob: Job? = null

    var themeMode by mutableStateOf(savedSettings.themeMode)
    var showLeftRail by mutableStateOf(true)
    var showRightInspector by mutableStateOf(false)
    var activeRibbonTab by mutableStateOf(RibbonTab.HOME)
    var isHomeTabActive by mutableStateOf(true)
    var leftRailTab by mutableStateOf(LeftRailTab.THUMBNAILS)
    var inspectorSection by mutableStateOf(InspectorSection.INSPECT)
    var activeTool by mutableStateOf<DesktopToolId?>(null)
    var overlayMode by mutableStateOf(CanvasOverlayMode.NONE)
    var overlayLabelText by mutableStateOf("APPROVED")
    var isBusyTool by mutableStateOf(false)
    var lastCompressionReport by mutableStateOf<CompressionReport?>(null)
    var lastCompareResult by mutableStateOf<CompareResult?>(null)
    var inspectedFormFields by mutableStateOf<List<AcroFormFieldItem>>(emptyList())

    var pendingTextEdits by mutableStateOf<List<PdfTextEditItem>>(emptyList())
    var pendingMarkups by mutableStateOf<List<PdfTextMarkupItem>>(emptyList())
    var pendingShapes by mutableStateOf<List<PdfShapeAnnotation>>(emptyList())
    var pendingStickyNotes by mutableStateOf<List<PdfStickyNote>>(emptyList())
    var pendingAnnotations by mutableStateOf<List<PdfAnnotationItem>>(emptyList())
    var pendingRedactions by mutableStateOf<Map<Int, List<PlatformRect>>>(emptyMap())
    private val pendingUndoStack = mutableListOf<() -> Unit>()

    fun undoLastPendingEdit() {
        val undo = pendingUndoStack.removeLastOrNull()
        if (undo != null) {
            undo()
            statusMessage = "Undid last edit."
        } else {
            statusMessage = "Nothing to undo."
        }
    }

    fun clearPendingEdits() {
        pendingTextEdits = emptyList()
        pendingMarkups = emptyList()
        pendingInkStrokes = emptyList()
        pendingShapes = emptyList()
        pendingStickyNotes = emptyList()
        pendingAnnotations = emptyList()
        pendingRedactions = emptyMap()
        pendingMeasurements = emptyList()
        activePolygonPoints = emptyList()
        pendingUndoStack.clear()
        statusMessage = "Cleared all pending edits."
    }

    var primaryPageBitmap by mutableStateOf<ImageBitmap?>(null)
    var secondaryPageBitmap by mutableStateOf<ImageBitmap?>(null)
    val thumbnailCache = mutableStateMapOf<String, ImageBitmap>()
    val bookmarksByUri = mutableStateMapOf<String, List<BookmarkItem>>()
    var recentFiles by mutableStateOf<List<PdfDocumentItem>>(
        savedSettings.recentFilePaths.mapNotNull { path ->
            val f = File(path)
            if (f.exists() && f.isFile) {
                PdfDocumentItem(
                    uriString = f.absolutePath,
                    name = f.name,
                    sizeBytes = f.length(),
                    pageCount = 0,
                    lastOpenedEpochMs = f.lastModified()
                )
            } else {
                null
            }
        }
    )
    var pendingDeletePageConfirm by mutableStateOf(false)
    var redactStripMetadata by mutableStateOf(false)
    val initialWindowWidthDp: Int get() = savedSettings.windowWidthDp
    val initialWindowHeightDp: Int get() = savedSettings.windowHeightDp

    var searchQuery by mutableStateOf("")
    var searchMatches by mutableStateOf<List<PdfSearchMatch>>(emptyList())
    var isSearching by mutableStateOf(false)
    var statusMessage by mutableStateOf<String?>(null)
    var lastOutputFile by mutableStateOf<File?>(null)
    var isLoadingPage by mutableStateOf(false)

    var activeTabUri by mutableStateOf<String?>(tabsManager.activeUri.value)
        private set

    val activeDoc: TabDocumentState?
        get() = activeTabUri?.let { tabStates[it] }

    fun cycleTheme() {
        themeMode = if (themeMode == AppThemeMode.LIGHT) AppThemeMode.DARK else AppThemeMode.LIGHT
        persistSettings()
    }

    fun setTheme(mode: AppThemeMode) {
        themeMode = mode
        persistSettings()
    }

    fun toggleWindowsHelloLock() {
        windowsHelloLockEnabled = !windowsHelloLockEnabled
        persistSettings()
    }

    fun toggleAskBeforeDownload() {
        askBeforeDownload = !askBeforeDownload
        persistSettings()
    }

    fun updateSimpleMode(simple: Boolean) {
        isSimpleMode = simple
        persistSettings()
        statusMessage = if (simple) "Simple Mode: showing essential tools" else "Advanced Mode: showing all tools (including Beta)"
    }

    fun unlockWithWindowsHello() {
        scope.launch {
            helloLockMessage = "Waiting for Windows Hello..."
            when (helloGate.requestVerification("Unlock SumitPDF Offline Workspace")) {
                WindowsHelloResult.VERIFIED -> {
                    isLockedByHello = false
                    helloLockMessage = null
                }
                WindowsHelloResult.NOT_CONFIGURED -> {
                    isLockedByHello = false
                    helloLockMessage = null
                    statusMessage = "Windows Hello not configured on this PC."
                }
                WindowsHelloResult.CANCELED -> {
                    helloLockMessage = "Verification canceled. Click Unlock to try again."
                }
                WindowsHelloResult.ERROR -> {
                    helloLockMessage = "Could not verify Windows Hello. Try again."
                }
            }
        }
    }

    fun clearTemporaryCache() {
        val deleted = indexedCache.indexedDocsDir.listFiles()?.count { it.delete() } ?: 0
        thumbnailCache.clear()
        pageBitmapCache.evictPrefix("")
        statusMessage = if (deleted > 0) "Cleared memory cache and $deleted legacy cached PDF(s)." else "Cleared memory and thumbnail cache."
    }

    fun persistWindowSize(widthDp: Int, heightDp: Int) {
        val w = widthDp.coerceIn(800, 3840)
        val h = heightDp.coerceIn(560, 2160)
        if (savedSettings.windowWidthDp == w && savedSettings.windowHeightDp == h) return
        savedSettings = savedSettings.copy(windowWidthDp = w, windowHeightDp = h)
        preferences.save(savedSettings)
    }

    fun openFileForTool(file: File, tool: DesktopToolId) {
        openToolInInspector(tool)
        if (tool == DesktopToolId.LOCK_UNLOCK) {
            statusMessage = "Loaded ${file.name} in Lock / Unlock PDF."
            pendingUnlockTargetFile = file
            activeTool = DesktopToolId.LOCK_UNLOCK
            isHomeTabActive = false
            return
        }
        openFile(file)
    }

    var pendingUnlockTargetFile by mutableStateOf<File?>(null)

    fun pendingEditCount(): Int =
        pendingTextEdits.size + pendingMarkups.size + pendingInkStrokes.size +
            pendingShapes.size + pendingStickyNotes.size + pendingAnnotations.size +
            pendingRedactions.values.sumOf { it.size }

    fun hasPendingEdits(): Boolean = pendingEditCount() > 0

    fun refreshInstalledOcrPacks() {
        installedOcrPacks = ocrLanguageManager.installedPackCodes()
    }

    fun checkForUpdates() {
        runToolJob("Checking for updates") {
            updateChecker.checkForUpdates().map { res ->
                if (res.updateAvailable) {
                    updateChecker.openReleasePageInBrowser(res.releaseUrl)
                    "Update available (${res.latestTag}) — opened GitHub Releases."
                } else {
                    "You are up to date (v${res.currentVersion})."
                }
            }
        }
    }

    fun openFeedbackEmail() {
        val subject = java.net.URLEncoder.encode("SumitPDF Windows Feedback", "UTF-8").replace("+", "%20")
        val uri = java.net.URI("mailto:${DesktopLegalContent.SUPPORT_EMAIL}?subject=$subject")
        val launched = runCatching {
            if (java.awt.Desktop.isDesktopSupported() && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.MAIL)) {
                java.awt.Desktop.getDesktop().mail(uri)
                true
            } else {
                false
            }
        }.getOrDefault(false)
        if (launched) {
            statusMessage = "Opened mail client for ${DesktopLegalContent.SUPPORT_EMAIL}"
        } else {
            copyToClipboard(DesktopLegalContent.SUPPORT_EMAIL)
            statusMessage = "Copied support email: ${DesktopLegalContent.SUPPORT_EMAIL}"
        }
    }

    fun openGitHubIssues() {
        if (!openExternalUrl(DesktopLegalContent.GITHUB_ISSUES_URL)) {
            copyToClipboard(DesktopLegalContent.GITHUB_ISSUES_URL)
            statusMessage = "Copied issues link to clipboard"
        }
    }

    fun openExternalUrl(url: String): Boolean {
        return runCatching {
            if (java.awt.Desktop.isDesktopSupported() && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                java.awt.Desktop.getDesktop().browse(java.net.URI(url))
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }

    fun copyToClipboard(text: String) {
        runCatching {
            val selection = java.awt.datatransfer.StringSelection(text)
            java.awt.Toolkit.getDefaultToolkit().systemClipboard.setContents(selection, selection)
        }
    }

    fun openOutputFile(file: File) {
        if (!file.exists()) {
            statusMessage = "File not found: ${file.name}"
            return
        }
        if (file.isFile && file.extension.equals("pdf", ignoreCase = true)) {
            openFile(file)
        } else {
            runCatching {
                if (java.awt.Desktop.isDesktopSupported() && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.OPEN)) {
                    java.awt.Desktop.getDesktop().open(file)
                }
            }.onFailure {
                showInFolder(file)
            }
        }
    }

    fun showInFolder(file: File) {
        runCatching {
            val os = System.getProperty("os.name", "").lowercase()
            if (os.contains("win")) {
                if (file.isFile) {
                    ProcessBuilder("explorer.exe", "/select,\"${file.absolutePath}\"").start()
                } else {
                    ProcessBuilder("explorer.exe", "\"${file.absolutePath}\"").start()
                }
            } else if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().open(if (file.isDirectory) file else file.parentFile)
            }
        }.onFailure {
            statusMessage = "Folder: ${file.parentFile?.absolutePath ?: file.absolutePath}"
        }
    }

    fun exportDiagnosticsLog(outputFile: File) {
        val version = System.getProperty("sumitpdf.version", "1.3.3")
        val rt = Runtime.getRuntime()
        val usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024)
        val maxMb = rt.maxMemory() / (1024 * 1024)
        val logText = buildString {
            appendLine("=== SumitPDF Windows Error Report ===")
            appendLine("App Version: $version")
            appendLine("OS: ${System.getProperty("os.name")} ${System.getProperty("os.version")} (${System.getProperty("os.arch")})")
            appendLine("Java: ${System.getProperty("java.version")} (${System.getProperty("java.vendor")})")
            appendLine("JVM Memory: ${usedMb} MB / ${maxMb} MB")
            appendLine("Theme Mode: ${themeMode.name}")
            appendLine("Windows Hello Lock: $windowsHelloLockEnabled")
            appendLine("Installed OCR Packs: ${installedOcrPacks.joinToString(", ").ifEmpty { "None" }}")
            appendLine("Open Tabs Count: ${tabsManager.tabs.value.size}")
            appendLine("Note: Document names and file contents are excluded for privacy.")
        }
        outputFile.parentFile?.mkdirs()
        outputFile.writeText(logText)
        lastOutputFile = outputFile
        statusMessage = "Saved error report -> ${outputFile.name}"
    }

    private fun persistSettings() {
        val next = DesktopSettingsState(
            themeMode = themeMode,
            windowsHelloLockEnabled = windowsHelloLockEnabled,
            askBeforeDownload = askBeforeDownload,
            isSimpleMode = isSimpleMode
        )
        savedSettings = next
        preferences.save(next)
    }

    fun openFile(file: File, password: String? = null) {
        if (!file.exists() || !file.isFile) {
            statusMessage = "File not found: ${file.name}"
            return
        }
        val path = file.absolutePath
        val source = DocumentSource(uriOrPath = path, displayName = file.name)
        tabsManager.openTab(source, file.name)
        activeTabUri = tabsManager.activeUri.value
        isHomeTabActive = false

        scope.launch {
            isLoadingPage = true
            statusMessage = null
            val session = sessions.getOrPut(path) { PdfBoxDesktopSession(indexedCache) }
            val result = session.open(source, password)
            result.onSuccess { openRes ->
                val state = TabDocumentState(
                    uriString = path,
                    title = openRes.title,
                    documentHash = openRes.documentHash,
                    pageCount = openRes.pageCount,
                    fileSizeBytes = openRes.fileSizeBytes,
                    outline = openRes.outline,
                    isPasswordProtected = false,
                    passwordError = null
                )
                tabStates[path] = state
                recordRecent(state)
                renderActivePages()
            }.onFailure { err ->
                if (err is PasswordRequiredException) {
                    tabStates[path] = TabDocumentState(
                        uriString = path,
                        title = file.name,
                        isPasswordProtected = true,
                        passwordError = if (password != null) "Incorrect password. Try again." else null
                    )
                    primaryPageBitmap = null
                    secondaryPageBitmap = null
                } else {
                    statusMessage = "Could not open ${file.name}. ${friendlyError(err, "It may be corrupted or password-protected.")}"
                }
            }
            isLoadingPage = false
        }
    }

    fun selectTab(uriString: String) {
        tabsManager.selectTab(uriString)
        activeTabUri = tabsManager.activeUri.value
        isHomeTabActive = false
        searchMatches = emptyList()
        renderActivePages()
    }

    fun selectHomeTab() {
        isHomeTabActive = true
    }

    fun openToolInInspector(toolId: DesktopToolId) {
        activeTool = toolId
        inspectorSection = InspectorSection.TOOL_OPTIONS
        showRightInspector = true
    }

    fun switchToNextTab(reverse: Boolean = false) {
        tabsManager.switchToNextTab(reverse)
        activeTabUri = tabsManager.activeUri.value
        textSelection = null
        isHomeTabActive = false
        searchMatches = emptyList()
        renderActivePages()
    }

    fun closeTab(uriString: String) {
        sessions.remove(uriString)?.close()
        tabStates.remove(uriString)
        pageBitmapCache.evictPrefix("$uriString#")
        thumbnailCache.keys.filter { it.startsWith("$uriString#") }.forEach { thumbnailCache.remove(it) }
        val next = tabsManager.closeTab(uriString)
        activeTabUri = tabsManager.activeUri.value
        textSelection = null
        if (next != null) {
            isHomeTabActive = false
            renderActivePages()
        } else {
            isHomeTabActive = true
            primaryPageBitmap = null
            secondaryPageBitmap = null
        }
    }

    fun goToPage(pageIndex: Int) {
        val doc = activeDoc ?: return
        if (doc.pageCount <= 0) return
        val clamped = pageIndex.coerceIn(0, doc.pageCount - 1)
        if (clamped == doc.currentPage && primaryPageBitmap != null) return
        tabStates[doc.uriString] = doc.copy(currentPage = clamped)
        renderActivePages()
    }

    fun nextPage() {
        val doc = activeDoc ?: return
        val step = if (doc.isBookSpread) 2 else 1
        goToPage(doc.currentPage + step)
    }

    fun previousPage() {
        val doc = activeDoc ?: return
        val step = if (doc.isBookSpread) 2 else 1
        goToPage(doc.currentPage - step)
    }

    fun adjustZoom(delta: Float) {
        val doc = activeDoc ?: return
        val nextZoom = (doc.zoomFactor + delta).coerceIn(0.4f, 3.5f)
        tabStates[doc.uriString] = doc.copy(zoomFactor = nextZoom)
        scheduleZoomRerender()
    }

    fun resetZoom() {
        val doc = activeDoc ?: return
        tabStates[doc.uriString] = doc.copy(zoomFactor = 1.0f)
        scheduleZoomRerender()
    }

    fun fitWidthZoom() {
        val doc = activeDoc ?: return
        tabStates[doc.uriString] = doc.copy(zoomFactor = 1.0f)
        scheduleZoomRerender()
    }

    private fun scheduleZoomRerender() {
        zoomDebounceJob?.cancel()
        zoomDebounceJob = scope.launch {
            delay(180L)
            renderActivePages()
        }
    }

    fun rotate90() {
        val doc = activeDoc ?: return
        val nextRot = (doc.rotationDegrees + 90) % 360
        tabStates[doc.uriString] = doc.copy(rotationDegrees = nextRot)
        pageBitmapCache.evictPrefix("${doc.uriString}#")
        thumbnailCache.keys.filter { it.startsWith("${doc.uriString}#") }.forEach { thumbnailCache.remove(it) }
        renderActivePages()
    }

    fun toggleBookSpread() {
        val doc = activeDoc ?: return
        tabStates[doc.uriString] = doc.copy(isBookSpread = !doc.isBookSpread)
        renderActivePages()
    }

    fun toggleNightFilter() {
        val doc = activeDoc ?: return
        tabStates[doc.uriString] = doc.copy(isNightFilter = !doc.isNightFilter)
    }

    fun toggleReaderReflow() {
        isReaderReflowMode = !isReaderReflowMode
        if (isReaderReflowMode) {
            refreshReaderPageText()
        }
    }

    fun refreshReaderPageText() {
        val doc = activeDoc ?: return
        val session = sessions[doc.uriString] ?: return
        scope.launch {
            session.extractPageText(doc.currentPage).onSuccess { txt ->
                readerPageText = txt.ifBlank { "(No selectable text on this page — run Searchable OCR first.)" }
            }
        }
    }

    fun toggleSpeaking() {
        if (isSpeaking) {
            ttsPlayer.stop()
            isSpeaking = false
            statusMessage = "Stopped Read Out Loud."
            return
        }
        val doc = activeDoc ?: return
        val session = sessions[doc.uriString] ?: return
        scope.launch {
            session.extractPageText(doc.currentPage).onSuccess { txt ->
                if (txt.isBlank()) {
                    statusMessage = "No selectable text on this page to read aloud."
                } else {
                    isSpeaking = true
                    statusMessage = "Reading Page ${doc.currentPage + 1} aloud..."
                    ttsPlayer.speakAsync(txt)
                }
            }
        }
    }

    fun openSplitViewFile(file: File?) {
        splitViewFile = file
        if (file == null) {
            splitPageBitmap = null
            return
        }
        scope.launch {
            val splitSession = PdfBoxDesktopSession(indexedCache)
            splitSession.open(DocumentSource(file.absolutePath, file.name)).onSuccess {
                splitSession.renderPage(0, dpi = 120f).onSuccess { bmp ->
                    splitPageBitmap = withContext(Dispatchers.Default) { bmp.toComposeImageBitmap() }
                }
            }
            splitSession.close()
        }
    }

    fun refreshSignatures() {
        savedSignatures = signatureVault.listSignatures()
        if (selectedSignaturePath == null) {
            selectedSignaturePath = savedSignatures.firstOrNull()?.imagePath
        }
    }

    fun addInkStroke(points: List<NormalizedPoint>) {
        val doc = activeDoc ?: return
        if (points.size < 2) return
        pendingInkStrokes = pendingInkStrokes + PdfInkStrokeItem(
            id = "ink_${System.currentTimeMillis()}",
            pageIndex = doc.currentPage,
            points = points
        )
    }

    fun addBookmarkForCurrentPage() {
        val doc = activeDoc ?: return
        val existing = bookmarksByUri[doc.uriString].orEmpty()
        if (existing.any { it.pageIndex == doc.currentPage }) return
        val item = BookmarkItem(
            id = System.currentTimeMillis(),
            documentUri = doc.uriString,
            pageIndex = doc.currentPage,
            label = "Page ${doc.currentPage + 1}",
            createdAtEpochMs = System.currentTimeMillis()
        )
        bookmarksByUri[doc.uriString] = existing + item
        statusMessage = "Bookmarked Page ${doc.currentPage + 1}"
    }

    fun removeBookmark(bookmark: BookmarkItem) {
        val existing = bookmarksByUri[bookmark.documentUri].orEmpty()
        bookmarksByUri[bookmark.documentUri] = existing.filterNot { it.id == bookmark.id }
    }

    fun runSearch(query: String) {
        searchQuery = query
        val doc = activeDoc ?: return
        val session = sessions[doc.uriString] ?: return
        if (query.isBlank()) {
            searchMatches = emptyList()
            return
        }
        scope.launch {
            isSearching = true
            session.search(query).onSuccess { matches ->
                searchMatches = matches
                if (matches.isNotEmpty()) {
                    goToPage(matches.first().pageIndex)
                }
            }
            isSearching = false
        }
    }

    fun deleteCurrentPage() {
        val doc = activeDoc ?: return
        val session = sessions[doc.uriString] ?: return
        if (doc.pageCount <= 1) {
            statusMessage = "Cannot delete the only remaining page."
            return
        }
        scope.launch {
            session.deletePage(doc.currentPage, doc.uriString).onSuccess {
                val newCount = doc.pageCount - 1
                val nextPage = doc.currentPage.coerceAtMost(newCount - 1)
                tabStates[doc.uriString] = doc.copy(pageCount = newCount, currentPage = nextPage)
                thumbnailCache.keys.filter { it.startsWith("${doc.uriString}#") }.forEach { thumbnailCache.remove(it) }
                renderActivePages()
                statusMessage = "Deleted page and saved ${doc.title}"
            }.onFailure { err ->
                statusMessage = "Delete failed: ${friendlyError(err, "Could not delete page.")}"
            }
        }
    }

    fun saveActiveCopy(targetFile: File) {
        val doc = activeDoc ?: return
        val session = sessions[doc.uriString] ?: return
        val overwritingSelf = runCatching { targetFile.canonicalPath == File(doc.uriString).canonicalPath }.getOrDefault(false)
        scope.launch {
            val staged = if (overwritingSelf) {
                File(targetFile.parentFile, "${targetFile.nameWithoutExtension}_tmp_copy_${System.currentTimeMillis()}.pdf")
            } else {
                targetFile
            }
            session.saveCopy(staged.absolutePath).onSuccess {
                if (overwritingSelf && staged.exists()) {
                    sessions.remove(doc.uriString)?.close()
                    pageBitmapCache.evictPrefix("${doc.uriString}#")
                    staged.copyTo(targetFile, overwrite = true)
                    staged.delete()
                    openFile(targetFile)
                }
                lastOutputFile = targetFile
                statusMessage = "Saved to ${targetFile.name}"
            }.onFailure { err ->
                if (overwritingSelf) staged.delete()
                statusMessage = "Save failed: ${friendlyError(err, "Could not save a copy of this PDF.")}"
            }
        }
    }

    fun printActive() {
        val doc = activeDoc ?: return
        val session = sessions[doc.uriString] ?: return
        scope.launch {
            session.printDocument().onFailure { err ->
                statusMessage = "Print failed: ${friendlyError(err, "Could not print this PDF.")}"
            }
        }
    }

    fun requestThumbnail(uriString: String, pageIndex: Int) {
        val key = "$uriString#$pageIndex"
        if (thumbnailCache.containsKey(key)) return
        val doc = tabStates[uriString] ?: return
        val session = sessions[uriString] ?: return
        scope.launch {
            session.renderThumbnail(pageIndex, targetWidthPx = 148, rotationDegrees = doc.rotationDegrees)
                .onSuccess { bmp ->
                    val img = withContext(Dispatchers.Default) { bmp.toComposeImageBitmap() }
                    if (thumbnailCache.size >= 60) {
                        thumbnailCache.keys.firstOrNull()?.let { thumbnailCache.remove(it) }
                    }
                    thumbnailCache[key] = img
                }
        }
    }

    private fun pageCacheKey(uri: String, page: Int, dpi: Int, rot: Int): String =
        "$uri#$page@$dpi#$rot"

    private fun renderActivePages() {
        val doc = activeDoc ?: return
        if (doc.isPasswordProtected || doc.pageCount <= 0) return
        val session = sessions[doc.uriString] ?: return
        val targetDpi = (144f * doc.zoomFactor).roundToInt().coerceIn(96, 240)
        val previewDpi = 72
        val crispKey = pageCacheKey(doc.uriString, doc.currentPage, targetDpi, doc.rotationDegrees)
        val previewKey = pageCacheKey(doc.uriString, doc.currentPage, previewDpi, doc.rotationDegrees)

        activeRenderJob?.cancel()
        activeRenderJob = scope.launch {
            val cachedCrisp = pageBitmapCache.get(crispKey)
            if (cachedCrisp != null) {
                primaryPageBitmap = cachedCrisp
            } else {
                isLoadingPage = true
                val cachedPreview = pageBitmapCache.get(previewKey)
                if (cachedPreview != null) {
                    primaryPageBitmap = cachedPreview
                } else {
                    session.renderPage(doc.currentPage, dpi = previewDpi.toFloat(), rotationDegrees = doc.rotationDegrees)
                        .onSuccess { bmp ->
                            val img = withContext(Dispatchers.Default) { bmp.toComposeImageBitmap() }
                            pageBitmapCache.put(previewKey, img)
                            primaryPageBitmap = img
                        }
                }
                session.renderPage(doc.currentPage, dpi = targetDpi.toFloat(), rotationDegrees = doc.rotationDegrees)
                    .onSuccess { bmp ->
                        val img = withContext(Dispatchers.Default) { bmp.toComposeImageBitmap() }
                        pageBitmapCache.put(crispKey, img)
                        primaryPageBitmap = img
                    }
            }

            if (doc.isBookSpread && doc.currentPage + 1 < doc.pageCount) {
                val secondKey = pageCacheKey(doc.uriString, doc.currentPage + 1, targetDpi, doc.rotationDegrees)
                val cachedSecond = pageBitmapCache.get(secondKey)
                if (cachedSecond != null) {
                    secondaryPageBitmap = cachedSecond
                } else {
                    session.renderPage(doc.currentPage + 1, dpi = targetDpi.toFloat(), rotationDegrees = doc.rotationDegrees)
                        .onSuccess { bmp ->
                            val img = withContext(Dispatchers.Default) { bmp.toComposeImageBitmap() }
                            pageBitmapCache.put(secondKey, img)
                            secondaryPageBitmap = img
                        }
                }
            } else {
                secondaryPageBitmap = null
            }

            if (isReaderReflowMode) {
                refreshReaderPageText()
            }
            val dimLabel = session.getPageDimensionsLabel(doc.currentPage)
            if (dimLabel.isNotEmpty() && tabStates[doc.uriString]?.pageDimensionsLabel != dimLabel) {
                tabStates[doc.uriString]?.let { current ->
                    tabStates[doc.uriString] = current.copy(pageDimensionsLabel = dimLabel)
                }
            }
            refreshLayersAndAttachments()
            isLoadingPage = false

            // Pre-warm +/-1 neighbor pages at low preview DPI
            listOf(doc.currentPage + 1, doc.currentPage - 1)
                .filter { it in 0 until doc.pageCount }
                .forEach { neighbor ->
                    val nKey = pageCacheKey(doc.uriString, neighbor, previewDpi, doc.rotationDegrees)
                    if (pageBitmapCache.get(nKey) == null) {
                        session.renderPage(neighbor, dpi = previewDpi.toFloat(), rotationDegrees = doc.rotationDegrees)
                            .onSuccess { bmp ->
                                val img = withContext(Dispatchers.Default) { bmp.toComposeImageBitmap() }
                                pageBitmapCache.put(nKey, img)
                            }
                    }
                }
        }
    }

    fun refreshLayersAndAttachments() {
        val doc = activeDoc ?: return
        val session = sessions[doc.uriString] ?: return
        scope.launch {
            session.listLayers().onSuccess { activeLayers = it }
            session.listAttachments().onSuccess { activeAttachments = it }
        }
    }

    fun toggleLayerVisibility(name: String, visible: Boolean) {
        val doc = activeDoc ?: return
        val session = sessions[doc.uriString] ?: return
        scope.launch {
            session.setLayerVisibility(name, visible).onSuccess {
                val dimLabel = session.getPageDimensionsLabel(doc.currentPage)
            if (dimLabel.isNotEmpty() && tabStates[doc.uriString]?.pageDimensionsLabel != dimLabel) {
                tabStates[doc.uriString]?.let { current ->
                    tabStates[doc.uriString] = current.copy(pageDimensionsLabel = dimLabel)
                }
            }
            refreshLayersAndAttachments()
                renderActivePages()
            }
        }
    }

    fun extractAttachment(name: String, outFile: File) {
        val doc = activeDoc ?: return
        val session = sessions[doc.uriString] ?: return
        runToolJob("Extract Attachment") {
            session.extractAttachment(name, outFile).map { "Saved attachment -> ${it.name}" }
        }
    }

    fun addTocBookmark(title: String) {
        val doc = activeDoc ?: return
        val session = sessions[doc.uriString] ?: return
        scope.launch {
            session.addOutlineBookmark(title, doc.currentPage, doc.uriString).onSuccess { updated ->
                tabStates[doc.uriString] = doc.copy(outline = updated)
                statusMessage = "Added Contents bookmark '$title' at Page ${doc.currentPage + 1}"
            }
        }
    }

    fun initOrganizerPages() {
        val doc = activeDoc ?: return
        organizerPages = (0 until doc.pageCount).map { it to 0 }
    }

    fun refreshComments() {
        val doc = activeDoc ?: return
        scope.launch {
            val session = sessions[doc.uriString]
            val result = session?.listComments() ?: waveCEngine.listComments(File(doc.uriString))
            result.onSuccess { activeComments = it }
        }
    }

    fun addQuickCommentOnCurrentPage(body: String) {
        val doc = activeDoc ?: return
        val trimmed = body.trim()
        if (trimmed.isEmpty()) return
        val id = "note_${System.currentTimeMillis()}"
        val item = PdfStickyNote(
            id = id,
            pageIndex = doc.currentPage,
            normalizedX = 0.08f,
            normalizedY = 0.08f,
            title = "Note",
            body = trimmed
        )
        pendingStickyNotes = pendingStickyNotes + item
        pendingUndoStack += { pendingStickyNotes = pendingStickyNotes.filterNot { it.id == id } }
        statusMessage = "Added sticky note comment on page ${doc.currentPage + 1} (click Apply & Save to embed)."
    }

    private fun recordRecent(state: TabDocumentState) {
        val item = PdfDocumentItem(
            uriString = state.uriString,
            name = state.title,
            sizeBytes = state.fileSizeBytes,
            pageCount = state.pageCount,
            lastOpenedEpochMs = System.currentTimeMillis(),
            documentHash = state.documentHash
        )
        recentFiles = listOf(item) + recentFiles.filterNot { it.uriString == state.uriString }.take(14)
        savedSettings = savedSettings.copy(recentFilePaths = recentFiles.map { it.uriString })
        preferences.save(savedSettings)
    }

    fun runToolJob(
        label: String,
        openOutputOnSuccess: File? = null,
        outputTarget: File? = openOutputOnSuccess,
        block: suspend () -> Result<String>
    ) {
        scope.launch {
            isBusyTool = true
            statusMessage = "$label..."
            block().onSuccess { msg ->
                statusMessage = msg
                if (outputTarget != null && outputTarget.exists()) {
                    lastOutputFile = outputTarget
                }
                if (openOutputOnSuccess != null && openOutputOnSuccess.exists()) {
                    openFile(openOutputOnSuccess)
                }
            }.onFailure { err ->
                statusMessage = "$label failed: ${friendlyError(err, "Please check the file and try again.")}"
            }
            isBusyTool = false
        }
    }

    fun addCanvasOverlayAt(normX: Float, normY: Float) {
        val doc = activeDoc ?: return
        val page = doc.currentPage
        val id = "ov_${System.currentTimeMillis()}"
        when (overlayMode) {
            CanvasOverlayMode.NONE, CanvasOverlayMode.HAND -> Unit
            CanvasOverlayMode.TEXT_NOTE -> {
                val hitText = pendingTextEdits.lastOrNull {
                    it.pageIndex == page &&
                        normX in it.normalizedX..(it.normalizedX + it.normalizedWidth) &&
                        normY in it.normalizedY..(it.normalizedY + it.normalizedHeight)
                }
                if (hitText != null) {
                    editTextOverlayById(hitText.id)
                } else {
                    textBoxPrompt = TextBoxPromptState(
                        pageIndex = page,
                        normX = normX.coerceIn(0.05f, 0.75f),
                        normY = normY.coerceIn(0.05f, 0.90f),
                        initialText = "",
                        isStickyNote = false
                    )
                }
            }
            CanvasOverlayMode.HIGHLIGHT -> {
                pendingMarkups = pendingMarkups + PdfTextMarkupItem(
                    id = id,
                    pageIndex = page,
                    type = MarkupType.HIGHLIGHT,
                    normalizedX = normX.coerceIn(0.02f, 0.70f),
                    normalizedY = normY.coerceIn(0.02f, 0.94f),
                    normalizedWidth = 0.25f,
                    normalizedHeight = 0.03f
                )
            }
            CanvasOverlayMode.UNDERLINE, CanvasOverlayMode.STRIKETHROUGH, CanvasOverlayMode.SQUIGGLY -> {
                val mType = when (overlayMode) {
                    CanvasOverlayMode.UNDERLINE -> MarkupType.UNDERLINE
                    CanvasOverlayMode.STRIKETHROUGH -> MarkupType.STRIKETHROUGH
                    else -> MarkupType.SQUIGGLY
                }
                pendingMarkups = pendingMarkups + PdfTextMarkupItem(
                    id = id,
                    pageIndex = page,
                    type = mType,
                    normalizedX = normX.coerceIn(0.02f, 0.70f),
                    normalizedY = normY.coerceIn(0.02f, 0.94f),
                    normalizedWidth = 0.25f,
                    normalizedHeight = 0.025f,
                    colorArgb = if (mType == MarkupType.STRIKETHROUGH) 0xFFBE123C else 0xFF0D9488
                )
            }
            CanvasOverlayMode.STAMP -> {
                val item = PdfAnnotationItem.TextStamp(
                    id = id,
                    pageIndex = page,
                    normalizedX = normX.coerceIn(0.05f, 0.70f),
                    normalizedY = normY.coerceIn(0.05f, 0.90f),
                    text = overlayLabelText.ifBlank { "APPROVED" }
                )
                pendingAnnotations = pendingAnnotations + item
                pendingUndoStack += { pendingAnnotations = pendingAnnotations.filterNot { it.id == id } }
            }
            CanvasOverlayMode.SIGNATURE_IMAGE -> {
                val sigPath = selectedSignaturePath
                if (sigPath != null) {
                    pendingAnnotations = pendingAnnotations + PdfAnnotationItem.SignatureStamp(
                        id = id,
                        pageIndex = page,
                        normalizedX = normX.coerceIn(0.05f, 0.70f),
                        normalizedY = normY.coerceIn(0.05f, 0.85f),
                        normalizedWidth = 0.22f,
                        normalizedHeight = 0.09f,
                        imagePath = sigPath
                    )
                } else {
                    statusMessage = "Import a signature image in the Signature Vault first."
                }
            }
            CanvasOverlayMode.SHAPE_RECT, CanvasOverlayMode.SHAPE_OVAL, CanvasOverlayMode.SHAPE_CALLOUT, CanvasOverlayMode.SHAPE_CLOUD -> {
                val kind = when (overlayMode) {
                    CanvasOverlayMode.SHAPE_OVAL -> ShapeKind.OVAL
                    CanvasOverlayMode.SHAPE_CALLOUT -> ShapeKind.CALLOUT
                    CanvasOverlayMode.SHAPE_CLOUD -> ShapeKind.CLOUD
                    else -> ShapeKind.RECTANGLE
                }
                pendingShapes = pendingShapes + PdfShapeAnnotation(
                    id = id,
                    pageIndex = page,
                    kind = kind,
                    startX = normX.coerceIn(0.05f, 0.80f),
                    startY = normY.coerceIn(0.05f, 0.85f),
                    endX = (normX + 0.18f).coerceAtMost(0.95f),
                    endY = (normY + 0.10f).coerceAtMost(0.95f)
                )
            }
            CanvasOverlayMode.SHAPE_POLYGON, CanvasOverlayMode.MEASURE_PERIMETER, CanvasOverlayMode.MEASURE_AREA -> {
                activePolygonPoints = activePolygonPoints + NormalizedPoint(normX, normY)
                if (activePolygonPoints.size >= 3) {
                    statusMessage = "${activePolygonPoints.size} points placed — double-click page or click 'Finish Shape' on ribbon."
                } else {
                    statusMessage = "Placed point ${activePolygonPoints.size} (need 3+ points)."
                }
            }
            CanvasOverlayMode.INK_ERASER -> {
                eraseNear(normX, normY)
            }
            CanvasOverlayMode.INK_PENCIL -> Unit
            CanvasOverlayMode.MEASURE_DISTANCE -> {
                val start = measureStartPoint
                if (start == null) {
                    measureStartPoint = NormalizedPoint(normX, normY)
                    statusMessage = "Measurement start set — click second point."
                } else {
                    val dxInches = (normX - start.x) * 8.5f
                    val dyInches = (normY - start.y) * 11.0f
                    val distInches = kotlin.math.sqrt(dxInches * dxInches + dyInches * dyInches)
                    val scaled = distInches * measureScalePerInch
                    val label = "${"%.2f".format(scaled)} $measureUnit"
                    pendingMeasurements = pendingMeasurements + MeasurementSegment(
                        id = id,
                        pageIndex = page,
                        startX = start.x,
                        startY = start.y,
                        endX = normX,
                        endY = normY,
                        label = label
                    )
                    measureStartPoint = null
                    statusMessage = "Measured: $label"
                }
            }
            CanvasOverlayMode.SHAPE_ARROW -> {
                pendingShapes = pendingShapes + PdfShapeAnnotation(
                    id = id,
                    pageIndex = page,
                    kind = ShapeKind.ARROW,
                    startX = normX.coerceIn(0.05f, 0.80f),
                    startY = normY.coerceIn(0.05f, 0.85f),
                    endX = (normX + 0.15f).coerceAtMost(0.95f),
                    endY = (normY + 0.06f).coerceAtMost(0.95f)
                )
            }
            CanvasOverlayMode.STICKY_NOTE -> {
                val hitNote = pendingStickyNotes.lastOrNull {
                    it.pageIndex == page &&
                        kotlin.math.abs(normX - it.normalizedX) < 0.04f &&
                        kotlin.math.abs(normY - it.normalizedY) < 0.04f
                }
                if (hitNote != null) {
                    editStickyNoteById(hitNote.id)
                } else {
                    textBoxPrompt = TextBoxPromptState(
                        pageIndex = page,
                        normX = normX.coerceIn(0.05f, 0.90f),
                        normY = normY.coerceIn(0.05f, 0.90f),
                        initialText = "",
                        isStickyNote = true
                    )
                }
            }
            CanvasOverlayMode.REDACT_BOX -> {
                val rect = PlatformRect(
                    left = normX.coerceIn(0.02f, 0.75f),
                    top = normY.coerceIn(0.02f, 0.92f),
                    right = (normX + 0.22f).coerceAtMost(0.98f),
                    bottom = (normY + 0.04f).coerceAtMost(0.98f)
                )
                val existing = pendingRedactions[page].orEmpty()
                pendingRedactions = pendingRedactions + (page to (existing + rect))
                pendingUndoStack += {
                    val cur = pendingRedactions[page].orEmpty()
                    if (cur.isNotEmpty()) pendingRedactions = pendingRedactions + (page to cur.dropLast(1))
                }
            }
            CanvasOverlayMode.FORM_FIELD -> {
                val src = File(doc.uriString)
                val out = File(src.parentFile, "${src.nameWithoutExtension}_form.pdf")
                val rect = PlatformRect(
                    left = normX.coerceIn(0.05f, 0.70f),
                    top = normY.coerceIn(0.05f, 0.90f),
                    right = (normX + 0.25f).coerceAtMost(0.95f),
                    bottom = (normY + 0.045f).coerceAtMost(0.95f)
                )
                runToolJob("Add Form Field", openOutputOnSuccess = out) {
                    manipulator.addTextFormField(
                        src,
                        out,
                        page,
                        overlayLabelText.ifBlank { "field_${System.currentTimeMillis() % 1000}" },
                        rect
                    ).map { "Added form field to ${out.name}" }
                }
                overlayMode = CanvasOverlayMode.NONE
            }
        }
    }

    fun addDragOverlayBox(startX: Float, startY: Float, endX: Float, endY: Float) {
        val doc = activeDoc ?: return
        val page = doc.currentPage
        val id = "drag_${System.currentTimeMillis()}"
        val left = minOf(startX, endX).coerceIn(0.01f, 0.97f)
        val top = minOf(startY, endY).coerceIn(0.01f, 0.97f)
        val right = maxOf(startX, endX).coerceIn(left + 0.01f, 0.99f)
        val bottom = maxOf(startY, endY).coerceIn(top + 0.01f, 0.99f)
        val width = right - left
        val height = bottom - top

        when (overlayMode) {
            CanvasOverlayMode.HIGHLIGHT,
            CanvasOverlayMode.UNDERLINE,
            CanvasOverlayMode.STRIKETHROUGH,
            CanvasOverlayMode.SQUIGGLY -> {
                val mType = when (overlayMode) {
                    CanvasOverlayMode.HIGHLIGHT -> MarkupType.HIGHLIGHT
                    CanvasOverlayMode.UNDERLINE -> MarkupType.UNDERLINE
                    CanvasOverlayMode.STRIKETHROUGH -> MarkupType.STRIKETHROUGH
                    else -> MarkupType.SQUIGGLY
                }
                val item = PdfTextMarkupItem(
                    id = id,
                    pageIndex = page,
                    type = mType,
                    normalizedX = left,
                    normalizedY = top,
                    normalizedWidth = width,
                    normalizedHeight = height,
                    colorArgb = if (mType == MarkupType.STRIKETHROUGH) 0xFFBE123C else if (mType == MarkupType.HIGHLIGHT) 0xFFFDE047 else 0xFF0D9488
                )
                pendingMarkups = pendingMarkups + item
                pendingUndoStack += { pendingMarkups = pendingMarkups.filterNot { it.id == id } }
            }
            CanvasOverlayMode.SHAPE_RECT,
            CanvasOverlayMode.SHAPE_OVAL,
            CanvasOverlayMode.SHAPE_CALLOUT,
            CanvasOverlayMode.SHAPE_CLOUD -> {
                val kind = when (overlayMode) {
                    CanvasOverlayMode.SHAPE_OVAL -> ShapeKind.OVAL
                    CanvasOverlayMode.SHAPE_CALLOUT -> ShapeKind.CALLOUT
                    CanvasOverlayMode.SHAPE_CLOUD -> ShapeKind.CLOUD
                    else -> ShapeKind.RECTANGLE
                }
                val item = PdfShapeAnnotation(
                    id = id,
                    pageIndex = page,
                    kind = kind,
                    startX = left,
                    startY = top,
                    endX = right,
                    endY = bottom
                )
                pendingShapes = pendingShapes + item
                pendingUndoStack += { pendingShapes = pendingShapes.filterNot { it.id == id } }
            }
            CanvasOverlayMode.SHAPE_ARROW -> {
                val item = PdfShapeAnnotation(
                    id = id,
                    pageIndex = page,
                    kind = ShapeKind.ARROW,
                    startX = startX.coerceIn(0.01f, 0.99f),
                    startY = startY.coerceIn(0.01f, 0.99f),
                    endX = endX.coerceIn(0.01f, 0.99f),
                    endY = endY.coerceIn(0.01f, 0.99f)
                )
                pendingShapes = pendingShapes + item
                pendingUndoStack += { pendingShapes = pendingShapes.filterNot { it.id == id } }
            }
            CanvasOverlayMode.REDACT_BOX -> {
                val rect = PlatformRect(left = left, top = top, right = right, bottom = bottom)
                val existing = pendingRedactions[page].orEmpty()
                pendingRedactions = pendingRedactions + (page to (existing + rect))
                pendingUndoStack += {
                    val cur = pendingRedactions[page].orEmpty()
                    if (cur.isNotEmpty()) pendingRedactions = pendingRedactions + (page to cur.dropLast(1))
                }
            }
            else -> addCanvasOverlayAt(startX, startY)
        }
    }

    fun finishPolygonOrArea() {
        val doc = activeDoc ?: return
        val pts = activePolygonPoints
        if (pts.size < 3) {
            statusMessage = "Place at least 3 points first."
            return
        }
        val page = doc.currentPage
        if (overlayMode == CanvasOverlayMode.SHAPE_POLYGON) {
            pendingShapes = pendingShapes + PdfShapeAnnotation(
                id = "poly_${System.currentTimeMillis()}",
                pageIndex = page,
                kind = ShapeKind.POLYGON,
                startX = pts.first().x,
                startY = pts.first().y,
                endX = pts.last().x,
                endY = pts.last().y,
                vertices = pts
            )
            statusMessage = "Added ${pts.size}-vertex polygon."
        } else {
            var perim = 0.0
            var area = 0.0
            for (i in pts.indices) {
                val a = pts[i]
                val b = pts[(i + 1) % pts.size]
                val dx = (b.x - a.x) * 8.5 * measureScalePerInch
                val dy = (b.y - a.y) * 11.0 * measureScalePerInch
                perim += kotlin.math.sqrt(dx * dx + dy * dy)
                val ax = a.x * 8.5 * measureScalePerInch
                val ay = a.y * 11.0 * measureScalePerInch
                val bx = b.x * 8.5 * measureScalePerInch
                val by = b.y * 11.0 * measureScalePerInch
                area += (ax * by - bx * ay)
                pendingMeasurements = pendingMeasurements + MeasurementSegment(
                    id = "seg_${System.currentTimeMillis()}_$i",
                    pageIndex = page,
                    startX = a.x,
                    startY = a.y,
                    endX = b.x,
                    endY = b.y,
                    label = ""
                )
            }
            val absArea = kotlin.math.abs(area) * 0.5
            statusMessage = "Perimeter: ${"%.2f".format(perim)} $measureUnit • Area: ${"%.2f".format(absArea)} sq $measureUnit"
        }
        activePolygonPoints = emptyList()
    }

    fun eraseNear(nx: Float, ny: Float) {
        val page = activeDoc?.currentPage ?: return
        val tol = 0.05f
        pendingInkStrokes = pendingInkStrokes.filterNot { st ->
            st.pageIndex == page && st.points.any { kotlin.math.abs(it.x - nx) < tol && kotlin.math.abs(it.y - ny) < tol }
        }
        pendingShapes = pendingShapes.filterNot { s ->
            s.pageIndex == page && kotlin.math.abs(s.startX - nx) < 0.12f && kotlin.math.abs(s.startY - ny) < 0.12f
        }
        pendingMarkups = pendingMarkups.filterNot { m ->
            m.pageIndex == page && nx in (m.normalizedX - tol)..(m.normalizedX + m.normalizedWidth + tol) &&
                ny in (m.normalizedY - tol)..(m.normalizedY + m.normalizedHeight + tol)
        }
        pendingTextEdits = pendingTextEdits.filterNot { t ->
            t.pageIndex == page && nx in (t.normalizedX - tol)..(t.normalizedX + t.normalizedWidth + tol) &&
                ny in (t.normalizedY - tol)..(t.normalizedY + t.normalizedHeight + tol)
        }
        pendingStickyNotes = pendingStickyNotes.filterNot { n ->
            n.pageIndex == page && kotlin.math.abs(n.normalizedX - nx) < tol && kotlin.math.abs(n.normalizedY - ny) < tol
        }
        statusMessage = "Erased matching markups near click."
    }

    fun selectOverlayAt(nx: Float, ny: Float): Boolean {
        val page = activeDoc?.currentPage ?: return false
        pendingTextEdits.lastOrNull {
            it.pageIndex == page && nx in it.normalizedX..(it.normalizedX + it.normalizedWidth) &&
                ny in it.normalizedY..(it.normalizedY + it.normalizedHeight)
        }?.let { selectedOverlayId = it.id; return true }

        pendingAnnotations.lastOrNull { ann ->
            if (ann.pageIndex != page) return@lastOrNull false
            when (ann) {
                is PdfAnnotationItem.SignatureStamp -> nx in ann.normalizedX..(ann.normalizedX + ann.normalizedWidth) &&
                    ny in ann.normalizedY..(ann.normalizedY + ann.normalizedHeight)
                is PdfAnnotationItem.TextStamp -> nx in ann.normalizedX..(ann.normalizedX + 0.16f) &&
                    ny in ann.normalizedY..(ann.normalizedY + 0.05f)
            }
        }?.let { selectedOverlayId = it.id; return true }

        pendingMarkups.lastOrNull {
            it.pageIndex == page && nx in it.normalizedX..(it.normalizedX + it.normalizedWidth) &&
                ny in it.normalizedY..(it.normalizedY + it.normalizedHeight)
        }?.let { selectedOverlayId = it.id; return true }

        pendingStickyNotes.lastOrNull {
            it.pageIndex == page &&
                kotlin.math.abs(nx - it.normalizedX) < 0.04f &&
                kotlin.math.abs(ny - it.normalizedY) < 0.04f
        }?.let { selectedOverlayId = it.id; return true }

        selectedOverlayId = null
        return false
    }

    fun confirmTextBoxPrompt(text: String) {
        val prompt = textBoxPrompt ?: return
        textBoxPrompt = null
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        if (prompt.isStickyNote) {
            if (prompt.existingId != null) {
                val prev = pendingStickyNotes.firstOrNull { it.id == prompt.existingId } ?: return
                pendingStickyNotes = pendingStickyNotes.map {
                    if (it.id == prompt.existingId) it.copy(body = trimmed) else it
                }
                pendingUndoStack += {
                    pendingStickyNotes = pendingStickyNotes.map {
                        if (it.id == prev.id) prev else it
                    }
                }
                selectedOverlayId = prev.id
            } else {
                val id = "note_${System.currentTimeMillis()}"
                val item = PdfStickyNote(
                    id = id,
                    pageIndex = prompt.pageIndex,
                    normalizedX = prompt.normX,
                    normalizedY = prompt.normY,
                    title = "Note",
                    body = trimmed
                )
                pendingStickyNotes = pendingStickyNotes + item
                selectedOverlayId = id
                pendingUndoStack += {
                    pendingStickyNotes = pendingStickyNotes.filterNot { it.id == id }
                    if (selectedOverlayId == id) selectedOverlayId = null
                }
            }
            overlayMode = CanvasOverlayMode.NONE
            return
        }
        if (prompt.existingId != null) {
            val prev = pendingTextEdits.firstOrNull { it.id == prompt.existingId } ?: return
            pendingTextEdits = pendingTextEdits.map {
                if (it.id == prompt.existingId) it.copy(replacementText = trimmed) else it
            }
            pendingUndoStack += {
                pendingTextEdits = pendingTextEdits.map {
                    if (it.id == prev.id) prev else it
                }
            }
            selectedOverlayId = prev.id
        } else {
            val id = "ov_${System.currentTimeMillis()}"
            val item = PdfTextEditItem(
                id = id,
                pageIndex = prompt.pageIndex,
                normalizedX = prompt.normX,
                normalizedY = prompt.normY,
                normalizedWidth = 0.24f,
                normalizedHeight = 0.045f,
                replacementText = trimmed
            )
            pendingTextEdits = pendingTextEdits + item
            selectedOverlayId = id
            pendingUndoStack += {
                pendingTextEdits = pendingTextEdits.filterNot { it.id == id }
                if (selectedOverlayId == id) selectedOverlayId = null
            }
        }
        overlayMode = CanvasOverlayMode.NONE
    }

    fun editTextOverlayById(id: String) {
        val t = pendingTextEdits.firstOrNull { it.id == id } ?: return
        textBoxPrompt = TextBoxPromptState(
            pageIndex = t.pageIndex,
            normX = t.normalizedX,
            normY = t.normalizedY,
            existingId = t.id,
            initialText = t.replacementText,
            isStickyNote = false
        )
    }

    fun editStickyNoteById(id: String) {
        val n = pendingStickyNotes.firstOrNull { it.id == id } ?: return
        textBoxPrompt = TextBoxPromptState(
            pageIndex = n.pageIndex,
            normX = n.normalizedX,
            normY = n.normalizedY,
            existingId = n.id,
            initialText = n.body,
            isStickyNote = true
        )
    }

    fun deleteSelectedOverlay(): Boolean {
        val id = selectedOverlayId ?: return false
        val beforeText = pendingTextEdits.size
        val beforeMarkup = pendingMarkups.size
        val beforeAnn = pendingAnnotations.size
        val beforeNotes = pendingStickyNotes.size
        pendingTextEdits = pendingTextEdits.filterNot { it.id == id }
        pendingMarkups = pendingMarkups.filterNot { it.id == id }
        pendingAnnotations = pendingAnnotations.filterNot { it.id == id }
        pendingStickyNotes = pendingStickyNotes.filterNot { it.id == id }
        val removed = pendingTextEdits.size < beforeText ||
            pendingMarkups.size < beforeMarkup ||
            pendingAnnotations.size < beforeAnn ||
            pendingStickyNotes.size < beforeNotes
        selectedOverlayId = null
        if (removed) {
            statusMessage = "Removed selected annotation."
        }
        return removed
    }

    fun moveSelectedOverlayBy(dx: Float, dy: Float) {
        val id = selectedOverlayId ?: return
        pendingTextEdits = pendingTextEdits.map {
            if (it.id == id) it.copy(
                normalizedX = (it.normalizedX + dx).coerceIn(0f, 1f - it.normalizedWidth),
                normalizedY = (it.normalizedY + dy).coerceIn(0f, 1f - it.normalizedHeight)
            ) else it
        }
        pendingMarkups = pendingMarkups.map {
            if (it.id == id) it.copy(
                normalizedX = (it.normalizedX + dx).coerceIn(0f, 1f - it.normalizedWidth),
                normalizedY = (it.normalizedY + dy).coerceIn(0f, 1f - it.normalizedHeight)
            ) else it
        }
        pendingAnnotations = pendingAnnotations.map { ann ->
            if (ann.id != id) ann else when (ann) {
                is PdfAnnotationItem.TextStamp -> ann.copy(
                    normalizedX = (ann.normalizedX + dx).coerceIn(0f, 0.9f),
                    normalizedY = (ann.normalizedY + dy).coerceIn(0f, 0.95f)
                )
                is PdfAnnotationItem.SignatureStamp -> ann.copy(
                    normalizedX = (ann.normalizedX + dx).coerceIn(0f, 1f - ann.normalizedWidth),
                    normalizedY = (ann.normalizedY + dy).coerceIn(0f, 1f - ann.normalizedHeight)
                )
            }
        }
    }

    fun resizeSelectedOverlayBy(dw: Float, dh: Float) {
        val id = selectedOverlayId ?: return
        pendingTextEdits = pendingTextEdits.map {
            if (it.id == id) it.copy(
                normalizedWidth = (it.normalizedWidth + dw).coerceIn(0.06f, 0.9f),
                normalizedHeight = (it.normalizedHeight + dh).coerceIn(0.025f, 0.5f)
            ) else it
        }
        pendingMarkups = pendingMarkups.map {
            if (it.id == id) it.copy(
                normalizedWidth = (it.normalizedWidth + dw).coerceIn(0.05f, 0.9f),
                normalizedHeight = (it.normalizedHeight + dh).coerceIn(0.015f, 0.4f)
            ) else it
        }
        pendingAnnotations = pendingAnnotations.map { ann ->
            if (ann.id == id && ann is PdfAnnotationItem.SignatureStamp) ann.copy(
                normalizedWidth = (ann.normalizedWidth + dw).coerceIn(0.06f, 0.8f),
                normalizedHeight = (ann.normalizedHeight + dh).coerceIn(0.03f, 0.5f)
            ) else ann
        }
    }

    fun clearPendingOverlays() {
        pendingTextEdits = emptyList()
        pendingMarkups = emptyList()
        pendingInkStrokes = emptyList()
        pendingShapes = emptyList()
        pendingStickyNotes = emptyList()
        pendingAnnotations = emptyList()
        pendingRedactions = emptyMap()
    }

    fun applyOrganizedPagesAndSave(outputFile: File) {
        val doc = activeDoc ?: return
        val src = File(doc.uriString)
        val overwritingSelf = runCatching { outputFile.canonicalPath == src.canonicalPath }.getOrDefault(false)
        val stagedTarget = if (overwritingSelf) {
            File(outputFile.parentFile, "${outputFile.nameWithoutExtension}_tmp_org_${System.currentTimeMillis()}.pdf")
        } else {
            outputFile
        }
        runToolJob("Save Organized Pages", openOutputOnSuccess = outputFile) {
            manipulator.organizePages(src, organizerPages, stagedTarget).getOrThrow()
            if (overwritingSelf && stagedTarget.exists()) {
                sessions.remove(doc.uriString)?.close()
                pageBitmapCache.evictPrefix("${doc.uriString}#")
                thumbnailCache.keys.filter { it.startsWith("${doc.uriString}#") }.forEach { thumbnailCache.remove(it) }
                stagedTarget.copyTo(outputFile, overwrite = true)
                stagedTarget.delete()
            }
            Result.success("Saved organized PDF -> ${outputFile.name}")
        }
    }

    fun applyPendingOverlaysAndSave(outputFile: File) {
        val doc = activeDoc ?: return
        val src = File(doc.uriString)
        val overwritingSelf = runCatching { outputFile.canonicalPath == src.canonicalPath }.getOrDefault(false)
        val stagedTarget = if (overwritingSelf) {
            File(outputFile.parentFile, "${outputFile.nameWithoutExtension}_tmp_save_${System.currentTimeMillis()}.pdf")
        } else {
            outputFile
        }
        runToolJob("Apply Markups & Redactions", openOutputOnSuccess = outputFile) {
            val hasMarkups = pendingTextEdits.isNotEmpty() ||
                pendingMarkups.isNotEmpty() ||
                pendingInkStrokes.isNotEmpty() ||
                pendingShapes.isNotEmpty() ||
                pendingStickyNotes.isNotEmpty() ||
                pendingAnnotations.isNotEmpty()

            if (hasMarkups) {
                val tempOut = if (pendingRedactions.isNotEmpty()) {
                    File(stagedTarget.parentFile, "${stagedTarget.nameWithoutExtension}_tmp_m.pdf")
                } else {
                    stagedTarget
                }
                manipulator.applyMarkupsAndAnnotations(
                    sourceFile = src,
                    outputFile = tempOut,
                    textEdits = pendingTextEdits,
                    markups = pendingMarkups,
                    inkStrokes = pendingInkStrokes,
                    shapes = pendingShapes,
                    stickyNotes = pendingStickyNotes,
                    annotations = pendingAnnotations
                ).getOrThrow()

                if (pendingRedactions.isNotEmpty()) {
                    manipulator.trueRedact(tempOut, stagedTarget, pendingRedactions, stripMetadata = redactStripMetadata).getOrThrow()
                    tempOut.delete()
                }
            } else if (pendingRedactions.isNotEmpty()) {
                manipulator.trueRedact(src, stagedTarget, pendingRedactions, stripMetadata = redactStripMetadata).getOrThrow()
            }
            if (overwritingSelf && stagedTarget.exists()) {
                sessions.remove(doc.uriString)?.close()
                pageBitmapCache.evictPrefix("${doc.uriString}#")
                stagedTarget.copyTo(outputFile, overwrite = true)
                stagedTarget.delete()
            }
            clearPendingOverlays()
            overlayMode = CanvasOverlayMode.NONE
            Result.success("Saved markups to ${outputFile.name}")
        }
    }

    fun inspectActiveForms() {
        val doc = activeDoc ?: return
        scope.launch {
            manipulator.inspectAcroFormFields(File(doc.uriString))
                .onSuccess { fields ->
                    inspectedFormFields = fields
                    if (fields.isEmpty()) statusMessage = "No fillable form fields found; use Add Field to create one."
                }
                .onFailure { statusMessage = "Could not inspect form fields: ${friendlyError(it, "Please try another PDF.")}" }
        }
    }

    fun clearTextSelection() {
        textSelection = null
    }

    fun selectTextInRegion(pageIndex: Int, rect: PlatformRect) {
        val doc = activeDoc ?: return
        val session = sessions[doc.uriString] ?: return
        scope.launch {
            session.extractTextInNormalizedRect(pageIndex, rect).onSuccess { extracted ->
                textSelection = TextSelectionState(
                    pageIndex = pageIndex,
                    rect = rect,
                    text = extracted
                )
            }
        }
    }

    fun applySelectionMarkup(type: MarkupType) {
        val sel = textSelection ?: return
        pendingMarkups = pendingMarkups + PdfTextMarkupItem(
            id = "mk_${System.currentTimeMillis()}",
            pageIndex = sel.pageIndex,
            type = type,
            normalizedX = sel.rect.left,
            normalizedY = sel.rect.top,
            normalizedWidth = (sel.rect.right - sel.rect.left).coerceAtLeast(0.02f),
            normalizedHeight = (sel.rect.bottom - sel.rect.top).coerceAtLeast(0.015f)
        )
        statusMessage = "Added ${type.name.lowercase()} on Page ${sel.pageIndex + 1} — click Apply & Save."
        textSelection = null
    }

    fun disposeAll() {
        ttsPlayer.stop()
        sessions.values.forEach { it.close() }
        sessions.clear()
    }

    private fun friendlyError(err: Throwable, fallback: String): String {
        val msg = err.message?.trim().orEmpty()
        return if (msg.isEmpty() || msg.contains("Exception", ignoreCase = true) || msg.equals("null", ignoreCase = true)) {
            fallback
        } else {
            msg
        }
    }
}
