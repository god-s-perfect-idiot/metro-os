package com.metro.shell

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.metro.shell.navbar.NavbarOverlayService
import com.metro.shell.notifications.NotificationsOverlayService
import com.metro.shell.statusbar.StatusBarOverlayService
import com.metro.shell.volume.VolumeOverlayService
import com.metro.system.MetroBroadcasts
import com.metro.system.MetroFontScale
import com.metro.system.MetroPreferences
import com.metro.system.MetroThemeMode
import com.metro.system.MetroTypeface

/**
 * Caches the suite theme snapshot once and nudges every running shell overlay to repaint.
 */
class ShellThemeChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != MetroBroadcasts.ACTION_THEME_CHANGED) return
        MetroPreferences(context).cacheThemeSnapshot(
            themeMode = intent.getStringExtra(MetroBroadcasts.EXTRA_THEME_MODE)
                ?.let { MetroThemeMode.fromStorage(it) },
            accentColorHex = intent.getStringExtra(MetroBroadcasts.EXTRA_ACCENT_COLOR),
            fontScale = if (intent.hasExtra(MetroBroadcasts.EXTRA_FONT_SCALE)) {
                intent.getFloatExtra(MetroBroadcasts.EXTRA_FONT_SCALE, MetroFontScale.DEFAULT)
            } else {
                null
            },
            typeface = intent.getStringExtra(MetroBroadcasts.EXTRA_FONT_FAMILY)
                ?.let { MetroTypeface.fromStorage(it) },
        )
        StatusBarOverlayService.requestRefresh(context)
        NavbarOverlayService.requestRefresh(context)
        NotificationsOverlayService.requestRefresh(context)
        VolumeOverlayService.requestRefresh(context)
    }
}
