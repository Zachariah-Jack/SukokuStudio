package com.sudokustudio.ui

import com.sudokustudio.data.PlayerStats
import com.sudokustudio.domain.ClassicSudokuRules
import com.sudokustudio.domain.SudokuDifficulty
import com.sudokustudio.domain.SudokuSession
import java.util.Locale

data class DifficultyStatsSummary(
    val completedGames: String,
    val bestTime: String,
    val lastTime: String,
    val averageHints: String,
    val emptyMessage: String?,
)

data class CompletionSummary(
    val title: String,
    val subtitle: String,
    val time: String,
    val difficulty: String,
    val bestTime: String,
    val bestTimeMessage: String,
    val completedGames: String,
    val hintsUsed: String,
    val mistakes: String,
)

fun formatElapsedTime(totalSeconds: Long): String {
    val safeSeconds = totalSeconds.coerceAtLeast(0)
    val hours = safeSeconds / 3600
    val minutes = (safeSeconds % 3600) / 60
    val seconds = safeSeconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}

fun formatBestTime(seconds: Long?): String = seconds?.let(::formatElapsedTime) ?: "No record"

fun formatBoardProgress(session: SudokuSession): String {
    val filled = session.values.count { it != 0 }
    return "$filled/${ClassicSudokuRules.CellCount}"
}

fun difficultyStatsSummary(
    stats: PlayerStats,
    difficulty: SudokuDifficulty,
): DifficultyStatsSummary {
    val difficultyStats = stats.statsFor(difficulty)
    val completedGames = difficultyStats.completedGames
    return DifficultyStatsSummary(
        completedGames = completedGames.toString(),
        bestTime = formatBestTime(difficultyStats.bestTimeSeconds),
        lastTime = difficultyStats.lastTimeSeconds?.let(::formatElapsedTime) ?: "Not played",
        averageHints = if (completedGames == 0) {
            "-"
        } else {
            "%.1f".format(Locale.US, difficultyStats.totalHintsUsed.toDouble() / completedGames)
        },
        emptyMessage = if (completedGames == 0) {
            "Finish a ${difficulty.label} puzzle to start this record."
        } else {
            null
        },
    )
}

fun completionSummary(
    session: SudokuSession,
    stats: PlayerStats,
): CompletionSummary {
    val difficulty = session.puzzle.difficulty
    val difficultyStats = stats.statsFor(difficulty)
    val bestTime = formatBestTime(difficultyStats.bestTimeSeconds)
    val bestTimeMessage = if (difficultyStats.bestTimeSeconds == session.elapsedSeconds) {
        "Best time updated for ${difficulty.label}."
    } else {
        "Best ${difficulty.label} time remains $bestTime."
    }
    return CompletionSummary(
        title = "Puzzle complete",
        subtitle = "${difficulty.label} solved in ${formatElapsedTime(session.elapsedSeconds)}",
        time = formatElapsedTime(session.elapsedSeconds),
        difficulty = difficulty.label,
        bestTime = bestTime,
        bestTimeMessage = bestTimeMessage,
        completedGames = difficultyStats.completedGames.toString(),
        hintsUsed = session.hintsUsed.toString(),
        mistakes = session.mistakes.toString(),
    )
}
