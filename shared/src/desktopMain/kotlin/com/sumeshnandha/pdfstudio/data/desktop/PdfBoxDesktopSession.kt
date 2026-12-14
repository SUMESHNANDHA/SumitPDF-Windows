package com.sumeshnandha.pdfstudio.data.desktop

import com.sumeshnandha.pdfstudio.domain.model.DocumentSource
import com.sumeshnandha.pdfstudio.domain.model.PdfAttachmentItem
import com.sumeshnandha.pdfstudio.domain.model.PdfCommentSummaryItem
import com.sumeshnandha.pdfstudio.domain.model.PdfLayerItem
import com.sumeshnandha.pdfstudio.domain.model.PdfOutlineItem
import com.sumeshnandha.pdfstudio.domain.model.PdfSearchMatch
import com.sumeshnandha.pdfstudio.domain.model.PlatformBitmap
import com.sumeshnandha.pdfstudio.domain.repository.DesktopPdfSession
import com.sumeshnandha.pdfstudio.domain.repository.PdfOpenResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import org.apache.pdfbox.cos.COSName
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.common.filespecification.PDComplexFileSpecification
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageFitDestination
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDDocumentOutline
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem
import org.apache.pdfbox.printing.PDFPageable
import org.apache.pdfbox.rendering.ImageType
import org.apache.pdfbox.rendering.PDFRenderer
import org.apache.pdfbox.text.PDFTextStripper
import org.apache.pdfbox.text.PDFTextStripperByArea
import java.awt.Graphics2D
import java.awt.geom.AffineTransform
import java.awt.image.BufferedImage
import java.awt.print.PrinterJob
import java.io.File

class PasswordRequiredException(message: String = "Password required") : Exception(message)

class PdfBoxDesktopSession(
    private val indexedCache: DesktopIndexedCache = DesktopIndexedCache()
) : DesktopPdfSession {

    private val mutex = Mutex()
    private val renderExecutor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "sumitpdf-pdfbox-render").apply { isDaemon = true }
    }
    private val renderDispatcher = renderExecutor.asCoroutineDispatcher()
    private var document: PDDocument? = null
    private var renderer: PDFRenderer? = null
    private var currentFile: File? = null

    override suspend fun open(source: DocumentSource, password: String?): Result<PdfOpenResult> =
        withContext(renderDispatcher) {
            mutex.withLock {
                runCatching {
                    closeInternal()
                    val srcFile = File(source.uriOrPath)
                    require(srcFile.exists() && srcFile.isFile) {
                        "File not found: ${source.uriOrPath}"
                    }

                    val (hash, cachedFile) = indexedCache.mirrorToIndexedCache(srcFile)
                    val loadedDoc = try {
                        if (password != null) {
                            PDDocument.load(cachedFile, password)
                        } else {
                            PDDocument.load(cachedFile)
                        }
                    } catch (e: InvalidPasswordException) {
                        throw PasswordRequiredException("This PDF is password-protected.")
                    }

                    if (loadedDoc.isEncrypted) {
                        loadedDoc.isAllSecurityToBeRemoved = true
                    }

                    document = loadedDoc
                    renderer = PDFRenderer(loadedDoc)
                    currentFile = srcFile

                    val outline = extractOutline(loadedDoc)
                    PdfOpenResult(
                        documentHash = hash,
                        title = source.displayName.ifBlank { srcFile.name },
                        pageCount = loadedDoc.numberOfPages,
                        fileSizeBytes = srcFile.length(),
                        outline = outline,
                        isPasswordProtected = false
                    )
                }
            }
        }

    override suspend fun renderPage(
        pageIndex: Int,
        dpi: Float,
        rotationDegrees: Int
    ): Result<PlatformBitmap> = withContext(renderDispatcher) {
        mutex.withLock {
            runCatching {
                val r = renderer ?: error("No PDF document open")
                val doc = document ?: error("No PDF document open")
                require(pageIndex in 0 until doc.numberOfPages) { "Page index out of bounds: $pageIndex" }

                val rawImage = r.renderImageWithDPI(pageIndex, dpi.coerceIn(36f, 360f), ImageType.RGB)
                val normalizedRot = ((rotationDegrees % 360) + 360) % 360
                val finalImage = if (normalizedRot == 0) {
                    rawImage
                } else {
                    rotateBufferedImage(rawImage, normalizedRot)
                }
                PlatformBitmap(finalImage)
            }
        }
    }

    override suspend fun renderThumbnail(
        pageIndex: Int,
        targetWidthPx: Int,
        rotationDegrees: Int
    ): Result<PlatformBitmap> = withContext(renderDispatcher) {
        mutex.withLock {
            runCatching {
                val doc = document ?: error("No PDF document open")
                val r = renderer ?: error("No PDF document open")
                require(pageIndex in 0 until doc.numberOfPages) { "Page index out of bounds: $pageIndex" }

                val page = doc.getPage(pageIndex)
                val mediaBox = page.mediaBox
                val pageWidthPt = mediaBox.width.coerceAtLeast(72f)
                val scale = targetWidthPx.toFloat() / pageWidthPt
                val rawImage = r.renderImage(pageIndex, scale.coerceIn(0.1f, 2.0f), ImageType.RGB)
                val normalizedRot = ((rotationDegrees % 360) + 360) % 360
                val finalImage = if (normalizedRot == 0) {
                    rawImage
                } else {
                    rotateBufferedImage(rawImage, normalizedRot)
                }
                PlatformBitmap(finalImage)
            }
        }
    }

    suspend fun getPageDimensionsLabel(pageIndex: Int): String =
        withContext(Dispatchers.IO) {
            runCatching {
                val doc = document ?: return@runCatching ""
                if (pageIndex !in 0 until doc.numberOfPages) return@runCatching ""
                val box = doc.getPage(pageIndex).cropBox ?: doc.getPage(pageIndex).mediaBox
                val wMm = kotlin.math.round(box.width * 25.4f / 72f).toInt()
                val hMm = kotlin.math.round(box.height * 25.4f / 72f).toInt()
                val (minSide, maxSide) = minOf(wMm, hMm) to maxOf(wMm, hMm)
                when {
                    minSide in 207..213 && maxSide in 294..300 -> "A4"
                    minSide in 213..219 && maxSide in 276..282 -> "Letter"
                    else -> "$wMm × $hMm mm"
                }
            }.getOrDefault("")
        }

    suspend fun extractTextInNormalizedRect(
        pageIndex: Int,
        rect: com.sumeshnandha.pdfstudio.domain.model.PlatformRect
    ): Result<String> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val doc = document ?: error("No PDF document open")
                require(pageIndex in 0 until doc.numberOfPages) { "Page index out of bounds: $pageIndex" }
                val page = doc.getPage(pageIndex)
                val box = page.cropBox ?: page.mediaBox
                val x = rect.left.coerceIn(0f, 1f) * box.width
                val y = rect.top.coerceIn(0f, 1f) * box.height
                val w = (rect.right - rect.left).coerceIn(0.01f, 1f) * box.width
                val h = (rect.bottom - rect.top).coerceIn(0.01f, 1f) * box.height
                val stripper = PDFTextStripperByArea().apply {
                    sortByPosition = true
                    addRegion("sel", java.awt.geom.Rectangle2D.Float(x, y, w, h))
                    extractRegions(page)
                }
                stripper.getTextForRegion("sel").trim()
            }
        }
    }

    suspend fun extractPageText(pageIndex: Int): Result<String> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching {
                    val doc = document ?: error("No PDF document open")
                    require(pageIndex in 0 until doc.numberOfPages) { "Page index out of bounds: $pageIndex" }
                    PDFTextStripper().apply {
                        startPage = pageIndex + 1
                        endPage = pageIndex + 1
                    }.getText(doc)
                }
            }
        }

    override suspend fun search(query: String): Result<List<PdfSearchMatch>> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching {
                    val trimmed = query.trim()
                    if (trimmed.isEmpty()) return@runCatching emptyList()
                    val doc = document ?: return@runCatching emptyList()
                    val stripper = PDFTextStripper()
                    val matches = mutableListOf<PdfSearchMatch>()

                    for (pageIdx in 0 until doc.numberOfPages) {
                        stripper.startPage = pageIdx + 1
                        stripper.endPage = pageIdx + 1
                        val text = stripper.getText(doc)
                        val hitIdx = text.indexOf(trimmed, ignoreCase = true)
                        if (hitIdx >= 0) {
                            val start = (hitIdx - 28).coerceAtLeast(0)
                            val end = (hitIdx + trimmed.length + 40).coerceAtMost(text.length)
                            val snippet = text.substring(start, end)
                                .replace('\n', ' ')
                                .replace('\r', ' ')
                                .trim()
                            matches += PdfSearchMatch(
                                pageIndex = pageIdx,
                                snippet = snippet
                            )
                        }
                    }
                    matches
                }
            }
        }

    override suspend fun deletePage(pageIndex: Int, outputPath: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching {
                    val doc = document ?: error("No PDF document open")
                    require(doc.numberOfPages > 1) { "Cannot delete the only remaining page." }
                    require(pageIndex in 0 until doc.numberOfPages) { "Invalid page index: $pageIndex" }
                    doc.removePage(pageIndex)
                    doc.save(File(outputPath))
                }
            }
        }

    override suspend fun saveCopy(outputPath: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching {
                    val doc = document ?: error("No PDF document open")
                    val outFile = File(outputPath)
                    outFile.parentFile?.mkdirs()
                    doc.save(outFile)
                }
            }
        }

    override suspend fun printDocument(): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val doc = document ?: error("No PDF document open")
                val job = PrinterJob.getPrinterJob()
                job.setPageable(PDFPageable(doc))
                if (job.printDialog()) {
                    job.print()
                }
            }
        }
    }

    suspend fun listLayers(): Result<List<PdfLayerItem>> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val doc = document ?: return@runCatching emptyList()
                val ocProps = doc.documentCatalog?.ocProperties ?: return@runCatching emptyList()
                ocProps.optionalContentGroups.map { group ->
                    PdfLayerItem(name = group.name.orEmpty(), visible = ocProps.isGroupEnabled(group))
                }
            }
        }
    }

    suspend fun setLayerVisibility(name: String, visible: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val doc = document ?: error("No PDF document open")
                val ocProps = doc.documentCatalog?.ocProperties ?: return@runCatching
                val group = ocProps.optionalContentGroups.firstOrNull { it.name == name } ?: return@runCatching
                ocProps.setGroupEnabled(group, visible)
            }
        }
    }

    suspend fun listAttachments(): Result<List<PdfAttachmentItem>> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val doc = document ?: return@runCatching emptyList()
                val efTree = doc.documentCatalog?.names?.embeddedFiles ?: return@runCatching emptyList()
                val namesMap = efTree.names ?: return@runCatching emptyList()
                namesMap.map { (name, spec) ->
                    val size = spec.embeddedFile?.size?.toLong() ?: 0L
                    PdfAttachmentItem(name = name, sizeBytes = size)
                }
            }
        }
    }

    suspend fun extractAttachment(name: String, outputFile: File): Result<File> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val doc = document ?: error("No PDF document open")
                val efTree = doc.documentCatalog?.names?.embeddedFiles ?: error("No embedded files.")
                val spec: PDComplexFileSpecification = efTree.names?.get(name) ?: error("Attachment not found: $name")
                val ef = spec.embeddedFile ?: error("Empty attachment stream.")
                outputFile.parentFile?.mkdirs()
                ef.createInputStream().use { input ->
                    outputFile.outputStream().use { output -> input.copyTo(output) }
                }
                outputFile
            }
        }
    }

    suspend fun addOutlineBookmark(title: String, pageIndex: Int, outputPath: String): Result<List<PdfOutlineItem>> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching {
                    val doc = document ?: error("No PDF document open")
                    val outline = doc.documentCatalog.documentOutline ?: PDDocumentOutline().also {
                        doc.documentCatalog.documentOutline = it
                    }
                    val dest = PDPageFitDestination().apply { page = doc.getPage(pageIndex) }
                    val item = PDOutlineItem().apply {
                        this.title = title
                        destination = dest
                    }
                    outline.addLast(item)
                    doc.save(File(outputPath))
                    extractOutline(doc)
                }
            }
        }

    suspend fun listComments(): Result<List<PdfCommentSummaryItem>> =
        withContext(renderDispatcher) {
            mutex.withLock {
                runCatching {
                    val doc = document ?: return@runCatching emptyList()
                    val items = mutableListOf<PdfCommentSummaryItem>()
                    doc.pages.forEachIndexed { pageIdx, page ->
                        page.annotations.forEach { ann ->
                            val text = ann.contents?.trim().orEmpty()
                            val subtype = ann.subtype.orEmpty()
                            if (text.isNotEmpty() || subtype.equals("Text", true) || subtype.equals("Highlight", true)) {
                                val title = ann.cosObject.getString(COSName.T).orEmpty().ifBlank { "Reviewer" }
                                items += PdfCommentSummaryItem(
                                    pageIndex = pageIdx,
                                    type = subtype.ifBlank { "Annotation" },
                                    author = title,
                                    contents = text.ifBlank { "(No text)" }
                                )
                            }
                        }
                    }
                    items
                }
            }
        }

    override fun close() {
        closeInternal()
        runCatching { renderDispatcher.close() }
    }

    private fun closeInternal() {
        renderer = null
        runCatching { document?.close() }
        document = null
        currentFile = null
    }

    private fun extractOutline(doc: PDDocument): List<PdfOutlineItem> {
        val outline = doc.documentCatalog?.documentOutline ?: return emptyList()
        val items = mutableListOf<PdfOutlineItem>()
        val pages = doc.pages

        fun walk(node: PDOutlineItem?, level: Int) {
            var current = node
            while (current != null && items.size < 250) {
                val destPage = runCatching { current.findDestinationPage(doc) }.getOrNull()
                val pageIdx = if (destPage != null) pages.indexOf(destPage) else -1
                if (pageIdx >= 0) {
                    items += PdfOutlineItem(
                        title = current.title?.trim().orEmpty().ifEmpty { "Section" },
                        pageIndex = pageIdx,
                        level = level.coerceIn(0, 3)
                    )
                }
                if (level < 3 && current.firstChild != null) {
                    walk(current.firstChild, level + 1)
                }
                current = current.nextSibling
            }
        }

        walk(outline.firstChild, 0)
        return items
    }

    private fun rotateBufferedImage(src: BufferedImage, degrees: Int): BufferedImage {
        val swap = degrees == 90 || degrees == 270
        val newW = if (swap) src.height else src.width
        val newH = if (swap) src.width else src.height
        val rotated = BufferedImage(newW, newH, src.type.takeIf { it != 0 } ?: BufferedImage.TYPE_INT_RGB)
        val g2d: Graphics2D = rotated.createGraphics()
        try {
            val at = AffineTransform()
            at.translate(newW / 2.0, newH / 2.0)
            at.rotate(Math.toRadians(degrees.toDouble()))
            at.translate(-src.width / 2.0, -src.height / 2.0)
            g2d.drawImage(src, at, null)
        } finally {
            g2d.dispose()
        }
        return rotated
    }
}
