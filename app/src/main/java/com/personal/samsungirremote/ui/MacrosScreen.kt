package com.personal.samsungirremote.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.personal.samsungirremote.data.Macro
import com.personal.samsungirremote.data.MacroStep
import com.personal.samsungirremote.ir.Samsung32
import com.personal.samsungirremote.vm.TvRemoteViewModel
import java.util.UUID

@Composable
fun MacrosScreen(viewModel: TvRemoteViewModel) {

    val userData by viewModel.userData.collectAsStateWithLifecycle()
    val runningId by viewModel.runningMacroId.collectAsStateWithLifecycle()
    var creating by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Macro?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "A macro fires a list of codes with a pause between each one, so one tap can do several things.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Button(onClick = { creating = true }) { Text("New macro") }
        }
        if (userData.macros.isEmpty()) {
            item {
                Text(
                    text = "No macros yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(userData.macros, key = { it.id }) { macro ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(macro.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = macro.steps.joinToString(" -> ") { step ->
                            (step.label.ifBlank { Samsung32.format(Samsung32.parse(step.code) ?: 0) })
                        }.ifBlank { "no steps" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.runMacro(macro) },
                            enabled = runningId == null
                        ) {
                            Text(if (runningId == macro.id) "Running..." else "Run")
                        }
                        OutlinedButton(onClick = { editing = macro }) { Text("Edit") }
                        TextButton(onClick = { viewModel.deleteMacro(macro.id) }) { Text("Delete") }
                    }
                }
            }
        }
    }

    if (creating) {
        MacroEditorDialog(
            initial = null,
            viewModel = viewModel,
            onSave = { macro ->
                viewModel.saveMacro(macro)
                creating = false
            },
            onDismiss = { creating = false }
        )
    }

    editing?.let { macro ->
        MacroEditorDialog(
            initial = macro,
            viewModel = viewModel,
            onSave = { updated ->
                viewModel.saveMacro(updated)
                editing = null
            },
            onDismiss = { editing = null }
        )
    }
}

@Composable
private fun MacroEditorDialog(
    initial: Macro?,
    viewModel: TvRemoteViewModel,
    onSave: (Macro) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    val steps = remember { mutableStateListOf<MacroStep>().also { list -> initial?.steps?.let { list.addAll(it) } } }
    var pickerOpen by remember { mutableStateOf(false) }
    var rawHex by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New macro" else "Edit macro") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { pickerOpen = true }) { Text("Add a button") }
                    DropdownMenu(expanded = pickerOpen, onDismissRequest = { pickerOpen = false }) {
                        viewModel.catalog.all.forEach { button ->
                            DropdownMenuItem(
                                text = { Text("${button.label}   ${Samsung32.format(button.code)}") },
                                onClick = {
                                    steps.add(MacroStep(code = Samsung32.format(button.code), label = button.label))
                                    pickerOpen = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = rawHex,
                        onValueChange = { rawHex = it },
                        label = { Text("Or a raw code") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = {
                        val parsed = Samsung32.parse(rawHex)
                        if (parsed == null) {
                            notice = "That is not a hex code"
                        } else {
                            steps.add(MacroStep(code = Samsung32.format(parsed), label = ""))
                            rawHex = ""
                            notice = null
                        }
                    }) { Text("Add") }
                }

                if (steps.isEmpty()) {
                    Text(
                        "No steps yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                steps.forEachIndexed { index, step ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = step.label.ifBlank { "Raw code" },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = step.code,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedTextField(
                            value = step.delayMsAfter.toString(),
                            onValueChange = { value ->
                                val parsed = value.filter { it.isDigit() }.take(5).toLongOrNull() ?: 0L
                                steps[index] = step.copy(delayMsAfter = parsed)
                            },
                            label = { Text("ms") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(96.dp)
                        )
                        TextButton(onClick = { steps.removeAt(index) }) { Text("X") }
                    }
                }

                notice?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cleanName = name.trim()
                when {
                    cleanName.isEmpty() -> notice = "Give the macro a name"
                    steps.isEmpty() -> notice = "Add at least one step"
                    else -> onSave(
                        Macro(
                            id = initial?.id ?: "macro_" + UUID.randomUUID().toString().take(8),
                            name = cleanName,
                            steps = steps.toList()
                        )
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
