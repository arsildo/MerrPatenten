package com.arsildo.merrpatenten.web

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.arsildo.merrpatenten.shared.core.designsystem.ApplicationLocaleManager
import com.arsildo.merrpatenten.shared.ui.MerrPatentenApp
import com.arsildo.merrpatenten.shared.ui.di.initKoin
import kotlinx.browser.document

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ApplicationLocaleManager.setDefaultLocale()
    initKoin()
    ComposeViewport(document.body!!) {
        MerrPatentenApp()
        LaunchedEffect(Unit) {
            // The first frame is drawn in the same animation frame, so the splash never flashes to blank.
            withFrameNanos { }
            document.getElementById("splash")?.remove()
        }
    }
}
