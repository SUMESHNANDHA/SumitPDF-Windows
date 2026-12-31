package com.sumeshnandha.pdfstudio.data.desktop

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.charset.StandardCharsets

class DesktopTtsPlayer {
    private var activeProcess: Process? = null

    suspend fun speakAsync(text: String) = withContext(Dispatchers.IO) {
        stop()
        val clean = text.trim()
        if (clean.isEmpty()) return@withContext
        val script = """
            Add-Type -AssemblyName System.Speech
            ${'$'}synth = New-Object System.Speech.Synthesis.SpeechSynthesizer
            ${'$'}content = [Console]::In.ReadToEnd()
            ${'$'}synth.Speak(${'$'}content)
        """.trimIndent()
        val proc = ProcessBuilder("powershell.exe", "-NoProfile", "-Command", script)
            .redirectErrorStream(true)
            .start()
        activeProcess = proc
        runCatching {
            proc.outputStream.bufferedWriter(StandardCharsets.UTF_8).use { writer ->
                writer.write(clean)
            }
        }
    }

    fun stop() {
        runCatching {
            activeProcess?.destroyForcibly()
            activeProcess = null
        }
    }
}
