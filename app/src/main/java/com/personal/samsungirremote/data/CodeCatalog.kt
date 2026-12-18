package com.personal.samsungirremote.data

import com.personal.samsungirremote.ir.Samsung32
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** One button as it is written in assets/ir_codes.json. */
@Serializable
data class CatalogButtonFile(
    val id: String,
    val label: String,
    val code: String,
    val icon: String = "GENERIC",
    val hold: Boolean = false
)

@Serializable
data class CatalogCategoryFile(
    val id: String,
    val title: String,
    val buttons: List<CatalogButtonFile> = emptyList()
)

@Serializable
data class CatalogFile(
    val version: Int = 1,
    val address: String = "E0E0",
    val note: String = "",
    val categories: List<CatalogCategoryFile> = emptyList()
)

enum class ButtonIcon {
    POWER, SOURCE, MUTE, VOLUME_UP, VOLUME_DOWN, CHANNEL_UP, CHANNEL_DOWN,
    UP, DOWN, LEFT, RIGHT, OK, BACK, EXIT, MENU, HOME, INFO, GUIDE, TOOLS,
    DIGIT, PLAY, PAUSE, STOP, REWIND, FORWARD, RED, GREEN, YELLOW, BLUE, GENERIC;

    companion object {
        fun fromName(name: String): ButtonIcon =
            entries.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) } ?: GENERIC
    }
}

/** A button ready to use: the code is already parsed into a 32-bit int. */
data class RemoteButton(
    val id: String,
    val label: String,
    val code: Int,
    val icon: ButtonIcon,
    val hold: Boolean,
    val categoryId: String
)

data class ButtonCategory(
    val id: String,
    val title: String,
    val buttons: List<RemoteButton>
)

class Catalog(
    val address: Int,
    val categories: List<ButtonCategory>
) {
    val all: List<RemoteButton> = categories.flatMap { it.buttons }

    fun byId(id: String): RemoteButton? = all.firstOrNull { it.id == id }

    fun labelForCode(code: Int): String? = all.firstOrNull { it.code == code }?.label
}

/**
 * Reads the catalog from the JSON asset and refuses anything malformed, so a typo in
 * ir_codes.json shows up as a clear message instead of a button that quietly does nothing.
 */
object CodeCatalogParser {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = false
    }

    fun parse(text: String): Catalog {
        val file = json.decodeFromString(CatalogFile.serializer(), text)
        require(file.categories.isNotEmpty()) { "ir_codes.json has no categories" }

        val seenIds = HashSet<String>()
        val categories = file.categories.map { category ->
            require(category.id.isNotBlank()) { "a category has a blank id" }
            require(category.buttons.isNotEmpty()) { "category '${category.id}' has no buttons" }
            val buttons = category.buttons.map { button ->
                require(button.id.isNotBlank()) { "category '${category.id}' has a button with a blank id" }
                require(seenIds.add(button.id)) { "duplicate button id '${button.id}'" }
                require(button.label.isNotBlank()) { "button '${button.id}' has a blank label" }
                val code = Samsung32.parse(button.code)
                    ?: throw IllegalArgumentException("button '${button.id}' has a code that is not hex: '${button.code}'")
                require(Samsung32.isChecksumValid(code)) {
                    "button '${button.id}' code '${button.code}' fails the Samsung32 command/inverse check"
                }
                RemoteButton(
                    id = button.id,
                    label = button.label,
                    code = code,
                    icon = ButtonIcon.fromName(button.icon),
                    hold = button.hold,
                    categoryId = category.id
                )
            }
            ButtonCategory(id = category.id, title = category.title, buttons = buttons)
        }

        val address = Samsung32.parse(file.address)
            ?: throw IllegalArgumentException("ir_codes.json address '${file.address}' is not hex")

        return Catalog(address = address and 0xFFFF, categories = categories)
    }
}
