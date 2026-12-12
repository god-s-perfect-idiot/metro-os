package com.metro.shell.statusbar

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.bluetooth.BluetoothAdapter
import android.media.AudioManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.telephony.PhoneStateListener
import android.telephony.SignalStrength
import android.telephony.TelephonyCallback
import android.telephony.TelephonyDisplayInfo
import android.telephony.TelephonyManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.metro.system.MetroAppBranding
import com.metro.system.MetroAppRegistry
import com.metro.system.MetroBroadcasts
import com.metro.system.MetroPreferences
import com.metro.system.MetroStatusBar
import java.time.ZonedDateTime

class TrayState(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = MetroPreferences(appContext)
    private val trayPrefs = StatusTrayPreferences(appContext)

    var expanded by mutableStateOf(false)
        private set

    var showProgress by mutableStateOf(false)
        private set

    var visibilityMode by mutableStateOf(TrayVisibilityMode.Opaque)
        private set

    /** Foreground app package used when matching app icon color for the tray fill. */
    var foregroundPackage by mutableStateOf<String?>(null)
        private set

    /** Icon / tile brand color for a non-Metro foreground app; black for Metro / unset. */
    var appBackgroundColor by mutableStateOf<Color?>(null)
        private set

    /**
     * Content behind a **transparent** tray (window sample or app theme). Logical contrast only —
     * not used for Match-app icon brand fills.
     */
    var contentBackdropColor by mutableStateOf<Color?>(null)
        private set

    /**
     * Temporary toast accent fill while a Metro toast banner is visible.
     */
    var notificationsShellFill by mutableStateOf<Color?>(null)
        private set

    /**
     * When [notificationsShellFill] is set, true = tray transparent over the toast underlay
     * (continuous flip band); false = opaque accent on the tray (exit handoff).
     */
    var notificationsShellUnderlay by mutableStateOf(false)
        private set

    /**
     * Temporary app-bar chrome fill while a [com.metro.ui.MetroMessageDialog] is visible
     * (outranks toast; outranked by volume).
     */
    var dialogShellFill by mutableStateOf<Color?>(null)
        private set

    /**
     * When [dialogShellFill] is set, true = tray transparent over the dialog underlay;
     * false = opaque chrome on the tray (continuous band with the dialog panel).
     */
    var dialogShellUnderlay by mutableStateOf(false)
        private set

    /** Temporary charcoal fill while the Metro volume HUD is visible (outranks toast). */
    var volumeShellFill by mutableStateOf<Color?>(null)
        private set

    /**
     * When [volumeShellFill] is set, true = tray transparent over the HUD underlay;
     * false = tray paints opaque charcoal (exit handoff so the system bar stays covered).
     */
    var volumeShellUnderlay by mutableStateOf(true)
        private set

    /**
     * Morph duration for the next tray fill / glyph transition driven by shell overlays.
     * Overlays set this to match their enter/exit motion.
     */
    var shellFillAnimationMs by mutableStateOf(MetroStatusBar.SHELL_FILL_DURATION_MS_DEFAULT)
        private set

    var theme by mutableStateOf(resolveTheme())
        private set

    var clockText by mutableStateOf(
        TrayClockFormatter.format(use24Hour = trayPrefs.use24HourFormat),
    )
        private set

    /**
     * Invoked after a wall-clock sync ([Intent.ACTION_TIME_TICK] / time / zone / screen-on) so
     * the overlay can realign its Handler minute tick. Setup UI leaves this null.
     */
    var onClockSynced: (() -> Unit)? = null

    var battery by mutableStateOf(BatteryStatus.Unknown)
        private set

    /** Customise-tab: 24-hour clock digits. */
    var use24HourFormat by mutableStateOf(trayPrefs.use24HourFormat)
        private set

    /** Customise-tab: draw charge percent beside the battery glyph. */
    var showBatteryPercent by mutableStateOf(trayPrefs.showBatteryPercent)
        private set

    var dataConnectionLabel by mutableStateOf<String?>(null)
        private set

    var signalBars by mutableStateOf(SignalBarsStatus.Unknown)
        private set

    /** True when [AudioManager.STREAM_RING] volume is 0 — mute glyph after Wi-Fi. */
    var ringerMuted by mutableStateOf(false)
        private set

    var hotspotActive by mutableStateOf(false)
        private set

    var bluetoothAudio by mutableStateOf<BluetoothAudioKind?>(null)
        private set

    /** Packages with active notifications eligible for the cycling tray glyph. */
    var notificationPackages by mutableStateOf<List<String>>(emptyList())
        private set

    private var notificationCycleIndex by mutableStateOf(0)

    var iconFlags by mutableStateOf(trayPrefs.iconFlags)
        private set

    /** Configure-page icon order + spacers. */
    var layout by mutableStateOf(trayPrefs.layout)
        private set

    var lastExpandedAtMs by mutableLongStateOf(0L)
        private set

    /** True while Android's notification shade covers the tray region. */
    var notificationShadeOpen by mutableStateOf(false)
        private set

    /**
     * True while Android system status bars are hidden (immersive / fullscreen). The Metro
     * overlay must not paint over fullscreen content.
     */
    var systemStatusBarsHidden by mutableStateOf(false)
        private set

    private var telephonyManager: TelephonyManager? = null
    private var telephonyCallback: TelephonyCallback? = null
    @Suppress("DEPRECATION")
    private var phoneStateListener: PhoneStateListener? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    /** Package currently shown for the notification-app glyph (null when none). */
    val notificationPackage: String?
        get() {
            if (!iconFlags.notifications) return null
            if (notificationPackages.isEmpty()) return null
            val index = notificationCycleIndex.mod(notificationPackages.size)
            return notificationPackages[index]
        }

    val snapshot: TraySnapshot
        get() = TraySnapshot(
            clockText = clockText,
            expanded = expanded,
            showProgress = showProgress,
            // Always the full expanded set so exit animations can run when [expanded] flips false.
            indicators = TrayIndicatorOrder.expanded,
            dataConnectionLabel = dataConnectionLabel,
            signalBars = signalBars,
            ringerMuted = ringerMuted,
            hotspotActive = hotspotActive,
            bluetoothAudio = bluetoothAudio,
            notificationPackage = notificationPackage,
            iconFlags = iconFlags,
            layout = layout,
            battery = battery,
            showBatteryPercent = showBatteryPercent,
            theme = theme,
            notificationShadeOpen = notificationShadeOpen,
            systemStatusBarsHidden = systemStatusBarsHidden,
            shellFillAnimationMs = shellFillAnimationMs,
        )

    /** Icons that stagger on expand/collapse — every occupying icon except the persistent rightmost. */
    fun animatingIconCount(): Int {
        val occupying = TrayLayout.liveOccupying(
            slots = layout,
            flags = iconFlags,
            showBatteryPercent = showBatteryPercent,
        )
        return TrayLayout.animatingIcons(occupying).size
    }

    private val notificationStoreListener: () -> Unit = {
        mainHandler.post { refreshNotificationPackages() }
    }

    private val themeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == MetroBroadcasts.ACTION_THEME_CHANGED) {
                refreshTheme()
            }
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_BATTERY_CHANGED) {
                battery = BatterySource.parse(intent)
            }
        }
    }

    private val wifiReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                WifiManager.RSSI_CHANGED_ACTION,
                WifiManager.NETWORK_STATE_CHANGED_ACTION,
                WifiManager.WIFI_STATE_CHANGED_ACTION,
                WIFI_AP_STATE_CHANGED_ACTION,
                -> {
                    refreshWifiSignal()
                    refreshHotspot()
                }
            }
        }
    }

    private val ringerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                VOLUME_CHANGED_ACTION,
                AudioManager.RINGER_MODE_CHANGED_ACTION,
                -> refreshRingerMute()
            }
        }
    }

    private val bluetoothReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshBluetoothAudio()
        }
    }

    /**
     * System minute / wall-clock / timezone / wake. Handler-only ticks drift under Doze and miss
     * NTP / manual time changes — same pattern as lockscreen + widgets.
     */
    private val timeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_TIME_TICK,
                Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED,
                Intent.ACTION_SCREEN_ON,
                -> {
                    refreshClock()
                    onClockSynced?.invoke()
                }
            }
        }
    }

    fun refreshTheme() {
        preferences.pullThemeFromProvider()
        when (trayPrefs.backgroundMode) {
            StatusBarBackgroundMode.MatchAppBackground -> Unit
            StatusBarBackgroundMode.Transparent -> {
                appBackgroundColor = null
                refreshContentBackdropFromTheme()
            }
            StatusBarBackgroundMode.DefaultBlackBackground,
            StatusBarBackgroundMode.ShowAccentColor,
            -> {
                appBackgroundColor = null
                contentBackdropColor = null
            }
        }
        theme = resolveTheme()
    }

    /**
     * Tracks the foreground package. In match-app mode Metro suite apps stay black; other apps
     * use their launcher-icon tile brand color (adaptive background). In transparent mode the
     * package drives content-backdrop contrast from theme attrs / night mode (no screenshots).
     * Accent / default-black modes ignore the package for fill.
     */
    fun applyForegroundPackage(packageName: String?) {
        val normalized = packageName?.takeUnless { ForegroundAppDetector.isIgnored(it) }
        if (foregroundPackage == normalized) {
            when (trayPrefs.backgroundMode) {
                StatusBarBackgroundMode.MatchAppBackground -> {
                    if (appBackgroundColor == null) resolveIconBackgroundForForeground()
                }
                StatusBarBackgroundMode.Transparent -> {
                    if (contentBackdropColor == null) refreshContentBackdropFromTheme()
                }
                else -> Unit
            }
            return
        }
        foregroundPackage = normalized
        when (trayPrefs.backgroundMode) {
            StatusBarBackgroundMode.MatchAppBackground -> {
                contentBackdropColor = null
                resolveIconBackgroundForForeground()
            }
            StatusBarBackgroundMode.Transparent -> {
                appBackgroundColor = null
                refreshContentBackdropFromTheme()
            }
            else -> {
                appBackgroundColor = null
                contentBackdropColor = null
                theme = resolveTheme()
            }
        }
    }

    /** Re-reads the status-bar background ListPicker and resolves fill for the current app. */
    fun applyBackgroundModePreference() {
        when (trayPrefs.backgroundMode) {
            StatusBarBackgroundMode.MatchAppBackground -> {
                contentBackdropColor = null
                resolveIconBackgroundForForeground()
            }
            StatusBarBackgroundMode.Transparent -> {
                appBackgroundColor = null
                refreshContentBackdropFromTheme()
            }
            else -> {
                appBackgroundColor = null
                contentBackdropColor = null
                theme = resolveTheme()
            }
        }
    }

    private fun refreshContentBackdropFromTheme() {
        val next = TransparentBackdropResolver.fromAppTheme(
            context = appContext,
            packageName = foregroundPackage,
            systemDarkTheme = preferences.isDark,
        )
        if (!AppThemeBackgroundResolver.isMateriallyDifferent(contentBackdropColor, next)) {
            theme = resolveTheme()
            return
        }
        contentBackdropColor = next
        theme = resolveTheme()
    }

    private fun resolveIconBackgroundForForeground() {
        val pkg = foregroundPackage
        val next = when {
            pkg.isNullOrBlank() -> Color.Black
            MetroAppRegistry.isMetroSuite(pkg) -> Color.Black
            else -> MetroAppBranding.resolveIconForegroundColor(appContext, pkg)
        }
        if (!AppThemeBackgroundResolver.isMateriallyDifferent(appBackgroundColor, next)) {
            theme = resolveTheme()
            return
        }
        appBackgroundColor = next
        theme = resolveTheme()
    }

    fun refreshClock(now: ZonedDateTime = ZonedDateTime.now()) {
        clockText = TrayClockFormatter.format(now, use24Hour = use24HourFormat)
    }

    fun refreshBattery() {
        battery = BatterySource.current(appContext)
    }

    /** Re-reads customise-tab clock / battery-percent toggles and refreshes clock digits. */
    fun refreshDisplayPrefs() {
        use24HourFormat = trayPrefs.use24HourFormat
        showBatteryPercent = trayPrefs.showBatteryPercent
        refreshClock()
    }

    fun refreshDataConnectionLabel() {
        dataConnectionLabel = CellularDataSource.current(appContext)
    }

    fun refreshSignalBars() {
        signalBars = RadioSignalSource.current(appContext)
        // Late-grant: attach listeners once READ_PHONE_STATE becomes available.
        if (telephonyManager == null && CellularSignalSource.canRead(appContext)) {
            registerTelephonyUpdates(appContext)
        }
    }

    fun refreshWifiSignal() {
        signalBars = signalBars.copy(wifiBands = WifiSignalSource.currentBands(appContext))
    }

    fun refreshRingerMute() {
        ringerMuted = RingerMuteSource.isMuted(appContext)
    }

    fun refreshHotspot() {
        hotspotActive = WifiHotspotSource.isActive(appContext)
    }

    fun refreshBluetoothAudio() {
        bluetoothAudio = BluetoothAudioSource.current(appContext)
    }

    fun refreshIconFlags() {
        iconFlags = trayPrefs.iconFlags
    }

    fun refreshLayout() {
        layout = trayPrefs.layout
    }

    fun refreshNotificationPackages() {
        val next = StatusBarNotificationStore.packages()
        if (notificationPackages != next) {
            notificationPackages = next
            if (notificationPackages.isEmpty()) {
                notificationCycleIndex = 0
            } else {
                notificationCycleIndex = notificationCycleIndex.mod(notificationPackages.size)
            }
        }
    }

    /** Advances the notification-app glyph among active packages (call from overlay ticker). */
    fun advanceNotificationCycle() {
        if (notificationPackages.size <= 1) return
        notificationCycleIndex = (notificationCycleIndex + 1) % notificationPackages.size
    }

    fun refreshCellularSignal(signalStrength: SignalStrength? = null) {
        val bars = if (signalStrength != null) {
            CellularSignalLevels.fromSignalStrength(signalStrength)
        } else {
            CellularSignalSource.currentBars(appContext)
        }
        signalBars = signalBars.copy(cellularBars = bars)
    }

    fun expand(nowMs: Long = System.currentTimeMillis()) {
        // Start / home always restores a visible tray — leave fullscreen hide behind.
        if (visibilityMode == TrayVisibilityMode.Hidden) {
            applyVisibilityMode(TrayVisibilityMode.Opaque)
        }
        refreshSignalBars()
        refreshDataConnectionLabel()
        refreshRingerMute()
        refreshHotspot()
        refreshBluetoothAudio()
        refreshNotificationPackages()
        expanded = true
        lastExpandedAtMs = nowMs
    }

    fun collapse() {
        expanded = false
    }

    /** Tap / home always (re)starts the reveal; does not toggle closed mid-hold. */
    fun toggleExpanded(nowMs: Long = System.currentTimeMillis()) {
        expand(nowMs)
    }

    fun tickAutoCollapse(nowMs: Long = System.currentTimeMillis()) {
        if (
            TrayCollapseScheduler.shouldAutoCollapse(
                expanded = expanded,
                lastExpandedAtMs = lastExpandedAtMs,
                nowMs = nowMs,
                animatingIconCount = animatingIconCount(),
                holdMs = trayPrefs.iconHideTimeoutMs,
            )
        ) {
            collapse()
        }
    }

    fun setProgressVisible(visible: Boolean) {
        showProgress = visible
    }

    fun applyVisibilityMode(mode: TrayVisibilityMode) {
        visibilityMode = mode
        theme = resolveTheme()
    }

    /**
     * Applies or clears a temporary shell-overlay fill. [owner] must be
     * [MetroStatusBar.OWNER_NOTIFICATIONS], [MetroStatusBar.OWNER_DIALOG], or
     * [MetroStatusBar.OWNER_VOLUME]; unknown owners are ignored. Volume outranks
     * dialog/notifications when both are set; dialog outranks notifications.
     *
     * Toast / dialog / volume can paint as an underlay (tray transparent over a continuous band)
     * or as an opaque tray fill (exit handoff so the system bar stays covered).
     *
     * [durationMs] is stored for [StatusTray] color morphs so they can match the overlay motion.
     * [underlay] applies while that owner's color is set; clears reset underlay flags.
     */
    fun applyShellFill(
        owner: String?,
        color: Color?,
        durationMs: Int = MetroStatusBar.SHELL_FILL_DURATION_MS_DEFAULT,
        underlay: Boolean = owner == MetroStatusBar.OWNER_VOLUME && color != null,
    ) {
        shellFillAnimationMs = durationMs.coerceAtLeast(0)
        when (owner) {
            MetroStatusBar.OWNER_NOTIFICATIONS -> {
                val nextUnderlay = if (color == null) false else underlay
                if (notificationsShellFill == color && notificationsShellUnderlay == nextUnderlay) {
                    return
                }
                notificationsShellFill = color
                notificationsShellUnderlay = nextUnderlay
            }
            MetroStatusBar.OWNER_DIALOG -> {
                val nextUnderlay = if (color == null) false else underlay
                if (dialogShellFill == color && dialogShellUnderlay == nextUnderlay) {
                    return
                }
                dialogShellFill = color
                dialogShellUnderlay = nextUnderlay
            }
            MetroStatusBar.OWNER_VOLUME -> {
                val nextUnderlay = if (color == null) true else underlay
                if (volumeShellFill == color && volumeShellUnderlay == nextUnderlay) return
                volumeShellFill = color
                volumeShellUnderlay = nextUnderlay
            }
            else -> return
        }
        theme = resolveTheme()
    }

    private fun effectiveShellFill(): Color? =
        volumeShellFill ?: dialogShellFill ?: notificationsShellFill

    /**
     * Active shell overlay paints under the tray (transparent) so one continuous band can animate
     * behind the glyphs. Volume outranks dialog/toast.
     */
    private fun shellFillUnderlay(): Boolean = when {
        volumeShellFill != null -> volumeShellUnderlay
        dialogShellFill != null -> dialogShellUnderlay
        notificationsShellFill != null -> notificationsShellUnderlay
        else -> false
    }

    private fun resolveTheme(): TrayThemeSnapshot =
        TrayThemeResolver.resolve(
            preferences = preferences,
            visibilityMode = visibilityMode,
            backgroundMode = trayPrefs.backgroundMode,
            appBackgroundColor = appBackgroundColor,
            contentBackdropColor = contentBackdropColor,
            shellFillColor = effectiveShellFill(),
            shellFillUnderlay = shellFillUnderlay(),
        )

    /** Hide the Metro tray while the Android notification shade is expanded. */
    fun applyNotificationShadeOpen(open: Boolean) {
        if (notificationShadeOpen == open) return
        notificationShadeOpen = open
        if (open) {
            collapse()
        } else {
            ensureExpandedIfNeverHides()
        }
    }

    /** Hide the Metro tray while Android status bars are immersive-hidden. */
    fun applySystemStatusBarsHidden(hidden: Boolean) {
        if (systemStatusBarsHidden == hidden) return
        systemStatusBarsHidden = hidden
        if (hidden) {
            collapse()
        } else {
            ensureExpandedIfNeverHides()
        }
    }

    /** Keep indicators expanded when setup chooses Never for hide-icons. */
    fun ensureExpandedIfNeverHides(nowMs: Long = System.currentTimeMillis()) {
        if (trayPrefs.neverHidesIcons) {
            expand(nowMs)
        }
    }

    fun registerReceivers(context: Context) {
        val filter = IntentFilter(MetroBroadcasts.ACTION_THEME_CHANGED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(themeReceiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(themeReceiver, filter)
        }
        // Sticky broadcast; the registration call also returns the current battery state.
        val sticky = context.registerReceiver(
            batteryReceiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
        )
        battery = BatterySource.parse(sticky)
        val wifiFilter = IntentFilter().apply {
            addAction(WifiManager.RSSI_CHANGED_ACTION)
            addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION)
            addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
            addAction(WIFI_AP_STATE_CHANGED_ACTION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(wifiReceiver, wifiFilter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(wifiReceiver, wifiFilter)
        }
        val ringerFilter = IntentFilter().apply {
            addAction(VOLUME_CHANGED_ACTION)
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(ringerReceiver, ringerFilter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(ringerReceiver, ringerFilter)
        }
        val bluetoothFilter = IntentFilter().apply {
            addAction(BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED)
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(AudioManager.ACTION_HEADSET_PLUG)
            addAction(AudioManager.ACTION_SCO_AUDIO_STATE_UPDATED)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(bluetoothReceiver, bluetoothFilter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(bluetoothReceiver, bluetoothFilter)
        }
        val timeFilter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(timeReceiver, timeFilter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(timeReceiver, timeFilter)
        }
        StatusBarNotificationStore.addListener(notificationStoreListener)
        refreshIconFlags()
        refreshClock()
        refreshDataConnectionLabel()
        refreshSignalBars()
        refreshRingerMute()
        refreshHotspot()
        refreshBluetoothAudio()
        refreshNotificationPackages()
        registerTelephonyUpdates(context)
    }

    fun unregisterReceivers(context: Context) {
        runCatching { context.unregisterReceiver(themeReceiver) }
        runCatching { context.unregisterReceiver(batteryReceiver) }
        runCatching { context.unregisterReceiver(wifiReceiver) }
        runCatching { context.unregisterReceiver(ringerReceiver) }
        runCatching { context.unregisterReceiver(bluetoothReceiver) }
        runCatching { context.unregisterReceiver(timeReceiver) }
        StatusBarNotificationStore.removeListener(notificationStoreListener)
        unregisterTelephonyUpdates()
    }

    companion object {
        /** Same action string the volume HUD listens on for stream level changes. */
        private const val VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION"
        /** Soft-AP state broadcast (hidden API string, still delivered by WifiManager). */
        private const val WIFI_AP_STATE_CHANGED_ACTION =
            "android.net.wifi.WIFI_AP_STATE_CHANGED"
    }

    private fun registerTelephonyUpdates(context: Context) {
        if (!CellularDataSource.canRead(context) && !CellularSignalSource.canRead(context)) return
        val manager = context.getSystemService(TelephonyManager::class.java) ?: return
        telephonyManager = manager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val callback = object :
                TelephonyCallback(),
                TelephonyCallback.DisplayInfoListener,
                TelephonyCallback.SignalStrengthsListener {
                override fun onDisplayInfoChanged(displayInfo: TelephonyDisplayInfo) {
                    dataConnectionLabel = DataConnectionLabels.fromDisplayInfo(
                        networkType = displayInfo.networkType,
                        overrideNetworkType = displayInfo.overrideNetworkType,
                    )
                }

                override fun onSignalStrengthsChanged(signalStrength: SignalStrength) {
                    refreshCellularSignal(signalStrength)
                }
            }
            telephonyCallback = callback
            runCatching {
                manager.registerTelephonyCallback(context.mainExecutor, callback)
            }.onFailure {
                telephonyManager = null
                telephonyCallback = null
            }
            return
        }

        @Suppress("DEPRECATION")
        val listener = object : PhoneStateListener() {
            @Deprecated("Deprecated in Java")
            override fun onSignalStrengthsChanged(signalStrength: SignalStrength) {
                refreshCellularSignal(signalStrength)
            }
        }
        phoneStateListener = listener
        @Suppress("DEPRECATION")
        runCatching {
            manager.listen(listener, PhoneStateListener.LISTEN_SIGNAL_STRENGTHS)
        }.onFailure {
            telephonyManager = null
            phoneStateListener = null
        }
    }

    private fun unregisterTelephonyUpdates() {
        val manager = telephonyManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val callback = telephonyCallback
            if (manager != null && callback != null) {
                runCatching { manager.unregisterTelephonyCallback(callback) }
            }
            telephonyCallback = null
        } else {
            val listener = phoneStateListener
            if (manager != null && listener != null) {
                @Suppress("DEPRECATION")
                runCatching { manager.listen(listener, PhoneStateListener.LISTEN_NONE) }
            }
            phoneStateListener = null
        }
        telephonyManager = null
    }
}
