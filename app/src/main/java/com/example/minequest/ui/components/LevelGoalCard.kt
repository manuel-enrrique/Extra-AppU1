package com.example.minequest.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.minequest.R
import com.example.minequest.model.GamePhase
import com.example.minequest.model.RiskLevel
import com.example.minequest.model.RoundOutcome
import com.example.minequest.ui.theme.MineQuestTheme

@Composable
fun LevelGoalCard(
    levelText: String,
    roundNumberText: String,
    playerAlias: String,
    goalText: String,
    levelScoreText: String,
    roundBagText: String,
    currentScoreText: String,
    multiplierText: String,
    riskText: String,
    riskLevel: RiskLevel,
    progress: Float,
    progressText: String,
    phase: GamePhase,
    outcome: RoundOutcome?,
    lastOutcomePointsText: String,
    lastOutcomeMultiplierText: String,
    sessionRecordText: String,
    canSecure: Boolean,
    hasRevealedSafeCell: Boolean,
    aliasIsValid: Boolean,
    onSecure: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mineQuestColors = MineQuestTheme.colors
    val gameOver = phase == GamePhase.GAME_OVER

    val containerColor: Color
    val contentColor: Color
    when {
        gameOver -> {
            containerColor = MaterialTheme.colorScheme.errorContainer
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        }

        outcome == RoundOutcome.LEVEL_UP ||
            outcome == RoundOutcome.FLAG_VERIFIED -> {
            containerColor = mineQuestColors.riskLowContainer
            contentColor = mineQuestColors.riskLowContent
        }

        riskLevel == RiskLevel.HIGH -> {
            containerColor = mineQuestColors.riskHighContainer
            contentColor = mineQuestColors.riskHighContent
        }

        riskLevel == RiskLevel.MODERATE -> {
            containerColor = mineQuestColors.riskModerateContainer
            contentColor = mineQuestColors.riskModerateContent
        }

        else -> {
            containerColor = mineQuestColors.riskLowContainer
            contentColor = mineQuestColors.riskLowContent
        }
    }

    val riskLabel = when (riskLevel) {
        RiskLevel.LOW -> stringResource(R.string.risk_level_low)
        RiskLevel.MODERATE -> stringResource(R.string.risk_level_moderate)
        RiskLevel.HIGH -> stringResource(R.string.risk_level_high)
    }

    val statusText: String? = when (phase) {
        GamePhase.GAME_OVER -> when (outcome) {
            RoundOutcome.FLAG_CHECK_FAILED ->
                stringResource(R.string.status_flag_check_failed)

            else -> stringResource(R.string.status_busted)
        }

        GamePhase.PLAYING -> when (outcome) {
            RoundOutcome.SECURED -> stringResource(R.string.status_secured)
            RoundOutcome.LEVEL_UP -> stringResource(R.string.status_level_up)
            RoundOutcome.FLAG_VERIFIED -> stringResource(R.string.status_flag_verified)
            RoundOutcome.FLAG_CHECK_FAILED ->
                stringResource(R.string.status_flag_check_failed)

            RoundOutcome.BUSTED -> stringResource(R.string.status_busted)
            null -> null
        }
    }

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            R.string.level_and_round,
                            levelText,
                            roundNumberText
                        ),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    if (playerAlias.isNotBlank()) {
                        Text(
                            text = playerAlias,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalContentColor.current.copy(alpha = 0.8f)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = LocalContentColor.current.copy(alpha = 0.14f),
                    contentColor = LocalContentColor.current
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = riskLabel,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = riskText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricBlock(
                    label = stringResource(R.string.level_goal_label),
                    value = stringResource(R.string.score_value, goalText),
                    modifier = Modifier.weight(1f)
                )
                MetricBlock(
                    label = stringResource(R.string.current_score_label),
                    value = stringResource(R.string.score_value, currentScoreText),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricBlock(
                    label = stringResource(R.string.level_score_label),
                    value = stringResource(R.string.score_value, levelScoreText),
                    modifier = Modifier.weight(1f)
                )
                MetricBlock(
                    label = stringResource(R.string.round_bag_label),
                    value = stringResource(R.string.score_value, roundBagText),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.multiplier_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = LocalContentColor.current.copy(alpha = 0.75f)
                )
                Text(
                    text = stringResource(R.string.multiplier_value, multiplierText),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.progress_label),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = progressText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = contentColor,
                    trackColor = contentColor.copy(alpha = 0.18f)
                )
            }

            statusText?.let { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (
                phase == GamePhase.PLAYING &&
                outcome != null &&
                lastOutcomePointsText.isNotEmpty()
            ) {
                Text(
                    text = stringResource(
                        R.string.outcome_detail,
                        lastOutcomePointsText,
                        lastOutcomeMultiplierText
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            when {
                gameOver -> {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.game_over_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = stringResource(R.string.game_over_description),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = stringResource(
                            R.string.game_over_record,
                            sessionRecordText
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (lastOutcomePointsText.isNotEmpty()) {
                        Text(
                            text = stringResource(
                                R.string.game_over_lost_bag,
                                lastOutcomePointsText,
                                lastOutcomeMultiplierText
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = onRestart,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = contentColor,
                            contentColor = containerColor
                        )
                    ) {
                        Text(text = stringResource(R.string.action_restart_run))
                    }
                }

                else -> {
                    Button(
                        onClick = onSecure,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = canSecure
                    ) {
                        Text(text = stringResource(R.string.action_secure_points))
                    }

                    if (!canSecure && outcome == null) {
                        val hint = when {
                            !aliasIsValid -> R.string.secure_hint_invalid_alias
                            !hasRevealedSafeCell -> R.string.secure_hint_no_cells
                            else -> R.string.secure_hint_no_bag
                        }
                        Text(
                            text = stringResource(hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalContentColor.current.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBlock(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = LocalContentColor.current.copy(alpha = 0.75f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
