package com.personal.samsungirremote.data

/**
 * The look of the remote. Each theme changes key shape, depth and type, not just a tint,
 * and each one keeps its own key arrangement.
 */
enum class RemoteTheme(val label: String, val blurb: String) {
    GLASS("Midnight Glass", "Frosted glass over a deep gradient"),
    BRASS("Walnut & Brass", "Walnut grain and engraved brass"),
    NEON("Neon Grid", "Glowing outlines on a dark grid"),
    PAPER("Paper", "Warm paper, ink, one accent"),
    ARCADE("Arcade", "Chunky keys with hard shadows");

    companion object {
        fun fromName(name: String?): RemoteTheme =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: GLASS
    }
}
