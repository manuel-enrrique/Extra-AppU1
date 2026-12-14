package com.example.minequest.model

/**
 * Every user interaction enters the ViewModel through this sealed contract.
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
