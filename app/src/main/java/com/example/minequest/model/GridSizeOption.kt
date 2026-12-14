package com.example.minequest.model

/**
 * Available tactical grid dimensions.
 */
enum class GridSizeOption(val size: Int) {
    FIVE(5),
    SIX(6),
    SEVEN(7);

    companion object {
        val DEFAULT: GridSizeOption = FIVE
    }
}
