package com.metro.testlab

import com.metro.system.MetroAccentPalette
import com.metro.system.MetroFontScale
import com.metro.system.MetroTypeface
import com.metro.testlab.env.LabEffective
import com.metro.testlab.env.LabEnvironmentLogic
import com.metro.testlab.env.LabSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LabEnvironmentLogicTest {

    @Test
    fun accentWrapsBothWays() {
        val n = LabEnvironmentLogic.accentCount
        assertEquals(0, LabEnvironmentLogic.wrapAccent(n - 1, +1))
        assertEquals(n - 1, LabEnvironmentLogic.wrapAccent(0, -1))
        assertEquals(3, LabEnvironmentLogic.wrapAccent(3, n * 4))
    }

    @Test
    fun defaultAccentIsInPalette() {
        assertTrue(LabEnvironmentLogic.DefaultAccentIndex in 0 until LabEnvironmentLogic.accentCount)
    }

    @Test
    fun accentIndexRoundTrips() {
        MetroAccentPalette.all.forEachIndexed { i, a ->
            assertEquals(i, LabEnvironmentLogic.accentIndexOf(a.colorArgb))
        }
    }

    @Test
    fun unknownAccentFallsBackToDefault() {
        assertEquals(LabEnvironmentLogic.DefaultAccentIndex, LabEnvironmentLogic.accentIndexOf(0xFF010203L))
    }

    @Test
    fun fontScaleStepsClamp() {
        val steps = MetroFontScale.STEPS
        assertEquals(steps.last(), LabEnvironmentLogic.stepFontScale(steps.last(), +5), 0f)
        assertEquals(steps.first(), LabEnvironmentLogic.stepFontScale(steps.first(), -5), 0f)
        assertEquals(1.15f, LabEnvironmentLogic.stepFontScale(1.0f, +1), 0f)
        assertEquals(0.925f, LabEnvironmentLogic.stepFontScale(1.0f, -1), 0f)
    }

    @Test
    fun fontScaleStepIndexSnapsToNearest() {
        assertEquals(5, LabEnvironmentLogic.fontScaleStepIndex(1.0f))
        assertEquals(5, LabEnvironmentLogic.fontScaleStepIndex(1.02f))
        assertEquals(0, LabEnvironmentLogic.fontScaleStepIndex(0.1f))
    }

    @Test
    fun seededSettingsKeepEveryField() {
        val effective = LabEffective(dark = false, accentIndex = 7, typeface = MetroTypeface.AlegreyaSans, fontScale = 1.3f)
        val seeded = LabSettings.seededFrom(effective)
        assertEquals(effective, seeded.toEffective())
    }

    @Test
    fun defaultSettingsFollowSuite() {
        assertFalse(LabSettings().override)
    }

    @Test
    fun describeMentionsEveryAppliedToken() {
        val text = LabEnvironmentLogic.describe(
            LabEffective(dark = false, accentIndex = 0, typeface = MetroTypeface.SourceSans3, fontScale = 1.15f),
        )
        assertTrue(text, text.contains("light"))
        assertTrue(text, text.contains(LabEnvironmentLogic.accentHex(0)))
        assertTrue(text, text.contains("Source Sans 3"))
        assertTrue(text, text.contains("1.15"))
    }
}
