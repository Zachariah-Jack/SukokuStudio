package com.sudokustudio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassicSudokuRulesTest {
    @Test
    fun solvedBoardHasNoConflicts() {
        val solution = TestPuzzle.solution

        assertTrue(ClassicSudokuRules.isSolved(solution))
        assertTrue(ClassicSudokuRules.conflictingIndices(solution).isEmpty())
    }

    @Test
    fun detectsRowColumnAndBoxConflicts() {
        val rowConflict = TestPuzzle.givens.toMutableList().also {
            it[2] = 5
        }
        val columnConflict = TestPuzzle.givens.toMutableList().also {
            it[18] = 5
        }
        val boxConflict = TestPuzzle.givens.toMutableList().also {
            it[10] = 5
        }

        assertEquals(setOf(0, 2), ClassicSudokuRules.conflictingIndices(rowConflict))
        assertEquals(setOf(0, 18), ClassicSudokuRules.conflictingIndices(columnConflict))
        assertTrue(ClassicSudokuRules.conflictingIndices(boxConflict).containsAll(setOf(0, 10)))
    }

    @Test
    fun validatesPlacementAgainstPeers() {
        assertTrue(ClassicSudokuRules.isValidPlacement(TestPuzzle.givens, index = 2, value = 4))
        assertFalse(ClassicSudokuRules.isValidPlacement(TestPuzzle.givens, index = 2, value = 5))
    }
}
