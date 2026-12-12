package com.metro.testlab

import com.metro.testlab.catalog.LabCatalog
import com.metro.testlab.ui.LabRoute
import com.metro.testlab.ui.LabRouting
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class LabCatalogTest {

    @Test
    fun sectionIdsAreUnique() {
        val ids = LabCatalog.allSections.map { it.id }
        assertEquals("duplicate section ids: ${ids.groupBy { it }.filter { it.value.size > 1 }.keys}", ids.size, ids.toSet().size)
    }

    @Test
    fun groupIdsAreUnique() {
        val ids = LabCatalog.groups.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun everySectionHasTitleAndBlurb() {
        LabCatalog.allSections.forEach {
            assertTrue("blank title for ${it.id}", it.title.isNotBlank())
            assertTrue("blank blurb for ${it.id}", it.blurb.isNotBlank())
        }
    }

    @Test
    fun everyGroupIsNotEmpty() {
        LabCatalog.groups.forEach { assertTrue("${it.id} is empty", it.sections.isNotEmpty()) }
    }

    @Test
    fun titlesAreLowercase() {
        // WP8.1: page / hub titles are lowercase; only MetroAppTitle is uppercased by the toolkit.
        (LabCatalog.groups.map { it.title } + LabCatalog.allSections.map { it.title }).forEach {
            assertEquals(it.lowercase(), it)
        }
    }

    @Test
    fun panoramaPageCountStaysReadable() {
        // environment page + groups; the panorama title row gets unwieldy beyond ~8 pages.
        assertTrue(LabCatalog.groups.size + 1 <= 8)
    }

    @Test
    fun findResolvesEverySection() {
        LabCatalog.allSections.forEach { assertNotNull(LabCatalog.find(it.id)) }
    }

    @Test
    fun sectionsReachedByDetailPagesExist() {
        // Detail pages dispatch on these section ids in LabRoot.
        assertNotNull(LabCatalog.find("subpage"))
        assertNotNull(LabCatalog.find("settings"))
    }

    @Test
    fun routingParents() {
        assertEquals(LabRoute.Root, LabRouting.parentOf(LabRoute.Root))
        assertEquals(LabRoute.Root, LabRouting.parentOf(LabRoute.Section("tiles")))
        assertEquals(LabRoute.Section("settings"), LabRouting.parentOf(LabRoute.Detail("settings", "about", 1)))
        assertEquals(
            LabRoute.Detail("subpage", "depth 2", 2),
            LabRouting.parentOf(LabRoute.Detail("subpage", "depth 3", 3)),
        )
        assertTrue(LabRouting.isRoot(LabRoute.Root))
        assertTrue(!LabRouting.isRoot(LabRoute.Section("x")))
    }

    /**
     * Every public composable the toolkit exports must appear somewhere in the lab, otherwise it
     * has no manual test page. Add a section (AGENTS.md § Adding a section) or — for primitives that
     * only exist inside another control — add it to [exempt] with a reason.
     */
    @Test
    fun everyToolkitComposableIsExercised() {
        val toolkit = locateToolkitSources()
        val lab = locateLabSources()

        val exempt = mapOf(
            "MetroMultiSelectRow" to "primitive inside MetroMultiSelectList",
            "MetroStatusBarFullscreenEffect" to "no visible UI (status-bar side effect)",
            "MetroToastBanner" to "rendered by MetroToastHost",
        )

        val composable = Regex("""@Composable\s*\n(?:\s*@\w+(?:\([^)]*\))?\s*\n)*\s*fun\s+(Metro\w+)\(""")
        val exported = toolkit.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .flatMap { f -> composable.findAll(f.readText()).map { it.groupValues[1] } }
            .toSortedSet()
        assertTrue("could not find toolkit composables under ${toolkit.path}", exported.size > 40)

        val labText = lab.walkTopDown().filter { it.isFile && it.extension == "kt" }.joinToString("\n") { it.readText() }
        val missing = exported.filter { it !in exempt && !Regex("""\b$it\b""").containsMatchIn(labText) }
        assertTrue(
            "Toolkit composables with no Test Lab section: $missing. " +
                "Add a section under apps/testlab (see AGENTS.md § Adding a section).",
            missing.isEmpty(),
        )
    }

    private fun locateToolkitSources(): File = findUp("toolkits/metro-ui-android/src/main/java/com/metro/ui")

    private fun locateLabSources(): File = findUp("apps/testlab/app/src/main/java/com/metro/testlab")

    private fun findUp(relative: String): File {
        var dir: File? = File("").absoluteFile
        while (dir != null) {
            val candidate = File(dir, relative)
            if (candidate.isDirectory) return candidate
            dir = dir.parentFile
        }
        error("cannot locate $relative from ${File("").absolutePath}")
    }
}
