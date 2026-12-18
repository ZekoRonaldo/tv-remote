package com.personal.samsungirremote.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.samsungirremote.ir.Samsung32
import com.personal.samsungirremote.vm.TvRemoteViewModel

@Composable
fun ScannerScreen(viewModel: TvRemoteViewModel) {

    val command by viewModel.scannerCommand.collectAsStateWithLifecycle()
    val userData by viewModel.userData.collectAsStateWithLifecycle()

    val code = Samsung32.build(viewModel.catalog.address, command)
    val knownLabel = viewModel.catalog.labelForCode(code)

    var name by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf<String?>(null) }
    var jumpText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Step through every command byte on the Samsung address ${Samsung32.format(viewModel.catalog.address shl 16)}. When a code does something on the TV, name it and save it as your own button.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = Samsung32.format(code),
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Command byte 0x${"%02X".format(command)} (${command} of 255)" + (knownLabel?.let { "  -  this is $it" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { viewModel.scannerPrevious() }, modifier = Modifier.weight(1f)) { Text("Previous") }
            OutlinedButton(onClick = { viewModel.scannerFire() }, modifier = Modifier.weight(1f)) { Text("Fire") }
            OutlinedButton(onClick = { viewModel.scannerNext() }, modifier = Modifier.weight(1f)) { Text("Next") }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = jumpText,
                onValueChange = { jumpText = it },
                label = { Text("Jump to command (hex)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = {
                val parsed = Samsung32.parse(jumpText)
                if (parsed != null) {
                    viewModel.scannerJump(parsed and 0xFF)
                    notice = null
                } else {
                    notice = "That is not a hex byte, for example 40."
                }
            }) { Text("Go") }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name for this code") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        TextButton(onClick = {
            val problem = viewModel.addCustomButton(name, Samsung32.format(code))
            notice = problem
            if (problem == null) {
                notice = "${Samsung32.format(code)} saved as \"${name.trim()}\""
                name = ""
            }
        }) { Text("Save as my button") }

        notice?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }

        if (userData.customButtons.isNotEmpty()) {
            Text("Your own buttons", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            userData.customButtons.forEach { custom ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(custom.label, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            custom.code,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { viewModel.sendCode(Samsung32.parse(custom.code) ?: 0, custom.label) }) { Text("Fire") }
                    TextButton(onClick = { viewModel.removeCustomButton(custom.id) }) { Text("Delete") }
                }
            }
        }
    }
}
