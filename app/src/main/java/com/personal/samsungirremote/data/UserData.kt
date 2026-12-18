package com.personal.samsungirremote.data

import kotlinx.serialization.Serializable

/** A code override and the user's own verdict on whether a button worked on their TV. */
@Serializable
data class ButtonOverride(
    val code: String? = null,
    val works: Boolean? = null,
    val testedAt: Long? = null
)

/** A button the user found with the scanner and named themselves. */
@Serializable
data class CustomButton(
    val id: String,
    val label: String,
    val code: String,
    val note: String = ""
)

@Serializable
data class MacroStep(
    val code: String,
    val label: String = "",
    val delayMsAfter: Long = 300L
)

@Serializable
data class Macro(
    val id: String,
    val name: String,
    val steps: List<MacroStep> = emptyList()
)

/** Everything the user can change, in one object that is also the export/import format. */
@Serializable
data class BackupFile(
    val version: Int = 1,
    val overrides: Map<String, ButtonOverride> = emptyMap(),
    val customButtons: List<CustomButton> = emptyList(),
    val macros: List<Macro> = emptyList()
)
