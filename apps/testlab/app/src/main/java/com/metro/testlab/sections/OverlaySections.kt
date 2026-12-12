package com.metro.testlab.sections

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.unit.dp
import com.metro.testlab.ui.LabButtonRow
import com.metro.testlab.ui.LabCaption
import com.metro.testlab.ui.LabEnvReadout
import com.metro.testlab.ui.LabHeader
import com.metro.testlab.ui.LocalLabOverlay
import com.metro.testlab.ui.LocalLabToast
import com.metro.ui.MetroBorderButton
import com.metro.ui.MetroContextMenuClearOnDismiss
import com.metro.ui.MetroContextMenuItem
import com.metro.ui.MetroContextMenuPanel
import com.metro.ui.MetroContextMenuPopup
import com.metro.ui.MetroDimens
import com.metro.ui.MetroJumpList
import com.metro.ui.MetroListItem
import com.metro.ui.MetroMessageDialog
import com.metro.ui.MetroMultiSelectItem
import com.metro.ui.MetroMultiSelectList
import com.metro.ui.MetroText
import com.metro.ui.MetroTextBox
import com.metro.ui.MetroTextStyle
import com.metro.ui.MetroToastLongMs
import com.metro.ui.MetroToastShortMs
import com.metro.ui.metroClickable

private enum class DialogKind { None, Info, Confirm, ThreeWay, Content, Disabled, Long }

@Composable
fun DialogsSection() {
    val toast = LocalLabToast.current
    var kind by remember { mutableStateOf(DialogKind.None) }
    var field by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Full-width inverted-theme band, 0dp corners, no scrim shadow. Title 24sp light, body 14sp (flagged: scope minimum is 15sp), flush-left buttons.")

        LabHeader("one button")
        LabButtonRow("info dialog" to { kind = DialogKind.Info })
        LabHeader("two buttons")
        LabButtonRow("confirm dialog" to { kind = DialogKind.Confirm })
        LabHeader("three buttons")
        LabButtonRow("three-way dialog" to { kind = DialogKind.ThreeWay })
        LabHeader("custom content")
        LabButtonRow("dialog with text box" to { kind = DialogKind.Content })
        LabHeader("disabled confirm")
        LabButtonRow("disabled confirm" to { kind = DialogKind.Disabled })
        LabHeader("long body")
        LabButtonRow("long body dialog" to { kind = DialogKind.Long })
    }

    val close = { kind = DialogKind.None }
    when (kind) {
        DialogKind.None -> Unit
        DialogKind.Info -> MetroMessageDialog(
            title = "heads up",
            body = "Your device will restart to finish applying updates.",
            onDismissRequest = close,
            confirmLabel = "ok",
            onConfirm = { close(); toast.show("ok tapped") },
        )
        DialogKind.Confirm -> MetroMessageDialog(
            title = "delete this item?",
            body = "This action can't be undone.",
            onDismissRequest = close,
            confirmLabel = "delete",
            onConfirm = { close(); toast.show("delete tapped") },
            dismissLabel = "cancel",
            onDismiss = { close(); toast.show("cancel tapped") },
        )
        DialogKind.ThreeWay -> MetroMessageDialog(
            title = "save changes?",
            body = "You have unsaved edits.",
            onDismissRequest = close,
            confirmLabel = "save",
            onConfirm = { close(); toast.show("save tapped") },
            dismissLabel = "cancel",
            onDismiss = { close(); toast.show("cancel tapped") },
            neutralLabel = "discard",
            onNeutral = { close(); toast.show("discard tapped") },
        )
        DialogKind.Content -> MetroMessageDialog(
            title = "rename",
            onDismissRequest = close,
            confirmLabel = "save",
            onConfirm = { close(); toast.show("renamed to \"$field\"") },
            dismissLabel = "cancel",
            onDismiss = close,
            content = {
                MetroTextBox(
                    value = field,
                    onValueChange = { field = it },
                    placeholder = "new name",
                )
            },
        )
        DialogKind.Disabled -> MetroMessageDialog(
            title = "accept terms",
            body = "The confirm button is disabled until you cancel.",
            onDismissRequest = close,
            confirmLabel = "accept",
            onConfirm = {},
            confirmEnabled = false,
            dismissLabel = "cancel",
            onDismiss = close,
        )
        DialogKind.Long -> MetroMessageDialog(
            title = "terms of use",
            body = List(12) { "Line ${it + 1}: the quick brown fox jumps over the lazy dog." }.joinToString("\n"),
            onDismissRequest = close,
            confirmLabel = "ok",
            onConfirm = close,
        )
    }
}

@Composable
fun ToastsSection() {
    val toast = LocalLabToast.current
    var n by remember { mutableStateOf(1) }

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Banner drops from the top edge on an accent bar, holds, then retreats. Showing a new toast while one is up replaces it.")

        LabHeader("duration")
        LabButtonRow(
            "short (${MetroToastShortMs / 1000}s)" to { toast.show("short toast #${n++}", MetroToastShortMs) },
        )
        LabButtonRow(
            "long (${MetroToastLongMs / 1000}s)" to { toast.show("long toast #${n++}", MetroToastLongMs) },
            modifier = Modifier.padding(top = 12.dp),
        )

        LabHeader("content")
        LabButtonRow(
            "long message" to {
                toast.show("This is a considerably longer toast message that should wrap onto a second line cleanly.")
            },
            modifier = Modifier,
        )
        LabButtonRow(
            "one word" to { toast.show("saved") },
            modifier = Modifier.padding(top = 12.dp),
        )

        LabHeader("stress")
        LabButtonRow(
            "replace quickly" to {
                toast.show("first")
                toast.show("second replaces first")
            },
        )
    }
}

@Composable
fun ContextMenuSection() {
    val toast = LocalLabToast.current
    val visible = remember { MutableTransitionState(false) }
    var anchor by remember { mutableStateOf(Rect.Zero) }
    var root by remember { mutableStateOf(Rect.Zero) }
    var target by remember { mutableStateOf<String?>(null) }

    MetroContextMenuClearOnDismiss(visible) { target = null }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { root = it.boundsInWindow() },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            LabEnvReadout()
            LabCaption("Long-press a row: it dims the rest, nudges the target 8dp left, and a square menu opens under it.")

            LabHeader("long-press rows")
            listOf("alpha", "bravo", "charlie", "delta").forEach { name ->
                var bounds by remember { mutableStateOf(Rect.Zero) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 76.dp)
                        .onGloballyPositioned { bounds = it.boundsInWindow() }
                        .metroClickable(
                            onClick = { toast.show("tap on $name") },
                            onLongClick = {
                                target = name
                                anchor = bounds
                                visible.targetState = true
                            },
                        )
                        .padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    MetroText(text = name, style = MetroTextStyle.ListItemTitle)
                }
            }

            LabHeader("panel on its own (no popup)")
            Box(modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin)) {
                MetroContextMenuPanel(
                    items = listOf(
                        MetroContextMenuItem(label = "pin to start", onClick = {}),
                        MetroContextMenuItem(label = "edit", onClick = {}),
                        MetroContextMenuItem(label = "disabled", enabled = false, onClick = {}),
                        MetroContextMenuItem(label = "delete", onClick = {}),
                    ),
                )
            }
        }

        target?.let { name ->
            MetroContextMenuPopup(
                visibleState = visible,
                anchorBounds = anchor,
                rootBounds = root,
                items = listOf(
                    MetroContextMenuItem(label = "open", onClick = {
                        visible.targetState = false
                        toast.show("open $name")
                    }),
                    MetroContextMenuItem(label = "rename", onClick = {
                        visible.targetState = false
                        toast.show("rename $name")
                    }),
                    MetroContextMenuItem(label = "disabled item", enabled = false, onClick = {}),
                    MetroContextMenuItem(label = "delete", onClick = {
                        visible.targetState = false
                        toast.show("delete $name")
                    }),
                ),
                onDismissRequest = { visible.targetState = false },
            )
        }
    }
}

@Composable
fun MultiSelectSection() {
    val overlay = LocalLabOverlay.current
    val toast = LocalLabToast.current
    val items = remember {
        listOf("alice", "bob", "carol", "dave", "erin", "frank", "grace", "heidi", "ivan", "judy")
            .map { MetroMultiSelectItem(id = it, title = it) }
    }
    var committed by remember { mutableStateOf(setOf("bob")) }

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Full-page: overline title, hollow square checkboxes, bottom bar with check (confirm) and close (cancel).")
        LabHeader("committed selection")
        LabCaption(committed.sorted().joinToString(", ").ifEmpty { "(none)" })
        LabButtonRow(
            "choose people" to {
                var draft = committed
                overlay.show {
                    var selected by remember { mutableStateOf(draft) }
                    MetroMultiSelectList(
                        title = "choose people",
                        items = items,
                        selectedIds = selected,
                        onSelectionChange = { selected = it; draft = it },
                        onConfirm = {
                            committed = draft
                            overlay.hide()
                            toast.show("${draft.size} selected")
                        },
                        onCancel = { overlay.hide(); toast.show("cancelled") },
                    )
                }
            },
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}

@Composable
fun JumpListSection() {
    val overlay = LocalLabOverlay.current
    val toast = LocalLabToast.current
    val active = remember { setOf('#', 'a', 'b', 'c', 'd', 'm', 'n', 's', 't', 'z') }

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("4-column grid. Active letters are accent tiles, inactive are dim. Tiles flip in on a diagonal wave (40ms stagger); tapping flips out.")
        LabHeader("launch")
        LabButtonRow(
            "open jump list" to {
                overlay.show {
                    MetroJumpList(
                        activeLetters = active,
                        onLetterSelected = {
                            overlay.hide()
                            toast.show("jumped to '$it'")
                        },
                        onDismiss = { overlay.hide() },
                    )
                }
            },
        )
        LabHeader("active letters")
        LabCaption(active.sorted().joinToString(" "))
        LabHeader("list that would use it")
        MetroListItem(title = "alice", subtitle = "a", onClick = {})
        MetroListItem(title = "bob", subtitle = "b", onClick = {})
        MetroBorderButton(
            text = "jump from here",
            onClick = {
                overlay.show {
                    MetroJumpList(
                        activeLetters = active,
                        onLetterSelected = { overlay.hide(); toast.show("jumped to '$it'") },
                        onDismiss = { overlay.hide() },
                    )
                }
            },
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 12.dp),
        )
    }
}
