package com.metro.shell

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.metro.shell.navbar.NavbarChromeHost
import com.metro.shell.notifications.NotificationsOverlayService
import com.metro.shell.statusbar.StatusBarChromeHost
import com.metro.shell.volume.VolumeKeyHost
import java.util.concurrent.atomic.AtomicReference

/**
 * The single accessibility service for the whole Metro shell.
 *
 * One toggle in Android's accessibility settings powers every overlay surface:
 *
 * - status tray ([StatusBarChromeHost]) — `TYPE_ACCESSIBILITY_OVERLAY` above the system bar,
 *   shade / immersive / foreground-app probing
 * - navigation bar ([NavbarChromeHost]) — soft-key overlay, Back / Recents global actions
 * - toast banners ([NotificationsOverlayService]) — accessibility-hosted banner window
 * - volume HUD ([VolumeKeyHost]) — rocker key filter + HUD window
 *
 * Overlay services look this service up through [getInstance] and use it as the
 * `WindowManager` host context.
 */
class ShellAccessibilityService : AccessibilityService() {
    private lateinit var statusBar: StatusBarChromeHost
    private lateinit var navbar: NavbarChromeHost
    private lateinit var volume: VolumeKeyHost

    override fun onServiceConnected() {
        instance.set(this)
        // Force the union config even if a cached service config predates the XML — interactive
        // windows are required for shade / foreground detection, key filtering for volume.
        serviceInfo = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOWS_CHANGED or
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.DEFAULT or
                AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS or
                AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS or
                AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
            notificationTimeout = EVENT_TIMEOUT_MS
        }
        statusBar = StatusBarChromeHost(this)
        navbar = NavbarChromeHost(this)
        volume = VolumeKeyHost(this)

        statusBar.onConnected()
        navbar.onConnected()
        volume.onConnected()
        NotificationsOverlayService.onAccessibilityServiceConnected()
        // Overlays whose master toggle was switched on before this grant can start now.
        ShellOverlays.syncEnabled(this)
    }

    override fun onDestroy() {
        instance.compareAndSet(this, null)
        if (::statusBar.isInitialized) {
            statusBar.onDestroy()
            navbar.onDestroy()
            volume.onDestroy()
            NotificationsOverlayService.onAccessibilityServiceDisconnected()
        }
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !::statusBar.isInitialized) return
        statusBar.onAccessibilityEvent(event)
        navbar.onAccessibilityEvent(event)
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (!::volume.isInitialized) return false
        return volume.onKeyEvent(event)
    }

    override fun onInterrupt() = Unit

    companion object {
        private const val EVENT_TIMEOUT_MS = 16L

        private val instance = AtomicReference<ShellAccessibilityService?>()

        fun getInstance(): ShellAccessibilityService? = instance.get()

        fun isEnabled(): Boolean = instance.get() != null

        /** Opens the Android notification shade (swipe-down equivalent). */
        fun openNotificationShade(): Boolean {
            val service = instance.get() ?: return false
            return service.performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
        }

        fun performBack(): Boolean {
            val service = instance.get() ?: return false
            return service.performGlobalAction(GLOBAL_ACTION_BACK)
        }

        fun performRecents(): Boolean {
            val service = instance.get() ?: return false
            return service.performGlobalAction(GLOBAL_ACTION_RECENTS)
        }
    }
}
