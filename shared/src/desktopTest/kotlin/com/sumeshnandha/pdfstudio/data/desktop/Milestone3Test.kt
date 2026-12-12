package com.sumeshnandha.pdfstudio.data.desktop

import com.sumeshnandha.pdfstudio.domain.model.AppThemeMode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class Milestone3Test {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun preferencesPersistThemeHelloAndDownloadFlags() {
        val prefs = DesktopPreferences(baseDir = tempFolder.root)
        val initial = prefs.load()
        assertEquals(AppThemeMode.LIGHT, initial.themeMode)
        assertFalse(initial.windowsHelloLockEnabled)

        prefs.save(
            DesktopSettingsState(
                themeMode = AppThemeMode.AMOLED_BLACK,
                windowsHelloLockEnabled = true,
                askBeforeDownload = false
            )
        )
        val reloaded = prefs.load()
        assertEquals(AppThemeMode.AMOLED_BLACK, reloaded.themeMode)
        assertTrue(reloaded.windowsHelloLockEnabled)
        assertFalse(reloaded.askBeforeDownload)
    }

    @Test
    fun ocrLanguageManagerImportsListsAndDeletesPack() = runBlocking {
        val cache = DesktopIndexedCache(baseDir = tempFolder.root)
        val mgr = DesktopOcrLanguageManager(cache)
        val dummyPack = File(tempFolder.root, "eng.traineddata").apply {
            writeBytes(ByteArray(2048) { 1 })
        }

        mgr.importLocalPack(dummyPack, "eng").getOrThrow()
        assertTrue(mgr.isPackInstalled("eng"))
        assertTrue("eng" in mgr.installedPackCodes())

        assertTrue(mgr.deletePack("eng"))
        assertFalse(mgr.isPackInstalled("eng"))
    }

    @Test
    fun ocrEnginePreservesLtrAndReordersRtlBidi() {
        val engine = DesktopOcrEngine()
        assertEquals("Hello World 123", engine.reorderBidiVisual("Hello World 123"))
        val rtl = "\u0645\u0631\u062D\u0628\u0627"
        val reordered = engine.reorderBidiVisual(rtl)
        assertEquals(rtl.length, reordered.length)
    }

    @Test
    fun portableMarkerSwitchesAppDataToLocalDataFolder() {
        val portableDir = File(tempFolder.root, "portable_app").apply { mkdirs() }
        File(portableDir, "portable.txt").writeText("portable")
        val resolved = DesktopIndexedCache.defaultAppDataDir(workingDir = portableDir)
        assertEquals(File(portableDir, "data").absolutePath, resolved.absolutePath)
        assertTrue(resolved.exists())
    }
}
