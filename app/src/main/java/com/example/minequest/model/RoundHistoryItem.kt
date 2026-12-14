package com.example.minequest.model

/**
 * Resultado de una ronda cerrada, guardado solo en memoria para la bitácora de la sesión.
 */
enum class RoundOutcome {
    SECURED,
    LEVEL_UP,
    FLAG_VERIFIED,
    BUSTED,
    FLAG_CHECK_FAILED
}

/**
 * Fila inmutable para el historial de rondas en memoria.
 */
data class RoundHistoryItem(
    val id: Int,
    val roundNumber: Int,
    val level: Int,
    val outcome: RoundOutcome,
    val pointsText: String,
    val multiplierText: String
)
