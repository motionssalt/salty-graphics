package com.motionssalt.saltygraphics

import android.content.Context
import com.motionssalt.saltygraphics.uikit.controls.SaltySwatchPersistence

/** W8: stores the saved colour presets as a comma-separated list of unsigned ARGB longs. */
class SharedPrefsSwatchPersistence(context: Context) : SaltySwatchPersistence {
    private val prefs = context.getSharedPreferences("salty_swatches", Context.MODE_PRIVATE)
    override fun load(): List<Long> =
        prefs.getString("colors", "").orEmpty().split(',').mapNotNull { it.trim().toLongOrNull() }
    override fun save(colors: List<Long>) {
        prefs.edit().putString("colors", colors.joinToString(",")).apply()
    }
}
