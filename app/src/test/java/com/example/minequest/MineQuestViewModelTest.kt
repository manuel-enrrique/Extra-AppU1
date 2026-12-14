package com.example.minequest

import com.example.minequest.model.AliasError
import com.example.minequest.model.GamePhase
import com.example.minequest.model.GridSizeOption
import com.example.minequest.model.MineQuestEvent
import com.example.minequest.viewmodel.MineQuestViewModel
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MineQuestViewModelTest {

    @Test
    fun initialStateBuildsBoardGoalAndValidAlias() {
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
}
