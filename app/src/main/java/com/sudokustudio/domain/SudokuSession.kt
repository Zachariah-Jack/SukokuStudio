package com.sudokustudio.domain

enum class SessionStatus {
    Playing,
    Paused,
    Completed,
}

data class BoardSnapshot(
    val values: List<Int>,
    val notes: List<Set<Int>>,
) {
    companion object {
        fun capture(session: SudokuSession): BoardSnapshot {
            return BoardSnapshot(
                values = session.values,
                notes = session.notes,
            )
        }
    }
}

data class SudokuSession(
    val puzzle: SudokuPuzzle,
    val values: List<Int>,
    val notes: List<Set<Int>>,
    val selectedIndex: Int?,
    val notesMode: Boolean,
    val status: SessionStatus,
    val elapsedSeconds: Long,
    val hintsUsed: Int,
    val mistakes: Int,
    val history: List<BoardSnapshot>,
    val redoStack: List<BoardSnapshot>,
) {
    init {
        require(values.size == ClassicSudokuRules.CellCount) { "Session values must contain 81 cells." }
        require(notes.size == ClassicSudokuRules.CellCount) { "Session notes must contain 81 cells." }
        require(values.all { it in 0..ClassicSudokuRules.Size }) { "Values must use digits 0..9." }
        require(notes.all { cellNotes -> cellNotes.all { it in 1..ClassicSudokuRules.Size } }) {
            "Notes must use digits 1..9."
        }
    }

    val conflicts: Set<Int>
        get() = ClassicSudokuRules.conflictingIndices(values)

    val isComplete: Boolean
        get() = status == SessionStatus.Completed

    fun isGiven(index: Int): Boolean = puzzle.isGiven(index)

    fun isMistake(index: Int): Boolean {
        val value = values[index]
        return value != 0 && value != puzzle.solution[index]
    }

    companion object {
        fun start(puzzle: SudokuPuzzle): SudokuSession {
            return SudokuSession(
                puzzle = puzzle,
                values = puzzle.givens,
                notes = List(ClassicSudokuRules.CellCount) { emptySet() },
                selectedIndex = firstPlayableIndex(puzzle),
                notesMode = false,
                status = SessionStatus.Playing,
                elapsedSeconds = 0L,
                hintsUsed = 0,
                mistakes = 0,
                history = emptyList(),
                redoStack = emptyList(),
            )
        }

        private fun firstPlayableIndex(puzzle: SudokuPuzzle): Int? {
            return puzzle.givens.indexOfFirst { it == 0 }.takeUnless { it == -1 }
        }
    }
}
