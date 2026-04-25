package com.sudokustudio.domain

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class SudokuSolverGeneratorTest {
    private val solver = SudokuSolver()

    @Test
    fun solverFindsKnownUniqueSolution() {
        val solved = solver.solve(TestPuzzle.givens)

        assertEquals(TestPuzzle.solution, solved)
        assertEquals(1, solver.countSolutions(TestPuzzle.givens, limit = 2))
        assertTrue(solver.hasUniqueSolution(TestPuzzle.givens))
    }

    @Test
    fun solverRejectsInvalidPuzzle() {
        val invalid = TestPuzzle.givens.toMutableList().also {
            it[2] = 5
        }

        assertEquals(null, solver.solve(invalid))
        assertEquals(0, solver.countSolutions(invalid, limit = 2))
        assertFalse(solver.isConsistent(invalid))
    }

    @Test
    fun solverCountsMultipleSolutionBoards() {
        val emptyBoard = List(ClassicSudokuRules.CellCount) { 0 }

        assertTrue(solver.isConsistent(emptyBoard))
        assertEquals(2, solver.countSolutions(emptyBoard, limit = 2))
        assertFalse(solver.hasUniqueSolution(emptyBoard))
    }

    @Test
    fun solverRejectsConsistentBoardWithNoSolution() {
        val unsolvable = parseGrid(
            "134678902" +
                "672195348" +
                "098342567" +
                "859761423" +
                "426853791" +
                "713924856" +
                "961537284" +
                "287419635" +
                "345286179"
        )

        assertTrue(solver.isConsistent(unsolvable))
        assertNull(solver.solve(unsolvable))
        assertEquals(0, solver.countSolutions(unsolvable, limit = 2))
        assertFalse(solver.hasUniqueSolution(unsolvable))
    }

    @Test
    fun generatedPuzzlesAreValidUniqueAndDifferentiatedByDifficulty() {
        val generator = ClassicPuzzleGenerator(random = Random(20260424), solver = solver)

        SudokuDifficulty.entries.forEach { difficulty ->
            val puzzle = generator.generate(difficulty)

            assertTrue(
                "${difficulty.label} clue count ${puzzle.clueCount} should be in ${difficulty.clueRange}",
                puzzle.clueCount in difficulty.clueRange,
            )
            assertTrue(ClassicSudokuRules.isSolved(puzzle.solution))
            assertTrue(ClassicSudokuRules.conflictingIndices(puzzle.givens).isEmpty())
            assertTrue(puzzle.givens.indices.all { index ->
                puzzle.givens[index] == 0 || puzzle.givens[index] == puzzle.solution[index]
            })
            assertEquals(1, solver.countSolutions(puzzle.givens, limit = 2))
            assertTrue(solver.hasUniqueSolution(puzzle.givens))
            assertEquals(puzzle.solution, solver.solve(puzzle.givens))
        }
    }

    @Test
    fun difficultyMetadataIsExplicitAndOrdered() {
        SudokuDifficulty.entries.forEach { difficulty ->
            assertTrue(difficulty.playerDescription.isNotBlank())
            assertTrue(difficulty.generationGoal.contains("${difficulty.clueRange.first}-${difficulty.clueRange.last}"))
            assertTrue(difficulty.acceptsClueCount(difficulty.clueRange.first))
            assertTrue(difficulty.acceptsClueCount(difficulty.clueRange.last))
            assertFalse(difficulty.acceptsClueCount(difficulty.clueRange.first - 1))
            assertFalse(difficulty.acceptsClueCount(difficulty.clueRange.last + 1))
            assertEquals(
                ClassicSudokuRules.CellCount - difficulty.clueRange.last,
                difficulty.emptyCellRange.first,
            )
            assertEquals(
                ClassicSudokuRules.CellCount - difficulty.clueRange.first,
                difficulty.emptyCellRange.last,
            )
        }

        assertTrue(SudokuDifficulty.Easy.clueRange.first > SudokuDifficulty.Medium.clueRange.last)
        assertTrue(SudokuDifficulty.Medium.clueRange.first > SudokuDifficulty.Hard.clueRange.last)
        assertTrue(SudokuDifficulty.Hard.clueRange.first > SudokuDifficulty.Expert.clueRange.last)
    }

    @Test
    fun puzzleRejectsMismatchedGivensAndInvalidSolutions() {
        val mismatchedGivens = MutableList(ClassicSudokuRules.CellCount) { 0 }.also {
            it[0] = 1
        }
        expectIllegalArgument {
            SudokuPuzzle(
                id = "bad-given",
                difficulty = SudokuDifficulty.Easy,
                ruleSetId = ClassicSudokuRules.id,
                givens = mismatchedGivens,
                solution = TestPuzzle.solution,
            )
        }

        val invalidSolution = TestPuzzle.solution.toMutableList().also {
            it[0] = it[1]
        }
        expectIllegalArgument {
            SudokuPuzzle(
                id = "bad-solution",
                difficulty = SudokuDifficulty.Easy,
                ruleSetId = ClassicSudokuRules.id,
                givens = List(ClassicSudokuRules.CellCount) { 0 },
                solution = invalidSolution,
            )
        }
    }

    @Test
    fun generatedCompleteBoardSolvesAsAlreadySolved() {
        val solved = solver.generateSolvedBoard(Random(7))

        assertTrue(ClassicSudokuRules.isSolved(solved))
        assertNotNull(solver.solve(solved))
    }

    private fun parseGrid(raw: String): List<Int> {
        require(raw.length == ClassicSudokuRules.CellCount)
        return raw.map { it.digitToInt() }
    }

    private fun expectIllegalArgument(block: () -> Unit) {
        try {
            block()
            fail("Expected IllegalArgumentException.")
        } catch (_: IllegalArgumentException) {
            // Expected.
        }
    }
}
