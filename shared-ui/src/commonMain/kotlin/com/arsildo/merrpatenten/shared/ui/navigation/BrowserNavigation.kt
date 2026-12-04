package com.arsildo.merrpatenten.shared.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey

@Composable
internal expect fun BrowserNavigationSync(currentKeyProvider: () -> NavKey)
