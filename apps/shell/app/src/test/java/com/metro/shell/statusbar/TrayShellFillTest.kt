package com.metro.shell.statusbar

import androidx.compose.ui.graphics.Color
import com.metro.system.MetroPreferences
import com.metro.system.MetroStatusBar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class TrayShellFillTest {
    private lateinit var trayState: TrayState

    @Before
    fun setUp() {
        val context = RuntimeEnvironment.getApplication()
        MetroPreferences(context).themeMode = com.metro.system.MetroThemeMode.Dark
        trayState = TrayState(context)
    }

    @Test
    fun volumeOutranksNotifications() {
        trayState.applyShellFill(
            MetroStatusBar.OWNER_NOTIFICATIONS,
            Color(0xFF1BA1E2),
            underlay = true,
        )
        assertEquals(Color.Transparent, trayState.theme.backgroundColor)

        trayState.applyShellFill(MetroStatusBar.OWNER_VOLUME, Color(0xFF252525), underlay = false)
        assertEquals(Color(0xFF252525), trayState.theme.backgroundColor)
        assertEquals(Color.White, trayState.theme.foregroundColor)

        trayState.applyShellFill(MetroStatusBar.OWNER_VOLUME, null)
        assertEquals(Color.Transparent, trayState.theme.backgroundColor)

        trayState.applyShellFill(MetroStatusBar.OWNER_NOTIFICATIONS, null)
        assertNull(trayState.notificationsShellFill)
        assertNull(trayState.volumeShellFill)
    }

    @Test
    fun notificationsShellFill_defaultsOpaqueAccent() {
        trayState.applyShellFill(
            MetroStatusBar.OWNER_NOTIFICATIONS,
            Color(0xFF1BA1E2),
        )
        assertEquals(Color(0xFF1BA1E2), trayState.theme.backgroundColor)
        assertEquals(false, trayState.notificationsShellUnderlay)
    }

    @Test
    fun notificationsUnderlay_keepsTransparentTray() {
        trayState.applyShellFill(
            MetroStatusBar.OWNER_NOTIFICATIONS,
            Color(0xFF1BA1E2),
            underlay = true,
        )
        assertEquals(Color.Transparent, trayState.theme.backgroundColor)
        assertEquals(Color(0xFF1BA1E2), trayState.theme.backdropColor)
        assertEquals(true, trayState.notificationsShellUnderlay)
    }

    @Test
    fun volumeShellFill_staysOpaqueCharcoal() {
        trayState.applyShellFill(
            MetroStatusBar.OWNER_VOLUME,
            Color(0xFF252525),
            underlay = false,
        )
        assertEquals(Color(0xFF252525), trayState.theme.backgroundColor)
        assertEquals(false, trayState.volumeShellUnderlay)
    }

    @Test
    fun applyShellFill_storesAnimationDuration() {
        trayState.applyShellFill(
            MetroStatusBar.OWNER_NOTIFICATIONS,
            Color(0xFF1BA1E2),
            durationMs = 300,
        )
        assertEquals(300, trayState.shellFillAnimationMs)
        assertEquals(300, trayState.snapshot.shellFillAnimationMs)
    }

    @Test
    fun dialogShellFill_outranksNotifications() {
        trayState.applyShellFill(
            MetroStatusBar.OWNER_NOTIFICATIONS,
            Color(0xFF1BA1E2),
        )
        trayState.applyShellFill(
            MetroStatusBar.OWNER_DIALOG,
            Color(0xFF1F1F1F),
            underlay = false,
        )
        assertEquals(Color(0xFF1F1F1F), trayState.theme.backgroundColor)
        assertEquals(false, trayState.dialogShellUnderlay)

        trayState.applyShellFill(MetroStatusBar.OWNER_DIALOG, null)
        assertEquals(Color(0xFF1BA1E2), trayState.theme.backgroundColor)
        trayState.applyShellFill(MetroStatusBar.OWNER_NOTIFICATIONS, null)
    }

    @Test
    fun unknownOwner_isIgnored() {
        trayState.applyShellFill("unknown", Color(0xFFFF0000))
        assertNull(trayState.notificationsShellFill)
        assertNull(trayState.dialogShellFill)
        assertNull(trayState.volumeShellFill)
    }
}
