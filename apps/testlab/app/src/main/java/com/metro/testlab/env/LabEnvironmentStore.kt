package com.metro.testlab.env

import android.content.Context
import androidx.core.content.edit
import com.metro.system.MetroFontScale
import com.metro.system.MetroTypeface

/**
 * App-private persistence for the lab's theme override. Deliberately NOT [com.metro.system.MetroPreferences]:
 * the lab must never write suite-wide theme state.
 */
class LabEnvironmentStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("testlab_environment", Context.MODE_PRIVATE)

    fun load(): LabSettings = LabSettings(
        override = prefs.getBoolean(KEY_OVERRIDE, false),
        dark = prefs.getBoolean(KEY_DARK, true),
        accentIndex = prefs.getInt(KEY_ACCENT, LabEnvironmentLogic.DefaultAccentIndex)
            .coerceIn(0, LabEnvironmentLogic.accentCount - 1),
        typeface = MetroTypeface.fromStorage(prefs.getString(KEY_TYPEFACE, null)),
        fontScale = MetroFontScale.coerceToStep(prefs.getFloat(KEY_FONT_SCALE, MetroFontScale.DEFAULT)),
    )

    fun save(settings: LabSettings) {
        prefs.edit {
            putBoolean(KEY_OVERRIDE, settings.override)
            putBoolean(KEY_DARK, settings.dark)
            putInt(KEY_ACCENT, settings.accentIndex)
            putString(KEY_TYPEFACE, settings.typeface.storageValue)
            putFloat(KEY_FONT_SCALE, settings.fontScale)
        }
    }

    private companion object {
        const val KEY_OVERRIDE = "override"
        const val KEY_DARK = "dark"
        const val KEY_ACCENT = "accent_index"
        const val KEY_TYPEFACE = "typeface"
        const val KEY_FONT_SCALE = "font_scale"
    }
}
