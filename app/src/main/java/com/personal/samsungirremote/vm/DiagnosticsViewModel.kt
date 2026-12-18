package com.personal.samsungirremote.vm

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.samsungirremote.data.AppContainer
import com.personal.samsungirremote.ir.EmitterState
import com.personal.samsungirremote.ir.FrequencySelection
import com.personal.samsungirremote.ir.Samsung32
import com.personal.samsungirremote.ir.TransmitResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DiagnosticsViewModel(private val container: AppContainer) : ViewModel() {

    val repository = container.repository

    private val _testResult = MutableStateFlow<String?>(null)
    val testResult: StateFlow<String?> = _testResult

    val state: EmitterState get() = repository.state

    val buildFields: List<Pair<String, String>> = listOf(
        "MANUFACTURER" to Build.MANUFACTURER,
        "BRAND" to Build.BRAND,
        "MODEL" to Build.MODEL,
        "DEVICE" to Build.DEVICE,
        "PRODUCT" to Build.PRODUCT,
        "HARDWARE" to Build.HARDWARE,
        "BOARD" to Build.BOARD,
        "DISPLAY" to (Build.DISPLAY ?: ""),
        "ID" to (Build.ID ?: ""),
        "TYPE" to (Build.TYPE ?: ""),
        "TAGS" to (Build.TAGS ?: ""),
        "FINGERPRINT" to (Build.FINGERPRINT ?: ""),
        "Android release" to Build.VERSION.RELEASE,
        "SDK_INT" to Build.VERSION.SDK_INT.toString(),
        "SECURITY_PATCH" to (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Build.VERSION.SECURITY_PATCH else "")
    )

    val carrierText: String = FrequencySelection.describe(repository.carrierRanges)

    fun sendTestFrame() {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { repository.transmitNow(Samsung32.parse("E0E040BF") ?: 0) }
            _testResult.value = when (result) {
                TransmitResult.Sent -> "A Power frame was handed to the emitter at ${repository.frequency} Hz. If the TV did not react, the code or the emitter is the problem, not the app."
                TransmitResult.NoEmitter -> "No emitter to send on."
                is TransmitResult.Failed -> "The emitter threw: ${result.message}"
            }
        }
    }

    fun lastError(): String? = repository.lastError()
}
