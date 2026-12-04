package com.arsildo.merrpatenten.shared.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import com.arsildo.merrpatenten.shared.feature.bookmarks.navigation.Bookmarks
import com.arsildo.merrpatenten.shared.feature.bookmarks.navigation.BookmarksPractice
import com.arsildo.merrpatenten.shared.feature.catalog.navigation.Catalog
import com.arsildo.merrpatenten.shared.feature.catalog.navigation.SignDetail
import com.arsildo.merrpatenten.shared.feature.dashboard.navigation.Dashboard
import com.arsildo.merrpatenten.shared.feature.exam.navigation.Exam
import com.arsildo.merrpatenten.shared.feature.imagedetails.navigation.ZoomableImage
import com.arsildo.merrpatenten.shared.feature.mistakes.navigation.Mistakes
import com.arsildo.merrpatenten.shared.feature.mistakes.navigation.MistakesPractice
import com.arsildo.merrpatenten.shared.feature.preferences.navigation.Preferences
import com.arsildo.merrpatenten.shared.feature.statistics.navigation.Statistics
import com.github.terrakok.navigation3.browser.HierarchicalBrowserNavigation
import com.github.terrakok.navigation3.browser.buildBrowserHistoryFragment

@Composable
internal actual fun BrowserNavigationSync(currentKeyProvider: () -> NavKey) {
    HierarchicalBrowserNavigation {
        when (val currentKey = currentKeyProvider()) {
            is Dashboard -> buildBrowserHistoryFragment("dashboard")

            is Catalog -> buildBrowserHistoryFragment("catalog")

            is SignDetail -> buildBrowserHistoryFragment("sign", mapOf("id" to currentKey.signId.toString()))

            is Mistakes -> buildBrowserHistoryFragment("mistakes")

            is MistakesPractice -> buildBrowserHistoryFragment("mistakes-practice")

            is Bookmarks -> buildBrowserHistoryFragment("bookmarks")

            is BookmarksPractice -> buildBrowserHistoryFragment("bookmarks-practice")

            is Statistics -> buildBrowserHistoryFragment("statistics")

            is Preferences -> buildBrowserHistoryFragment("preferences")

            is Exam -> buildBrowserHistoryFragment(
                "exam",
                mapOf(
                    "category" to currentKey.category,
                    "type" to currentKey.type.name,
                ),
            )

            is ZoomableImage -> buildBrowserHistoryFragment("image", mapOf("id" to currentKey.imageId.toString()))

            else -> null
        }
    }
}
