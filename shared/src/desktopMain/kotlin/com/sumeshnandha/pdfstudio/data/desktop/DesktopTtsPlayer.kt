package com.sumeshnandha.pdfstudio.data.desktop

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class DesktopTtsPlayer {
    private var activeProcess: Process? = null

    suspend fun speakAsync(text: String) = withContext(Dispatchers.IO) {
        stop()
        val clean = text.trim()
        if (clean.isEmpty()) return@withContext
        val tmpTxt = File.createTempFile("sumitpdf_tts_", ".txt").apply {
            writeText(clean)
            deleteOnExit()
        }
        val path = tmpTxt.absolutePath.replace("'", "''")
        val script = """
            Add-Type -AssemblyName System.Speech
            ${'$'}synth = New-Object System.Speech.Synthesis.SpeechSynthesizer
            ${'$'}content = Get-Content -Raw -Path '$path'
            ${'$'}synth.Speak(${'$'}content)
            Remove-Item -Force -ErrorAction SilentlyContinue '$path'
        """.trimIndent()
        activeProcess = ProcessBuilder("powershell.exe", "-NoProfile", "-Command", script)
            .redirectErrorStream(true)
            .start()
    }

    fun stop() {
        runCatching {
            activeProcess?.destroyForcibly()
            activeProcess = null
        }
    }
}
