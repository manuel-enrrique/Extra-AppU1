package com.example.minequest.model

/**
 * Snapshot inmutable de la pantalla completa de MineQuest.
 *
 * El ViewModel es el único productor de este estado. Los campos que terminan en "Text"
 * ya contienen valores numéricos formateados por locale o etiquetas de celda, así que la UI
 * nunca realiza cálculos del juego ni formateo manual de cadenas.
 */
data class MineQuestUiState(
    val playerAlias: String = "",
    val aliasInput: String = "",
    val aliasError: AliasError? = AliasError.REQUIRED,
    val aliasIsValid: Boolean = false,

    val gridSize: GridSizeOption = GridSizeOption.FIVE,
    val mines: Int = DEFAULT_MINES,
    val minMines: Int = MIN_MINES,
    val maxMines: Int = DEFAULT_MAX_MINES,
    val minesText: String = DEFAULT_MINES.toString(),
    val maxMinesText: String = DEFAULT_MAX_MINES.toString(),
    val mineSliderSteps: Int = DEFAULT_MAX_MINES - MIN_MINES - 1,

    val radarHintsEnabled: Boolean = true,
    val flagModeEnabled: Boolean = false,
    val flagsPlacedText: String = "0",

    val level: Int = 1,
    val levelText: String = "1",
    val roundNumberText: String = "1",
    val levelGoal: Int = 0,
    val levelGoalText: String = "0",
    val levelScore: Int = 0,
    val levelScoreText: String = "0",
    val sessionScore: Int = 0,
    val roundBag: Int = 0,
    val roundBagText: String = "0",
    val currentScoreText: String = "0",
    val roundMultiplier: Double = 1.0,
    val roundMultiplierText: String = "1.00",
    val progress: Float = 0f,
    val progressText: String = "0%",
    val sessionRecord: Int = 0,
    val sessionRecordText: String = "0",
    val detonationRiskText: String = "0.0%",
    val riskLevel: RiskLevel = RiskLevel.LOW,

    val phase: GamePhase = GamePhase.PLAYING,
    val board: List<CellUiModel> = emptyList(),
    val history: List<RoundHistoryItem> = emptyList(),
    val canSecure: Boolean = false,
    val canVerifyFlags: Boolean = false,
    val hasRevealedSafeCell: Boolean = false,
    val lastOutcome: RoundOutcome? = null,
    val lastOutcomePointsText: String = "",
    val lastOutcomeMultiplierText: String = "",
    val roundNumber: Int = 1,
    val historySequence: Int = 0
) {
    companion object {
        const val DEFAULT_MINES = 5
        const val MIN_MINES = 2
        const val DEFAULT_MAX_MINES = 12

        const val MIN_ALIAS_LENGTH = 3
        const val MAX_ALIAS_LENGTH = 16
        const val MAX_HISTORY_ITEMS = 30

        const val BASE_LEVEL_GOAL = 300
        const val LEVEL_GOAL_STEP = 350
        const val BASE_POINTS_PER_CELL = 10
        const val BLIND_MODE_BONUS = 1.5
        const val FLAG_VERIFY_BONUS_FACTOR = 1.5
        const val MAX_ROUND_MULTIPLIER = 50.0

        const val RISK_MODERATE_THRESHOLD = 20f
        const val RISK_HIGH_THRESHOLD = 40f
    }
}

enum class GamePhase {
    PLAYING,
    GAME_OVER
}

enum class AliasError {
    REQUIRED,
    TOO_SHORT,
    TOO_LONG,
    INVALID_CHARACTERS
}
