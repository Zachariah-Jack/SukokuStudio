package com.sudokustudio.ui

import com.sudokustudio.data.PlayerStats
import com.sudokustudio.domain.SessionStatus
import com.sudokustudio.domain.SudokuDifficulty
import com.sudokustudio.domain.SudokuSession
import com.sudokustudio.domain.SudokuSessionEngine
import com.sudokustudio.domain.TestPuzzle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UiFormattersTest {
    @Test
    fun elapsedTimeFormattingHandlesMinutesAndHours() {
        assertEquals("0:00", formatElapsedTime(0))
        assertEquals("1:05", formatElapsedTime(65))
        assertEquals("1:01:01", formatElapsedTime(3661))
        assertEquals("0:00", formatElapsedTime(-8))
    }

    @Test
    fun difficultyStatsSummaryHandlesEmptyAndPlayedStates() {
        val empty = difficultyStatsSummary(PlayerStats(), SudokuDifficulty.Hard)

        assertEquals("0", empty.completedGames)
        assertEquals("No record", empty.bestTime)
        assertEquals("Not played", empty.lastTime)
        assertEquals("-", empty.averageHints)
        assertEquals("Finish a Hard puzzle to start this record.", empty.emptyMessage)

        val completed = completedSession(elapsedSeconds = 420, hints = 2, mistakes = 1)
        val played = difficultyStatsSummary(PlayerStats().recordCompletion(completed), SudokuDifficulty.Hard)

        assertEquals("1", played.completedGames)
        assertEquals("7:00", played.bestTime)
        assertEquals("7:00", played.lastTime)
        assertEquals("2.0", played.averageHints)
        assertNull(played.emptyMessage)
    }

    @Test
    fun completionSummaryReflectsFinishedSessionAndBestTimeMessage() {
        val completed = completedSession(elapsedSeconds = 420, hints = 1, mistakes = 0)
        val stats = PlayerStats().recordCompletion(completed)

        val summary = completionSummary(completed, stats)

        assertEquals("Puzzle complete", summary.title)
        assertEquals("Hard solved in 7:00", summary.subtitle)
        assertEquals("7:00", summary.time)
        assertEquals("Hard", summary.difficulty)
        assertEquals("7:00", summary.bestTime)
        assertEquals("Best time updated for Hard.", summary.bestTimeMessage)
        assertEquals("1", summary.completedGames)
        assertEquals("1", summary.hintsUsed)
        assertEquals("0", summary.mistakes)
    }

    @Test
    fun boardProgressUsesFilledCellsOverClassicCellCount() {
        val session = SudokuSessionEngine().newSession(TestPuzzle.puzzle)

        assertEquals("${TestPuzzle.givens.count { it != 0 }}/81", formatBoardProgress(session))
    }

    private fun completedSession(
        elapsedSeconds: Long,
        hints: Int,
        mistakes: Int,
    ): SudokuSession {
        val engine = SudokuSessionEngine()
        var session = engine.newSession(TestPuzzle.puzzle)
        for (index in TestPuzzle.givens.indices) {
            if (TestPuzzle.givens[index] == 0) {
                session = engine.selectCell(session, index)
                session = engine.enterDigit(session, TestPuzzle.solution[index])
            }
        }
        return session.copy(
            status = SessionStatus.Completed,
            elapsedSeconds = elapsedSeconds,
            hintsUsed = hints,
            mistakes = mistakes,
        )
    }
}
