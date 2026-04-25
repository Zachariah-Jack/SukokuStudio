package com.sudokustudio.domain

import kotlin.random.Random

class SudokuSolver(
    private val rules: SudokuRuleSet = ClassicSudokuRules,
) {
    fun solve(values: List<Int>): List<Int>? {
        require(values.size == rules.cellCount) { "Board has ${values.size} cells; expected ${rules.cellCount}." }
        if (!isConsistent(values)) return null

        val board = values.toMutableList()
        return if (solveInPlace(board, random = null)) board.toList() else null
    }

    fun countSolutions(values: List<Int>, limit: Int = 2): Int {
        require(values.size == rules.cellCount) { "Board has ${values.size} cells; expected ${rules.cellCount}." }
        require(limit >= 1) { "Solution count limit must be positive." }
        if (!isConsistent(values)) return 0

        val board = values.toMutableList()
        return countSolutionsInPlace(board, limit, count = 0)
    }

    fun hasUniqueSolution(values: List<Int>): Boolean = countSolutions(values, limit = 2) == 1

    fun generateSolvedBoard(random: Random = Random.Default): List<Int> {
        val board = MutableList(rules.cellCount) { 0 }
        check(solveInPlace(board, random)) { "Unable to generate solved Sudoku board." }
        return board.toList()
    }

    fun isConsistent(values: List<Int>): Boolean {
        require(values.size == rules.cellCount) { "Board has ${values.size} cells; expected ${rules.cellCount}." }
        return values.all { it in 0..rules.size } && rules.conflictingIndices(values).isEmpty()
    }

    private fun solveInPlace(board: MutableList<Int>, random: Random?): Boolean {
        val next = bestEmptyCell(board) ?: return rules.isSolved(board)
        if (next.candidates.isEmpty()) return false

        val candidates = if (random == null) {
            next.candidates
        } else {
            next.candidates.shuffled(random)
        }

        for (candidate in candidates) {
            board[next.index] = candidate
            if (solveInPlace(board, random)) return true
            board[next.index] = 0
        }
        return false
    }

    private fun countSolutionsInPlace(
        board: MutableList<Int>,
        limit: Int,
        count: Int,
    ): Int {
        if (count >= limit) return count

        val next = bestEmptyCell(board) ?: return count + 1
        if (next.candidates.isEmpty()) return count

        var runningCount = count
        for (candidate in next.candidates) {
            board[next.index] = candidate
            runningCount = countSolutionsInPlace(board, limit, runningCount)
            board[next.index] = 0
            if (runningCount >= limit) break
        }
        return runningCount
    }

    private fun bestEmptyCell(board: List<Int>): CandidateSet? {
        var best: CandidateSet? = null
        for (index in board.indices) {
            if (board[index] != 0) continue

            val candidates = (1..rules.size)
                .filter { value -> rules.isValidPlacement(board, index, value) }

            if (candidates.isEmpty()) return CandidateSet(index, emptyList())
            if (best == null || candidates.size < best.candidates.size) {
                best = CandidateSet(index, candidates)
                if (candidates.size == 1) break
            }
        }
        return best
    }

    private data class CandidateSet(
        val index: Int,
        val candidates: List<Int>,
    )
}
