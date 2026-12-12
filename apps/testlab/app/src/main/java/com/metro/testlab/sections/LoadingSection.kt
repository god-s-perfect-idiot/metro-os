package com.metro.testlab.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.metro.testlab.R
import com.metro.testlab.ui.LabButtonRow
import com.metro.testlab.ui.LabCaption
import com.metro.testlab.ui.LabEnvReadout
import com.metro.testlab.ui.LabHeader
import com.metro.testlab.ui.LabSpecimen
import com.metro.ui.MetroAnimationSuite
import com.metro.ui.MetroBiometricAnimation
import com.metro.ui.MetroDimens
import com.metro.ui.MetroLoadingDots
import com.metro.ui.MetroLoadingDotsAndroid
import com.metro.ui.MetroLoadingScreen
import com.metro.ui.MetroSplashFace
import com.metro.ui.MetroSplashLoadingScreen
import com.metro.ui.MetroTheme

@Composable
private fun LoadingStage(height: Int, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 6.dp)
            .fillMaxWidth()
            .height(height.dp)
            .clipToBounds()
            .border(1.dp, MetroTheme.colors.secondaryText, RectangleShape),
    ) { content() }
}

@Composable
fun LoadingSection() {
    var key by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Five accent dots run a right-to-left conveyor. Colour = accent unless noted.")
        LabButtonRow("restart all" to { key++ })

        androidx.compose.runtime.key(key) {
            LabHeader("MetroLoadingDots (compose)")
            LabSpecimen("accent") { MetroLoadingDots() }
            LabSpecimen("on dark chrome, white") { MetroLoadingDots(color = Color.White) }

            LabHeader("MetroLoadingDotsAndroid (view-based)")
            LabSpecimen("accent") { MetroLoadingDotsAndroid() }

            LabHeader("MetroLoadingScreen")
            LoadingStage(180) { MetroLoadingScreen(modifier = Modifier.fillMaxSize()) }

            LabHeader("MetroLoadingScreen (android dots)")
            LoadingStage(180) { MetroLoadingScreen(modifier = Modifier.fillMaxSize(), useAndroidDots = true) }

            LabHeader("MetroSplashFace")
            LoadingStage(220) {
                MetroSplashFace(icon = painterResource(R.drawable.ic_launcher_foreground), modifier = Modifier.fillMaxSize())
            }

            LabHeader("MetroSplashLoadingScreen")
            LoadingStage(300) {
                MetroSplashLoadingScreen(
                    icon = painterResource(R.drawable.ic_launcher_foreground),
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        LabHeader("MetroBiometricAnimation")
        LabCaption("Windows-Hello face: smile flips, eyes split, wink, greeting. Loops.")
        Box(
            modifier = Modifier
                .padding(horizontal = MetroDimens.ScreenHorizontalMargin, vertical = 6.dp)
                .fillMaxWidth()
                .height(260.dp)
                .background(MetroTheme.colors.accent),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.runtime.key(key) {
                MetroBiometricAnimation(
                    name = MetroAnimationSuite.Biometric,
                    color = Color.White,
                    modifier = Modifier.size(200.dp),
                )
            }
        }
    }
}
