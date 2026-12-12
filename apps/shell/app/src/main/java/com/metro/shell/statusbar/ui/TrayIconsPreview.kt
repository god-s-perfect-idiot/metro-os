package com.metro.shell.statusbar.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import com.metro.shell.statusbar.TrayIconFlags
import com.metro.shell.statusbar.TrayLayout
import com.metro.shell.statusbar.TrayLayoutSlot
import com.metro.shell.statusbar.TrayThemeSnapshot

/**
 * Icons-tab preview — same [TrayPreview] / [StatusTray] renderer as customise and configure.
 */
@Composable
fun TrayIconsPreview(
    flags: TrayIconFlags,
    modifier: Modifier = Modifier,
    clockText: String = remember {
        LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm"))
    },
    layout: List<TrayLayoutSlot> = TrayLayout.DEFAULT,
    theme: TrayThemeSnapshot? = null,
    showBatteryPercent: Boolean = false,
) {
    TrayPreview(
        flags = flags,
        clockText = clockText,
        layout = layout,
        theme = theme,
        showBatteryPercent = showBatteryPercent,
        modifier = modifier,
    )
}
