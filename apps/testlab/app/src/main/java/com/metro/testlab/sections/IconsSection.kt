package com.metro.testlab.sections

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.metro.testlab.ui.LabCaption
import com.metro.testlab.ui.LabEnvReadout
import com.metro.testlab.ui.LabHeader
import com.metro.ui.MetroAppGlyphs
import com.metro.ui.MetroDimens
import com.metro.ui.MetroMediaGlyph
import com.metro.ui.MetroMediaGlyphIcon
import com.metro.ui.MetroSystemIcon
import com.metro.ui.MetroSystemIconType
import com.metro.ui.MetroText
import com.metro.ui.MetroTextStyle
import com.metro.ui.MetroTheme

/** Name → resource for every suite identity glyph the toolkit ships. */
internal fun appGlyphCatalog(): List<Pair<String, Int>> = listOf(
    "Browser" to MetroAppGlyphs.Browser,
    "Notes" to MetroAppGlyphs.Notes,
    "Music" to MetroAppGlyphs.Music,
    "Settings" to MetroAppGlyphs.Settings,
    "Store" to MetroAppGlyphs.Store,
    "Photos" to MetroAppGlyphs.Photos,
    "Camera" to MetroAppGlyphs.Camera,
    "Calendar" to MetroAppGlyphs.Calendar,
    "Mail" to MetroAppGlyphs.Mail,
    "Messaging" to MetroAppGlyphs.Messaging,
    "MessagingUnread" to MetroAppGlyphs.MessagingUnread,
    "People" to MetroAppGlyphs.People,
    "Phone" to MetroAppGlyphs.Phone,
    "Calculator" to MetroAppGlyphs.Calculator,
    "Clock" to MetroAppGlyphs.Clock,
    "Files" to MetroAppGlyphs.Files,
    "Lockscreen" to MetroAppGlyphs.Lockscreen,
    "Shell" to MetroAppGlyphs.Shell,
    "Launcher" to MetroAppGlyphs.Launcher,
    "Keyboard" to MetroAppGlyphs.Keyboard,
    "Hub" to MetroAppGlyphs.Hub,
    "Widgets" to MetroAppGlyphs.Widgets,
    "Conversations" to MetroAppGlyphs.Conversations,
    "News" to MetroAppGlyphs.News,
    "Metron" to MetroAppGlyphs.Metron,
    "Feedback" to MetroAppGlyphs.Feedback,
    "NotificationPhone" to MetroAppGlyphs.NotificationPhone,
    "NotificationMusic" to MetroAppGlyphs.NotificationMusic,
)

@Composable
fun IconsSection() {
    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Every glyph the toolkit ships. All monochrome glyphs take the primary text colour — check them on light and dark.")

        LabHeader("system icons — ${MetroSystemIconType.entries.size} (with circle)")
        Grid(MetroSystemIconType.entries, columns = 4) { type ->
            MetroSystemIcon(type = type, iconSize = 44.dp)
            Caption(type.name)
        }

        LabHeader("system icons — bare glyph (showCircle = false)")
        Grid(MetroSystemIconType.entries.take(20), columns = 4) { type ->
            MetroSystemIcon(type = type, iconSize = 44.dp, showCircle = false)
            Caption(type.name)
        }

        LabHeader("accent-coloured")
        Grid(listOf(MetroSystemIconType.Heart, MetroSystemIconType.Add, MetroSystemIconType.Check, MetroSystemIconType.Refresh), columns = 4) { type ->
            MetroSystemIcon(type = type, iconSize = 44.dp, color = MetroTheme.colors.accent)
            Caption(type.name)
        }

        LabHeader("media glyphs — ${MetroMediaGlyph.entries.size}")
        Grid(MetroMediaGlyph.entries, columns = 4) { glyph ->
            MetroMediaGlyphIcon(glyph = glyph, glyphSize = 32.dp)
            Caption(glyph.name)
        }

        LabHeader("suite app glyphs")
        LabCaption("White-on-transparent tile art; drawn here on the accent colour, the way Start shows them.")
        Grid(appGlyphCatalog(), columns = 4) { (name, res) ->
            Image(
                painter = painterResource(res),
                contentDescription = name,
                modifier = Modifier
                    .size(60.dp)
                    .background(MetroTheme.colors.accent),
            )
            Caption(name)
        }
    }
}

@Composable
private fun <T> Grid(
    items: List<T>,
    columns: Int,
    cell: @Composable androidx.compose.foundation.layout.ColumnScope.(T) -> Unit,
) {
    items.chunked(columns).forEach { row ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            row.forEach { item ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) { cell(item) }
            }
            repeat(columns - row.size) { Column(modifier = Modifier.weight(1f)) {} }
        }
    }
}

@Composable
private fun Caption(text: String) {
    MetroText(
        text = text,
        style = MetroTextStyle.AppBarIconHint,
        color = MetroTheme.colors.secondaryText,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 4.dp),
    )
}
