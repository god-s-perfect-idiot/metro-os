package com.metro.shell.notifications

import com.metro.shell.ShellAccessibilityService
import com.metro.shell.ShellNotificationListenerService
import com.metro.shell.R
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.metro.shell.notifications.ui.ToastBanner
import com.metro.system.MetroAppBranding
import com.metro.system.MetroBroadcasts
import com.metro.system.MetroFontScale
import com.metro.system.MetroPreferences
import com.metro.system.MetroPreferences.Companion.toHexString
import com.metro.system.MetroStatusBar
import com.metro.system.MetroThemeMode
import com.metro.ui.MetroTheme
import com.metro.ui.MetroTransitions
import kotlin.math.roundToInt

/**
 * Foreground service hosting WP8.1 toast banners.
 *
 * The WindowManager view exists only while a toast is visible — same attach/detach pattern as
 * the volume HUD. The window sits at y=0 so the full accent band (tray inset + banner) can flip
 * behind an opaque matching Metro tray. No Action Center and no status-tray chrome.
 */
class NotificationsOverlayService :
    Service(),
    LifecycleOwner,
    SavedStateRegistryOwner,
    ViewModelStoreOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override val viewModelStore = ViewModelStore()

    private var overlayView: ComposeView? = null
    private var overlayManager: WindowManager? = null
    private var currentWindowType: Int? = null
    /** Status-bar / cutout inset; accent extension under the Metro tray (flips with the banner). */
    private var topInsetPx: Int = 0

    private val handler = Handler(Looper.getMainLooper())
    private val toastedKeys = mutableSetOf<String>()
    private val toastedContent = mutableMapOf<String, String>()
    /** groupKey → elapsedRealtime of last toast for that Android notification group. */
    private val recentGroupToastAt = mutableMapOf<String, Long>()
    /** groupKey → content signature of the last toast for that group (burst dedupe). */
    private val recentGroupContent = mutableMapOf<String, String>()
    private val rehostLock = Any()

    var toast by mutableStateOf<ToastSnapshot?>(null)
        private set
    var toastExiting by mutableStateOf(false)
        private set
    var twoRowView by mutableStateOf(false)
        private set
    var darkTheme by mutableStateOf(true)
        private set
    var accent by mutableStateOf(Color(0xFF1BA1E2))
        private set
    /** Toast band + matching tray shell fill (system accent, or app tile bg when dynamic). */
    var toastFill by mutableStateOf(Color(0xFF1BA1E2))
        private set
    private val toastTimeout = Runnable {
        dismissToast()
    }

    private var themeReceiverRegistered = false
    private val themeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != MetroBroadcasts.ACTION_THEME_CHANGED) return
            applyThemeBroadcast(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
        startForeground(NOTIFICATION_ID, buildNotification())
        registerThemeReceiver()
        refreshTheme()
        HeadsUpController.disableStockHeadsUp(this)
        // Listener may already be connected with shade leftovers — mark them seen so starting
        // the overlay does not replay past toasts.
        val (keys, groups) = ShellNotificationListenerService.activeSeenSnapshot()
        seedSeenLocked(keys, groups)
        drainPendingSeenLocked()
        lifecycleRegistry.currentState = Lifecycle.State.STARTED
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
    }

    private fun seedSeenLocked(keys: Collection<String>, groupKeys: Collection<String>) {
        toastedKeys += keys
        val now = SystemClock.elapsedRealtime()
        for (group in groupKeys) {
            recentGroupToastAt[group] = now
        }
    }

    private fun drainPendingSeenLocked() {
        synchronized(pendingSeenLock) {
            if (pendingSeenKeys.isEmpty() && pendingSeenGroups.isEmpty()) return
            seedSeenLocked(pendingSeenKeys.toList(), pendingSeenGroups.toList())
            pendingSeenKeys.clear()
            pendingSeenGroups.clear()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_REFRESH -> handler.post { refreshTheme() }
            ACTION_SHOW_TEST -> handler.post { showTestToast() }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        handler.removeCallbacks(toastTimeout)
        handler.removeCallbacksAndMessages(null)
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        unregisterThemeReceiver()
        clearTrayShellFill()
        removeOverlay()
        HeadsUpController.restoreStockHeadsUp(this)
        viewModelStore.clear()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun registerThemeReceiver() {
        if (themeReceiverRegistered) return
        val filter = IntentFilter(MetroBroadcasts.ACTION_THEME_CHANGED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(themeReceiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(themeReceiver, filter)
        }
        themeReceiverRegistered = true
    }

    private fun unregisterThemeReceiver() {
        if (!themeReceiverRegistered) return
        runCatching { unregisterReceiver(themeReceiver) }
        themeReceiverRegistered = false
    }

    /**
     * Prefer broadcast extras (same as [com.metro.ui.MetroSystemTheme]) so accent updates
     * without racing a still-waking Settings ContentProvider.
     */
    private fun applyThemeBroadcast(intent: Intent) {
        val prefs = MetroPreferences(this)
        val modeExtra = intent.getStringExtra(MetroBroadcasts.EXTRA_THEME_MODE)
        val accentExtra = intent.getStringExtra(MetroBroadcasts.EXTRA_ACCENT_COLOR)
        val fontExtra = if (intent.hasExtra(MetroBroadcasts.EXTRA_FONT_SCALE)) {
            intent.getFloatExtra(MetroBroadcasts.EXTRA_FONT_SCALE, MetroFontScale.DEFAULT)
        } else {
            null
        }
        prefs.cacheThemeSnapshot(
            themeMode = modeExtra?.let { MetroThemeMode.fromStorage(it) },
            accentColorHex = accentExtra,
            fontScale = fontExtra,
        )
        modeExtra?.let { darkTheme = MetroThemeMode.fromStorage(it) == MetroThemeMode.Dark }
        accentExtra?.let { accent = MetroPreferences.parseAccentHex(it) }
        if (modeExtra == null || accentExtra == null) {
            prefs.pullThemeFromProvider()
            if (modeExtra == null) darkTheme = prefs.isDark
            if (accentExtra == null) accent = prefs.accentColor
        }
        toast?.let { current ->
            toastFill = resolveToastFill(current.packageName, NotificationsPreferences(this))
            requestTrayShellFill()
        }
    }

    private fun refreshTheme() {
        val prefs = MetroPreferences(this)
        prefs.pullThemeFromProvider()
        darkTheme = prefs.isDark
        accent = prefs.accentColor
    }

    private fun showToast(snapshot: ToastSnapshot) {
        // Pick up any accent missed while the toast window was torn down.
        refreshTheme()
        val prefs = NotificationsPreferences(this)
        twoRowView = prefs.twoRowView
        toastFill = resolveToastFill(snapshot.packageName, prefs)
        toastExiting = false
        toast = snapshot
        handler.removeCallbacks(toastTimeout)
        handler.postDelayed(toastTimeout, prefs.toastDurationMs)
        // Attach first, then tint + raise the Metro tray above this band so glyphs stay on top.
        // Raising before attach leaves the toast on top and hides tray glyphs.
        ensureOverlayShowing()
        requestTrayShellFill()
    }

    /**
     * System accent by default; optional setup toggle uses the notifying app's Start tile /
     * icon background (same brand fill as launcher tiles).
     */
    private fun resolveToastFill(packageName: String, prefs: NotificationsPreferences): Color {
        if (!prefs.dynamicToastBackground) return accent
        return MetroAppBranding.loadAppIconAsset(this, packageName).backgroundColor
    }

    private fun showTestToast() {
        showToast(
            ToastSnapshot(
                key = "test:${System.currentTimeMillis()}",
                packageName = packageName,
                title = getString(R.string.ntf_test_toast_title),
                body = getString(R.string.ntf_test_toast_body),
            ),
        )
    }

    /** Open the notifying app immediately, then flip the toast away. */
    private fun acknowledgeToast() {
        val current = toast ?: return
        if (toastExiting) return
        // Fire content intent in the tap callback — waiting for the exit flip loses BAL.
        ShellNotificationListenerService.openNotification(current.key)
        dismissToast()
    }

    private fun dismissToast() {
        handler.removeCallbacks(toastTimeout)
        if (toast == null || toastExiting) return
        toastExiting = true
        // Morph tray accent away in lockstep with the full-band exit flip.
        clearTrayShellFill()
    }

    private fun finishExit() {
        if (!toastExiting) return
        toastExiting = false
        toast = null
        removeOverlay()
        clearTrayShellFill()
    }

    /**
     * Opaque Metro tray matching the toast accent, raised above this window so the full band
     * flips behind the tray. Must run **after** attach so [raiseTray] stacks correctly.
     */
    private fun requestTrayShellFill() {
        MetroStatusBar.requestShellFill(
            this,
            MetroStatusBar.OWNER_NOTIFICATIONS,
            toastFill.toHexString(),
            durationMs = MetroTransitions.JumpListFlipMs,
            underlay = false,
        )
    }

    private fun clearTrayShellFill() {
        MetroStatusBar.requestShellFill(
            this,
            MetroStatusBar.OWNER_NOTIFICATIONS,
            null,
            durationMs = MetroTransitions.JumpListFlipMs,
            underlay = false,
        )
    }

    private fun ensureOverlayShowing() {
        synchronized(rehostLock) {
            if (overlayView != null) return
            attachOverlay()
        }
    }

    private fun rehostOverlay() {
        synchronized(rehostLock) {
            val wasVisible = toast != null
            removeOverlayLocked()
            if (wasVisible) {
                attachOverlay()
            }
        }
    }

    private fun attachOverlay() {
        val accessibilityHost = ShellAccessibilityService.getInstance()
        val host: Context = accessibilityHost ?: this
        val windowType =
            if (accessibilityHost != null) {
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
            } else {
                applicationOverlayWindowType()
            }
        topInsetPx = statusBarInsetPx()
        val composeView = ComposeView(host).apply {
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            clipChildren = false
            clipToPadding = false
            suppressSystemBarInsets()
            setViewTreeLifecycleOwner(this@NotificationsOverlayService)
            setViewTreeSavedStateRegistryOwner(this@NotificationsOverlayService)
            setViewTreeViewModelStoreOwner(this@NotificationsOverlayService)
            setContent {
                MetroTheme(darkTheme = darkTheme, accent = accent) {
                    val current = toast
                    val density = LocalDensity.current
                    val topInsetDp = remember(topInsetPx, density.density) {
                        (topInsetPx / density.density + 0.5f).toInt()
                    }
                    if (current != null) {
                        ToastBanner(
                            toast = current,
                            accent = toastFill,
                            exiting = toastExiting,
                            onTap = { acknowledgeToast() },
                            onSwipeDismiss = { dismissToast() },
                            onExitFinished = { handler.post { finishExit() } },
                            topInsetDp = topInsetDp,
                            twoRowView = twoRowView,
                        )
                    }
                }
            }
        }
        val manager = host.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        runCatching {
            // y=0: full accent band flips behind the opaque Metro tray raised after attach.
            manager.addView(
                composeView,
                createLayoutParams(
                    windowType,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    yPx = 0,
                ),
            )
            overlayView = composeView
            overlayManager = manager
            currentWindowType = windowType
        }.onFailure { Log.e(TAG, "Failed to attach toast overlay", it) }
    }

    private fun removeOverlay() {
        synchronized(rehostLock) {
            removeOverlayLocked()
        }
    }

    private fun removeOverlayLocked() {
        overlayView?.let { view -> runCatching { overlayManager?.removeView(view) } }
        overlayView = null
        overlayManager = null
        currentWindowType = null
        topInsetPx = 0
    }

    private fun createLayoutParams(
        windowType: Int,
        heightPx: Int,
        yPx: Int,
    ): WindowManager.LayoutParams =
        WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            heightPx,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = yPx
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                fitInsetsTypes = 0
                fitInsetsSides = 0
            }
        }

    /**
     * Top of the Metro tray / system status-bar region, including notch or hole-punch.
     * Extends the flipping accent band under the tray so the pivot is not inset-offset.
     */
    private fun statusBarInsetPx(): Int {
        val density = resources.displayMetrics.density
        val topPx: Int =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val wm = getSystemService(WINDOW_SERVICE) as WindowManager
                val insets = wm.currentWindowMetrics.windowInsets
                val statusBars = insets.getInsets(WindowInsets.Type.statusBars())
                val cutoutTop = insets.displayCutout?.safeInsetTop ?: 0
                maxOf(statusBars.top, cutoutTop)
            } else {
                val resId = resources.getIdentifier("status_bar_height", "dimen", "android")
                if (resId > 0) {
                    resources.getDimensionPixelSize(resId)
                } else {
                    (24 * density).toInt()
                }
            }
        val minTrayPx = (MetroStatusBar.HEIGHT_DP * density).roundToInt()
        return maxOf(topPx, minTrayPx)
    }

    private fun View.suppressSystemBarInsets() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            setOnApplyWindowInsetsListener { _, _ -> WindowInsets.CONSUMED }
        } else {
            @Suppress("DEPRECATION")
            systemUiVisibility = systemUiVisibility or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        }
    }

    private fun applicationOverlayWindowType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

    private fun buildNotification(): Notification {
        val channelId = "metro_notifications_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(
                    channelId,
                    getString(R.string.ntf_overlay_notification_title),
                    NotificationManager.IMPORTANCE_LOW,
                ),
            )
        }
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle(getString(R.string.ntf_overlay_notification_title))
            .setContentText(getString(R.string.ntf_overlay_notification_body))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val TAG = "NotificationsOverlay"
        private const val NOTIFICATION_ID = 1008
        private const val ACTION_REFRESH = "com.metro.notifications.action.REFRESH"
        private const val ACTION_SHOW_TEST = "com.metro.notifications.action.SHOW_TEST"
        /**
         * Child + summary often post in the same burst. Identical copy inside this window is
         * suppressed; newer copy replaces the visible toast so group peeks stay realtime.
         */
        private const val GROUP_DEBOUNCE_MS = 750L

        private val pendingSeenLock = Any()
        private val pendingSeenKeys = mutableSetOf<String>()
        private val pendingSeenGroups = mutableSetOf<String>()

        @Volatile
        private var instance: NotificationsOverlayService? = null

        fun isRunning(): Boolean = instance != null

        fun onAccessibilityServiceConnected() {
            instance?.handler?.post { instance?.rehostOverlay() }
        }

        fun onAccessibilityServiceDisconnected() {
            instance?.handler?.post { instance?.rehostOverlay() }
        }

        fun start(context: Context) {
            val intent = Intent(context, NotificationsOverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, NotificationsOverlayService::class.java))
        }

        fun applyMasterToggle(context: Context, enabled: Boolean) {
            val prefs = NotificationsPreferences(context)
            prefs.enabled = enabled
            if (!enabled) {
                ShellNotificationListenerService.clearHeadsUpSuppression()
                HeadsUpController.restoreStockHeadsUp(context)
                stop(context)
                return
            }
            // Suppress stock peeks as soon as Metro owns toasts — do not wait for FGS attach.
            HeadsUpController.disableStockHeadsUp(context)
            ShellNotificationListenerService.requestHeadsUpSuppression()
            if (!Settings.canDrawOverlays(context) || !ShellAccessibilityService.isEnabled()) {
                return
            }
            start(context)
        }

        fun requestRefresh(context: Context) {
            if (!NotificationsPreferences(context).enabled || instance == null) return
            val intent = Intent(context, NotificationsOverlayService::class.java).apply {
                action = ACTION_REFRESH
            }
            context.startService(intent)
        }

        /** Raises a sample toast from the setup screen. Requires the overlay FGS to be allowed. */
        fun showTestToast(context: Context) {
            if (!NotificationsPreferences(context).enabled) return
            if (!Settings.canDrawOverlays(context) || !ShellAccessibilityService.isEnabled()) {
                return
            }
            val intent = Intent(context, NotificationsOverlayService::class.java).apply {
                action = ACTION_SHOW_TEST
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && instance == null) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        /**
         * Mark shade notifications as already-seen without raising a toast.
         * Used when the listener connects (Android re-delivers every active notification).
         */
        fun seedSeenNotifications(keys: Collection<String>, groupKeys: Collection<String>) {
            val svc = instance
            if (svc == null) {
                synchronized(pendingSeenLock) {
                    pendingSeenKeys += keys
                    pendingSeenGroups += groupKeys
                }
                return
            }
            svc.handler.post {
                svc.seedSeenLocked(keys, groupKeys)
            }
        }

        /**
         * Remember a key without raising a toast (self-reply echoes, count-only summaries,
         * critical interrupts handled by stock SystemUI).
         */
        fun markSeenQuietly(key: String, groupKey: String?, contentSignature: String) {
            val svc = instance
            if (svc == null) {
                synchronized(pendingSeenLock) {
                    pendingSeenKeys += key
                    groupKey?.let { pendingSeenGroups += it }
                }
                return
            }
            svc.handler.post {
                svc.toastedKeys += key
                svc.toastedContent[key] = contentSignature
                if (groupKey != null) {
                    svc.recentGroupToastAt[groupKey] = SystemClock.elapsedRealtime()
                    svc.recentGroupContent[groupKey] = contentSignature
                }
            }
        }

        fun considerToast(
            packageName: String,
            key: String,
            groupKey: String?,
            flags: Int,
            importance: Int,
            matchesInterruptionFilter: Boolean,
            screenInteractive: Boolean,
            isActiveCall: Boolean,
            onlyAlertOnce: Boolean,
            title: String,
            body: String?,
            groupTitle: String? = null,
            contentSignature: String,
        ) {
            val svc = instance ?: return
            svc.handler.post {
                svc.drainPendingSeenLocked()
                val previousSignature = svc.toastedContent[key]
                val already = key in svc.toastedKeys
                // Seeded keys have no signature yet — treat reconnect dumps as unchanged.
                val contentChanged =
                    previousSignature != null && previousSignature != contentSignature
                val alreadySeenWithoutAlert = already && !contentChanged
                val onlyAlertOnceAlreadyShown = already && onlyAlertOnce && !contentChanged
                val groupDup = groupKey?.let { gk ->
                    val at = svc.recentGroupToastAt[gk] ?: return@let false
                    val recent = SystemClock.elapsedRealtime() - at < GROUP_DEBOUNCE_MS
                    recent && svc.recentGroupContent[gk] == contentSignature
                } == true
                // Identical copy in the same group burst (child + summary twin) — skip.
                if (groupDup) return@post

                val show = ToastDecision.shouldShow(
                    packageName = packageName,
                    flags = flags,
                    importance = importance,
                    matchesInterruptionFilter = matchesInterruptionFilter,
                    screenInteractive = screenInteractive,
                    isActiveCall = isActiveCall,
                    onlyAlertOnceAlreadyShown = onlyAlertOnceAlreadyShown,
                    alreadySeenWithoutAlert = alreadySeenWithoutAlert,
                )
                if (!show) {
                    // Remember shade refreshes so reconnect / ranking churn stays quiet.
                    if (already || importance >= NotificationManager.IMPORTANCE_DEFAULT) {
                        svc.toastedKeys += key
                        if (contentChanged || key !in svc.toastedContent) {
                            svc.toastedContent[key] = contentSignature
                        }
                    }
                    return@post
                }
                svc.toastedKeys += key
                svc.toastedContent[key] = contentSignature
                if (groupKey != null) {
                    svc.recentGroupToastAt[groupKey] = SystemClock.elapsedRealtime()
                    svc.recentGroupContent[groupKey] = contentSignature
                }
                val resolvedTitle = title.ifEmpty { body.orEmpty() }.ifEmpty { packageName }
                svc.showToast(
                    ToastSnapshot(
                        key = key,
                        packageName = packageName,
                        title = resolvedTitle,
                        body = if (title.isEmpty()) null else body,
                        groupTitle = groupTitle?.trim()?.takeIf { it.isNotEmpty() },
                    ),
                )
            }
        }

        fun onNotificationRemoved(key: String, groupKey: String?) {
            instance?.handler?.post {
                instance?.toastedKeys?.remove(key)
                instance?.toastedContent?.remove(key)
                groupKey?.let { gk ->
                    instance?.recentGroupToastAt?.remove(gk)
                    instance?.recentGroupContent?.remove(gk)
                }
                if (instance?.toast?.key == key) {
                    instance?.dismissToast()
                }
            }
        }
    }
}
