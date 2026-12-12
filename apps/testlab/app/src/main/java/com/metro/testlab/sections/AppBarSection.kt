package com.metro.testlab.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.metro.testlab.ui.LabCaption
import com.metro.testlab.ui.LabEnvReadout
import com.metro.testlab.ui.LabHeader
import com.metro.testlab.ui.LocalLabToast
import com.metro.ui.MetroAppBar
import com.metro.ui.MetroAppBarIcon
import com.metro.ui.MetroAppBarMenuItem
import com.metro.ui.MetroAppBarTextButton
import com.metro.ui.MetroBorderButton
import com.metro.ui.MetroDimens
import com.metro.ui.MetroSystemIconType
import com.metro.ui.MetroTheme
import com.metro.ui.MetroToggleSwitch

private enum class BarContent { Icons, TextButtons, Mixed }

@Composable
fun AppBarSection() {
    val toast = LocalLabToast.current
    var minimized by remember { mutableStateOf(false) }
    var fullyCollapsed by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(true) }
    var withMenu by remember { mutableStateOf(true) }
    var disabledIcon by remember { mutableStateOf(false) }
    var content by remember { mutableStateOf(BarContent.Icons) }
    var enterKey by remember { mutableIntStateOf(0) }
    var iconCount by remember { mutableIntStateOf(3) }

    val allIcons = listOf(
        MetroSystemIconType.Add to "add",
        MetroSystemIconType.Search to "search",
        MetroSystemIconType.Refresh to "refresh",
        MetroSystemIconType.Share to "share",
    )

    // Mixed (icons + text buttons) is only legal when fully collapsed — see MetroAppBar docs.
    val effectiveCollapsed = fullyCollapsed || content == BarContent.Mixed
    val icons = if (content == BarContent.TextButtons) {
        emptyList()
    } else {
        allIcons.take(iconCount).mapIndexed { i, (type, label) ->
            MetroAppBarIcon(
                type = type,
                label = label,
                enabled = !(disabledIcon && i == 1),
                onClick = { toast.show("$label tapped") },
            )
        }
    }
    val textButtons = if (content == BarContent.Icons) {
        emptyList()
    } else {
        listOf(
            MetroAppBarTextButton(text = "update") { toast.show("update tapped") },
            MetroAppBarTextButton(text = "share") { toast.show("share tapped") },
        )
    }
    val menuItems = if (withMenu) {
        listOf(
            MetroAppBarMenuItem(text = "settings") { toast.show("settings tapped") },
            MetroAppBarMenuItem(text = "about") { toast.show("about tapped") },
            MetroAppBarMenuItem(text = "disabled item", enabled = false) {},
        )
    } else {
        emptyList()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("The bar below lives in a 340dp stage so you can flip every mode. Tap … to expand (labels + text menu); tap again or the page to collapse.")

        LabHeader("stage")
        Box(
            modifier = Modifier
                .padding(horizontal = MetroDimens.ScreenHorizontalMargin)
                .fillMaxWidth()
                .height(340.dp)
                .background(MetroTheme.colors.background)
                .border(1.dp, MetroTheme.colors.secondaryText, RectangleShape),
        ) {
            MetroAppBar(
                icons = icons,
                textButtons = textButtons,
                menuItems = menuItems,
                minimized = minimized,
                fullyCollapsed = effectiveCollapsed,
                visible = visible,
                enterKey = enterKey,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        LabHeader("content")
        MetroToggleSwitch(
            checked = content == BarContent.Icons,
            onCheckedChange = { content = if (it) BarContent.Icons else BarContent.TextButtons },
            label = "icons (off = store-style text buttons)",
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 6.dp),
        )
        MetroToggleSwitch(
            checked = content == BarContent.Mixed,
            onCheckedChange = { content = if (it) BarContent.Mixed else BarContent.Icons },
            label = "icons + text buttons (fully collapsed only)",
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 6.dp),
        )

        LabHeader("mode")
        MetroToggleSwitch(
            checked = minimized,
            onCheckedChange = { minimized = it },
            label = "minimized (ellipsis strip)",
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 6.dp),
        )
        MetroToggleSwitch(
            checked = fullyCollapsed,
            onCheckedChange = { fullyCollapsed = it },
            label = "fully collapsed (panorama)",
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 6.dp),
        )
        MetroToggleSwitch(
            checked = visible,
            onCheckedChange = { visible = it },
            label = "visible (off plays creep-out)",
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 6.dp),
        )

        LabHeader("details")
        MetroToggleSwitch(
            checked = withMenu,
            onCheckedChange = { withMenu = it },
            label = "overflow text menu",
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 6.dp),
        )
        MetroToggleSwitch(
            checked = disabledIcon,
            onCheckedChange = { disabledIcon = it },
            label = "disable the 2nd icon",
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 6.dp),
        )
        LabCaption("icon count: $iconCount (WP8.1 allows 1–4)")
        Box(modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 6.dp)) {
            com.metro.ui.MetroStepSlider(
                index = iconCount - 1,
                onIndexChange = { iconCount = it + 1 },
                stepCount = 4,
            )
        }

        LabHeader("animation")
        MetroBorderButton(
            text = "replay enter",
            onClick = { enterKey++ },
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 6.dp),
        )
        LabCaption("Enter: bar slides up 200ms, icons overshoot ~500ms staggered. Exit: creeps down.")
    }
}
