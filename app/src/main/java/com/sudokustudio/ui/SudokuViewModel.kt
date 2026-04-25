package com.sudokustudio.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sudokustudio.data.PlayPreferences
import com.sudokustudio.data.SudokuGameStorage
import com.sudokustudio.domain.ClassicPuzzleGenerator
import com.sudokustudio.domain.CellCoordinate
import com.sudokustudio.domain.PuzzleGenerationException
import com.sudokustudio.domain.SessionStatus
import com.sudokustudio.domain.SudokuDifficulty
import com.sudokustudio.domain.SudokuSession
import com.sudokustudio.domain.SudokuSessionEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SudokuViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = SudokuGameStorage(application.applicationContext)
    private val generator = ClassicPuzzleGenerator()
    private val engine = SudokuSessionEngine()
    private val restoredSession = storage.loadSession()

    var uiState by mutableStateOf(
        SudokuUiState(
            savedSession = restoredSession,
            selectedDifficulty = restoredSession?.puzzle?.difficulty ?: storage.loadPreferredDifficulty(),
            stats = storage.loadStats(),
            playPreferences = storage.loadPlayPreferences(),
        )
    )
        private set

    fun continueSavedGame() {
        val saved = uiState.savedSession ?: storage.loadSession() ?: return
        uiState = uiState.copy(
            session = saved,
            savedSession = saved,
            selectedDifficulty = saved.puzzle.difficulty,
            showNewGameDialog = false,
            showReplaceGameDialog = false,
            showPreferencesDialog = false,
            showHelpDialog = false,
            showCompletionDialog = false,
            pendingDifficulty = null,
            generationError = null,
        )
    }

    fun openNewGameDialog() {
        uiState = uiState.copy(
            showNewGameDialog = true,
            showReplaceGameDialog = false,
            showPreferencesDialog = false,
            showHelpDialog = false,
            showCompletionDialog = false,
            pendingDifficulty = null,
            generationError = null,
        )
    }

    fun closeNewGameDialog() {
        uiState = uiState.copy(
            showNewGameDialog = false,
            generationError = null,
        )
    }

    fun requestNewGame(difficulty: SudokuDifficulty) {
        if (hasUnfinishedPuzzle()) {
            uiState = uiState.copy(
                selectedDifficulty = difficulty,
                pendingDifficulty = difficulty,
                showNewGameDialog = false,
                showReplaceGameDialog = true,
                showHelpDialog = false,
                showCompletionDialog = false,
                generationError = null,
            )
        } else {
            startNewGame(difficulty)
        }
    }

    fun confirmPendingNewGame() {
        val difficulty = uiState.pendingDifficulty ?: uiState.selectedDifficulty
        startNewGame(difficulty)
    }

    fun cancelPendingNewGame() {
        uiState = uiState.copy(
            showReplaceGameDialog = false,
            pendingDifficulty = null,
        )
    }

    fun openHelpDialog() {
        uiState = uiState.copy(
            showHelpDialog = true,
            showNewGameDialog = false,
            showReplaceGameDialog = false,
            showPreferencesDialog = false,
        )
    }

    fun closeHelpDialog() {
        uiState = uiState.copy(showHelpDialog = false)
    }

    fun openPreferencesDialog() {
        uiState = uiState.copy(
            showPreferencesDialog = true,
            showNewGameDialog = false,
            showReplaceGameDialog = false,
            showHelpDialog = false,
        )
    }

    fun closePreferencesDialog() {
        uiState = uiState.copy(showPreferencesDialog = false)
    }

    fun updatePlayPreferences(playPreferences: PlayPreferences) {
        storage.savePlayPreferences(playPreferences)
        uiState = uiState.copy(playPreferences = playPreferences)
    }

    private fun startNewGame(difficulty: SudokuDifficulty) {
        if (uiState.isGenerating) return

        storage.savePreferredDifficulty(difficulty)
        uiState = uiState.copy(
            selectedDifficulty = difficulty,
            isGenerating = true,
            generationError = null,
            showNewGameDialog = false,
            showReplaceGameDialog = false,
            showPreferencesDialog = false,
            showHelpDialog = false,
            showCompletionDialog = false,
            pendingDifficulty = null,
            feedbackMessage = null,
        )

        viewModelScope.launch {
            val result = runCatching {
                withContext(Dispatchers.Default) {
                    generator.generate(difficulty)
                }
            }

            result
                .onSuccess { puzzle ->
                    val session = engine.newSession(puzzle)
                    storage.saveSession(session)
                    uiState = uiState.copy(
                        session = session,
                        savedSession = session,
                        isGenerating = false,
                        generationError = null,
                        showCompletionDialog = false,
                    )
                }
                .onFailure { throwable ->
                    val message = when (throwable) {
                        is PuzzleGenerationException ->
                            "Could not prepare a unique ${difficulty.label} puzzle. Try again."
                        else ->
                            "Could not prepare a puzzle right now. Try again."
                    }
                    uiState = uiState.copy(
                        selectedDifficulty = difficulty,
                        isGenerating = false,
                        showNewGameDialog = true,
                        showReplaceGameDialog = false,
                        showCompletionDialog = false,
                        generationError = message,
                        feedbackMessage = message,
                    )
                }
        }
    }

    fun selectCell(index: Int) {
        updateSession { engine.selectCell(it, index) }
    }

    fun enterDigit(digit: Int) {
        val current = uiState.session ?: return
        val index = current.selectedIndex
        if (current.status != SessionStatus.Playing) return
        if (index == null) {
            showFeedback("Select a cell before entering a number.")
            return
        }
        if (current.isGiven(index)) {
            showFeedback("Given clues are fixed.")
            return
        }

        val hadNote = digit in current.notes[index]
        val next = engine.enterDigit(current, digit)
        val feedback = when {
            next == current -> null
            current.notesMode && hadNote -> "Removed note $digit."
            current.notesMode -> "Added note $digit."
            uiState.playPreferences.showMistakes && digit != current.puzzle.solution[index] ->
                "Check row, column, and box for $digit."
            else -> null
        }
        commitSession(current, next, feedback)
    }

    fun erase() {
        val current = uiState.session ?: return
        val index = current.selectedIndex
        if (current.status != SessionStatus.Playing) return
        if (index == null) {
            showFeedback("Select a cell before erasing.")
            return
        }
        if (current.isGiven(index)) {
            showFeedback("Given clues cannot be erased.")
            return
        }
        if (current.values[index] == 0 && current.notes[index].isEmpty()) {
            showFeedback("That cell is already empty.")
            return
        }
        commitSession(current, engine.erase(current), "Cell cleared.")
    }

    fun toggleNotesMode() {
        val current = uiState.session ?: return
        if (current.status != SessionStatus.Playing) return
        val next = engine.toggleNotesMode(current)
        commitSession(current, next, if (next.notesMode) "Notes mode on." else "Notes mode off.")
    }

    fun undo() {
        val current = uiState.session ?: return
        if (current.status != SessionStatus.Playing) return
        if (current.history.isEmpty()) {
            showFeedback("Nothing to undo.")
            return
        }
        commitSession(current, engine.undo(current), "Undid last move.")
    }

    fun redo() {
        val current = uiState.session ?: return
        if (current.status != SessionStatus.Playing) return
        if (current.redoStack.isEmpty()) {
            showFeedback("Nothing to redo.")
            return
        }
        commitSession(current, engine.redo(current), "Redid move.")
    }

    fun hint() {
        val current = uiState.session ?: return
        if (current.status != SessionStatus.Playing) {
            showFeedback("Resume the puzzle before using a hint.")
            return
        }
        val next = engine.hint(current)
        if (next == current) {
            showFeedback("No hint needed.")
            return
        }
        val target = next.selectedIndex
        val message = if (target != null) {
            "Hint filled ${target.cellName()} with ${next.values[target]}."
        } else {
            "Hint filled a cell."
        }
        commitSession(current, next, message)
    }

    fun restart() {
        updateSession(feedbackMessage = "Puzzle restarted.") { engine.restart(it) }
    }

    fun pause() {
        updateSession { engine.pause(it) }
    }

    fun resume() {
        updateSession { engine.resume(it) }
    }

    fun tickTimer() {
        updateSession { engine.addElapsedSeconds(it) }
    }

    fun dismissCompletionDialog() {
        uiState = uiState.copy(showCompletionDialog = false)
    }

    fun clearFeedback() {
        uiState = uiState.copy(feedbackMessage = null)
    }

    fun onAppBackgrounded() {
        if (uiState.playPreferences.pauseOnBackground) {
            updateSession { engine.pause(it) }
        } else {
            persistNow()
        }
    }

    fun persistNow() {
        (uiState.session ?: uiState.savedSession)?.let(storage::saveSession)
    }

    override fun onCleared() {
        persistNow()
        super.onCleared()
    }

    private fun updateSession(
        feedbackMessage: String? = null,
        transform: (SudokuSession) -> SudokuSession,
    ) {
        val current = uiState.session ?: return
        val next = transform(current)
        commitSession(current, next, feedbackMessage)
    }

    private fun commitSession(
        current: SudokuSession,
        next: SudokuSession,
        feedbackMessage: String? = null,
    ) {
        val justCompleted = current.status != SessionStatus.Completed && next.status == SessionStatus.Completed
        val stats = if (justCompleted) {
            uiState.stats.recordCompletion(next).also(storage::saveStats)
        } else {
            uiState.stats
        }
        storage.saveSession(next)
        uiState = uiState.copy(
            session = next,
            savedSession = next,
            stats = stats,
            showCompletionDialog = uiState.showCompletionDialog || justCompleted,
            feedbackMessage = feedbackMessage ?: uiState.feedbackMessage,
        )
    }

    private fun showFeedback(message: String) {
        uiState = uiState.copy(feedbackMessage = message)
    }

    private fun hasUnfinishedPuzzle(): Boolean {
        val activeOrSaved = uiState.session ?: uiState.savedSession
        return activeOrSaved != null && activeOrSaved.status != SessionStatus.Completed
    }

    private fun Int.cellName(): String {
        val coordinate = CellCoordinate.fromIndex(this)
        return "R${coordinate.row + 1}C${coordinate.column + 1}"
    }
}
