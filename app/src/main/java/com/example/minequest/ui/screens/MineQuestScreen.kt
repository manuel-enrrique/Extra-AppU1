package com.example.minequest.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.minequest.R
import com.example.minequest.model.GamePhase
import com.example.minequest.model.MineQuestEvent
import com.example.minequest.model.MineQuestUiState
import com.example.minequest.ui.components.LevelGoalCard
import com.example.minequest.ui.components.MineBoardGrid
import com.example.minequest.ui.components.RoundHistoryCard
import com.example.minequest.ui.components.TacticalControlsSection
import com.example.minequest.viewmodel.MineQuestViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MineQuestScreen(
    viewModel: MineQuestViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MineQuestContent(
        uiState = uiState,
        onEvent = viewModel::onEvent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MineQuestContent(
    uiState: MineQuestUiState,
    onEvent: (MineQuestEvent) -> Unit
) {
    val playing = uiState.phase == GamePhase.PLAYING

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = stringResource(
                                R.string.top_bar_level_record,
                                uiState.levelText,
                                uiState.sessionRecordText
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { onEvent(MineQuestEvent.RestartGameClicked) }
                    ) {
                        Text(text = stringResource(R.string.action_restart))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 8.dp,
                end = 16.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                LevelGoalCard(
                    levelText = uiState.levelText,
                    roundNumberText = uiState.roundNumberText,
                    playerAlias = uiState.playerAlias,
                    goalText = uiState.levelGoalText,
                    levelScoreText = uiState.levelScoreText,
                    roundBagText = uiState.roundBagText,
                    currentScoreText = uiState.currentScoreText,
                    multiplierText = uiState.roundMultiplierText,
                    riskText = uiState.detonationRiskText,
                    riskLevel = uiState.riskLevel,
                    progress = uiState.progress,
                    progressText = uiState.progressText,
                    phase = uiState.phase,
                    outcome = uiState.lastOutcome,
                    lastOutcomePointsText = uiState.lastOutcomePointsText,
                    lastOutcomeMultiplierText = uiState.lastOutcomeMultiplierText,
                    sessionRecordText = uiState.sessionRecordText,
                    canSecure = uiState.canSecure,
                    hasRevealedSafeCell = uiState.hasRevealedSafeCell,
                    aliasIsValid = uiState.aliasIsValid,
                    onSecure = { onEvent(MineQuestEvent.SecurePointsClicked) },
                    onRestart = { onEvent(MineQuestEvent.RestartGameClicked) }
                )
            }

            item {
                MineBoardGrid(
                    cells = uiState.board,
                    gridSize = uiState.gridSize.size,
                    flagModeEnabled = uiState.flagModeEnabled,
                    flagsPlacedText = uiState.flagsPlacedText,
                    minesText = uiState.minesText,
                    canVerifyFlags = uiState.canVerifyFlags,
                    enabled = playing,
                    onCellTap = { row, column ->
                        onEvent(MineQuestEvent.CellTapped(row, column))
                    },
                    onVerifyFlags = {
                        onEvent(MineQuestEvent.VerifyFlagsClicked)
                    }
                )
            }

            item {
                TacticalControlsSection(
                    aliasInput = uiState.aliasInput,
                    aliasError = uiState.aliasError,
                    gridSize = uiState.gridSize,
                    mines = uiState.mines,
                    minMines = uiState.minMines,
                    maxMines = uiState.maxMines,
                    mineSliderSteps = uiState.mineSliderSteps,
                    minesText = uiState.minesText,
                    maxMinesText = uiState.maxMinesText,
                    radarHintsEnabled = uiState.radarHintsEnabled,
                    flagModeEnabled = uiState.flagModeEnabled,
                    enabled = playing,
                    onAliasChanged = { onEvent(MineQuestEvent.AliasChanged(it)) },
                    onGridSizeSelected = {
                        onEvent(MineQuestEvent.GridSizeSelected(it))
                    },
                    onMineDensityChanged = {
                        onEvent(MineQuestEvent.MineDensityChanged(it))
                    },
                    onRadarHintsChanged = {
                        onEvent(MineQuestEvent.RadarHintsToggled(it))
                    },
                    onFlagModeChanged = {
                        onEvent(MineQuestEvent.FlagModeToggled(it))
                    }
                )
            }

            item {
                RoundHistoryCard(items = uiState.history)
            }
        }
    }
}
