package com.metro.testlab.sections

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.metro.testlab.ui.LabButtonRow
import com.metro.testlab.ui.LabCaption
import com.metro.testlab.ui.LabEnvReadout
import com.metro.testlab.ui.LabHeader
import com.metro.testlab.ui.LabSpecimen
import com.metro.testlab.ui.LocalLabReplay
import com.metro.testlab.ui.LocalLabToast
import com.metro.ui.MetroAppGlyphs
import com.metro.ui.MetroColors
import com.metro.ui.MetroDimens
import com.metro.ui.MetroText
import com.metro.ui.MetroTextStyle
import com.metro.ui.MetroTheme
import com.metro.ui.MetroTile
import com.metro.ui.MetroTileSize
import com.metro.ui.MetroTransitions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TilesSection() {
    val toast = LocalLabToast.current
    val accent = MetroTheme.colors.accent

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("MetroTile at the three Start sizes. Fill is the accent; text colour comes from MetroColors.tileContentColor.")

        LabHeader("sizes")
        Column(
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MetroTile(title = "small", size = MetroTileSize.Small, backgroundColor = accent, onClick = { toast.show("small") })
                MetroTile(title = "small", size = MetroTileSize.Small, backgroundColor = accent, counter = 3, onClick = { toast.show("small + counter") })
            }
            MetroTile(title = "medium", size = MetroTileSize.Medium, backgroundColor = accent, onClick = { toast.show("medium") })
            MetroTile(title = "wide", size = MetroTileSize.Wide, backgroundColor = accent, counter = 12, onClick = { toast.show("wide + counter") })
        }

        LabHeader("content colour vs fill")
        LabCaption("Light fills (lime, yellow, amber…) must switch to black text; dark fills keep white.")
        Row(
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MetroTile(title = "lime", size = MetroTileSize.Small, backgroundColor = MetroColors.AccentLime)
            MetroTile(title = "cobalt", size = MetroTileSize.Small, backgroundColor = MetroColors.AccentCobalt)
        }

        LabHeader("long-press / elevated")
        Row(
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MetroTile(
                title = "hold me",
                size = MetroTileSize.Small,
                backgroundColor = accent,
                onClick = { toast.show("tap") },
                onLongClick = { toast.show("long press") },
            )
            MetroTile(title = "elevated", size = MetroTileSize.Small, backgroundColor = accent, elevated = true)
        }

        LabHeader("with glyph")
        Row(
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            GlyphTile(MetroAppGlyphs.Music, accent)
            GlyphTile(MetroAppGlyphs.Calendar, accent)
            GlyphTile(MetroAppGlyphs.Camera, accent)
        }
    }
}

@Composable
private fun GlyphTile(res: Int, fill: Color) {
    Box(
        modifier = Modifier
            .size(99.dp)
            .background(fill),
        contentAlignment = Alignment.Center,
    ) {
        Image(painter = painterResource(res), contentDescription = null, modifier = Modifier.size(56.dp))
    }
}

/**
 * Press tilt — mirrors the launcher's Start-tile behaviour (it is NOT imported: apps may not
 * depend on each other). The tile pivots toward the touch point and shrinks slightly while held.
 */
@Composable
fun TileTiltSection() {
    val accent = MetroTheme.colors.accent
    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Press and hold anywhere on a tile: it tilts away from the finger (max ${MaxTiltDegrees.toInt()}°) and scales to ${(PressScale * 100).toInt()}%, then springs back on release. Drag outside to cancel.")

        LabHeader("small / medium / wide")
        Column(
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TiltTile("small", MetroTileSize.Small, accent)
            TiltTile("medium", MetroTileSize.Medium, accent)
            TiltTile("wide", MetroTileSize.Wide, accent)
        }
        LabCaption("Reference: launcher Start tiles must feel identical. Differences here mean the launcher or the toolkit drifted.")
    }
}

private const val MaxTiltDegrees = 10f
private const val PressScale = 0.94f

@Composable
private fun TiltTile(title: String, size: MetroTileSize, fill: Color) {
    val rx = remember { Animatable(0f) }
    val ry = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    var box by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = Modifier
            .size(size.size.width, size.size.height)
            .onSizeChanged { box = it }
            .graphicsLayer {
                rotationX = rx.value
                rotationY = ry.value
                scaleX = scale.value
                scaleY = scale.value
                cameraDistance = 12f * density * 8f
                transformOrigin = TransformOrigin.Center
            }
            .pointerInput(box) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val nx = ((down.position.x / box.width.coerceAtLeast(1)) * 2f - 1f).coerceIn(-1f, 1f)
                    val ny = ((down.position.y / box.height.coerceAtLeast(1)) * 2f - 1f).coerceIn(-1f, 1f)
                    scope.launch { rx.animateTo(-ny * MaxTiltDegrees, spring(stiffness = 900f)) }
                    scope.launch { ry.animateTo(nx * MaxTiltDegrees, spring(stiffness = 900f)) }
                    scope.launch { scale.animateTo(PressScale, spring(stiffness = 900f)) }
                    waitForUpOrCancellation()
                    scope.launch { rx.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = 500f)) }
                    scope.launch { ry.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = 500f)) }
                    scope.launch { scale.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 500f)) }
                }
            }
            .background(fill),
        contentAlignment = Alignment.BottomStart,
    ) {
        MetroText(
            text = title,
            style = MetroTextStyle.Body,
            color = MetroColors.tileContentColor(fill),
            modifier = Modifier.padding(8.dp),
        )
    }
}

/**
 * Live-tile turnstile — mirrors the launcher flip: face A rotates 0→90° (half of
 * [MetroTransitions.TileFlipMs]), swaps to face B, rotates back 90→0 with a damped settle.
 */
@Composable
fun TileFlipSection() {
    val accent = MetroTheme.colors.accent
    val replay = LocalLabReplay.current
    var autoLoop by remember { mutableStateOf(false) }
    var flipCount by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxWidth()) {
        LabEnvReadout()
        LabCaption("Turnstile = ${MetroTransitions.TileFlipMs}ms: ${MetroTransitions.TileFlipHalfMs}ms out to 90° about the X axis, face swap, then a damped spring (ζ=${MetroTransitions.TileFlipSettleDampingRatio}) back to 0°.")

        LabHeader("manual")
        LabSpecimen("tap the tile to flip · flips: $flipCount") {
            FlipTile(trigger = flipCount, accent = accent, onTap = { flipCount++ })
        }
        LabButtonRow("flip" to { flipCount++ }, "auto ${if (autoLoop) "off" else "on"}" to { autoLoop = !autoLoop })

        LabHeader("staggered group")
        LabCaption("Start flips tiles in a loose stagger — three tiles, 250ms apart.")
        Row(
            modifier = Modifier.padding(horizontal = MetroDimens.ScreenHorizontalMargin),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(0, 250, 500).forEach { offset ->
                FlipTile(trigger = flipCount, delayMs = offset.toLong(), accent = accent, small = true, onTap = { flipCount++ })
            }
        }
    }

    LaunchedEffect(autoLoop, replay) {
        while (autoLoop) {
            delay(2_500)
            flipCount++
        }
    }
}

@Composable
private fun FlipTile(
    trigger: Int,
    accent: Color,
    onTap: () -> Unit,
    delayMs: Long = 0L,
    small: Boolean = false,
) {
    val rotation = remember { Animatable(0f) }
    var showBack by remember { mutableStateOf(false) }
    val camera = 12f * LocalDensity.current.density * 8f
    val tile = if (small) MetroTileSize.Small else MetroTileSize.Medium

    LaunchedEffect(trigger) {
        if (trigger == 0) return@LaunchedEffect
        delay(delayMs)
        rotation.animateTo(90f, MetroTransitions.tileFlipHalfTween())
        showBack = !showBack
        rotation.snapTo(-90f)
        rotation.animateTo(
            0f,
            spring(
                dampingRatio = MetroTransitions.TileFlipSettleDampingRatio,
                stiffness = MetroTransitions.TileFlipSettleStiffness,
            ),
        )
    }

    Box(
        modifier = Modifier
            .size(tile.size.width, tile.size.height)
            .clipToBounds()
            .graphicsLayer {
                rotationX = rotation.value
                cameraDistance = camera
            }
            .background(if (showBack) MetroColors.tileContentColor(accent).copy(alpha = 0.18f).compositeOver(accent) else accent)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    if (waitForUpOrCancellation() != null) onTap()
                }
            },
        contentAlignment = Alignment.BottomStart,
    ) {
        MetroText(
            text = if (showBack) "back face" else "front face",
            style = MetroTextStyle.Body,
            color = MetroColors.tileContentColor(accent),
            modifier = Modifier.padding(8.dp),
        )
    }
}