package com.example.minequest.model

/**
 * Outcome of a closed round, kept only in memory for the session log.
 */
enum class RoundOutcome {
    SECURED,
    LEVEL_UP,
    FLAG_VERIFIED,
    BUSTED,
    FLAG_CHECK_FAILED
}

/**
 * Immutable row for the in-memory round history.
 */
data class RoundHistoryItem(
    val id: Int,
    val roundNumber: Int,
    val level: Int,
    val outcome: RoundOutcome,
    val pointsText: String,
    val multiplierText: String
)
