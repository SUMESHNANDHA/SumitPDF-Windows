package com.sumeshnandha.pdfstudio.desktop.ui

import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.io.FilenameFilter
import java.util.concurrent.atomic.AtomicBoolean
import javax.swing.JFileChooser
import javax.swing.UIManager

object DesktopFileDialogs {

    private val isDialogOpen = AtomicBoolean(false)

    fun pickFile(title: String, vararg extensions: String): File? {
        if (!isDialogOpen.compareAndSet(false, true)) return null
        return try {
            val owner = activeFrame()
            val dlg = FileDialog(owner, title, FileDialog.LOAD).apply {
                if (extensions.isNotEmpty()) {
                    val allowed = extensions.map { it.lowercase() }.toSet()
                    file = extensions.joinToString(";") { "*.$it" }
                    filenameFilter = FilenameFilter { _, name ->
                        name.substringAfterLast('.', "").lowercase() in allowed
                    }
                }
                isVisible = true
            }
            val dir = dlg.directory
            val file = dlg.file
            if (dir != null && file != null) File(dir, file) else null
        } finally {
            isDialogOpen.set(false)
        }
    }

    fun pickMultipleFiles(title: String, vararg extensions: String): List<File> {
        if (!isDialogOpen.compareAndSet(false, true)) return emptyList()
        return try {
            val owner = activeFrame()
            val dlg = FileDialog(owner, title, FileDialog.LOAD).apply {
                isMultipleMode = true
                if (extensions.isNotEmpty()) {
                    val allowed = extensions.map { it.lowercase() }.toSet()
                    file = extensions.joinToString(";") { "*.$it" }
                    filenameFilter = FilenameFilter { _, name ->
                        name.substringAfterLast('.', "").lowercase() in allowed
                    }
                }
                isVisible = true
            }
            dlg.files?.filter { it.isFile }.orEmpty()
        } finally {
            isDialogOpen.set(false)
        }
    }

    fun saveFile(title: String, defaultName: String, extension: String = "pdf"): File? {
        if (!isDialogOpen.compareAndSet(false, true)) return null
        return try {
            val owner = activeFrame()
            val dlg = FileDialog(owner, title, FileDialog.SAVE).apply {
                file = defaultName
                isVisible = true
            }
            val dir = dlg.directory
            val file = dlg.file
            if (dir == null || file == null) return null
            val chosen = File(dir, file)
            if (extension.isNotBlank() && !chosen.extension.equals(extension, ignoreCase = true)) {
                File(chosen.parentFile, "${chosen.name}.$extension")
            } else {
                chosen
            }
        } finally {
            isDialogOpen.set(false)
        }
    }

    fun pickFolder(title: String): File? {
        if (!isDialogOpen.compareAndSet(false, true)) return null
        return try {
            runCatching { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()) }
            val chooser = JFileChooser().apply {
                dialogTitle = title
                fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
                isAcceptAllFileFilterUsed = false
            }
            if (chooser.showOpenDialog(activeFrame()) == JFileChooser.APPROVE_OPTION) {
                chooser.selectedFile
            } else {
                null
            }
        } finally {
            isDialogOpen.set(false)
        }
    }

    private fun activeFrame(): Frame? =
        Frame.getFrames().firstOrNull { it.isVisible && it.isActive }
            ?: Frame.getFrames().firstOrNull { it.isVisible }
}
