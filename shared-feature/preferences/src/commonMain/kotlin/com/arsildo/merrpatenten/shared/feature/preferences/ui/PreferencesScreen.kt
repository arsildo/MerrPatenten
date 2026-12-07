package com.arsildo.merrpatenten.shared.feature.preferences.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arsildo.merrpatenten.shared.core.designsystem.*
import com.arsildo.merrpatenten.shared.core.designsystem.adaptive.rememberStartToolbarClearance
import com.arsildo.merrpatenten.shared.core.designsystem.adaptive.rememberWindowAdaptiveInfo
import com.arsildo.merrpatenten.shared.core.designsystem.adaptive.startPadding
import com.arsildo.merrpatenten.shared.core.designsystem.components.PreferenceCard
import com.arsildo.merrpatenten.shared.core.designsystem.components.SectionHeader
import com.arsildo.merrpatenten.shared.core.designsystem.components.TextSizePreferenceCard
import com.arsildo.merrpatenten.shared.core.designsystem.icons.*
import com.arsildo.merrpatenten.shared.feature.preferences.PreferencesUiState
import com.arsildo.merrpatenten.shared.feature.preferences.PreferencesViewModel
import merrpatenten.shared_core.design_system.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun PreferencesRoute(viewModel: PreferencesViewModel = koinViewModel(), onLanguageClick: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PreferencesScreen(
        uiState = uiState,
        onLanguageClick = onLanguageClick,
        onImmersiveModeChange = viewModel::setImmersiveMode,
        onSaveStatsChange = viewModel::setSaveStats,
        onFollowSystemChange = viewModel::setFollowSystem,
        onColorSchemeChange = viewModel::setColorScheme,
        onDynamicColorSchemeChange = viewModel::setDynamicColorScheme,
        onQuestionTextSizeChange = viewModel::setQuestionTextSize,
    )
}

@Composable
internal fun PreferencesScreen(
    modifier: Modifier = Modifier,
    uiState: PreferencesUiState,
    onLanguageClick: () -> Unit,
    onImmersiveModeChange: (enabled: Boolean) -> Unit,
    onSaveStatsChange: (enabled: Boolean) -> Unit,
    onFollowSystemChange: (enabled: Boolean) -> Unit,
    onColorSchemeChange: (isDark: Boolean) -> Unit,
    onDynamicColorSchemeChange: (enabled: Boolean) -> Unit,
    onQuestionTextSizeChange: (textSize: QuestionTextSize) -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val uriHandler = LocalUriHandler.current
    val adaptiveInfo = rememberWindowAdaptiveInfo()
    val isDualPane = adaptiveInfo.isDualPane
    val floatingToolbarClearance = if (adaptiveInfo.isCompact) 88.dp else 0.dp
    val startToolbarClearance = rememberStartToolbarClearance(adaptiveInfo.isCompact)

    val windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)

    Scaffold(
            topBar = {
                TopAppBar(
                    windowInsets = windowInsets,
                    title = {
                        Text(text = stringResource(Res.string.preferences))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                    ),
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        uriHandler.openUri(GITHUB_URL)
                    },
                    text = {
                        Text(
                            text = stringResource(Res.string.github),
                            fontWeight = FontWeight.SemiBold,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Github,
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
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = windowInsets,
            modifier = modifier.startPadding { startToolbarClearance.value },
        ) { contentPadding ->
            when (isDualPane) {
                true -> {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(contentPadding)
                            .consumeWindowInsets(contentPadding)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 32.dp)
                            .padding(top = 16.dp, bottom = 32.dp)
                            .navigationBarsPadding(),
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(32.dp),
                        ) {
                            BehaviorSection(
                                uiState = uiState,
                                onImmersiveModeChange = onImmersiveModeChange,
                                onSaveStatsChange = onSaveStatsChange,
                            )

                            if (!isWeb) {
                                LocalizationSection(
                                    onLanguageClick = onLanguageClick,
                                )
                            }
                        }

                        AppearanceSection(
                            uiState = uiState,
                            onFollowSystemChange = onFollowSystemChange,
                            onColorSchemeChange = onColorSchemeChange,
                            onDynamicColorSchemeChange = onDynamicColorSchemeChange,
                            onQuestionTextSizeChange = onQuestionTextSizeChange,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                false -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(contentPadding)
                            .consumeWindowInsets(contentPadding)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(32.dp),
                    ) {
                        BehaviorSection(
                            uiState = uiState,
                            onImmersiveModeChange = onImmersiveModeChange,
                            onSaveStatsChange = onSaveStatsChange,
                        )

                        AppearanceSection(
                            uiState = uiState,
                            onFollowSystemChange = onFollowSystemChange,
                            onColorSchemeChange = onColorSchemeChange,
                            onDynamicColorSchemeChange = onDynamicColorSchemeChange,
                            onQuestionTextSizeChange = onQuestionTextSizeChange,
                        )

                        if (!isWeb) {
                            LocalizationSection(
                                onLanguageClick = onLanguageClick,
                            )
                        }

                        Spacer(
                            modifier = Modifier
                                .height(200.dp)
                                .navigationBarsPadding(),
                        )
                    }
                }
            }
        }
}

@Composable
private fun BehaviorSection(
    uiState: PreferencesUiState,
    onImmersiveModeChange: (enabled: Boolean) -> Unit,
    onSaveStatsChange: (enabled: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SectionHeader(title = stringResource(Res.string.pref_section_behavior))

        Column(
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            PreferenceCard(
                title = stringResource(Res.string.preferences_navigation_buttons),
                subtitle = stringResource(Res.string.preferences_navigation_buttons_desc),
                checked = uiState.immersiveMode,
                index = 0,
                count = 2,
                leadingIcon = {
                    Icon(
                        imageVector = if (uiState.immersiveMode) Pointer else PointerOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                onCheckedChange = onImmersiveModeChange,
            )
            PreferenceCard(
                title = stringResource(Res.string.preferences_store_stats),
                subtitle = stringResource(Res.string.preferences_store_stats_desc),
                checked = uiState.saveStats,
                index = 1,
                count = 2,
                leadingIcon = {
                    Icon(
                        imageVector = if (uiState.saveStats) Cloud else CloudExclamationPoint,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                onCheckedChange = onSaveStatsChange,
            )
        }
    }
}

@Composable
private fun AppearanceSection(
    uiState: PreferencesUiState,
    onFollowSystemChange: (enabled: Boolean) -> Unit,
    onColorSchemeChange: (isDark: Boolean) -> Unit,
    onDynamicColorSchemeChange: (enabled: Boolean) -> Unit,
    onQuestionTextSizeChange: (textSize: QuestionTextSize) -> Unit,
    modifier: Modifier = Modifier,
) {
    val appearanceCount = (if (supportsDynamicColor) 3 else 2) + 1

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SectionHeader(title = stringResource(Res.string.pref_section_appearance))

        Column(
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            PreferenceCard(
                title = stringResource(Res.string.preferences_follow_system_theme),
                subtitle = stringResource(Res.string.preferences_follow_system_theme_desc),
                checked = uiState.followSystemColors,
                index = 0,
                count = appearanceCount,
                leadingIcon = {
                    Icon(
                        imageVector = SunMoon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                onCheckedChange = onFollowSystemChange,
            )
            PreferenceCard(
                title = stringResource(Res.string.preferences_dark_mode),
                subtitle = stringResource(Res.string.preferences_dark_mode_desc),
                checked = uiState.colorScheme,
                enabled = !uiState.followSystemColors,
                index = 1,
                count = appearanceCount,
                leadingIcon = {
                    Icon(
                        imageVector = if (uiState.colorScheme) Moon else Sun,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                onCheckedChange = onColorSchemeChange,
            )
            if (supportsDynamicColor) {
                PreferenceCard(
                    title = stringResource(Res.string.preferences_material_you),
                    subtitle = stringResource(Res.string.preferences_material_you_desc),
                    checked = uiState.dynamicColorScheme,
                    index = 2,
                    count = appearanceCount,
                    leadingIcon = {
                        Icon(
                            imageVector = Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    onCheckedChange = onDynamicColorSchemeChange,
                )
            }
            TextSizePreferenceCard(
                selectedSize = uiState.questionTextSize,
                onSizeSelected = onQuestionTextSizeChange,
                index = if (supportsDynamicColor) 3 else 2,
                count = appearanceCount,
            )
        }
    }
}

@Composable
private fun LocalizationSection(onLanguageClick: () -> Unit, modifier: Modifier = Modifier) {
    val hapticFeedback = LocalHapticFeedback.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SectionHeader(title = stringResource(Res.string.pref_section_localization))

        SegmentedListItem(
            selected = false,
            onClick = {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onLanguageClick()
            },
            colors = ListItemDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                selectedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
            leadingContent = {
                Icon(
                    imageVector = Globe,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            },
            content = {
                Text(text = stringResource(Res.string.change_language))
            },
        )
    }
}

@PreviewScreenSizes
@Composable
private fun PreferencesScreenPreview() {
    MerrPatentenTheme {
        PreferencesScreen(
            uiState = PreferencesUiState(),
            onLanguageClick = {},
            onImmersiveModeChange = {},
            onSaveStatsChange = {},
            onFollowSystemChange = {},
            onColorSchemeChange = {},
            onDynamicColorSchemeChange = {},
            onQuestionTextSizeChange = {},
        )
    }
}

@PreviewScreenSizes
@Composable
private fun PreferencesScreenDarkPreview() {
    MerrPatentenTheme(darkTheme = true) {
        PreferencesScreen(
            uiState = PreferencesUiState(followSystemColors = false, colorScheme = true),
            onLanguageClick = {},
            onImmersiveModeChange = {},
            onSaveStatsChange = {},
            onFollowSystemChange = {},
            onColorSchemeChange = {},
            onDynamicColorSchemeChange = {},
            onQuestionTextSizeChange = {},
        )
    }
}
