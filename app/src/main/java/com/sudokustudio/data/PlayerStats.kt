package com.sudokustudio.data

import com.sudokustudio.domain.SessionStatus
import com.sudokustudio.domain.SudokuDifficulty
import com.sudokustudio.domain.SudokuSession

data class DifficultyStats(
    val completedGames: Int = 0,
    val bestTimeSeconds: Long? = null,
    val lastTimeSeconds: Long? = null,
    val totalHintsUsed: Int = 0,
    val totalMistakes: Int = 0,
) {
    fun recordCompletion(session: SudokuSession): DifficultyStats {
        val elapsed = session.elapsedSeconds
        return copy(
            completedGames = completedGames + 1,
            bestTimeSeconds = bestTimeSeconds?.coerceAtMost(elapsed) ?: elapsed,
            lastTimeSeconds = elapsed,
            totalHintsUsed = totalHintsUsed + session.hintsUsed,
            totalMistakes = totalMistakes + session.mistakes,
        )
    }
}

data class PlayerStats(
    val byDifficulty: Map<SudokuDifficulty, DifficultyStats> = emptyMap(),
) {
    val totalCompletedGames: Int
        get() = byDifficulty.values.sumOf { it.completedGames }

    fun statsFor(difficulty: SudokuDifficulty): DifficultyStats {
        return byDifficulty[difficulty] ?: DifficultyStats()
    }

    fun recordCompletion(session: SudokuSession): PlayerStats {
        if (session.status != SessionStatus.Completed) return this
        val difficulty = session.puzzle.difficulty
        return copy(
            byDifficulty = byDifficulty + (difficulty to statsFor(difficulty).recordCompletion(session)),
        )
    }
}

object PlayerStatsCodec {
    fun encode(stats: PlayerStats): String {
        return stats.byDifficulty.entries
            .sortedBy { it.key.ordinal }
            .joinToString(separator = "|") { (difficulty, difficultyStats) ->
                listOf(
                    difficulty.name,
                    difficultyStats.completedGames.toString(),
                    difficultyStats.bestTimeSeconds?.toString() ?: MissingTime,
                    difficultyStats.lastTimeSeconds?.toString() ?: MissingTime,
                    difficultyStats.totalHintsUsed.toString(),
                    difficultyStats.totalMistakes.toString(),
                ).joinToString(separator = ",")
            }
    }

    fun decode(raw: String): PlayerStats? {
        if (raw.isBlank()) return PlayerStats()
        return runCatching {
            val entries = raw.split("|").associate { encodedDifficulty ->
                val parts = encodedDifficulty.split(",")
                require(parts.size == 6) { "Stats entry must contain six fields." }
                val difficulty = SudokuDifficulty.valueOf(parts[0])
                difficulty to DifficultyStats(
                    completedGames = parts[1].toInt(),
                    bestTimeSeconds = parts[2].decodeTime(),
                    lastTimeSeconds = parts[3].decodeTime(),
                    totalHintsUsed = parts[4].toInt(),
                    totalMistakes = parts[5].toInt(),
                )
            }
            PlayerStats(entries)
        }.getOrNull()
    }

    private fun String.decodeTime(): Long? = takeUnless { it == MissingTime }?.toLong()

    private const val MissingTime = "-"
}
