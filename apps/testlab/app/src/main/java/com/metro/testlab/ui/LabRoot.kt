package com.metro.testlab.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metro.testlab.catalog.LabCatalog
import com.metro.testlab.env.LocalLabEnvironment
import com.metro.testlab.sections.EnvironmentPane
import com.metro.testlab.sections.SettingsDetailPage
import com.metro.testlab.sections.SubpageDepthPage
import com.metro.ui.MetroAppBar
import com.metro.ui.MetroAppBarIcon
import com.metro.ui.MetroAppBarMenuItem
import com.metro.ui.MetroListItem
import com.metro.ui.MetroSettingsHeader
import com.metro.ui.MetroPanorama
import com.metro.ui.MetroPanoramaBodyEnter
import com.metro.ui.MetroPanoramaBrandEnter
import com.metro.ui.MetroPanoramaBrandGradients
import com.metro.ui.MetroPanoramaBrandTitle
import com.metro.ui.MetroSubpageHost
import com.metro.ui.MetroSystemIconType
import com.metro.ui.MetroTheme
import com.metro.ui.MetroToastHost
import com.metro.ui.metroNavBarPadding
import com.metro.ui.rememberMetroToastController

/** Same row height Settings / Shell use for rows with a value subtitle (METRO-UX-LANGUAGE §6.6 dense). */
internal val HubRowMinHeight = 76.dp

/** Where the lab currently is. [Detail] pages are drill-ins owned by a section. */
sealed interface LabRoute {
    data object Root : LabRoute
    data class Section(val id: String) : LabRoute
    data class Detail(val sectionId: String, val title: String, val depth: Int) : LabRoute
}

/** Pure routing rules — unit tested. */
internal object LabRouting {
    fun parentOf(route: LabRoute): LabRoute = when (route) {
        LabRoute.Root -> LabRoute.Root
        is LabRoute.Section -> LabRoute.Root
        is LabRoute.Detail ->
            if (route.depth > 1) {
                LabRoute.Detail(route.sectionId, "depth ${route.depth - 1}", route.depth - 1)
            } else {
                LabRoute.Section(route.sectionId)
            }
    }

    fun isRoot(route: LabRoute): Boolean = route == LabRoute.Root
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LabRoot(modifier: Modifier = Modifier) {
    val env = LocalLabEnvironment.current
    val toast = rememberMetroToastController()
    val overlay = remember { LabOverlay() }
    var route by remember { mutableStateOf<LabRoute>(LabRoute.Root) }
    var replay by remember { mutableIntStateOf(0) }
    var introDone by remember { mutableStateOf(false) }
    val nav = remember { LabNav { id, title, depth -> route = LabRoute.Detail(id, title, depth) } }

    val envMenu = listOf(
        MetroAppBarMenuItem(text = if (env.effective.dark) "switch to light" else "switch to dark") { env.toggleDark() },
        MetroAppBarMenuItem(text = "next accent") { env.stepAccent(+1) },
        MetroAppBarMenuItem(text = "text larger") { env.stepFontScale(+1) },
        MetroAppBarMenuItem(text = "text smaller") { env.stepFontScale(-1) },
        MetroAppBarMenuItem(text = "follow suite") { env.reset() },
    )

    BackHandler(enabled = overlay.content != null) { overlay.hide() }

    CompositionLocalProvider(
        LocalLabToast provides toast,
        LocalLabOverlay provides overlay,
        LocalLabNav provides nav,
        LocalLabReplay provides replay,
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MetroTheme.colors.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .metroNavBarPadding(),
        ) {
            MetroSubpageHost(
                route = route,
                isRoot = LabRouting::isRoot,
                parentOf = LabRouting::parentOf,
                onGoBack = { route = LabRouting.parentOf(route) },
                modifier = Modifier.fillMaxSize(),
                rootContent = {
                    RootPanorama(
                        skipIntro = introDone,
                        onIntroDone = { introDone = true },
                        onOpen = { route = LabRoute.Section(it) },
                    )
                },
                subpageContent = { r -> SubpageContent(r) },
            )

            val section = (route as? LabRoute.Section)?.let { LabCatalog.find(it.id) }
            MetroAppBar(
                icons = if (route == LabRoute.Root) {
                    emptyList()
                } else {
                    listOf(
                        MetroAppBarIcon(
                            type = MetroSystemIconType.Refresh,
                            label = "replay",
                            onClick = { replay++ },
                        ),
                    )
                },
                menuItems = envMenu,
                fullyCollapsed = route == LabRoute.Root,
                minimized = section?.fullScreen == true,
                modifier = Modifier.align(Alignment.BottomCenter),
            )

            overlay.content?.let { content ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MetroTheme.colors.background),
                ) { content() }
            }

            MetroToastHost(
                controller = toast,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RootPanorama(
    skipIntro: Boolean,
    onIntroDone: () -> Unit,
    onOpen: (String) -> Unit,
) {
    val titles = listOf("environment") + LabCatalog.groups.map { it.title }
    val pagerState = rememberPagerState(pageCount = { titles.size })

    Column(modifier = Modifier.fillMaxSize()) {
        MetroPanoramaBrandEnter(skipEnter = skipIntro) {
            MetroPanoramaBrandTitle(
                text = "test lab",
                pageProgress = pagerState.currentPage + pagerState.currentPageOffsetFraction,
                pageCount = pagerState.pageCount,
                brush = MetroPanoramaBrandGradients.Hub,
            )
        }
        MetroPanoramaBodyEnter(
            skipEnter = skipIntro,
            onEnterComplete = onIntroDone,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            MetroPanorama(
                titles = titles,
                pagerState = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 72.dp),
            ) { page ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                ) {
                    if (page == 0) {
                        EnvironmentPane()
                    } else {
                        LabCatalog.groups[page - 1].sections.forEach { section ->
                            MetroListItem(
                                title = section.title,
                                subtitle = section.blurb,
                                twoLineMinHeight = HubRowMinHeight,
                                onClick = { onOpen(section.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubpageContent(route: LabRoute) {
    when (route) {
        LabRoute.Root -> Unit
        is LabRoute.Section -> {
            val section = LabCatalog.find(route.id)
            if (section == null) {
                MissingSection(route.id)
            } else if (section.fullScreen) {
                Box(modifier = Modifier.fillMaxSize()) { section.content() }
            } else {
                SectionPage(title = section.title, blurb = section.blurb) { section.content() }
            }
        }
        is LabRoute.Detail -> SectionPage(title = route.title, blurb = null) {
            when (route.sectionId) {
                "subpage" -> SubpageDepthPage(route.depth)
                "settings" -> SettingsDetailPage(route.title)
                else -> MissingSection(route.sectionId)
            }
        }
    }
}

@Composable
private fun SectionPage(title: String, blurb: String?, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Same header the Settings / Shell apps use: tight 4dp / 16dp around the 64sp title.
        // (MetroPageHeader reserves a 98dp region and leaves a large gap under the app title.)
        MetroSettingsHeader(pageTitle = title, appTitle = "test lab")
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 72.dp),
        ) {
            if (blurb != null) LabCaption(blurb)
            content()
        }
    }
}

@Composable
private fun MissingSection(id: String) {
    Column(modifier = Modifier.fillMaxSize()) {
        MetroSettingsHeader(pageTitle = "missing", appTitle = "test lab")
        LabCaption("No section registered for “$id”.")
    }
}