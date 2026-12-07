package com.arsildo.merrpatenten.shared.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import merrpatenten.shared_core.design_system.generated.resources.GoogleSansFlex
import merrpatenten.shared_core.design_system.generated.resources.Res
import org.jetbrains.compose.resources.Font

@Composable
fun GoogleSansFlexTypography(): Typography {
    val font = Font(resource = Res.font.GoogleSansFlex)
    val baseTypography = MaterialTheme.typography

    return remember(font, baseTypography) {
        val googleSansFlex = FontFamily(font)
        with(baseTypography) {
            copy(
                displayLarge = displayLarge.copy(fontFamily = googleSansFlex),
                displayMedium = displayMedium.copy(fontFamily = googleSansFlex),
                displaySmall = displaySmall.copy(fontFamily = googleSansFlex),
                headlineLarge = headlineLarge.copy(fontFamily = googleSansFlex),
                headlineMedium = headlineMedium.copy(fontFamily = googleSansFlex),
                headlineSmall = headlineSmall.copy(fontFamily = googleSansFlex),
                titleLarge = titleLarge.copy(fontFamily = googleSansFlex),
                titleMedium = titleMedium.copy(fontFamily = googleSansFlex),
                titleSmall = titleSmall.copy(fontFamily = googleSansFlex),
                labelLarge = labelLarge.copy(fontFamily = googleSansFlex),
                labelMedium = labelMedium.copy(fontFamily = googleSansFlex),
                labelSmall = labelSmall.copy(fontFamily = googleSansFlex),
                bodyLarge = bodyLarge.copy(fontFamily = googleSansFlex),
                bodyMedium = bodyMedium.copy(fontFamily = googleSansFlex),
                bodySmall = bodySmall.copy(fontFamily = googleSansFlex),
            )
        }
    }
}
