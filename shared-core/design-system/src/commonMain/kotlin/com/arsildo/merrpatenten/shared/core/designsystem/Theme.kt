package com.arsildo.merrpatenten.shared.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

internal val LightColorScheme = lightColorScheme(
    primary = md_theme_light_primary,
    onPrimary = md_theme_light_onPrimary,
    primaryContainer = md_theme_light_primaryContainer,
    onPrimaryContainer = md_theme_light_onPrimaryContainer,
    secondary = md_theme_light_secondary,
    onSecondary = md_theme_light_onSecondary,
    secondaryContainer = md_theme_light_secondaryContainer,
    onSecondaryContainer = md_theme_light_onSecondaryContainer,
    tertiary = md_theme_light_tertiary,
    onTertiary = md_theme_light_onTertiary,
    tertiaryContainer = md_theme_light_tertiaryContainer,
    onTertiaryContainer = md_theme_light_onTertiaryContainer,
    error = md_theme_light_error,
    onError = md_theme_light_onError,
    errorContainer = md_theme_light_errorContainer,
    onErrorContainer = md_theme_light_onErrorContainer,
    outline = md_theme_light_outline,
    background = md_theme_light_background,
    onBackground = md_theme_light_onBackground,
    surface = md_theme_light_surface,
    onSurface = md_theme_light_onSurface,
    surfaceVariant = md_theme_light_surfaceVariant,
    onSurfaceVariant = md_theme_light_onSurfaceVariant,
    inverseSurface = md_theme_light_inverseSurface,
    inverseOnSurface = md_theme_light_inverseOnSurface,
    inversePrimary = md_theme_light_inversePrimary,
    surfaceTint = md_theme_light_surfaceTint,
    outlineVariant = md_theme_light_outlineVariant,
    scrim = md_theme_light_scrim,
    surfaceDim = md_theme_light_surfaceDim,
    surfaceBright = md_theme_light_surfaceBright,
    surfaceContainerLowest = md_theme_light_surfaceContainerLowest,
    surfaceContainerLow = md_theme_light_surfaceContainerLow,
    surfaceContainer = md_theme_light_surfaceContainer,
    surfaceContainerHigh = md_theme_light_surfaceContainerHigh,
    surfaceContainerHighest = md_theme_light_surfaceContainerHighest,
)

internal val DarkColorScheme = darkColorScheme(
    primary = md_theme_dark_primary,
    onPrimary = md_theme_dark_onPrimary,
    primaryContainer = md_theme_dark_primaryContainer,
    onPrimaryContainer = md_theme_dark_onPrimaryContainer,
    secondary = md_theme_dark_secondary,
    onSecondary = md_theme_dark_onSecondary,
    secondaryContainer = md_theme_dark_secondaryContainer,
    onSecondaryContainer = md_theme_dark_onSecondaryContainer,
    tertiary = md_theme_dark_tertiary,
    onTertiary = md_theme_dark_onTertiary,
    tertiaryContainer = md_theme_dark_tertiaryContainer,
    onTertiaryContainer = md_theme_dark_onTertiaryContainer,
    error = md_theme_dark_error,
    onError = md_theme_dark_onError,
    errorContainer = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,
    outline = md_theme_dark_outline,
    background = md_theme_dark_background,
    onBackground = md_theme_dark_onBackground,
    surface = md_theme_dark_surface,
    onSurface = md_theme_dark_onSurface,
    surfaceVariant = md_theme_dark_surfaceVariant,
    onSurfaceVariant = md_theme_dark_onSurfaceVariant,
    inverseSurface = md_theme_dark_inverseSurface,
    inverseOnSurface = md_theme_dark_inverseOnSurface,
    inversePrimary = md_theme_dark_inversePrimary,
    surfaceTint = md_theme_dark_surfaceTint,
    outlineVariant = md_theme_dark_outlineVariant,
    scrim = md_theme_dark_scrim,
    surfaceDim = md_theme_dark_surfaceDim,
    surfaceBright = md_theme_dark_surfaceBright,
    surfaceContainerLowest = md_theme_dark_surfaceContainerLowest,
    surfaceContainerLow = md_theme_dark_surfaceContainerLow,
    surfaceContainer = md_theme_dark_surfaceContainer,
    surfaceContainerHigh = md_theme_dark_surfaceContainerHigh,
    surfaceContainerHighest = md_theme_dark_surfaceContainerHighest,
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

val MaterialTheme.semanticColors: SemanticColors
    @Composable
    get() = LocalSemanticColors.current

expect val supportsDynamicColor: Boolean

expect val isWeb: Boolean

@Composable
expect fun getColorScheme(darkTheme: Boolean, dynamicColor: Boolean): ColorScheme

@Composable
internal expect fun SystemBarAppearanceEffect(darkTheme: Boolean)

@Composable
fun MerrPatentenTheme(darkTheme: Boolean = isSystemInDarkTheme(), dynamicColor: Boolean = true, content: @Composable () -> Unit) {
    val colorScheme = animateColorScheme(
        getColorScheme(darkTheme = darkTheme, dynamicColor = dynamicColor),
    )
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    SystemBarAppearanceEffect(darkTheme = darkTheme)

    CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            typography = GoogleSansFlexTypography(),
            shapes = MerrPatentenShapes,
            content = content,
        )
    }
}

@Composable
fun AnimateColorSchemeTransition(content: @Composable () -> Unit) {
    MaterialExpressiveTheme(
        colorScheme = animateColorScheme(MaterialTheme.colorScheme),
        typography = MaterialTheme.typography,
        shapes = MerrPatentenShapes,
        content = content,
    )
}

@Composable
private fun animateColorScheme(scheme: ColorScheme): ColorScheme {
    val animation: AnimationSpec<Color> = remember {
        spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow,
        )
    }

    @Composable
    fun Color.animated(label: String): Color = animateColorAsState(
        targetValue = this,
        animationSpec = animation,
        label = label,
    ).value

    return scheme.copy(
        primary = scheme.primary.animated("Primary"),
        onPrimary = scheme.onPrimary.animated("OnPrimary"),
        primaryContainer = scheme.primaryContainer.animated("PrimaryContainer"),
        onPrimaryContainer = scheme.onPrimaryContainer.animated("OnPrimaryContainer"),
        inversePrimary = scheme.inversePrimary.animated("InversePrimary"),
        secondary = scheme.secondary.animated("Secondary"),
        onSecondary = scheme.onSecondary.animated("OnSecondary"),
        secondaryContainer = scheme.secondaryContainer.animated("SecondaryContainer"),
        onSecondaryContainer = scheme.onSecondaryContainer.animated("OnSecondaryContainer"),
        tertiary = scheme.tertiary.animated("Tertiary"),
        onTertiary = scheme.onTertiary.animated("OnTertiary"),
        tertiaryContainer = scheme.tertiaryContainer.animated("TertiaryContainer"),
        onTertiaryContainer = scheme.onTertiaryContainer.animated("OnTertiaryContainer"),
        background = scheme.background.animated("Background"),
        onBackground = scheme.onBackground.animated("OnBackground"),
        surface = scheme.surface.animated("Surface"),
        onSurface = scheme.onSurface.animated("OnSurface"),
        surfaceVariant = scheme.surfaceVariant.animated("SurfaceVariant"),
        onSurfaceVariant = scheme.onSurfaceVariant.animated("OnSurfaceVariant"),
        surfaceTint = scheme.surfaceTint.animated("SurfaceTint"),
        inverseSurface = scheme.inverseSurface.animated("InverseSurface"),
        inverseOnSurface = scheme.inverseOnSurface.animated("InverseOnSurface"),
        error = scheme.error.animated("Error"),
        onError = scheme.onError.animated("OnError"),
        errorContainer = scheme.errorContainer.animated("ErrorContainer"),
        onErrorContainer = scheme.onErrorContainer.animated("OnErrorContainer"),
        outline = scheme.outline.animated("Outline"),
        outlineVariant = scheme.outlineVariant.animated("OutlineVariant"),
        scrim = scheme.scrim.animated("Scrim"),
        surfaceBright = scheme.surfaceBright.animated("SurfaceBright"),
        surfaceDim = scheme.surfaceDim.animated("SurfaceDim"),
        surfaceContainerLowest = scheme.surfaceContainerLowest.animated("SurfaceContainerLowest"),
        surfaceContainerLow = scheme.surfaceContainerLow.animated("SurfaceContainerLow"),
        surfaceContainer = scheme.surfaceContainer.animated("SurfaceContainer"),
        surfaceContainerHigh = scheme.surfaceContainerHigh.animated("SurfaceContainerHigh"),
        surfaceContainerHighest = scheme.surfaceContainerHighest.animated("SurfaceContainerHighest"),
    )
}
