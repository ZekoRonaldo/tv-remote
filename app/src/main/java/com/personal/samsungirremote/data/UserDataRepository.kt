package com.personal.samsungirremote.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.json.Json

private val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_data")

class UserDataRepository(context: Context, scope: CoroutineScope) {

    private val dataStore = context.userDataStore
    private val key = stringPreferencesKey("backup")

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    val data: StateFlow<BackupFile> = dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { decode(it[key]) }
        .stateIn(scope, SharingStarted.Eagerly, BackupFile())

    fun current(): BackupFile = data.value

    fun exportJson(): String = json.encodeToString(BackupFile.serializer(), data.value)

    suspend fun importJson(text: String): Result<Unit> = runCatching {
        val parsed = json.decodeFromString(BackupFile.serializer(), text)
        write(parsed)
    }

    private fun decode(raw: String?): BackupFile {
        if (raw.isNullOrBlank()) return BackupFile()
        return runCatching { json.decodeFromString(BackupFile.serializer(), raw) }.getOrElse { BackupFile() }
    }

    private suspend fun write(file: BackupFile) {
        dataStore.edit { it[key] = json.encodeToString(BackupFile.serializer(), file) }
    }

    // Read-modify-write inside DataStore's own transaction, so two quick edits cannot race.
    private suspend fun update(block: (BackupFile) -> BackupFile) {
        dataStore.edit { preferences ->
            val existing = decode(preferences[key])
            preferences[key] = json.encodeToString(BackupFile.serializer(), block(existing))
        }
    }

    suspend fun setOverrideCode(buttonId: String, code: String?) = update { file ->
        val existing = file.overrides[buttonId] ?: ButtonOverride()
        val updated = existing.copy(code = code?.trim()?.ifBlank { null })
        file.copy(overrides = file.overrides + (buttonId to updated))
    }

    suspend fun setWorks(buttonId: String, works: Boolean?) = update { file ->
        val existing = file.overrides[buttonId] ?: ButtonOverride()
        val updated = existing.copy(works = works, testedAt = System.currentTimeMillis())
        file.copy(overrides = file.overrides + (buttonId to updated))
    }

    suspend fun clearOverride(buttonId: String) = update { file ->
        file.copy(overrides = file.overrides - buttonId)
    }

    suspend fun clearAllOverrides() = update { file -> file.copy(overrides = emptyMap()) }

    suspend fun addCustomButton(button: CustomButton) = update { file ->
        file.copy(customButtons = file.customButtons.filterNot { it.id == button.id } + button)
    }

    suspend fun removeCustomButton(id: String) = update { file ->
        file.copy(customButtons = file.customButtons.filterNot { it.id == id })
    }

    suspend fun saveMacro(macro: Macro) = update { file ->
        val without = file.macros.filterNot { it.id == macro.id }
        file.copy(macros = without + macro)
    }

    suspend fun deleteMacro(id: String) = update { file ->
        file.copy(macros = file.macros.filterNot { it.id == id })
    }
}
