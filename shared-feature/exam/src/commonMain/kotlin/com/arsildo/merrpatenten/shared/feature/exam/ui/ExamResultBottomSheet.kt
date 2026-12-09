package com.arsildo.merrpatenten.shared.feature.exam.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arsildo.merrpatenten.shared.core.designsystem.MerrPatentenTheme
import com.arsildo.merrpatenten.shared.core.designsystem.QUESTIONS_IN_EXAM
import com.arsildo.merrpatenten.shared.core.designsystem.components.ExitExamButton
import com.arsildo.merrpatenten.shared.core.designsystem.components.RestartExamButton
import com.arsildo.merrpatenten.shared.core.designsystem.icons.ArrowDown
import com.arsildo.merrpatenten.shared.core.designsystem.icons.CircleCheck
import com.arsildo.merrpatenten.shared.core.designsystem.icons.CircleX
import com.arsildo.merrpatenten.shared.core.designsystem.icons.LogOut
import com.arsildo.merrpatenten.shared.core.designsystem.icons.RotateCcw
import com.arsildo.merrpatenten.shared.core.designsystem.semanticColors
import com.arsildo.merrpatenten.shared.feature.exam.ExamUiState
import com.arsildo.merrpatenten.shared.feature.exam.ExamViewModel
import com.arsildo.merrpatenten.shared.feature.exam.navigation.ExamType
import com.arsildo.merrpatenten.shared.feature.exam.ui.components.QuestionResultGridItem
import com.arsildo.merrpatenten.shared.feature.exam.ui.components.ResultStatusIndicator
import merrpatenten.shared_core.design_system.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun ExamResultBottomSheetRoute(
    modifier: Modifier = Modifier,
    category: String,
    type: ExamType,
    viewModel: ExamViewModel = koinViewModel(parameters = { parametersOf(category, type) }),
    onQuestionClick: (page: Int) -> Unit,
    onExitExamClick: () -> Unit,
    onRestartExamClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ExamResultBottomSheet(
        modifier = modifier,
        uiState = uiState,
        onQuestionClick = { page ->
            viewModel.navigateToPage(page)
            onQuestionClick(page)
        },
        onExitExamClick = onExitExamClick,
        onRestartExamClick = onRestartExamClick,
        onDismiss = onDismiss,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ExamResultBottomSheet(
    modifier: Modifier = Modifier,
    uiState: ExamUiState,
    onQuestionClick: (page: Int) -> Unit,
    onExitExamClick: () -> Unit,
    onRestartExamClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val colorScheme = MaterialTheme.colorScheme
    val semanticColors = MaterialTheme.semanticColors
    val hasPassed = uiState.isPassed
    val heroContent = if (hasPassed) semanticColors.onSuccessContainer else colorScheme.onErrorContainer
    val heroIcon = if (hasPassed) CircleCheck else CircleX
    val heroIconColor = if (hasPassed) semanticColors.success else colorScheme.error
    val trueLabel = stringResource(Res.string.true_checkbox)
    val falseLabel = stringResource(Res.string.false_checkbox)
    val questionNumberTemplate = stringResource(Res.string.question_number_format)
    val questionStatusTemplate = stringResource(Res.string.question_status_format)
    val answeredShape = MaterialShapes.Cookie6Sided.toShape()
    val unansweredShape = MaterialShapes.Slanted.toShape()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.Escape, Key.Back, Key.Spacebar, Key.M -> {
                        onDismiss()
                        true
                    }

                    else -> false
                }
            },
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 56.dp),
            contentPadding = PaddingValues(16.dp) + WindowInsets.navigationBars.asPaddingValues(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (uiState.isCompleted) {
                item(
                    key = "result_header",
                    span = { GridItemSpan(maxLineSpan) },
                    contentType = "result_header",
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = heroIcon,
                                contentDescription = null,
                                tint = heroIconColor,
                                modifier = Modifier.size(32.dp),
                            )
                            Column {
                                val errorLabel = stringResource(
                                    if (uiState.errors ==
                                        1
                                    ) {
                                        Res.string.error_singular
                                    } else {
                                        Res.string.errors_plural
                                    },
                                )
                                Text(
                                    text = "${uiState.errors} $errorLabel",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = heroIconColor,
                                )
                                Text(
                                    text = stringResource(if (hasPassed) Res.string.passed else Res.string.failed),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                val failedSubtitle = if (uiState.examType == ExamType.BLITZ) {
                                    Res.string.exam_failed_subtitle_blitz
                                } else {
                                    Res.string.exam_failed_subtitle
                                }
                                Text(
                                    text = stringResource(
                                        if (hasPassed) Res.string.exam_passed_subtitle else failedSubtitle,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = heroContent.copy(alpha = 0.8f),
                                )
                            }
                        }
                    }
                }
            }
            items(
                count = uiState.questionCount,
                key = { page -> page },
                contentType = { "question_cell" },
            ) { page ->
                val hasResponse = page < uiState.responseList.size && uiState.responseList[page].isNotEmpty()
                val isCorrect = page < uiState.mistakePositions.size && uiState.mistakePositions[page] == 0

                val container = if (uiState.isCompleted) {
                    if (isCorrect) semanticColors.successContainer else colorScheme.errorContainer
                } else if (hasResponse) {
                    colorScheme.primaryContainer
                } else {
                    colorScheme.surfaceContainerHigh
                }

                val content = if (uiState.isCompleted) {
                    if (isCorrect) semanticColors.onSuccessContainer else colorScheme.onErrorContainer
                } else if (hasResponse) {
                    colorScheme.onPrimaryContainer
                } else {
                    colorScheme.onSurfaceVariant
                }

                val statusText = if (isCorrect) trueLabel else falseLabel
                val questionTitle = questionNumberTemplate.replace("%1\$d", (page + 1).toString())
                val contentDescription = questionStatusTemplate
                    .replace("%1\$s", questionTitle)
                    .replace("%2\$s", statusText)

                QuestionResultGridItem(
                    title = page,
                    containerColor = container,
                    contentColor = content,
                    shape = if (hasResponse) answeredShape else unansweredShape,
                    contentDescription = contentDescription,
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        onQuestionClick(page)
                    },
                )
            }
            item(
                key = "status_legend",
                span = { GridItemSpan(maxLineSpan) },
                contentType = "status_legend",
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!uiState.isCompleted) {
                        ResultStatusIndicator(
                            title = stringResource(Res.string.completed_question),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResultStatusIndicator(
                                title = falseLabel,
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            ResultStatusIndicator(
                                title = trueLabel,
                                containerColor = MaterialTheme.semanticColors.successContainer,
                                contentColor = MaterialTheme.semanticColors.onSuccessContainer,
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.secondary,
                        ),
                    ) {
                        Icon(
                            imageVector = ArrowDown,
                            contentDescription = stringResource(Res.string.close),
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }
            if (uiState.isCompleted) {
                item(
                    key = "exam_actions",
                    span = { GridItemSpan(maxLineSpan) },
                    contentType = "exam_actions",
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        RestartExamButton(
                            icon = RotateCcw,
                            onClick = onRestartExamClick,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        ExitExamButton(
                            icon = LogOut,
                            onClick = onExitExamClick,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ExamResultBottomSheetInProgressPreview() = MerrPatentenTheme {
    Surface {
        ExamResultBottomSheet(
            uiState = ExamUiState(
                isCompleted = false,
                responseList = List(QUESTIONS_IN_EXAM) { if (it < 10) "Saktë" else "" },
                mistakePositions = List(QUESTIONS_IN_EXAM) { 1 },
            ),
            onQuestionClick = {},
            onExitExamClick = {},
            onRestartExamClick = {},
            onDismiss = {},
        )
    }
}

@Preview
@Composable
private fun ExamResultBottomSheetPassedPreview() = MerrPatentenTheme {
    Surface {
        ExamResultBottomSheet(
            uiState = ExamUiState(
                isCompleted = true,
                errors = 2,
                responseList = List(QUESTIONS_IN_EXAM) { "Saktë" },
                mistakePositions = List(QUESTIONS_IN_EXAM) { if (it < 2) 1 else 0 },
            ),
            onQuestionClick = {},
            onExitExamClick = {},
            onRestartExamClick = {},
            onDismiss = {},
        )
    }
}

@Preview
@Composable
private fun ExamResultBottomSheetFailedPreview() = MerrPatentenTheme {
    Surface {
        ExamResultBottomSheet(
            uiState = ExamUiState(
                isCompleted = true,
                errors = 8,
                responseList = List(QUESTIONS_IN_EXAM) { "Saktë" },
                mistakePositions = List(QUESTIONS_IN_EXAM) { if (it < 8) 1 else 0 },
            ),
            onQuestionClick = {},
            onExitExamClick = {},
            onRestartExamClick = {},
            onDismiss = {},
        )
    }
}

@Preview
@Composable
private fun ExamResultBottomSheetDarkPreview() = MerrPatentenTheme(darkTheme = true) {
    Surface {
        ExamResultBottomSheet(
            uiState = ExamUiState(
                isCompleted = true,
                errors = 2,
                responseList = List(QUESTIONS_IN_EXAM) { "Saktë" },
                mistakePositions = List(QUESTIONS_IN_EXAM) { if (it < 2) 1 else 0 },
            ),
            onQuestionClick = {},
            onExitExamClick = {},
            onRestartExamClick = {},
            onDismiss = {},
        )
    }
}
