package com.metro.testlab.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metro.testlab.env.LabEnvironmentLogic
import com.metro.testlab.env.LocalLabEnvironment
import com.metro.ui.MetroBorderButton
import com.metro.ui.MetroDimens
import com.metro.ui.MetroText
import com.metro.ui.MetroTextStyle
import com.metro.ui.MetroTheme
import com.metro.ui.MetroToastController

/** Full-page overlay slot (jump list, multi-select, …) hosted above the section content. */
@Stable
class LabOverlay {
    var content: (@Composable () -> Unit)? by mutableStateOf(null)
        private set

    fun show(content: @Composable () -> Unit) {
        this.content = content
    }

    fun hide() {
        content = null
    }
}

/** Pushes a drill-in page owned by a section (settings detail, subpage depth test). */
fun interface LabNav {
    fun openDetail(sectionId: String, title: String, depth: Int)
}

val LocalLabToast = staticCompositionLocalOf<MetroToastController> {
    error("LocalLabToast not provided")
}

val LocalLabOverlay = staticCompositionLocalOf<LabOverlay> {
    error("LocalLabOverlay not provided")
}

val LocalLabNav = staticCompositionLocalOf<LabNav> {
    error("LocalLabNav not provided")
}

/** Bumped by the app bar's replay icon; sections key their animations on it. */
val LocalLabReplay = staticCompositionLocalOf { 0 }

/** Accent section header inside a demo page. */
@Composable
fun LabHeader(text: String, modifier: Modifier = Modifier) {
    MetroText(
        text = text,
        style = MetroTextStyle.SectionHeader,
        color = MetroTheme.colors.accent,
        modifier = modifier.padding(
            start = MetroDimens.ScreenHorizontalMargin,
            end = MetroDimens.ScreenHorizontalMargin,
            top = 20.dp,
            bottom = 6.dp,
        ),
    )
}

/** Small secondary caption — what a specimen is / what to look for. */
@Composable
fun LabCaption(text: String, modifier: Modifier = Modifier) {
    MetroText(
        text = text,
        style = MetroTextStyle.ListItemSubtitle,
        color = MetroTheme.colors.secondaryText,
        modifier = modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
    )
}

/** Labelled specimen block: caption above, live control below. */
@Composable
fun LabSpecimen(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        LabCaption(label)
        Column(
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
            content = content,
        )
    }
}

/** Single flush-left row of border buttons. */
@Composable
fun LabButtonRow(
    vararg actions: Pair<String, () -> Unit>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        actions.forEach { (label, onClick) ->
            MetroBorderButton(text = label, onClick = onClick)
        }
    }
}

/** One-line readout of the theme tokens currently applied — shown at the top of every demo. */
@Composable
fun LabEnvReadout(modifier: Modifier = Modifier) {
    val env = LocalLabEnvironment.current
    val source = if (env.followsSuite) "suite" else "lab override"
    LabCaption(
        text = LabEnvironmentLogic.describe(env.effective) + " · $source",
        modifier = modifier.padding(top = 2.dp, bottom = 4.dp),
    )
}
