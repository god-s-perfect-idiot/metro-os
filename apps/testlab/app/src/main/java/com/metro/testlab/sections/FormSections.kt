package com.metro.testlab.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.metro.testlab.ui.LabCaption
import com.metro.testlab.ui.LabEnvReadout
import com.metro.testlab.ui.LabHeader
import com.metro.testlab.ui.LabSpecimen
import com.metro.ui.MetroBarStepSlider
import com.metro.ui.MetroCheckBox
import com.metro.ui.MetroDimens
import com.metro.ui.MetroListPicker
import com.metro.ui.MetroSlider
import com.metro.ui.MetroStepSlider
import com.metro.ui.MetroText
import com.metro.ui.MetroTextBox
import com.metro.ui.MetroTextStyle
import com.metro.ui.MetroTheme
import com.metro.ui.MetroToggleSwitch

@Composable
fun TogglesSection() {
    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Square thumb + track. On = accent fill, thumb right; label above, On/Off status beside it.")

        LabHeader("toggle switch")
        var a by remember { mutableStateOf(true) }
        var b by remember { mutableStateOf(false) }
        var c by remember { mutableStateOf(true) }
        LabSpecimen("on") { MetroToggleSwitch(checked = a, onCheckedChange = { a = it }, label = "wi-fi") }
        LabSpecimen("off") { MetroToggleSwitch(checked = b, onCheckedChange = { b = it }, label = "bluetooth") }
        LabSpecimen("disabled — on") {
            MetroToggleSwitch(checked = true, onCheckedChange = {}, enabled = false, label = "airplane mode")
        }
        LabSpecimen("disabled — off") {
            MetroToggleSwitch(checked = false, onCheckedChange = {}, enabled = false, label = "tethering")
        }
        LabSpecimen("custom status words, no label") {
            MetroToggleSwitch(checked = c, onCheckedChange = { c = it }, statusOn = "Allowed", statusOff = "Blocked")
        }
        LabSpecimen("status hidden") {
            MetroToggleSwitch(checked = c, onCheckedChange = { c = it }, label = "location", showStatus = false)
        }

        LabHeader("permission-style row")
        LabCaption("Shell › permissions layout: toggle with default styles + 18sp body copy underneath. Must match the toggles above in size — there is no separate smaller size.")
        var perm by remember { mutableStateOf(false) }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MetroDimens.ScreenHorizontalMargin)
                .padding(top = 16.dp),
        ) {
            MetroToggleSwitch(
                checked = perm,
                onCheckedChange = { perm = it },
                label = "display over other apps",
                modifier = Modifier.fillMaxWidth(),
            )
            MetroText(
                text = "Lets the status bar and navigation bar draw on top of other apps.",
                style = MetroTextStyle.ListItemSubtitle,
                color = MetroTheme.colors.secondaryText,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        LabHeader("check box")
        LabCaption("Hollow square, 2dp border. Checked = filled foreground square with the checkmark knocked out.")
        var c1 by remember { mutableStateOf(false) }
        var c2 by remember { mutableStateOf(true) }
        Row(
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MetroCheckBox(checked = c1, onCheckedChange = { c1 = it })
            MetroCheckBox(checked = c2, onCheckedChange = { c2 = it })
            MetroCheckBox(checked = true, onCheckedChange = null, enabled = false)
            MetroCheckBox(checked = false, onCheckedChange = null, enabled = false)
        }
        LabCaption("checked ${c1} / ${c2} · last two are disabled")
    }
}

@Composable
fun SlidersSection() {
    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Square thumb, accent filled track. Drag, tap a spot on the track, and watch the readout.")

        var continuous by remember { mutableFloatStateOf(0.4f) }
        var ranged by remember { mutableFloatStateOf(50f) }
        var stepped by remember { mutableFloatStateOf(3f) }
        var noTicks by remember { mutableFloatStateOf(0.7f) }
        var step by remember { mutableIntStateOf(2) }
        var bar by remember { mutableIntStateOf(1) }

        LabHeader("continuous (0..1)")
        MetroSlider(
            value = continuous,
            onValueChange = { continuous = it },
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )
        LabCaption("value = ${"%.2f".format(continuous)}")

        LabHeader("custom range (0..100)")
        MetroSlider(
            value = ranged,
            onValueChange = { ranged = it },
            valueRange = 0f..100f,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )
        LabCaption("value = ${ranged.toInt()}")

        LabHeader("discrete steps (1..5, 3 intermediate steps)")
        MetroSlider(
            value = stepped,
            onValueChange = { stepped = it },
            valueRange = 1f..5f,
            steps = 3,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )
        LabCaption("value = ${"%.1f".format(stepped)}")

        LabHeader("without tick marks")
        MetroSlider(
            value = noTicks,
            onValueChange = { noTicks = it },
            showTicks = false,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )

        LabHeader("disabled")
        MetroSlider(
            value = 0.5f,
            onValueChange = {},
            enabled = false,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )

        LabHeader("step slider (5 stops)")
        MetroStepSlider(
            index = step,
            onIndexChange = { step = it },
            stepCount = 5,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )
        LabCaption("index = $step")

        LabHeader("bar step slider (4 stops)")
        MetroBarStepSlider(
            index = bar,
            onIndexChange = { bar = it },
            stepCount = 4,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )
        LabCaption("index = $bar")
    }
}

@Composable
fun TextBoxSection() {
    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Light-fill field, accent border (3dp) when focused. Tap a field to focus; the keyboard should not cover it.")

        var plain by remember { mutableStateOf("") }
        var filled by remember { mutableStateOf("some existing text") }
        var password by remember { mutableStateOf("hunter2") }
        var number by remember { mutableStateOf("") }
        var multi by remember { mutableStateOf("") }
        var focused by remember { mutableStateOf(false) }

        LabHeader("single line + placeholder")
        MetroTextBox(
            value = plain,
            onValueChange = { plain = it },
            placeholder = "type here",
            onFocusChange = { focused = it },
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )
        LabCaption("focused = $focused · ${plain.length} chars")

        LabHeader("prefilled")
        MetroTextBox(
            value = filled,
            onValueChange = { filled = it },
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )

        LabHeader("password")
        MetroTextBox(
            value = password,
            onValueChange = { password = it },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )

        LabHeader("number keyboard")
        MetroTextBox(
            value = number,
            onValueChange = { number = it },
            placeholder = "digits only",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )

        LabHeader("multi line")
        MetroTextBox(
            value = multi,
            onValueChange = { multi = it },
            placeholder = "write something long",
            singleLine = false,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )

        LabHeader("disabled")
        MetroTextBox(
            value = "cannot edit",
            onValueChange = {},
            enabled = false,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )
    }
}

@Composable
fun ListPickersSection() {
    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Bordered field; tap to expand inline — options sit directly under it and the page grows (no popup, no Material dropdown).")

        val options = listOf("never", "1 minute", "3 minutes", "5 minutes", "10 minutes", "30 minutes")
        var a by remember { mutableIntStateOf(2) }
        var b by remember { mutableIntStateOf(-1) }
        var c by remember { mutableIntStateOf(0) }
        var d by remember { mutableIntStateOf(1) }

        LabHeader("with label")
        MetroListPicker(
            options = options,
            selectedOptionIndex = a,
            onSelectOption = { a = it },
            label = "screen times out after",
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )
        LabCaption("selected = ${options.getOrNull(a)}")

        LabHeader("placeholder (nothing selected)")
        MetroListPicker(
            options = options,
            selectedOptionIndex = b,
            onSelectOption = { b = it },
            placeholder = "choose a duration",
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )

        LabHeader("error state")
        MetroListPicker(
            options = options,
            selectedOptionIndex = c,
            onSelectOption = { c = it },
            label = "required field",
            isError = true,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )

        LabHeader("disabled")
        MetroListPicker(
            options = options,
            selectedOptionIndex = d,
            onSelectOption = { d = it },
            label = "locked by policy",
            enabled = false,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )

        LabHeader("short list")
        var e by remember { mutableIntStateOf(0) }
        MetroListPicker(
            options = listOf("on", "off"),
            selectedOptionIndex = e,
            onSelectOption = { e = it },
            label = "two options",
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )
        MetroText(
            text = "content below the picker moves down when it expands",
            style = MetroTextStyle.ListItemSubtitle,
            color = MetroTheme.colors.secondaryText,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 12.dp),
        )
    }
}

/** Placeholder section that records a known toolkit gap so it stays visible. */
@Composable
fun DateTimeGapSection() {
    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabHeader("known gap")
        LabCaption("`MetroDatePicker` / `MetroTimePicker` (looping selectors, scope.md P3) are not in the toolkit yet.")
        LabCaption("Clock owns an app-local time / duration tile picker today; promote it to the toolkit once a second app needs it, then replace this page with the real control.")
        LabHeader("also missing")
        LabCaption("MetroProgressBar (P2) — loading dots are the only progress indicator available.")
    }
}
