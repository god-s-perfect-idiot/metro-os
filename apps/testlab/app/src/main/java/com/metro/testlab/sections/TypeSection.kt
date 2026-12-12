package com.metro.testlab.sections

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metro.testlab.ui.LabCaption
import com.metro.testlab.ui.LabEnvReadout
import com.metro.testlab.ui.LabHeader
import com.metro.ui.MetroAppTitle
import com.metro.ui.MetroDimens
import com.metro.ui.MetroPageHeader
import com.metro.ui.MetroText
import com.metro.ui.MetroTextStyle
import com.metro.ui.MetroTheme

/** scope.md §1 — smallest size allowed in interactive UI. */
internal const val MinBodySp = 15f

/** Role → "56sp Light" style description used by the type table (and its tests). */
internal fun describeTextStyle(style: MetroTextStyle): String {
    val ts = style.toTextStyle()
    val weight = when (ts.fontWeight?.weight) {
        FontWeight.Thin.weight -> "Thin"
        FontWeight.ExtraLight.weight -> "ExtraLight"
        FontWeight.Light.weight -> "Light"
        FontWeight.Normal.weight -> "Regular"
        FontWeight.Medium.weight -> "Medium"
        FontWeight.SemiBold.weight -> "SemiBold"
        FontWeight.Bold.weight -> "Bold"
        FontWeight.ExtraBold.weight -> "ExtraBold"
        FontWeight.Black.weight -> "Black"
        else -> "?"
    }
    return "${ts.fontSize.value.toInt()}sp / ${ts.lineHeight.value.toInt()}sp $weight"
}

/** Roles whose size is below the scope.md 15sp floor (informational — flagged in the UI). */
internal fun stylesBelowFloor(): List<MetroTextStyle> =
    MetroTextStyle.entries.filter { it.toTextStyle().fontSize.value < MinBodySp }

@Composable
fun TypeSection() {
    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Every MetroTextStyle role, rendered live. The size / weight shown is read from the style, the sample is drawn with it — compare the two.")

        val below = stylesBelowFloor()
        if (below.isNotEmpty()) {
            LabHeader("below the 15sp floor")
            LabCaption(
                below.joinToString(" · ") { "${it.name} ${it.toTextStyle().fontSize.value.toInt()}sp" } +
                    " — scope.md §1 sets 15sp as the minimum for interactive text.",
            )
        }

        LabCaption("DialogBody (16sp) is overlay-chrome only (toasts, volume HUD, tray). Page content — including permission rows — uses ListItemTitle 24sp / ListItemSubtitle 18sp.")

        LabHeader("roles")
        MetroTextStyle.entries.forEach { style ->
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                LabCaption("${style.name} · ${describeTextStyle(style)}")
                MetroText(
                    text = sampleFor(style),
                    style = style,
                    modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
                )
            }
        }

        LabHeader("composed headers")
        LabCaption("MetroAppTitle — ALL CAPS overline, owns the 12dp start inset")
        MetroAppTitle(title = "test lab")
        LabCaption("MetroPageHeader — 64sp, 98dp region, flush left")
        MetroPageHeader(title = "page title")

        LabHeader("overflow rules")
        LabCaption("Page / hub / pivot titles never wrap or ellipsize — they run off the screen edge.")
        MetroText(
            text = "an extremely long page title that must not wrap",
            style = MetroTextStyle.PageTitle,
            modifier = Modifier.padding(start = MetroDimens.ScreenHorizontalMargin),
        )

        LabHeader("colours on this theme")
        MetroText(
            text = "primary text",
            style = MetroTextStyle.ListItemTitle,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )
        MetroText(
            text = "secondary text (60% foreground)",
            style = MetroTextStyle.ListItemTitle,
            color = MetroTheme.colors.secondaryText,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )
        MetroText(
            text = "accent text (links / selected headers)",
            style = MetroTextStyle.ListItemTitle,
            color = MetroTheme.colors.accent,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )
    }
}

private fun sampleFor(style: MetroTextStyle): String = when (style) {
    MetroTextStyle.PageTitle -> "settings"
    MetroTextStyle.HubTitle -> "hub title"
    MetroTextStyle.PivotTab -> "pivot tab"
    MetroTextStyle.AppTitle -> "APP TITLE"
    MetroTextStyle.HubLink -> "hub link"
    MetroTextStyle.SectionHeader -> "section header"
    MetroTextStyle.AppBarIconHint -> "add new"
    else -> "The quick brown fox jumps over the lazy dog"
}
