package com.sumeshnandha.pdfstudio.data.desktop

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.pdmodel.font.PDType1Font
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory
import java.awt.Color
import java.awt.Toolkit
import java.awt.datatransfer.DataFlavor
import java.awt.image.BufferedImage
import java.io.File
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory

class DesktopDocToPdfConverter(
    private val manipulator: DesktopPdfManipulator = DesktopPdfManipulator()
) {
    fun isEncryptedOrDrmProtected(sourceFile: File): Boolean {
        if (!sourceFile.exists() || !sourceFile.isFile) return false
        val ext = sourceFile.extension.lowercase()
        if (ext in setOf("docx", "xlsx", "pptx")) {
            val header = ByteArray(8)
            val read = runCatching {
                sourceFile.inputStream().use { it.read(header) }
            }.getOrDefault(0)
            // Encrypted OOXML files are wrapped in an OLE2 Compound Document (D0 CF 11 E0 A1 B1 1A E1)
            val ole2Magic = byteArrayOf(0xD0.toByte(), 0xCF.toByte(), 0x11, 0xE0.toByte(), 0xA1.toByte(), 0xB1.toByte(), 0x1A, 0xE1.toByte())
            if (read == 8 && header.contentEquals(ole2Magic)) return true
            val hasEncryptedEntry = runCatching {
                ZipFile(sourceFile).use { zip ->
                    zip.getEntry("EncryptedPackage") != null || zip.getEntry("EncryptionInfo") != null
                }
            }.getOrDefault(false)
            if (hasEncryptedEntry) return true
        }
        return false
    }

    suspend fun convertFileToPdf(
        sourceFile: File,
        outputPdf: File,
        landscapeOverride: Boolean? = null
    ): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(sourceFile.exists() && sourceFile.isFile) { "File not found: ${sourceFile.name}" }
                if (isEncryptedOrDrmProtected(sourceFile)) {
                    error("This file is encrypted or DRM-protected. Remove protection in its original app before converting.")
                }
                val ext = sourceFile.extension.lowercase()
                val title = sourceFile.nameWithoutExtension
                val bodyText = when (ext) {
                    "txt", "md" -> sourceFile.readText()
                    "csv" -> sourceFile.readLines().joinToString("\n") { line ->
                        line.split(',').joinToString("  |  ") { it.trim().removeSurrounding("\"") }
                    }
                    "html", "htm" -> stripHtmlTags(sourceFile.readText())
                    "docx" -> extractDocxText(sourceFile)
                    "xlsx" -> extractXlsxText(sourceFile)
                    "pptx" -> extractPptxText(sourceFile)
                    else -> error("Unsupported format '.$ext'. Supported: docx, xlsx, pptx, html, csv, md, txt.")
                }
                val isLandscape = landscapeOverride ?: (ext in setOf("xlsx", "csv", "pptx"))
                writePaginatedTextPdf(outputPdf, title, bodyText, landscape = isLandscape)
            }
        }

    suspend fun convertClipboardToPdf(outputPdf: File): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val clipboard = Toolkit.getDefaultToolkit().systemClipboard
                val contents = clipboard.getContents(null) ?: error("Clipboard is empty.")
                when {
                    contents.isDataFlavorSupported(DataFlavor.imageFlavor) -> {
                        val awtImg = contents.getTransferData(DataFlavor.imageFlavor) as java.awt.Image
                        val bi = BufferedImage(awtImg.getWidth(null), awtImg.getHeight(null), BufferedImage.TYPE_INT_RGB).apply {
                            val g = createGraphics()
                            g.color = Color.WHITE
                            g.fillRect(0, 0, width, height)
                            g.drawImage(awtImg, 0, 0, null)
                            g.dispose()
                        }
                        outputPdf.parentFile?.mkdirs()
                        PDDocument().use { doc ->
                            val rect = PDRectangle(bi.width.toFloat(), bi.height.toFloat())
                            val page = PDPage(rect)
                            doc.addPage(page)
                            val xObj = LosslessFactory.createFromImage(doc, bi)
                            PDPageContentStream(doc, page).use { cs ->
                                cs.drawImage(xObj, 0f, 0f, rect.width, rect.height)
                            }
                            doc.save(outputPdf)
                        }
                        "Created PDF from clipboard image -> ${outputPdf.name}"
                    }
                    contents.isDataFlavorSupported(DataFlavor.stringFlavor) -> {
                        val text = contents.getTransferData(DataFlavor.stringFlavor) as String
                        require(text.isNotBlank()) { "Clipboard text is blank." }
                        val pages = writePaginatedTextPdf(outputPdf, "Clipboard Capture", text, landscape = false)
                        "Created $pages-page PDF from clipboard text -> ${outputPdf.name}"
                    }
                    else -> error("Clipboard does not contain text or an image.")
                }
            }
        }

    private fun writePaginatedTextPdf(
        outputPdf: File,
        title: String,
        body: String,
        landscape: Boolean
    ): Int {
        outputPdf.parentFile?.mkdirs()
        val rect = if (landscape) PDRectangle(PDRectangle.A4.height, PDRectangle.A4.width) else PDRectangle.A4
        val margin = 46f
        val maxChars = if (landscape) 118 else 84
        val lines = mutableListOf<String>()
        if (title.isNotBlank()) {
            lines += "# $title"
            lines += ""
        }
        body.lines().forEach { raw ->
            if (raw.isBlank()) {
                lines += ""
            } else {
                var rem = raw
                while (rem.length > maxChars) {
                    val split = rem.lastIndexOf(' ', maxChars).takeIf { it > 16 } ?: maxChars
                    lines += rem.substring(0, split)
                    rem = rem.substring(split).trimStart()
                }
                if (rem.isNotEmpty()) lines += rem
            }
        }

        PDDocument().use { doc ->
            var page = PDPage(rect)
            doc.addPage(page)
            var cs = PDPageContentStream(doc, page)
            var y = rect.height - margin
            var pages = 1

            for (line in lines) {
                if (y < margin + 16f) {
                    cs.close()
                    page = PDPage(rect)
                    doc.addPage(page)
                    cs = PDPageContentStream(doc, page)
                    y = rect.height - margin
                    pages++
                }
                val isHeading = line.startsWith("# ")
                val font = if (isHeading) PDType1Font.HELVETICA_BOLD else PDType1Font.HELVETICA
                val size = if (isHeading) 15f else 10.5f
                val safe = manipulator.encodeSafeForType1(if (isHeading) line.removePrefix("# ") else line)
                cs.beginText()
                cs.setFont(font, size)
                cs.setNonStrokingColor(Color(24, 22, 20))
                cs.newLineAtOffset(margin, y)
                cs.showText(safe)
                cs.endText()
                y -= if (isHeading) 22f else 15f
            }
            cs.close()
            doc.save(outputPdf)
            return pages
        }
    }

    private fun stripHtmlTags(html: String): String = html
        .replace(Regex("<script[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), "")
        .replace(Regex("<style[\\s\\S]*?</style>", RegexOption.IGNORE_CASE), "")
        .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
        .replace(Regex("</(p|div|h[1-6]|li|tr)>", RegexOption.IGNORE_CASE), "\n")
        .replace(Regex("<[^>]+>"), " ")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&nbsp;", " ")
        .lines()
        .joinToString("\n") { it.trim().replace(Regex("\\s{2,}"), " ") }

    private fun extractDocxText(file: File): String = ZipFile(file).use { zip ->
        val entry = zip.getEntry("word/document.xml") ?: error("Invalid .docx: missing word/document.xml")
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(zip.getInputStream(entry))
        val paras = doc.getElementsByTagName("w:p")
        buildString {
            for (i in 0 until paras.length) {
                val text = paras.item(i).textContent?.trim().orEmpty()
                if (text.isNotEmpty()) appendLine(text)
            }
        }
    }

    private fun extractXlsxText(file: File): String = ZipFile(file).use { zip ->
        val sharedStrings = mutableListOf<String>()
        zip.getEntry("xl/sharedStrings.xml")?.let { ssEntry ->
            val ssDoc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(zip.getInputStream(ssEntry))
            val siNodes = ssDoc.getElementsByTagName("si")
            for (i in 0 until siNodes.length) {
                sharedStrings += siNodes.item(i).textContent.orEmpty()
            }
        }
        val sheetEntry = zip.getEntry("xl/worksheets/sheet1.xml") ?: error("Invalid .xlsx: missing sheet1.xml")
        val sheetDoc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(zip.getInputStream(sheetEntry))
        val rows = sheetDoc.getElementsByTagName("row")
        buildString {
            for (r in 0 until rows.length) {
                val rowEl = rows.item(r) as org.w3c.dom.Element
                val cells = rowEl.getElementsByTagName("c")
                val rowVals = mutableListOf<String>()
                for (c in 0 until cells.length) {
                    val cellEl = cells.item(c) as org.w3c.dom.Element
                    val type = cellEl.getAttribute("t")
                    val vNode = cellEl.getElementsByTagName("v").item(0)
                    val raw = vNode?.textContent ?: cellEl.textContent.orEmpty()
                    val resolved = if (type == "s") {
                        sharedStrings.getOrNull(raw.toIntOrNull() ?: -1) ?: raw
                    } else raw
                    rowVals += resolved.trim()
                }
                if (rowVals.any { it.isNotEmpty() }) appendLine(rowVals.joinToString("  |  "))
            }
        }
    }

    private fun extractPptxText(file: File): String = ZipFile(file).use { zip ->
        val slides = zip.entries().asSequence()
            .filter { it.name.startsWith("ppt/slides/slide") && it.name.endsWith(".xml") }
            .sortedBy { it.name }
            .toList()
        buildString {
            slides.forEachIndexed { idx, entry ->
                appendLine("# Slide ${idx + 1}")
                val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(zip.getInputStream(entry))
                val paras = doc.getElementsByTagName("a:p")
                for (i in 0 until paras.length) {
                    val text = paras.item(i).textContent?.trim().orEmpty()
                    if (text.isNotEmpty()) appendLine(text)
                }
                appendLine()
            }
        }
    }
}
