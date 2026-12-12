package com.metro.shell.volume

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.metro.shell.R
import com.metro.shell.ui.LocalShellSettingChanged
import com.metro.shell.ui.LocalShellTick
import com.metro.ui.MetroSettingsHeader
import com.metro.ui.MetroText
import com.metro.ui.MetroTextStyle
import com.metro.ui.MetroTheme
import com.metro.ui.MetroToggleSwitch

/** Volume HUD setup: master toggle. */
@Composable
fun VolumeSettingsPage() {
    val context = LocalContext.current
    val settingChanged = LocalShellSettingChanged.current
    val tick = LocalShellTick.current
    val hudPrefs = remember { VolumeHudPreferences(context) }
    var hudEnabled by remember(tick) { mutableStateOf(hudPrefs.enabled) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top,
    ) {
        MetroSettingsHeader(
            pageTitle = stringResource(R.string.shell_page_volume),
            appTitle = stringResource(R.string.shell_app_title),
        )
        MetroToggleSwitch(
            checked = hudEnabled,
            onCheckedChange = { enabled ->
                settingChanged()
                VolumeOverlayService.applyMasterToggle(context, enabled)
                hudEnabled = hudPrefs.enabled
            },
            label = stringResource(R.string.vol_show_volume_hud),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )
        MetroText(
            text = stringResource(R.string.vol_setup_body),
            style = MetroTextStyle.ListItemSubtitle,
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(top = 16.dp),
        )
        if (hudEnabled) {
            MetroText(
                text = stringResource(R.string.vol_setup_ready),
                style = MetroTextStyle.ListItemSubtitle,
                color = MetroTheme.colors.secondaryText,
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .padding(top = 16.dp),
            )
        }
    }
}
