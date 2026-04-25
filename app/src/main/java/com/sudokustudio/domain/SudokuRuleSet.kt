package com.sudokustudio.domain

interface SudokuRuleSet {
    val id: String
    val size: Int
    val boxRows: Int
    val boxColumns: Int
    val cellCount: Int
        get() = size * size

    fun peers(index: Int): Set<Int>
    fun isValidPlacement(values: List<Int>, index: Int, value: Int): Boolean
    fun conflictingIndices(values: List<Int>): Set<Int>
    fun isSolved(values: List<Int>): Boolean
}

data class CellCoordinate(
    val row: Int,
    val column: Int,
) {
    val index: Int
        get() = row * ClassicSudokuRules.Size + column

    companion object {
        fun fromIndex(index: Int): CellCoordinate {
            require(index in 0 until ClassicSudokuRules.CellCount) {
                "Cell index must be in 0..80."
            }
            return CellCoordinate(
                row = index / ClassicSudokuRules.Size,
                column = index % ClassicSudokuRules.Size,
            )
        }
    }
}
