package com.sumeshnandha.pdfstudio.data.desktop

import com.sumeshnandha.pdfstudio.domain.model.BatesNumberOptions
import com.sumeshnandha.pdfstudio.domain.model.MacroChain
import com.sumeshnandha.pdfstudio.domain.model.MacroStepType
import com.sumeshnandha.pdfstudio.domain.model.PdfCommentSummaryItem
import com.sumeshnandha.pdfstudio.domain.model.PdfPermissionOptions
import com.sumeshnandha.pdfstudio.domain.model.PlatformRect
import com.sumeshnandha.pdfstudio.domain.model.WatermarkOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.pdfbox.cos.COSArray
import org.apache.pdfbox.cos.COSDictionary
import org.apache.pdfbox.cos.COSName
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.PDSignature
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.SignatureInterface
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm
import org.apache.pdfbox.pdmodel.interactive.form.PDCheckBox
import org.apache.pdfbox.pdmodel.interactive.form.PDComboBox
import org.bouncycastle.cert.jcajce.JcaCertStore
import org.bouncycastle.cms.CMSProcessableByteArray
import org.bouncycastle.cms.CMSSignedDataGenerator
import org.bouncycastle.cms.jcajce.JcaSignerInfoGeneratorBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import org.bouncycastle.operator.jcajce.JcaDigestCalculatorProviderBuilder
import java.awt.Color
import java.io.File
import java.io.InputStream
import java.security.KeyStore
import java.security.PrivateKey
import java.security.cert.X509Certificate
import java.util.Calendar

class DesktopWaveCEngine(
    private val manipulator: DesktopPdfManipulator = DesktopPdfManipulator(),
    private val compression: DesktopCompressionAndCompare = DesktopCompressionAndCompare()
) {
    suspend fun signPdfWithPkcs12(
        sourceFile: File,
        outputFile: File,
        pfxFile: File,
        password: String,
        reason: String = "Digitally signed in SumitPDF",
        location: String = "Windows Desktop"
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(pfxFile.exists()) { "Certificate file not found." }
            outputFile.parentFile?.mkdirs()

            val ks = KeyStore.getInstance("PKCS12")
            pfxFile.inputStream().use { ks.load(it, password.toCharArray()) }
            val alias = ks.aliases().asSequence().firstOrNull { ks.isKeyEntry(it) }
                ?: error("No private key entry found in certificate.")
            val privateKey = ks.getKey(alias, password.toCharArray()) as PrivateKey
            val certChain = ks.getCertificateChain(alias).map { it as X509Certificate }
            val signingCert = certChain.first()

            val sigAlg = when {
                privateKey.algorithm.equals("EC", ignoreCase = true) -> "SHA256withECDSA"
                else -> "SHA256withRSA"
            }

            val sigInterface = SignatureInterface { content: InputStream ->
                val dataBytes = content.readBytes()
                val gen = CMSSignedDataGenerator()
                val contentSigner = JcaContentSignerBuilder(sigAlg).build(privateKey)
                gen.addSignerInfoGenerator(
                    JcaSignerInfoGeneratorBuilder(JcaDigestCalculatorProviderBuilder().build())
                        .build(contentSigner, signingCert)
                )
                gen.addCertificates(JcaCertStore(certChain))
                val signedData = gen.generate(CMSProcessableByteArray(dataBytes), false)
                signedData.encoded
            }

            PDDocument.load(sourceFile).use { doc ->
                val sig = PDSignature().apply {
                    setFilter(PDSignature.FILTER_ADOBE_PPKLITE)
                    setSubFilter(PDSignature.SUBFILTER_ADBE_PKCS7_DETACHED)
                    name = signingCert.subjectX500Principal.name
                    this.location = location
                    this.reason = reason
                    signDate = Calendar.getInstance()
                }
                doc.addSignature(sig, sigInterface)
                outputFile.outputStream().use { out ->
                    doc.saveIncremental(out)
                }
            }
        }
    }

    suspend fun splitByMaxSizeBytes(
        sourceFile: File,
        outputDir: File,
        maxBytes: Long
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            require(maxBytes >= 32_768L) { "Max split size must be at least 32 KB." }
            outputDir.mkdirs()
            val base = sourceFile.nameWithoutExtension
            var partIndex = 0
            PDDocument.load(sourceFile).use { src ->
                var currentPages = mutableListOf<Int>()
                for (i in 0 until src.numberOfPages) {
                    val candidate = currentPages + i
                    val tmp = File.createTempFile("split_probe_", ".pdf")
                    try {
                        PDDocument().use { probe ->
                            candidate.forEach { p -> probe.importPage(src.getPage(p)) }
                            probe.save(tmp)
                        }
                        if (tmp.length() > maxBytes && currentPages.isNotEmpty()) {
                            partIndex++
                            PDDocument().use { outDoc ->
                                currentPages.forEach { p -> outDoc.importPage(src.getPage(p)) }
                                outDoc.save(File(outputDir, "${base}_size_part_$partIndex.pdf"))
                            }
                            currentPages = mutableListOf(i)
                        } else {
                            currentPages.add(i)
                        }
                    } finally {
                        tmp.delete()
                    }
                }
                if (currentPages.isNotEmpty()) {
                    partIndex++
                    PDDocument().use { outDoc ->
                        currentPages.forEach { p -> outDoc.importPage(src.getPage(p)) }
                        outDoc.save(File(outputDir, "${base}_size_part_$partIndex.pdf"))
                    }
                }
            }
            partIndex
        }
    }

    suspend fun applyPageBackgroundColor(
        sourceFile: File,
        outputFile: File,
        colorArgb: Long
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            outputFile.parentFile?.mkdirs()
            val color = Color((colorArgb and 0xFFFFFF).toInt())
            PDDocument.load(sourceFile).use { doc ->
                for (page in doc.pages) {
                    val box = page.cropBox ?: page.mediaBox
                    PDPageContentStream(doc, page, PDPageContentStream.AppendMode.PREPEND, true, true).use { cs ->
                        cs.setNonStrokingColor(color)
                        cs.addRect(box.lowerLeftX, box.lowerLeftY, box.width, box.height)
                        cs.fill()
                    }
                }
                doc.save(outputFile)
            }
        }
    }

    suspend fun addCheckboxFormField(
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
                val checkBox = PDCheckBox(form).apply { partialName = fieldName }
                val box = page.cropBox ?: page.mediaBox
                val widget = checkBox.widgets.first()
                widget.rectangle = PDRectangle(
                    box.lowerLeftX + box.width * normalizedRect.left,
                    box.lowerLeftY + box.height * (1f - normalizedRect.bottom),
                    16f,
                    16f
                )
                widget.page = page
                page.annotations.add(widget)
                form.fields.add(checkBox)
                doc.save(outputFile)
            }
        }
    }

    suspend fun addDropdownFormField(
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
                val combo = PDComboBox(form).apply {
                    partialName = fieldName
                    setOptions(options)
                    defaultAppearance = "/Helv 11 Tf 0 g"
                }
                val box = page.cropBox ?: page.mediaBox
                val widget = combo.widgets.first()
                widget.rectangle = PDRectangle(
                    box.lowerLeftX + box.width * normalizedRect.left,
                    box.lowerLeftY + box.height * (1f - normalizedRect.bottom),
                    (box.width * normalizedRect.width).coerceAtLeast(80f),
                    22f
                )
                widget.page = page
                page.annotations.add(widget)
                form.fields.add(combo)
                doc.save(outputFile)
            }
        }
    }

    suspend fun exportFormDataCsv(sourceFile: File, outputCsv: File): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val fields = manipulator.inspectAcroFormFields(sourceFile).getOrThrow()
                outputCsv.parentFile?.mkdirs()
                val sb = StringBuilder("FieldName,Type,Value\r\n")
                fields.forEach { f ->
                    val n = "\"${f.name.replace("\"", "\"\"")}\""
                    val v = "\"${f.value.replace("\"", "\"\"")}\""
                    sb.append("$n,${f.type.name},$v\r\n")
                }
                outputCsv.writeText(sb.toString())
                fields.size
            }
        }

    suspend fun listComments(sourceFile: File): Result<List<PdfCommentSummaryItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val items = mutableListOf<PdfCommentSummaryItem>()
                PDDocument.load(sourceFile).use { doc ->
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
                }
                items
            }
        }

    suspend fun exportCommentsCsv(sourceFile: File, outputCsv: File): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val comments = listComments(sourceFile).getOrThrow()
                outputCsv.parentFile?.mkdirs()
                val sb = StringBuilder("Page,Type,Author,Contents\r\n")
                comments.forEach { c ->
                    val a = "\"${c.author.replace("\"", "\"\"")}\""
                    val t = "\"${c.contents.replace("\"", "\"\"")}\""
                    sb.append("${c.pageIndex + 1},${c.type},$a,$t\r\n")
                }
                outputCsv.writeText(sb.toString())
                comments.size
            }
        }

    suspend fun runMacroChain(sourceFile: File, outputFile: File, chain: MacroChain): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(chain.steps.isNotEmpty()) { "Macro chain has no steps." }
                outputFile.parentFile?.mkdirs()
                var current = sourceFile
                val temps = mutableListOf<File>()
                try {
                    chain.steps.forEachIndexed { idx, step ->
                        val next = if (idx == chain.steps.lastIndex) {
                            outputFile
                        } else {
                            File.createTempFile("macro_step_${idx}_", ".pdf").also { temps += it }
                        }
                        when (step) {
                            MacroStepType.SANITIZE -> manipulator.sanitizeDocument(current, next).getOrThrow()
                            MacroStepType.STRIP_METADATA -> manipulator.stripMetadata(current, next).getOrThrow()
                            MacroStepType.WATERMARK -> manipulator.addWatermark(current, next, WatermarkOptions(chain.watermarkText)).getOrThrow()
                            MacroStepType.BATES_NUMBER -> manipulator.addBatesNumbers(current, next, BatesNumberOptions(prefix = chain.batesPrefix)).getOrThrow()
                            MacroStepType.COMPRESS_1MB -> compression.compressPdf(current, next, 1024L * 1024L).getOrThrow()
                            MacroStepType.PDF_A -> manipulator.pdfToPdfA(current, next).getOrThrow()
                            MacroStepType.PROTECT_AES256 -> {
                                require(chain.password.isNotBlank()) { "Enter a password to protect files" }
                                manipulator.protectPdf(current, next, chain.password, chain.password, PdfPermissionOptions()).getOrThrow()
                            }
                        }
                        current = next
                    }
                    "Executed '${chain.name}' (${chain.steps.size} steps) -> ${outputFile.name}"
                } finally {
                    temps.forEach { it.delete() }
                }
            }
        }
}
