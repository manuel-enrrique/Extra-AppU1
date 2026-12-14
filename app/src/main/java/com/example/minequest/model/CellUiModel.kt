package com.example.minequest.model

/**
 * Visual state of a single board cell. The ViewModel owns the transition
 * between these states; the UI only maps them to colors and icons.
 */
enum class CellVisualState {
    HIDDEN,
    FLAGGED,
    REVEALED_EMPTY,
    REVEALED_NUMBER,
    MINE,
    DETONATED_MINE
}

/**
 * Immutable representation of one board cell.
 */
data class CellUiModel(
    val row: Int,
    val column: Int,
    val visualState: CellVisualState = CellVisualState.HIDDEN,
    val adjacentMines: Int = 0,
    val displayText: String = "",
    val isRevealed: Boolean = false,
    val isMine: Boolean = false,
    val isFlagged: Boolean = false,
    val isDetonated: Boolean = false
)
