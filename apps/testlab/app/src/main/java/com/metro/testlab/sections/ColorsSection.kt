package com.metro.testlab.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.metro.system.MetroAccentPalette
import com.metro.testlab.env.LocalLabEnvironment
import com.metro.testlab.ui.LabCaption
import com.metro.testlab.ui.LabEnvReadout
import com.metro.testlab.ui.LabHeader
import com.metro.testlab.ui.LabSpecimen
import com.metro.testlab.ui.LocalLabToast
import com.metro.ui.MetroBorderButton
import com.metro.ui.MetroColors
import com.metro.ui.MetroDimens
import com.metro.ui.MetroLetterTile
import com.metro.ui.MetroLoadingDots
import com.metro.ui.MetroShowingLabel
import com.metro.ui.MetroSlider
import com.metro.ui.MetroText
import com.metro.ui.MetroTextStyle
import com.metro.ui.MetroTheme
import com.metro.ui.MetroToggleSwitch
import com.metro.ui.metroClickable

@Composable
fun ColorsSection() {
    val env = LocalLabEnvironment.current
    val toast = LocalLabToast.current
    val colors = MetroTheme.colors

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Theme tokens as resolved right now. Hex values are read from the live theme, not hard-coded.")

        LabHeader("theme tokens")
        Swatch("background", colors.background)
        Swatch("secondarySurface", colors.secondarySurface)
        Swatch("primaryText", colors.primaryText)
        Swatch("secondaryText", colors.secondaryText)
        Swatch("accent", colors.accent)
        Swatch("chromeBackground (80% over bg)", colors.chromeBackground)

        LabHeader("accent palette — tap to apply")
        LabCaption("WP8/8.1 20-colour grid. The \"Aa\" uses MetroColors.tileContentColor — lime / yellow / amber should flip to black.")
        val palette = MetroAccentPalette.all
        palette.chunked(4).forEachIndexed { row, chunk ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                chunk.forEachIndexed { col, option ->
                    val index = row * 4 + col
                    val fill = Color(option.colorArgb)
                    val selected = env.effective.accentIndex == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .background(fill, RectangleShape)
                            .then(
                                if (selected) {
                                    Modifier.border(3.dp, MetroTheme.colors.primaryText, RectangleShape)
                                } else {
                                    Modifier
                                },
                            )
                            .metroClickable {
                                env.setAccent(index)
                                toast.show("accent: ${option.name} ${option.hex}")
                            }
                            .padding(6.dp),
                    ) {
                        MetroText(
                            text = "Aa",
                            style = MetroTextStyle.Body,
                            color = MetroColors.tileContentColor(fill),
                            modifier = Modifier.align(Alignment.TopStart),
                        )
                        MetroText(
                            text = option.name,
                            style = MetroTextStyle.AppBarIconHint,
                            color = MetroColors.tileContentColor(fill),
                            modifier = Modifier.align(Alignment.BottomStart),
                        )
                    }
                }
            }
        }

        LabHeader("where the accent shows up")
        LabCaption("scope.md §2: pivot headers (selected), progress, toggles (on), links, active app-bar icons. Change the accent above and confirm every row follows.")

        var on by remember { mutableStateOf(true) }
        LabSpecimen("toggle — on state") {
            MetroToggleSwitch(checked = on, onCheckedChange = { on = it }, label = "accent fill")
        }
        var slider by remember { mutableFloatStateOf(0.6f) }
        LabSpecimen("slider — filled track") {
            MetroSlider(value = slider, onValueChange = { slider = it })
        }
        LabSpecimen("progress — loading dots") {
            MetroLoadingDots()
        }
        LabSpecimen("link / filter label") {
            MetroShowingLabel(label = "showing all", onClick = { toast.show("showing label tapped") })
        }
        LabSpecimen("letter tiles — active vs inactive") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetroLetterTile(letter = 'a', enabled = true)
                MetroLetterTile(letter = 'b', enabled = false)
                MetroLetterTile(letter = '#', enabled = true)
            }
        }
        LabSpecimen("never pure black / white tile on its own theme") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier
                        .size(60.dp)
                        .background(MetroTheme.colors.accent),
                )
                Box(
                    Modifier
                        .size(60.dp)
                        .background(MetroTheme.colors.secondarySurface),
                )
            }
        }

        LabHeader("contrast")
        val ratio = contrastRatio(colors.secondaryText, colors.background)
        LabCaption("secondaryText on background: ${"%.2f".format(ratio)}:1 (scope.md wants ≥ 4.5:1 for body text)")
        MetroBorderButton(
            text = "reset to suite theme",
            onClick = {
                env.reset()
                toast.show("following suite settings")
            },
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 8.dp),
        )
        Box(Modifier.height(8.dp))
    }
}

@Composable
private fun Swatch(name: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(color, RectangleShape)
                .border(1.dp, MetroTheme.colors.secondaryText, RectangleShape),
        )
        Column {
            MetroText(text = name, style = MetroTextStyle.ListItemSubtitle)
            MetroText(
                text = colorHex(color),
                style = MetroTextStyle.ListItemSubtitle,
                color = MetroTheme.colors.secondaryText,
            )
        }
    }
}

internal fun colorHex(color: Color): String {
    val argb = color.toArgb()
    val a = (argb ushr 24) and 0xFF
    val rgb = argb and 0xFFFFFF
    return if (a == 0xFF) {
        "#%06X".format(rgb)
    } else {
        "#%06X @ %d%%".format(rgb, (a * 100f / 255f).toInt())
    }
}

/** WCAG relative-luminance contrast ratio. */
internal fun contrastRatio(a: Color, b: Color): Float {
    fun lin(c: Float) = if (c <= 0.03928f) c / 12.92f else Math.pow(((c + 0.055f) / 1.055f).toDouble(), 2.4).toFloat()
    fun lum(c: Color) = 0.2126f * lin(c.red) + 0.7152f * lin(c.green) + 0.0722f * lin(c.blue)
    val l1 = lum(a)
    val l2 = lum(b)
    val hi = maxOf(l1, l2)
    val lo = minOf(l1, l2)
    return (hi + 0.05f) / (lo + 0.05f)
}