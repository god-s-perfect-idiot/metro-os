package com.metro.testlab.env

import com.metro.system.MetroAccentPalette
import com.metro.system.MetroFontScale
import com.metro.system.MetroTypeface

/**
 * What the lab is rendering with right now — either the suite values (Settings app) or the
 * lab's own override.
 */
data class LabEffective(
    val dark: Boolean,
    val accentIndex: Int,
    val typeface: MetroTypeface,
    val fontScale: Float,
)

/**
 * Persisted lab override. When [override] is false the lab follows the suite settings and the
 * remaining fields are ignored (they only seed the next override).
 */
data class LabSettings(
    val override: Boolean = false,
    val dark: Boolean = true,
    val accentIndex: Int = LabEnvironmentLogic.DefaultAccentIndex,
    val typeface: MetroTypeface = MetroTypeface.DEFAULT,
    val fontScale: Float = MetroFontScale.DEFAULT,
) {
    fun toEffective() = LabEffective(dark, accentIndex, typeface, fontScale)

    companion object {
        fun seededFrom(effective: LabEffective) = LabSettings(
            override = true,
            dark = effective.dark,
            accentIndex = effective.accentIndex,
            typeface = effective.typeface,
            fontScale = effective.fontScale,
        )
    }
}

/** Pure helpers — kept free of Android types so they unit-test on the JVM. */
object LabEnvironmentLogic {
    private val palette get() = MetroAccentPalette.all

    /** Index of the WP default accent (cyan) inside [MetroAccentPalette.all]. */
    val DefaultAccentIndex: Int
        get() = palette.indexOfFirst { it.name == MetroAccentPalette.Cyan.name }.coerceAtLeast(0)

    val accentCount: Int get() = palette.size

    /** Wraps around the 20-colour grid. */
    fun wrapAccent(index: Int, delta: Int): Int {
        val n = palette.size
        return ((index + delta) % n + n) % n
    }

    /** Palette index for a packed ARGB colour, or [DefaultAccentIndex] when it is not in the set. */
    fun accentIndexOf(argb: Long): Int {
        val masked = argb and 0xFFFFFFFFL
        val i = palette.indexOfFirst { it.colorArgb == masked }
        return if (i >= 0) i else DefaultAccentIndex
    }

    fun accentName(index: Int): String = palette[index.coerceIn(0, palette.lastIndex)].name

    fun accentHex(index: Int): String = palette[index.coerceIn(0, palette.lastIndex)].hex

    /** Index in [MetroFontScale.STEPS] nearest to [scale]. */
    fun fontScaleStepIndex(scale: Float): Int {
        val steps = MetroFontScale.STEPS
        var best = 0
        var bestDist = Float.MAX_VALUE
        for (i in steps.indices) {
            val d = kotlin.math.abs(steps[i] - scale)
            if (d < bestDist) {
                best = i
                bestDist = d
            }
        }
        return best
    }

    /** Moves [scale] by [delta] suite font-scale steps, clamped to the first / last step. */
    fun stepFontScale(scale: Float, delta: Int): Float {
        val steps = MetroFontScale.STEPS
        val next = (fontScaleStepIndex(scale) + delta).coerceIn(0, steps.lastIndex)
        return steps[next]
    }

    fun describe(effective: LabEffective): String {
        val theme = if (effective.dark) "dark" else "light"
        val name = accentName(effective.accentIndex)
        val hex = accentHex(effective.accentIndex)
        val scale = "%.2f".format(effective.fontScale)
        return "$theme · $name $hex · ${effective.typeface.displayName} · text ${scale}x"
    }
}
