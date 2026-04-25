package com.sudokustudio.domain

import kotlin.random.Random

interface PuzzleGenerator {
    fun generate(difficulty: SudokuDifficulty): SudokuPuzzle
}

class PuzzleGenerationException(message: String) : IllegalStateException(message)

class ClassicPuzzleGenerator(
    private val random: Random = Random.Default,
    private val solver: SudokuSolver = SudokuSolver(ClassicSudokuRules),
) : PuzzleGenerator {
    override fun generate(difficulty: SudokuDifficulty): SudokuPuzzle {
        repeat(MaxGenerationAttempts) { attempt ->
            val solution = solver.generateSolvedBoard(random)
            val givens = carvePuzzle(solution, difficulty)
            val clueCount = givens.count { it != 0 }

            if (difficulty.acceptsClueCount(clueCount) && solver.hasUniqueSolution(givens)) {
                return SudokuPuzzle(
                    id = "classic-${difficulty.name.lowercase()}-${System.currentTimeMillis()}-$attempt",
                    difficulty = difficulty,
                    ruleSetId = ClassicSudokuRules.id,
                    givens = givens,
                    solution = solution,
                )
            }
        }

        throw PuzzleGenerationException(
            "Unable to generate a unique ${difficulty.label} puzzle within $MaxGenerationAttempts attempts."
        )
    }

    private fun carvePuzzle(solution: List<Int>, difficulty: SudokuDifficulty): List<Int> {
        val targetClues = difficulty.clueRange.random(random)
        val puzzle = solution.toMutableList()
        val positions = puzzle.indices.shuffled(random)

        for (index in positions) {
            if (puzzle.count { it != 0 } <= targetClues) break

            val removed = puzzle[index]
            puzzle[index] = 0

            if (!solver.hasUniqueSolution(puzzle)) {
                puzzle[index] = removed
            }
        }
        return puzzle.toList()
    }

    private companion object {
        const val MaxGenerationAttempts = 80
    }
}
