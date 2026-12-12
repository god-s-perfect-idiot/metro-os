package com.metro.shell.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.metro.shell.R
import com.metro.shell.ShellPermissions
import com.metro.shell.navbar.NavbarSettingsPage
import com.metro.shell.notifications.NotificationsSettingsPage
import com.metro.shell.statusbar.StatusBarConfigurePage
import com.metro.shell.statusbar.StatusBarSettingsPage
import com.metro.shell.statusbar.StatusBarSettingsState
import com.metro.shell.statusbar.shizuku.ShizukuAvailability
import com.metro.shell.volume.VolumeSettingsPage
import com.metro.ui.MetroSubpageHost
import com.metro.ui.MetroToastHost
import com.metro.ui.metroNavBarPadding
import com.metro.ui.rememberMetroToastController
import rikka.shizuku.Shizuku

/** In-app pages of the shell. [Root] is the `settings | permissions` pivot. */
enum class ShellRoute {
    Root,
    StatusBar,
    StatusBarConfigure,
    Navbar,
    Notifications,
    Volume,
    ;

    fun parent(): ShellRoute = when (this) {
        StatusBarConfigure -> StatusBar
        else -> Root
    }

    companion object {
        const val PIVOT_SETTINGS = 0
        const val PIVOT_PERMISSIONS = 1
    }
}

/** Where a launch intent wants the shell to open. */
data class ShellLaunchTarget(
    val route: ShellRoute = ShellRoute.Root,
    val rootPivot: Int = ShellRoute.PIVOT_SETTINGS,
)

@Composable
fun ShellApp(
    launchTarget: ShellLaunchTarget,
    launchToken: Int,
    tick: Int,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var route by remember(launchToken) { mutableStateOf(launchTarget.route) }
    var rootPivot by remember(launchToken) { mutableIntStateOf(launchTarget.rootPivot) }
    var shizukuTick by remember { mutableIntStateOf(0) }

    val toast = rememberMetroToastController()
    val permissionsToast = stringResource(R.string.shell_permissions_toast)
    val settingChanged: () -> Unit = {
        if (!ShellPermissions.allRequiredGranted(context)) {
            toast.show(permissionsToast)
        }
    }

    val statusBarState = remember { StatusBarSettingsState(context) }
    val onStatusBarRoute =
        route == ShellRoute.StatusBar || route == ShellRoute.StatusBarConfigure
    DisposableEffect(onStatusBarRoute) {
        if (onStatusBarRoute) statusBarState.attach()
        onDispose { if (onStatusBarRoute) statusBarState.detach() }
    }
    LaunchedEffect(tick) { statusBarState.reload() }
    // Pages re-read their preferences when coming back to the root or entering a sub page.
    LaunchedEffect(route) { onRefresh() }

    // Shizuku availability feeds both the status bar page and the permissions pivot.
    DisposableEffect(Unit) {
        val binderReceived = Shizuku.OnBinderReceivedListener { shizukuTick++ }
        val binderDead = Shizuku.OnBinderDeadListener { shizukuTick++ }
        val permissionListener =
            Shizuku.OnRequestPermissionResultListener { requestCode, _ ->
                if (requestCode == ShizukuAvailability.PERMISSION_REQUEST_CODE) {
                    shizukuTick++
                }
            }
        Shizuku.addBinderReceivedListenerSticky(binderReceived)
        Shizuku.addBinderDeadListener(binderDead)
        Shizuku.addRequestPermissionResultListener(permissionListener)
        onDispose {
            Shizuku.removeBinderReceivedListener(binderReceived)
            Shizuku.removeBinderDeadListener(binderDead)
            Shizuku.removeRequestPermissionResultListener(permissionListener)
        }
    }

    CompositionLocalProvider(
        LocalShellTick provides (tick + shizukuTick),
        LocalShellRefresh provides onRefresh,
        LocalShellSettingChanged provides settingChanged,
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            MetroSubpageHost(
                route = route,
                isRoot = { it == ShellRoute.Root },
                parentOf = { it.parent() },
                loadKeyOf = { it },
                onGoBack = { route = route.parent() },
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .metroNavBarPadding(),
                rootContent = {
                    ShellRootScreen(
                        rootPivot = rootPivot,
                        onRootPivotChange = { rootPivot = it },
                        onOpen = { route = it },
                    )
                },
                subpageContent = { current ->
                    when (current) {
                        ShellRoute.StatusBar -> StatusBarSettingsPage(
                            state = statusBarState,
                            onConfigureClick = { route = ShellRoute.StatusBarConfigure },
                        )
                        ShellRoute.StatusBarConfigure -> StatusBarConfigurePage(
                            state = statusBarState,
                        )
                        ShellRoute.Navbar -> NavbarSettingsPage()
                        ShellRoute.Notifications -> NotificationsSettingsPage()
                        ShellRoute.Volume -> VolumeSettingsPage()
                        ShellRoute.Root -> Unit
                    }
                },
            )
            MetroToastHost(
                controller = toast,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}
