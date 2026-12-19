package com.personal.samsungirremote.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.samsungirremote.data.AppContainer
import com.personal.samsungirremote.data.AppSettings
import com.personal.samsungirremote.data.BackupFile
import com.personal.samsungirremote.data.ButtonOverride
import com.personal.samsungirremote.data.Catalog
import com.personal.samsungirremote.data.CustomButton
import com.personal.samsungirremote.data.DefaultLayouts
import com.personal.samsungirremote.data.LayoutPage
import com.personal.samsungirremote.data.RemoteLayout
import com.personal.samsungirremote.data.RemoteTheme
import com.personal.samsungirremote.data.SettingsRepository
import com.personal.samsungirremote.data.Macro
import com.personal.samsungirremote.data.RemoteButton
import com.personal.samsungirremote.data.ThemeMode
import com.personal.samsungirremote.ir.Samsung32
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class SentFrame(val label: String, val code: Int, val at: Long)

/** One ViewModel for the remote, the learn/test screen, the scanner and macros. */
class TvRemoteViewModel(private val container: AppContainer) : ViewModel() {

    val catalog: Catalog = requireNotNull(container.catalog) { "catalog not loaded" }

    val repository = container.repository

    val userData: StateFlow<BackupFile> = container.userData.data

    val settings: StateFlow<AppSettings> = container.settings.settings

    private val _lastSent = MutableStateFlow<SentFrame?>(null)
    val lastSent: StateFlow<SentFrame?> = _lastSent

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    private val _scannerCommand = MutableStateFlow(0)
    val scannerCommand: StateFlow<Int> = _scannerCommand

    private val _runningMacroId = MutableStateFlow<String?>(null)
    val runningMacroId: StateFlow<String?> = _runningMacroId

    // ---- settings --------------------------------------------------------------

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { container.settings.setThemeMode(mode) }
    }

    fun setRemoteTheme(theme: RemoteTheme) {
        viewModelScope.launch { container.settings.setRemoteTheme(theme) }
    }

    val layouts: StateFlow<Map<String, RemoteLayout>> = container.settings.layouts

    /** The arrangement the remote should draw right now. */
    fun layoutFor(theme: RemoteTheme, landscape: Boolean, page: LayoutPage): RemoteLayout =
        layouts.value[SettingsRepository.layoutKey(theme, landscape, page)]
            ?: DefaultLayouts.forPage(page, landscape)

    fun saveLayout(theme: RemoteTheme, landscape: Boolean, page: LayoutPage, layout: RemoteLayout) {
        viewModelScope.launch { container.settings.setLayout(theme, landscape, page, layout) }
    }

    fun resetLayout(theme: RemoteTheme, landscape: Boolean, page: LayoutPage) {
        viewModelScope.launch { container.settings.clearLayout(theme, landscape, page) }
    }

    private val _editRequest = MutableStateFlow(false)
    val editRequest: StateFlow<Boolean> = _editRequest

    fun requestEditMode() {
        _editRequest.value = true
    }

    fun consumeEditRequest() {
        _editRequest.value = false
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { container.settings.setDynamicColor(enabled) }
    }

    fun setHaptics(enabled: Boolean) {
        viewModelScope.launch { container.settings.setHaptics(enabled) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { container.settings.setKeepScreenOn(enabled) }
    }

    fun setVolumeKeys(enabled: Boolean) {
        viewModelScope.launch { container.settings.setVolumeKeys(enabled) }
    }

    fun setTvModelCode(code: String) {
        viewModelScope.launch { container.settings.setTvModelCode(code) }
    }

    // ---- codes -----------------------------------------------------------------

    fun defaultCode(buttonId: String): Int? = catalog.byId(buttonId)?.code

    fun overrideFor(buttonId: String): ButtonOverride? = userData.value.overrides[buttonId]

    /** The code that will actually be sent: the user's override if there is one. */
    fun codeFor(buttonId: String): Int? {
        val override = userData.value.overrides[buttonId]?.code
        val parsed = override?.let { Samsung32.parse(it) }
        return parsed ?: defaultCode(buttonId)
    }

    fun labelFor(buttonId: String): String =
        catalog.byId(buttonId)?.label
            ?: userData.value.customButtons.firstOrNull { it.id == buttonId }?.label
            ?: buttonId

    fun isHoldButton(buttonId: String): Boolean = catalog.byId(buttonId)?.hold == true

    fun allButtons(): List<RemoteButton> = catalog.all

    // ---- sending ---------------------------------------------------------------

    fun sendCode(code: Int, label: String = Samsung32.format(code)) {
        repository.transmit(code)
        _lastSent.value = SentFrame(label = label, code = code, at = System.currentTimeMillis())
    }

    fun sendButton(buttonId: String) {
        val code = codeFor(buttonId) ?: run {
            _message.value = "No code for $buttonId"
            return
        }
        sendCode(code, labelFor(buttonId))
    }

    fun clearMessage() {
        _message.value = null
    }

    // ---- overrides -------------------------------------------------------------

    fun setOverrideCode(buttonId: String, text: String): String? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            viewModelScope.launch { container.userData.setOverrideCode(buttonId, null) }
            return null
        }
        val parsed = Samsung32.parse(trimmed)
            ?: return "That is not a hex code. Use eight hex digits, for example E0E040BF."
        viewModelScope.launch { container.userData.setOverrideCode(buttonId, Samsung32.format(parsed)) }
        return if (Samsung32.isChecksumValid(parsed)) null
        else "Saved, but this code's two low bytes are not a command and its inverse. If the button does nothing, that is the first thing to suspect."
    }

    fun setWorks(buttonId: String, works: Boolean?) {
        viewModelScope.launch { container.userData.setWorks(buttonId, works) }
    }

    fun resetOverride(buttonId: String) {
        viewModelScope.launch { container.userData.clearOverride(buttonId) }
    }

    fun resetAllOverrides() {
        viewModelScope.launch {
            container.userData.clearAllOverrides()
            _message.value = "All code overrides cleared"
        }
    }

    // ---- custom buttons --------------------------------------------------------

    fun addCustomButton(label: String, codeText: String, note: String = ""): String? {
        val cleanLabel = label.trim()
        if (cleanLabel.isEmpty()) return "Give the button a name first."
        val parsed = Samsung32.parse(codeText)
            ?: return "That is not a hex code. Use eight hex digits, for example E0E040BF."
        val button = CustomButton(
            id = "custom_" + UUID.randomUUID().toString().take(8),
            label = cleanLabel,
            code = Samsung32.format(parsed),
            note = note.trim()
        )
        viewModelScope.launch { container.userData.addCustomButton(button) }
        return null
    }

    fun removeCustomButton(id: String) {
        viewModelScope.launch { container.userData.removeCustomButton(id) }
    }

    // ---- scanner ---------------------------------------------------------------

    fun scannerNext() {
        _scannerCommand.value = (_scannerCommand.value + 1) and 0xFF
    }

    fun scannerPrevious() {
        _scannerCommand.value = (_scannerCommand.value - 1) and 0xFF
    }

    fun scannerJump(command: Int) {
        _scannerCommand.value = command and 0xFF
    }

    fun scannerCode(): Int = Samsung32.build(catalog.address, _scannerCommand.value)

    fun scannerKnownLabel(): String? = catalog.labelForCode(scannerCode())

    fun scannerFire() {
        val code = scannerCode()
        sendCode(code, scannerKnownLabel() ?: "Scanner ${Samsung32.format(code)}")
    }

    // ---- macros ----------------------------------------------------------------

    fun saveMacro(macro: Macro) {
        viewModelScope.launch { container.userData.saveMacro(macro) }
    }

    fun deleteMacro(id: String) {
        viewModelScope.launch { container.userData.deleteMacro(id) }
    }

    fun runMacro(macro: Macro) {
        if (macro.steps.isEmpty()) {
            _message.value = "That macro has no steps yet"
            return
        }
        viewModelScope.launch {
            _runningMacroId.value = macro.id
            try {
                for (step in macro.steps) {
                    val code = Samsung32.parse(step.code) ?: continue
                    sendCode(code, step.label.ifBlank { Samsung32.format(code) })
                    delay(step.delayMsAfter.coerceIn(0L, 10_000L))
                }
            } finally {
                _runningMacroId.value = null
            }
        }
    }

    // ---- export / import -------------------------------------------------------

    fun exportJson(): String = container.userData.exportJson()

    fun importJson(text: String) {
        viewModelScope.launch {
            val result = container.userData.importJson(text)
            _message.value = result.fold(
                onSuccess = { "Imported" },
                onFailure = { "Import failed: ${it.message ?: "not valid JSON"}" }
            )
        }
    }
}
