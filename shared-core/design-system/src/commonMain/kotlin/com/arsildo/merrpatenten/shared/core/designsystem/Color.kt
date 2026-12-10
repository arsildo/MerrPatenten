package com.arsildo.merrpatenten.shared.core.designsystem

import androidx.compose.ui.graphics.Color

val md_theme_light_primary = Color(0xFF141414)
val md_theme_light_onPrimary = Color(0xFFFFFFFF)
val md_theme_light_primaryContainer = Color(0xFF1C1C1C)
val md_theme_light_onPrimaryContainer = Color(0xFFFFFFFF)
val md_theme_light_secondary = Color(0xFF3D3D3D)
val md_theme_light_onSecondary = Color(0xFFFFFFFF)
val md_theme_light_secondaryContainer = Color(0xFF3D3D3D)
val md_theme_light_onSecondaryContainer = Color(0xFFFFFFFF)
val md_theme_light_tertiary = Color(0xFF9E5200)
val md_theme_light_onTertiary = Color(0xFFFFFFFF)
val md_theme_light_tertiaryContainer = Color(0xFFFF9500)
val md_theme_light_onTertiaryContainer = Color(0xFF1A1000)
val md_theme_light_error = Color(0xFFBF2222)
val md_theme_light_onError = Color(0xFFFFFFFF)
val md_theme_light_errorContainer = Color(0xFFBF2222)
val md_theme_light_onErrorContainer = Color(0xFFFFFFFF)
val md_theme_light_outline = Color(0xFF6B6B6B)
val md_theme_light_background = Color(0xFFFFFFFF)
val md_theme_light_onBackground = Color(0xFF111111)
val md_theme_light_surface = Color(0xFFFFFFFF)
val md_theme_light_onSurface = Color(0xFF111111)
val md_theme_light_surfaceVariant = Color(0xFFE2E2E2)
val md_theme_light_onSurfaceVariant = Color(0xFF424242)
val md_theme_light_inverseSurface = Color(0xFF1C1C1C)
val md_theme_light_inverseOnSurface = Color(0xFFF5F5F5)
val md_theme_light_inversePrimary = Color(0xFFF5F5F5)
val md_theme_light_shadow = Color(0xFF000000)
val md_theme_light_surfaceTint = Color(0xFF141414)
val md_theme_light_outlineVariant = Color(0xFFC4C4C4)
val md_theme_light_scrim = Color(0xFF000000)
val md_theme_light_surfaceDim = Color(0xFFD4D4D4)
val md_theme_light_surfaceBright = Color(0xFFFFFFFF)
val md_theme_light_surfaceContainerLowest = Color(0xFFFFFFFF)
val md_theme_light_surfaceContainerLow = Color(0xFFF4F4F4)
val md_theme_light_surfaceContainer = Color(0xFFECECEC)
val md_theme_light_surfaceContainerHigh = Color(0xFFE5E5E5)
val md_theme_light_surfaceContainerHighest = Color(0xFFD8D8D8)

val md_theme_dark_primary = Color(0xFFF5F5F5)
val md_theme_dark_onPrimary = Color(0xFF111111)
val md_theme_dark_primaryContainer = Color(0xFFEFEFEF)
val md_theme_dark_onPrimaryContainer = Color(0xFF111111)
val md_theme_dark_secondary = Color(0xFFC8C8C8)
val md_theme_dark_onSecondary = Color(0xFF141414)
val md_theme_dark_secondaryContainer = Color(0xFF3D3D3D)
val md_theme_dark_onSecondaryContainer = Color(0xFFFFFFFF)
val md_theme_dark_tertiary = Color(0xFFFF9F0A)
val md_theme_dark_onTertiary = Color(0xFF1A1000)
val md_theme_dark_tertiaryContainer = Color(0xFFF59300)
val md_theme_dark_onTertiaryContainer = Color(0xFF1A1000)
val md_theme_dark_error = Color(0xFFEF9A9A)
val md_theme_dark_onError = Color(0xFF3D0907)
val md_theme_dark_errorContainer = Color(0xFF9E2A2B)
val md_theme_dark_onErrorContainer = Color(0xFFFFFFFF)
val md_theme_dark_outline = Color(0xFF8E8E8E)
val md_theme_dark_background = Color(0xFF121212)
val md_theme_dark_onBackground = Color(0xFFF5F5F5)
val md_theme_dark_surface = Color(0xFF121212)
val md_theme_dark_onSurface = Color(0xFFF5F5F5)
val md_theme_dark_surfaceVariant = Color(0xFF2E2E2E)
val md_theme_dark_onSurfaceVariant = Color(0xFFB8B8B8)
val md_theme_dark_inverseSurface = Color(0xFFF5F5F5)
val md_theme_dark_inverseOnSurface = Color(0xFF141414)
val md_theme_dark_inversePrimary = Color(0xFF141414)
val md_theme_dark_shadow = Color(0xFF000000)
val md_theme_dark_surfaceTint = Color(0xFFF5F5F5)
val md_theme_dark_outlineVariant = Color(0xFF404040)
val md_theme_dark_scrim = Color(0xFF000000)
val md_theme_dark_surfaceDim = Color(0xFF121212)
val md_theme_dark_surfaceBright = Color(0xFF3A3A3A)
val md_theme_dark_surfaceContainerLowest = Color(0xFF0B0B0B)
val md_theme_dark_surfaceContainerLow = Color(0xFF1A1A1A)
val md_theme_dark_surfaceContainer = Color(0xFF212121)
val md_theme_dark_surfaceContainerHigh = Color(0xFF282828)
val md_theme_dark_surfaceContainerHighest = Color(0xFF333333)

// Semantic Colors
val Red = Color(0xFFBF2222)
val RedContainer = Color(0xFFBF2222)
val OnRedContainer = Color(0xFFFFFFFF)

val Green = Color(0xFF226E28)
val GreenContainer = Color(0xFF226E28)
val OnGreenContainer = Color(0xFFFFFFFF)

val RedDark = Color(0xFFEF9A9A)
val RedContainerDark = Color(0xFF9E2A2B)
val OnRedContainerDark = Color(0xFFFFFFFF)

val GreenDark = Color(0xFF81C784)
val GreenContainerDark = Color(0xFF236B2A)
val OnGreenContainerDark = Color(0xFFFFFFFF)

val Blue = Color(0xFF1D5BB8)
val BlueContainer = Color(0xFF1D5BB8)
val OnBlueContainer = Color(0xFFFFFFFF)

val BlueDark = Color(0xFF8AB4F8)
val BlueContainerDark = Color(0xFF1C4F9C)
val OnBlueContainerDark = Color(0xFFFFFFFF)

data class SemanticColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val info: Color,
    val onInfo: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
)

val LightSemanticColors = SemanticColors(
    success = Green,
    onSuccess = Color.White,
    successContainer = GreenContainer,
    onSuccessContainer = OnGreenContainer,
    info = Blue,
    onInfo = Color.White,
    infoContainer = BlueContainer,
    onInfoContainer = OnBlueContainer,
)

val DarkSemanticColors = SemanticColors(
    success = GreenDark,
    onSuccess = Color(0xFF072E0C),
    successContainer = GreenContainerDark,
    onSuccessContainer = OnGreenContainerDark,
    info = BlueDark,
    onInfo = Color(0xFF0A2242),
    infoContainer = BlueContainerDark,
    onInfoContainer = OnBlueContainerDark,
)
