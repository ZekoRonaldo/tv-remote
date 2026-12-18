package com.personal.samsungirremote.data

import android.content.Context

class CatalogRepository(private val context: Context) {

    /** Loads assets/ir_codes.json. Failure is reported, never swallowed. */
    fun load(): Result<Catalog> = runCatching {
        val text = context.assets.open("ir_codes.json").bufferedReader().use { it.readText() }
        CodeCatalogParser.parse(text)
    }
}
