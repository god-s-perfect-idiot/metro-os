package com.metro.shell

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.metro.shell.statusbar.BluetoothAudioSource

/**
 * Everything the shell asks Android for, in one place.
 *
 * [required] permissions can be granted by the user from the device; the shell shows a toast on
 * every settings change while any of them is missing. [optional] ones unlock extras (silencing
 * stock heads-up, hiding Android's own status icons) and never trigger that toast.
 */
enum class ShellPermission(val required: Boolean) {
    /** `SYSTEM_ALERT_WINDOW` — tray, navbar, toasts and volume HUD windows. */
    Overlay(required = true),

    /** [ShellAccessibilityService] — draws above the system bars, Back / Recents, volume keys. */
    Accessibility(required = true),

    /** [ShellNotificationListenerService] — toasts, tray notification glyph, media sessions. */
    NotificationAccess(required = true),

    /** `READ_PHONE_STATE` — mobile network label and signal bars in the tray. */
    PhoneState(required = true),

    /** `BLUETOOTH_CONNECT` (Android 12+) — headset vs speaker glyph in the tray. */
    Bluetooth(required = true),

    /** `WRITE_SECURE_SETTINGS` — silences stock heads-up. Granted via Shizuku (or adb). */
    WriteSecureSettings(required = false),

    /** Shizuku — hides Android's own status icons under the tray. */
    Shizuku(required = false),
}

object ShellPermissions {
    /** Required permissions that apply on this Android version, in display order. */
    fun required(): List<ShellPermission> = ShellPermission.entries.filter {
        it.required && applies(it)
    }

    fun optional(): List<ShellPermission> = ShellPermission.entries.filter {
        !it.required && applies(it)
    }

    fun applies(permission: ShellPermission): Boolean = when (permission) {
        ShellPermission.Bluetooth -> Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        else -> true
    }

    fun isGranted(context: Context, permission: ShellPermission): Boolean = when (permission) {
        ShellPermission.Overlay -> Settings.canDrawOverlays(context)
        ShellPermission.Accessibility -> ShellAccessibilityService.isEnabled()
        ShellPermission.NotificationAccess -> ShellNotificationListenerService.isEnabled(context)
        ShellPermission.PhoneState -> hasRuntime(context, Manifest.permission.READ_PHONE_STATE)
        ShellPermission.Bluetooth -> BluetoothAudioSource.hasConnectPermission(context)
        ShellPermission.WriteSecureSettings ->
            hasRuntime(context, Manifest.permission.WRITE_SECURE_SETTINGS)
        ShellPermission.Shizuku ->
            com.metro.shell.statusbar.shizuku.ShizukuAvailability.state(context) ==
                com.metro.shell.statusbar.shizuku.ShizukuReadyState.Ready
    }

    fun grantedRequiredCount(context: Context): Int =
        required().count { isGranted(context, it) }

    fun allRequiredGranted(context: Context): Boolean =
        required().all { isGranted(context, it) }

    /** System page where [permission] can be switched on (or off again). */
    fun openSystemSettings(context: Context, permission: ShellPermission) {
        val intent = when (permission) {
            ShellPermission.Overlay -> Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}"),
            )
            ShellPermission.Accessibility -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            ShellPermission.NotificationAccess ->
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            else -> Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}"),
            )
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    /** Runtime permission string for [permission], or null when it is not a runtime grant. */
    fun runtimePermission(permission: ShellPermission): String? = when (permission) {
        ShellPermission.PhoneState -> Manifest.permission.READ_PHONE_STATE
        ShellPermission.Bluetooth ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Manifest.permission.BLUETOOTH_CONNECT
            } else {
                null
            }
        else -> null
    }

    private fun hasRuntime(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) ==
            PackageManager.PERMISSION_GRANTED
}
