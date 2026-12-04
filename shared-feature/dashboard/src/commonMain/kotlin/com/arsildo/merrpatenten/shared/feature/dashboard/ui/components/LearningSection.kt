package com.arsildo.merrpatenten.shared.feature.dashboard.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.arsildo.merrpatenten.shared.core.designsystem.DPSHTRR_HELP
import com.arsildo.merrpatenten.shared.core.designsystem.components.ExamTypeCard
import com.arsildo.merrpatenten.shared.core.designsystem.components.HelpfulMaterialCard
import com.arsildo.merrpatenten.shared.core.designsystem.components.SectionHeader
import com.arsildo.merrpatenten.shared.core.designsystem.icons.BookBookmark
import com.arsildo.merrpatenten.shared.core.designsystem.icons.BookOpen
import com.arsildo.merrpatenten.shared.core.designsystem.icons.Star
import com.arsildo.merrpatenten.shared.core.designsystem.icons.Timer
import com.arsildo.merrpatenten.shared.feature.dashboard.DashboardUiState
import merrpatenten.shared_core.design_system.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LearningSection(
    modifier: Modifier = Modifier,
    uiState: DashboardUiState,
    onStatisticsClick: () -> Unit,
    onMistakesClick: () -> Unit,
    onBookmarksClick: () -> Unit,
    onCatalogClick: () -> Unit,
    onStartBlitzExamClick: (category: String) -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SectionHeader(title = stringResource(Res.string.dashboard_section_learning))

        ReadinessCard(
            readinessScore = uiState.readinessScore,
            onClick = onStatisticsClick,
        )

        ExamTypeCard(
            title = stringResource(Res.string.blitz_exam_title),
            description = stringResource(Res.string.blitz_exam_desc),
            icon = Timer,
            onClick = { onStartBlitzExamClick("B") },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    .copy(alpha = 0.35f)
                    .compositeOver(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        )

        val mistakeDesc = if (uiState.mistakesCount > 0) {
            if (uiState.mistakesCount == 1) {
                stringResource(Res.string.mistakes_badge_count_singular)
            } else {
                stringResource(Res.string.mistakes_badge_count, uiState.mistakesCount)
            } + " • " + stringResource(Res.string.mistakes_dashboard_desc)
        } else {
            stringResource(Res.string.mistakes_dashboard_desc)
        }

        ExamTypeCard(
            title = stringResource(Res.string.mistakes_dashboard_title),
            description = mistakeDesc,
            icon = BookBookmark,
            onClick = onMistakesClick,
            colors = CardDefaults.cardColors(
                containerColor = if (uiState.mistakesCount > 0) {
                    MaterialTheme.colorScheme.errorContainer
                        .copy(alpha = 0.45f)
                        .compositeOver(MaterialTheme.colorScheme.surfaceContainerHigh)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        )

        val bookmarkDesc = if (uiState.bookmarksCount > 0) {
            if (uiState.bookmarksCount == 1) {
                stringResource(Res.string.bookmarks_badge_count_singular)
            } else {
                stringResource(Res.string.bookmarks_badge_count, uiState.bookmarksCount)
            } + " • " + stringResource(Res.string.bookmarks_dashboard_desc)
        } else {
            stringResource(Res.string.bookmarks_dashboard_desc)
        }

        ExamTypeCard(
            title = stringResource(Res.string.bookmarks_dashboard_title),
            description = bookmarkDesc,
            icon = Star,
            onClick = onBookmarksClick,
            colors = CardDefaults.cardColors(
                containerColor = if (uiState.bookmarksCount > 0) {
                    MaterialTheme.colorScheme.primaryContainer
                        .copy(alpha = 0.45f)
                        .compositeOver(MaterialTheme.colorScheme.surfaceContainerHigh)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        )

        ExamTypeCard(
            title = stringResource(Res.string.catalog_dashboard_title),
            description =
                stringResource(Res.string.catalog_category_warning) + " | " + stringResource(Res.string.catalog_category_prohibitory) +
                    " | " +
                    stringResource(Res.string.catalog_category_intersections),
            icon = BookOpen,
            onClick = onCatalogClick,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        )

        HelpfulMaterialCard(
            onClick = {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                uriHandler.openUri(DPSHTRR_HELP)
            },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        )
    }
}
