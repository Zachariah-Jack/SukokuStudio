package com.sudokustudio.data

import com.sudokustudio.domain.SessionStatus
import com.sudokustudio.domain.SudokuDifficulty
import com.sudokustudio.domain.SudokuSession
import com.sudokustudio.domain.SudokuSessionEngine
import com.sudokustudio.domain.TestPuzzle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class PlayerStatsTest {
    @Test
    fun completionUpdatesDifficultyStatsAndBestTime() {
        val slow = completedSession(elapsedSeconds = 600, hints = 2, mistakes = 3)
        val fast = completedSession(elapsedSeconds = 420, hints = 1, mistakes = 0)

        val stats = PlayerStats()
            .recordCompletion(slow)
            .recordCompletion(fast)

        val hardStats = stats.statsFor(SudokuDifficulty.Hard)
        assertEquals(2, hardStats.completedGames)
        assertEquals(420L, hardStats.bestTimeSeconds)
        assertEquals(420L, hardStats.lastTimeSeconds)
        assertEquals(3, hardStats.totalHintsUsed)
        assertEquals(3, hardStats.totalMistakes)
        assertEquals(2, stats.totalCompletedGames)
    }

    @Test
    fun statsCodecRoundTripsAllDifficultyBuckets() {
        val stats = PlayerStats()
            .recordCompletion(completedSession(elapsedSeconds = 300, hints = 0, mistakes = 1))

        val restored = PlayerStatsCodec.decode(PlayerStatsCodec.encode(stats))

        assertNotNull(restored)
        assertEquals(stats, restored)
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
