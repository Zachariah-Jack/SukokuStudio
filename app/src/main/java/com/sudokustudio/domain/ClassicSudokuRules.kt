package com.sudokustudio.domain

object ClassicSudokuRules : SudokuRuleSet {
    const val Size = 9
    const val BoxRows = 3
    const val BoxColumns = 3
    const val CellCount = Size * Size

    private val rowUnits: List<List<Int>> = (0 until Size).map { row ->
        (0 until Size).map { column -> row * Size + column }
    }

    private val columnUnits: List<List<Int>> = (0 until Size).map { column ->
        (0 until Size).map { row -> row * Size + column }
    }

    private val boxUnits: List<List<Int>> = buildList {
        for (boxRow in 0 until Size step BoxRows) {
            for (boxColumn in 0 until Size step BoxColumns) {
                add(
                    buildList {
                        for (rowOffset in 0 until BoxRows) {
                            for (columnOffset in 0 until BoxColumns) {
                                add((boxRow + rowOffset) * Size + boxColumn + columnOffset)
                            }
                        }
                    }
                )
            }
        }
    }

    private val units: List<List<Int>> = rowUnits + columnUnits + boxUnits

    private val peerCache: List<Set<Int>> = (0 until CellCount).map { index ->
        units
            .filter { index in it }
            .flatten()
            .filterNot { it == index }
            .toSet()
    }

    override val id: String = "classic-9x9"
    override val size: Int = Size
    override val boxRows: Int = BoxRows
    override val boxColumns: Int = BoxColumns

    override fun peers(index: Int): Set<Int> {
        require(index in 0 until CellCount) { "Cell index must be in 0..80." }
        return peerCache[index]
    }

    override fun isValidPlacement(values: List<Int>, index: Int, value: Int): Boolean {
        require(values.size == CellCount) { "Classic Sudoku needs 81 cells." }
        require(index in 0 until CellCount) { "Cell index must be in 0..80." }
        require(value in 1..Size) { "Sudoku digit must be in 1..9." }

        return peers(index).none { peer -> values[peer] == value }
    }

    override fun conflictingIndices(values: List<Int>): Set<Int> {
        require(values.size == CellCount) { "Classic Sudoku needs 81 cells." }
        val conflicts = mutableSetOf<Int>()
        for (unit in units) {
            val seen = mutableMapOf<Int, MutableList<Int>>()
            for (index in unit) {
                val value = values[index]
                if (value == 0) continue
                if (value !in 1..Size) {
                    conflicts += index
                    continue
                }
                seen.getOrPut(value) { mutableListOf() } += index
            }
            seen.values
                .filter { it.size > 1 }
                .forEach { conflicts += it }
        }
        return conflicts
    }

    override fun isSolved(values: List<Int>): Boolean {
        require(values.size == CellCount) { "Classic Sudoku needs 81 cells." }
        return values.all { it in 1..Size } && conflictingIndices(values).isEmpty()
    }

    fun rowOf(index: Int): Int = CellCoordinate.fromIndex(index).row

    fun columnOf(index: Int): Int = CellCoordinate.fromIndex(index).column

    fun boxOf(index: Int): Int {
        val coordinate = CellCoordinate.fromIndex(index)
        return (coordinate.row / BoxRows) * BoxRows + (coordinate.column / BoxColumns)
    }
}
