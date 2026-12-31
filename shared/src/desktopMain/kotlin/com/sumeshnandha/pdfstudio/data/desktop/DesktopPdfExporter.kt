package com.sumeshnandha.pdfstudio.data.desktop

import com.sumeshnandha.pdfstudio.domain.model.BatesNumberOptions
import com.sumeshnandha.pdfstudio.domain.model.BatchJobResult
import com.sumeshnandha.pdfstudio.domain.model.ExportFormat
import com.sumeshnandha.pdfstudio.domain.model.PdfPermissionOptions
import com.sumeshnandha.pdfstudio.domain.model.WatermarkOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.pdfbox.io.MemoryUsageSetting
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.rendering.ImageType
import org.apache.pdfbox.rendering.PDFRenderer
import org.apache.pdfbox.text.PDFTextStripper
import org.apache.pdfbox.text.TextPosition
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.imageio.ImageIO
import kotlin.math.abs

class TableClusteringStripper : PDFTextStripper() {

    private val glyphs = mutableListOf<TextPosition>()

    override fun writeString(string: String?, textPositions: MutableList<TextPosition>?) {
        if (textPositions != null) {
            glyphs.addAll(textPositions)
        }
        super.writeString(string, textPositions)
    }

    fun extractRows(doc: PDDocument, pageIndex: Int): List<List<String>> {
        glyphs.clear()
        startPage = pageIndex + 1
        endPage = pageIndex + 1
        getText(doc)
        if (glyphs.isEmpty()) return emptyList()

        val avgCharWidth = glyphs.map { it.widthDirAdj }.filter { it > 0.5f }.average().toFloat()
            .takeIf { !it.isNaN() && it > 0.5f } ?: 5f
        val yTolerance = 4.5f
        val colGapThreshold = avgCharWidth * 1.8f

        val sorted = glyphs.sortedWith(compareBy({ it.yDirAdj }, { it.xDirAdj }))
        val rowBuckets = mutableListOf<MutableList<TextPosition>>()
        for (g in sorted) {
            val lastRow = rowBuckets.lastOrNull()
            if (lastRow == null || abs(lastRow.first().yDirAdj - g.yDirAdj) > yTolerance) {
                rowBuckets += mutableListOf(g)
            } else {
                lastRow += g
            }
        }

        return rowBuckets.map { row ->
            val byX = row.sortedBy { it.xDirAdj }
            val cells = mutableListOf<String>()
            val currentCell = StringBuilder()
            var prevEndX = byX.first().xDirAdj

            for (g in byX) {
                val gap = g.xDirAdj - prevEndX
                if (gap > colGapThreshold && currentCell.isNotEmpty()) {
                    cells += currentCell.toString().trim()
                    currentCell.clear()
                } else if (gap > avgCharWidth * 0.45f && currentCell.isNotEmpty() && !currentCell.endsWith(' ')) {
                    currentCell.append(' ')
                }
                currentCell.append(g.unicode)
                prevEndX = g.xDirAdj + g.widthDirAdj
            }
            if (currentCell.isNotEmpty()) {
                cells += currentCell.toString().trim()
            }
            cells
        }.filter { row -> row.any { it.isNotBlank() } }
    }
}

class DesktopPdfExporter {

    suspend fun inspectTextDensity(sourceFile: File): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            PDDocument.load(sourceFile).use { doc ->
                val text = PDFTextStripper().getText(doc)
                text.count { !it.isWhitespace() }
            }
        }
    }

    suspend fun export(
        sourceFile: File,
        outputFile: File,
        format: ExportFormat
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            PDDocument.load(sourceFile).use { doc ->
                val title = sourceFile.nameWithoutExtension
                when (format) {
                    ExportFormat.TXT -> {
                        val text = PDFTextStripper().getText(doc)
                        outputFile.writeText(text, StandardCharsets.UTF_8)
                    }
                    ExportFormat.MARKDOWN -> {
                        val sb = StringBuilder("# $title\n\n")
                        val stripper = PDFTextStripper()
                        for (i in 1..doc.numberOfPages) {
                            stripper.startPage = i
                            stripper.endPage = i
                            sb.append("## Page $i\n\n")
                            sb.append(stripper.getText(doc).trim()).append("\n\n")
                        }
                        outputFile.writeText(sb.toString(), StandardCharsets.UTF_8)
                    }
                    ExportFormat.HTML -> {
                        val stripper = PDFTextStripper()
                        val body = buildString {
                            append("<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><title>${escapeXml(title)}</title>")
                            append("<style>body{font-family:Segoe UI,Arial,sans-serif;max-width:860px;margin:32px auto;line-height:1.6;color:#181614;background:#F7F5F0}section{background:#fff;padding:24px;margin-bottom:20px;border:1px solid #E5E0D8;border-radius:8px}</style></head><body>")
                            append("<h1>${escapeXml(title)}</h1>")
                            for (i in 1..doc.numberOfPages) {
                                stripper.startPage = i
                                stripper.endPage = i
                                append("<section><h3>Page $i</h3>")
                                stripper.getText(doc).lines().forEach { line ->
                                    if (line.isNotBlank()) append("<p>${escapeXml(line)}</p>")
                                }
                                append("</section>")
                            }
                            append("</body></html>")
                        }
                        outputFile.writeText(body, StandardCharsets.UTF_8)
                    }
                    ExportFormat.XML -> {
                        val stripper = PDFTextStripper()
                        val xml = buildString {
                            append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<document title=\"${escapeXml(title)}\" pages=\"${doc.numberOfPages}\">\n")
                            for (i in 1..doc.numberOfPages) {
                                stripper.startPage = i
                                stripper.endPage = i
                                append("  <page number=\"$i\">\n")
                                stripper.getText(doc).lines().forEach { line ->
                                    if (line.isNotBlank()) append("    <line>${escapeXml(line)}</line>\n")
                                }
                                append("  </page>\n")
                            }
                            append("</document>")
                        }
                        outputFile.writeText(xml, StandardCharsets.UTF_8)
                    }
                    ExportFormat.CSV -> {
                        val stripper = TableClusteringStripper()
                        val sb = StringBuilder()
                        for (i in 0 until doc.numberOfPages) {
                            stripper.extractRows(doc, i).forEach { row ->
                                sb.append(row.joinToString(",") { escapeCsv(it) }).append("\r\n")
                            }
                        }
                        outputFile.writeText(sb.toString(), StandardCharsets.UTF_8)
                    }
                    ExportFormat.XLSX -> {
                        val stripper = TableClusteringStripper()
                        val allRows = mutableListOf<List<String>>()
                        for (i in 0 until doc.numberOfPages) {
                            allRows += stripper.extractRows(doc, i)
                        }
                        writeXlsx(outputFile, allRows)
                    }
                    ExportFormat.DOCX -> {
                        val stripper = PDFTextStripper()
                        val pages = (1..doc.numberOfPages).map { p ->
                            stripper.startPage = p
                            stripper.endPage = p
                            stripper.getText(doc)
                        }
                        writeDocx(outputFile, title, pages)
                    }
                    ExportFormat.EPUB -> {
                        val stripper = PDFTextStripper()
                        val pages = (1..doc.numberOfPages).map { p ->
                            stripper.startPage = p
                            stripper.endPage = p
                            stripper.getText(doc)
                        }
                        writeEpub(outputFile, title, pages)
                    }
                    ExportFormat.RTF -> {
                        val text = PDFTextStripper().getText(doc)
                        val escaped = text.replace("\\", "\\\\")
                            .replace("{", "\\{")
                            .replace("}", "\\}")
                            .replace("\r\n", "\\par\n")
                            .replace("\n", "\\par\n")
                        outputFile.writeText("{\\rtf1\\ansi\\deff0 $escaped}", StandardCharsets.UTF_8)
                    }
                }
            }
            outputFile
        }
    }

    private fun escapeCsv(cell: String): String {
        val needsQuote = cell.contains(',') || cell.contains('"') || cell.contains('\n') || cell.contains('\r')
        return if (needsQuote) "\"${cell.replace("\"", "\"\"")}\"" else cell
    }

    private fun escapeXml(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

    private fun writeEpub(outputFile: File, title: String, pages: List<String>) {
        ZipOutputStream(outputFile.outputStream().buffered()).use { zos ->
            val mimeBytes = "application/epub+zip".toByteArray(StandardCharsets.US_ASCII)
            val crc = CRC32().apply { update(mimeBytes) }.value
            val mimeEntry = ZipEntry("mimetype").apply {
                method = ZipEntry.STORED
                size = mimeBytes.size.toLong()
                compressedSize = mimeBytes.size.toLong()
                this.crc = crc
            }
            zos.putNextEntry(mimeEntry)
            zos.write(mimeBytes)
            zos.closeEntry()

            putZipText(
                zos,
                "META-INF/container.xml",
                """<?xml version="1.0" encoding="UTF-8"?>
<container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container">
  <rootfiles>
    <rootfile full-path="OEBPS/content.opf" media-type="application/oebps-package+xml"/>
  </rootfiles>
</container>"""
            )

            val manifestItems = pages.indices.joinToString("\n    ") { i ->
                """<item id="page${i + 1}" href="page${i + 1}.xhtml" media-type="application/xhtml+xml"/>"""
            }
            val spineItems = pages.indices.joinToString("\n    ") { i ->
                """<itemref idref="page${i + 1}"/>"""
            }
            putZipText(
                zos,
                "OEBPS/content.opf",
                """<?xml version="1.0" encoding="UTF-8"?>
<package xmlns="http://www.idpf.org/2007/opf" unique-identifier="BookId" version="2.0">
  <metadata xmlns:dc="http://purl.org/dc/elements/1.1/">
    <dc:title>${escapeXml(title)}</dc:title>
    <dc:language>en</dc:language>
    <dc:identifier id="BookId">urn:sumitpdf:${title.hashCode()}</dc:identifier>
  </metadata>
  <manifest>
    <item id="ncx" href="toc.ncx" media-type="application/x-dtbncx+xml"/>
    $manifestItems
  </manifest>
  <spine toc="ncx">
    $spineItems
  </spine>
</package>"""
            )

            val navPoints = pages.indices.joinToString("\n    ") { i ->
                """<navPoint id="nav${i + 1}" playOrder="${i + 1}"><navLabel><text>Page ${i + 1}</text></navLabel><content src="page${i + 1}.xhtml"/></navPoint>"""
            }
            putZipText(
                zos,
                "OEBPS/toc.ncx",
                """<?xml version="1.0" encoding="UTF-8"?>
<ncx xmlns="http://www.daisy.org/z3986/2005/ncx/" version="2005-1">
  <head><meta name="dtb:uid" content="urn:sumitpdf:${title.hashCode()}"/></head>
  <docTitle><text>${escapeXml(title)}</text></docTitle>
  <navMap>$navPoints</navMap>
</ncx>"""
            )

            pages.forEachIndexed { idx, content ->
                val paras = content.lines().joinToString("\n") { "<p>${escapeXml(it)}</p>" }
                putZipText(
                    zos,
                    "OEBPS/page${idx + 1}.xhtml",
                    """<?xml version="1.0" encoding="UTF-8"?>
<html xmlns="http://www.w3.org/1999/xhtml">
<head><title>Page ${idx + 1}</title></head>
<body>$paras</body>
</html>"""
                )
            }
        }
    }

    private fun writeDocx(outputFile: File, title: String, pages: List<String>) {
        ZipOutputStream(outputFile.outputStream().buffered()).use { zos ->
            putZipText(
                zos,
                "[Content_Types].xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>"""
            )
            putZipText(
                zos,
                "_rels/.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>"""
            )
            val bodyXml = buildString {
                append("""<w:p><w:r><w:rPr><w:b/></w:rPr><w:t>${escapeXml(title)}</w:t></w:r></w:p>""")
                pages.forEach { p ->
                    p.lines().forEach { line ->
                        append("""<w:p><w:r><w:t xml:space="preserve">${escapeXml(line)}</w:t></w:r></w:p>""")
                    }
                }
            }
            putZipText(
                zos,
                "word/document.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:body>$bodyXml<w:sectPr/></w:body>
</w:document>"""
            )
        }
    }

    private fun writeXlsx(outputFile: File, rows: List<List<String>>) {
        ZipOutputStream(outputFile.outputStream().buffered()).use { zos ->
            putZipText(
                zos,
                "[Content_Types].xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>"""
            )
            putZipText(
                zos,
                "_rels/.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""
            )
            putZipText(
                zos,
                "xl/workbook.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets><sheet name="Extracted" sheetId="1" r:id="rId1"/></sheets>
</workbook>"""
            )
            putZipText(
                zos,
                "xl/_rels/workbook.xml.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
</Relationships>"""
            )
            val rowsXml = buildString {
                rows.forEachIndexed { rIdx, cells ->
                    append("""<row r="${rIdx + 1}">""")
                    cells.forEachIndexed { cIdx, value ->
                        val colRef = colName(cIdx) + (rIdx + 1)
                        append("""<c r="$colRef" t="inlineStr"><is><t>${escapeXml(value)}</t></is></c>""")
                    }
                    append("</row>")
                }
            }
            putZipText(
                zos,
                "xl/worksheets/sheet1.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetData>$rowsXml</sheetData>
</worksheet>"""
            )
        }
    }

    private fun colName(index: Int): String {
        var idx = index
        val sb = StringBuilder()
        while (idx >= 0) {
            sb.insert(0, ('A' + (idx % 26)))
            idx = idx / 26 - 1
        }
        return sb.toString()
    }

    private fun putZipText(zos: ZipOutputStream, entryName: String, content: String) {
        zos.putNextEntry(ZipEntry(entryName))
        zos.write(content.toByteArray(StandardCharsets.UTF_8))
        zos.closeEntry()
    }

    suspend fun exportPagesToSingleImage(
        sourceFile: File,
        outputFile: File,
        cols: Int = 1,
        format: String = "png",
        dpi: Float = 120f,
        gapPx: Int = 16
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val safeCols = cols.coerceIn(1, 8)
            val ext = if (format.equals("jpg", ignoreCase = true) || format.equals("jpeg", ignoreCase = true)) "jpg" else "png"
            outputFile.parentFile?.mkdirs()
            PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
                val count = doc.numberOfPages
                require(count > 0) { "PDF has no pages." }
                val renderer = PDFRenderer(doc)
                val rows = (count + safeCols - 1) / safeCols
                val renderedSizes = Array(count) { i ->
                    val box = doc.getPage(i).cropBox ?: doc.getPage(i).mediaBox
                    val scale = dpi.coerceIn(60f, 200f) / 72f
                    val rot = ((doc.getPage(i).rotation % 360) + 360) % 360
                    val w = if (rot == 90 || rot == 270) box.height else box.width
                    val h = if (rot == 90 || rot == 270) box.width else box.height
                    (w * scale).toInt().coerceAtLeast(1) to (h * scale).toInt().coerceAtLeast(1)
                }
                val colWidths = IntArray(safeCols)
                val rowHeights = IntArray(rows)
                for (i in 0 until count) {
                    val c = i % safeCols
                    val r = i / safeCols
                    colWidths[c] = maxOf(colWidths[c], renderedSizes[i].first)
                    rowHeights[r] = maxOf(rowHeights[r], renderedSizes[i].second)
                }
                val totalW = colWidths.sum() + gapPx * (safeCols + 1)
                val totalH = rowHeights.sum() + gapPx * (rows + 1)
                val maxDim = 16_000
                val shrink = if (totalW > maxDim || totalH > maxDim) {
                    minOf(maxDim.toFloat() / totalW, maxDim.toFloat() / totalH)
                } else {
                    1f
                }
                val canvasW = (totalW * shrink).toInt().coerceAtLeast(1)
                val canvasH = (totalH * shrink).toInt().coerceAtLeast(1)
                val canvas = BufferedImage(canvasW, canvasH, BufferedImage.TYPE_INT_RGB)
                val g = canvas.createGraphics()
                try {
                    g.color = Color.WHITE
                    g.fillRect(0, 0, canvasW, canvasH)
                    var yAcc = gapPx
                    for (r in 0 until rows) {
                        var xAcc = gapPx
                        for (c in 0 until safeCols) {
                            val idx = r * safeCols + c
                            if (idx >= count) break
                            val pageImg = renderer.renderImageWithDPI(idx, dpi.coerceIn(60f, 200f), ImageType.RGB)
                            val dx = (xAcc * shrink).toInt()
                            val dy = (yAcc * shrink).toInt()
                            val dw = (pageImg.width * shrink).toInt().coerceAtLeast(1)
                            val dh = (pageImg.height * shrink).toInt().coerceAtLeast(1)
                            g.drawImage(pageImg, dx, dy, dw, dh, null)
                            pageImg.flush()
                            xAcc += colWidths[c] + gapPx
                        }
                        yAcc += rowHeights[r] + gapPx
                    }
                } finally {
                    g.dispose()
                }
                ImageIO.write(canvas, ext, outputFile)
                canvas.flush()
                outputFile
            }
        }
    }
}

class DesktopBatchRunner(
    private val manipulator: DesktopPdfManipulator = DesktopPdfManipulator(),
    private val compression: DesktopCompressionAndCompare = DesktopCompressionAndCompare(),
    private val exporter: DesktopPdfExporter = DesktopPdfExporter()
) {
    suspend fun runBatchCompress(
        inputDir: File,
        outputDir: File,
        targetBytes: Long?
    ): BatchJobResult {
        val pdfs = listPdfs(inputDir)
        outputDir.mkdirs()
        var ok = 0
        var fail = 0
        pdfs.forEach { file ->
            val out = File(outputDir, "${file.nameWithoutExtension}_compressed.pdf")
            compression.compressPdf(file, out, targetBytes)
                .onSuccess { ok++ }
                .onFailure { fail++ }
        }
        return BatchJobResult(pdfs.size, ok, fail, "Compressed $ok/${pdfs.size} PDFs into ${outputDir.name}")
    }

    suspend fun runBatchMetadataStrip(inputDir: File, outputDir: File): BatchJobResult {
        val pdfs = listPdfs(inputDir)
        outputDir.mkdirs()
        var ok = 0
        var fail = 0
        pdfs.forEach { file ->
            val out = File(outputDir, "${file.nameWithoutExtension}_clean.pdf")
            manipulator.stripMetadata(file, out).onSuccess { ok++ }.onFailure { fail++ }
        }
        return BatchJobResult(pdfs.size, ok, fail, "Cleaned metadata on $ok/${pdfs.size} PDFs")
    }

    suspend fun runBatchWatermark(inputDir: File, outputDir: File, options: WatermarkOptions): BatchJobResult {
        val pdfs = listPdfs(inputDir)
        outputDir.mkdirs()
        var ok = 0
        var fail = 0
        pdfs.forEach { file ->
            val out = File(outputDir, "${file.nameWithoutExtension}_wm.pdf")
            manipulator.addWatermark(file, out, options).onSuccess { ok++ }.onFailure { fail++ }
        }
        return BatchJobResult(pdfs.size, ok, fail, "Watermarked $ok/${pdfs.size} PDFs")
    }

    suspend fun runBatchExport(inputDir: File, outputDir: File, format: ExportFormat): BatchJobResult {
        val pdfs = listPdfs(inputDir)
        outputDir.mkdirs()
        var ok = 0
        var fail = 0
        pdfs.forEach { file ->
            val out = File(outputDir, "${file.nameWithoutExtension}.${format.extension}")
            exporter.export(file, out, format).onSuccess { ok++ }.onFailure { fail++ }
        }
        return BatchJobResult(pdfs.size, ok, fail, "Exported $ok/${pdfs.size} PDFs to .${format.extension}")
    }

    suspend fun runBatchBates(inputDir: File, outputDir: File, prefix: String): BatchJobResult {
        val pdfs = listPdfs(inputDir)
        outputDir.mkdirs()
        var ok = 0
        var fail = 0
        var runningStart = 1
        pdfs.forEach { file ->
            val out = File(outputDir, "${file.nameWithoutExtension}_bates.pdf")
            val pageCount = runCatching { PDDocument.load(file).use { it.numberOfPages } }.getOrDefault(1)
            manipulator.addBatesNumbers(file, out, BatesNumberOptions(prefix = prefix, startNumber = runningStart))
                .onSuccess {
                    ok++
                    runningStart += pageCount
                }
                .onFailure { fail++ }
        }
        return BatchJobResult(pdfs.size, ok, fail, "Applied continuous Bates # to $ok/${pdfs.size} PDFs")
    }

    suspend fun runBatchProtect(inputDir: File, outputDir: File, password: String): BatchJobResult {
        val pdfs = listPdfs(inputDir)
        outputDir.mkdirs()
        var ok = 0
        var fail = 0
        pdfs.forEach { file ->
            val out = File(outputDir, "${file.nameWithoutExtension}_locked.pdf")
            manipulator.protectPdf(file, out, password, password, PdfPermissionOptions())
                .onSuccess { ok++ }
                .onFailure { fail++ }
        }
        return BatchJobResult(pdfs.size, ok, fail, "Encrypted $ok/${pdfs.size} PDFs (AES-256)")
    }

    suspend fun runBatchUnlock(inputDir: File, outputDir: File, password: String): BatchJobResult {
        val pdfs = listPdfs(inputDir)
        outputDir.mkdirs()
        var ok = 0
        var fail = 0
        pdfs.forEach { file ->
            val out = File(outputDir, "${file.nameWithoutExtension}_unlocked.pdf")
            manipulator.unlockPdf(file, out, password)
                .onSuccess { ok++ }
                .onFailure { fail++ }
        }
        return BatchJobResult(pdfs.size, ok, fail, "Unlocked $ok/${pdfs.size} PDFs (Skipped $fail)")
    }

    suspend fun runBatchOcr(
        inputDir: File,
        outputDir: File,
        ocrEngine: DesktopOcrEngine,
        langCode: String = "eng"
    ): BatchJobResult {
        val pdfs = listPdfs(inputDir)
        outputDir.mkdirs()
        var ok = 0
        var fail = 0
        pdfs.forEach { file ->
            val out = File(outputDir, "${file.nameWithoutExtension}_ocr.pdf")
            ocrEngine.makePdfSearchableOcr(file, out, langCode).onSuccess { ok++ }.onFailure { fail++ }
        }
        return BatchJobResult(pdfs.size, ok, fail, "OCR completed on $ok/${pdfs.size} PDFs ($langCode)")
    }

    private fun listPdfs(dir: File): List<File> =
        dir.listFiles()?.filter { it.isFile && it.extension.equals("pdf", ignoreCase = true) }.orEmpty()
}
