package com.sudokustudio.ui

import com.sudokustudio.data.PlayPreferences
import com.sudokustudio.data.PlayerStats
import com.sudokustudio.domain.SudokuDifficulty
import com.sudokustudio.domain.SudokuSession

data class SudokuUiState(
    val session: SudokuSession? = null,
    val savedSession: SudokuSession? = null,
    val selectedDifficulty: SudokuDifficulty = SudokuDifficulty.Easy,
    val stats: PlayerStats = PlayerStats(),
    val playPreferences: PlayPreferences = PlayPreferences(),
    val isGenerating: Boolean = false,
    val generationError: String? = null,
    val showNewGameDialog: Boolean = false,
    val showReplaceGameDialog: Boolean = false,
    val showPreferencesDialog: Boolean = false,
    val showHelpDialog: Boolean = false,
    val showCompletionDialog: Boolean = false,
    val pendingDifficulty: SudokuDifficulty? = null,
    val feedbackMessage: String? = null,
)
