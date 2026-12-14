package com.example.minequest.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.minequest.R
import com.example.minequest.model.AliasError
import com.example.minequest.model.GridSizeOption

@Composable
fun TacticalControlsSection(
    aliasInput: String,
    aliasError: AliasError?,
    gridSize: GridSizeOption,
    mines: Int,
    minMines: Int,
    maxMines: Int,
    mineSliderSteps: Int,
    minesText: String,
    maxMinesText: String,
    radarHintsEnabled: Boolean,
    flagModeEnabled: Boolean,
    flagsPlacedText: String,
    enabled: Boolean,
    onAliasChanged: (String) -> Unit,
    onGridSizeSelected: (GridSizeOption) -> Unit,
    onMineDensityChanged: (Float) -> Unit,
    onRadarHintsChanged: (Boolean) -> Unit,
    onFlagModeChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val aliasErrorText = when (aliasError) {
        AliasError.REQUIRED -> stringResource(R.string.alias_error_required)
        AliasError.TOO_SHORT -> stringResource(R.string.alias_error_too_short)
        AliasError.TOO_LONG -> stringResource(R.string.alias_error_too_long)
        AliasError.INVALID_CHARACTERS -> stringResource(R.string.alias_error_invalid)
        null -> null
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.controls_title),
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = aliasInput,
                onValueChange = onAliasChanged,
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                singleLine = true,
                isError = aliasError != null,
                label = { Text(text = stringResource(R.string.alias_label)) },
                placeholder = { Text(text = stringResource(R.string.alias_placeholder)) },
                supportingText = if (aliasErrorText != null) {
                    { Text(text = aliasErrorText) }
                } else {
                    null
                }
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.grid_size_label),
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GridSizeOption.entries.forEach { option ->
                        FilterChip(
                            selected = option == gridSize,
                            onClick = { onGridSizeSelected(option) },
                            enabled = enabled,
                            label = {
                                Text(
                                    text = stringResource(
                                        R.string.grid_size_chip,
                                        option.size,
                                        option.size
                                    )
                                )
                            }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.mine_density_label),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(
                            R.string.mine_density_value,
                            minesText,
                            maxMinesText
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = mines.toFloat(),
                    onValueChange = onMineDensityChanged,
                    valueRange = minMines.toFloat()..maxMines.toFloat(),
                    steps = mineSliderSteps,
                    enabled = enabled
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            )

            TacticalSwitchRow(
                title = stringResource(R.string.radar_hints_label),
                description = stringResource(R.string.radar_hints_description),
                checked = radarHintsEnabled,
                enabled = enabled,
                onCheckedChange = onRadarHintsChanged
            )

            if (!radarHintsEnabled) {
                Text(
                    text = stringResource(R.string.blind_mode_active),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
            }

            TacticalSwitchRow(
                title = stringResource(R.string.flag_mode_label),
                description = stringResource(R.string.flag_mode_description),
                checked = flagModeEnabled,
                enabled = enabled,
                onCheckedChange = onFlagModeChanged
            )

            Text(
                text = stringResource(R.string.flags_placed_label, flagsPlacedText),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TacticalSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}
