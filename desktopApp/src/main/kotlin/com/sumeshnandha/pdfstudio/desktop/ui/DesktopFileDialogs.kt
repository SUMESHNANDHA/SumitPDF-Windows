package com.sumeshnandha.pdfstudio.desktop.ui

import java.io.File
import java.util.concurrent.TimeUnit

object DesktopFileDialogs {

    fun pickFile(title: String, vararg extensions: String): File? {
        val extFilter = if (extensions.isEmpty()) {
            "All Files (*.*)|*.*"
        } else {
            val pats = extensions.joinToString(";") { "*.$it" }
            "${extensions.joinToString(", ") { it.uppercase() }} ($pats)|$pats|All Files (*.*)|*.*"
        }
        val safeTitle = title.replace("'", "''")
        val script = """
            Add-Type -AssemblyName System.Windows.Forms
            ${'$'}dlg = New-Object System.Windows.Forms.OpenFileDialog
            ${'$'}dlg.Title = '$safeTitle'
            ${'$'}dlg.Filter = '$extFilter'
            ${'$'}dlg.AutoUpgradeEnabled = ${'$'}true
            if (${'$'}dlg.ShowDialog() -eq [System.Windows.Forms.DialogResult]::OK) {
                Write-Output ${'$'}dlg.FileName
            }
        """.trimIndent()
        return runPickerScript(script)?.let(::File)
    }

    fun saveFile(title: String, defaultName: String, extension: String = "pdf"): File? {
        val safeTitle = title.replace("'", "''")
        val safeName = defaultName.replace("'", "''")
        val extUpper = extension.uppercase()
        val script = """
            Add-Type -AssemblyName System.Windows.Forms
            ${'$'}dlg = New-Object System.Windows.Forms.SaveFileDialog
            ${'$'}dlg.Title = '$safeTitle'
            ${'$'}dlg.FileName = '$safeName'
            ${'$'}dlg.Filter = '$extUpper (*.$extension)|*.$extension|All Files (*.*)|*.*'
            ${'$'}dlg.AutoUpgradeEnabled = ${'$'}true
            if (${'$'}dlg.ShowDialog() -eq [System.Windows.Forms.DialogResult]::OK) {
                Write-Output ${'$'}dlg.FileName
            }
        """.trimIndent()
        val chosen = runPickerScript(script)?.let(::File) ?: return null
        return if (extension.isNotBlank() && !chosen.extension.equals(extension, ignoreCase = true)) {
            File(chosen.parentFile, "${chosen.name}.$extension")
        } else {
            chosen
        }
    }

    fun pickFolder(title: String): File? {
        val safeTitle = title.replace("'", "''")
        val script = """
            Add-Type -AssemblyName System.Windows.Forms
            ${'$'}dlg = New-Object System.Windows.Forms.FolderBrowserDialog
            ${'$'}dlg.Description = '$safeTitle'
            ${'$'}dlg.UseDescriptionForTitle = ${'$'}true
            ${'$'}dlg.ShowNewFolderButton = ${'$'}true
            if (${'$'}dlg.ShowDialog() -eq [System.Windows.Forms.DialogResult]::OK) {
                Write-Output ${'$'}dlg.SelectedPath
            }
        """.trimIndent()
        return runPickerScript(script)?.let(::File)
    }

    private fun runPickerScript(script: String): String? {
        return runCatching {
            val proc = ProcessBuilder("powershell.exe", "-NoProfile", "-STA", "-Command", script)
                .redirectErrorStream(false)
                .start()
            val finished = proc.waitFor(120, TimeUnit.SECONDS)
            if (!finished) {
                proc.destroyForcibly()
                return null
            }
            val path = proc.inputStream.bufferedReader().readText().trim()
            path.ifEmpty { null }
        }.getOrNull()
    }
}
