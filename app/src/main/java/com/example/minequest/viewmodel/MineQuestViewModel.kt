package com.example.minequest.viewmodel

import androidx.lifecycle.ViewModel
import com.example.minequest.model.AliasError
import com.example.minequest.model.CellUiModel
import com.example.minequest.model.CellVisualState
import com.example.minequest.model.GamePhase
import com.example.minequest.model.GridSizeOption
import com.example.minequest.model.MineQuestEvent
import com.example.minequest.model.MineQuestUiState
import com.example.minequest.model.RiskLevel
import com.example.minequest.model.RoundHistoryItem
import com.example.minequest.model.RoundOutcome
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Controla el motor completo en memoria de MineQuest: generación del tablero, colocación
 * de minas, adyacencia, flood fill, cálculo de riesgo, puntaje y metas por nivel.
 */
class MineQuestViewModel(
    private val random: Random = Random.Default
) : ViewModel() {

    private val _uiState = MutableStateFlow(MineQuestUiState())
    val uiState: StateFlow<MineQuestUiState> = _uiState.asStateFlow()

    private val numberLocale: Locale = Locale.getDefault()

    private val integerFormatter: NumberFormat =
        NumberFormat.getIntegerInstance(numberLocale)

    private val percentFormatter: NumberFormat =
        NumberFormat.getPercentInstance(numberLocale).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 0
        }

    private val decimalFormatter: NumberFormat =
        NumberFormat.getNumberInstance(numberLocale).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }

    init {
        _uiState.update { it.initializeNewRun() }
    }

    fun onEvent(event: MineQuestEvent) {
        _uiState.update { state ->
            when (event) {
                is MineQuestEvent.AliasChanged -> state.withAlias(event.text)
                is MineQuestEvent.GridSizeSelected -> state.withGridSize(event.option)
                is MineQuestEvent.MineDensityChanged -> state.withMineDensity(event.value)
                is MineQuestEvent.RadarHintsToggled -> state.withRadarHints(event.enabled)
                is MineQuestEvent.FlagModeToggled ->
                    state.copy(flagModeEnabled = event.enabled)

                is MineQuestEvent.CellTapped -> state.onCellTapped(event.row, event.column)
                MineQuestEvent.SecurePointsClicked -> state.onSecurePoints()
                MineQuestEvent.VerifyFlagsClicked -> state.onVerifyFlags()
                MineQuestEvent.RestartGameClicked -> state.initializeNewRun()
            }
        }
    }

    private fun MineQuestUiState.withAlias(text: String): MineQuestUiState {
        val trimmed = text.trim()
        val error = when {
            trimmed.isEmpty() -> AliasError.REQUIRED
            trimmed.length < MineQuestUiState.MIN_ALIAS_LENGTH -> AliasError.TOO_SHORT
            trimmed.length > MineQuestUiState.MAX_ALIAS_LENGTH -> AliasError.TOO_LONG
            trimmed.any { character ->
                !(character.isLetterOrDigit() || character == '_' || character == ' ')
            } -> AliasError.INVALID_CHARACTERS

            else -> null
        }

        return copy(
            aliasInput = text,
            playerAlias = if (error == null) trimmed else playerAlias,
            aliasError = error
        ).recalculateDerived()
    }

    private fun MineQuestUiState.withGridSize(option: GridSizeOption): MineQuestUiState {
        if (option == gridSize) return this

        val newMaxMines = maxMinesFor(option)
        val newMines = mines.coerceIn(MineQuestUiState.MIN_MINES, newMaxMines)

        return copy(
            gridSize = option,
            mines = newMines,
            maxMines = newMaxMines
        ).afterConfigurationChange()
    }

    private fun MineQuestUiState.withMineDensity(value: Float): MineQuestUiState {
        val newMines = value.roundToInt()
            .coerceIn(MineQuestUiState.MIN_MINES, maxMines)

        if (newMines == mines) return this

        return copy(mines = newMines).afterConfigurationChange()
    }

    private fun MineQuestUiState.withRadarHints(enabled: Boolean): MineQuestUiState {
        if (enabled == radarHintsEnabled) return this
        return copy(radarHintsEnabled = enabled).afterConfigurationChange()
    }

    private fun MineQuestUiState.afterConfigurationChange(): MineQuestUiState {
        if (phase == GamePhase.GAME_OVER) {
            return initializeNewRun()
        }

        // Cambiar la configuración del tablero abandona la bolsa actual, pero no cierra
        // la ronda. Las rondas solo avanzan cuando el jugador asegura puntos o pierde.
        return copy(
            roundBag = 0,
            roundMultiplier = 1.0,
            hasRevealedSafeCell = false,
            lastOutcome = null,
            lastOutcomePointsText = "",
            lastOutcomeMultiplierText = ""
        ).withNewBoard()
    }

    private fun MineQuestUiState.onCellTapped(row: Int, column: Int): MineQuestUiState {
        if (phase != GamePhase.PLAYING) return this

        val size = gridSize.size
        if (row !in 0 until size || column !in 0 until size) return this

        val index = row * size + column
        val cell = board[index]
        if (cell.isRevealed) return this

        if (flagModeEnabled) {
            if (cell.isFlagged) {
                return copy(
                    board = board.mapIndexed { boardIndex, boardCell ->
                        if (boardIndex == index) {
                            boardCell.copy(
                                isFlagged = false,
                                visualState = CellVisualState.HIDDEN
                            )
                        } else {
                            boardCell
                        }
                    },
                    lastOutcome = null,
                    lastOutcomePointsText = "",
                    lastOutcomeMultiplierText = ""
                ).recalculateDerived()
            }

            val placedFlags = board.count { it.isFlagged }
            if (placedFlags >= mines) return this

            return copy(
                board = board.mapIndexed { boardIndex, boardCell ->
                    if (boardIndex == index) {
                        boardCell.copy(
                            isFlagged = true,
                            visualState = CellVisualState.FLAGGED
                        )
                    } else {
                        boardCell
                    }
                },
                lastOutcome = null,
                lastOutcomePointsText = "",
                lastOutcomeMultiplierText = ""
            ).recalculateDerived()
        }

        if (cell.isFlagged) return this

        var workingBoard = board
        var targetCell = cell

        // El primer destape de cada tablero está garantizado como seguro: se reubica la
        // mina antes de recalcular los valores de adyacencia.
        if (!hasRevealedSafeCell && targetCell.isMine) {
            workingBoard = relocateMine(workingBoard, index, size)
            targetCell = workingBoard[index]
        }

        if (targetCell.isMine) {
            return detonate(workingBoard, index)
        }

        val unrevealedBefore = workingBoard.count { !it.isRevealed }
        val minesRemaining = workingBoard.count { it.isMine && !it.isRevealed }
        val safeRemaining = (unrevealedBefore - minesRemaining).coerceAtLeast(1)
        val stepMultiplier = unrevealedBefore.toDouble().coerceAtLeast(1.0) / safeRemaining
        val newMultiplier = (roundMultiplier * stepMultiplier)
            .coerceAtMost(MineQuestUiState.MAX_ROUND_MULTIPLIER)

        val revealedIndices = revealSafeArea(
            board = workingBoard,
            startIndex = index,
            size = size,
            radarHintsEnabled = radarHintsEnabled
        )
        val revealedBoard = workingBoard.mapIndexed { boardIndex, boardCell ->
            if (boardIndex in revealedIndices) {
                boardCell.copy(
                    isRevealed = true,
                    visualState = if (boardCell.adjacentMines > 0) {
                        CellVisualState.REVEALED_NUMBER
                    } else {
                        CellVisualState.REVEALED_EMPTY
                    }
                )
            } else {
                boardCell
            }
        }

        val blindBonus = if (radarHintsEnabled) 1.0 else MineQuestUiState.BLIND_MODE_BONUS
        val gainedPoints = (
            revealedIndices.size *
                MineQuestUiState.BASE_POINTS_PER_CELL *
                newMultiplier *
                blindBonus
            ).roundToInt()

        return copy(
            board = revealedBoard,
            roundBag = roundBag + gainedPoints,
            roundMultiplier = newMultiplier,
            hasRevealedSafeCell = true,
            lastOutcome = null,
            lastOutcomePointsText = "",
            lastOutcomeMultiplierText = ""
        ).recalculateDerived()
    }

    private fun MineQuestUiState.detonate(
        workingBoard: List<CellUiModel>,
        detonatedIndex: Int
    ): MineQuestUiState {
        return failRound(
            workingBoard = workingBoard,
            outcome = RoundOutcome.BUSTED,
            detonatedIndex = detonatedIndex
        )
    }

    private fun MineQuestUiState.onVerifyFlags(): MineQuestUiState {
        if (phase != GamePhase.PLAYING) return this

        val flaggedCells = board.filter { it.isFlagged }
        if (mines <= 0 || flaggedCells.size != mines) return this

        if (flaggedCells.any { !it.isMine }) {
            return failRound(
                workingBoard = board,
                outcome = RoundOutcome.FLAG_CHECK_FAILED
            )
        }

        val hiddenSafeCells = board.count { !it.isMine && !it.isRevealed }
        val blindBonus = if (radarHintsEnabled) 1.0 else MineQuestUiState.BLIND_MODE_BONUS
        val flagBonus = (
            hiddenSafeCells *
                MineQuestUiState.BASE_POINTS_PER_CELL *
                roundMultiplier *
                blindBonus *
                MineQuestUiState.FLAG_VERIFY_BONUS_FACTOR
            ).roundToInt()

        return secureRound(
            securedPoints = roundBag + flagBonus,
            securedMultiplier = roundMultiplier,
            sameLevelOutcome = RoundOutcome.FLAG_VERIFIED
        )
    }

    private fun MineQuestUiState.onSecurePoints(): MineQuestUiState {
        if (phase != GamePhase.PLAYING) return this
        if (!hasRevealedSafeCell || aliasError != null || roundBag <= 0) return this

        return secureRound(
            securedPoints = roundBag,
            securedMultiplier = roundMultiplier,
            sameLevelOutcome = RoundOutcome.SECURED
        )
    }

    private fun MineQuestUiState.secureRound(
        securedPoints: Int,
        securedMultiplier: Double,
        sameLevelOutcome: RoundOutcome
    ): MineQuestUiState {
        val totalScore = levelScore + securedPoints
        val leveledUp = totalScore >= levelGoal
        val newLevel = if (leveledUp) level + 1 else level
        val newSessionScore = if (leveledUp) sessionScore + totalScore else sessionScore
        val newLevelScore = if (leveledUp) 0 else levelScore + securedPoints
        val newRecord = maxOf(sessionRecord, sessionScore + totalScore)
        val outcome = if (leveledUp) RoundOutcome.LEVEL_UP else sameLevelOutcome
        val pointsForHistory = if (leveledUp) totalScore else securedPoints

        val historyItem = createHistoryItem(
            outcome = outcome,
            points = pointsForHistory,
            multiplier = securedMultiplier
        )

        return copy(
            level = newLevel,
            levelText = newLevel.toString(),
            sessionScore = newSessionScore,
            levelScore = newLevelScore,
            roundBag = 0,
            roundMultiplier = 1.0,
            sessionRecord = newRecord,
            lastOutcome = outcome,
            lastOutcomePointsText = integerFormatter.format(pointsForHistory),
            lastOutcomeMultiplierText = decimalFormatter.format(securedMultiplier),
            roundNumber = roundNumber + 1,
            historySequence = historySequence + 1,
            history = (listOf(historyItem) + history)
                .take(MineQuestUiState.MAX_HISTORY_ITEMS)
        ).withNewBoard()
    }

    private fun MineQuestUiState.failRound(
        workingBoard: List<CellUiModel> = board,
        outcome: RoundOutcome,
        detonatedIndex: Int? = null
    ): MineQuestUiState {
        val lostBag = roundBag
        val lostMultiplier = roundMultiplier
        val newRecord = maxOf(sessionRecord, sessionScore + levelScore)

        val revealedBoard = workingBoard.mapIndexed { index, cell ->
            val visualState = when {
                index == detonatedIndex -> CellVisualState.DETONATED_MINE
                cell.isMine -> CellVisualState.MINE
                cell.adjacentMines > 0 -> CellVisualState.REVEALED_NUMBER
                else -> CellVisualState.REVEALED_EMPTY
            }

            cell.copy(
                isRevealed = true,
                isFlagged = false,
                visualState = visualState
            )
        }

        val historyItem = createHistoryItem(
            outcome = outcome,
            points = -lostBag,
            multiplier = lostMultiplier
        )

        return copy(
            board = revealedBoard,
            phase = GamePhase.GAME_OVER,
            roundBag = 0,
            roundMultiplier = 1.0,
            sessionRecord = newRecord,
            lastOutcome = outcome,
            lastOutcomePointsText = integerFormatter.format(lostBag),
            lastOutcomeMultiplierText = decimalFormatter.format(lostMultiplier),
            roundNumber = roundNumber + 1,
            historySequence = historySequence + 1,
            history = (listOf(historyItem) + history)
                .take(MineQuestUiState.MAX_HISTORY_ITEMS)
        ).recalculateDerived()
    }

    private fun MineQuestUiState.initializeNewRun(): MineQuestUiState {
        return copy(
            level = 1,
            levelText = "1",
            sessionScore = 0,
            levelScore = 0,
            roundBag = 0,
            roundMultiplier = 1.0,
            roundNumber = 1,
            hasRevealedSafeCell = false,
            phase = GamePhase.PLAYING,
            lastOutcome = null,
            lastOutcomePointsText = "",
            lastOutcomeMultiplierText = "",
            history = emptyList(),
            historySequence = 0
        ).withNewBoard()
    }

    private fun MineQuestUiState.withNewBoard(): MineQuestUiState {
        val size = gridSize.size
        val newGoal = calculateGoal(
            level = level,
            gridSize = size,
            mines = mines,
            radarHintsEnabled = radarHintsEnabled
        )

        return copy(
            board = createBoard(size, mines),
            levelGoal = newGoal,
            levelGoalText = integerFormatter.format(newGoal),
            roundBag = 0,
            roundMultiplier = 1.0,
            hasRevealedSafeCell = false,
            phase = GamePhase.PLAYING
        ).recalculateDerived()
    }

    private fun MineQuestUiState.recalculateDerived(): MineQuestUiState {
        val score = levelScore + roundBag
        val progress = if (levelGoal > 0) {
            (score.toDouble() / levelGoal).coerceIn(0.0, 1.0).toFloat()
        } else {
            0f
        }

        val unrevealedCells = board.count { !it.isRevealed }
        val minesRemaining = board.count { it.isMine && !it.isRevealed }
        val risk = when {
            phase == GamePhase.GAME_OVER -> 100f
            unrevealedCells <= 0 -> 0f
            else -> (
                minesRemaining.toDouble() / unrevealedCells * 100.0
                ).toFloat().coerceIn(0f, 100f)
        }
        val riskLevel = when {
            risk >= MineQuestUiState.RISK_HIGH_THRESHOLD -> RiskLevel.HIGH
            risk >= MineQuestUiState.RISK_MODERATE_THRESHOLD -> RiskLevel.MODERATE
            else -> RiskLevel.LOW
        }
        val flagsPlaced = board.count { it.isFlagged }

        return copy(
            aliasIsValid = aliasError == null,
            levelText = level.toString(),
            roundNumberText = integerFormatter.format(roundNumber),
            levelGoalText = integerFormatter.format(levelGoal),
            levelScoreText = integerFormatter.format(levelScore),
            roundBagText = integerFormatter.format(roundBag),
            currentScoreText = integerFormatter.format(score),
            roundMultiplierText = decimalFormatter.format(roundMultiplier),
            progress = progress,
            progressText = percentFormatter.format(progress),
            sessionRecordText = integerFormatter.format(sessionRecord),
            detonationRiskText = String.format(numberLocale, "%.1f%%", risk),
            riskLevel = riskLevel,
            canSecure = phase == GamePhase.PLAYING &&
                hasRevealedSafeCell &&
                aliasError == null &&
                roundBag > 0,
            canVerifyFlags = phase == GamePhase.PLAYING &&
                mines > 0 &&
                flagsPlaced == mines,
            flagsPlacedText = integerFormatter.format(flagsPlaced),
            minesText = integerFormatter.format(mines),
            maxMinesText = integerFormatter.format(maxMines),
            mineSliderSteps = (maxMines - minMines - 1).coerceAtLeast(0)
        )
    }

    private fun createBoard(size: Int, mineCount: Int): List<CellUiModel> {
        val totalCells = size * size
        val mineIndices = (0 until totalCells)
            .shuffled(random)
            .take(mineCount)
            .toSet()

        val baseBoard = (0 until totalCells).map { index ->
            CellUiModel(
                row = index / size,
                column = index % size,
                isMine = index in mineIndices
            )
        }

        return baseBoard.map { cell ->
            val index = cell.row * size + cell.column
            val adjacent = neighborIndices(index, size).count { baseBoard[it].isMine }
            cell.copy(
                adjacentMines = adjacent,
                displayText = if (cell.isMine) {
                    ""
                } else if (adjacent > 0) {
                    adjacent.toString()
                } else {
                    ""
                }
            )
        }
    }

    private fun relocateMine(
        board: List<CellUiModel>,
        safeIndex: Int,
        size: Int
    ): List<CellUiModel> {
        val candidates = board.indices.filter { index ->
            index != safeIndex && !board[index].isMine
        }
        if (candidates.isEmpty()) return board

        val newMineIndex = candidates.random(random)
        val relocated = board.mapIndexed { index, cell ->
            when (index) {
                safeIndex -> cell.copy(isMine = false)
                newMineIndex -> cell.copy(isMine = true)
                else -> cell
            }
        }
        return recomputeAdjacency(relocated, size)
    }

    private fun recomputeAdjacency(
        board: List<CellUiModel>,
        size: Int
    ): List<CellUiModel> {
        return board.map { cell ->
            val index = cell.row * size + cell.column
            val adjacent = neighborIndices(index, size).count { board[it].isMine }
            cell.copy(
                adjacentMines = adjacent,
                displayText = if (cell.isMine) {
                    ""
                } else if (adjacent > 0) {
                    adjacent.toString()
                } else {
                    ""
                }
            )
        }
    }

    private fun revealSafeArea(
        board: List<CellUiModel>,
        startIndex: Int,
        size: Int,
        radarHintsEnabled: Boolean
    ): Set<Int> {
        val revealed = mutableSetOf(startIndex)
        if (!radarHintsEnabled || board[startIndex].adjacentMines != 0) {
            return revealed
        }

        val queue = ArrayDeque<Int>()
        queue.addLast(startIndex)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            neighborIndices(current, size).forEach { neighbor ->
                if (neighbor in revealed) return@forEach

                val neighborCell = board[neighbor]
                if (neighborCell.isMine || neighborCell.isFlagged || neighborCell.isRevealed) {
                    return@forEach
                }

                revealed += neighbor
                if (neighborCell.adjacentMines == 0) {
                    queue.addLast(neighbor)
                }
            }
        }

        return revealed
    }

    private fun neighborIndices(index: Int, size: Int): List<Int> {
        val row = index / size
        val column = index % size
        val neighbors = ArrayList<Int>(8)

        for (rowOffset in -1..1) {
            for (columnOffset in -1..1) {
                if (rowOffset == 0 && columnOffset == 0) continue

                val neighborRow = row + rowOffset
                val neighborColumn = column + columnOffset
                if (neighborRow in 0 until size && neighborColumn in 0 until size) {
                    neighbors += neighborRow * size + neighborColumn
                }
            }
        }

        return neighbors
    }

    private fun MineQuestUiState.createHistoryItem(
        outcome: RoundOutcome,
        points: Int,
        multiplier: Double
    ): RoundHistoryItem {
        return RoundHistoryItem(
            id = historySequence + 1,
            roundNumber = roundNumber,
            level = level,
            outcome = outcome,
            pointsText = integerFormatter.format(points),
            multiplierText = decimalFormatter.format(multiplier)
        )
    }

    private fun calculateGoal(
        level: Int,
        gridSize: Int,
        mines: Int,
        radarHintsEnabled: Boolean
    ): Int {
        val totalCells = gridSize * gridSize
        val levelBase = MineQuestUiState.BASE_LEVEL_GOAL.toDouble() +
            (level - 1) * MineQuestUiState.LEVEL_GOAL_STEP
        val sizeFactor = totalCells / DEFAULT_GRID_CELLS.toDouble()
        val densityFactor = 1.0 + mines.toDouble() / totalCells
        val radarFactor = if (radarHintsEnabled) 1.0 else BLIND_GOAL_FACTOR

        return (levelBase * sizeFactor * densityFactor * radarFactor)
            .roundToInt()
            .coerceAtLeast(1)
    }

    private fun maxMinesFor(option: GridSizeOption): Int {
        val totalCells = option.size * option.size
        return (totalCells / 2).coerceAtLeast(MineQuestUiState.MIN_MINES)
    }

    private companion object {
        const val DEFAULT_GRID_CELLS = 25
        const val BLIND_GOAL_FACTOR = 1.5
    }
}
