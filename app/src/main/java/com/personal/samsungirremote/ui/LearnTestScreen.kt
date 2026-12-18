package com.personal.samsungirremote.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.samsungirremote.data.ButtonOverride
import com.personal.samsungirremote.data.RemoteButton
import com.personal.samsungirremote.ir.Samsung32
import com.personal.samsungirremote.vm.TvRemoteViewModel

@Composable
fun LearnTestScreen(viewModel: TvRemoteViewModel) {

    val userData by viewModel.userData.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var editing by remember { mutableStateOf<RemoteButton?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "Fire a button at the TV and record what happened. A code you change here is what the remote screen sends from then on.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Filter buttons") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        viewModel.catalog.categories.forEach { category ->
            val matching = category.buttons.filter {
                query.isBlank() || it.label.contains(query, ignoreCase = true) || it.id.contains(query, ignoreCase = true)
            }
            if (matching.isNotEmpty()) {
                item(key = "header_${category.id}") {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(matching, key = { it.id }) { button ->
                    ButtonRow(
                        label = button.label,
                        code = viewModel.codeFor(button.id) ?: button.code,
                        override = userData.overrides[button.id],
                        onFire = { viewModel.sendButton(button.id) },
                        onEdit = { editing = button }
                    )
                }
            }
        }

        if (userData.customButtons.isNotEmpty()) {
            item(key = "custom_header") {
                Text(
                    text = "Your own buttons",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            items(userData.customButtons, key = { it.id }) { custom ->
                ButtonRow(
                    label = custom.label,
                    code = Samsung32.parse(custom.code) ?: 0,
                    override = userData.overrides[custom.id],
                    onFire = { viewModel.sendCode(Samsung32.parse(custom.code) ?: 0, custom.label) },
                    onEdit = null,
                    trailing = {
                        TextButton(onClick = { viewModel.removeCustomButton(custom.id) }) { Text("Delete") }
                    }
                )
            }
        }
    }

    editing?.let { button ->
        CodeEditDialog(
            label = button.label,
            defaultCode = button.code,
            override = userData.overrides[button.id],
            onSave = { text -> viewModel.setOverrideCode(button.id, text) },
            onReset = { viewModel.resetOverride(button.id) },
            onWorks = { works -> viewModel.setWorks(button.id, works) },
            onFire = { code -> viewModel.sendCode(code, button.label) },
            onDismiss = { editing = null }
        )
    }
}

@Composable
private fun ButtonRow(
    label: String,
    code: Int,
    override: ButtonOverride?,
    onFire: () -> Unit,
    onEdit: (() -> Unit)?,
    trailing: (@Composable () -> Unit)? = null
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(
                    text = Samsung32.format(code) + (if (override?.code != null) "  (edited)" else ""),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = when (override?.works) {
                    true -> "Works"
                    false -> "Doesn't"
                    null -> "Untested"
                },
                style = MaterialTheme.typography.labelMedium,
                color = when (override?.works) {
                    true -> Color(0xFF4CAF50)
                    false -> MaterialTheme.colorScheme.error
                    null -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            TextButton(onClick = onFire) { Text("Fire") }
            if (onEdit != null) {
                TextButton(onClick = onEdit) { Text("Edit") }
            }
            trailing?.invoke()
        }
    }
}

@Composable
private fun CodeEditDialog(
    label: String,
    defaultCode: Int,
    override: ButtonOverride?,
    onSave: (String) -> String?,
    onReset: () -> Unit,
    onWorks: (Boolean?) -> Unit,
    onFire: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf(override?.code ?: Samsung32.format(defaultCode)) }
    var notice by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(label) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Default code: ${Samsung32.format(defaultCode)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Code (hex)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { Samsung32.parse(text)?.let(onFire) }) { Text("Fire") }
                    TextButton(onClick = { text = Samsung32.format(defaultCode) }) { Text("Use default") }
                }
                Text(
                    text = "Did it work on the TV?",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { onWorks(true) }) {
                        Text("Works", color = if (override?.works == true) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { onWorks(false) }) {
                        Text("Doesn't work", color = if (override?.works == false) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { onWorks(null) }) { Text("Untested") }
                }
                TextButton(onClick = onReset) { Text("Reset to default") }
                notice?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val problem = onSave(text)
                if (problem == null) onDismiss() else notice = problem
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
