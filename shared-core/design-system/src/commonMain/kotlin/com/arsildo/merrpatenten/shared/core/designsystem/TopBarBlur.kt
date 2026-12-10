package com.arsildo.merrpatenten.shared.core.designsystem

import androidx.compose.animation.core.EaseIn
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

private val TopBarProgressiveBlur = HazeProgressive.verticalGradient(
    startIntensity = 1f,
    endIntensity = 0f,
    easing = EaseIn,
)

// Feathers the downscaled blur layer out across the bottom padding so no resolution seam appears.
private val TopBarBlurMask = Brush.verticalGradient(
    0.00f to Color.Black,
    0.85f to Color.Black,
    1.00f to Color.Transparent,
)

@Stable
class TopBarBlurState internal constructor(internal val hazeState: HazeState?)

@Composable
fun rememberTopBarBlurState(): TopBarBlurState {
    val hazeState = if (isWeb) null else rememberHazeState()
    return remember(hazeState) { TopBarBlurState(hazeState) }
}

fun Modifier.topBarBlurSource(state: TopBarBlurState): Modifier = state.hazeState?.let { hazeSource(state = it) } ?: this

@Composable
fun Modifier.topBarProgressiveBlur(
    state: TopBarBlurState,
    scrollState: ScrollState,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
): Modifier {
    val hazeState = state.hazeState
    if (hazeState == null) {
        val topBarGradient = remember(backgroundColor) {
            Brush.verticalGradient(
                0.00f to backgroundColor,
                0.25f to backgroundColor.copy(alpha = 1f),
                0.50f to backgroundColor.copy(alpha = 0.8f),
                0.70f to backgroundColor.copy(alpha = 0.55f),
                0.85f to backgroundColor.copy(alpha = 0.3f),
                0.95f to backgroundColor.copy(alpha = 0.1f),
                1.00f to Color.Transparent,
            )
        }
        return background(brush = topBarGradient)
    }

    val blurFadeDistancePx = with(LocalDensity.current) { 16.dp.toPx() }
    val topBarBlurAlpha = remember(scrollState, blurFadeDistancePx) {
        derivedStateOf {
            (scrollState.value / blurFadeDistancePx).coerceIn(0f, 1f)
        }
    }
    val hazeInput = remember(hazeState) { HazeInput.Backdrop(hazeState) }
    val topBarBlurStyle = remember(backgroundColor, topBarBlurAlpha) {
        val tintAlpha = if (backgroundColor.luminance() >= 0.5f) 0.72f else 0.78f
        val colorEffects = listOf(HazeColorEffect.tint(backgroundColor.copy(alpha = tintAlpha)))
        val fallbackEffect = HazeColorEffect.tint(backgroundColor)
        HazeBlurStyle {
            blurRadius(16.dp)
            // Progressive blur cannot fuse noise with tint; disable Softlight noise pass.
            noiseFactor(0f)
            backgroundColor(backgroundColor)
            colorEffects(colorEffects)
            fallbackColorEffect(fallbackEffect)
            progressive(TopBarProgressiveBlur)
            mask(TopBarBlurMask)
            // Stays 0 at rest to skip GPU blur passes; read in node without recomposition.
            alpha(topBarBlurAlpha.value)
        }
    }
    return hazeBlur(
        input = hazeInput,
        style = topBarBlurStyle,
        // 0.5x capture scale cuts GPU work ~4x vs Balanced and avoids API 31-32 multi-band layers.
        performanceMode = HazePerformanceMode.Performance,
        expandLayerBounds = false,
    )
}
