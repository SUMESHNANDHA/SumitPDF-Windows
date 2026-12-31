package com.sumeshnandha.pdfstudio.data.desktop

import com.sumeshnandha.pdfstudio.domain.model.AcroFormFieldItem
import com.sumeshnandha.pdfstudio.domain.model.AcroFormFieldType
import com.sumeshnandha.pdfstudio.domain.model.BatesNumberOptions
import com.sumeshnandha.pdfstudio.domain.model.CropScope
import com.sumeshnandha.pdfstudio.domain.model.HeaderFooterOptions
import com.sumeshnandha.pdfstudio.domain.model.ImagePageSize
import com.sumeshnandha.pdfstudio.domain.model.MarkupType
import com.sumeshnandha.pdfstudio.domain.model.PageNumberOptions
import com.sumeshnandha.pdfstudio.domain.model.PaperLineSpacingMm
import com.sumeshnandha.pdfstudio.domain.model.PaperTemplateType
import com.sumeshnandha.pdfstudio.domain.model.PaperTint
import com.sumeshnandha.pdfstudio.domain.model.PdfAnnotationItem
import com.sumeshnandha.pdfstudio.domain.model.PdfInkStrokeItem
import com.sumeshnandha.pdfstudio.domain.model.PdfPermissionOptions
import com.sumeshnandha.pdfstudio.domain.model.PdfShapeAnnotation
import com.sumeshnandha.pdfstudio.domain.model.PdfStickyNote
import com.sumeshnandha.pdfstudio.domain.model.PdfTextEditItem
import com.sumeshnandha.pdfstudio.domain.model.PdfTextMarkupItem
import com.sumeshnandha.pdfstudio.domain.model.PlatformRect
import com.sumeshnandha.pdfstudio.domain.model.RepairReport
import com.sumeshnandha.pdfstudio.domain.model.ShapeKind
import com.sumeshnandha.pdfstudio.domain.model.WatermarkOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.pdfbox.cos.COSName
import org.apache.pdfbox.io.MemoryUsageSetting
import org.apache.pdfbox.multipdf.PDFMergerUtility
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.common.PDMetadata
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.pdmodel.encryption.AccessPermission
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy
import org.apache.pdfbox.pdmodel.font.PDFont
import org.apache.pdfbox.pdmodel.font.PDType0Font
import org.apache.pdfbox.pdmodel.font.PDType1Font
import org.apache.pdfbox.pdmodel.graphics.color.PDOutputIntent
import org.apache.pdfbox.pdmodel.graphics.image.JPEGFactory
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory
import org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationText
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm
import org.apache.pdfbox.pdmodel.interactive.form.PDCheckBox
import org.apache.pdfbox.pdmodel.interactive.form.PDTextField
import org.apache.pdfbox.rendering.ImageType
import org.apache.pdfbox.rendering.PDFRenderer
import org.apache.pdfbox.util.Matrix
import java.awt.Color
import java.awt.color.ColorSpace
import java.awt.color.ICC_Profile
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class DesktopPdfManipulator {

    suspend fun mergePdfs(sourceFiles: List<File>, outputFile: File): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(sourceFiles.size >= 2) { "Select at least 2 PDF files to merge." }
                sourceFiles.forEach { f ->
                    require(f.exists() && f.isFile && f.length() > 0L) {
                        "${f.name} is empty (0 bytes) or not a valid PDF file."
                    }
                }
                outputFile.parentFile?.mkdirs()
                val merger = PDFMergerUtility()
                merger.destinationFileName = outputFile.absolutePath
                sourceFiles.forEach { merger.addSource(it) }
                merger.mergeDocuments(MemoryUsageSetting.setupMixed(64L * 1024L * 1024L))
            }
        }

    suspend fun extractPages(
        sourceFile: File,
        zeroBasedPageIndices: List<Int>,
        outputFile: File
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(zeroBasedPageIndices.isNotEmpty()) { "Select at least one page to extract." }
            outputFile.parentFile?.mkdirs()
            PDDocument.load(sourceFile).use { src ->
                PDDocument().use { dst ->
                    zeroBasedPageIndices.distinct().forEach { idx ->
                        if (idx in 0 until src.numberOfPages) {
                            dst.importPage(src.getPage(idx))
                        }
                    }
                    require(dst.numberOfPages > 0) { "No valid pages selected." }
                    dst.save(outputFile)
                }
            }
        }
    }

    suspend fun burstPdfToDirectory(
        sourceFile: File,
        outputDir: File,
        baseName: String = sourceFile.nameWithoutExtension
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            outputDir.mkdirs()
            var count = 0
            PDDocument.load(sourceFile).use { src ->
                for (i in 0 until src.numberOfPages) {
                    PDDocument().use { single ->
                        single.importPage(src.getPage(i))
                        single.save(File(outputDir, "${baseName}_page_${i + 1}.pdf"))
                        count++
                    }
                }
            }
            count
        }
    }

    suspend fun organizePages(
        sourceFile: File,
        orderedIndicesAndRotations: List<Pair<Int, Int>>,
        outputFile: File
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            PDDocument.load(sourceFile).use { src ->
                PDDocument().use { dst ->
                    orderedIndicesAndRotations.forEach { (idx, rot) ->
                        if (idx == -1) {
                            dst.addPage(PDPage(PDRectangle.A4))
                        } else if (idx in 0 until src.numberOfPages) {
                            val imported = dst.importPage(src.getPage(idx))
                            imported.rotation = (imported.rotation + rot) % 360
                        }
                    }
                    dst.save(outputFile)
                }
            }
        }
    }

    suspend fun cropPdf(
        sourceFile: File,
        outputFile: File,
        normalizedCropRect: PlatformRect,
        scope: CropScope,
        currentPageIndex: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            PDDocument.load(sourceFile).use { doc ->
                for (i in 0 until doc.numberOfPages) {
                    val shouldCrop = when (scope) {
                        CropScope.CURRENT_PAGE -> i == currentPageIndex
                        CropScope.ALL_PAGES -> true
                        CropScope.ODD_PAGES -> (i + 1) % 2 == 1
                        CropScope.EVEN_PAGES -> (i + 1) % 2 == 0
                    }
                    if (!shouldCrop) continue
                    val page = doc.getPage(i)
                    val box = page.cropBox ?: page.mediaBox
                    val newX = box.lowerLeftX + box.width * normalizedCropRect.left.coerceIn(0f, 0.9f)
                    val newY = box.lowerLeftY + box.height * (1f - normalizedCropRect.bottom.coerceIn(0.1f, 1f))
                    val newW = (box.width * normalizedCropRect.width).coerceAtLeast(36f)
                    val newH = (box.height * normalizedCropRect.height).coerceAtLeast(36f)
                    page.cropBox = PDRectangle(newX, newY, newW, newH)
                }
                doc.save(outputFile)
            }
        }
    }

    suspend fun autoTrimWhiteMargins(sourceFile: File, outputFile: File): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                outputFile.parentFile?.mkdirs()
                PDDocument.load(sourceFile).use { doc ->
                    val renderer = PDFRenderer(doc)
                    for (i in 0 until doc.numberOfPages) {
                        val img = renderer.renderImageWithDPI(i, 72f, ImageType.RGB)
                        val bounds = detectNonWhiteBounds(img)
                        if (bounds != null) {
                            val page = doc.getPage(i)
                            val box = page.cropBox ?: page.mediaBox
                            val newX = box.lowerLeftX + box.width * bounds.left
                            val newY = box.lowerLeftY + box.height * (1f - bounds.bottom)
                            val newW = (box.width * bounds.width).coerceAtLeast(36f)
                            val newH = (box.height * bounds.height).coerceAtLeast(36f)
                            page.cropBox = PDRectangle(newX, newY, newW, newH)
                        }
                    }
                    doc.save(outputFile)
                }
            }
        }

    suspend fun addWatermark(
        sourceFile: File,
        outputFile: File,
        options: WatermarkOptions
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(options.text.isNotBlank()) { "Watermark text cannot be empty." }
            outputFile.parentFile?.mkdirs()
            val safeText = encodeSafeForType1(options.text)
            val color = Color((options.colorArgb and 0xFFFFFF).toInt())
            PDDocument.load(sourceFile).use { doc ->
                val gs = PDExtendedGraphicsState().apply {
                    nonStrokingAlphaConstant = options.opacity.coerceIn(0.05f, 1f)
                }
                for (page in doc.pages) {
                    val box = page.cropBox ?: page.mediaBox
                    PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
                        cs.setGraphicsStateParameters(gs)
                        cs.setNonStrokingColor(color)
                        cs.setFont(PDType1Font.HELVETICA_BOLD, options.fontSizePt)
                        cs.beginText()
                        val rad = Math.toRadians(options.angleDegrees.toDouble())
                        val textWidth = PDType1Font.HELVETICA_BOLD.getStringWidth(safeText) / 1000f * options.fontSizePt
                        val cx = box.lowerLeftX + box.width / 2f
                        val cy = box.lowerLeftY + box.height / 2f
                        val tx = cx - (textWidth / 2f) * cos(rad).toFloat()
                        val ty = cy - (textWidth / 2f) * sin(rad).toFloat()
                        cs.setTextMatrix(Matrix.getRotateInstance(rad, tx, ty))
                        cs.showText(safeText)
                        cs.endText()
                    }
                }
                doc.save(outputFile)
            }
        }
    }

    suspend fun addPageNumbers(
        sourceFile: File,
        outputFile: File,
        options: PageNumberOptions
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            PDDocument.load(sourceFile).use { doc ->
                doc.pages.forEachIndexed { idx, page ->
                    val box = page.cropBox ?: page.mediaBox
                    val label = encodeSafeForType1("${options.prefix}${options.startNumber + idx}")
                    val textW = PDType1Font.HELVETICA.getStringWidth(label) / 1000f * options.fontSizePt
                    val x = if (options.alignCenter) {
                        box.lowerLeftX + (box.width - textW) / 2f
                    } else {
                        box.upperRightX - textW - 24f
                    }
                    val y = box.lowerLeftY + options.bottomMarginPt
                    PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
                        cs.beginText()
                        cs.setFont(PDType1Font.HELVETICA, options.fontSizePt)
                        cs.setNonStrokingColor(Color(40, 40, 40))
                        cs.newLineAtOffset(x, y)
                        cs.showText(label)
                        cs.endText()
                    }
                }
                doc.save(outputFile)
            }
        }
    }

    suspend fun addBatesNumbers(
        sourceFile: File,
        outputFile: File,
        options: BatesNumberOptions
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            PDDocument.load(sourceFile).use { doc ->
                doc.pages.forEachIndexed { idx, page ->
                    val box = page.cropBox ?: page.mediaBox
                    val numStr = (options.startNumber + idx).toString().padStart(options.digits.coerceIn(3, 10), '0')
                    val label = encodeSafeForType1("${options.prefix}$numStr")
                    val textW = PDType1Font.COURIER_BOLD.getStringWidth(label) / 1000f * options.fontSizePt
                    val x = box.upperRightX - textW - 24f
                    val y = if (options.topHeader) box.upperRightY - 24f else box.lowerLeftY + 20f
                    PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
                        cs.beginText()
                        cs.setFont(PDType1Font.COURIER_BOLD, options.fontSizePt)
                        cs.setNonStrokingColor(Color(30, 41, 59))
                        cs.newLineAtOffset(x, y)
                        cs.showText(label)
                        cs.endText()
                    }
                }
                doc.save(outputFile)
            }
        }
    }

    suspend fun protectPdf(
        sourceFile: File,
        outputFile: File,
        userPassword: String,
        ownerPassword: String = userPassword,
        permissions: PdfPermissionOptions = PdfPermissionOptions()
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(userPassword.isNotEmpty()) { "Password cannot be empty." }
            outputFile.parentFile?.mkdirs()
            PDDocument.load(sourceFile).use { doc ->
                val ap = AccessPermission().apply {
                    setCanPrint(permissions.allowPrint)
                    setCanExtractContent(permissions.allowCopy)
                    setCanModify(permissions.allowModify)
                    setCanModifyAnnotations(permissions.allowModify)
                    setCanFillInForm(permissions.allowModify)
                }
                val policy = StandardProtectionPolicy(ownerPassword, userPassword, ap).apply {
                    encryptionKeyLength = 256
                }
                doc.protect(policy)
                doc.save(outputFile)
            }
        }
    }

    suspend fun unlockPdf(
        sourceFile: File,
        outputFile: File,
        password: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            PDDocument.load(sourceFile, password).use { doc ->
                doc.isAllSecurityToBeRemoved = true
                doc.save(outputFile)
            }
        }
    }

    suspend fun stripMetadata(sourceFile: File, outputFile: File): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                outputFile.parentFile?.mkdirs()
                PDDocument.load(sourceFile).use { doc ->
                    doc.documentInformation = org.apache.pdfbox.pdmodel.PDDocumentInformation()
                    doc.documentCatalog.metadata = null
                    doc.save(outputFile)
                }
            }
        }

    suspend fun sanitizeDocument(sourceFile: File, outputFile: File): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                outputFile.parentFile?.mkdirs()
                PDDocument.load(sourceFile).use { doc ->
                    doc.documentInformation = org.apache.pdfbox.pdmodel.PDDocumentInformation()
                    doc.documentCatalog.metadata = null
                    doc.documentCatalog.documentOutline = null
                    doc.documentCatalog.setOpenAction(null)
                    doc.documentCatalog.names = null
                    for (page in doc.pages) {
                        page.annotations = emptyList()
                    }
                    doc.save(outputFile)
                }
            }
        }

    suspend fun flattenExistingPdf(sourceFile: File, outputFile: File): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                outputFile.parentFile?.mkdirs()
                PDDocument.load(sourceFile).use { doc ->
                    doc.documentCatalog?.acroForm?.flatten()
                    for (page in doc.pages) {
                        page.annotations = emptyList()
                    }
                    doc.save(outputFile)
                }
            }
        }

    suspend fun splitByPageCount(
        sourceFile: File,
        outputDir: File,
        pagesPerSplit: Int
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            require(pagesPerSplit >= 1) { "Pages per split must be >= 1." }
            outputDir.mkdirs()
            val base = sourceFile.nameWithoutExtension
            var filesCreated = 0
            PDDocument.load(sourceFile).use { src ->
                var start = 0
                while (start < src.numberOfPages) {
                    val end = (start + pagesPerSplit).coerceAtMost(src.numberOfPages)
                    PDDocument().use { chunk ->
                        for (p in start until end) {
                            chunk.importPage(src.getPage(p))
                        }
                        filesCreated++
                        chunk.save(File(outputDir, "${base}_part_$filesCreated.pdf"))
                    }
                    start = end
                }
            }
            filesCreated
        }
    }

    suspend fun splitByTopLevelBookmarks(
        sourceFile: File,
        outputDir: File
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            outputDir.mkdirs()
            val base = sourceFile.nameWithoutExtension
            PDDocument.load(sourceFile).use { src ->
                val outline = src.documentCatalog?.documentOutline
                val startPages = mutableListOf<Pair<Int, String>>()
                var node = outline?.firstChild
                while (node != null) {
                    val destPage = runCatching { node.findDestinationPage(src) }.getOrNull()
                    val idx = if (destPage != null) src.pages.indexOf(destPage) else -1
                    if (idx >= 0) {
                        val safeTitle = node.title.orEmpty().replace(Regex("[^a-zA-Z0-9_-]"), "_").take(32)
                        startPages += idx to safeTitle.ifBlank { "section_${startPages.size + 1}" }
                    }
                    node = node.nextSibling
                }
                val sorted = startPages.distinctBy { it.first }.sortedBy { it.first }
                if (sorted.isEmpty()) {
                    return@use 0
                }
                var count = 0
                for (i in sorted.indices) {
                    val s = sorted[i].first
                    val e = if (i + 1 < sorted.size) sorted[i + 1].first else src.numberOfPages
                    if (s < e) {
                        PDDocument().use { part ->
                            for (p in s until e) {
                                part.importPage(src.getPage(p))
                            }
                            count++
                            part.save(File(outputDir, "${base}_${count}_${sorted[i].second}.pdf"))
                        }
                    }
                }
                count
            }
        }
    }

    suspend fun normalizePageSizes(
        sourceFile: File,
        outputFile: File,
        targetSize: ImagePageSize = ImagePageSize.A4
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            val targetRect = if (targetSize == ImagePageSize.LETTER) PDRectangle.LETTER else PDRectangle.A4
            PDDocument.load(sourceFile).use { src ->
                val renderer = PDFRenderer(src)
                PDDocument().use { dst ->
                    for (i in 0 until src.numberOfPages) {
                        val newPage = PDPage(targetRect)
                        dst.addPage(newPage)
                        val rendered = renderer.renderImageWithDPI(i, 144f, ImageType.RGB)
                        val xObj = JPEGFactory.createFromImage(dst, rendered, 0.90f)
                        val scale = minOf(targetRect.width / rendered.width, targetRect.height / rendered.height)
                        val dw = rendered.width * scale
                        val dh = rendered.height * scale
                        val dx = (targetRect.width - dw) / 2f
                        val dy = (targetRect.height - dh) / 2f
                        PDPageContentStream(dst, newPage).use { cs ->
                            cs.drawImage(xObj, dx, dy, dw, dh)
                        }
                    }
                    dst.save(outputFile)
                }
            }
        }
    }

    suspend fun addHeadersAndFooters(
        sourceFile: File,
        outputFile: File,
        options: HeaderFooterOptions
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            PDDocument.load(sourceFile).use { doc ->
                val total = doc.numberOfPages
                doc.pages.forEachIndexed { idx, page ->
                    val box = page.cropBox ?: page.mediaBox
                    val font = PDType1Font.HELVETICA
                    val size = options.fontSizePt
                    val topY = box.upperRightY - 22f
                    val botY = box.lowerLeftY + 18f

                    fun expand(raw: String) = encodeSafeForType1(
                        raw.replace("{page}", "${idx + 1}").replace("{total}", "$total")
                    )

                    PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
                        cs.setFont(font, size)
                        cs.setNonStrokingColor(Color(45, 45, 45))
                        val entries = listOf(
                            Triple(expand(options.headerLeft), box.lowerLeftX + 28f, topY),
                            Triple(expand(options.headerCenter), box.lowerLeftX + box.width / 2f - (font.getStringWidth(expand(options.headerCenter)) / 1000f * size) / 2f, topY),
                            Triple(expand(options.headerRight), box.upperRightX - 28f - (font.getStringWidth(expand(options.headerRight)) / 1000f * size), topY),
                            Triple(expand(options.footerLeft), box.lowerLeftX + 28f, botY),
                            Triple(expand(options.footerCenter), box.lowerLeftX + box.width / 2f - (font.getStringWidth(expand(options.footerCenter)) / 1000f * size) / 2f, botY),
                            Triple(expand(options.footerRight), box.upperRightX - 28f - (font.getStringWidth(expand(options.footerRight)) / 1000f * size), botY)
                        )
                        entries.forEach { (text, x, y) ->
                            if (text.isNotBlank()) {
                                cs.beginText()
                                cs.newLineAtOffset(x, y)
                                cs.showText(text)
                                cs.endText()
                            }
                        }
                    }
                }
                doc.save(outputFile)
            }
        }
    }

    suspend fun trueRedact(
        sourceFile: File,
        outputFile: File,
        redactionsByPage: Map<Int, List<PlatformRect>>,
        stripMetadata: Boolean = false
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { src ->
                val renderer = PDFRenderer(src)
                PDDocument(MemoryUsageSetting.setupTempFileOnly()).use { dst ->
                    for (i in 0 until src.numberOfPages) {
                        val origPage = src.getPage(i)
                        val boxes = redactionsByPage[i].orEmpty()
                        if (boxes.isEmpty()) {
                            dst.importPage(origPage)
                        } else {
                            val rendered = renderer.renderImageWithDPI(i, 200f, ImageType.RGB)
                            val g = rendered.createGraphics()
                            try {
                                g.color = Color.BLACK
                                boxes.forEach { r ->
                                    val x = (r.left * rendered.width).toInt()
                                    val y = (r.top * rendered.height).toInt()
                                    val w = (r.width * rendered.width).toInt().coerceAtLeast(4)
                                    val h = (r.height * rendered.height).toInt().coerceAtLeast(4)
                                    g.fillRect(x, y, w, h)
                                }
                            } finally {
                                g.dispose()
                            }
                            val crop = origPage.cropBox ?: origPage.mediaBox
                            val normRot = ((origPage.rotation % 360) + 360) % 360
                            val targetBox = if (normRot == 90 || normRot == 270) {
                                PDRectangle(crop.height, crop.width)
                            } else {
                                PDRectangle(crop.width, crop.height)
                            }
                            val newPage = PDPage(targetBox)
                            dst.addPage(newPage)
                            val imgXObj = JPEGFactory.createFromImage(dst, rendered, 0.92f)
                            rendered.flush()
                            PDPageContentStream(dst, newPage).use { cs ->
                                cs.drawImage(imgXObj, 0f, 0f, targetBox.width, targetBox.height)
                            }
                        }
                    }
                    if (stripMetadata) {
                        dst.documentInformation = org.apache.pdfbox.pdmodel.PDDocumentInformation()
                        dst.documentCatalog.metadata = null
                        dst.documentCatalog.names?.embeddedFiles = null
                    }
                    dst.save(outputFile)
                }
            }
        }
    }

    suspend fun pdfToPdfA(sourceFile: File, outputFile: File): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                outputFile.parentFile?.mkdirs()
                val iccBytes = ICC_Profile.getInstance(ColorSpace.CS_sRGB).data
                PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
                    val intent = PDOutputIntent(doc, ByteArrayInputStream(iccBytes)).apply {
                        info = "sRGB IEC61966-2.1"
                        outputCondition = "sRGB IEC61966-2.1"
                        outputConditionIdentifier = "sRGB IEC61966-2.1"
                        registryName = "http://www.color.org"
                    }
                    doc.documentCatalog.addOutputIntent(intent)
                    val xmp = """<?xpacket begin="" id="W5M0MpCehiHzreSzNTczkc9d"?>
<x:xmpmeta xmlns:x="adobe:ns:meta/">
  <rdf:RDF xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#">
    <rdf:Description rdf:about="" xmlns:pdfaid="http://www.aiim.org/pdfa/ns/id/">
      <pdfaid:part>1</pdfaid:part>
      <pdfaid:conformance>B</pdfaid:conformance>
    </rdf:Description>
  </rdf:RDF>
</x:xmpmeta>
<?xpacket end="w"?>""".toByteArray(Charsets.UTF_8)
                    val metadata = PDMetadata(doc)
                    metadata.importXMPMetadata(xmp)
                    doc.documentCatalog.metadata = metadata
                    doc.save(outputFile)
                }
            }
        }

    suspend fun repairPdf(sourceFile: File, outputFile: File): Result<RepairReport> =
        withContext(Dispatchers.IO) {
            runCatching {
                outputFile.parentFile?.mkdirs()
                val issues = mutableListOf<String>()
                var recovered = 0
                PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { src ->
                    PDDocument().use { dst ->
                        for (i in 0 until src.numberOfPages) {
                            runCatching {
                                dst.importPage(src.getPage(i))
                                recovered++
                            }.onFailure {
                                issues += "Skipped corrupted page ${i + 1}: ${it.message}"
                            }
                        }
                        if (issues.isEmpty()) {
                            issues += "Rebuilt cross-reference table and object streams."
                        }
                        dst.save(outputFile)
                    }
                }
                RepairReport(recoveredPages = recovered, issuesFixed = issues)
            }
        }

    suspend fun imagesToPdf(
        imageFiles: List<File>,
        outputFile: File,
        pageSize: ImagePageSize,
        marginPt: Float = 16f
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(imageFiles.isNotEmpty()) { "Select at least one image." }
            outputFile.parentFile?.mkdirs()
            PDDocument().use { doc ->
                imageFiles.forEach { imgFile ->
                    val buffered = ImageIO.read(imgFile) ?: error("Unsupported image: ${imgFile.name}")
                    val rect = when (pageSize) {
                        ImagePageSize.FIT_IMAGE -> PDRectangle(buffered.width.toFloat(), buffered.height.toFloat())
                        ImagePageSize.A4 -> PDRectangle.A4
                        ImagePageSize.LETTER -> PDRectangle.LETTER
                    }
                    val page = PDPage(rect)
                    doc.addPage(page)
                    val xObj = LosslessFactory.createFromImage(doc, buffered)
                    val m = if (pageSize == ImagePageSize.FIT_IMAGE) 0f else marginPt
                    val availW = (rect.width - 2 * m).coerceAtLeast(10f)
                    val availH = (rect.height - 2 * m).coerceAtLeast(10f)
                    val scale = minOf(availW / buffered.width, availH / buffered.height)
                    val drawW = buffered.width * scale
                    val drawH = buffered.height * scale
                    val x = (rect.width - drawW) / 2f
                    val y = (rect.height - drawH) / 2f
                    PDPageContentStream(doc, page).use { cs ->
                        cs.drawImage(xObj, x, y, drawW, drawH)
                    }
                }
                doc.save(outputFile)
            }
        }
    }

    suspend fun batchConvertImages(
        imageFiles: List<File>,
        outputDir: File,
        targetFormat: String = "png",
        maxWidthPx: Int? = null,
        jpegQuality: Float = 0.85f
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            require(imageFiles.isNotEmpty()) { "Select at least one image." }
            val fmt = targetFormat.lowercase().let { if (it == "jpeg") "jpg" else it }
            require(fmt in setOf("png", "jpg", "webp")) { "Unsupported format: $targetFormat" }
            if (fmt == "webp" && !ImageIO.getImageWritersByFormatName("webp").hasNext()) {
                error("WebP encoding requires a WebP ImageIO plugin; please choose PNG or JPG.")
            }
            outputDir.mkdirs()
            var count = 0
            imageFiles.forEach { src ->
                val loaded = ImageIO.read(src) ?: error("Could not read image: ${src.name}")
                val resized = if (maxWidthPx != null && loaded.width > maxWidthPx) {
                    val newH = ((loaded.height.toDouble() * maxWidthPx) / loaded.width).toInt().coerceAtLeast(1)
                    val rgb = BufferedImage(maxWidthPx, newH, if (fmt == "png") BufferedImage.TYPE_INT_ARGB else BufferedImage.TYPE_INT_RGB)
                    val g = rgb.createGraphics()
                    try {
                        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR)
                        g.drawImage(loaded, 0, 0, maxWidthPx, newH, null)
                    } finally {
                        g.dispose()
                    }
                    rgb
                } else if (fmt == "jpg" && loaded.type != BufferedImage.TYPE_INT_RGB) {
                    val rgb = BufferedImage(loaded.width, loaded.height, BufferedImage.TYPE_INT_RGB)
                    val g = rgb.createGraphics()
                    try {
                        g.color = Color.WHITE
                        g.fillRect(0, 0, loaded.width, loaded.height)
                        g.drawImage(loaded, 0, 0, null)
                    } finally {
                        g.dispose()
                    }
                    rgb
                } else {
                    loaded
                }
                val outFile = File(outputDir, "${src.nameWithoutExtension}_converted.$fmt")
                if (fmt == "jpg") {
                    val writer = ImageIO.getImageWritersByFormatName("jpeg").next()
                    val param = writer.defaultWriteParam.apply {
                        compressionMode = javax.imageio.ImageWriteParam.MODE_EXPLICIT
                        compressionQuality = jpegQuality.coerceIn(0.2f, 1.0f)
                    }
                    ImageIO.createImageOutputStream(outFile).use { ios ->
                        writer.output = ios
                        writer.write(null, javax.imageio.IIOImage(resized, null, null), param)
                    }
                    writer.dispose()
                } else {
                    ImageIO.write(resized, fmt, outFile)
                }
                count++
            }
            count
        }
    }

    suspend fun pdfToImages(
        sourceFile: File,
        outputDir: File,
        baseName: String = sourceFile.nameWithoutExtension,
        asPng: Boolean = true,
        dpi: Float = 150f
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            outputDir.mkdirs()
            val fmt = if (asPng) "png" else "jpg"
            var count = 0
            PDDocument.load(sourceFile).use { doc ->
                val renderer = PDFRenderer(doc)
                for (i in 0 until doc.numberOfPages) {
                    val img = renderer.renderImageWithDPI(i, dpi, ImageType.RGB)
                    ImageIO.write(img, fmt, File(outputDir, "${baseName}_page_${i + 1}.$fmt"))
                    count++
                }
            }
            count
        }
    }

    suspend fun createRichTextPdf(
        outputFile: File,
        title: String,
        markdownBody: String,
        pageSize: ImagePageSize = ImagePageSize.A4
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            val rect = if (pageSize == ImagePageSize.LETTER) PDRectangle.LETTER else PDRectangle.A4
            val margin = 52f
            val lineHeight = 16f
            val maxCharsPerLine = 82

            val wrappedLines = mutableListOf<String>()
            if (title.isNotBlank()) {
                wrappedLines += "# $title"
                wrappedLines += ""
            }
            markdownBody.lines().forEach { raw ->
                if (raw.isBlank()) {
                    wrappedLines += ""
                } else {
                    var rem = raw
                    while (rem.length > maxCharsPerLine) {
                        val splitAt = rem.lastIndexOf(' ', maxCharsPerLine).takeIf { it > 20 } ?: maxCharsPerLine
                        wrappedLines += rem.substring(0, splitAt)
                        rem = rem.substring(splitAt).trimStart()
                    }
                    if (rem.isNotEmpty()) wrappedLines += rem
                }
            }

            PDDocument().use { doc ->
                var page = PDPage(rect)
                doc.addPage(page)
                var cs = PDPageContentStream(doc, page)
                var y = rect.height - margin
                var pages = 1

                for (line in wrappedLines) {
                    if (y < margin + lineHeight) {
                        cs.close()
                        page = PDPage(rect)
                        doc.addPage(page)
                        cs = PDPageContentStream(doc, page)
                        y = rect.height - margin
                        pages++
                    }
                    val isHeading = line.startsWith("# ")
                    val font = if (isHeading) PDType1Font.HELVETICA_BOLD else PDType1Font.HELVETICA
                    val size = if (isHeading) 16f else 11f
                    val clean = encodeSafeForType1(if (isHeading) line.removePrefix("# ") else line)
                    cs.beginText()
                    cs.setFont(font, size)
                    cs.setNonStrokingColor(Color(24, 22, 20))
                    cs.newLineAtOffset(margin, y)
                    cs.showText(clean)
                    cs.endText()
                    y -= if (isHeading) 24f else lineHeight
                }
                cs.close()
                doc.save(outputFile)
                pages
            }
        }
    }

    suspend fun createPaperTemplatePdf(
        outputFile: File,
        pageCount: Int,
        templateType: PaperTemplateType,
        pageSize: ImagePageSize,
        tint: PaperTint,
        spacing: PaperLineSpacingMm
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            val rect = if (pageSize == ImagePageSize.LETTER) PDRectangle.LETTER else PDRectangle.A4
            val spacingPt = spacing.mm * 2.83465f
            val bgColor = Color((tint.argb and 0xFFFFFF).toInt())

            PDDocument().use { doc ->
                repeat(pageCount.coerceIn(1, 100)) {
                    val page = PDPage(rect)
                    doc.addPage(page)
                    PDPageContentStream(doc, page).use { cs ->
                        cs.setNonStrokingColor(bgColor)
                        cs.addRect(0f, 0f, rect.width, rect.height)
                        cs.fill()

                        cs.setStrokingColor(Color(205, 200, 192))
                        cs.setLineWidth(0.6f)
                        when (templateType) {
                            PaperTemplateType.BLANK -> Unit
                            PaperTemplateType.LINED, PaperTemplateType.CORNELL -> {
                                var y = rect.height - 56f
                                while (y > 40f) {
                                    cs.moveTo(40f, y)
                                    cs.lineTo(rect.width - 40f, y)
                                    cs.stroke()
                                    y -= spacingPt
                                }
                                if (templateType == PaperTemplateType.CORNELL) {
                                    cs.setStrokingColor(Color(190, 18, 60))
                                    cs.moveTo(150f, 40f)
                                    cs.lineTo(150f, rect.height - 40f)
                                    cs.stroke()
                                }
                            }
                            PaperTemplateType.GRID -> {
                                var x = 36f
                                while (x < rect.width - 36f) {
                                    cs.moveTo(x, 36f)
                                    cs.lineTo(x, rect.height - 36f)
                                    cs.stroke()
                                    x += spacingPt
                                }
                                var y = 36f
                                while (y < rect.height - 36f) {
                                    cs.moveTo(36f, y)
                                    cs.lineTo(rect.width - 36f, y)
                                    cs.stroke()
                                    y += spacingPt
                                }
                            }
                            PaperTemplateType.DOTTED -> {
                                cs.setNonStrokingColor(Color(180, 175, 168))
                                var x = 36f
                                while (x < rect.width - 36f) {
                                    var y = 36f
                                    while (y < rect.height - 36f) {
                                        cs.addRect(x, y, 1.4f, 1.4f)
                                        cs.fill()
                                        y += spacingPt
                                    }
                                    x += spacingPt
                                }
                            }
                            PaperTemplateType.MUSIC_STAFF -> {
                                var y = rect.height - 64f
                                while (y > 80f) {
                                    repeat(5) { line ->
                                        val ly = y - line * 6f
                                        cs.moveTo(40f, ly)
                                        cs.lineTo(rect.width - 40f, ly)
                                        cs.stroke()
                                    }
                                    y -= 58f
                                }
                            }
                        }
                    }
                }
                doc.save(outputFile)
            }
        }
    }

    suspend fun inspectAcroFormFields(sourceFile: File): Result<List<AcroFormFieldItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                PDDocument.load(sourceFile).use { doc ->
                    val form = doc.documentCatalog?.acroForm ?: return@use emptyList()
                    form.fieldTree.mapNotNull { field ->
                        val name = field.fullyQualifiedName ?: return@mapNotNull null
                        when (field) {
                            is PDCheckBox -> AcroFormFieldItem(
                                name = name,
                                label = field.partialName ?: name,
                                type = AcroFormFieldType.CHECKBOX,
                                value = if (field.isChecked) "Yes" else "Off",
                                isChecked = field.isChecked
                            )
                            is PDTextField -> AcroFormFieldItem(
                                name = name,
                                label = field.partialName ?: name,
                                type = AcroFormFieldType.TEXT,
                                value = field.value.orEmpty()
                            )
                            else -> AcroFormFieldItem(
                                name = name,
                                label = field.partialName ?: name,
                                type = AcroFormFieldType.OTHER,
                                value = field.valueAsString.orEmpty()
                            )
                        }
                    }
                }
            }
        }

    suspend fun saveAcroFormValues(
        sourceFile: File,
        outputFile: File,
        values: Map<String, String>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            PDDocument.load(sourceFile).use { doc ->
                val form = doc.documentCatalog?.acroForm ?: error("This PDF has no fillable form fields.")
                values.forEach { (name, value) ->
                    when (val field = form.getField(name)) {
                        is PDCheckBox -> if (value.equals("true", true) || value.equals("Yes", true)) field.check() else field.unCheck()
                        else -> field?.setValue(value)
                    }
                }
                doc.save(outputFile)
            }
        }
    }

    suspend fun addTextFormField(
        sourceFile: File,
        outputFile: File,
        pageIndex: Int,
        fieldName: String,
        normalizedRect: PlatformRect
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            PDDocument.load(sourceFile).use { doc ->
                val page = doc.getPage(pageIndex)
                val catalog = doc.documentCatalog
                val form = catalog.acroForm ?: PDAcroForm(doc).also { catalog.acroForm = it }
                val textBox = PDTextField(form).apply {
                    partialName = fieldName
                    defaultAppearance = "/Helv 11 Tf 0 g"
                }
                val box = page.cropBox ?: page.mediaBox
                val rect = PDRectangle(
                    box.lowerLeftX + box.width * normalizedRect.left,
                    box.lowerLeftY + box.height * (1f - normalizedRect.bottom),
                    (box.width * normalizedRect.width).coerceAtLeast(48f),
                    (box.height * normalizedRect.height).coerceAtLeast(20f)
                )
                val widget = textBox.widgets.first()
                widget.rectangle = rect
                widget.page = page
                page.annotations.add(widget)
                form.fields.add(textBox)
                doc.save(outputFile)
            }
        }
    }

    suspend fun applyMarkupsAndAnnotations(
        sourceFile: File,
        outputFile: File,
        textEdits: List<PdfTextEditItem> = emptyList(),
        markups: List<PdfTextMarkupItem> = emptyList(),
        inkStrokes: List<PdfInkStrokeItem> = emptyList(),
        shapes: List<PdfShapeAnnotation> = emptyList(),
        stickyNotes: List<PdfStickyNote> = emptyList(),
        annotations: List<PdfAnnotationItem> = emptyList()
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
                val unicodeFont = loadSystemUnicodeFont(doc)
                val pageIndices = (
                    textEdits.map { it.pageIndex } +
                        markups.map { it.pageIndex } +
                        inkStrokes.map { it.pageIndex } +
                        shapes.map { it.pageIndex } +
                        stickyNotes.map { it.pageIndex } +
                        annotations.map { it.pageIndex }
                    ).distinct()

                for (pageIdx in pageIndices) {
                    if (pageIdx !in 0 until doc.numberOfPages) continue
                    val page = doc.getPage(pageIdx)
                    val box = page.cropBox ?: page.mediaBox

                    PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
                        markups.filter { it.pageIndex == pageIdx }.forEach { m ->
                            val gs = PDExtendedGraphicsState().apply { nonStrokingAlphaConstant = m.opacity }
                            cs.setGraphicsStateParameters(gs)
                            cs.setNonStrokingColor(Color((m.colorArgb and 0xFFFFFF).toInt()))
                            val x = box.lowerLeftX + box.width * m.normalizedX
                            val y = box.lowerLeftY + box.height * (1f - m.normalizedY - m.normalizedHeight)
                            val w = box.width * m.normalizedWidth
                            val h = box.height * m.normalizedHeight
                            when (m.type) {
                                MarkupType.HIGHLIGHT -> {
                                    cs.addRect(x, y, w, h)
                                    cs.fill()
                                }
                                MarkupType.UNDERLINE -> {
                                    cs.setStrokingColor(Color((m.colorArgb and 0xFFFFFF).toInt()))
                                    cs.setLineWidth(1.8f)
                                    cs.moveTo(x, y)
                                    cs.lineTo(x + w, y)
                                    cs.stroke()
                                }
                                MarkupType.STRIKETHROUGH -> {
                                    cs.setStrokingColor(Color((m.colorArgb and 0xFFFFFF).toInt()))
                                    cs.setLineWidth(1.8f)
                                    cs.moveTo(x, y + h * 0.5f)
                                    cs.lineTo(x + w, y + h * 0.5f)
                                    cs.stroke()
                                }
                                MarkupType.SQUIGGLY -> {
                                    cs.setStrokingColor(Color((m.colorArgb and 0xFFFFFF).toInt()))
                                    cs.setLineWidth(1.3f)
                                    var cx = x
                                    var up = true
                                    cs.moveTo(cx, y)
                                    while (cx < x + w) {
                                        cx = (cx + 4f).coerceAtMost(x + w)
                                        cs.lineTo(cx, if (up) y + 3f else y)
                                        up = !up
                                    }
                                    cs.stroke()
                                }
                            }
                        }

                        textEdits.filter { it.pageIndex == pageIdx }.forEach { edit ->
                            val x = box.lowerLeftX + box.width * edit.normalizedX
                            val y = box.lowerLeftY + box.height * (1f - edit.normalizedY - edit.normalizedHeight)
                            val w = box.width * edit.normalizedWidth
                            val h = box.height * edit.normalizedHeight
                            edit.backgroundColorArgb?.let { bg ->
                                cs.setNonStrokingColor(Color((bg and 0xFFFFFF).toInt()))
                                cs.addRect(x, y, w, h)
                                cs.fill()
                            }
                            val isAscii = edit.replacementText.all { it.code in 32..126 }
                            val editFont: PDFont = if (isAscii || unicodeFont == null) {
                                if (edit.isBold) PDType1Font.HELVETICA_BOLD else PDType1Font.HELVETICA
                            } else {
                                unicodeFont
                            }
                            val renderedText = if (isAscii || unicodeFont == null) {
                                encodeSafeForType1(edit.replacementText)
                            } else {
                                filterEncodable(reorderBidiVisual(edit.replacementText), editFont)
                            }
                            cs.beginText()
                            cs.setNonStrokingColor(Color((edit.textColorArgb and 0xFFFFFF).toInt()))
                            cs.setFont(editFont, edit.fontSizeSp)
                            cs.newLineAtOffset(x + 2f, y + (h * 0.25f))
                            if (renderedText.isNotEmpty()) cs.showText(renderedText)
                            cs.endText()
                        }

                        inkStrokes.filter { it.pageIndex == pageIdx }.forEach { stroke ->
                            if (stroke.points.size >= 2) {
                                cs.setStrokingColor(Color((stroke.colorArgb and 0xFFFFFF).toInt()))
                                cs.setLineWidth(stroke.strokeWidthPt)
                                val first = stroke.points.first()
                                cs.moveTo(box.lowerLeftX + box.width * first.x, box.lowerLeftY + box.height * (1f - first.y))
                                stroke.points.drop(1).forEach { pt ->
                                    cs.lineTo(box.lowerLeftX + box.width * pt.x, box.lowerLeftY + box.height * (1f - pt.y))
                                }
                                cs.stroke()
                            }
                        }

                        shapes.filter { it.pageIndex == pageIdx }.forEach { shape ->
                            cs.setStrokingColor(Color((shape.colorArgb and 0xFFFFFF).toInt()))
                            cs.setLineWidth(shape.strokeWidthPt)
                            val sx = box.lowerLeftX + box.width * shape.startX
                            val sy = box.lowerLeftY + box.height * (1f - shape.startY)
                            val ex = box.lowerLeftX + box.width * shape.endX
                            val ey = box.lowerLeftY + box.height * (1f - shape.endY)
                            when (shape.kind) {
                                ShapeKind.RECTANGLE, ShapeKind.CALLOUT -> {
                                    val rx = minOf(sx, ex)
                                    val ry = minOf(sy, ey)
                                    val rw = kotlin.math.abs(ex - sx)
                                    val rh = kotlin.math.abs(ey - sy)
                                    cs.addRect(rx, ry, rw, rh)
                                    cs.stroke()
                                    if (shape.kind == ShapeKind.CALLOUT) {
                                        cs.moveTo(rx, ry + rh * 0.5f)
                                        cs.lineTo(rx - 18f, ry - 12f)
                                        cs.stroke()
                                    }
                                }
                                ShapeKind.OVAL -> {
                                    val rx = minOf(sx, ex)
                                    val ry = minOf(sy, ey)
                                    val rw = kotlin.math.abs(ex - sx)
                                    val rh = kotlin.math.abs(ey - sy)
                                    val k = 0.5522847f
                                    val ox = (rw / 2f) * k
                                    val oy = (rh / 2f) * k
                                    val xm = rx + rw / 2f
                                    val ym = ry + rh / 2f
                                    cs.moveTo(rx, ym)
                                    cs.curveTo(rx, ym + oy, xm - ox, ry + rh, xm, ry + rh)
                                    cs.curveTo(xm + ox, ry + rh, rx + rw, ym + oy, rx + rw, ym)
                                    cs.curveTo(rx + rw, ym - oy, xm + ox, ry, xm, ry)
                                    cs.curveTo(xm - ox, ry, rx, ym - oy, rx, ym)
                                    cs.stroke()
                                }
                                ShapeKind.LINE -> {
                                    cs.moveTo(sx, sy)
                                    cs.lineTo(ex, ey)
                                    cs.stroke()
                                }
                                ShapeKind.ARROW -> {
                                    cs.moveTo(sx, sy)
                                    cs.lineTo(ex, ey)
                                    val angle = atan2((ey - sy).toDouble(), (ex - sx).toDouble())
                                    val head = 10.0
                                    cs.moveTo(ex, ey)
                                    cs.lineTo((ex - head * cos(angle - 0.5)).toFloat(), (ey - head * sin(angle - 0.5)).toFloat())
                                    cs.moveTo(ex, ey)
                                    cs.lineTo((ex - head * cos(angle + 0.5)).toFloat(), (ey - head * sin(angle + 0.5)).toFloat())
                                    cs.stroke()
                                }
                                ShapeKind.POLYGON -> {
                                    val pts = shape.vertices
                                    if (pts.size >= 3) {
                                        cs.moveTo(box.lowerLeftX + box.width * pts.first().x, box.lowerLeftY + box.height * (1f - pts.first().y))
                                        pts.drop(1).forEach { p ->
                                            cs.lineTo(box.lowerLeftX + box.width * p.x, box.lowerLeftY + box.height * (1f - p.y))
                                        }
                                        cs.closeAndStroke()
                                    }
                                }
                                ShapeKind.CLOUD -> {
                                    val rx = minOf(sx, ex)
                                    val ry = minOf(sy, ey)
                                    val rw = kotlin.math.abs(ex - sx).coerceAtLeast(24f)
                                    val rh = kotlin.math.abs(ey - sy).coerceAtLeast(24f)
                                    val steps = 6
                                    for (k in 0 until steps) {
                                        val cx = rx + (rw / steps) * (k + 0.5f)
                                        cs.moveTo(cx - rw / (steps * 2f), ry + rh)
                                        cs.curveTo(cx - 2f, ry + rh + 8f, cx + 2f, ry + rh + 8f, cx + rw / (steps * 2f), ry + rh)
                                        cs.moveTo(cx - rw / (steps * 2f), ry)
                                        cs.curveTo(cx - 2f, ry - 8f, cx + 2f, ry - 8f, cx + rw / (steps * 2f), ry)
                                    }
                                    cs.addRect(rx, ry, rw, rh)
                                    cs.stroke()
                                }
                            }
                        }

                        annotations.filter { it.pageIndex == pageIdx }.forEach { ann ->
                            when (ann) {
                                is PdfAnnotationItem.TextStamp -> {
                                    val x = box.lowerLeftX + box.width * ann.normalizedX
                                    val y = box.lowerLeftY + box.height * (1f - ann.normalizedY)
                                    val stampColor = Color((ann.colorArgb and 0xFFFFFF).toInt())
                                    val label = encodeSafeForType1(ann.text)
                                    val tw = PDType1Font.HELVETICA_BOLD.getStringWidth(label) / 1000f * 13f
                                    cs.setStrokingColor(stampColor)
                                    cs.setLineWidth(1.5f)
                                    cs.addRect(x, y - 6f, tw + 16f, 24f)
                                    cs.stroke()
                                    cs.beginText()
                                    cs.setFont(PDType1Font.HELVETICA_BOLD, 13f)
                                    cs.setNonStrokingColor(stampColor)
                                    cs.newLineAtOffset(x + 8f, y)
                                    cs.showText(label)
                                    cs.endText()
                                }
                                is PdfAnnotationItem.SignatureStamp -> {
                                    val imgFile = File(ann.imagePath)
                                    if (imgFile.exists()) {
                                        val bi = ImageIO.read(imgFile)
                                        if (bi != null) {
                                            val xObj = LosslessFactory.createFromImage(doc, bi)
                                            val x = box.lowerLeftX + box.width * ann.normalizedX
                                            val y = box.lowerLeftY + box.height * (1f - ann.normalizedY - ann.normalizedHeight)
                                            cs.drawImage(xObj, x, y, box.width * ann.normalizedWidth, box.height * ann.normalizedHeight)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    stickyNotes.filter { it.pageIndex == pageIdx }.forEach { note ->
                        val pdNote = PDAnnotationText().apply {
                            name = PDAnnotationText.NAME_COMMENT
                            titlePopup = note.title
                            contents = note.body
                            rectangle = PDRectangle(
                                box.lowerLeftX + box.width * note.normalizedX,
                                box.lowerLeftY + box.height * (1f - note.normalizedY) - 24f,
                                24f,
                                24f
                            )
                        }
                        page.annotations.add(pdNote)
                    }
                }
                doc.save(outputFile)
            }
        }
    }

    private fun detectNonWhiteBounds(img: BufferedImage): PlatformRect? {
        var minX = img.width
        var minY = img.height
        var maxX = 0
        var maxY = 0
        var found = false
        for (y in 0 until img.height step 2) {
            for (x in 0 until img.width step 2) {
                val rgb = img.getRGB(x, y)
                val r = (rgb shr 16) and 0xFF
                val g = (rgb shr 8) and 0xFF
                val b = rgb and 0xFF
                if (r < 245 || g < 245 || b < 245) {
                    found = true
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        if (!found) return null
        val pad = 0.02f
        return PlatformRect(
            left = (minX.toFloat() / img.width - pad).coerceIn(0f, 0.9f),
            top = (minY.toFloat() / img.height - pad).coerceIn(0f, 0.9f),
            right = (maxX.toFloat() / img.width + pad).coerceIn(0.1f, 1f),
            bottom = (maxY.toFloat() / img.height + pad).coerceIn(0.1f, 1f)
        )
    }

    fun encodeSafeForType1(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            sb.append(if (ch.code in 32..126 || ch.code in 160..255) ch else ' ')
        }
        return sb.toString()
    }

    private fun loadSystemUnicodeFont(doc: PDDocument): PDFont? {
        val windir = System.getenv("WINDIR") ?: "C:\\Windows"
        for (name in listOf("arial.ttf", "segoeui.ttf", "tahoma.ttf", "times.ttf")) {
            val f = File(windir, "Fonts\\$name")
            if (f.exists()) {
                return runCatching { PDType0Font.load(doc, f) }.getOrNull()
            }
        }
        return null
    }

    private fun reorderBidiVisual(text: String): String {
        val bidi = java.text.Bidi(text, java.text.Bidi.DIRECTION_DEFAULT_LEFT_TO_RIGHT)
        if (bidi.isLeftToRight) return text
        val runCount = bidi.runCount
        val levels = ByteArray(runCount)
        val runs = Array(runCount) { idx ->
            levels[idx] = bidi.getRunLevel(idx).toByte()
            text.substring(bidi.getRunStart(idx), bidi.getRunLimit(idx))
        }
        java.text.Bidi.reorderVisually(levels, 0, runs, 0, runCount)
        return runs.joinToString("")
    }

    private fun filterEncodable(text: String, font: PDFont): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (runCatching { font.encode(ch.toString()); true }.getOrDefault(false)) sb.append(ch)
        }
        return sb.toString()
    }
}
