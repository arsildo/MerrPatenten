package com.arsildo.merrpatenten.web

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
    document.getElementById("splash")?.remove()
    ComposeViewport(document.body!!) {
        MerrPatentenApp()
    }
}
