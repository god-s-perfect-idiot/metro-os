package com.metro.testlab.sections

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import com.metro.testlab.ui.LabCaption
import com.metro.testlab.ui.LabEnvReadout
import com.metro.testlab.ui.LabHeader
import com.metro.testlab.ui.LocalLabReplay
import com.metro.testlab.ui.LocalLabToast
import com.metro.ui.MetroAppTitle
import com.metro.ui.MetroBorderButton
import com.metro.ui.MetroDimens
import com.metro.ui.MetroHubTitleRow
import com.metro.ui.MetroListItem
import com.metro.ui.MetroPanorama
import com.metro.ui.MetroPanoramaBodyEnter
import com.metro.ui.MetroPanoramaBrandEnter
import com.metro.ui.MetroPanoramaBrandGradients
import com.metro.ui.MetroPanoramaBrandTitle
import com.metro.ui.MetroPivot
import com.metro.ui.MetroText
import com.metro.ui.MetroTextStyle
import com.metro.ui.MetroTheme
import kotlinx.coroutines.launch

/** Full-screen: a real pivot (header + title row + swipeable pages). */
@Composable
fun PivotSection() {
    val toast = LocalLabToast.current
    val titles = listOf("all", "unread", "flagged", "archive", "spam", "drafts", "sent")
    val pagerState = rememberPagerState(pageCount = { titles.size })
    val scope = rememberCoroutineScope()

    MetroPivot(
        titles = titles,
        pagerState = pagerState,
        modifier = Modifier.fillMaxSize(),
        header = { MetroAppTitle(title = "TEST LAB") },
        onTitleClick = { index ->
            scope.launch { pagerState.animateScrollToPage(index) }
            toast.show("tab: ${titles[index]}")
        },
    ) { page ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            if (page == 0) {
                LabEnvReadout()
                LabCaption("7 tabs (WP8.1 max). Selected = full-colour, others 60%. Swipe, or tap a title. Titles run off the edge — never wrap.")
            }
            repeat(if (page == 0) 12 else 8) { i ->
                MetroListItem(
                    title = "${titles[page]} item ${i + 1}",
                    subtitle = "pivot page ${page + 1} of ${titles.size}",
                    twoLineMinHeight = 76.dp,
                    onClick = { toast.show("${titles[page]} #${i + 1}") },
                )
            }
        }
    }
}

/** Full-screen: panorama with a gradient brand title that parallax-scrolls with the pages. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PanoramaSection() {
    val toast = LocalLabToast.current
    val replay = LocalLabReplay.current
    val titles = listOf("collection", "get music", "now playing", "local")
    val pagerState = rememberPagerState(pageCount = { titles.size })
    var gradientIndex by remember { mutableIntStateOf(0) }
    val gradients: List<Pair<String, Brush>> = listOf(
        "music" to MetroPanoramaBrandGradients.Music,
        "hub" to MetroPanoramaBrandGradients.Hub,
        "metron" to MetroPanoramaBrandGradients.Metron,
        "news" to MetroPanoramaBrandGradients.News,
    )

    Column(modifier = Modifier.fillMaxSize()) {
        MetroPanoramaBrandEnter(loadKey = replay) {
            MetroPanoramaBrandTitle(
                text = gradients[gradientIndex].first,
                pageProgress = pagerState.currentPage + pagerState.currentPageOffsetFraction,
                pageCount = pagerState.pageCount,
                brush = gradients[gradientIndex].second,
            )
        }
        MetroPanoramaBodyEnter(
            loadKey = replay,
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
                onTitleClick = { toast.show("hub title: ${titles[it]}") },
            ) { page ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                ) {
                    if (page == 0) {
                        LabEnvReadout()
                        LabCaption("Brand title scrolls at a fraction of the page speed; the next hub title peeks on the right. Replay (app bar) re-runs the intro.")
                        MetroBorderButton(
                            text = "next gradient: ${gradients[(gradientIndex + 1) % gradients.size].first}",
                            onClick = { gradientIndex = (gradientIndex + 1) % gradients.size },
                            modifier = Modifier.padding(
                                horizontal = MetroDimens.ScreenHorizontalMargin,
                                vertical = 12.dp,
                            ),
                        )
                    }
                    repeat(6) { i ->
                        MetroListItem(
                            title = "${titles[page]} ${i + 1}",
                            subtitle = "panorama section ${page + 1}",
                            twoLineMinHeight = 76.dp,
                            onClick = { toast.show("${titles[page]} ${i + 1}") },
                        )
                    }
                }
            }
        }
    }
}

/** Pivot title row on its own, both modes of scroll centring, no pager. */
@Composable
fun TitleRowSection() {
    var selected by remember { mutableIntStateOf(0) }
    val titles = listOf("overview", "very long pivot title", "short", "another long one here", "end")

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("MetroHubTitleRow in isolation: tap a title to select — the row scrolls to keep it anchored at the left; neighbours stay at 60%.")
        LabHeader("title row")
        MetroHubTitleRow(titles = titles, selectedIndex = selected, onTitleClick = { selected = it })
        LabCaption("selected = ${titles[selected]}")

        LabHeader("overflow behaviour")
        MetroText(
            text = "an extremely long pivot header that runs off",
            style = MetroTextStyle.PivotTab,
            modifier = Modifier.padding(start = MetroDimens.ScreenHorizontalMargin),
        )
        LabCaption("the line above must clip at the screen edge, no wrap, no ellipsis.")

        LabHeader("colour")
        MetroText(
            text = "selected accent title",
            style = MetroTextStyle.PivotTab,
            color = MetroTheme.colors.accent,
            modifier = Modifier.padding(start = MetroDimens.ScreenHorizontalMargin),
        )
        Box(modifier = Modifier.padding(bottom = 12.dp))
    }
}
