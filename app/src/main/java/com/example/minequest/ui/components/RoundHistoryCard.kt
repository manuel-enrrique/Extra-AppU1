package com.example.minequest.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.minequest.R
import com.example.minequest.model.RoundHistoryItem
import com.example.minequest.model.RoundOutcome

@Composable
fun RoundHistoryCard(
    items: List<RoundHistoryItem>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.history_title),
                style = MaterialTheme.typography.titleLarge
            )

            if (items.isEmpty()) {
                Text(
                    text = stringResource(R.string.history_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                items.forEachIndexed { index, item ->
                    HistoryRow(item = item)
                    if (index != items.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(item: RoundHistoryItem) {
    val outcomeColor = when (item.outcome) {
        RoundOutcome.SECURED -> MaterialTheme.colorScheme.tertiary
        RoundOutcome.LEVEL_UP -> MaterialTheme.colorScheme.primary
        RoundOutcome.FLAG_VERIFIED -> MaterialTheme.colorScheme.tertiary
        RoundOutcome.BUSTED -> MaterialTheme.colorScheme.error
        RoundOutcome.FLAG_CHECK_FAILED -> MaterialTheme.colorScheme.error
    }
    val outcomeLabel = when (item.outcome) {
        RoundOutcome.SECURED -> stringResource(R.string.history_secured)
        RoundOutcome.LEVEL_UP -> stringResource(R.string.history_level_up)
        RoundOutcome.FLAG_VERIFIED -> stringResource(R.string.history_flag_verified)
        RoundOutcome.BUSTED -> stringResource(R.string.history_busted)
        RoundOutcome.FLAG_CHECK_FAILED ->
            stringResource(R.string.history_flag_check_failed)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(
                    R.string.history_round_level,
                    item.roundNumber,
                    item.level
                ),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = outcomeLabel,
                style = MaterialTheme.typography.labelMedium,
                color = outcomeColor
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = stringResource(R.string.history_points_value, item.pointsText),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(
                    R.string.history_multiplier_value,
                    item.multiplierText
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
