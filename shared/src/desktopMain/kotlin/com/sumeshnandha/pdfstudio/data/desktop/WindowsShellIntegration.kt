package com.sumeshnandha.pdfstudio.data.desktop

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class WindowsShellIntegration {

    suspend fun registerPerUserPdfAssociation(executablePath: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val exe = File(executablePath)
                require(exe.exists()) { "Executable not found: $executablePath" }
                val progId = "SumitPDF.Document"
                val commands = listOf(
                    listOf("reg", "add", "HKCU\\Software\\Classes\\$progId", "/ve", "/d", "SumitPDF Document", "/f"),
                    listOf("reg", "add", "HKCU\\Software\\Classes\\$progId\\shell\\open\\command", "/ve", "/d", "\"${exe.absolutePath}\" \"%1\"", "/f"),
                    listOf("reg", "add", "HKCU\\Software\\Classes\\.pdf\\OpenWithProgids", "/v", progId, "/t", "REG_NONE", "/d", "", "/f")
                )
                commands.forEach { cmd ->
                    val proc = ProcessBuilder(cmd).redirectErrorStream(true).start()
                    val code = proc.waitFor()
                    require(code == 0) { "Registry command failed ($code): ${cmd.joinToString(" ")}" }
                }
            }
        }
}
