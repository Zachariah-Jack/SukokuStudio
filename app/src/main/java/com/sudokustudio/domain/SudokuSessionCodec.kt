package com.sudokustudio.domain

object SudokuSessionCodec {
    fun encode(session: SudokuSession): String {
        return listOf(
            Version2,
            session.puzzle.id,
            session.puzzle.difficulty.name,
            session.puzzle.ruleSetId,
            encodeValues(session.puzzle.givens),
            encodeValues(session.puzzle.solution),
            encodeValues(session.values),
            encodeNotes(session.notes),
            session.selectedIndex?.toString() ?: "-1",
            session.notesMode.toString(),
            session.status.name,
            session.elapsedSeconds.toString(),
            session.hintsUsed.toString(),
            session.mistakes.toString(),
            encodeSnapshots(session.history),
            encodeSnapshots(session.redoStack),
        ).joinToString(separator = "|")
    }

    fun decode(raw: String): SudokuSession? {
        val parts = raw.split("|")
        if (parts.isEmpty()) return null

        return runCatching {
            val version = parts[0]
            if (version != Version1 && version != Version2) return null
            if (version == Version1 && parts.size != 14) return null
            if (version == Version2 && parts.size != 16) return null

            val puzzle = SudokuPuzzle(
                id = parts[1],
                difficulty = SudokuDifficulty.valueOf(parts[2]),
                ruleSetId = parts[3],
                givens = decodeValues(parts[4]),
                solution = decodeValues(parts[5]),
            )
            SudokuSession(
                puzzle = puzzle,
                values = decodeValues(parts[6]),
                notes = decodeNotes(parts[7]),
                selectedIndex = parts[8].toInt().takeUnless { it == -1 },
                notesMode = parts[9].toBooleanStrict(),
                status = SessionStatus.valueOf(parts[10]),
                elapsedSeconds = parts[11].toLong(),
                hintsUsed = parts[12].toInt(),
                mistakes = parts[13].toInt(),
                history = if (version == Version2) decodeSnapshots(parts[14]) else emptyList(),
                redoStack = if (version == Version2) decodeSnapshots(parts[15]) else emptyList(),
            )
        }.getOrNull()
    }

    private fun encodeValues(values: List<Int>): String = values.joinToString(separator = "")

    private fun decodeValues(raw: String): List<Int> {
        require(raw.length == ClassicSudokuRules.CellCount) { "Encoded board must contain 81 digits." }
        return raw.map { char ->
            require(char in '0'..'9') { "Encoded board contains a non-digit." }
            char.digitToInt()
        }
    }

    private fun encodeNotes(notes: List<Set<Int>>): String {
        return notes.joinToString(separator = ",") { cellNotes ->
            cellNotes.fold(0) { mask, digit -> mask or (1 shl (digit - 1)) }.toString()
        }
    }

    private fun decodeNotes(raw: String): List<Set<Int>> {
        val masks = raw.split(",")
        require(masks.size == ClassicSudokuRules.CellCount) { "Encoded notes must contain 81 masks." }
        return masks.map { maskRaw ->
            val mask = maskRaw.toInt()
            (1..ClassicSudokuRules.Size).filterTo(mutableSetOf()) { digit ->
                mask and (1 shl (digit - 1)) != 0
            }
        }
    }

    private fun encodeSnapshots(snapshots: List<BoardSnapshot>): String {
        return snapshots.joinToString(separator = ";") { snapshot ->
            "${encodeValues(snapshot.values)}~${encodeNotes(snapshot.notes)}"
        }
    }

    private fun decodeSnapshots(raw: String): List<BoardSnapshot> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";").map { encodedSnapshot ->
            val snapshotParts = encodedSnapshot.split("~", limit = 2)
            require(snapshotParts.size == 2) { "Encoded snapshot must contain values and notes." }
            BoardSnapshot(
                values = decodeValues(snapshotParts[0]),
                notes = decodeNotes(snapshotParts[1]),
            )
        }
    }

    private const val Version1 = "sudoku-session-v1"
    private const val Version2 = "sudoku-session-v2"
}
