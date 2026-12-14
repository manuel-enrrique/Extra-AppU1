package com.example.minequest

import com.example.minequest.model.AliasError
import com.example.minequest.model.GamePhase
import com.example.minequest.model.GridSizeOption
import com.example.minequest.model.MineQuestEvent
import com.example.minequest.model.RoundOutcome
import com.example.minequest.viewmodel.MineQuestViewModel
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MineQuestViewModelTest {

    @Test
    fun initialStateBuildsBoardGoalAndRequiresAlias() {
        val viewModel = MineQuestViewModel(Random(7))
        val state = viewModel.uiState.value

        assertEquals(1, state.level)
        assertEquals(25, state.board.size)
        assertEquals(GamePhase.PLAYING, state.phase)
        assertTrue(state.levelGoal > 0)
        assertTrue(state.levelGoalText.isNotEmpty())
        assertEquals(AliasError.REQUIRED, state.aliasError)
        assertFalse(state.aliasIsValid)
        assertTrue(state.board.count { it.isMine } == state.mines)
    }

    @Test
    fun aliasIsValidatedInRealTime() {
        val viewModel = MineQuestViewModel(Random(7))

        viewModel.onEvent(MineQuestEvent.AliasChanged("   "))
        assertEquals(AliasError.REQUIRED, viewModel.uiState.value.aliasError)

        viewModel.onEvent(MineQuestEvent.AliasChanged("ab"))
        assertEquals(AliasError.TOO_SHORT, viewModel.uiState.value.aliasError)

        viewModel.onEvent(MineQuestEvent.AliasChanged("agente!"))
        assertEquals(AliasError.INVALID_CHARACTERS, viewModel.uiState.value.aliasError)

        viewModel.onEvent(MineQuestEvent.AliasChanged("Nova_7"))
        assertEquals(null, viewModel.uiState.value.aliasError)
        assertEquals("Nova_7", viewModel.uiState.value.playerAlias)
    }

    @Test
    fun gridSizeChangeRecomputesMaximumMinesAndGoal() {
        val viewModel = MineQuestViewModel(Random(7))
        val initialGoal = viewModel.uiState.value.levelGoal

        viewModel.onEvent(MineQuestEvent.GridSizeSelected(GridSizeOption.SEVEN))
        val sevenBySeven = viewModel.uiState.value
        assertEquals(49, sevenBySeven.board.size)
        assertEquals(24, sevenBySeven.maxMines)
        assertTrue(sevenBySeven.levelGoal > initialGoal)

        viewModel.onEvent(MineQuestEvent.MineDensityChanged(24f))
        assertEquals(24, viewModel.uiState.value.mines)

        viewModel.onEvent(MineQuestEvent.GridSizeSelected(GridSizeOption.FIVE))
        val fiveByFive = viewModel.uiState.value
        assertEquals(25, fiveByFive.board.size)
        assertEquals(12, fiveByFive.maxMines)
        assertTrue(fiveByFive.mines <= fiveByFive.maxMines)
    }

    @Test
    fun firstTapOnMineIsRelocatedAndDoesNotEndGame() {
        val viewModel = MineQuestViewModel(Random(11))
        val initial = viewModel.uiState.value
        val mine = initial.board.first { it.isMine }

        viewModel.onEvent(MineQuestEvent.CellTapped(mine.row, mine.column))
        val state = viewModel.uiState.value
        val tappedCell = state.board[mine.row * state.gridSize.size + mine.column]

        assertEquals(GamePhase.PLAYING, state.phase)
        assertTrue(state.hasRevealedSafeCell)
        assertTrue(tappedCell.isRevealed)
        assertFalse(tappedCell.isMine)
        assertEquals(state.mines, state.board.count { it.isMine })
    }

    @Test
    fun securingWithoutRevealingSafeCellsDoesNothing() {
        val viewModel = MineQuestViewModel(Random(7))

        viewModel.onEvent(MineQuestEvent.SecurePointsClicked)

        val state = viewModel.uiState.value
        assertEquals(1, state.level)
        assertEquals(0, state.levelScore)
        assertEquals(0, state.roundBag)
        assertFalse(state.canSecure)
    }

    @Test
    fun configurationChangesBeforeFirstTapDoNotAdvanceRoundOrLogHistory() {
        val viewModel = MineQuestViewModel(Random(7))

        viewModel.onEvent(MineQuestEvent.GridSizeSelected(GridSizeOption.SIX))
        viewModel.onEvent(MineQuestEvent.MineDensityChanged(10f))
        viewModel.onEvent(MineQuestEvent.RadarHintsToggled(false))

        val state = viewModel.uiState.value
        assertEquals(1, state.roundNumber)
        assertEquals("1", state.roundNumberText)
        assertTrue(state.history.isEmpty())
        assertEquals(36, state.board.size)
        assertEquals(10, state.mines)
        assertFalse(state.radarHintsEnabled)
    }

    @Test
    fun playerCannotPlaceMoreFlagsThanMines() {
        val viewModel = MineQuestViewModel(Random(7))
        viewModel.onEvent(MineQuestEvent.FlagModeToggled(true))

        val targets = viewModel.uiState.value.board.take(viewModel.uiState.value.mines + 1)
        targets.forEach { cell ->
            viewModel.onEvent(MineQuestEvent.CellTapped(cell.row, cell.column))
        }

        val state = viewModel.uiState.value
        assertEquals(state.mines, state.board.count { it.isFlagged })
        assertTrue(state.canVerifyFlags)
    }

    @Test
    fun correctFlagVerificationWinsBoardWithBonus() {
        val viewModel = MineQuestViewModel(Random(7))
        viewModel.onEvent(MineQuestEvent.FlagModeToggled(true))

        val mines = viewModel.uiState.value.board.filter { it.isMine }
        mines.forEach { cell ->
            viewModel.onEvent(MineQuestEvent.CellTapped(cell.row, cell.column))
        }
        assertTrue(viewModel.uiState.value.canVerifyFlags)

        viewModel.onEvent(MineQuestEvent.VerifyFlagsClicked)

        val state = viewModel.uiState.value
        assertEquals(GamePhase.PLAYING, state.phase)
        assertEquals(RoundOutcome.FLAG_VERIFIED, state.lastOutcome)
        assertEquals(1, state.level)
        assertEquals(300, state.levelScore)
        assertEquals(300, state.sessionRecord)
        assertEquals(2, state.roundNumber)
        assertEquals(1, state.history.size)
        assertEquals(RoundOutcome.FLAG_VERIFIED, state.history.first().outcome)
        assertEquals(0, state.board.count { it.isFlagged })
        assertFalse(state.canVerifyFlags)
    }

    @Test
    fun incorrectFlagVerificationRevealsBoardAndEndsRun() {
        val viewModel = MineQuestViewModel(Random(7))
        viewModel.onEvent(MineQuestEvent.FlagModeToggled(true))

        val initial = viewModel.uiState.value
        val mineCells = initial.board.filter { it.isMine }
        val safeCell = initial.board.first { !it.isMine }
        val targets = mineCells.drop(1) + safeCell

        targets.forEach { cell ->
            viewModel.onEvent(MineQuestEvent.CellTapped(cell.row, cell.column))
        }
        assertEquals(initial.mines, viewModel.uiState.value.board.count { it.isFlagged })

        viewModel.onEvent(MineQuestEvent.VerifyFlagsClicked)

        val state = viewModel.uiState.value
        assertEquals(GamePhase.GAME_OVER, state.phase)
        assertEquals(RoundOutcome.FLAG_CHECK_FAILED, state.lastOutcome)
        assertEquals(2, state.roundNumber)
        assertEquals(1, state.history.size)
        assertEquals(
            RoundOutcome.FLAG_CHECK_FAILED,
            state.history.first().outcome
        )
        assertTrue(state.board.all { it.isRevealed })
        assertEquals(0, state.board.count { it.isFlagged })
    }

    @Test
    fun detonationClosesRoundAndAdvancesCounter() {
        val viewModel = MineQuestViewModel(Random(11))
        val firstMine = viewModel.uiState.value.board.first { it.isMine }
        viewModel.onEvent(MineQuestEvent.CellTapped(firstMine.row, firstMine.column))

        val mineAfterRelocation = viewModel.uiState.value.board.first { it.isMine }
        viewModel.onEvent(
            MineQuestEvent.CellTapped(
                mineAfterRelocation.row,
                mineAfterRelocation.column
            )
        )

        val state = viewModel.uiState.value
        assertEquals(GamePhase.GAME_OVER, state.phase)
        assertEquals(2, state.roundNumber)
        assertEquals(1, state.history.size)
        assertEquals(RoundOutcome.BUSTED, state.history.first().outcome)
    }

    @Test
    fun restartResetsRoundCounterAndClearsHistory() {
        val viewModel = MineQuestViewModel(Random(7))
        viewModel.onEvent(MineQuestEvent.AliasChanged("Nova_7"))

        val safeCell = viewModel.uiState.value.board.first { !it.isMine }
        viewModel.onEvent(MineQuestEvent.CellTapped(safeCell.row, safeCell.column))
        viewModel.onEvent(MineQuestEvent.SecurePointsClicked)
        assertFalse(viewModel.uiState.value.history.isEmpty())

        viewModel.onEvent(MineQuestEvent.RestartGameClicked)

        val state = viewModel.uiState.value
        assertEquals(1, state.roundNumber)
        assertEquals("1", state.roundNumberText)
        assertTrue(state.history.isEmpty())
        assertEquals(1, state.level)
        assertEquals(0, state.levelScore)
        assertEquals(0, state.sessionScore)
    }
}
