package com.metro.testlab.env

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat
import com.metro.system.MetroAccentPalette
import com.metro.system.MetroTypeface
import com.metro.ui.MetroColors
import com.metro.ui.MetroTheme
import com.metro.ui.metroFontFamilyFor

/**
 * Handle to the lab's theme controls. Every setter switches the lab into **override** mode,
 * seeding the other fields from whatever the suite is currently rendering, so changing one
 * knob never silently resets the rest.
 */
@Stable
class LabEnvironment internal constructor(
    val settings: LabSettings,
    /** What the suite (Settings app) is currently providing. */
    val system: LabEffective,
    /** What the lab is actually rendering. */
    val effective: LabEffective,
    private val onChange: (LabSettings) -> Unit,
) {
    val followsSuite: Boolean get() = !settings.override

    fun followSuite(follow: Boolean) {
        if (follow) {
            onChange(settings.copy(override = false))
        } else {
            onChange(LabSettings.seededFrom(effective))
        }
    }

    fun setDark(dark: Boolean) = edit { copy(dark = dark) }

    fun toggleDark() = edit { copy(dark = !dark) }

    fun setAccent(index: Int) = edit { copy(accentIndex = index) }

    fun stepAccent(delta: Int) = edit {
        copy(accentIndex = LabEnvironmentLogic.wrapAccent(accentIndex, delta))
    }

    fun setTypeface(typeface: MetroTypeface) = edit { copy(typeface = typeface) }

    fun setFontScale(scale: Float) = edit { copy(fontScale = scale) }

    fun stepFontScale(delta: Int) = edit {
        copy(fontScale = LabEnvironmentLogic.stepFontScale(fontScale, delta))
    }

    /** Drops the override and returns to suite values. */
    fun reset() = onChange(LabSettings())

    private fun edit(transform: LabSettings.() -> LabSettings) {
        val base = if (settings.override) settings else LabSettings.seededFrom(system)
        onChange(base.transform().copy(override = true))
    }
}

val LocalLabEnvironment = staticCompositionLocalOf<LabEnvironment> {
    error("LabEnvironment not provided — wrap content in LabThemeHost")
}

/**
 * Sits **inside** [com.metro.ui.MetroSystemTheme]: captures what the suite provides, then
 * (optionally) overrides theme / accent / typeface / font scale for the whole lab.
 */
@Composable
fun LabThemeHost(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { LabEnvironmentStore(context) }
    var settings by remember { mutableStateOf(store.load()) }

    val colors = MetroTheme.colors
    val fontFamily = MetroTheme.fontFamily
    val baseDensity = LocalDensity.current
    val system = LabEffective(
        dark = colors.background == MetroColors.DarkBackground,
        accentIndex = LabEnvironmentLogic.accentIndexOf(colors.accent.toArgb().toLong()),
        typeface = MetroTypeface.entries.firstOrNull { metroFontFamilyFor(it) == fontFamily }
            ?: MetroTypeface.DEFAULT,
        fontScale = baseDensity.fontScale,
    )
    val effective = if (settings.override) settings.toEffective() else system

    val environment = LabEnvironment(
        settings = settings,
        system = system,
        effective = effective,
        onChange = {
            settings = it
            store.save(it)
        },
    )

    // Light theme needs dark status icons; the overlay tray is not present when run standalone.
    val view = LocalView.current
    DisposableEffect(effective.dark) {
        val window = view.context.findActivity()?.window
        if (window != null) {
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !effective.dark
        }
        onDispose { }
    }

    CompositionLocalProvider(LocalLabEnvironment provides environment) {
        if (settings.override) {
            val accent = Color(MetroAccentPalette.all[settings.accentIndex].colorArgb)
            val density = remember(baseDensity.density, settings.fontScale) {
                Density(density = baseDensity.density, fontScale = settings.fontScale)
            }
            CompositionLocalProvider(LocalDensity provides density) {
                MetroTheme(
                    darkTheme = settings.dark,
                    accent = accent,
                    fontFamily = metroFontFamilyFor(settings.typeface),
                    content = content,
                )
            }
        } else {
            content()
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
