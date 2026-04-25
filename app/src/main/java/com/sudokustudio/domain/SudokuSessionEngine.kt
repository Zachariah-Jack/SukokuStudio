package com.sudokustudio.domain

class SudokuSessionEngine(
    private val rules: SudokuRuleSet = ClassicSudokuRules,
) {
    fun newSession(puzzle: SudokuPuzzle): SudokuSession = SudokuSession.start(puzzle)

    fun selectCell(session: SudokuSession, index: Int): SudokuSession {
        require(index in 0 until rules.cellCount) { "Cell index must be in 0..80." }
        return session.copy(selectedIndex = index)
    }

    fun toggleNotesMode(session: SudokuSession): SudokuSession {
        if (session.status != SessionStatus.Playing) return session
        return session.copy(notesMode = !session.notesMode)
    }

    fun enterDigit(session: SudokuSession, digit: Int): SudokuSession {
        require(digit in 1..rules.size) { "Sudoku digit must be in 1..9." }
        if (session.status != SessionStatus.Playing) return session

        val index = session.selectedIndex ?: return session
        if (session.isGiven(index)) return session

        return if (session.notesMode) {
            toggleNote(session, index, digit)
        } else {
            setValue(session, index, digit)
        }
    }

    fun erase(session: SudokuSession): SudokuSession {
        if (session.status != SessionStatus.Playing) return session
        val index = session.selectedIndex ?: return session
        if (session.isGiven(index)) return session
        if (session.values[index] == 0 && session.notes[index].isEmpty()) return session

        val remembered = remember(session)
        return remembered
            .copy(
                values = remembered.values.updated(index, 0),
                notes = remembered.notes.updated(index, emptySet()),
            )
            .withWinStatus()
    }

    fun hint(session: SudokuSession): SudokuSession {
        if (session.status != SessionStatus.Playing) return session

        val targetIndex = session.selectedIndex
            ?.takeIf { !session.isGiven(it) && session.values[it] != session.puzzle.solution[it] }
            ?: session.values.indices.firstOrNull { index ->
                !session.isGiven(index) && session.values[index] != session.puzzle.solution[index]
            }
            ?: return session

        val remembered = remember(session)
        val value = remembered.puzzle.solution[targetIndex]
        val values = remembered.values.updated(targetIndex, value)
        val notes = remembered.notes
            .updated(targetIndex, emptySet())
            .removePeerNotes(targetIndex, value)

        return remembered
            .copy(
                values = values,
                notes = notes,
                selectedIndex = targetIndex,
                hintsUsed = remembered.hintsUsed + 1,
            )
            .withWinStatus()
    }

    fun restart(session: SudokuSession): SudokuSession {
        return SudokuSession.start(session.puzzle).copy(
            selectedIndex = session.selectedIndex?.takeIf { !session.isGiven(it) }
                ?: SudokuSession.start(session.puzzle).selectedIndex,
            notesMode = session.notesMode,
        )
    }

    fun pause(session: SudokuSession): SudokuSession {
        return if (session.status == SessionStatus.Playing) {
            session.copy(status = SessionStatus.Paused)
        } else {
            session
        }
    }

    fun resume(session: SudokuSession): SudokuSession {
        return if (session.status == SessionStatus.Paused) {
            session.copy(status = SessionStatus.Playing)
        } else {
            session
        }
    }

    fun addElapsedSeconds(session: SudokuSession, seconds: Long = 1L): SudokuSession {
        if (seconds <= 0 || session.status != SessionStatus.Playing) return session
        return session.copy(elapsedSeconds = session.elapsedSeconds + seconds)
    }

    fun undo(session: SudokuSession): SudokuSession {
        if (session.status != SessionStatus.Playing) return session
        val previous = session.history.lastOrNull() ?: return session
        val current = BoardSnapshot.capture(session)
        return session
            .copy(
                values = previous.values,
                notes = previous.notes,
                history = session.history.dropLast(1),
                redoStack = session.redoStack + current,
            )
            .withWinStatus()
    }

    fun redo(session: SudokuSession): SudokuSession {
        if (session.status != SessionStatus.Playing) return session
        val next = session.redoStack.lastOrNull() ?: return session
        val current = BoardSnapshot.capture(session)
        return session
            .copy(
                values = next.values,
                notes = next.notes,
                history = (session.history + current).takeLast(MaxHistorySize),
                redoStack = session.redoStack.dropLast(1),
            )
            .withWinStatus()
    }

    private fun toggleNote(session: SudokuSession, index: Int, digit: Int): SudokuSession {
        if (session.values[index] != 0) return session
        val currentNotes = session.notes[index]
        val nextNotes = if (digit in currentNotes) currentNotes - digit else currentNotes + digit
        if (nextNotes == currentNotes) return session

        val remembered = remember(session)
        return remembered.copy(notes = remembered.notes.updated(index, nextNotes))
    }

    private fun setValue(session: SudokuSession, index: Int, digit: Int): SudokuSession {
        if (session.values[index] == digit && session.notes[index].isEmpty()) return session

        val remembered = remember(session)
        val values = remembered.values.updated(index, digit)
        val notes = remembered.notes
            .updated(index, emptySet())
            .removePeerNotes(index, digit)

        return remembered
            .copy(
                values = values,
                notes = notes,
                mistakes = remembered.mistakes + if (digit != remembered.puzzle.solution[index]) 1 else 0,
            )
            .withWinStatus()
    }

    private fun remember(session: SudokuSession): SudokuSession {
        return session.copy(
            history = (session.history + BoardSnapshot.capture(session)).takeLast(MaxHistorySize),
            redoStack = emptyList(),
        )
    }

    private fun SudokuSession.withWinStatus(): SudokuSession {
        return when {
            values == puzzle.solution -> copy(status = SessionStatus.Completed)
            status == SessionStatus.Completed -> copy(status = SessionStatus.Playing)
            else -> this
        }
    }

    private fun <T> List<T>.updated(index: Int, value: T): List<T> {
        return toMutableList().also { it[index] = value }
    }

    private fun List<Set<Int>>.removePeerNotes(index: Int, digit: Int): List<Set<Int>> {
        val peers = rules.peers(index)
        return mapIndexed { noteIndex, cellNotes ->
            if (noteIndex in peers) cellNotes - digit else cellNotes
        }
    }

    private companion object {
        const val MaxHistorySize = 200
    }
}
