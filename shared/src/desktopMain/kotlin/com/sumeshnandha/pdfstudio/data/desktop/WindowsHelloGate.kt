package com.sumeshnandha.pdfstudio.data.desktop

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

enum class WindowsHelloResult {
    VERIFIED,
    CANCELED,
    NOT_CONFIGURED,
    ERROR
}

class WindowsHelloGate {
    suspend fun requestVerification(prompt: String = "Unlock SumitPDF"): WindowsHelloResult =
        withContext(Dispatchers.IO) {
            runCatching {
                val safePrompt = prompt.replace("'", "''")
                val script = """
                    Add-Type -AssemblyName System.Runtime.WindowsRuntime
                    ${'$'}asTaskGeneric = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object { ${'$'}_.Name -eq 'AsTask' -and ${'$'}_.GetParameters().Count -eq 1 -and ${'$'}_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' })[0]
                    Function Await(${'$'}WinRtTask, ${'$'}ResultType) {
                        ${'$'}asTask = ${'$'}asTaskGeneric.MakeGenericMethod(${'$'}ResultType)
                        ${'$'}netTask = ${'$'}asTask.Invoke(${'$'}null, @(${'$'}WinRtTask))
                        ${'$'}netTask.Wait(-1) | Out-Null
                        ${'$'}netTask.Result
                    }
                    [Windows.Security.Credentials.UI.UserConsentVerifier,Windows.Security.Credentials.UI,ContentType=WindowsRuntime] | Out-Null
                    ${'$'}avail = Await ([Windows.Security.Credentials.UI.UserConsentVerifier]::CheckAvailabilityAsync()) ([Windows.Security.Credentials.UI.UserConsentVerifierAvailability])
                    if (${'$'}avail -ne 'Available') { Write-Output 'NOT_CONFIGURED'; exit 0 }
                    ${'$'}res = Await ([Windows.Security.Credentials.UI.UserConsentVerifier]::RequestVerificationAsync('$safePrompt')) ([Windows.Security.Credentials.UI.UserConsentVerificationResult])
                    Write-Output ${'$'}res.ToString()
                """.trimIndent()

                val proc = ProcessBuilder("powershell.exe", "-NoProfile", "-STA", "-Command", script)
                    .redirectErrorStream(true)
                    .start()
                val finished = proc.waitFor(45, TimeUnit.SECONDS)
                if (!finished) {
                    proc.destroyForcibly()
                    return@runCatching WindowsHelloResult.ERROR
                }
                val output = proc.inputStream.bufferedReader().readText().trim()
                when {
                    output.contains("Verified", ignoreCase = true) -> WindowsHelloResult.VERIFIED
                    output.contains("NOT_CONFIGURED", ignoreCase = true) -> WindowsHelloResult.NOT_CONFIGURED
                    output.contains("Canceled", ignoreCase = true) -> WindowsHelloResult.CANCELED
                    else -> WindowsHelloResult.ERROR
                }
            }.getOrDefault(WindowsHelloResult.ERROR)
        }
}
