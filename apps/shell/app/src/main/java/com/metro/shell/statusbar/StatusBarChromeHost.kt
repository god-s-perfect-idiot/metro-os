package com.metro.shell.statusbar

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent

/**
 * Status-tray half of the shared [com.metro.shell.ShellAccessibilityService].
 *
 * The tray is hosted as a `TYPE_ACCESSIBILITY_OVERLAY` window (see [StatusBarOverlayService]): a
 * plain `SYSTEM_ALERT_WINDOW` (`TYPE_APPLICATION_OVERLAY`) is always layered *below* the system
 * status bar, so the tray would be painted behind it and stay invisible. An accessibility overlay
 * is layered *above* the system bars, which is the only non-root way to draw the WP8.1 tray over
 * the Android status bar.
 *
 * Also watches interactive windows so the tray can hide while the Android notification shade is
 * open or while system status bars are immersive-hidden (fullscreen), and reports the foreground
 * package for match-app fill / transparent glyph contrast (theme attrs — no screenshots).
 */
class StatusBarChromeHost(private val service: AccessibilityService) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val chromePoll = Runnable { publishChromeState() }

    fun onConnected() {
        StatusBarOverlayService.onAccessibilityServiceConnected()
        publishChromeState()
    }

    fun onDestroy() {
        mainHandler.removeCallbacks(chromePoll)
        StatusBarOverlayService.onAccessibilityServiceDisconnected()
    }

    fun onAccessibilityEvent(event: AccessibilityEvent) {
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOWS_CHANGED,
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            -> scheduleChromeProbe(event)

            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED,
            -> {
                // Content churn is noisy across apps; only care when SystemUI is the source.
                if (NotificationShadeDetector.isSystemUiPackage(event.packageName?.toString())) {
                    scheduleChromeProbe(event)
                }
            }
        }
    }

    private fun scheduleChromeProbe(event: AccessibilityEvent) {
        if (
            NotificationShadeDetector.isShadeRelatedEvent(
                packageName = event.packageName,
                className = event.className,
            )
        ) {
            StatusBarOverlayService.onNotificationShadeOpenChanged(true)
        }
        mainHandler.removeCallbacks(chromePoll)
        // Immediate probe + short follow-up — shade / immersive bounds often settle after the event.
        mainHandler.post(chromePoll)
        mainHandler.postDelayed(chromePoll, CHROME_POLL_FOLLOWUP_MS)
    }

    private fun publishChromeState() {
        val wm = service.getSystemService(AccessibilityService.WINDOW_SERVICE) as WindowManager
        val windows = service.windows
        val shadeOpen = NotificationShadeDetector.isShadeOpen(windows, screenHeightPx(wm))
        StatusBarOverlayService.onNotificationShadeOpenChanged(shadeOpen)
        StatusBarOverlayService.onSystemStatusBarsHiddenChanged(
            SystemStatusBarsDetector.areHidden(wm),
        )
        StatusBarOverlayService.onForegroundPackageChanged(
            ForegroundAppDetector.foregroundPackage(windows),
        )
    }

    private fun screenHeightPx(wm: WindowManager): Int {
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            wm.currentWindowMetrics.bounds.height()
        } else {
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            wm.defaultDisplay.getRealMetrics(metrics)
            metrics.heightPixels
        }
    }

    private companion object {
        const val CHROME_POLL_FOLLOWUP_MS = 120L
    }
}
