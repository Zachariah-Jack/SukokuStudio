package com.sudokustudio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class SudokuSessionCodecTest {
    @Test
    fun codecRestoresCurrentPlayableSessionState() {
        val engine = SudokuSessionEngine()
        var session = engine.newSession(TestPuzzle.puzzle)
        session = engine.selectCell(session, index = 2)
        session = engine.toggleNotesMode(session)
        session = engine.enterDigit(session, digit = 1)
        session = engine.toggleNotesMode(session)
        session = engine.enterDigit(session, digit = 4)
        session = engine.undo(session)
        session = engine.addElapsedSeconds(session, seconds = 42)

        val restored = SudokuSessionCodec.decode(SudokuSessionCodec.encode(session))

        assertNotNull(restored)
        assertEquals(session.puzzle, restored!!.puzzle)
        assertEquals(session.values, restored.values)
        assertEquals(session.notes, restored.notes)
        assertEquals(session.selectedIndex, restored.selectedIndex)
        assertEquals(session.notesMode, restored.notesMode)
        assertEquals(session.elapsedSeconds, restored.elapsedSeconds)
        assertEquals(session.history, restored.history)
        assertEquals(session.redoStack, restored.redoStack)
    }
}
