package com.arsildo.merrpatenten.shared.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arsildo.merrpatenten.shared.core.designsystem.MerrPatentenTheme
import merrpatenten.shared_core.design_system.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlayStoreCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    colors: CardColors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ),
) {
    Card(
        colors = colors,
        shape = MaterialTheme.shapes.extraLarge,
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(Res.string.play_store_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.contentColor,
                )
                Text(
                    text = stringResource(Res.string.play_store_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.contentColor.copy(alpha = 0.75f),
                )
            }

            Image(
                painter = painterResource(Res.drawable.google_play_badge),
                contentDescription = stringResource(Res.string.play_store_badge_content_desc),
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(48.dp),
            )
        }
    }
}

@Preview
@Composable
private fun PlayStoreCardPreview() {
    MerrPatentenTheme {
        PlayStoreCard(
            onClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PlayStoreCardDarkPreview() {
    MerrPatentenTheme(darkTheme = true) {
        PlayStoreCard(
            onClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
