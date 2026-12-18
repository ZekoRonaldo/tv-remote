package com.personal.samsungirremote.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.samsungirremote.data.AppSettings
import com.personal.samsungirremote.ir.EmitterState
import com.personal.samsungirremote.vm.DiagnosticsViewModel

@Composable
fun DiagnosticsScreen(
    viewModel: DiagnosticsViewModel,
    settings: AppSettings,
    onSaveModel: (String) -> Unit
) {
    val testResult by viewModel.testResult.collectAsStateWithLifecycle()
    var modelCode by remember(settings.tvModelCode) { mutableStateOf(settings.tvModelCode) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Infrared", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = when (viewModel.state) {
                        EmitterState.READY -> "Emitter ready"
                        EmitterState.NO_SERVICE -> "No consumer IR service on this ROM"
                        EmitterState.NO_EMITTER -> "Service present, no emitter"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = when (viewModel.state) {
                        EmitterState.READY -> "getSystemService(CONSUMER_IR_SERVICE) returned a manager and hasIrEmitter() is true."
                        EmitterState.NO_SERVICE -> "getSystemService(CONSUMER_IR_SERVICE) returned null. This build of the ROM has no consumer IR service, so nothing in this app can send."
                        EmitterState.NO_EMITTER -> "The manager exists but hasIrEmitter() is false, which usually means the consumerir HAL is missing or did not start."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "PackageManager.FEATURE_CONSUMER_IR: ${if (viewModel.repository.hasSystemFeature) "present" else "absent"}",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Carrier ranges: ${viewModel.carrierText}",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Frequency used: ${viewModel.repository.frequency} Hz" +
                        if (viewModel.repository.carrierRanges.isEmpty()) " (no ranges reported, so 38 kHz was assumed)" else "",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace
                )
                viewModel.lastError()?.let {
                    Text(
                        text = "Last transmit error: $it",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        OutlinedButton(onClick = { viewModel.sendTestFrame() }) { Text("Send one Power frame and report") }
        testResult?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }

        HorizontalDivider()

        Text("Build fields reported by the ROM", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                viewModel.buildFields.forEach { (name, value) ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(0.42f)
                        )
                        Text(
                            text = value,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.weight(0.58f)
                        )
                    }
                }
            }
        }

        HorizontalDivider()

        Text("Your TV", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = modelCode,
            onValueChange = { modelCode = it },
            label = { Text("Model code, for example UE55CU7000UXZT") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedButton(onClick = { onSaveModel(modelCode) }) { Text("Save model code") }

        HorizontalDivider()

        Text("Checks to run on a computer with adb", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        SelectionContainer {
            Text(
                text = "adb shell pm list features | grep consumer\n" +
                    "adb shell service list | grep consumer_ir\n" +
                    "adb shell dumpsys consumer_ir",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace
            )
        }

        HorizontalDivider()

        Text("Not available over IR", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            text = "The CU7000's own remote is a Bluetooth Smart remote. These parts of it cannot be reached with infrared, so this app does not pretend to offer them:\n\n" +
                "- Voice search and the microphone button\n" +
                "- Pointer / air-mouse style cursor movement\n" +
                "- Motion and gesture controls\n" +
                "- Bluetooth pairing with the TV\n" +
                "- Anything that only exists in the TV's own menus, which you reach with the on-screen navigation instead\n\n" +
                "The scanner is the honest way to find extras: if a command byte does something, keep it; if nothing happens, it does not exist over IR.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
