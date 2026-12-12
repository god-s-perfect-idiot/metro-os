package com.metro.testlab

import androidx.compose.ui.graphics.Color
import com.metro.testlab.sections.MinBodySp
import com.metro.testlab.sections.appGlyphCatalog
import com.metro.testlab.sections.colorHex
import com.metro.testlab.sections.contrastRatio
import com.metro.testlab.sections.describeTextStyle
import com.metro.testlab.sections.stylesBelowFloor
import com.metro.ui.MetroTextStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SectionLogicTest {

    @Test
    fun hexFormatting() {
        assertEquals("#FFFFFF", colorHex(Color(0xFFFFFFFF)))
        assertEquals("#1BA1E2", colorHex(Color(0xFF1BA1E2)))
        assertTrue(colorHex(Color(0x80000000)).contains("50%"))
    }

    @Test
    fun contrastRatioBounds() {
        assertEquals(21f, contrastRatio(Color.White, Color.Black), 0.05f)
        assertEquals(1f, contrastRatio(Color.Red, Color.Red), 0.001f)
    }

    @Test
    fun everyTextStyleDescribes() {
        MetroTextStyle.entries.forEach { assertTrue(describeTextStyle(it).contains("sp")) }
    }

    @Test
    fun pageTitleIs64spLight() {
        assertEquals("64sp / 72sp Light", describeTextStyle(MetroTextStyle.PageTitle))
    }

    @Test
    fun floorFlagsOnlyRolesBelowFifteen() {
        stylesBelowFloor().forEach { assertTrue(it.toTextStyle().fontSize.value < MinBodySp) }
        MetroTextStyle.entries.filter { it !in stylesBelowFloor() }
            .forEach { assertTrue(it.toTextStyle().fontSize.value >= MinBodySp) }
    }

    @Test
    fun appGlyphCatalogHasUniqueNames() {
        val names = appGlyphCatalog().map { it.first }
        assertEquals(names.size, names.toSet().size)
    }
}
