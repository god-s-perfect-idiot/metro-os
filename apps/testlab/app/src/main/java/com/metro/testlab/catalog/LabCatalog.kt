package com.metro.testlab.catalog

import androidx.compose.runtime.Composable
import com.metro.testlab.sections.AppBarSection
import com.metro.testlab.sections.BubblesSection
import com.metro.testlab.sections.ButtonsSection
import com.metro.testlab.sections.ColorsSection
import com.metro.testlab.sections.ContextMenuSection
import com.metro.testlab.sections.DateTimeGapSection
import com.metro.testlab.sections.DialogsSection
import com.metro.testlab.sections.DiagonalFlipSection
import com.metro.testlab.sections.IconsSection
import com.metro.testlab.sections.JumpListSection
import com.metro.testlab.sections.LaunchPivotSection
import com.metro.testlab.sections.ListItemsSection
import com.metro.testlab.sections.ListPickersSection
import com.metro.testlab.sections.LoadingSection
import com.metro.testlab.sections.MultiSelectSection
import com.metro.testlab.sections.PagePivotSection
import com.metro.testlab.sections.PanoramaSection
import com.metro.testlab.sections.PickerScreensSection
import com.metro.testlab.sections.PivotSection
import com.metro.testlab.sections.SettingsListSection
import com.metro.testlab.sections.SlidersSection
import com.metro.testlab.sections.StaggerSection
import com.metro.testlab.sections.SubpageSection
import com.metro.testlab.sections.TextBoxSection
import com.metro.testlab.sections.TileFlipSection
import com.metro.testlab.sections.TileTiltSection
import com.metro.testlab.sections.TilesSection
import com.metro.testlab.sections.TimingSection
import com.metro.testlab.sections.TitleRowSection
import com.metro.testlab.sections.TogglesSection
import com.metro.testlab.sections.ToastsSection
import com.metro.testlab.sections.TypeSection

/**
 * One independently testable page of the lab.
 *
 * [fullScreen] sections own the whole page (pivot / panorama need real height); everything else
 * is hosted in a scrolling column under a page title and a one-line [blurb].
 */
class LabSection(
    val id: String,
    val title: String,
    val blurb: String,
    val fullScreen: Boolean = false,
    val content: @Composable () -> Unit,
)

/** A panorama page — a titled bundle of sections. */
class LabGroup(
    val id: String,
    val title: String,
    val sections: List<LabSection>,
)

object LabCatalog {
    val groups: List<LabGroup> = listOf(
        LabGroup(
            id = "foundations",
            title = "foundations",
            sections = listOf(
                LabSection("type", "typography", "every text role, size and weight", content = { TypeSection() }),
                LabSection("colors", "colours", "theme tokens + 20-colour accent grid", content = { ColorsSection() }),
                LabSection("icons", "icons", "system, media and suite glyphs", content = { IconsSection() }),
                LabSection("timing", "timing", "every MetroTransitions constant", content = { TimingSection() }),
            ),
        ),
        LabGroup(
            id = "controls",
            title = "controls",
            sections = listOf(
                LabSection("buttons", "buttons", "border, circle, media, slot buttons", content = { ButtonsSection() }),
                LabSection("toggles", "toggles", "toggle switch and check box", content = { TogglesSection() }),
                LabSection("sliders", "sliders", "continuous, stepped, bar", content = { SlidersSection() }),
                LabSection("textbox", "text boxes", "focus, password, number, multi-line", content = { TextBoxSection() }),
                LabSection("pickers", "list pickers", "inline-expanding selectors", content = { ListPickersSection() }),
                LabSection("datetime", "date & time", "no toolkit picker yet — gap", content = { DateTimeGapSection() }),
            ),
        ),
        LabGroup(
            id = "popups",
            title = "popups",
            sections = listOf(
                LabSection("dialogs", "dialogs", "message dialog: 1, 2, 3 buttons, content", content = { DialogsSection() }),
                LabSection("toasts", "toasts", "banner durations and replacement", content = { ToastsSection() }),
                LabSection("contextmenu", "context menu", "long-press menu + dim + nudge", content = { ContextMenuSection() }),
                LabSection("multiselect", "multi-select", "full-page checkbox list", content = { MultiSelectSection() }),
                LabSection("jumplist", "jump list", "find-by-letter grid", content = { JumpListSection() }),
                LabSection("pickerscreens", "choosers", "app / icon-pack picker pages", content = { PickerScreensSection() }),
            ),
        ),
        LabGroup(
            id = "lists",
            title = "lists",
            sections = listOf(
                LabSection("listitems", "list items", "every row anatomy and state", content = { ListItemsSection() }),
                LabSection("settings", "settings list", "settings-style page + drill-ins", content = { SettingsListSection() }),
                LabSection("bubbles", "bubbles", "message bubbles + empty state", content = { BubblesSection() }),
            ),
        ),
        LabGroup(
            id = "navigation",
            title = "navigation",
            sections = listOf(
                LabSection("appbar", "app bar", "icons, text buttons, minimized, collapsed", content = { AppBarSection() }),
                LabSection("pivot", "pivot", "full-screen 7-tab pivot", fullScreen = true, content = { PivotSection() }),
                LabSection("titlerow", "title row", "pivot header row in isolation", content = { TitleRowSection() }),
                LabSection("panorama", "panorama", "full-screen hub with brand title", fullScreen = true, content = { PanoramaSection() }),
                LabSection("subpage", "subpages", "drill-in stack with page pivot", content = { SubpageSection() }),
            ),
        ),
        LabGroup(
            id = "motion",
            title = "motion",
            sections = listOf(
                LabSection("tiles", "tiles", "tile sizes, counters, content colour", content = { TilesSection() }),
                LabSection("tilt", "tile tilt", "press tilt (mirrors launcher)", content = { TileTiltSection() }),
                LabSection("flip", "tile flip", "live-tile turnstile (mirrors launcher)", content = { TileFlipSection() }),
                LabSection("pagepivot", "page pivot", "page enter / exit swing", content = { PagePivotSection() }),
                LabSection("stagger", "list stagger", "staggered list enter / exit", content = { StaggerSection() }),
                LabSection("diagflip", "diagonal flip", "jump-list wave", content = { DiagonalFlipSection() }),
                LabSection("launch", "app launch", "splash + disco continuum", content = { LaunchPivotSection() }),
                LabSection("loading", "loading", "dots, screens, biometric", content = { LoadingSection() }),
            ),
        ),
    )

    val allSections: List<LabSection> = groups.flatMap { it.sections }

    fun find(id: String): LabSection? = allSections.firstOrNull { it.id == id }
}
