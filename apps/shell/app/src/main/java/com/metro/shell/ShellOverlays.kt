package com.metro.shell

import android.content.Context
import android.provider.Settings
import com.metro.shell.navbar.NavbarOverlayService
import com.metro.shell.navbar.NavbarPreferences
import com.metro.shell.notifications.NotificationsOverlayService
import com.metro.shell.notifications.NotificationsPreferences
import com.metro.shell.statusbar.StatusBarOverlayService
import com.metro.shell.statusbar.StatusTrayPreferences
import com.metro.shell.volume.VolumeHudPreferences
import com.metro.shell.volume.VolumeOverlayService

/**
 * Brings every enabled overlay up once the permissions it needs exist.
 *
 * Settings can be switched on before the user has granted anything (the shell only warns with a
 * toast), so the overlay start is deferred: this runs whenever the shell opens, when the
 * accessibility service connects and after boot.
 */
object ShellOverlays {
    fun syncEnabled(context: Context) {
        val app = context.applicationContext
        if (!Settings.canDrawOverlays(app) || !ShellAccessibilityService.isEnabled()) return

        runCatching {
            if (StatusTrayPreferences(app).enabled && !StatusBarOverlayService.isRunning()) {
                StatusBarOverlayService.start(app)
            }
            if (NotificationsPreferences(app).enabled && !NotificationsOverlayService.isRunning()) {
                NotificationsOverlayService.start(app)
            }
            if (VolumeHudPreferences(app).enabled && !VolumeOverlayService.isRunning()) {
                VolumeOverlayService.start(app)
            }
            if (NavbarPreferences(app).enabled && !NavbarOverlayService.isRunning()) {
                NavbarOverlayService.start(app)
            }
        }
    }
}
