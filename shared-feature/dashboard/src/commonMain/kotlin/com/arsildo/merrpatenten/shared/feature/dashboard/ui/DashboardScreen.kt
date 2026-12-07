package com.arsildo.merrpatenten.shared.feature.dashboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arsildo.merrpatenten.shared.core.data.ReadinessLevel
import com.arsildo.merrpatenten.shared.core.data.ReadinessScore
import com.arsildo.merrpatenten.shared.core.designsystem.MerrPatentenTheme
import com.arsildo.merrpatenten.shared.core.designsystem.adaptive.rememberStartToolbarClearance
import com.arsildo.merrpatenten.shared.core.designsystem.adaptive.rememberWindowAdaptiveInfo
import com.arsildo.merrpatenten.shared.core.designsystem.adaptive.startPadding
import com.arsildo.merrpatenten.shared.core.designsystem.icons.Info
import com.arsildo.merrpatenten.shared.feature.dashboard.DashboardUiState
import com.arsildo.merrpatenten.shared.feature.dashboard.DashboardViewModel
import com.arsildo.merrpatenten.shared.feature.dashboard.ui.components.ExamSection
import com.arsildo.merrpatenten.shared.feature.dashboard.ui.components.LearningSection
import merrpatenten.shared_core.design_system.generated.resources.Res
import merrpatenten.shared_core.design_system.generated.resources.app_name
import merrpatenten.shared_core.design_system.generated.resources.app_tagline
import merrpatenten.shared_core.design_system.generated.resources.info
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun DashboardRoute(
    viewModel: DashboardViewModel = koinViewModel(),
    onStartExamClick: (category: String) -> Unit,
    onStartBlitzExamClick: (category: String) -> Unit,
    onPreferencesClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    onCatalogClick: () -> Unit,
    onMistakesClick: () -> Unit,
    onBookmarksClick: () -> Unit = {},
    onDisclaimerClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DashboardScreen(
        uiState = uiState,
        onStartExamClick = onStartExamClick,
        onStartBlitzExamClick = onStartBlitzExamClick,
        onPreferencesClick = onPreferencesClick,
        onStatisticsClick = onStatisticsClick,
        onCatalogClick = onCatalogClick,
        onMistakesClick = onMistakesClick,
        onBookmarksClick = onBookmarksClick,
        onDisclaimerClick = onDisclaimerClick,
    )
}

@Composable
internal fun DashboardScreen(
    modifier: Modifier = Modifier,
    uiState: DashboardUiState,
    onMistakesClick: () -> Unit,
    onBookmarksClick: () -> Unit = {},
    onStartExamClick: (category: String) -> Unit,
    onStartBlitzExamClick: (category: String) -> Unit,
    onPreferencesClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    onCatalogClick: () -> Unit,
    onDisclaimerClick: () -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val adaptiveInfo = rememberWindowAdaptiveInfo()
    val isMultiColumn = adaptiveInfo.isDualPane
    val floatingToolbarClearance = if (adaptiveInfo.isCompact) 88.dp else 0.dp
    val startToolbarClearance = rememberStartToolbarClearance(adaptiveInfo.isCompact)

    val windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
    val backgroundColor = MaterialTheme.colorScheme.background
    val topBarGradient = remember(backgroundColor) {
        Brush.verticalGradient(
            0.00f to backgroundColor,
            0.25f to backgroundColor.copy(alpha = 0.96f),
            0.50f to backgroundColor.copy(alpha = 0.82f),
            0.70f to backgroundColor.copy(alpha = 0.56f),
            0.85f to backgroundColor.copy(alpha = 0.25f),
            0.95f to backgroundColor.copy(alpha = 0.06f),
            1.00f to Color.Transparent,
        )
    }

    Scaffold(
        modifier = modifier.startPadding { startToolbarClearance.value },
        topBar = {
            CenterAlignedTopAppBar(
                windowInsets = windowInsets,
                modifier = Modifier.background(brush = topBarGradient),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                ),
                title = {
                    Column {
                        Text(
                            text = stringResource(Res.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = stringResource(Res.string.app_tagline),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
                contentPadding = PaddingValues(top = 16.dp),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDisclaimerClick()
                },
                text = {
                    Text(
                        text = stringResource(Res.string.info),
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                icon = {
                    Icon(
                        imageVector = Info,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                    )
                },
                elevation = FloatingActionButtonDefaults.loweredElevation(),
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = floatingToolbarClearance),
            )
        },
        contentWindowInsets = windowInsets,
    ) { contentPadding ->
        if (isMultiColumn) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(contentPadding)
                    .consumeWindowInsets(contentPadding)
                    .padding(horizontal = 32.dp)
                    .padding(top = 16.dp, bottom = 32.dp)
                    .navigationBarsPadding(),
                horizontalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                ExamSection(
                    onStartExamClick = onStartExamClick,
                    modifier = Modifier.weight(1f),
                )
                LearningSection(
                    uiState = uiState,
                    onStatisticsClick = onStatisticsClick,
                    onMistakesClick = onMistakesClick,
                    onBookmarksClick = onBookmarksClick,
                    onCatalogClick = onCatalogClick,
                    onStartBlitzExamClick = onStartBlitzExamClick,
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(contentPadding)
                    .consumeWindowInsets(contentPadding)
                    .padding(horizontal = 16.dp)
                    .padding(top = 32.dp, bottom = 128.dp + floatingToolbarClearance)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ExamSection(onStartExamClick = onStartExamClick)
                LearningSection(
                    uiState = uiState,
                    onStatisticsClick = onStatisticsClick,
                    onMistakesClick = onMistakesClick,
                    onBookmarksClick = onBookmarksClick,
                    onCatalogClick = onCatalogClick,
                    onStartBlitzExamClick = onStartBlitzExamClick,
                )
            }
        }
    }
}

@PreviewScreenSizes
@PreviewLightDark
@Composable
private fun DashboardScreenPreview() = MerrPatentenTheme {
    DashboardScreen(
        uiState = DashboardUiState(
            readinessScore = ReadinessScore(
                percentage = 85,
                level = ReadinessLevel.READY,
                completedExams = 8,
                passedExams = 7,
                passRate = 88,
                averageErrors = 2.1,
            ),
            mistakesCount = 5,
        ),
        onStartExamClick = {},
        onStartBlitzExamClick = {},
        onPreferencesClick = {},
        onStatisticsClick = {},
        onCatalogClick = {},
        onMistakesClick = {},
        onDisclaimerClick = {},
    )
}
