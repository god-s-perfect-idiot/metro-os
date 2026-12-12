package com.metro.testlab.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.metro.testlab.R
import com.metro.testlab.ui.LabButtonRow
import com.metro.testlab.ui.LabCaption
import com.metro.testlab.ui.LabEnvReadout
import com.metro.testlab.ui.LabHeader
import com.metro.testlab.ui.LocalLabNav
import com.metro.testlab.ui.LocalLabOverlay
import com.metro.testlab.ui.LocalLabReplay
import com.metro.testlab.ui.LocalLabToast
import com.metro.ui.MetroAppLaunchPivot
import com.metro.ui.MetroAppOpenSplash
import com.metro.ui.MetroAppPivotShell
import com.metro.ui.MetroBorderButton
import com.metro.ui.MetroColors
import com.metro.ui.MetroDiagonalFlip
import com.metro.ui.MetroDimens
import com.metro.ui.MetroJumpListLogic
import com.metro.ui.MetroListItem
import com.metro.ui.MetroPagePivotLoad
import com.metro.ui.MetroPagePivotSwing
import com.metro.ui.MetroStaggeredPivotEnter
import com.metro.ui.MetroText
import com.metro.ui.MetroTextStyle
import com.metro.ui.MetroTheme
import com.metro.ui.MetroTransitions
import com.metro.ui.metroListPivotExitWaveDurationMs
import com.metro.ui.metroListPivotWaveDurationMs
import com.metro.ui.rememberMetroListPivotController

@Composable
private fun Stage(height: Int = 240, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 6.dp)
            .fillMaxWidth()
            .height(height.dp)
            .clipToBounds()
            .background(MetroTheme.colors.secondarySurface)
            .border(1.dp, MetroTheme.colors.secondaryText, RectangleShape),
    ) { content() }
}

@Composable
private fun DemoCard(label: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(MetroTheme.colors.accent),
        contentAlignment = Alignment.Center,
    ) {
        MetroText(
            text = label,
            style = MetroTextStyle.ListItemTitle,
            color = MetroColors.tileContentColor(MetroTheme.colors.accent),
        )
    }
}

/** Page enter/exit: the continuum swing used for every non-root page. */
@Composable
fun PagePivotSection() {
    val replay = LocalLabReplay.current
    var loadKey by remember { mutableIntStateOf(0) }
    var exiting by remember { mutableStateOf(false) }
    var swing by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Enter ${MetroTransitions.PagePivotLoadMs}ms from ${MetroTransitions.PagePivotLoadStartDegrees}° · exit ${MetroTransitions.PagePivotExitMs}ms to ${MetroTransitions.PagePivotExitEndDegrees}°. Swing variant starts at ${MetroTransitions.PagePivotSwingStartDegrees}°.")

        LabHeader(if (swing) "MetroPagePivotSwing" else "MetroPagePivotLoad")
        Stage {
            if (swing) {
                MetroPagePivotSwing(loadKey = loadKey to replay, exiting = exiting, modifier = Modifier.fillMaxSize()) {
                    DemoCard("swing page")
                }
            } else {
                MetroPagePivotLoad(loadKey = loadKey to replay, exiting = exiting, modifier = Modifier.fillMaxSize()) {
                    DemoCard("pivot-load page")
                }
            }
        }
        LabButtonRow(
            "enter" to { exiting = false; loadKey++ },
            "exit" to { exiting = true },
        )
        LabButtonRow(
            (if (swing) "use load" else "use swing") to { swing = !swing; exiting = false; loadKey++ },
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}

/** Subpage stack — drills into real root-level subpages through MetroSubpageHost. */
@Composable
fun SubpageSection() {
    val nav = LocalLabNav.current
    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Each drill-in is a real page inside MetroSubpageHost: enters with the page pivot (200ms), Back swings it out (280ms) and only then pops. Try Back mid-flight.")
        LabHeader("drill in")
        LabButtonRow("open depth 1" to { nav.openDetail("subpage", "depth 1", 1) })
        LabHeader("what to check")
        LabCaption("• Parent does not re-run its enter swing when you return.\n• System Back and the on-screen app bar Back behave the same.\n• Rapid double Back does not skip a level.")
    }
}

/** Detail page for the subpage demo; lets you go arbitrarily deep. */
@Composable
fun SubpageDepthPage(depth: Int) {
    val nav = LocalLabNav.current
    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("You are $depth level${if (depth == 1) "" else "s"} deep.")
        LabButtonRow(
            "go deeper" to { nav.openDetail("subpage", "depth ${depth + 1}", depth + 1) },
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}

/** Staggered list — the Start-tile continuum cascaded down a list. */
@Composable
fun StaggerSection() {
    val toast = LocalLabToast.current
    val replay = LocalLabReplay.current
    val rows = 10
    val controller = rememberMetroListPivotController(lastStaggerIndex = rows, loadKey = replay)

    Column(modifier = Modifier.fillMaxWidth()) {
        MetroStaggeredPivotEnter(
            staggerIndex = 0,
            loadKey = controller.loadKey,
            exiting = controller.exiting,
            skipEnter = controller.skipEnterFor(0),
            enterDelayMs = controller.enterDelayMsFor(0),
        ) {
            Column {
                LabEnvReadout()
                LabCaption(
                    "Rows enter ${MetroTransitions.ListPivotStaggerMs}ms apart (cap index ${MetroTransitions.ListPivotStaggerMaxIndex}); " +
                        "exit ${MetroTransitions.ListPivotExitStaggerMs}ms apart, ${MetroTransitions.ListPivotExitMs}ms each. " +
                        "Enter wave ${metroListPivotWaveDurationMs(rows)}ms · exit wave ${metroListPivotExitWaveDurationMs(rows)}ms.",
                )
            }
        }
        repeat(rows) { i ->
            val index = i + 1
            MetroStaggeredPivotEnter(
                staggerIndex = index,
                loadKey = controller.loadKey,
                exiting = controller.exiting,
                skipEnter = controller.skipEnterFor(index),
                enterDelayMs = controller.enterDelayMsFor(index),
            ) {
                MetroListItem(
                    title = "row ${i + 1}",
                    subtitle = "stagger index $index · tap to play the exit wave",
                    onClick = {
                        if (!controller.exiting) {
                            controller.requestExit { toast.show("exit wave done for row ${i + 1}") }
                        }
                    },
                )
            }
        }
        LabCaption("Use the replay icon in the app bar to run the enter wave again.")
    }
}

/** Diagonal flip grid (jump-list / accent picker). */
@Composable
fun DiagonalFlipSection() {
    val replay = LocalLabReplay.current
    var exiting by remember { mutableStateOf(false) }
    var key by remember { mutableIntStateOf(0) }
    val columns = MetroJumpListLogic.GridColumns
    val keys = MetroJumpListLogic.LetterKeys

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("rotationX 90°→0° over ${MetroTransitions.JumpListFlipMs}ms, stagger ${MetroTransitions.JumpListFlipStaggerMs}ms × (row+col). Total wave ${com.metro.ui.metroDiagonalFlipWaveDurationMs(keys.size, columns)}ms.")
        LabButtonRow(
            "replay" to { exiting = false; key++ },
            "flip out" to { exiting = true },
        )
        LabHeader("grid")
        androidx.compose.runtime.key(key, replay) {
            Column(
                modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                keys.chunked(columns).forEachIndexed { row, chunk ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        chunk.forEachIndexed { col, letter ->
                            MetroDiagonalFlip(
                                cellIndex = row * columns + col,
                                columns = columns,
                                exiting = exiting,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .background(MetroTheme.colors.accent),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    MetroText(
                                        text = letter.toString(),
                                        style = MetroTextStyle.ListItemTitle,
                                        color = MetroColors.tileContentColor(MetroTheme.colors.accent),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** App open / close — the Disco continuum shared by Start tiles and app launch. */
@Composable
fun LaunchPivotSection() {
    val overlay = LocalLabOverlay.current
    val replay = LocalLabReplay.current
    var key by remember { mutableIntStateOf(0) }
    var exiting by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Enter: outer ${MetroTransitions.TilePivotEnterOuterMs}ms / inner ${MetroTransitions.TilePivotEnterInnerMs}ms from ${MetroTransitions.TilePivotEnterStartDegrees}°. Exit: ${MetroTransitions.TilePivotExitMs}ms to ${MetroTransitions.TilePivotExitEndDegrees}°.")

        LabHeader("MetroAppLaunchPivot (staged)")
        Stage {
            MetroAppLaunchPivot(loadKey = key to replay, exiting = exiting, modifier = Modifier.fillMaxSize()) {
                DemoCard("launch pivot")
            }
        }
        LabButtonRow("enter" to { exiting = false; key++ }, "exit" to { exiting = true })

        LabHeader("full-screen splash")
        LabCaption("MetroAppOpenSplash: accent screen, app icon, then continuum into content. Tap Back to cancel.")
        LabButtonRow(
            "open splash" to {
                overlay.show {
                    MetroAppOpenSplash(
                        onEnterComplete = { overlay.hide() },
                        icon = painterResource(R.drawable.ic_launcher_foreground),
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            },
        )

        LabHeader("full-screen app shell")
        LabCaption("MetroAppPivotShell: enters with the pivot; its onExit runs when the shell is dismissed.")
        LabButtonRow(
            "open shell" to {
                overlay.show {
                    MetroAppPivotShell(onExit = { overlay.hide() }, skipEnter = false) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MetroTheme.colors.background),
                        ) {
                            Column(Modifier.padding(top = 80.dp)) {
                                LabCaption("shell content — press Back to run the exit swing")
                                MetroBorderButton(
                                    text = "close",
                                    onClick = { overlay.hide() },
                                    modifier = Modifier.padding(
                                        horizontal = MetroDimens.ScreenHorizontalMargin,
                                        vertical = 12.dp,
                                    ),
                                )
                            }
                        }
                    }
                }
            },
        )
    }
}

/** Table of every MetroTransitions timing the toolkit publishes. */
@Composable
fun TimingSection() {
    val rows = listOf(
        "PageTransitionMs" to MetroTransitions.PageTransitionMs,
        "PivotSwitchMs" to MetroTransitions.PivotSwitchMs,
        "ListTiltMs" to MetroTransitions.ListTiltMs,
        "AppBarSlideMs" to MetroTransitions.AppBarSlideMs,
        "AppBarButtonOvershootMs" to MetroTransitions.AppBarButtonOvershootMs,
        "StatusTrayExpandMs" to MetroTransitions.StatusTrayExpandMs,
        "StatusTrayCollapseMs" to MetroTransitions.StatusTrayCollapseMs,
        "ActionCenterOpenMs" to MetroTransitions.ActionCenterOpenMs,
        "ActionCenterCloseMs" to MetroTransitions.ActionCenterCloseMs,
        "TileFlipMs" to MetroTransitions.TileFlipMs,
        "JumpListFlipMs" to MetroTransitions.JumpListFlipMs,
        "JumpListFlipStaggerMs" to MetroTransitions.JumpListFlipStaggerMs,
        "PagePivotLoadMs" to MetroTransitions.PagePivotLoadMs,
        "PagePivotExitMs" to MetroTransitions.PagePivotExitMs,
        "ListPivotStaggerMs" to MetroTransitions.ListPivotStaggerMs,
        "ListPivotExitStaggerMs" to MetroTransitions.ListPivotExitStaggerMs,
        "ListPivotExitMs" to MetroTransitions.ListPivotExitMs,
        "TilePivotEnterOuterMs" to MetroTransitions.TilePivotEnterOuterMs,
        "TilePivotEnterInnerMs" to MetroTransitions.TilePivotEnterInnerMs,
        "TilePivotExitMs" to MetroTransitions.TilePivotExitMs,
        "TilePivotExitSelectedMs" to MetroTransitions.TilePivotExitSelectedMs,
        "PanoramaBrandEnterMs" to MetroTransitions.PanoramaBrandEnterMs,
        "PanoramaBodyEnterMs" to MetroTransitions.PanoramaBodyEnterMs,
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Constants read straight from MetroTransitions. If scope.md §9 changes and this table doesn't, the toolkit drifted.")
        LabHeader("milliseconds")
        rows.forEach { (name, ms) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                MetroText(text = name, style = MetroTextStyle.ListItemSubtitle)
                MetroText(
                    text = "$ms",
                    style = MetroTextStyle.ListItemSubtitle,
                    color = MetroTheme.colors.accent,
                )
            }
        }
        LabHeader("angles / fractions")
        listOf(
            "PagePivotLoadStartDegrees" to MetroTransitions.PagePivotLoadStartDegrees,
            "PagePivotSwingStartDegrees" to MetroTransitions.PagePivotSwingStartDegrees,
            "PagePivotExitEndDegrees" to MetroTransitions.PagePivotExitEndDegrees,
            "TilePivotEnterStartDegrees" to MetroTransitions.TilePivotEnterStartDegrees,
            "TilePivotExitEndDegrees" to MetroTransitions.TilePivotExitEndDegrees,
            "ListTiltDegrees" to MetroTransitions.ListTiltDegrees,
            "TileFlipSettleDampingRatio" to MetroTransitions.TileFlipSettleDampingRatio,
        ).forEach { (name, value) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                MetroText(text = name, style = MetroTextStyle.ListItemSubtitle)
                MetroText(
                    text = "$value",
                    style = MetroTextStyle.ListItemSubtitle,
                    color = MetroTheme.colors.accent,
                )
            }
        }
    }
}
