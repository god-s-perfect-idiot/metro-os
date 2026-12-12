package com.metro.shell.ui

import android.app.Activity
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.metro.shell.R
import com.metro.shell.ShellPermission
import com.metro.shell.ShellPermissions
import com.metro.shell.statusbar.shizuku.ShizukuAvailability
import com.metro.shell.statusbar.shizuku.ShizukuShell
import com.metro.shell.statusbar.shizuku.ShizukuReadyState
import com.metro.ui.MetroDimens
import com.metro.ui.MetroMessageDialog
import com.metro.ui.MetroText
import com.metro.ui.MetroTextStyle
import com.metro.ui.MetroTheme
import com.metro.ui.MetroToggleSwitch

/**
 * Combined permissions menu. Each row is a toggle that mirrors the real grant: switching it on
 * takes the user to the right Android page (or runtime prompt); switching it off sends them back
 * to the page where it can be revoked.
 */
@Composable
fun ShellPermissionsPage(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val tick = LocalShellTick.current
    val refresh = LocalShellRefresh.current
    // 0 = hidden, otherwise the body string resource to show in the dialog.
    var dialogBody by remember { mutableStateOf(0) }
    var pendingRuntime by remember { mutableStateOf<ShellPermission?>(null) }

    val runtimeLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val requested = pendingRuntime
        pendingRuntime = null
        if (!granted && requested != null) {
            // "Don't ask again" (or already denied twice): Android no longer shows the prompt.
            val activity = context as? Activity
            val runtime = ShellPermissions.runtimePermission(requested)
            val canPrompt = activity != null && runtime != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(activity, runtime)
            if (!canPrompt) ShellPermissions.openSystemSettings(context, requested)
        }
        refresh()
    }

    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val required = ShellPermissions.required()
    val optional = ShellPermissions.optional()
    val grantedCount = remember(tick) { ShellPermissions.grantedRequiredCount(context) }
    val shizukuState = remember(tick) { ShizukuAvailability.state(context) }

    fun request(permission: ShellPermission) {
        val granted = ShellPermissions.isGranted(context, permission)
        when (permission) {
            ShellPermission.Overlay,
            ShellPermission.Accessibility,
            ShellPermission.NotificationAccess,
            -> ShellPermissions.openSystemSettings(context, permission)

            ShellPermission.PhoneState,
            ShellPermission.Bluetooth,
            -> {
                if (granted) {
                    ShellPermissions.openSystemSettings(context, permission)
                } else {
                    val runtime = ShellPermissions.runtimePermission(permission) ?: return
                    pendingRuntime = permission
                    runtimeLauncher.launch(runtime)
                }
            }

            ShellPermission.WriteSecureSettings -> when (shizukuState) {
                ShizukuReadyState.Ready -> {
                    val verb = if (granted) "revoke" else "grant"
                    Thread {
                        val result = ShizukuShell.exec(
                            context,
                            "pm $verb ${context.packageName} " +
                                "android.permission.WRITE_SECURE_SETTINGS",
                        )
                        mainHandler.post {
                            if (!result.ok) {
                                dialogBody = R.string.shell_permission_secure_dialog_failed
                            }
                            refresh()
                        }
                    }.start()
                }
                ShizukuReadyState.NeedPermission -> ShizukuAvailability.requestPermission()
                else -> dialogBody = R.string.shell_permission_secure_dialog_body
            }

            ShellPermission.Shizuku -> when (shizukuState) {
                ShizukuReadyState.NotInstalled -> ShizukuAvailability.openDownload(context)
                ShizukuReadyState.NotRunning ->
                    if (!ShizukuAvailability.openShizuku(context)) {
                        ShizukuAvailability.openDownload(context)
                    }
                ShizukuReadyState.NeedPermission -> ShizukuAvailability.requestPermission()
                ShizukuReadyState.Ready -> ShizukuAvailability.openShizuku(context)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        MetroText(
            text = stringResource(R.string.shell_permissions_intro),
            style = MetroTextStyle.ListItemSubtitle,
            color = MetroTheme.colors.secondaryText,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )
        MetroText(
            text = if (grantedCount == required.size) {
                stringResource(R.string.shell_permissions_summary_all)
            } else {
                stringResource(
                    R.string.shell_permissions_summary_missing,
                    grantedCount,
                    required.size,
                )
            },
            style = MetroTextStyle.ListItemSubtitle,
            color = MetroTheme.colors.accent,
            modifier = Modifier
                .padding(horizontal = MetroDimens.ScreenHorizontalMargin)
                .padding(top = 16.dp),
        )

        SectionLabel(stringResource(R.string.shell_permissions_required))
        required.forEach { permission ->
            PermissionRow(
                permission = permission,
                granted = remember(tick, permission) {
                    ShellPermissions.isGranted(context, permission)
                },
                body = permission.body(shizukuState),
                onToggle = { request(permission) },
            )
        }

        if (optional.isNotEmpty()) {
            SectionLabel(stringResource(R.string.shell_permissions_optional))
            optional.forEach { permission ->
                PermissionRow(
                    permission = permission,
                    granted = remember(tick, permission) {
                        ShellPermissions.isGranted(context, permission)
                    },
                    body = permission.body(shizukuState),
                    onToggle = { request(permission) },
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }

    if (dialogBody != 0) {
        MetroMessageDialog(
            title = stringResource(R.string.shell_permission_secure_dialog_title),
            body = stringResource(dialogBody),
            onDismissRequest = { dialogBody = 0 },
            confirmLabel = stringResource(R.string.shell_permission_secure_dialog_ok),
            onConfirm = { dialogBody = 0 },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    MetroText(
        text = text,
        style = MetroTextStyle.SectionHeader,
        color = MetroTheme.colors.accent,
        modifier = Modifier.padding(
            start = MetroDimens.ScreenHorizontalMargin,
            end = MetroDimens.ScreenHorizontalMargin,
            top = 24.dp,
            bottom = 4.dp,
        ),
    )
}

@Composable
private fun PermissionRow(
    permission: ShellPermission,
    granted: Boolean,
    body: String,
    onToggle: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MetroDimens.ScreenHorizontalMargin)
            .padding(top = 16.dp),
    ) {
        MetroToggleSwitch(
            checked = granted,
            onCheckedChange = { onToggle() },
            label = permission.title(),
            modifier = Modifier.fillMaxWidth(),
        )
        MetroText(
            text = body,
            style = MetroTextStyle.ListItemSubtitle,
            color = MetroTheme.colors.secondaryText,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun ShellPermission.title(): String = stringResource(
    when (this) {
        ShellPermission.Overlay -> R.string.shell_permission_overlay_title
        ShellPermission.Accessibility -> R.string.shell_permission_accessibility_title
        ShellPermission.NotificationAccess -> R.string.shell_permission_notification_title
        ShellPermission.PhoneState -> R.string.shell_permission_phone_title
        ShellPermission.Bluetooth -> R.string.shell_permission_bluetooth_title
        ShellPermission.WriteSecureSettings -> R.string.shell_permission_secure_title
        ShellPermission.Shizuku -> R.string.shell_permission_shizuku_title
    },
)

@Composable
private fun ShellPermission.body(shizukuState: ShizukuReadyState): String = stringResource(
    when (this) {
        ShellPermission.Overlay -> R.string.shell_permission_overlay_body
        ShellPermission.Accessibility -> R.string.shell_permission_accessibility_body
        ShellPermission.NotificationAccess -> R.string.shell_permission_notification_body
        ShellPermission.PhoneState -> R.string.shell_permission_phone_body
        ShellPermission.Bluetooth -> R.string.shell_permission_bluetooth_body
        ShellPermission.WriteSecureSettings -> R.string.shell_permission_secure_body
        ShellPermission.Shizuku -> when (shizukuState) {
            ShizukuReadyState.NotInstalled -> R.string.shell_permission_shizuku_not_installed
            ShizukuReadyState.NotRunning -> R.string.shell_permission_shizuku_not_running
            ShizukuReadyState.NeedPermission -> R.string.shell_permission_shizuku_need_permission
            ShizukuReadyState.Ready -> R.string.shell_permission_shizuku_ready
        }
    },
)
