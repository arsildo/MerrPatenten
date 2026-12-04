package com.arsildo.merrpatenten.shared.core.designsystem

actual object ApplicationLocaleManager : ApplicationLocaleManagerUseCase {
    private var currentLocale: String = "sq"

    actual override fun setDefaultLocale() {
        currentLocale = "sq"
    }

    actual override fun getLocale(): String = currentLocale

    actual override fun setLocale(locale: ApplicationLocale) {
        currentLocale = locale.localeCode
    }

    actual override fun restartApp() = Unit
}
