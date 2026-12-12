package com.sumeshnandha.pdfstudio.ui.viewer

import com.sumeshnandha.pdfstudio.domain.model.DocumentSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class OpenPdfTab(
    val uriString: String,
    val title: String
)

class OpenTabsManager {
    private val _tabs = MutableStateFlow<List<OpenPdfTab>>(emptyList())
    val tabs: StateFlow<List<OpenPdfTab>> = _tabs.asStateFlow()

    private val _activeUri = MutableStateFlow<String?>(null)
    val activeUri: StateFlow<String?> = _activeUri.asStateFlow()

    fun openTab(source: DocumentSource, title: String = source.displayName) {
        val uriStr = source.uriOrPath
        _tabs.update { current ->
            val existing = current.find { it.uriString == uriStr }
            if (existing != null) {
                current.map { if (it.uriString == uriStr) it.copy(title = title) else it }
            } else {
                current + OpenPdfTab(uriString = uriStr, title = title)
            }
        }
        _activeUri.value = uriStr
    }

    fun selectTab(uriString: String) {
        if (_tabs.value.any { it.uriString == uriString }) {
            _activeUri.value = uriString
        }
    }

    fun switchToNextTab(reverse: Boolean = false) {
        val currentTabs = _tabs.value
        if (currentTabs.size <= 1) return
        val idx = currentTabs.indexOfFirst { it.uriString == _activeUri.value }
        val nextIdx = if (idx == -1) 0 else {
            val delta = if (reverse) -1 else 1
            (idx + delta + currentTabs.size) % currentTabs.size
        }
        _activeUri.value = currentTabs[nextIdx].uriString
    }

    fun closeTab(uriString: String): OpenPdfTab? {
        var nextActive: OpenPdfTab? = null
        _tabs.update { current ->
            val idx = current.indexOfFirst { it.uriString == uriString }
            if (idx == -1) return@update current
            val updated = current.toMutableList().apply { removeAt(idx) }
            nextActive = when {
                updated.isEmpty() -> null
                idx < updated.size -> updated[idx]
                else -> updated.last()
            }
            updated
        }
        if (_activeUri.value == uriString) {
            _activeUri.value = nextActive?.uriString
        }
        return nextActive
    }
}
