package com.arsildo.merrpatenten.shared.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toPath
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import com.arsildo.merrpatenten.shared.core.designsystem.MerrPatentenTheme
import com.arsildo.merrpatenten.shared.core.designsystem.icons.CircleCheck
import com.arsildo.merrpatenten.shared.core.designsystem.icons.CloudExclamationPoint
import com.arsildo.merrpatenten.shared.core.designsystem.icons.SearchX
import com.arsildo.merrpatenten.shared.core.designsystem.icons.Star
import com.arsildo.merrpatenten.shared.core.designsystem.isWeb
import com.arsildo.merrpatenten.shared.core.designsystem.semanticColors
import kotlin.math.PI
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Visual tone for [ExpressiveEmptyState], mapping each mood to a curated
 * Material 3 Expressive [MaterialShapes] morph sequence and tonal color pair.
 */
enum class EmptyStateTone {
    Default,
    Celebratory,
    Search,
    Notice,
}

/**
 * Material 3 Expressive animated empty state with choreographed spring entrance,
 * a continuously morphing [MaterialShapes] hero badge, layered ambient accents,
 * and tactile tap-to-morph spring feedback.
 */
@Composable
fun ExpressiveEmptyState(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    tone: EmptyStateTone = EmptyStateTone.Default,
    contained: Boolean = false,
    action: (@Composable () -> Unit)? = null,
) {
    val motionScheme = MaterialTheme.motionScheme
    val heroScale = remember { Animatable(0.65f) }
    val heroAlpha = remember { Animatable(0f) }
    val heroTilt = remember { Animatable(-10f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(16f) }
    val actionAlpha = remember { Animatable(0f) }
    val actionScale = remember { Animatable(0.9f) }

    LaunchedEffect(Unit) {
        launch { heroAlpha.animateTo(1f, motionScheme.defaultEffectsSpec()) }
        launch { heroScale.animateTo(1f, motionScheme.defaultSpatialSpec()) }
        launch { heroTilt.animateTo(0f, motionScheme.defaultSpatialSpec()) }

        delay(70L.milliseconds)
        launch { textAlpha.animateTo(1f, motionScheme.defaultEffectsSpec()) }
        launch { textOffsetY.animateTo(0f, motionScheme.defaultSpatialSpec()) }

        delay(70L.milliseconds)
        launch { actionAlpha.animateTo(1f, motionScheme.defaultEffectsSpec()) }
        launch { actionScale.animateTo(1f, motionScheme.defaultSpatialSpec()) }
    }

    val colors = toneColors(tone)
    val containerColor = colors.first
    val contentColor = colors.second
    val polygons = remember(tone) { tonePolygons(tone) }

    val body: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            MorphingShapeBadge(
                icon = icon,
                tone = tone,
                polygons = polygons,
                containerColor = containerColor,
                contentColor = contentColor,
                modifier = Modifier.graphicsLayer {
                    alpha = heroAlpha.value
                    scaleX = heroScale.value
                    scaleY = heroScale.value
                    rotationZ = heroTilt.value
                },
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .graphicsLayer {
                        alpha = textAlpha.value
                        translationY = textOffsetY.value.dp.toPx()
                    },
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                if (!description.isNullOrBlank()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (action != null) {
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .graphicsLayer {
                            alpha = actionAlpha.value
                            scaleX = actionScale.value
                            scaleY = actionScale.value
                        },
                ) {
                    action()
                }
            }
        }
    }

    Box(
        modifier = modifier.padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (contained) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.widthIn(max = 420.dp),
            ) {
                body()
            }
        } else {
            body()
        }
    }
}

private val toneMorphCache = mutableMapOf<EmptyStateTone, List<Morph>>()

private fun buildMorphs(polygons: List<RoundedPolygon>): List<Morph> = List(polygons.size) { index ->
    Morph(polygons[index], polygons[(index + 1) % polygons.size])
}

private fun RoundedPolygon.writeToPath(path: Path) {
    val cubics = cubics
    if (cubics.isEmpty()) return
    path.moveTo(cubics[0].anchor0X, cubics[0].anchor0Y)
    for (i in cubics.indices) {
        val cubic = cubics[i]
        path.cubicTo(
            cubic.control0X,
            cubic.control0Y,
            cubic.control1X,
            cubic.control1Y,
            cubic.anchor1X,
            cubic.anchor1Y,
        )
    }
    path.close()
}

private class MorphPathCache {
    val path = Path()
    val matrix = Matrix()
    var tone: EmptyStateTone? = null
    var morphIndex: Int = -1
    var progress: Float = Float.NaN
    var width: Float = Float.NaN
    var height: Float = Float.NaN
    var usesMorph: Boolean = false
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MorphingShapeBadge(
    icon: ImageVector,
    tone: EmptyStateTone,
    polygons: List<RoundedPolygon>,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val motionScheme = MaterialTheme.motionScheme
    val scope = rememberCoroutineScope()

    var morphs by remember(tone) { mutableStateOf(toneMorphCache[tone]) }
    var morphStep by remember(tone) { mutableIntStateOf(0) }
    val activeMorphIndex = morphStep % polygons.size
    var tapGeneration by remember { mutableIntStateOf(0) }
    val morphProgress = remember { Animatable(0f) }
    val tapScale = remember { Animatable(1f) }

    // Compose on the web repaints the whole canvas on every animation frame, so looping motion would keep the
    // main thread busy for as long as an empty state is on screen. There the badge only animates on entry and tap.
    val ambientMotion = !isWeb

    // Precompute Morphs off the main thread once per tone, then drive periodic and tap morphs.
    // Between morphs, no animations run so the UI thread and ancestor Haze backdrop stay idle at 0 Hz.
    LaunchedEffect(tone, tapGeneration) {
        val readyMorphs = morphs ?: toneMorphCache[tone] ?: withContext(Dispatchers.Default) {
            buildMorphs(polygons)
        }.also { built ->
            toneMorphCache[tone] = built
        }
        if (morphs == null) {
            morphs = readyMorphs
        }

        if (tapGeneration > 0) {
            morphProgress.animateTo(1f, motionScheme.defaultSpatialSpec())
            morphStep++
            morphProgress.snapTo(0f)
        }
        if (!ambientMotion) return@LaunchedEffect
        while (true) {
            delay(3000L.milliseconds)
            morphProgress.animateTo(1f, motionScheme.slowSpatialSpec())
            morphStep++
            morphProgress.snapTo(0f)
        }
    }

    val pathCache = remember { MorphPathCache() }
    val haloColor = containerColor.copy(alpha = 0.28f)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(136.dp)
            .graphicsLayer {
                scaleX = tapScale.value
                scaleY = tapScale.value
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                tapGeneration++
                scope.launch {
                    tapScale.animateTo(0.88f, motionScheme.fastSpatialSpec())
                    tapScale.animateTo(1f, motionScheme.defaultSpatialSpec())
                }
            }
            .drawBehind {
                val readyMorphs = morphs
                val clampedProgress = morphProgress.value.coerceIn(0f, 1f)
                val usesMorph = clampedProgress > 0f && readyMorphs != null

                if (
                    pathCache.tone != tone ||
                    pathCache.morphIndex != activeMorphIndex ||
                    pathCache.progress != clampedProgress ||
                    pathCache.width != size.width ||
                    pathCache.height != size.height ||
                    pathCache.usesMorph != usesMorph
                ) {
                    val coreSize = size.minDimension * 0.72f
                    pathCache.path.rewind()
                    if (usesMorph) {
                        readyMorphs[activeMorphIndex].toPath(
                            progress = clampedProgress,
                            path = pathCache.path,
                            startAngle = 0,
                        )
                    } else {
                        polygons[activeMorphIndex].writeToPath(pathCache.path)
                    }
                    pathCache.matrix.reset()
                    pathCache.matrix.scale(x = coreSize, y = coreSize)
                    pathCache.path.transform(pathCache.matrix)
                    pathCache.path.translate(size.center - pathCache.path.getBounds().center)
                    pathCache.tone = tone
                    pathCache.morphIndex = activeMorphIndex
                    pathCache.progress = clampedProgress
                    pathCache.width = size.width
                    pathCache.height = size.height
                    pathCache.usesMorph = usesMorph
                }

                val pulse = sin(clampedProgress * PI.toFloat())
                val haloScale = 1.16f + 0.05f * pulse
                val rotationDegrees = ((morphStep + clampedProgress) * 18f) % 720f

                // Outer halo reuses the cached corePath via canvas transform instead of recomputing toPath()
                withTransform({
                    rotate(degrees = -rotationDegrees * 0.5f, pivot = size.center)
                    scale(scaleX = haloScale, scaleY = haloScale, pivot = size.center)
                }) {
                    drawPath(path = pathCache.path, color = haloColor)
                }

                rotate(degrees = rotationDegrees, pivot = size.center) {
                    drawPath(path = pathCache.path, color = containerColor)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier
                .size(40.dp)
                .graphicsLayer {
                    val pulse = sin(morphProgress.value.coerceIn(0f, 1f) * PI.toFloat())
                    val iconScale = 1f + 0.05f * pulse
                    scaleX = iconScale
                    scaleY = iconScale
                },
        )
    }
}

@Composable
private fun toneColors(tone: EmptyStateTone): Pair<Color, Color> = when (tone) {
    EmptyStateTone.Default ->
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer

    EmptyStateTone.Celebratory ->
        MaterialTheme.semanticColors.successContainer to MaterialTheme.semanticColors.onSuccessContainer

    EmptyStateTone.Search ->
        MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer

    EmptyStateTone.Notice ->
        MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun tonePolygons(tone: EmptyStateTone): List<RoundedPolygon> = when (tone) {
    EmptyStateTone.Default -> listOf(
        MaterialShapes.Cookie6Sided,
        MaterialShapes.Clover4Leaf,
        MaterialShapes.SoftBoom,
        MaterialShapes.Flower,
    )

    EmptyStateTone.Celebratory -> listOf(
        MaterialShapes.Sunny,
        MaterialShapes.Cookie9Sided,
        MaterialShapes.Clover4Leaf,
        MaterialShapes.SoftBurst,
    )

    EmptyStateTone.Search -> listOf(
        MaterialShapes.Slanted,
        MaterialShapes.Ghostish,
        MaterialShapes.Oval,
        MaterialShapes.PuffyDiamond,
    )

    EmptyStateTone.Notice -> listOf(
        MaterialShapes.Cookie4Sided,
        MaterialShapes.Clover8Leaf,
        MaterialShapes.Puffy,
        MaterialShapes.Arch,
    )
}

@Preview
@Composable
private fun ExpressiveEmptyStateDefaultPreview() {
    MerrPatentenTheme {
        Surface {
            ExpressiveEmptyState(
                icon = Star,
                title = "No Saved Questions",
                description = "Tap the star icon on any exam question to save it here for quick review.",
                tone = EmptyStateTone.Default,
            )
        }
    }
}

@Preview
@Composable
private fun ExpressiveEmptyStateCelebratoryPreview() {
    MerrPatentenTheme {
        Surface {
            ExpressiveEmptyState(
                icon = CircleCheck,
                title = "No Mistakes Recorded!",
                description = "Complete exam simulations to discover and track questions that need extra practice.",
                tone = EmptyStateTone.Celebratory,
            )
        }
    }
}

@Preview
@Composable
private fun ExpressiveEmptyStateNoticeDarkPreview() {
    MerrPatentenTheme(darkTheme = true) {
        Surface {
            ExpressiveEmptyState(
                icon = CloudExclamationPoint,
                title = "Result saving is disabled",
                tone = EmptyStateTone.Notice,
                action = {
                    FilledTonalButton(
                        onClick = {},
                        shapes = ButtonDefaults.shapes(),
                        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 16.dp),
                    ) {
                        Text(text = "Change setting")
                    }
                },
            )
        }
    }
}

@Preview
@Composable
private fun ExpressiveEmptyStateSearchPreview() {
    MerrPatentenTheme {
        Surface {
            ExpressiveEmptyState(
                icon = SearchX,
                title = "No signs or rules found",
                tone = EmptyStateTone.Search,
            )
        }
    }
}
