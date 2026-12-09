package com.arsildo.merrpatenten.shared.feature.exam.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arsildo.merrpatenten.shared.core.designsystem.MerrPatentenTheme
import com.arsildo.merrpatenten.shared.core.designsystem.QUESTIONS_IN_EXAM
import com.arsildo.merrpatenten.shared.core.designsystem.adaptive.DevicePosture
import com.arsildo.merrpatenten.shared.core.designsystem.adaptive.LocalFoldPosture
import com.arsildo.merrpatenten.shared.core.designsystem.adaptive.rememberWindowAdaptiveInfo
import com.arsildo.merrpatenten.shared.core.designsystem.components.EndExamButton
import com.arsildo.merrpatenten.shared.core.designsystem.components.ExitExamButton
import com.arsildo.merrpatenten.shared.core.designsystem.components.RestartExamButton
import com.arsildo.merrpatenten.shared.core.designsystem.icons.CheckCheck
import com.arsildo.merrpatenten.shared.core.designsystem.icons.LogOut
import com.arsildo.merrpatenten.shared.core.designsystem.icons.RotateCcw
import com.arsildo.merrpatenten.shared.core.designsystem.semanticColors
import com.arsildo.merrpatenten.shared.core.model.Question
import com.arsildo.merrpatenten.shared.feature.exam.ExamUiState
import com.arsildo.merrpatenten.shared.feature.exam.ExamViewModel
import com.arsildo.merrpatenten.shared.feature.exam.navigation.ExamType
import com.arsildo.merrpatenten.shared.feature.exam.ui.components.ExamDualPaneContent
import com.arsildo.merrpatenten.shared.feature.exam.ui.components.ExamLegend
import com.arsildo.merrpatenten.shared.feature.exam.ui.components.ExamPager
import com.arsildo.merrpatenten.shared.feature.exam.ui.components.ExamTabletopContent
import com.arsildo.merrpatenten.shared.feature.exam.ui.components.PagerNavigation
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun ExamRoute(
    category: String,
    type: ExamType,
    viewModel: ExamViewModel = koinViewModel(parameters = { parametersOf(category, type) }),
    onImageDetailsClick: (index: Int) -> Unit,
    onOpenMapClick: () -> Unit,
    onOpenExitExamClick: () -> Unit,
    onExitExamClick: () -> Unit,
    onRestartExamClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val timerState = viewModel.timer.collectAsStateWithLifecycle()
    val targetPage by viewModel.targetPage.collectAsStateWithLifecycle()

    ExamScreen(
        uiState = uiState,
        timerProvider = { timerState.value },
        targetPage = targetPage,
        onPageNavigated = viewModel::onPageNavigated,
        onImageDetailsClick = onImageDetailsClick,
        onOpenMapClick = onOpenMapClick,
        onOpenExitExamClick = onOpenExitExamClick,
        onExitExamClick = onExitExamClick,
        onRestartExamClick = onRestartExamClick,
        onCheckTrueAtPage = viewModel::checkTrueAtPosition,
        onCheckFalseAtPage = viewModel::checkFalseAtPosition,
        onToggleBookmark = viewModel::toggleBookmark,
        onCompleteExamClick = viewModel::completeExam,
    )

    val adaptiveInfo = rememberWindowAdaptiveInfo()
    val currentIsCompact by rememberUpdatedState(adaptiveInfo.isCompact)
    val currentOnOpenMapClick by rememberUpdatedState(onOpenMapClick)

    if (uiState.isCompleted) {
        SideEffect(uiState.isCompleted) {
            if (currentIsCompact) {
                currentOnOpenMapClick()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ExamScreen(
    modifier: Modifier = Modifier,
    uiState: ExamUiState,
    timerProvider: () -> String = { "" },
    targetPage: Int? = null,
    onPageNavigated: () -> Unit = {},
    onImageDetailsClick: (index: Int) -> Unit,
    onOpenMapClick: () -> Unit,
    onOpenExitExamClick: () -> Unit,
    onExitExamClick: () -> Unit,
    onRestartExamClick: () -> Unit,
    onCheckTrueAtPage: (page: Int) -> Unit,
    onCheckFalseAtPage: (page: Int) -> Unit,
    onToggleBookmark: (questionId: Int) -> Unit = {},
    onCompleteExamClick: () -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val adaptiveInfo = rememberWindowAdaptiveInfo()
    val questionCount = uiState.questionCount
    val pagerState = rememberPagerState(pageCount = { questionCount })
    var endExamVisible by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    val completedCount = remember(uiState.responseList) {
        uiState.responseList.count { it.isNotBlank() }
    }
    val progress = (completedCount.toFloat() / questionCount.toFloat()).coerceIn(0f, 1f)
    val animatedProgress = animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "ExamCompletionProgress",
    )

    val onImageClickWithHaptic: (Int) -> Unit = remember(onImageDetailsClick, hapticFeedback) {
        { id ->
            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onImageDetailsClick(id)
        }
    }
    val onToggleBookmarkWithHaptic: (Int) -> Unit = remember(onToggleBookmark, hapticFeedback) {
        { id ->
            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onToggleBookmark(id)
        }
    }
    val onCheckFalseWithHaptic: (Int) -> Unit = remember(onCheckFalseAtPage, hapticFeedback) {
        { page ->
            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
            onCheckFalseAtPage(page)
        }
    }
    val onCheckTrueWithHaptic: (Int) -> Unit = remember(onCheckTrueAtPage, hapticFeedback) {
        { page ->
            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
            onCheckTrueAtPage(page)
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    LaunchedEffect(targetPage) {
        targetPage?.let { page ->
            pagerState.animateScrollToPage(page)
            onPageNavigated()
        }
    }

    Scaffold(
        modifier = modifier
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.S, Key.One, Key.NumPad1 -> {
                        if (!uiState.isCompleted && pagerState.currentPage < uiState.questions.size) {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCheckTrueAtPage(pagerState.currentPage)
                            true
                        } else {
                            false
                        }
                    }

                    Key.G, Key.Two, Key.NumPad2 -> {
                        if (!uiState.isCompleted && pagerState.currentPage < uiState.questions.size) {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCheckFalseAtPage(pagerState.currentPage)
                            true
                        } else {
                            false
                        }
                    }

                    Key.DirectionLeft, Key.A, Key.PageUp -> {
                        if (pagerState.canScrollBackward) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(page = pagerState.currentPage - 1)
                            }
                            true
                        } else {
                            false
                        }
                    }

                    Key.DirectionRight, Key.D, Key.PageDown -> {
                        if (pagerState.canScrollForward) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(page = pagerState.currentPage + 1)
                            }
                            true
                        } else {
                            false
                        }
                    }

                    Key.Spacebar, Key.M -> {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenMapClick()
                        true
                    }

                    Key.Z -> {
                        val currentQuestion = uiState.questions.getOrNull(pagerState.currentPage)
                        if (currentQuestion != null && currentQuestion.image > 0) {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onImageDetailsClick(currentQuestion.image)
                            true
                        } else {
                            false
                        }
                    }

                    Key.Enter, Key.NumPadEnter -> {
                        if (!uiState.isCompleted) {
                            val completedCount = uiState.responseList.count { it.isNotBlank() }
                            if (completedCount != questionCount) {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                                onOpenExitExamClick()
                            } else {
                                onCompleteExamClick()
                            }
                            true
                        } else if (endExamVisible) {
                            onRestartExamClick()
                            true
                        } else {
                            false
                        }
                    }

                    Key.Escape, Key.Back -> {
                        if (endExamVisible) {
                            endExamVisible = false
                            true
                        } else {
                            false
                        }
                    }

                    else -> false
                }
            },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
        contentColor = MaterialTheme.colorScheme.primary,
        bottomBar = {
            if (adaptiveInfo.isCompact && !adaptiveInfo.isTabletop) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                        .padding(16.dp)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (!uiState.immersiveMode) {
                        PagerNavigation(
                            onPreviousPageClick = {
                                if (pagerState.canScrollBackward) {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(page = pagerState.currentPage - 1)
                                    }
                                }
                            },
                            onNextPageClick = {
                                if (pagerState.canScrollForward) {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(page = pagerState.currentPage + 1)
                                    }
                                }
                            },
                        )
                    }

                    if (endExamVisible) {
                        AnimatedContent(uiState.isCompleted) { isExamCompleted ->
                            if (isExamCompleted) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    RestartExamButton(
                                        icon = RotateCcw,
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = onRestartExamClick,
                                    )
                                    ExitExamButton(
                                        icon = LogOut,
                                        onClick = onExitExamClick,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            } else {
                                EndExamButton(
                                    icon = CheckCheck,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        if (completedCount != questionCount) {
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                                            onOpenExitExamClick()
                                        } else {
                                            onCompleteExamClick()
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .consumeWindowInsets(contentPadding),
            contentAlignment = Alignment.Center,
        ) {
            when {
                uiState.questions.isEmpty() -> {
                    val isInspectionMode = LocalInspectionMode.current
                    var showLoadingIndicator by remember { mutableStateOf(isInspectionMode) }
                    LaunchedEffect(Unit) {
                        if (!isInspectionMode) {
                            delay(150.milliseconds)
                            showLoadingIndicator = true
                        }
                    }
                    if (showLoadingIndicator) {
                        LoadingIndicator(
                            modifier = Modifier
                                .fillMaxSize()
                                .wrapContentSize(),
                        )
                    }
                }

                adaptiveInfo.isTabletop -> {
                    ExamTabletopContent(
                        uiState = uiState,
                        timerProvider = timerProvider,
                        pagerState = pagerState,
                        progressProvider = { animatedProgress.value },
                        endExamVisible = endExamVisible,
                        onShowEndExamClick = { endExamVisible = !endExamVisible },
                        onOpenMapClick = onOpenMapClick,
                        onImageDetailsClick = onImageClickWithHaptic,
                        onToggleBookmark = onToggleBookmarkWithHaptic,
                        onCheckFalseAtPage = onCheckFalseWithHaptic,
                        onCheckTrueAtPage = onCheckTrueWithHaptic,
                        onCompleteExamClick = {
                            if (completedCount != questionCount) {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                                onOpenExitExamClick()
                            } else {
                                onCompleteExamClick()
                            }
                        },
                        onRestartExamClick = onRestartExamClick,
                        onExitExamClick = onExitExamClick,
                        onPreviousPageClick = {
                            if (pagerState.canScrollBackward) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(page = pagerState.currentPage - 1)
                                }
                            }
                        },
                        onNextPageClick = {
                            if (pagerState.canScrollForward) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(page = pagerState.currentPage + 1)
                                }
                            }
                        },
                    )
                }

                adaptiveInfo.isDualPane -> {
                    ExamDualPaneContent(
                        uiState = uiState,
                        timerProvider = timerProvider,
                        pagerState = pagerState,
                        progressProvider = { animatedProgress.value },
                        endExamVisible = endExamVisible,
                        onShowEndExamClick = { endExamVisible = !endExamVisible },
                        onOpenMapClick = onOpenMapClick,
                        onImageDetailsClick = onImageClickWithHaptic,
                        onToggleBookmark = onToggleBookmarkWithHaptic,
                        onCheckFalseAtPage = onCheckFalseWithHaptic,
                        onCheckTrueAtPage = onCheckTrueWithHaptic,
                        onCompleteExamClick = {
                            if (completedCount != questionCount) {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                                onOpenExitExamClick()
                            } else {
                                onCompleteExamClick()
                            }
                        },
                        onRestartExamClick = onRestartExamClick,
                        onExitExamClick = onExitExamClick,
                        onPageSelected = { page ->
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(page)
                            }
                        },
                        onPreviousPageClick = {
                            if (pagerState.canScrollBackward) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(page = pagerState.currentPage - 1)
                                }
                            }
                        },
                        onNextPageClick = {
                            if (pagerState.canScrollForward) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(page = pagerState.currentPage + 1)
                                }
                            }
                        },
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            ExamLegend(
                                pagerState = pagerState,
                                timer = timerProvider,
                                endExamVisible = endExamVisible,
                                onMapClick = onOpenMapClick,
                                onShowEndExamClick = { endExamVisible = !endExamVisible },
                            )

                            LinearProgressIndicator(
                                progress = { animatedProgress.value },
                                color = MaterialTheme.semanticColors.successContainer,
                                drawStopIndicator = {},
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                            )
                        }

                        ExamPager(
                            questions = uiState.questions,
                            pagerState = pagerState,
                            falseCheckedPages = uiState.falseCheckedPositions,
                            trueCheckedPages = uiState.trueCheckedPositions,
                            onImageClick = onImageClickWithHaptic,
                            onCheckFalseAtPage = onCheckFalseWithHaptic,
                            onCheckTrueAtPage = onCheckTrueWithHaptic,
                            isCompleted = uiState.isCompleted,
                            responses = uiState.mistakePositions,
                            questionTextSize = uiState.questionTextSize,
                            bookmarkedQuestionIds = uiState.bookmarkedQuestionIds,
                            onToggleBookmark = onToggleBookmarkWithHaptic,
                        )

                        LaunchedEffect(pagerState) {
                            snapshotFlow { pagerState.settledPage }.collect { settledPage ->
                                endExamVisible = settledPage == pagerState.pageCount - 1
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ExamScreenPreview() {
    MerrPatentenTheme {
        ExamScreen(
            uiState = ExamUiState(
                questions = listOf(
                    Question(
                        id = 1,
                        question = "Sinjali i paraqitur në figurë tregon një kthesë të rrezikshme majtas.",
                        image = 1,
                        answer = "Saktë",
                    ),
                ),
                trueCheckedPositions = List(QUESTIONS_IN_EXAM) { false },
                falseCheckedPositions = List(QUESTIONS_IN_EXAM) { false },
                responseList = List(QUESTIONS_IN_EXAM) { "" },
                mistakePositions = List(QUESTIONS_IN_EXAM) { 1 },
            ),
            timerProvider = { "39:42" },
            onImageDetailsClick = {},
            onOpenMapClick = {},
            onOpenExitExamClick = {},
            onExitExamClick = {},
            onRestartExamClick = {},
            onCheckTrueAtPage = {},
            onCheckFalseAtPage = {},
            onCompleteExamClick = {},
        )
    }
}

@Preview
@Composable
private fun ExamScreenLoadingPreview() {
    MerrPatentenTheme {
        ExamScreen(
            uiState = ExamUiState(questions = emptyList()),
            onImageDetailsClick = {},
            onOpenMapClick = {},
            onOpenExitExamClick = {},
            onExitExamClick = {},
            onRestartExamClick = {},
            onCheckTrueAtPage = {},
            onCheckFalseAtPage = {},
            onCompleteExamClick = {},
        )
    }
}

@Preview
@Composable
private fun ExamScreenDarkPreview() {
    MerrPatentenTheme(darkTheme = true) {
        ExamScreen(
            uiState = ExamUiState(
                questions = listOf(
                    Question(
                        id = 1,
                        question = "Sinjali i paraqitur në figurë tregon një kthesë të rrezikshme majtas.",
                        image = 1,
                        answer = "Saktë",
                    ),
                ),
                trueCheckedPositions = List(QUESTIONS_IN_EXAM) { false },
                falseCheckedPositions = List(QUESTIONS_IN_EXAM) { false },
                responseList = List(QUESTIONS_IN_EXAM) { "" },
                mistakePositions = List(QUESTIONS_IN_EXAM) { 1 },
            ),
            timerProvider = { "39:42" },
            onImageDetailsClick = {},
            onOpenMapClick = {},
            onOpenExitExamClick = {},
            onExitExamClick = {},
            onRestartExamClick = {},
            onCheckTrueAtPage = {},
            onCheckFalseAtPage = {},
            onCompleteExamClick = {},
        )
    }
}

@Preview
@Composable
private fun ExamScreenCompletedPreview() {
    MerrPatentenTheme {
        ExamScreen(
            uiState = ExamUiState(
                questions = listOf(
                    Question(
                        id = 1,
                        question = "Sinjali i paraqitur në figurë tregon një kthesë të rrezikshme majtas.",
                        image = 1,
                        answer = "Saktë",
                    ),
                ),
                trueCheckedPositions = List(QUESTIONS_IN_EXAM) { true },
                falseCheckedPositions = List(QUESTIONS_IN_EXAM) { false },
                responseList = List(QUESTIONS_IN_EXAM) { "Saktë" },
                mistakePositions = List(QUESTIONS_IN_EXAM) { 0 },
                isCompleted = true,
            ),
            timerProvider = { "24:10" },
            onImageDetailsClick = {},
            onOpenMapClick = {},
            onOpenExitExamClick = {},
            onExitExamClick = {},
            onRestartExamClick = {},
            onCheckTrueAtPage = {},
            onCheckFalseAtPage = {},
            onCompleteExamClick = {},
        )
    }
}

@Preview
@Composable
private fun ExamScreenTabletopPreview() {
    CompositionLocalProvider(LocalFoldPosture provides DevicePosture.TABLETOP) {
        MerrPatentenTheme {
            ExamScreen(
                uiState = ExamUiState(
                    questions = listOf(
                        Question(
                            id = 1,
                            question = "Sinjali i paraqitur në figurë tregon një kthesë të rrezikshme majtas.",
                            image = 1,
                            answer = "Saktë",
                        ),
                    ),
                    trueCheckedPositions = List(QUESTIONS_IN_EXAM) { false },
                    falseCheckedPositions = List(QUESTIONS_IN_EXAM) { false },
                    responseList = List(QUESTIONS_IN_EXAM) { "" },
                    mistakePositions = List(QUESTIONS_IN_EXAM) { 1 },
                ),
                timerProvider = { "39:42" },
                onImageDetailsClick = {},
                onOpenMapClick = {},
                onOpenExitExamClick = {},
                onExitExamClick = {},
                onRestartExamClick = {},
                onCheckTrueAtPage = {},
                onCheckFalseAtPage = {},
                onCompleteExamClick = {},
            )
        }
    }
}

@Preview
@Composable
private fun ExamScreenBookPreview() {
    CompositionLocalProvider(LocalFoldPosture provides DevicePosture.BOOK) {
        MerrPatentenTheme {
            ExamScreen(
                uiState = ExamUiState(
                    questions = listOf(
                        Question(
                            id = 1,
                            question = "Sinjali i paraqitur në figurë tregon një kthesë të rrezikshme majtas.",
                            image = 1,
                            answer = "Saktë",
                        ),
                    ),
                    trueCheckedPositions = List(QUESTIONS_IN_EXAM) { false },
                    falseCheckedPositions = List(QUESTIONS_IN_EXAM) { false },
                    responseList = List(QUESTIONS_IN_EXAM) { "" },
                    mistakePositions = List(QUESTIONS_IN_EXAM) { 1 },
                ),
                timerProvider = { "39:42" },
                onImageDetailsClick = {},
                onOpenMapClick = {},
                onOpenExitExamClick = {},
                onExitExamClick = {},
                onRestartExamClick = {},
                onCheckTrueAtPage = {},
                onCheckFalseAtPage = {},
                onCompleteExamClick = {},
            )
        }
    }
}
