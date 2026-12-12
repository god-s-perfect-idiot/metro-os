package com.metro.testlab.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metro.testlab.ui.LabCaption
import com.metro.testlab.ui.LabEnvReadout
import com.metro.testlab.ui.LabHeader
import com.metro.testlab.ui.LabSpecimen
import com.metro.testlab.ui.LocalLabToast
import com.metro.ui.MetroAppSlotButton
import com.metro.ui.MetroAppGlyphs
import com.metro.ui.MetroBorderButton
import com.metro.ui.MetroCircleIconButton
import com.metro.ui.MetroColors
import com.metro.ui.MetroDimens
import com.metro.ui.MetroListItem
import com.metro.ui.MetroMediaGlyph
import com.metro.ui.MetroMediaGlyphButton
import com.metro.ui.MetroMediaTransportButton
import com.metro.ui.MetroShowingLabel
import com.metro.ui.MetroSystemIconType
import com.metro.ui.MetroTheme

@Composable
fun ButtonsSection() {
    val toast = LocalLabToast.current
    var taps by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Taps so far: $taps. Square family = 0dp corners; circles only for icon buttons.")

        LabHeader("border text button")
        LabSpecimen("rest — hugs label, flush left, 2dp square border") {
            MetroBorderButton(text = "sign in", onClick = { taps++ })
        }
        LabSpecimen("pressed — hold it: 20% foreground wash, no ripple") {
            MetroBorderButton(text = "hold me", onClick = { taps++ })
        }
        LabSpecimen("disabled — 40% alpha, no response") {
            MetroBorderButton(text = "unavailable", onClick = { taps += 100 }, enabled = false)
        }
        LabSpecimen("long label — must grow, never stretch to full width") {
            MetroBorderButton(text = "a rather long button label", onClick = { taps++ })
        }
        LabSpecimen("side by side") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetroBorderButton(text = "accept", onClick = { taps++ })
                MetroBorderButton(text = "decline", onClick = { taps++ })
            }
        }

        LabHeader("circle icon button")
        LabSpecimen("MetroCircleIconButton — outline ring, filled press circle") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                MetroCircleIconButton(type = MetroSystemIconType.Add, onClick = { taps++ }, contentDescription = "add")
                MetroCircleIconButton(type = MetroSystemIconType.Search, onClick = { taps++ }, contentDescription = "search")
                MetroCircleIconButton(type = MetroSystemIconType.Share, onClick = { taps++ }, contentDescription = "share")
                MetroCircleIconButton(
                    type = MetroSystemIconType.Delete,
                    onClick = { taps += 100 },
                    enabled = false,
                    contentDescription = "delete (disabled)",
                )
            }
        }
        LabSpecimen("filled background variant") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetroCircleIconButton(
                    type = MetroSystemIconType.Check,
                    onClick = { taps++ },
                    backgroundColor = MetroTheme.colors.accent,
                    color = MetroColors.tileContentColor(MetroTheme.colors.accent),
                    contentDescription = "confirm",
                )
            }
        }

        LabHeader("media transport")
        LabSpecimen("MetroMediaTransportButton — ring + glyph") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                MetroMediaTransportButton(
                    type = MetroSystemIconType.Previous,
                    onClick = { taps++ },
                    contentDescription = "previous",
                )
                MetroMediaTransportButton(
                    type = MetroSystemIconType.Play,
                    onClick = { taps++ },
                    contentDescription = "play",
                )
                MetroMediaTransportButton(
                    glyph = MetroMediaGlyph.Next,
                    onClick = { taps++ },
                    contentDescription = "next",
                )
            }
        }
        LabSpecimen("MetroMediaGlyphButton — bare glyph (shuffle / repeat / queue)") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetroMediaGlyphButton(glyph = MetroMediaGlyph.Shuffle, onClick = { taps++ }, contentDescription = "shuffle")
                MetroMediaGlyphButton(glyph = MetroMediaGlyph.Repeat, onClick = { taps++ }, contentDescription = "repeat")
                MetroMediaGlyphButton(glyph = MetroMediaGlyph.RepeatOne, onClick = { taps++ }, contentDescription = "repeat one")
                MetroMediaGlyphButton(glyph = MetroMediaGlyph.Queue, onClick = { taps++ }, contentDescription = "queue")
            }
        }

        LabHeader("app slot")
        LabSpecimen("MetroAppSlotButton — empty (plus) / glyph / disabled") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetroAppSlotButton(onClick = { toast.show("empty slot tapped") }, contentDescription = "empty slot")
                MetroAppSlotButton(
                    onClick = { toast.show("music slot tapped") },
                    iconResId = MetroAppGlyphs.Music,
                    contentDescription = "music slot",
                )
                MetroAppSlotButton(
                    onClick = { taps += 100 },
                    iconResId = MetroAppGlyphs.Calendar,
                    enabled = false,
                    contentDescription = "disabled slot",
                )
            }
        }

        LabHeader("text-row tap (press nudge)")
        LabCaption("Rows nudge ~6dp down-left on press and ease back in ~90ms; onClick fires immediately. No ripple, no wash.")
        MetroShowingLabel(
            label = "showing all",
            onClick = { taps++ },
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 8.dp),
        )
        MetroListItem(
            title = "list row",
            subtitle = "press and hold to see the nudge",
            onClick = { taps++ },
        )
        MetroListItem(
            title = "disabled row",
            subtitle = "secondary colour, no nudge",
            enabled = false,
            onClick = { taps += 100 },
        )
    }
}
