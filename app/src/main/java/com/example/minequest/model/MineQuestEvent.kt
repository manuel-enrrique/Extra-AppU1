package com.example.minequest.model

/**
 * Cada interacción del usuario entra al ViewModel a través de este contrato sellado.
 */
sealed interface MineQuestEvent {
    data class AliasChanged(val text: String) : MineQuestEvent
    data class GridSizeSelected(val option: GridSizeOption) : MineQuestEvent
    data class MineDensityChanged(val value: Float) : MineQuestEvent
    data class RadarHintsToggled(val enabled: Boolean) : MineQuestEvent
    data class FlagModeToggled(val enabled: Boolean) : MineQuestEvent
    data class CellTapped(val row: Int, val column: Int) : MineQuestEvent
    data object SecurePointsClicked : MineQuestEvent
    data object VerifyFlagsClicked : MineQuestEvent
    data object RestartGameClicked : MineQuestEvent
}
