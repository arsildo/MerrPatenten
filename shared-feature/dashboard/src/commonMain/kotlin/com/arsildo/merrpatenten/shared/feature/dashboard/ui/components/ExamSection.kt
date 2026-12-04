package com.arsildo.merrpatenten.shared.feature.dashboard.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.arsildo.merrpatenten.shared.core.designsystem.PLAY_STORE_URL
import com.arsildo.merrpatenten.shared.core.designsystem.components.ExamTypeCard
import com.arsildo.merrpatenten.shared.core.designsystem.components.PlayStoreCard
import com.arsildo.merrpatenten.shared.core.designsystem.components.SectionHeader
import com.arsildo.merrpatenten.shared.core.designsystem.icons.Bus
import com.arsildo.merrpatenten.shared.core.designsystem.icons.Car
import com.arsildo.merrpatenten.shared.core.designsystem.icons.Truck
import com.arsildo.merrpatenten.shared.core.designsystem.isWeb
import merrpatenten.shared_core.design_system.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ExamSection(modifier: Modifier = Modifier, onStartExamClick: (category: String) -> Unit) {
    val hapticFeedback = LocalHapticFeedback.current
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SectionHeader(title = stringResource(Res.string.dashboard_section_exams))

        ExamTypeCard(
            title = stringResource(Res.string.questionnaire_category_one),
            description = stringResource(Res.string.category_b_desc),
            icon = Car,
            onClick = { onStartExamClick("B") },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        )

        ExamTypeCard(
            title = stringResource(Res.string.questionnaire_category_two),
            description = stringResource(Res.string.category_cd_desc),
            icon = Truck,
            onClick = { onStartExamClick("C") },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
        )

        ExamTypeCard(
            title = stringResource(Res.string.questionnaire_category_three),
            description = stringResource(Res.string.category_cd_desc),
            icon = Bus,
            onClick = { onStartExamClick("D") },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            ),
        )

        if (isWeb) {
            PlayStoreCard(
                onClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    uriHandler.openUri(PLAY_STORE_URL)
                },
            )
        }
    }
}
