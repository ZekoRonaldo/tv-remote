package com.personal.samsungirremote.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.personal.samsungirremote.data.AppSettings
import com.personal.samsungirremote.ir.EmitterState
import com.personal.samsungirremote.vm.DiagnosticsViewModel

/**
 * Shown instead of the remote when the ROM exposes no IR emitter. It explains why, shows
 * what the phone reports, gives the adb checks, and still lets the app be opened.
 */
@Composable
fun NoEmitterScreen(
    viewModel: DiagnosticsViewModel,
    settings: AppSettings,
    onSaveModel: (String) -> Unit,
    onContinue: () -> Unit
) {
    var modelCode by remember(settings.tvModelCode) { mutableStateOf(settings.tvModelCode) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "This phone is not exposing an IR emitter",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = when (viewModel.state) {
                EmitterState.NO_SERVICE ->
                    "getSystemService(CONSUMER_IR_SERVICE) returned null. On a custom AOSP ROM that usually means the consumerir service and its HAL were not built or are not started. No button in this app can send until that is fixed; nothing here is broken by the app itself."
                EmitterState.NO_EMITTER ->
                    "The IR service exists but hasIrEmitter() is false, so the ROM has no working consumerir HAL behind it. No button in this app can send until that is fixed."
                EmitterState.READY ->
                    "The emitter is reported as ready. This screen should not be showing."
            },
            style = MaterialTheme.typography.bodyMedium
        )

        Text("What the phone reports", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            text = "FEATURE_CONSUMER_IR: ${if (viewModel.repository.hasSystemFeature) "present" else "absent"}\n" +
                "Carrier ranges: ${viewModel.carrierText}",
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace
        )

        Text("Build fields", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        SelectionContainer {
            Text(
                text = viewModel.buildFields.joinToString("\n") { (name, value) -> "$name = $value" },
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace
            )
        }

        Text("Run these on a computer with adb", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        SelectionContainer {
            Text(
                text = "adb shell pm list features | grep consumer\n" +
                    "adb shell service list | grep consumer_ir\n" +
                    "adb shell dumpsys consumer_ir",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace
            )
        }

        OutlinedTextField(
            value = modelCode,
            onValueChange = { modelCode = it },
            label = { Text("TV model code, for example UE55CU7000UXZT") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedButton(onClick = { onSaveModel(modelCode) }) { Text("Save model code") }

        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
            Text("Open the app anyway (buttons will not send)")
        }
    }
}
