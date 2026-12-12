package com.metro.shell

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.metro.shell.notifications.HeadsUpController
import com.metro.shell.notifications.NotificationsPreferences
import com.metro.shell.ui.ShellApp
import com.metro.shell.ui.ShellLaunchTarget
import com.metro.shell.ui.ShellRoute
import com.metro.system.MetroStatusBar
import com.metro.ui.MetroActivities
import com.metro.ui.MetroAppPivotShell
import com.metro.ui.MetroSplash
import com.metro.ui.MetroSystemTheme

/**
 * The shell's only activity: a `settings | permissions` pivot, with a sub page per module
 * (status bar, navigation bar, notifications, volume).
 *
 * Other apps (Settings) deep-link into a module with [EXTRA_PAGE].
 */
class MainActivity : ComponentActivity() {
    private var launchTarget by mutableStateOf(ShellLaunchTarget())
    private var launchToken by mutableIntStateOf(0)
    private var tick by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        MetroSplash.install(this)
        super.onCreate(savedInstanceState)
        MetroActivities.applyLaunchTransition(this)
        enableEdgeToEdge()
        launchTarget = targetFor(intent)

        setContent {
            DisposableEffect(this@MainActivity) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) onShellResumed()
                }
                lifecycle.addObserver(observer)
                onDispose { lifecycle.removeObserver(observer) }
            }

            MetroSystemTheme {
                MetroAppPivotShell(
                    modifier = Modifier.fillMaxSize(),
                    onExit = { MetroActivities.finishWithExitTransition(this@MainActivity) },
                ) {
                    ShellApp(
                        launchTarget = launchTarget,
                        launchToken = launchToken,
                        tick = tick,
                        onRefresh = { tick++ },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        launchTarget = targetFor(intent)
        launchToken++
    }

    private fun onShellResumed() {
        tick++
        // Keep the Metro tray visible over this setup activity (it is a normal app window).
        MetroStatusBar.requestVisibility(this, MetroStatusBar.MODE_OPAQUE)
        if (NotificationsPreferences(this).enabled) {
            HeadsUpController.disableStockHeadsUp(this)
            ShellNotificationListenerService.requestHeadsUpSuppression()
        }
        // Overlays enabled before their permissions existed start as soon as the grants land.
        ShellOverlays.syncEnabled(this)
    }

    private fun targetFor(intent: Intent?): ShellLaunchTarget =
        when (intent?.getStringExtra(EXTRA_PAGE)) {
            PAGE_STATUSBAR -> ShellLaunchTarget(ShellRoute.StatusBar)
            PAGE_NAVBAR -> ShellLaunchTarget(ShellRoute.Navbar)
            PAGE_NOTIFICATIONS -> ShellLaunchTarget(ShellRoute.Notifications)
            PAGE_VOLUME -> ShellLaunchTarget(ShellRoute.Volume)
            PAGE_PERMISSIONS ->
                ShellLaunchTarget(ShellRoute.Root, ShellRoute.PIVOT_PERMISSIONS)
            else -> ShellLaunchTarget()
        }

    companion object {
        /** String extra naming the page to open; absent opens the settings pivot. */
        const val EXTRA_PAGE = "com.metro.shell.extra.PAGE"
        const val PAGE_STATUSBAR = "statusbar"
        const val PAGE_NAVBAR = "navbar"
        const val PAGE_NOTIFICATIONS = "notifications"
        const val PAGE_VOLUME = "volume"
        const val PAGE_PERMISSIONS = "permissions"
    }
}
