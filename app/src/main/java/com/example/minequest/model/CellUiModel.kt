package com.example.minequest.model

/**
 * Estado visual de una casilla del tablero. El ViewModel controla la transición
 * entre estos estados; la UI solo los mapea a colores e iconos.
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
 * Representación inmutable de una casilla del tablero.
 */
data class CellUiModel(
    val row: Int,
    val column: Int,
    val visualState: CellVisualState = CellVisualState.HIDDEN,
    val adjacentMines: Int = 0,
    val displayText: String = "",
    val isRevealed: Boolean = false,
    val isMine: Boolean = false,
    val isFlagged: Boolean = false
)
