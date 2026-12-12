package com.metro.testlab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.metro.testlab.env.LabThemeHost
import com.metro.testlab.ui.LabRoot
import com.metro.ui.MetroActivities
import com.metro.ui.MetroAppPivotShell
import com.metro.ui.MetroSplash
import com.metro.ui.MetroSystemTheme

/**
 * Test Lab — a developer-only gallery of every shared toolkit control. Never released.
 * See `apps/testlab/AGENTS.md`.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        MetroSplash.install(this)
        super.onCreate(savedInstanceState)
        MetroActivities.applyLaunchTransition(this)
        enableEdgeToEdge()
        setContent {
            MetroSystemTheme {
                LabThemeHost {
                    MetroAppPivotShell(
                        modifier = Modifier.fillMaxSize(),
                        onExit = { MetroActivities.finishWithExitTransition(this@MainActivity) },
                    ) {
                        LabRoot(modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }
    }
}
