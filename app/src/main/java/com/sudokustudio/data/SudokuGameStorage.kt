package com.sudokustudio.data

import android.content.Context
import androidx.core.content.edit
import com.sudokustudio.domain.SudokuDifficulty
import com.sudokustudio.domain.SudokuSession
import com.sudokustudio.domain.SudokuSessionCodec

class SudokuGameStorage(context: Context) {
    private val preferences = context.getSharedPreferences(PreferencesName, Context.MODE_PRIVATE)

    fun loadSession(): SudokuSession? {
        return preferences.getString(KeySession, null)
            ?.let(SudokuSessionCodec::decode)
    }

    fun saveSession(session: SudokuSession) {
        preferences.edit {
            putString(KeySession, SudokuSessionCodec.encode(session))
        }
    }

    fun loadPreferredDifficulty(): SudokuDifficulty {
        val raw = preferences.getString(KeyPreferredDifficulty, null) ?: return SudokuDifficulty.Easy
        return runCatching { SudokuDifficulty.valueOf(raw) }.getOrDefault(SudokuDifficulty.Easy)
    }

    fun savePreferredDifficulty(difficulty: SudokuDifficulty) {
        preferences.edit {
            putString(KeyPreferredDifficulty, difficulty.name)
        }
    }

    fun loadStats(): PlayerStats {
        return preferences.getString(KeyStats, null)
            ?.let(PlayerStatsCodec::decode)
            ?: PlayerStats()
    }

    fun saveStats(stats: PlayerStats) {
        preferences.edit {
            putString(KeyStats, PlayerStatsCodec.encode(stats))
        }
    }

    fun loadPlayPreferences(): PlayPreferences {
        return preferences.getString(KeyPlayPreferences, null)
            ?.let(PlayPreferencesCodec::decode)
            ?: PlayPreferences()
    }

    fun savePlayPreferences(playPreferences: PlayPreferences) {
        preferences.edit {
            putString(KeyPlayPreferences, PlayPreferencesCodec.encode(playPreferences))
        }
    }

    private companion object {
        const val PreferencesName = "sudoku_studio"
        const val KeySession = "active_session"
        const val KeyPreferredDifficulty = "preferred_difficulty"
        const val KeyStats = "player_stats"
        const val KeyPlayPreferences = "play_preferences"
    }
}
