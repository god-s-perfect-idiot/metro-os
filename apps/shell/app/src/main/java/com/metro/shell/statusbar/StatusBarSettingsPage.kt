package com.metro.shell.statusbar

import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metro.shell.R
import com.metro.shell.ui.LocalShellSettingChanged
import com.metro.shell.ui.LocalShellTick
import com.metro.shell.statusbar.shizuku.ShizukuAvailability
import com.metro.shell.statusbar.shizuku.ShizukuReadyState
import com.metro.shell.statusbar.shizuku.SystemStatusBarHider
import com.metro.shell.statusbar.ui.TrayIconsPreview
import com.metro.shell.statusbar.ui.TrayLayoutEditor
import com.metro.shell.statusbar.ui.TrayPreview
import com.metro.ui.MetroAppTitle
import com.metro.ui.MetroBorderButton
import com.metro.ui.MetroListPicker
import com.metro.ui.MetroListPickerOption
import com.metro.ui.MetroMessageDialog
import com.metro.ui.MetroPivot
import com.metro.ui.MetroSettingsHeader
import com.metro.ui.MetroText
import com.metro.ui.MetroTextStyle
import com.metro.ui.MetroTheme
import com.metro.ui.MetroToggleSwitch
import com.metro.ui.MetroTransitions
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku

/**
 * Shell-hosted state for the status tray settings pages. Lives at the shell root so the setup
 * page and its **configure** drill-in share one live [TrayState] preview.
 */
class StatusBarSettingsState(context: android.content.Context) {
    private val appContext = context.applicationContext
    val tray = TrayState(appContext)
    val prefs = StatusTrayPreferences(appContext)

    var trayEnabled by mutableStateOf(prefs.enabled)
    var iconHideTimeoutMs by mutableLongStateOf(prefs.iconHideTimeoutMs)
    var notchPosition by mutableStateOf(prefs.notchPosition)
    var backgroundMode by mutableStateOf(prefs.backgroundMode)
    var use24HourFormat by mutableStateOf(prefs.use24HourFormat)
    var showBatteryPercent by mutableStateOf(prefs.showBatteryPercent)
    var iconFlags by mutableStateOf(prefs.iconFlags)
    var trayLayout by mutableStateOf(prefs.layout)
    var hideSystemStatusBar by mutableStateOf(prefs.hideSystemStatusBar)
    var hideSystemBusy by mutableStateOf(false)
    var hideSystemError by mutableStateOf<String?>(null)

    /** Re-read persisted values (after returning from system settings, etc.). */
    fun reload() {
        trayEnabled = prefs.enabled
        iconHideTimeoutMs = prefs.iconHideTimeoutMs
        notchPosition = prefs.notchPosition
        backgroundMode = prefs.backgroundMode
        use24HourFormat = prefs.use24HourFormat
        showBatteryPercent = prefs.showBatteryPercent
        iconFlags = prefs.iconFlags
        trayLayout = prefs.layout
        hideSystemStatusBar = prefs.hideSystemStatusBar
        tray.refreshDisplayPrefs()
    }

    fun attach() {
        tray.registerReceivers(appContext)
        tray.refreshTheme()
        tray.refreshClock()
    }

    fun detach() {
        tray.unregisterReceivers(appContext)
    }
}

/** Status tray setup: pivot `customise` | `icons`. */
@Composable
fun StatusBarSettingsPage(
    state: StatusBarSettingsState,
    onConfigureClick: () -> Unit,
) {
    val context = LocalContext.current
    val settingChanged = LocalShellSettingChanged.current
    val tick = LocalShellTick.current
    val trayState = state.tray
    val trayPrefs = state.prefs
    val pagerState = rememberPagerState(pageCount = { 2 })
    val scope = rememberCoroutineScope()
    val tabEdit = stringResource(R.string.sb_tab_edit)
    val tabIcons = stringResource(R.string.sb_tab_icons)
    val pivotTitles = remember(tabEdit, tabIcons) { listOf(tabEdit, tabIcons) }

    DisposableEffect(Unit) {
        val permissionListener =
            Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
                if (requestCode == ShizukuAvailability.PERMISSION_REQUEST_CODE &&
                    grantResult == PackageManager.PERMISSION_GRANTED &&
                    trayPrefs.hideSystemStatusBar
                ) {
                    SystemStatusBarHider.applyDesiredAsync(context)
                }
            }
        Shizuku.addRequestPermissionResultListener(permissionListener)
        onDispose { Shizuku.removeRequestPermissionResultListener(permissionListener) }
    }

    val shizukuState = remember(tick) { ShizukuAvailability.state(context) }
    val hideFailedHideBody = stringResource(R.string.sb_hide_system_statusbar_failed_hide)
    val hideFailedRestoreBody = stringResource(R.string.sb_hide_system_statusbar_failed_restore)

    state.hideSystemError?.let { body ->
        MetroMessageDialog(
            title = stringResource(R.string.sb_hide_system_statusbar_failed_title),
            body = body,
            onDismissRequest = { state.hideSystemError = null },
            confirmLabel = stringResource(R.string.sb_hide_system_statusbar_dialog_ok),
            onConfirm = { state.hideSystemError = null },
        )
    }

    MetroPivot(
        titles = pivotTitles,
        pagerState = pagerState,
        modifier = Modifier.fillMaxSize(),
        header = {
            MetroAppTitle(title = stringResource(R.string.shell_page_statusbar))
        },
        onTitleClick = { index ->
            scope.launch {
                pagerState.animateScrollToPage(
                    page = index,
                    animationSpec = MetroTransitions.pivotTween(),
                )
            }
        },
    ) { page ->
        when (page) {
            0 -> EditTab(
                state = trayState,
                trayEnabled = state.trayEnabled,
                backgroundMode = state.backgroundMode,
                iconHideTimeoutMs = state.iconHideTimeoutMs,
                use24HourFormat = state.use24HourFormat,
                showBatteryPercent = state.showBatteryPercent,
                notchPosition = state.notchPosition,
                shizukuState = shizukuState,
                hideSystemStatusBar = state.hideSystemStatusBar,
                hideSystemBusy = state.hideSystemBusy,
                onTrayEnabledChange = { enabled ->
                    settingChanged()
                    StatusBarOverlayService.applyMasterToggle(context, enabled)
                    state.trayEnabled = trayPrefs.enabled
                },
                onBackgroundModeChange = { mode ->
                    settingChanged()
                    trayPrefs.backgroundMode = mode
                    state.backgroundMode = trayPrefs.backgroundMode
                    trayState.applyBackgroundModePreference()
                    StatusBarOverlayService.requestBackgroundModeRefresh()
                },
                onIconHideTimeoutChange = { timeoutMs ->
                    settingChanged()
                    trayPrefs.iconHideTimeoutMs = timeoutMs
                    state.iconHideTimeoutMs = trayPrefs.iconHideTimeoutMs
                    StatusBarOverlayService.requestIconHideTimeoutRefresh()
                },
                onUse24HourFormatChange = { enabled ->
                    settingChanged()
                    trayPrefs.use24HourFormat = enabled
                    state.use24HourFormat = trayPrefs.use24HourFormat
                    trayState.refreshDisplayPrefs()
                    StatusBarOverlayService.requestDisplayPrefsRefresh()
                },
                onShowBatteryPercentChange = { enabled ->
                    settingChanged()
                    trayPrefs.showBatteryPercent = enabled
                    state.showBatteryPercent = trayPrefs.showBatteryPercent
                    trayState.refreshDisplayPrefs()
                    StatusBarOverlayService.requestDisplayPrefsRefresh()
                },
                onHideSystemStatusBarChange = { wantHide ->
                    if (state.hideSystemBusy) return@EditTab
                    settingChanged()
                    if (wantHide) {
                        if (shizukuState != ShizukuReadyState.Ready || !state.trayEnabled) {
                            return@EditTab
                        }
                        state.hideSystemBusy = true
                        trayPrefs.hideSystemStatusBar = true
                        state.hideSystemStatusBar = true
                        SystemStatusBarHider.hideAsync(context) { result ->
                            state.hideSystemBusy = false
                            if (!result.ok) {
                                trayPrefs.hideSystemStatusBar = false
                                state.hideSystemStatusBar = false
                                state.hideSystemError = hideFailedHideBody
                            }
                        }
                    } else {
                        // Restore SystemUI first; only clear the pref on success
                        // so a failed restore can be retried.
                        state.hideSystemBusy = true
                        SystemStatusBarHider.restoreAsync(context) { result ->
                            state.hideSystemBusy = false
                            if (result.ok) {
                                trayPrefs.hideSystemStatusBar = false
                                state.hideSystemStatusBar = false
                            } else {
                                state.hideSystemStatusBar = trayPrefs.hideSystemStatusBar
                                state.hideSystemError = hideFailedRestoreBody
                            }
                        }
                    }
                },
                onGetShizuku = { ShizukuAvailability.openDownload(context) },
                onOpenShizuku = { ShizukuAvailability.openShizuku(context) },
                onAllowShizuku = { ShizukuAvailability.requestPermission() },
                onConfigureClick = onConfigureClick,
            )
            else -> IconsTab(
                flags = state.iconFlags,
                layout = state.trayLayout,
                clockText = trayState.clockText,
                theme = trayState.theme,
                showBatteryPercent = state.showBatteryPercent,
                onFlagsChange = { next ->
                    settingChanged()
                    trayPrefs.iconFlags = next
                    state.iconFlags = trayPrefs.iconFlags
                    val trimmed = TrayLayout.trimSpacersToMax(
                        trayPrefs.layout,
                        next,
                        showBatteryPercent = state.showBatteryPercent,
                    )
                    if (trimmed != trayPrefs.layout) {
                        trayPrefs.layout = trimmed
                        state.trayLayout = trayPrefs.layout
                        trayState.refreshLayout()
                        StatusBarOverlayService.requestLayoutRefresh()
                    }
                    trayState.refreshIconFlags()
                    StatusBarOverlayService.requestIconFlagsRefresh()
                },
            )
        }
    }
}

/** Drill-in from the status bar page: drag-reorder icons and add spacers. */
@Composable
fun StatusBarConfigurePage(state: StatusBarSettingsState) {
    val settingChanged = LocalShellSettingChanged.current
    val trayState = state.tray
    val trayPrefs = state.prefs
    val layout = state.trayLayout
    val iconFlags = state.iconFlags
    val showBatteryPercent = state.showBatteryPercent
    val onLayoutChange: (List<TrayLayoutSlot>) -> Unit = { next ->
        settingChanged()
        trayPrefs.layout = next
        state.trayLayout = trayPrefs.layout
        trayState.refreshLayout()
        StatusBarOverlayService.requestLayoutRefresh()
    }

    val visibleSlots = remember(layout, iconFlags, showBatteryPercent) {
        TrayLayout.visible(layout, iconFlags, showBatteryPercent = showBatteryPercent)
    }
    val canAddSpacer = TrayLayout.canAddSpacer(
        slots = layout,
        flags = iconFlags,
        widthDp = TrayLayout.DEFAULT_SPACER_WIDTH_DP,
        showBatteryPercent = showBatteryPercent,
    )
    val canAddTinySpacer = TrayLayout.canAddSpacer(
        slots = layout,
        flags = iconFlags,
        widthDp = TrayLayout.TINY_SPACER_WIDTH_DP,
        showBatteryPercent = showBatteryPercent,
    )
    Column(modifier = Modifier.fillMaxSize()) {
        MetroSettingsHeader(
            pageTitle = stringResource(R.string.sb_configure_page_title),
            appTitle = stringResource(R.string.shell_page_statusbar),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            TrayLayoutEditor(
                slots = visibleSlots,
                iconFlags = iconFlags,
                clockText = trayState.clockText,
                showBatteryPercent = showBatteryPercent,
                onSlotsChange = { nextVisible ->
                    onLayoutChange(
                        mergeVisibleLayoutEdit(
                            full = layout,
                            flags = iconFlags,
                            newVisible = nextVisible,
                        ),
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        MetroBorderButton(
            text = stringResource(R.string.sb_configure_add_spacer),
            enabled = canAddSpacer,
            onClick = {
                onLayoutChange(
                    TrayLayout.addSpacer(
                        slots = layout,
                        flags = iconFlags,
                        widthDp = TrayLayout.DEFAULT_SPACER_WIDTH_DP,
                        showBatteryPercent = showBatteryPercent,
                    ),
                )
            },
            modifier = Modifier.padding(horizontal = 12.dp),
            fontSize = 15.sp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        MetroBorderButton(
            text = stringResource(R.string.sb_configure_add_tiny_spacer),
            enabled = canAddTinySpacer,
            onClick = {
                onLayoutChange(
                    TrayLayout.addSpacer(
                        slots = layout,
                        flags = iconFlags,
                        widthDp = TrayLayout.TINY_SPACER_WIDTH_DP,
                        showBatteryPercent = showBatteryPercent,
                    ),
                )
            },
            modifier = Modifier.padding(horizontal = 12.dp),
            fontSize = 15.sp,
        )
        MetroText(
            text = stringResource(
                if (canAddSpacer || canAddTinySpacer) {
                    R.string.sb_configure_add_spacer_hint
                } else {
                    R.string.sb_configure_add_spacer_max_hint
                },
            ),
            style = MetroTextStyle.ListItemSubtitle,
            color = MetroTheme.colors.secondaryText,
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(top = 8.dp, bottom = 24.dp),
        )
    }
}

/**
 * Applies a visible-slot edit (enabled icons + spacers) back onto the full layout,
 * keeping disabled icons parked just before the clock so they return when toggled on.
 */
private fun mergeVisibleLayoutEdit(
    full: List<TrayLayoutSlot>,
    flags: TrayIconFlags,
    newVisible: List<TrayLayoutSlot>,
): List<TrayLayoutSlot> {
    val disabled = full.filterIsInstance<TrayLayoutSlot.Icon>()
        .filter { !it.kind.isEnabled(flags) }
    if (disabled.isEmpty()) return newVisible
    val result = newVisible.toMutableList()
    val clockIdx = result.indexOfFirst {
        it is TrayLayoutSlot.Icon && it.kind == TrayLayoutIcon.Clock
    }
    val insertAt = if (clockIdx >= 0) clockIdx else result.size
    disabled.forEachIndexed { i, icon -> result.add(insertAt + i, icon) }
    return result
}

@Composable
private fun EditTab(
    state: TrayState,
    trayEnabled: Boolean,
    backgroundMode: StatusBarBackgroundMode,
    iconHideTimeoutMs: Long,
    use24HourFormat: Boolean,
    showBatteryPercent: Boolean,
    notchPosition: NotchPosition,
    shizukuState: ShizukuReadyState,
    hideSystemStatusBar: Boolean,
    hideSystemBusy: Boolean,
    onTrayEnabledChange: (Boolean) -> Unit,
    onBackgroundModeChange: (StatusBarBackgroundMode) -> Unit,
    onIconHideTimeoutChange: (Long) -> Unit,
    onUse24HourFormatChange: (Boolean) -> Unit,
    onShowBatteryPercentChange: (Boolean) -> Unit,
    onHideSystemStatusBarChange: (Boolean) -> Unit,
    onGetShizuku: () -> Unit,
    onOpenShizuku: () -> Unit,
    onAllowShizuku: () -> Unit,
    onConfigureClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Top,
    ) {
        MetroToggleSwitch(
            checked = trayEnabled,
            onCheckedChange = onTrayEnabledChange,
            label = stringResource(R.string.sb_show_status_tray),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )

        Spacer(modifier = Modifier.height(28.dp))
        SystemStatusBarSection(
            trayEnabled = trayEnabled,
            shizukuState = shizukuState,
            hideSystemStatusBar = hideSystemStatusBar,
            busy = hideSystemBusy,
            onHideChange = onHideSystemStatusBarChange,
            onGetShizuku = onGetShizuku,
            onOpenShizuku = onOpenShizuku,
            onAllowShizuku = onAllowShizuku,
        )

        Spacer(modifier = Modifier.height(24.dp))
        MetroListPicker(
            selected = backgroundMode,
            options = listOf(
                MetroListPickerOption(
                    StatusBarBackgroundMode.DefaultBlackBackground,
                    stringResource(R.string.sb_statusbar_background_default_black),
                ),
                MetroListPickerOption(
                    StatusBarBackgroundMode.MatchAppBackground,
                    stringResource(R.string.sb_statusbar_background_match_app),
                ),
                MetroListPickerOption(
                    StatusBarBackgroundMode.ShowAccentColor,
                    stringResource(R.string.sb_statusbar_background_show_accent),
                ),
                MetroListPickerOption(
                    StatusBarBackgroundMode.Transparent,
                    stringResource(R.string.sb_statusbar_background_transparent),
                ),
            ),
            onSelectedChange = onBackgroundModeChange,
            label = stringResource(R.string.sb_statusbar_background_label),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )

        Spacer(modifier = Modifier.height(24.dp))
        MetroListPicker(
            selected = iconHideTimeoutMs,
            options = listOf(
                MetroListPickerOption(
                    StatusTrayPreferences.TIMEOUT_3S_MS,
                    stringResource(R.string.sb_icon_hide_timeout_3s),
                ),
                MetroListPickerOption(
                    StatusTrayPreferences.TIMEOUT_5S_MS,
                    stringResource(R.string.sb_icon_hide_timeout_5s),
                ),
                MetroListPickerOption(
                    StatusTrayPreferences.TIMEOUT_10S_MS,
                    stringResource(R.string.sb_icon_hide_timeout_10s),
                ),
                MetroListPickerOption(
                    StatusTrayPreferences.TIMEOUT_NEVER_MS,
                    stringResource(R.string.sb_icon_hide_timeout_never),
                ),
            ),
            onSelectedChange = onIconHideTimeoutChange,
            label = stringResource(R.string.sb_icon_hide_timeout_label),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )

        Spacer(modifier = Modifier.height(24.dp))
        MetroToggleSwitch(
            checked = use24HourFormat,
            onCheckedChange = onUse24HourFormatChange,
            label = stringResource(R.string.sb_use_24_hour_format),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )

        Spacer(modifier = Modifier.height(24.dp))
        MetroToggleSwitch(
            checked = showBatteryPercent,
            onCheckedChange = onShowBatteryPercentChange,
            label = stringResource(R.string.sb_show_battery_percent),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )

        Spacer(modifier = Modifier.height(24.dp))
        MetroBorderButton(
            text = stringResource(R.string.sb_configure_statusbar),
            onClick = onConfigureClick,
            modifier = Modifier.padding(horizontal = 12.dp),
            fontSize = 15.sp,
        )
        MetroText(
            text = stringResource(R.string.sb_configure_statusbar_subtitle),
            style = MetroTextStyle.ListItemSubtitle,
            color = MetroTheme.colors.secondaryText,
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(top = 8.dp),
        )

        Spacer(modifier = Modifier.height(28.dp))
        MetroText(
            text = stringResource(R.string.sb_preview_section),
            style = MetroTextStyle.SectionHeader,
            color = MetroTheme.colors.accent,
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 8.dp),
        )
        val previewPadding = TraySpec.horizontalPaddingDp(notchPosition)
        TrayPreview(
            flags = state.iconFlags,
            clockText = state.clockText,
            layout = state.layout,
            theme = state.theme,
            showBatteryPercent = showBatteryPercent,
            leftPaddingDp = previewPadding.left,
            rightPaddingDp = previewPadding.right,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SystemStatusBarSection(
    trayEnabled: Boolean,
    shizukuState: ShizukuReadyState,
    hideSystemStatusBar: Boolean,
    busy: Boolean,
    onHideChange: (Boolean) -> Unit,
    onGetShizuku: () -> Unit,
    onOpenShizuku: () -> Unit,
    onAllowShizuku: () -> Unit,
) {
    MetroText(
        text = stringResource(R.string.sb_system_statusbar_section),
        style = MetroTextStyle.SectionHeader,
        color = MetroTheme.colors.accent,
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .padding(bottom = 8.dp),
    )
    MetroText(
        text = stringResource(R.string.sb_system_statusbar_body),
        style = MetroTextStyle.ListItemSubtitle,
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .padding(bottom = 16.dp),
    )

    when (shizukuState) {
        ShizukuReadyState.NotInstalled -> {
            ShizukuHint(R.string.sb_shizuku_nudge_not_installed)
            MetroBorderButton(
                text = stringResource(R.string.sb_shizuku_get),
                onClick = onGetShizuku,
                modifier = Modifier.padding(horizontal = 12.dp),
                fontSize = 15.sp,
            )
        }
        ShizukuReadyState.NotRunning -> {
            ShizukuHint(R.string.sb_shizuku_nudge_not_running)
            MetroBorderButton(
                text = stringResource(R.string.sb_shizuku_open),
                onClick = onOpenShizuku,
                modifier = Modifier.padding(horizontal = 12.dp),
                fontSize = 15.sp,
            )
        }
        ShizukuReadyState.NeedPermission -> {
            ShizukuHint(R.string.sb_shizuku_nudge_need_permission)
            MetroBorderButton(
                text = stringResource(R.string.sb_shizuku_allow),
                onClick = onAllowShizuku,
                modifier = Modifier.padding(horizontal = 12.dp),
                fontSize = 15.sp,
            )
        }
        ShizukuReadyState.Ready -> {
            ShizukuHint(R.string.sb_shizuku_ready_hint)
            // Can turn hide on only while Metro tray is shown; can always turn off to restore.
            val canToggleHide = !busy && (trayEnabled || hideSystemStatusBar)
            MetroToggleSwitch(
                checked = hideSystemStatusBar,
                onCheckedChange = onHideChange,
                enabled = canToggleHide,
                label = stringResource(R.string.sb_hide_system_statusbar),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
            )
            if (!trayEnabled && !hideSystemStatusBar) {
                MetroText(
                    text = stringResource(R.string.sb_hide_system_statusbar_hint_tray_off),
                    style = MetroTextStyle.ListItemSubtitle,
                    color = MetroTheme.colors.secondaryText,
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .padding(top = 8.dp),
                )
            } else if (busy) {
                MetroText(
                    text = stringResource(R.string.sb_hide_system_statusbar_busy),
                    style = MetroTextStyle.ListItemSubtitle,
                    color = MetroTheme.colors.secondaryText,
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun ShizukuHint(textRes: Int) {
    MetroText(
        text = stringResource(textRes),
        style = MetroTextStyle.ListItemSubtitle,
        color = MetroTheme.colors.secondaryText,
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp),
    )
}

@Composable
private fun IconsTab(
    flags: TrayIconFlags,
    layout: List<TrayLayoutSlot>,
    clockText: String,
    theme: TrayThemeSnapshot,
    showBatteryPercent: Boolean,
    onFlagsChange: (TrayIconFlags) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Top,
    ) {
        IconToggle(
            checked = flags.network,
            label = stringResource(R.string.sb_icon_network),
            onCheckedChange = { onFlagsChange(flags.copy(network = it)) },
        )
        IconToggle(
            checked = flags.wifi,
            label = stringResource(R.string.sb_icon_wifi),
            onCheckedChange = { onFlagsChange(flags.copy(wifi = it)) },
        )
        IconToggle(
            checked = flags.mute,
            label = stringResource(R.string.sb_icon_mute),
            onCheckedChange = { onFlagsChange(flags.copy(mute = it)) },
        )
        IconToggle(
            checked = flags.notifications,
            label = stringResource(R.string.sb_icon_notifications),
            onCheckedChange = { onFlagsChange(flags.copy(notifications = it)) },
        )
        IconToggle(
            checked = flags.hotspot,
            label = stringResource(R.string.sb_icon_hotspot),
            onCheckedChange = { onFlagsChange(flags.copy(hotspot = it)) },
        )
        IconToggle(
            checked = flags.bluetoothAudio,
            label = stringResource(R.string.sb_icon_bluetooth_audio),
            onCheckedChange = { onFlagsChange(flags.copy(bluetoothAudio = it)) },
        )
        IconToggle(
            checked = flags.battery,
            label = stringResource(R.string.sb_icon_battery),
            onCheckedChange = { onFlagsChange(flags.copy(battery = it)) },
        )

        Spacer(modifier = Modifier.height(28.dp))
        MetroText(
            text = stringResource(R.string.sb_icons_preview_section),
            style = MetroTextStyle.SectionHeader,
            color = MetroTheme.colors.accent,
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 8.dp),
        )
        TrayIconsPreview(
            flags = flags,
            layout = layout,
            clockText = clockText,
            theme = theme,
            showBatteryPercent = showBatteryPercent,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun IconToggle(
    checked: Boolean,
    label: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    MetroToggleSwitch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        label = label,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 8.dp),
    )
}
