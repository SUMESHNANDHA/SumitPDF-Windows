package com.sumeshnandha.pdfstudio.data.desktop

import com.sumeshnandha.pdfstudio.domain.model.PdfAValidationReport
import com.sumeshnandha.pdfstudio.domain.model.PlatformRect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.pdfbox.io.MemoryUsageSetting
import org.apache.pdfbox.multipdf.LayerUtility
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.util.Matrix
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationWidget
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm
import org.apache.pdfbox.pdmodel.interactive.form.PDListBox
import org.apache.pdfbox.pdmodel.interactive.form.PDRadioButton
import org.apache.pdfbox.pdmodel.interactive.form.PDSignatureField
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class DesktopHighDemandEngine(
    private val manipulator: DesktopPdfManipulator = DesktopPdfManipulator()
) {
    suspend fun addRadioGroupField(
        sourceFile: File,
        outputFile: File,
        pageIndex: Int,
        fieldName: String,
        options: List<String>,
        normalizedStart: PlatformRect
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(options.size >= 2) { "Radio group requires at least 2 options." }
            outputFile.parentFile?.mkdirs()
            PDDocument.load(sourceFile).use { doc ->
                val page = doc.getPage(pageIndex)
                val catalog = doc.documentCatalog
                val form = catalog.acroForm ?: PDAcroForm(doc).also { catalog.acroForm = it }
                val radio = PDRadioButton(form).apply {
                    partialName = fieldName
                    exportValues = options
                }
                val box = page.cropBox ?: page.mediaBox
                val widgets = options.mapIndexed { idx, _ ->
                    PDAnnotationWidget().apply {
                        rectangle = PDRectangle(
                            box.lowerLeftX + box.width * normalizedStart.left,
                            box.lowerLeftY + box.height * (1f - normalizedStart.bottom) - idx * 22f,
                            16f,
                            16f
                        )
                        this.page = page
                        page.annotations.add(this)
                    }
                }
                radio.widgets = widgets
                form.fields.add(radio)
                doc.save(outputFile)
            }
        }
    }

    suspend fun addListBoxField(
        sourceFile: File,
        outputFile: File,
        pageIndex: Int,
        fieldName: String,
        options: List<String>,
        normalizedRect: PlatformRect
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            PDDocument.load(sourceFile).use { doc ->
                val page = doc.getPage(pageIndex)
                val catalog = doc.documentCatalog
                val form = catalog.acroForm ?: PDAcroForm(doc).also { catalog.acroForm = it }
                val listBox = PDListBox(form).apply {
                    partialName = fieldName
                    setOptions(options)
                    defaultAppearance = "/Helv 11 Tf 0 g"
                }
                val box = page.cropBox ?: page.mediaBox
                val widget = listBox.widgets.first()
                widget.rectangle = PDRectangle(
                    box.lowerLeftX + box.width * normalizedRect.left,
                    box.lowerLeftY + box.height * (1f - normalizedRect.bottom),
                    (box.width * normalizedRect.width).coerceAtLeast(90f),
                    (box.height * normalizedRect.height).coerceAtLeast(56f)
                )
                widget.page = page
                page.annotations.add(widget)
                form.fields.add(listBox)
                doc.save(outputFile)
            }
        }
    }

    suspend fun addSignatureFormField(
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
                val sigField = PDSignatureField(form).apply { partialName = fieldName }
                val box = page.cropBox ?: page.mediaBox
                val widget = sigField.widgets.first()
                widget.rectangle = PDRectangle(
                    box.lowerLeftX + box.width * normalizedRect.left,
                    box.lowerLeftY + box.height * (1f - normalizedRect.bottom),
                    (box.width * normalizedRect.width).coerceAtLeast(120f),
                    (box.height * normalizedRect.height).coerceAtLeast(36f)
                )
                widget.page = page
                page.annotations.add(widget)
                form.fields.add(sigField)
                doc.save(outputFile)
            }
        }
    }

    suspend fun exportFormDataXfdf(sourceFile: File, outputXfdf: File): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val fields = manipulator.inspectAcroFormFields(sourceFile).getOrThrow()
                outputXfdf.parentFile?.mkdirs()
                fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
                val xml = buildString {
                    appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
                    appendLine("""<xfdf xmlns="http://ns.adobe.com/xfdf/" xml:space="preserve">""")
                    appendLine("""  <f href="${esc(sourceFile.name)}"/>""")
                    appendLine("  <fields>")
                    fields.forEach { f ->
                        appendLine("""    <field name="${esc(f.name)}"><value>${esc(f.value)}</value></field>""")
                    }
                    appendLine("  </fields>")
                    appendLine("</xfdf>")
                }
                outputXfdf.writeText(xml)
                fields.size
            }
        }

    suspend fun importFormDataXfdf(
        sourceFile: File,
        xfdfFile: File,
        outputFile: File
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xfdfFile)
            val fieldNodes = doc.getElementsByTagName("field")
            val values = mutableMapOf<String, String>()
            for (i in 0 until fieldNodes.length) {
                val el = fieldNodes.item(i) as org.w3c.dom.Element
                val name = el.getAttribute("name")
                val valText = el.getElementsByTagName("value").item(0)?.textContent.orEmpty()
                if (name.isNotBlank()) values[name] = valText
            }
            manipulator.saveAcroFormValues(sourceFile, outputFile, values).getOrThrow()
            values.size
        }
    }

    suspend fun optimizePurgeUnusedObjects(sourceFile: File, outputFile: File): Result<Long> =
        withContext(Dispatchers.IO) {
            runCatching {
                outputFile.parentFile?.mkdirs()
                val before = sourceFile.length()
                PDDocument.load(sourceFile).use { src ->
                    PDDocument().use { dst ->
                        for (i in 0 until src.numberOfPages) {
                            dst.importPage(src.getPage(i))
                        }
                        dst.documentInformation = src.documentInformation
                        dst.save(outputFile)
                    }
                }
                (before - outputFile.length()).coerceAtLeast(0L)
            }
        }

    suspend fun validatePdfA1b(sourceFile: File): Result<PdfAValidationReport> =
        withContext(Dispatchers.IO) {
            runCatching {
                val passed = mutableListOf<String>()
                val issues = mutableListOf<String>()
                PDDocument.load(sourceFile).use { doc ->
                    if (!doc.isEncrypted) passed += "Unencrypted (PDF/A requirement)" else issues += "Document is encrypted (disallowed in PDF/A)"
                    val intents = doc.documentCatalog.outputIntents
                    if (intents.isNotEmpty()) passed += "OutputIntent present (${intents.first().info ?: "ICC"})" else issues += "Missing sRGB/CMYK OutputIntent ICC profile"
                    if (doc.documentCatalog.openAction == null) passed += "No JavaScript/OpenAction" else issues += "OpenAction present"
                    var allFontsEmbedded = true
                    for (page in doc.pages) {
                        val res = page.resources ?: continue
                        for (fn in res.fontNames) {
                            val font = runCatching { res.getFont(fn) }.getOrNull() ?: continue
                            if (!font.isEmbedded) allFontsEmbedded = false
                        }
                    }
                    if (allFontsEmbedded) passed += "All fonts embedded" else issues += "Non-embedded standard/system fonts detected"
                }
                PdfAValidationReport(isCompliant = issues.isEmpty(), checksPassed = passed, issues = issues)
            }
        }

    suspend fun insertExternalPdfPages(
        baseFile: File,
        insertFile: File,
        insertAtZeroBasedIndex: Int,
        outputFile: File
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            PDDocument.load(baseFile).use { baseDoc ->
                PDDocument.load(insertFile).use { extDoc ->
                    PDDocument().use { dst ->
                        val insertPos = insertAtZeroBasedIndex.coerceIn(0, baseDoc.numberOfPages)
                        for (i in 0 until insertPos) {
                            dst.importPage(baseDoc.getPage(i))
                        }
                        for (j in 0 until extDoc.numberOfPages) {
                            dst.importPage(extDoc.getPage(j))
                        }
                        for (i in insertPos until baseDoc.numberOfPages) {
                            dst.importPage(baseDoc.getPage(i))
                        }
                        dst.save(outputFile)
                        dst.numberOfPages
                    }
                }
            }
        }
    }

    suspend fun createNUpPdf(
        sourceFile: File,
        outputFile: File,
        cols: Int,
        rows: Int,
        landscape: Boolean = cols > rows,
        marginPt: Float = 16f
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val safeCols = cols.coerceIn(1, 6)
            val safeRows = rows.coerceIn(1, 6)
            val perSheet = safeCols * safeRows
            outputFile.parentFile?.mkdirs()
            val sheetRect = if (landscape) {
                PDRectangle(PDRectangle.A4.height, PDRectangle.A4.width)
            } else {
                PDRectangle.A4
            }
            PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { src ->
                PDDocument(MemoryUsageSetting.setupTempFileOnly()).use { dst ->
                    val layerUtil = LayerUtility(dst)
                    val gap = 8f
                    val cellW = (sheetRect.width - marginPt * 2f - gap * (safeCols - 1)) / safeCols
                    val cellH = (sheetRect.height - marginPt * 2f - gap * (safeRows - 1)) / safeRows
                    val total = src.numberOfPages
                    var sheetIdx = 0
                    while (sheetIdx < total) {
                        val outPage = PDPage(sheetRect)
                        dst.addPage(outPage)
                        PDPageContentStream(dst, outPage).use { cs ->
                            for (slot in 0 until perSheet) {
                                val pageIdx = sheetIdx + slot
                                if (pageIdx >= total) break
                                val form = layerUtil.importPageAsForm(src, pageIdx)
                                val srcBox = form.bBox
                                val scale = minOf(
                                    cellW / srcBox.width.coerceAtLeast(1f),
                                    cellH / srcBox.height.coerceAtLeast(1f)
                                )
                                val col = slot % safeCols
                                val row = slot / safeCols
                                val x = marginPt + col * (cellW + gap) + (cellW - srcBox.width * scale) / 2f
                                val y = sheetRect.height - marginPt - (row + 1) * cellH - row * gap + (cellH - srcBox.height * scale) / 2f
                                cs.saveGraphicsState()
                                cs.transform(Matrix.getTranslateInstance(x - srcBox.lowerLeftX * scale, y - srcBox.lowerLeftY * scale))
                                cs.transform(Matrix.getScaleInstance(scale, scale))
                                cs.drawForm(form)
                                cs.restoreGraphicsState()
                            }
                        }
                        sheetIdx += perSheet
                    }
                    dst.save(outputFile)
                    dst.numberOfPages
                }
            }
        }
    }
}
