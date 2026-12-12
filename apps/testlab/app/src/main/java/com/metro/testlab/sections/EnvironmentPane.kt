package com.metro.testlab.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.metro.system.MetroAccentPalette
import com.metro.system.MetroFontScale
import com.metro.system.MetroTypeface
import com.metro.testlab.env.LabEnvironmentLogic
import com.metro.testlab.env.LocalLabEnvironment
import com.metro.testlab.ui.LabCaption
import com.metro.testlab.ui.LabEnvReadout
import com.metro.testlab.ui.LabHeader
import com.metro.ui.MetroBorderButton
import com.metro.ui.MetroDimens
import com.metro.ui.MetroListPicker
import com.metro.ui.MetroStepSlider
import com.metro.ui.MetroText
import com.metro.ui.MetroTextStyle
import com.metro.ui.MetroToggleSwitch

/**
 * First panorama page — the lab's theme controls. Everything in the app re-renders live, so this
 * is where accent / light-dark / typeface / text-size propagation gets verified.
 */
@Composable
fun EnvironmentPane() {
    val env = LocalLabEnvironment.current
    val effective = env.effective
    val typefaces = MetroTypeface.entries

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Changes here only affect the lab (they never write the suite's Settings). Turn \"follow suite\" on to prove the lab tracks real system changes.")

        MetroToggleSwitch(
            checked = env.followsSuite,
            onCheckedChange = { env.followSuite(it) },
            label = "follow suite settings",
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 10.dp),
        )
        LabCaption(
            "suite: ${LabEnvironmentLogic.describe(env.system)}",
        )

        LabHeader("theme")
        MetroToggleSwitch(
            checked = effective.dark,
            onCheckedChange = { env.setDark(it) },
            label = "dark theme",
            statusOn = "Dark",
            statusOff = "Light",
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 6.dp),
        )

        LabHeader("accent")
        Row(
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(MetroAccentPalette.all[effective.accentIndex].colorArgb)),
            )
            MetroText(
                text = "${LabEnvironmentLogic.accentName(effective.accentIndex)} ${LabEnvironmentLogic.accentHex(effective.accentIndex)}",
                style = MetroTextStyle.ListItemTitle,
            )
        }
        Row(
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetroBorderButton(text = "previous", onClick = { env.stepAccent(-1) })
            MetroBorderButton(text = "next", onClick = { env.stepAccent(+1) })
        }
        LabCaption("Full 20-colour grid lives in foundations → colours.")

        LabHeader("typeface")
        MetroListPicker(
            options = typefaces.map { it.displayName },
            selectedOptionIndex = typefaces.indexOf(effective.typeface).coerceAtLeast(0),
            onSelectOption = { env.setTypeface(typefaces[it]) },
            label = "font family",
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )

        LabHeader("text size")
        val stepIndex = LabEnvironmentLogic.fontScaleStepIndex(effective.fontScale)
        MetroStepSlider(
            index = stepIndex,
            onIndexChange = { env.setFontScale(MetroFontScale.STEPS[it]) },
            stepCount = MetroFontScale.STEP_COUNT,
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
        )
        LabCaption("scale ${"%.3f".format(effective.fontScale)} (step ${stepIndex + 1} of ${MetroFontScale.STEP_COUNT})")

        LabHeader("reset")
        MetroBorderButton(
            text = "reset to suite",
            onClick = { env.reset() },
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 6.dp),
        )
    }
}
