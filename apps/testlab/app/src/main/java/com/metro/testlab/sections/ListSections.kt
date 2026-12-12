package com.metro.testlab.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metro.testlab.ui.LabButtonRow
import com.metro.testlab.ui.LabCaption
import com.metro.testlab.ui.LabEnvReadout
import com.metro.testlab.ui.LabHeader
import com.metro.testlab.ui.LocalLabNav
import com.metro.testlab.ui.LocalLabOverlay
import com.metro.testlab.ui.LocalLabToast
import com.metro.ui.MetroAppPickerEntry
import com.metro.ui.MetroAppPickerScreen
import com.metro.ui.MetroDimens
import com.metro.ui.MetroEmptyState
import com.metro.ui.MetroIconPackPickerScreen
import com.metro.ui.MetroLetterTile
import com.metro.ui.MetroListItem
import com.metro.ui.MetroListPicker
import com.metro.ui.MetroMessageBubble
import com.metro.ui.MetroMessageBubbleKind
import com.metro.ui.MetroShowingLabel
import com.metro.ui.MetroSystemIcon
import com.metro.ui.MetroSystemIconType
import com.metro.ui.MetroText
import com.metro.ui.MetroTextStyle
import com.metro.ui.MetroTheme
import com.metro.ui.MetroToggleSwitch
import com.metro.ui.metroIncomingBubbleColor
import com.metro.ui.metroOutgoingBubbleColor

@Composable
fun ListItemsSection() {
    val toast = LocalLabToast.current
    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("MetroListItem: 76dp one-line / 90dp two-line minimums, 12dp margins. Press-and-hold shows the 6dp nudge (no ripple).")

        LabHeader("one line")
        MetroListItem(title = "single line title", onClick = { toast.show("one line") })
        LabHeader("two lines")
        MetroListItem(title = "title", subtitle = "secondary line in 60% foreground", onClick = { toast.show("two lines") })
        LabHeader("long text — wraps, never clips silently")
        MetroListItem(
            title = "a title that is far longer than a phone screen is wide, to confirm wrapping",
            subtitle = "and the subtitle is also verbose to check that two long lines keep their rhythm and spacing",
            onClick = {},
        )
        LabHeader("leading + trailing")
        MetroListItem(
            title = "with icons",
            subtitle = "leading glyph, trailing chevron",
            leading = { MetroSystemIcon(type = MetroSystemIconType.Folder, iconSize = 40.dp) },
            trailing = { MetroSystemIcon(type = MetroSystemIconType.ChevronRight, iconSize = 32.dp, showCircle = false) },
            onClick = { toast.show("icons row") },
        )
        MetroListItem(
            title = "letter tile leading",
            subtitle = "contact style",
            leading = { MetroLetterTile(letter = 'a') },
            onClick = {},
        )
        LabHeader("trailing control")
        var on by remember { mutableStateOf(true) }
        MetroListItem(
            title = "airplane mode",
            subtitle = "row with a toggle",
            trailing = { MetroToggleSwitch(checked = on, onCheckedChange = { on = it }, showStatus = false) },
        )
        LabHeader("accent title")
        MetroListItem(title = "selected row", titleColor = MetroTheme.colors.accent, onClick = {})
        LabHeader("disabled")
        MetroListItem(title = "disabled row", subtitle = "no nudge, dimmed", enabled = false, onClick = {})
        LabHeader("single-line clamp")
        MetroListItem(
            title = "singleLine = true truncates a very long title instead of wrapping to multiple lines",
            singleLine = true,
            onClick = {},
        )

        LabHeader("letter tiles")
        Row(
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf('a', 'b', 'z', '#').forEach { MetroLetterTile(letter = it, onClick = { toast.show("tile $it") }) }
            MetroLetterTile(letter = 'q', enabled = false)
        }

        LabHeader("showing label")
        MetroShowingLabel(
            label = "showing all",
            onClick = { toast.show("filter") },
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )
    }
}

/** Settings-style list: header, rows, toggles, pickers, drill-ins. */
@Composable
fun SettingsListSection() {
    val nav = LocalLabNav.current
    var wifi by remember { mutableStateOf(true) }
    var bt by remember { mutableStateOf(false) }
    var timeout by remember { mutableIntStateOf(1) }

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Real Settings anatomy (the page header above is the same MetroSettingsHeader): label-over-value rows, toggles, a picker and drill-ins.")

        MetroToggleSwitch(
            checked = wifi,
            onCheckedChange = { wifi = it },
            label = "auto-brightness",
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 8.dp),
        )
        MetroToggleSwitch(
            checked = bt,
            onCheckedChange = { bt = it },
            label = "adaptive colour",
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 8.dp),
        )
        MetroListPicker(
            options = listOf("30 seconds", "1 minute", "5 minutes", "never"),
            selectedOptionIndex = timeout,
            onSelectOption = { timeout = it },
            label = "screen times out after",
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 8.dp),
        )
        MetroListItem(
            title = "brightness",
            twoLineMinHeight = 76.dp,
            subtitle = "automatic",
            onClick = { nav.openDetail("settings", "brightness", 1) },
        )
        MetroListItem(
            title = "rotation lock",
            twoLineMinHeight = 76.dp,
            subtitle = "off",
            onClick = { nav.openDetail("settings", "rotation lock", 1) },
        )
        MetroListItem(
            title = "about",
            twoLineMinHeight = 76.dp,
            subtitle = "version 1.0.0",
            onClick = { nav.openDetail("settings", "about", 1) },
        )
    }
}

@Composable
fun SettingsDetailPage(title: String) {
    var on by remember { mutableStateOf(true) }
    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Settings drill-in for “$title”. It entered through MetroSubpageHost.")
        MetroToggleSwitch(
            checked = on,
            onCheckedChange = { on = it },
            label = title,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 12.dp),
        )
    }
}

@Composable
fun PickerScreensSection() {
    val overlay = LocalLabOverlay.current
    val toast = LocalLabToast.current
    val apps = remember {
        listOf(
            MetroAppPickerEntry(null, "none"),
            MetroAppPickerEntry("com.metro.music", "music"),
            MetroAppPickerEntry("com.metro.camera", "camera"),
            MetroAppPickerEntry("com.metro.clock", "clock"),
            MetroAppPickerEntry("com.metro.notes", "notes"),
        )
    }
    var chosen by remember { mutableStateOf<String?>(null) }
    var pack by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Full-page choosers. Selected row = accent. Tapping a row returns the choice; Back dismisses.")
        LabHeader("choose an app")
        LabCaption("selected: ${chosen ?: "none"}")
        LabButtonRow(
            "open app picker" to {
                overlay.show {
                    MetroAppPickerScreen(
                        apps = apps,
                        selectedPackageName = chosen,
                        onSelected = { chosen = it; overlay.hide(); toast.show("picked ${it ?: "none"}") },
                        onBack = { overlay.hide() },
                    )
                }
            },
        )
        LabHeader("choose an icon pack")
        LabCaption("selected: ${pack ?: "default"}")
        LabButtonRow(
            "open icon pack picker" to {
                overlay.show {
                    MetroIconPackPickerScreen(
                        packs = listOf(
                            MetroAppPickerEntry(null, "metro default"),
                            MetroAppPickerEntry("com.example.pack.a", "sample pack a"),
                            MetroAppPickerEntry("com.example.pack.b", "sample pack b"),
                        ),
                        selectedPackageName = pack,
                        onSelected = { pack = it; overlay.hide(); toast.show("pack ${it ?: "default"}") },
                        onBack = { overlay.hide() },
                    )
                }
            },
        )
    }
}

@Composable
fun BubblesSection() {
    val accent = MetroTheme.colors.accent
    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Messaging bubbles: square body, notched tail. Outgoing = accent-derived, incoming = neutral-derived.")
        LabHeader("conversation")
        Column(
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MetroMessageBubble(kind = MetroMessageBubbleKind.Incoming, color = metroIncomingBubbleColor(accent)) {
                BubbleText("hey, is the test lab ready?")
            }
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                MetroMessageBubble(kind = MetroMessageBubbleKind.Outgoing, color = metroOutgoingBubbleColor(accent)) {
                    BubbleText("yes — every control is in it")
                }
            }
            MetroMessageBubble(kind = MetroMessageBubbleKind.Incoming, color = metroIncomingBubbleColor(accent)) {
                BubbleText("a much longer message that definitely needs to wrap over several lines so that we can check how the bubble grows and where the tail ends up")
            }
        }
        LabHeader("empty state")
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
            MetroEmptyState(message = "nothing here yet")
        }
    }
}

@Composable
private fun BubbleText(text: String) {
    MetroText(
        text = text,
        style = MetroTextStyle.Body,
        modifier = Modifier.padding(12.dp),
    )
}