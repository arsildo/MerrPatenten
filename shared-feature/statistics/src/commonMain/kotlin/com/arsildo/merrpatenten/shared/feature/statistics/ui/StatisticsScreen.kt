package com.arsildo.merrpatenten.shared.feature.statistics.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arsildo.merrpatenten.shared.core.data.ReadinessLevel
import com.arsildo.merrpatenten.shared.core.data.ReadinessScore
import com.arsildo.merrpatenten.shared.core.designsystem.ERRORS_ALLOWED
import com.arsildo.merrpatenten.shared.core.designsystem.MerrPatentenTheme
import com.arsildo.merrpatenten.shared.core.designsystem.adaptive.rememberStartToolbarClearance
import com.arsildo.merrpatenten.shared.core.designsystem.adaptive.rememberWindowAdaptiveInfo
import com.arsildo.merrpatenten.shared.core.designsystem.adaptive.startPadding
import com.arsildo.merrpatenten.shared.core.designsystem.components.EmptyStateTone
import com.arsildo.merrpatenten.shared.core.designsystem.components.ExpressiveEmptyState
import com.arsildo.merrpatenten.shared.core.designsystem.components.SectionHeader
import com.arsildo.merrpatenten.shared.core.designsystem.icons.*
import com.arsildo.merrpatenten.shared.core.designsystem.semanticColors
import com.arsildo.merrpatenten.shared.core.model.ExamResult
import com.arsildo.merrpatenten.shared.feature.statistics.StatisticsUiState
import com.arsildo.merrpatenten.shared.feature.statistics.StatisticsViewModel
import com.arsildo.merrpatenten.shared.feature.statistics.ui.components.PerformanceGraph
import com.arsildo.merrpatenten.shared.feature.statistics.ui.components.StatSummaryCard
import com.arsildo.merrpatenten.shared.feature.statistics.ui.components.resultList
import kotlin.math.roundToInt
import merrpatenten.shared_core.design_system.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun StatisticsRoute(
    viewModel: StatisticsViewModel = koinViewModel(),
    onChangePreferenceClick: () -> Unit,
    onDeleteResultsClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    StatisticsScreen(
        uiState = uiState,
        onChangePreferenceClick = onChangePreferenceClick,
        onDeleteResultsClick = onDeleteResultsClick,
    )
}

@Composable
internal fun StatisticsScreen(
    modifier: Modifier = Modifier,
    uiState: StatisticsUiState,
    onChangePreferenceClick: () -> Unit,
    onDeleteResultsClick: () -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val adaptiveInfo = rememberWindowAdaptiveInfo()
    val floatingToolbarClearance = if (adaptiveInfo.isCompact) 88.dp else 0.dp
    val startToolbarClearance = rememberStartToolbarClearance(adaptiveInfo.isCompact)

    val windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)

    Scaffold(
        modifier = modifier.startPadding { startToolbarClearance.value },
        topBar = {
            CenterAlignedTopAppBar(
                windowInsets = windowInsets,
                title = { Text(text = stringResource(Res.string.statistics)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = uiState.saveResults && uiState.results.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                ExtendedFloatingActionButton(
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                        onDeleteResultsClick()
                    },
                    text = {
                        Text(
                            text = stringResource(Res.string.results_delete_confirm),
                            fontWeight = FontWeight.SemiBold,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Trash,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                        )
                    },
                    elevation = FloatingActionButtonDefaults.loweredElevation(),
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = floatingToolbarClearance),
                )
            }
        },
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = windowInsets,
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .padding(contentPadding)
                .consumeWindowInsets(contentPadding)
                .fillMaxSize(),
        ) {
            when {
                uiState.isLoading -> Unit

                !uiState.saveResults -> ExpressiveEmptyState(
                    icon = CloudExclamationPoint,
                    title = stringResource(Res.string.results_storing_disabled),
                    tone = EmptyStateTone.Notice,
                    modifier = Modifier.fillMaxSize(),
                    action = {
                        Button(
                            onClick = {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onChangePreferenceClick()
                            },
                            shapes = ButtonDefaults.shapes(),
                            contentPadding = PaddingValues(horizontal = 32.dp, vertical = 16.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.results_change),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    },
                )

                else -> {
                    val results = remember(uiState.results) {
                        uiState.results.sortedByDescending { it.id }
                    }
                    if (results.isNotEmpty()) {
                        val [passRate, avgErrors] = remember(results) {
                            val passedCount = results.count { it.errors <= ERRORS_ALLOWED }
                            val rate = ((passedCount.toDouble() / results.size) * 100).roundToInt()
                            val totalErrors = results.sumOf { it.errors }
                            val avg = ((totalErrors.toDouble() / results.size) * 10).roundToInt() / 10.0
                            rate to avg
                        }

                        val readiness = uiState.readinessScore
                        val (first, second, third, fourth) = when (readiness.level) {
                            ReadinessLevel.READY -> Quadruple(
                                MaterialTheme.semanticColors.successContainer,
                                MaterialTheme.semanticColors.onSuccessContainer,
                                stringResource(Res.string.readiness_status_ready),
                                BadgeCheck,
                            )

                            ReadinessLevel.IN_PROGRESS -> Quadruple(
                                MaterialTheme.colorScheme.tertiaryContainer,
                                MaterialTheme.colorScheme.onTertiaryContainer,
                                stringResource(Res.string.readiness_status_in_progress),
                                TrendingUp,
                            )

                            ReadinessLevel.NEEDS_PRACTICE -> Quadruple(
                                MaterialTheme.colorScheme.errorContainer,
                                MaterialTheme.colorScheme.onErrorContainer,
                                stringResource(Res.string.readiness_status_needs_practice),
                                TriangleExclamationPoint,
                            )

                            ReadinessLevel.NOT_ENOUGH_DATA -> Quadruple(
                                MaterialTheme.colorScheme.surfaceContainerHighest,
                                MaterialTheme.colorScheme.onSurfaceVariant,
                                stringResource(Res.string.readiness_status_not_enough_data),
                                GraphStar,
                            )
                        }

                        val errorSingular = stringResource(Res.string.error_singular)
                        val errorsPlural = stringResource(Res.string.errors_plural)
                        val passedLabel = stringResource(Res.string.performance_passed)
                        val failedLabel = stringResource(Res.string.performance_failed)
                        val minutesAbbreviation = stringResource(Res.string.minutes_abbreviation)

                        if (adaptiveInfo.isDualPane) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 32.dp),
                                horizontalArrangement = Arrangement.spacedBy(32.dp),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    AnalyticsOverview(
                                        readiness = readiness,
                                        readinessColor = first,
                                        onReadinessColor = second,
                                        readinessText = third,
                                        readinessIcon = fourth,
                                        results = results,
                                        avgErrors = avgErrors,
                                        passRate = passRate,
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    SectionHeader(
                                        title = stringResource(Res.string.exam_history),
                                        modifier = Modifier.padding(bottom = 4.dp),
                                    )
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                                    ) {
                                        resultList(
                                            results = results,
                                            errorSingular = errorSingular,
                                            errorsPlural = errorsPlural,
                                            passedLabel = passedLabel,
                                            failedLabel = failedLabel,
                                            minutesAbbreviation = minutesAbbreviation,
                                        )
                                        item(
                                            key = "bottom_spacer",
                                            contentType = "spacer",
                                        ) {
                                            Spacer(modifier = Modifier.height(32.dp))
                                        }
                                    }
                                }
                            }
                        } else {
                            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                            LazyColumn(
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    top = 0.dp,
                                    end = 16.dp,
                                    bottom = 104.dp + floatingToolbarClearance + navBarBottom,
                                ),
                                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                item(
                                    key = "analytics_overview",
                                    contentType = "analytics_overview",
                                ) {
                                    AnalyticsOverview(
                                        readiness = readiness,
                                        readinessColor = first,
                                        onReadinessColor = second,
                                        readinessText = third,
                                        readinessIcon = fourth,
                                        results = results,
                                        avgErrors = avgErrors,
                                        passRate = passRate,
                                    )
                                }

                                item(
                                    key = "exam_history_header",
                                    contentType = "section_header",
                                ) {
                                    SectionHeader(
                                        title = stringResource(Res.string.exam_history),
                                        modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
                                    )
                                }

                                resultList(
                                    results = results,
                                    errorSingular = errorSingular,
                                    errorsPlural = errorsPlural,
                                    passedLabel = passedLabel,
                                    failedLabel = failedLabel,
                                    minutesAbbreviation = minutesAbbreviation,
                                )
                            }
                        }
                    } else {
                        ExpressiveEmptyState(
                            icon = GraphStar,
                            title = stringResource(Res.string.results_empty),
                            tone = EmptyStateTone.Default,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsOverview(
    modifier: Modifier = Modifier,
    readiness: ReadinessScore,
    readinessColor: androidx.compose.ui.graphics.Color,
    onReadinessColor: androidx.compose.ui.graphics.Color,
    readinessText: String,
    readinessIcon: androidx.compose.ui.graphics.vector.ImageVector,
    results: List<ExamResult>,
    avgErrors: Double,
    passRate: Int,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Readiness Banner
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(
                    imageVector = readinessIcon,
                    contentDescription = null,
                    tint = onReadinessColor,
                    modifier = Modifier
                        .size(46.dp)
                        .background(readinessColor, CircleShape)
                        .wrapContentSize(Alignment.Center)
                        .size(24.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(Res.string.readiness_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${readiness.percentage}%",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (readiness.level == ReadinessLevel.READY) {
                                MaterialTheme.semanticColors.success
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                        )
                    }
                    Text(
                        text = readinessText,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = onReadinessColor,
                    )
                }
            }
        }

        // Summary Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatSummaryCard(
                title = stringResource(Res.string.stat_exams),
                value = "${results.size}",
                icon = CircleQuestionMark,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f),
            )
            StatSummaryCard(
                title = stringResource(Res.string.stat_average),
                value = "$avgErrors",
                icon = if (avgErrors <= ERRORS_ALLOWED) CircleCheck else CircleX,
                containerColor = if (avgErrors <= ERRORS_ALLOWED) {
                    MaterialTheme.semanticColors.successContainer
                } else {
                    MaterialTheme.colorScheme.errorContainer
                },
                contentColor = if (avgErrors <= ERRORS_ALLOWED) {
                    MaterialTheme.semanticColors.onSuccessContainer
                } else {
                    MaterialTheme.colorScheme.onErrorContainer
                },
                modifier = Modifier.weight(1f),
            )
            StatSummaryCard(
                title = stringResource(Res.string.stat_pass_rate),
                value = "$passRate%",
                icon = Trophy,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f),
            )
        }

        // Performance Graph
        PerformanceGraph(
            results = results,
            modifier = Modifier.padding(top = 4.dp),
        )
        Spacer(modifier = Modifier.height(64.dp))
    }
}

@Preview
@Composable
private fun StatisticsScreenWithDataPreview() {
    MerrPatentenTheme {
        StatisticsScreen(
            uiState = StatisticsUiState(
                results = listOf(
                    ExamResult(id = 1, errors = 2, time = "34:20"),
                    ExamResult(id = 2, errors = 5, time = "28:10"),
                    ExamResult(id = 3, errors = 0, time = "31:45"),
                ),
                saveResults = true,
                readinessScore = ReadinessScore(
                    percentage = 78,
                    level = ReadinessLevel.IN_PROGRESS,
                    completedExams = 3,
                    passedExams = 2,
                    passRate = 67,
                    averageErrors = 2.3,
                ),
            ),
            onChangePreferenceClick = {},
            onDeleteResultsClick = {},
        )
    }
}

@Preview
@Composable
private fun StatisticsScreenEmptyPreview() {
    MerrPatentenTheme {
        StatisticsScreen(
            uiState = StatisticsUiState(results = emptyList(), saveResults = true),
            onChangePreferenceClick = {},
            onDeleteResultsClick = {},
        )
    }
}

@Preview
@Composable
private fun StatisticsScreenDisabledPreview() {
    MerrPatentenTheme {
        StatisticsScreen(
            uiState = StatisticsUiState(results = emptyList(), saveResults = false),
            onChangePreferenceClick = {},
            onDeleteResultsClick = {},
        )
    }
}

@Preview
@Composable
private fun StatisticsScreenDarkPreview() {
    MerrPatentenTheme(darkTheme = true) {
        StatisticsScreen(
            uiState = StatisticsUiState(
                results = listOf(
                    ExamResult(id = 1, errors = 1, time = "34:20"),
                    ExamResult(id = 2, errors = 0, time = "28:10"),
                ),
                saveResults = true,
                readinessScore = ReadinessScore(
                    percentage = 92,
                    level = ReadinessLevel.READY,
                    completedExams = 2,
                    passedExams = 2,
                    passRate = 100,
                    averageErrors = 0.5,
                ),
            ),
            onChangePreferenceClick = {},
            onDeleteResultsClick = {},
        )
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
