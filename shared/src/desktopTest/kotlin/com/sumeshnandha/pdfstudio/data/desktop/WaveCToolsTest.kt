package com.sumeshnandha.pdfstudio.data.desktop

import com.sumeshnandha.pdfstudio.domain.model.MacroChain
import com.sumeshnandha.pdfstudio.domain.model.MacroStepType
import com.sumeshnandha.pdfstudio.domain.model.PlatformRect
import kotlinx.coroutines.runBlocking
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.font.PDType1Font
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationText
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.math.BigInteger
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.util.Date

class WaveCToolsTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val waveC = DesktopWaveCEngine()

    private fun createSamplePdf(name: String, pageCount: Int = 2): File {
        val file = File(tempFolder.root, name)
        PDDocument().use { doc ->
            repeat(pageCount) { idx ->
                val page = PDPage()
                doc.addPage(page)
                PDPageContentStream(doc, page).use { cs ->
                    cs.beginText()
                    cs.setFont(PDType1Font.HELVETICA, 12f)
                    cs.newLineAtOffset(72f, 700f)
                    cs.showText("Wave C Page ${idx + 1}")
                    cs.endText()
                }
                if (idx == 0) {
                    page.annotations.add(PDAnnotationText().apply {
                        contents = "Check section 2"
                    })
                }
            }
            doc.save(file)
        }
        return file
    }

    @Test
    fun x509Pkcs12DigitalSignatureSignsPdf() = runBlocking {
        val keyGen = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }
        val pair = keyGen.generateKeyPair()
        val now = System.currentTimeMillis()
        val certBuilder = JcaX509v3CertificateBuilder(
            X500Name("CN=SumitPDF Test"),
            BigInteger.valueOf(now),
            Date(now - 60_000),
            Date(now + 86_400_000L),
            X500Name("CN=SumitPDF Test"),
            pair.public
        )
        val signer = JcaContentSignerBuilder("SHA256withRSA").build(pair.private)
        val cert = JcaX509CertificateConverter().getCertificate(certBuilder.build(signer))

        val p12File = File(tempFolder.root, "test_cert.p12")
        val ks = KeyStore.getInstance("PKCS12").apply {
            load(null, null)
            setKeyEntry("alias", pair.private, "pass123".toCharArray(), arrayOf(cert))
        }
        p12File.outputStream().use { ks.store(it, "pass123".toCharArray()) }

        val src = createSamplePdf("unsigned.pdf", pageCount = 1)
        val signed = File(tempFolder.root, "signed.pdf")
        waveC.signPdfWithPkcs12(src, signed, p12File, "pass123").getOrThrow()

        PDDocument.load(signed).use { doc ->
            assertEquals(1, doc.signatureDictionaries.size)
            assertEquals("Adobe.PPKLite", doc.signatureDictionaries.first().filter)
        }
    }

    @Test
    fun splitBySizeBackgroundFormsCommentsAndMacroChainWork() = runBlocking {
        val src = createSamplePdf("wavec.pdf", pageCount = 2)

        // Split by size
        val splitDir = File(tempFolder.root, "size_split")
        val parts = waveC.splitByMaxSizeBytes(src, splitDir, 64_000L).getOrThrow()
        assertTrue(parts >= 1)

        // Background color
        val bgOut = File(tempFolder.root, "bg.pdf")
        waveC.applyPageBackgroundColor(src, bgOut, 0xFFFBF8F1).getOrThrow()
        assertTrue(bgOut.exists())

        // Checkbox + Dropdown + Export CSV
        val chkOut = File(tempFolder.root, "chk.pdf")
        waveC.addCheckboxFormField(src, chkOut, 0, "accept_terms", PlatformRect(0.1f, 0.2f, 0.14f, 0.24f)).getOrThrow()
        val ddOut = File(tempFolder.root, "dd.pdf")
        waveC.addDropdownFormField(chkOut, ddOut, 0, "status", listOf("Open", "Closed"), PlatformRect(0.2f, 0.2f, 0.4f, 0.25f)).getOrThrow()
        val formCsv = File(tempFolder.root, "form.csv")
        val fCount = waveC.exportFormDataCsv(ddOut, formCsv).getOrThrow()
        assertEquals(2, fCount)
        assertTrue(formCsv.readText().contains("accept_terms"))

        // Comments list + Export CSV
        val comments = waveC.listComments(src).getOrThrow()
        assertEquals(1, comments.size)
        val commentsCsv = File(tempFolder.root, "comments.csv")
        assertEquals(1, waveC.exportCommentsCsv(src, commentsCsv).getOrThrow())
        assertTrue(commentsCsv.readText().contains("Check section 2"))

        // Macro Chain
        val macroOut = File(tempFolder.root, "macro.pdf")
        val chain = MacroChain(
            name = "Clean & Brand",
            steps = listOf(MacroStepType.SANITIZE, MacroStepType.WATERMARK, MacroStepType.BATES_NUMBER, MacroStepType.COMPRESS_1MB)
        )
        val msg = waveC.runMacroChain(src, macroOut, chain).getOrThrow()
        assertTrue(msg.contains("4 steps"))
        assertTrue(macroOut.exists())
    }
}
