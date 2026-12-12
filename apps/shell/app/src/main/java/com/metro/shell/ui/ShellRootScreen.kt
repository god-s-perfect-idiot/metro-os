package com.metro.shell.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.metro.shell.R
import com.metro.shell.navbar.NavbarPreferences
import com.metro.shell.navbar.SystemNavigationMode
import com.metro.shell.notifications.NotificationsPreferences
import com.metro.shell.statusbar.StatusTrayPreferences
import com.metro.shell.volume.VolumeHudPreferences
import com.metro.ui.MetroAppTitle
import com.metro.ui.MetroListItem
import com.metro.ui.MetroListPivotController
import com.metro.ui.MetroPivot
import com.metro.ui.MetroStaggeredPivotEnter
import com.metro.ui.MetroTransitions
import com.metro.ui.rememberMetroListPivotController
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

/** Same row height the Settings app uses for system rows with a value subtitle. */
private val ShellRowHeight = 76.dp

/** Stagger index 0 is pivot chrome; list rows start at 1. */
private const val ListStaggerStart = 1

private data class ShellRow(
    val key: String,
    val title: String,
    val subtitle: String,
    val route: ShellRoute,
)

/**
 * Shell root: pivot `settings | permissions`. The first pivot lists the four shell modules like
 * the Settings app; the second is the combined permissions menu.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShellRootScreen(
    rootPivot: Int,
    onRootPivotChange: (Int) -> Unit,
    onOpen: (ShellRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(initialPage = rootPivot, pageCount = { 2 })
    val scope = rememberCoroutineScope()
    val pivotTitles = listOf(
        stringResource(R.string.shell_pivot_settings),
        stringResource(R.string.shell_pivot_permissions),
    )
    val listPivot = rememberMetroListPivotController(lastStaggerIndex = ModuleRowCount)

    LaunchedEffect(rootPivot) {
        if (pagerState.currentPage != rootPivot && !pagerState.isScrollInProgress) {
            pagerState.scrollToPage(rootPivot)
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage to pagerState.isScrollInProgress }
            .filter { (_, scrolling) -> !scrolling }
            .distinctUntilChanged()
            .collect { (page, _) -> onRootPivotChange(page) }
    }

    MetroPivot(
        titles = pivotTitles,
        pagerState = pagerState,
        modifier = modifier.fillMaxSize(),
        chromeStaggerLoadKey = listPivot.loadKey,
        chromeStaggerExiting = listPivot.exiting,
        chromeStaggerSkipEnter = listPivot.skipEnterFor(staggerIndex = 0),
        userScrollEnabled = !listPivot.exiting,
        header = {
            MetroAppTitle(title = stringResource(R.string.shell_app_title))
        },
        onTitleClick = { index ->
            if (listPivot.exiting) return@MetroPivot
            scope.launch {
                pagerState.animateScrollToPage(
                    page = index,
                    animationSpec = MetroTransitions.pivotTween(),
                )
            }
        },
    ) { page ->
        when (page) {
            ShellRoute.PIVOT_SETTINGS -> ShellModuleList(
                listPivot = listPivot,
                onOpen = onOpen,
            )
            else -> ShellPermissionsPage()
        }
    }
}

private const val ModuleRowCount = 4

private data class ModuleStatus(
    val statusBarOn: Boolean,
    val navbarOn: Boolean,
    val notificationsOn: Boolean,
    val volumeOn: Boolean,
    val threeButton: Boolean,
)

@Composable
private fun ShellModuleList(
    listPivot: MetroListPivotController,
    onOpen: (ShellRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val tick = LocalShellTick.current
    val on = stringResource(R.string.shell_row_on)
    val off = stringResource(R.string.shell_row_off)
    val needsThreeButton = stringResource(R.string.shell_row_navbar_needs_three_button)

    // [tick] re-reads the preferences after returning from a sub page or Android settings.
    val status = remember(tick) {
        ModuleStatus(
            statusBarOn = StatusTrayPreferences(context).enabled,
            navbarOn = NavbarPreferences(context).enabled,
            notificationsOn = NotificationsPreferences(context).enabled,
            volumeOn = VolumeHudPreferences(context).enabled,
            threeButton = SystemNavigationMode.isThreeButton(context),
        )
    }

    val rows = listOf(
        ShellRow(
            key = "statusbar",
            title = stringResource(R.string.shell_row_statusbar),
            subtitle = if (status.statusBarOn) on else off,
            route = ShellRoute.StatusBar,
        ),
        ShellRow(
            key = "navbar",
            title = stringResource(R.string.shell_row_navbar),
            subtitle = when {
                !status.threeButton -> needsThreeButton
                status.navbarOn -> on
                else -> off
            },
            route = ShellRoute.Navbar,
        ),
        ShellRow(
            key = "notifications",
            title = stringResource(R.string.shell_row_notifications),
            subtitle = if (status.notificationsOn) on else off,
            route = ShellRoute.Notifications,
        ),
        ShellRow(
            key = "volume",
            title = stringResource(R.string.shell_row_volume),
            subtitle = if (status.volumeOn) on else off,
            route = ShellRoute.Volume,
        ),
    )

    LazyColumn(modifier = modifier.fillMaxSize()) {
        itemsIndexed(rows, key = { _, row -> row.key }) { index, row ->
            StaggeredShellRow(
                staggerIndex = ListStaggerStart + index,
                listPivot = listPivot,
            ) {
                MetroListItem(
                    title = row.title,
                    subtitle = row.subtitle,
                    modifier = Modifier.height(ShellRowHeight),
                    onClick = {
                        if (!listPivot.exiting) {
                            listPivot.requestExit { onOpen(row.route) }
                        }
                    },
                )
            }
        }
    }
}

@Composable
internal fun StaggeredShellRow(
    staggerIndex: Int,
    listPivot: MetroListPivotController,
    content: @Composable () -> Unit,
) {
    MetroStaggeredPivotEnter(
        staggerIndex = staggerIndex,
        loadKey = listPivot.loadKey,
        exiting = listPivot.exiting,
        skipEnter = listPivot.skipEnterFor(staggerIndex),
        enterDelayMs = listPivot.enterDelayMsFor(staggerIndex),
    ) {
        content()
    }
}
