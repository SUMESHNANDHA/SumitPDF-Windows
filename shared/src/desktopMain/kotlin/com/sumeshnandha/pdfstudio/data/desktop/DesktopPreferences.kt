package com.sumeshnandha.pdfstudio.data.desktop

import com.sumeshnandha.pdfstudio.domain.model.AppThemeMode
import java.io.File
import java.util.Properties

data class DesktopSettingsState(
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val windowsHelloLockEnabled: Boolean = false,
    val askBeforeDownload: Boolean = true,
    val isSimpleMode: Boolean = false
)

class DesktopPreferences(
    baseDir: File = DesktopIndexedCache.defaultAppDataDir()
) {
    private val prefsFile = File(baseDir, "prefs.properties")

    fun load(): DesktopSettingsState {
        if (!prefsFile.exists()) return DesktopSettingsState()
        val props = Properties()
        runCatching {
            prefsFile.inputStream().use { props.load(it) }
        }
        val theme = when (props.getProperty("app_theme_mode", AppThemeMode.LIGHT.name).uppercase()) {
            "DARK", "AMOLED_BLACK" -> AppThemeMode.DARK
            else -> AppThemeMode.LIGHT
        }
        val lock = props.getProperty("windows_hello_lock_enabled", "false").toBoolean()
        val ask = props.getProperty("ask_before_ocr_download", "true").toBoolean()
        val simple = props.getProperty("is_simple_mode", "false").toBoolean()
        return DesktopSettingsState(
            themeMode = theme,
            windowsHelloLockEnabled = lock,
            askBeforeDownload = ask,
            isSimpleMode = simple
        )
    }

    fun save(state: DesktopSettingsState) {
        prefsFile.parentFile?.mkdirs()
        val props = Properties().apply {
            setProperty("app_theme_mode", state.themeMode.name)
            setProperty("windows_hello_lock_enabled", state.windowsHelloLockEnabled.toString())
            setProperty("ask_before_ocr_download", state.askBeforeDownload.toString())
            setProperty("is_simple_mode", state.isSimpleMode.toString())
        }
        prefsFile.outputStream().use { props.store(it, "SumitPDF Desktop Preferences") }
    }
}
