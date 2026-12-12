package com.metro.shell.navbar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metro.shell.R
import com.metro.shell.ui.LocalShellSettingChanged
import com.metro.shell.ui.LocalShellTick
import com.metro.ui.MetroBorderButton
import com.metro.ui.MetroListPicker
import com.metro.ui.MetroListPickerOption
import com.metro.ui.MetroSettingsHeader
import com.metro.ui.MetroText
import com.metro.ui.MetroTextStyle
import com.metro.ui.MetroToggleSwitch

/** Navigation bar setup: master toggle, background fill, live preview. */
@Composable
fun NavbarSettingsPage() {
    val context = LocalContext.current
    val settingChanged = LocalShellSettingChanged.current
    val tick = LocalShellTick.current
    val state = remember { NavbarState(context) }
    val navbarPrefs = remember { NavbarPreferences(context) }
    var overlayEnabled by remember(tick) { mutableStateOf(navbarPrefs.enabled) }
    var backgroundMode by remember(tick) { mutableStateOf(navbarPrefs.backgroundMode) }

    DisposableEffect(state) {
        state.registerReceivers(context)
        state.refreshTheme()
        onDispose { state.unregisterReceivers(context) }
    }

    val threeButtonNav = remember(tick) { SystemNavigationMode.isThreeButton(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Top,
    ) {
        MetroSettingsHeader(
            pageTitle = stringResource(R.string.shell_page_navbar),
            appTitle = stringResource(R.string.shell_app_title),
        )

        MetroToggleSwitch(
            checked = overlayEnabled && threeButtonNav,
            onCheckedChange = { enabled ->
                settingChanged()
                overlayEnabled = if (enabled) {
                    NavbarOverlayService.applyMasterToggle(context, true)
                    navbarPrefs.enabled
                } else {
                    NavbarOverlayService.applyMasterToggle(context, false)
                    false
                }
            },
            enabled = threeButtonNav,
            label = stringResource(R.string.nav_master_toggle),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = 24.dp),
        )

        if (!threeButtonNav) {
            MetroText(
                text = stringResource(R.string.nav_three_button_required_title),
                style = MetroTextStyle.SectionHeader,
                modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 8.dp),
            )
            MetroText(
                text = stringResource(R.string.nav_three_button_required_body),
                style = MetroTextStyle.ListItemSubtitle,
                modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 16.dp),
            )
            MetroBorderButton(
                text = stringResource(R.string.nav_open_system_navigation),
                onClick = { SystemNavigationMode.openSystemNavigationSettings(context) },
                modifier = Modifier.padding(horizontal = 12.dp),
                fontSize = 15.sp,
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        MetroListPicker(
            selected = backgroundMode,
            options = listOf(
                MetroListPickerOption(
                    NavbarBackgroundMode.DefaultBlackBackground,
                    stringResource(R.string.nav_navbar_background_default_black),
                ),
                MetroListPickerOption(
                    NavbarBackgroundMode.MatchAppBackground,
                    stringResource(R.string.nav_navbar_background_match_app),
                ),
                MetroListPickerOption(
                    NavbarBackgroundMode.ShowAccentColor,
                    stringResource(R.string.nav_navbar_background_show_accent),
                ),
            ),
            onSelectedChange = { mode ->
                settingChanged()
                navbarPrefs.backgroundMode = mode
                backgroundMode = navbarPrefs.backgroundMode
                state.applyBackgroundModePreference()
                NavbarOverlayService.requestBackgroundModeRefresh()
            },
            label = stringResource(R.string.nav_navbar_background_label),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )
        Spacer(modifier = Modifier.height(32.dp))
        MetroText(
            text = stringResource(R.string.nav_preview_section),
            style = MetroTextStyle.SectionHeader,
            modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 8.dp),
        )
        NavbarWithSystemChrome(
            theme = state.theme,
            onBack = { NavbarActions.dispatchBack(context) },
            onBackLongPress = { NavbarActions.dispatchRecents(context) },
            onStart = { NavbarActions.launchStart(context) },
            onSearch = { NavbarActions.launchGoogleSearch(context) },
            onSearchLongPress = { NavbarActions.launchGemini(context) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}
