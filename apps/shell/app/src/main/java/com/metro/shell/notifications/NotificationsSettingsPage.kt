package com.metro.shell.notifications

import android.provider.Settings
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metro.shell.R
import com.metro.shell.ShellAccessibilityService
import com.metro.shell.ShellNotificationListenerService
import com.metro.shell.ui.LocalShellSettingChanged
import com.metro.shell.ui.LocalShellTick
import com.metro.ui.MetroBorderButton
import com.metro.ui.MetroListPicker
import com.metro.ui.MetroListPickerOption
import com.metro.ui.MetroSettingsHeader
import com.metro.ui.MetroTextStyle
import com.metro.ui.MetroToggleSwitch

/** Toast banner setup: master toggle, timeout, copy layout, test toast. */
@Composable
fun NotificationsSettingsPage() {
    val context = LocalContext.current
    val settingChanged = LocalShellSettingChanged.current
    val tick = LocalShellTick.current
    val notifPrefs = remember { NotificationsPreferences(context) }
    var enabled by remember(tick) { mutableStateOf(notifPrefs.enabled) }
    var toastDurationMs by remember(tick) { mutableLongStateOf(notifPrefs.toastDurationMs) }
    var twoRowView by remember(tick) { mutableStateOf(notifPrefs.twoRowView) }
    var dynamicToastBackground by remember(tick) {
        mutableStateOf(notifPrefs.dynamicToastBackground)
    }

    val overlayGranted = remember(tick) { Settings.canDrawOverlays(context) }
    val accessibilityEnabled = remember(tick) { ShellAccessibilityService.isEnabled() }
    val notificationAccess = remember(tick) { ShellNotificationListenerService.isEnabled(context) }
    val canShowTest = enabled && overlayGranted && accessibilityEnabled && notificationAccess

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Top,
    ) {
        MetroSettingsHeader(
            pageTitle = stringResource(R.string.shell_page_notifications),
            appTitle = stringResource(R.string.shell_app_title),
        )
        MetroToggleSwitch(
            checked = enabled,
            onCheckedChange = { value ->
                settingChanged()
                NotificationsOverlayService.applyMasterToggle(context, value)
                enabled = notifPrefs.enabled
            },
            label = stringResource(R.string.ntf_show_notifications),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )
        Spacer(modifier = Modifier.height(24.dp))
        MetroListPicker(
            selected = toastDurationMs,
            options = listOf(
                MetroListPickerOption(
                    ToastSpec.DURATION_3S_MS,
                    stringResource(R.string.ntf_toast_timeout_3s),
                ),
                MetroListPickerOption(
                    ToastSpec.DURATION_5S_MS,
                    stringResource(R.string.ntf_toast_timeout_5s),
                ),
                MetroListPickerOption(
                    ToastSpec.DURATION_10S_MS,
                    stringResource(R.string.ntf_toast_timeout_10s),
                ),
            ),
            onSelectedChange = { ms ->
                settingChanged()
                notifPrefs.toastDurationMs = ms
                toastDurationMs = notifPrefs.toastDurationMs
            },
            label = stringResource(R.string.ntf_toast_timeout),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )
        Spacer(modifier = Modifier.height(24.dp))
        MetroToggleSwitch(
            checked = twoRowView,
            onCheckedChange = { value ->
                settingChanged()
                notifPrefs.twoRowView = value
                twoRowView = notifPrefs.twoRowView
            },
            label = stringResource(R.string.ntf_two_row_view),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )
        Spacer(modifier = Modifier.height(24.dp))
        MetroToggleSwitch(
            checked = dynamicToastBackground,
            onCheckedChange = { value ->
                settingChanged()
                notifPrefs.dynamicToastBackground = value
                dynamicToastBackground = notifPrefs.dynamicToastBackground
            },
            label = stringResource(R.string.ntf_dynamic_toast_background),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )
        Spacer(modifier = Modifier.height(24.dp))
        MetroBorderButton(
            text = stringResource(R.string.ntf_show_test_toast),
            enabled = canShowTest,
            onClick = { NotificationsOverlayService.showTestToast(context) },
            modifier = Modifier.padding(horizontal = 12.dp),
            fontSize = 15.sp,
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}
