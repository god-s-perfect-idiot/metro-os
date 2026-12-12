package com.metro.shell

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.metro.shell.navbar.NavbarOverlayService
import com.metro.shell.navbar.NavbarPreferences
import com.metro.shell.notifications.HeadsUpController
import com.metro.shell.notifications.NotificationsOverlayService
import com.metro.shell.notifications.NotificationsPreferences
import com.metro.shell.statusbar.StatusBarOverlayService
import com.metro.shell.statusbar.StatusTrayPreferences
import com.metro.shell.statusbar.shizuku.SystemStatusBarHider
import com.metro.shell.volume.VolumeHudPreferences
import com.metro.shell.volume.VolumeOverlayService

/**
 * Brings every enabled shell overlay up after boot when its master toggle is on and overlay
 * permission is already granted — matching always-on system-chrome behavior on Windows Phone
 * once the user has opted in from the Shell app.
 *
 * Also re-applies Shizuku SystemUI icon hide when that preference is on (Shizuku must already be
 * running after boot — wireless-debug start is manual).
 */
class ShellBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return

        val tray = StatusTrayPreferences(context)
        if (tray.hideSystemStatusBar) {
            SystemStatusBarHider.applyDesiredAsync(context)
        }

        val notifications = NotificationsPreferences(context)
        if (notifications.enabled) {
            HeadsUpController.disableStockHeadsUp(context)
            ShellNotificationListenerService.requestHeadsUpSuppression()
        }

        if (!Settings.canDrawOverlays(context)) return
        if (tray.enabled) StatusBarOverlayService.start(context)
        if (notifications.enabled) NotificationsOverlayService.start(context)
        if (VolumeHudPreferences(context).enabled) VolumeOverlayService.start(context)
        if (NavbarPreferences(context).enabled) NavbarOverlayService.start(context)
    }
}
