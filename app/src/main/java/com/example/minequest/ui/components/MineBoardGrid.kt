package com.example.minequest.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.minequest.R
import com.example.minequest.model.CellUiModel
import com.example.minequest.model.CellVisualState
import com.example.minequest.ui.theme.MineQuestTheme

@Composable
fun MineBoardGrid(
    cells: List<CellUiModel>,
    gridSize: Int,
    flagModeEnabled: Boolean,
    flagsPlacedText: String,
    minesText: String,
    canVerifyFlags: Boolean,
    enabled: Boolean,
    onCellTap: (Int, Int) -> Unit,
    onVerifyFlags: () -> Unit,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.board_title),
                    style = MaterialTheme.typography.titleLarge
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (flagModeEnabled) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (flagModeEnabled) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    }
                ) {
                    Text(
                        text = stringResource(
                            if (flagModeEnabled) {
                                R.string.board_mode_flag
                            } else {
                                R.string.board_mode_reveal
                            }
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = stringResource(R.string.board_guide),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlagVerificationRow(
                flagsPlacedText = flagsPlacedText,
                minesText = minesText,
                canVerifyFlags = canVerifyFlags,
                enabled = enabled,
                onVerifyFlags = onVerifyFlags
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MineQuestTheme.colors.boardFrame,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                cells.chunked(gridSize.coerceAtLeast(1)).forEach { rowCells ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        rowCells.forEach { cell ->
                            MineCell(
                                cell = cell,
                                gridSize = gridSize,
                                enabled = enabled,
                                onClick = { onCellTap(cell.row, cell.column) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlagVerificationRow(
    flagsPlacedText: String,
    minesText: String,
    canVerifyFlags: Boolean,
    enabled: Boolean,
    onVerifyFlags: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(
                R.string.flags_placed_label,
                flagsPlacedText,
                minesText
            ),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Button(
            onClick = onVerifyFlags,
            enabled = enabled && canVerifyFlags
        ) {
            Text(text = stringResource(R.string.action_verify_flags))
        }
    }
}

@Composable
private fun MineCell(
    cell: CellUiModel,
    gridSize: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mineQuestColors = MineQuestTheme.colors
    val numberColor = mineQuestColors.numberColors
        .getOrNull(cell.adjacentMines - 1)
        ?: MaterialTheme.colorScheme.onSurface

    val containerColor: Color
    val contentColor: Color
    when (cell.visualState) {
        CellVisualState.HIDDEN -> {
            containerColor = mineQuestColors.cellHidden
            contentColor = mineQuestColors.cellHiddenContent
        }

        CellVisualState.FLAGGED -> {
            containerColor = mineQuestColors.cellFlagContainer
            contentColor = mineQuestColors.cellFlagContent
        }

        CellVisualState.REVEALED_EMPTY -> {
            containerColor = mineQuestColors.cellRevealed
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        }

        CellVisualState.REVEALED_NUMBER -> {
            containerColor = mineQuestColors.cellRevealed
            contentColor = numberColor
        }

        CellVisualState.MINE -> {
            containerColor = mineQuestColors.cellMineContainer
            contentColor = mineQuestColors.cellMineContent
        }

        CellVisualState.DETONATED_MINE -> {
            containerColor = mineQuestColors.cellDetonatedContainer
            contentColor = mineQuestColors.cellDetonatedContent
        }
    }

    val borderColor = when (cell.visualState) {
        CellVisualState.HIDDEN -> mineQuestColors.cellBorder.copy(alpha = 0.35f)
        CellVisualState.FLAGGED -> mineQuestColors.cellFlagContent.copy(alpha = 0.35f)
        CellVisualState.REVEALED_EMPTY,
        CellVisualState.REVEALED_NUMBER -> mineQuestColors.cellBorder
        CellVisualState.MINE -> mineQuestColors.cellMineContent.copy(alpha = 0.5f)
        CellVisualState.DETONATED_MINE ->
            mineQuestColors.cellDetonatedContent.copy(alpha = 0.6f)
    }

    val symbol = when (cell.visualState) {
        CellVisualState.FLAGGED -> stringResource(R.string.cell_flag_symbol)
        CellVisualState.MINE,
        CellVisualState.DETONATED_MINE -> stringResource(R.string.cell_mine_symbol)

        CellVisualState.REVEALED_NUMBER -> cell.displayText
        CellVisualState.HIDDEN,
        CellVisualState.REVEALED_EMPTY -> ""
    }

    val description = when (cell.visualState) {
        CellVisualState.HIDDEN -> stringResource(
            R.string.cell_hidden_description,
            cell.row + 1,
            cell.column + 1
        )

        CellVisualState.FLAGGED -> stringResource(
            R.string.cell_flagged_description,
            cell.row + 1,
            cell.column + 1
        )

        CellVisualState.REVEALED_EMPTY -> stringResource(
            R.string.cell_empty_description,
            cell.row + 1,
            cell.column + 1
        )

        CellVisualState.REVEALED_NUMBER -> stringResource(
            R.string.cell_number_description,
            cell.row + 1,
            cell.column + 1,
            cell.displayText
        )

        CellVisualState.MINE -> stringResource(
            R.string.cell_mine_description,
            cell.row + 1,
            cell.column + 1
        )

        CellVisualState.DETONATED_MINE -> stringResource(
            R.string.cell_detonated_description,
            cell.row + 1,
            cell.column + 1
        )
    }

    val cellFontSize = when (gridSize) {
        5 -> 18.sp
        6 -> 16.sp
        else -> 14.sp
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = description }
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = contentColor,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = cellFontSize
            ),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
