package com.sudokustudio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SudokuSessionEngineTest {
    private val engine = SudokuSessionEngine()

    @Test
    fun fixedCellsAreProtected() {
        val session = engine
            .newSession(TestPuzzle.puzzle)
            .let { engine.selectCell(it, index = 0) }
            .let { engine.enterDigit(it, digit = 1) }
            .let { engine.erase(it) }

        assertEquals(5, session.values[0])
        assertTrue(session.history.isEmpty())
    }

    @Test
    fun notesToggleOnlyOnEditableEmptyCells() {
        var session = engine.newSession(TestPuzzle.puzzle)
        session = engine.selectCell(session, index = 2)
        session = engine.toggleNotesMode(session)
        session = engine.enterDigit(session, digit = 1)

        assertEquals(setOf(1), session.notes[2])

        session = engine.enterDigit(session, digit = 1)
        assertTrue(session.notes[2].isEmpty())

        session = engine.selectCell(session, index = 0)
        session = engine.enterDigit(session, digit = 2)
        assertTrue(session.notes[0].isEmpty())
        assertEquals(5, session.values[0])
    }

    @Test
    fun undoAndRedoRestoreBoardSnapshots() {
        var session = engine.newSession(TestPuzzle.puzzle)
        session = engine.selectCell(session, index = 2)
        session = engine.enterDigit(session, digit = 4)

        assertEquals(4, session.values[2])

        session = engine.undo(session)
        assertEquals(0, session.values[2])

        session = engine.redo(session)
        assertEquals(4, session.values[2])

        session = engine.undo(session)
        session = engine.enterDigit(session, digit = 5)
        session = engine.redo(session)

        assertEquals(5, session.values[2])
        assertTrue(session.redoStack.isEmpty())
    }

    @Test
    fun hintRestartAndWinDetectionWork() {
        var session = engine.newSession(TestPuzzle.puzzle)
        session = engine.selectCell(session, index = 2)
        session = engine.hint(session)

        assertEquals(4, session.values[2])
        assertEquals(1, session.hintsUsed)

        session = engine.restart(session)
        assertEquals(TestPuzzle.givens, session.values)
        assertEquals(0, session.hintsUsed)
        assertEquals(SessionStatus.Playing, session.status)

        for (index in TestPuzzle.givens.indices) {
            if (TestPuzzle.givens[index] == 0) {
                session = engine.selectCell(session, index)
                session = engine.enterDigit(session, TestPuzzle.solution[index])
            }
        }

        assertEquals(TestPuzzle.solution, session.values)
        assertEquals(SessionStatus.Completed, session.status)
        assertFalse(session.conflicts.isNotEmpty())
    }

    @Test
    fun hintTargetsIncorrectSelectedCellAndCleansRelatedNotes() {
        var session = engine.newSession(TestPuzzle.puzzle)
        session = engine.selectCell(session, index = 2)
        session = engine.toggleNotesMode(session)
        session = engine.enterDigit(session, digit = 4)
        session = engine.selectCell(session, index = 3)
        session = engine.enterDigit(session, digit = 4)
        session = engine.toggleNotesMode(session)
        session = engine.selectCell(session, index = 2)
        session = engine.enterDigit(session, digit = 5)

        val historySizeBeforeHint = session.history.size
        session = engine.hint(session)

        assertEquals(4, session.values[2])
        assertTrue(session.notes[2].isEmpty())
        assertFalse(4 in session.notes[3])
        assertEquals(1, session.hintsUsed)
        assertTrue(session.history.size > historySizeBeforeHint)
        assertTrue(session.redoStack.isEmpty())
    }

    @Test
    fun hintFallsBackFromGivenSelectionToEditableCell() {
        var session = engine.newSession(TestPuzzle.puzzle)
        session = engine.selectCell(session, index = 0)
        session = engine.hint(session)

        assertEquals(4, session.values[2])
        assertEquals(2, session.selectedIndex)
        assertEquals(1, session.hintsUsed)
    }

    @Test
    fun eraseClearsNotesAndUndoRestoresThem() {
        var session = engine.newSession(TestPuzzle.puzzle)
        session = engine.selectCell(session, index = 2)
        session = engine.toggleNotesMode(session)
        session = engine.enterDigit(session, digit = 1)
        session = engine.enterDigit(session, digit = 2)

        session = engine.erase(session)
        assertTrue(session.notes[2].isEmpty())

        session = engine.undo(session)
        assertEquals(setOf(1, 2), session.notes[2])
    }

    @Test
    fun pausedAndCompletedSessionsGuardPlayerMutations() {
        var session = engine.newSession(TestPuzzle.puzzle)
        session = engine.selectCell(session, index = 2)
        session = engine.enterDigit(session, digit = 4)
        val paused = engine.pause(session)

        assertEquals(paused, engine.enterDigit(paused, digit = 5))
        assertEquals(paused, engine.erase(paused))
        assertEquals(paused, engine.hint(paused))
        assertEquals(paused, engine.toggleNotesMode(paused))
        assertEquals(paused, engine.undo(paused))
        assertEquals(paused, engine.redo(paused))

        var completed = engine.resume(paused)
        for (index in TestPuzzle.givens.indices) {
            if (TestPuzzle.givens[index] == 0) {
                completed = engine.selectCell(completed, index)
                completed = engine.enterDigit(completed, TestPuzzle.solution[index])
            }
        }

        assertEquals(SessionStatus.Completed, completed.status)
        assertEquals(completed, engine.erase(completed))
        assertEquals(completed, engine.hint(completed))
        assertEquals(completed, engine.toggleNotesMode(completed))
        assertEquals(completed, engine.undo(completed))
        assertEquals(completed, engine.redo(completed))
    }

    @Test
    fun pauseResumeAndElapsedTimeAreExplicitSessionState() {
        var session = engine.newSession(TestPuzzle.puzzle)
        session = engine.addElapsedSeconds(session, 3)
        session = engine.pause(session)
        session = engine.addElapsedSeconds(session, 5)

        assertEquals(3, session.elapsedSeconds)
        assertEquals(SessionStatus.Paused, session.status)

        session = engine.resume(session)
        session = engine.addElapsedSeconds(session, 2)

        assertEquals(5, session.elapsedSeconds)
        assertEquals(SessionStatus.Playing, session.status)
    }
}
