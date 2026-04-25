package com.sudokustudio.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sudokustudio.data.PlayPreferences
import com.sudokustudio.data.PlayerStats
import com.sudokustudio.domain.ClassicSudokuRules
import com.sudokustudio.domain.SessionStatus
import com.sudokustudio.domain.SudokuDifficulty
import com.sudokustudio.domain.SudokuPuzzle
import com.sudokustudio.domain.SudokuSession
import com.sudokustudio.domain.SudokuSessionEngine
import com.sudokustudio.ui.theme.SudokuStudioTheme
import kotlinx.coroutines.delay

@Composable
fun SudokuStudioApp(viewModel: SudokuViewModel) {
    val state = viewModel.uiState
    val session = state.session
    val modalOpen = state.showNewGameDialog ||
        state.showReplaceGameDialog ||
        state.showPreferencesDialog ||
        state.showHelpDialog ||
        state.showCompletionDialog ||
        state.isGenerating

    LaunchedEffect(session?.puzzle?.id, session?.status) {
        if (session?.status == SessionStatus.Playing) {
            while (true) {
                delay(1_000)
                viewModel.tickTimer()
            }
        }
    }

    BackHandler(enabled = session?.status == SessionStatus.Playing && !modalOpen) {
        viewModel.pause()
    }
    BackHandler(enabled = session?.status == SessionStatus.Paused && !modalOpen) {
        viewModel.resume()
    }
    BackHandler(enabled = state.showCompletionDialog) {
        viewModel.dismissCompletionDialog()
    }
    BackHandler(enabled = state.showPreferencesDialog) {
        viewModel.closePreferencesDialog()
    }
    BackHandler(enabled = state.showHelpDialog) {
        viewModel.closeHelpDialog()
    }
    BackHandler(enabled = state.showReplaceGameDialog) {
        viewModel.cancelPendingNewGame()
    }
    BackHandler(enabled = state.showNewGameDialog) {
        viewModel.closeNewGameDialog()
    }

    SudokuBackground {
        if (session == null) {
            HomeScreen(
                savedSession = state.savedSession,
                selectedDifficulty = state.selectedDifficulty,
                stats = state.stats,
                isGenerating = state.isGenerating,
                generationError = state.generationError,
                onContinue = viewModel::continueSavedGame,
                onNewGame = viewModel::openNewGameDialog,
                onDifficultySelected = viewModel::requestNewGame,
                onPreferences = viewModel::openPreferencesDialog,
                onHelp = viewModel::openHelpDialog,
            )
        } else {
            GameScreen(
                session = session,
                stats = state.stats,
                playPreferences = state.playPreferences,
                feedbackMessage = state.feedbackMessage,
                isGenerating = state.isGenerating,
                onCellSelected = viewModel::selectCell,
                onDigit = viewModel::enterDigit,
                onErase = viewModel::erase,
                onToggleNotes = viewModel::toggleNotesMode,
                onUndo = viewModel::undo,
                onRedo = viewModel::redo,
                onHint = viewModel::hint,
                onRestart = viewModel::restart,
                onPause = viewModel::pause,
                onResume = viewModel::resume,
                onNewGame = viewModel::openNewGameDialog,
                onPreferences = viewModel::openPreferencesDialog,
                onHelp = viewModel::openHelpDialog,
            )
        }
    }

    if (state.showNewGameDialog) {
        NewGameDialog(
            selectedDifficulty = state.selectedDifficulty,
            isGenerating = state.isGenerating,
            generationError = state.generationError,
            onDismiss = viewModel::closeNewGameDialog,
            onStart = viewModel::requestNewGame,
        )
    }

    if (state.showReplaceGameDialog) {
        ReplaceGameDialog(
            difficulty = state.pendingDifficulty ?: state.selectedDifficulty,
            onConfirm = viewModel::confirmPendingNewGame,
            onDismiss = viewModel::cancelPendingNewGame,
        )
    }

    if (state.showPreferencesDialog) {
        PreferencesDialog(
            preferences = state.playPreferences,
            onPreferencesChanged = viewModel::updatePlayPreferences,
            onDismiss = viewModel::closePreferencesDialog,
        )
    }

    if (state.showHelpDialog) {
        HelpDialog(onDismiss = viewModel::closeHelpDialog)
    }

    LaunchedEffect(state.feedbackMessage) {
        if (state.feedbackMessage != null) {
            delay(2_600)
            viewModel.clearFeedback()
        }
    }

    if (state.isGenerating && session != null) {
        GeneratingDialog(difficulty = state.selectedDifficulty)
    }

    if (session?.status == SessionStatus.Paused && !modalOpen && !state.isGenerating) {
        PauseDialog(
            elapsedSeconds = session.elapsedSeconds,
            onResume = viewModel::resume,
            onNewGame = viewModel::openNewGameDialog,
        )
    }

    if (state.showCompletionDialog && session != null) {
        CompletionDialog(
            session = session,
            stats = state.stats,
            onDismiss = viewModel::dismissCompletionDialog,
            onNewGame = viewModel::openNewGameDialog,
        )
    }
}

@Composable
private fun SudokuBackground(content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colors.background,
                        colors.surfaceVariant.copy(alpha = 0.52f),
                        colors.background,
                    )
                )
            )
    ) {
        content()
    }
}

@Composable
private fun HomeScreen(
    savedSession: SudokuSession?,
    selectedDifficulty: SudokuDifficulty,
    stats: PlayerStats,
    isGenerating: Boolean,
    generationError: String?,
    onContinue: () -> Unit,
    onNewGame: () -> Unit,
    onDifficultySelected: (SudokuDifficulty) -> Unit,
    onPreferences: () -> Unit,
    onHelp: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 28.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sudoku Studio",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Classic 9x9",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onPreferences) {
                Text("Settings")
            }
            TextButton(onClick = onHelp) {
                Text("Help")
            }
        }

        if (isGenerating) {
            GenerationStatusCard(difficulty = selectedDifficulty)
        } else if (generationError != null) {
            GenerationErrorCard(
                message = generationError,
                onRetry = { onDifficultySelected(selectedDifficulty) },
            )
        }

        if (savedSession != null) {
            ContinueCard(
                session = savedSession,
                onContinue = onContinue,
                onNewGame = onNewGame,
            )
        }

        StatsOverviewCard(
            stats = stats,
            selectedDifficulty = selectedDifficulty,
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SudokuDifficulty.entries.forEach { difficulty ->
                DifficultyCard(
                    difficulty = difficulty,
                    selected = difficulty == selectedDifficulty,
                    enabled = !isGenerating,
                    onClick = { onDifficultySelected(difficulty) },
                )
            }
        }
    }
}

@Composable
private fun ContinueCard(
    session: SudokuSession,
    onContinue: () -> Unit,
    onNewGame: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val title = if (session.status == SessionStatus.Completed) {
        "Review completed puzzle"
    } else {
        "Continue puzzle"
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${session.puzzle.difficulty.label} - ${formatElapsedTime(session.elapsedSeconds)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onPrimaryContainer.copy(alpha = 0.76f),
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = colors.primary,
                    contentColor = colors.onPrimary,
                ) {
                    Text(
                        text = formatBoardProgress(session),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onContinue,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(if (session.status == SessionStatus.Completed) "Review" else "Continue")
                }
                OutlinedButton(
                    onClick = onNewGame,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.onPrimaryContainer.copy(alpha = 0.32f)),
                ) {
                    Text("New")
                }
            }
        }
    }
}

@Composable
private fun GenerationStatusCard(difficulty: SudokuDifficulty) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.secondaryContainer),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 3.dp)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Preparing ${difficulty.label}",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSecondaryContainer,
                    )
                    Text(
                        text = "Checking candidates for one clean solution.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSecondaryContainer.copy(alpha = 0.76f),
                    )
                }
            }
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun GenerationErrorCard(
    message: String,
    onRetry: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.errorContainer),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onErrorContainer,
            )
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.error,
                    contentColor = colors.onError,
                ),
            ) {
                Text("Retry")
            }
        }
    }
}

@Composable
private fun StatsOverviewCard(
    stats: PlayerStats,
    selectedDifficulty: SudokuDifficulty,
) {
    val colors = MaterialTheme.colorScheme
    val summary = difficultyStatsSummary(stats, selectedDifficulty)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.16f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Your record",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
            summary.emptyMessage?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(
                    label = "All games",
                    value = stats.totalCompletedGames.toString(),
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    label = "${selectedDifficulty.label} best",
                    value = summary.bestTime,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(
                    label = "${selectedDifficulty.label} done",
                    value = summary.completedGames,
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    label = "Last time",
                    value = summary.lastTime,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.height(58.dp),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceVariant.copy(alpha = 0.48f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, lineHeight = 13.sp),
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DifficultyCard(
    difficulty: SudokuDifficulty,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val border = if (selected) {
        BorderStroke(2.dp, colors.primary)
    } else {
        BorderStroke(1.dp, colors.outline.copy(alpha = 0.24f))
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        border = border,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) colors.primaryContainer else colors.surface,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = difficulty.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                )
                Text(
                    text = difficulty.playerDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected) {
                        colors.onPrimaryContainer.copy(alpha = 0.76f)
                    } else {
                        colors.onSurfaceVariant
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DifficultyPill(
                        text = "${difficulty.clueRange.first}-${difficulty.clueRange.last} clues",
                        selected = selected,
                    )
                    DifficultyPill(
                        text = "${difficulty.emptyCellRange.first}-${difficulty.emptyCellRange.last} open",
                        selected = selected,
                    )
                    DifficultyPill(
                        text = "Unique",
                        selected = selected,
                    )
                }
            }
        }
    }
}

@Composable
private fun DifficultyPill(
    text: String,
    selected: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = CircleShape,
        color = if (selected) {
            colors.onPrimaryContainer.copy(alpha = 0.10f)
        } else {
            colors.surfaceVariant.copy(alpha = 0.64f)
        },
        contentColor = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun GameScreen(
    session: SudokuSession,
    stats: PlayerStats,
    playPreferences: PlayPreferences,
    feedbackMessage: String?,
    isGenerating: Boolean,
    onCellSelected: (Int) -> Unit,
    onDigit: (Int) -> Unit,
    onErase: () -> Unit,
    onToggleNotes: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onHint: () -> Unit,
    onRestart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onNewGame: () -> Unit,
    onPreferences: () -> Unit,
    onHelp: () -> Unit,
) {
    var showRestartConfirmation by remember { mutableStateOf(false) }
    val playing = session.status == SessionStatus.Playing && !isGenerating

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        GameHeader(
            session = session,
            stats = stats,
            onPause = onPause,
            onResume = onResume,
            onNewGame = onNewGame,
            onPreferences = onPreferences,
            onHelp = onHelp,
        )

        if (feedbackMessage != null) {
            FeedbackBanner(message = feedbackMessage)
        }

        SudokuBoard(
            session = session,
            playPreferences = playPreferences,
            enabled = playing,
            onCellSelected = onCellSelected,
        )

        NumberPad(
            session = session,
            enabled = playing,
            onDigit = onDigit,
        )

        ToolRows(
            session = session,
            enabled = playing,
            onToggleNotes = onToggleNotes,
            onErase = onErase,
            onUndo = onUndo,
            onRedo = onRedo,
            onHint = onHint,
            onRestart = { showRestartConfirmation = true },
        )

        Spacer(modifier = Modifier.height(20.dp))
    }

    if (showRestartConfirmation) {
        AlertDialog(
            onDismissRequest = { showRestartConfirmation = false },
            title = { Text("Restart puzzle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Clear your entries, notes, timer, hints, and mistakes for this puzzle.")
                    Text(
                        text = "Given clues stay locked, and your completed stats are not affected.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRestartConfirmation = false
                        onRestart()
                    }
                ) {
                    Text("Restart")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestartConfirmation = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun FeedbackBanner(message: String) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = message },
        shape = RoundedCornerShape(16.dp),
        color = colors.secondaryContainer,
        contentColor = colors.onSecondaryContainer,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, colors.secondary.copy(alpha = 0.22f)),
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun GameHeader(
    session: SudokuSession,
    stats: PlayerStats,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onNewGame: () -> Unit,
    onPreferences: () -> Unit,
    onHelp: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val difficultyStats = stats.statsFor(session.puzzle.difficulty)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sudoku Studio",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${session.puzzle.difficulty.label} - ${formatElapsedTime(session.elapsedSeconds)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            FilledTonalButton(
                onClick = if (session.status == SessionStatus.Paused) onResume else onPause,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.semantics {
                    contentDescription = if (session.status == SessionStatus.Paused) {
                        "Resume puzzle"
                    } else {
                        "Pause puzzle"
                    }
                },
            ) {
                Text(if (session.status == SessionStatus.Paused) "Resume" else "Pause")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = onHelp,
                modifier = Modifier.weight(1f),
            ) {
                Text("Help")
            }
            TextButton(
                onClick = onPreferences,
                modifier = Modifier.weight(1f),
            ) {
                Text("Settings", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            TextButton(
                onClick = onNewGame,
                modifier = Modifier.weight(1f),
            ) {
                Text("New")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatusChip(label = "Hints", value = session.hintsUsed.toString(), modifier = Modifier.weight(1f))
            StatusChip(label = "Mistakes", value = session.mistakes.toString(), modifier = Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatusChip(
                label = "Notes",
                value = if (session.notesMode) "On" else "Off",
                modifier = Modifier.weight(1f),
                emphasized = session.notesMode,
            )
            StatusChip(
                label = "Best",
                value = formatBestTime(difficultyStats.bestTimeSeconds),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StatusChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (emphasized) colors.primaryContainer else colors.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.14f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = if (emphasized) colors.onPrimaryContainer else colors.onSurface,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, lineHeight = 13.sp),
                color = if (emphasized) {
                    colors.onPrimaryContainer.copy(alpha = 0.72f)
                } else {
                    colors.onSurfaceVariant
                },
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SudokuBoard(
    session: SudokuSession,
    playPreferences: PlayPreferences,
    enabled: Boolean,
    onCellSelected: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val boardShape = RoundedCornerShape(20.dp)
    val majorLine = colors.onSurface.copy(alpha = 0.72f)
    val minorLine = colors.outline.copy(alpha = 0.34f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 430.dp)
            .aspectRatio(1f)
            .semantics { contentDescription = "Sudoku board" }
            .clip(boardShape)
            .background(colors.surface)
            .border(1.dp, colors.outline.copy(alpha = 0.18f), boardShape)
            .drawWithContent {
                drawContent()
                val cellSize = size.width / ClassicSudokuRules.Size
                for (line in 0..ClassicSudokuRules.Size) {
                    val isMajor = line % ClassicSudokuRules.BoxRows == 0
                    val strokeWidth = if (isMajor) 2.4.dp.toPx() else 0.8.dp.toPx()
                    val color = if (isMajor) majorLine else minorLine
                    val position = line * cellSize
                    drawLine(
                        color = color,
                        start = Offset(position, 0f),
                        end = Offset(position, size.height),
                        strokeWidth = strokeWidth,
                    )
                    drawLine(
                        color = color,
                        start = Offset(0f, position),
                        end = Offset(size.width, position),
                        strokeWidth = strokeWidth,
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            for (row in 0 until ClassicSudokuRules.Size) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    for (column in 0 until ClassicSudokuRules.Size) {
                        val index = row * ClassicSudokuRules.Size + column
                        SudokuCell(
                            session = session,
                            playPreferences = playPreferences,
                            index = index,
                            enabled = enabled,
                            onClick = { onCellSelected(index) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("cell_$index"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SudokuCell(
    session: SudokuSession,
    playPreferences: PlayPreferences,
    index: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background by animateColorAsState(
        targetValue = cellBackground(session, playPreferences, index),
        label = "cell-background",
    )
    val value = session.values[index]
    val given = session.isGiven(index)
    val mistake = playPreferences.showMistakes && (session.isMistake(index) || index in session.conflicts)
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .background(background)
            .semantics {
                contentDescription = cellContentDescription(session, index, mistake)
                stateDescription = if (session.selectedIndex == index) "Selected" else "Not selected"
            }
            .clickable(enabled = enabled, onClick = onClick)
            .padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (value != 0) {
            Text(
                text = value.toString(),
                color = when {
                    mistake -> colors.error
                    given -> colors.onSurface
                    else -> colors.primary
                },
                fontSize = 24.sp,
                lineHeight = 26.sp,
                fontWeight = if (given) FontWeight.Bold else FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
        } else if (session.notes[index].isNotEmpty()) {
            NotesGrid(notes = session.notes[index])
        }
    }
}

private fun cellContentDescription(
    session: SudokuSession,
    index: Int,
    mistake: Boolean,
): String {
    val coordinate = ClassicSudokuRules.rowOf(index) + 1 to ClassicSudokuRules.columnOf(index) + 1
    val value = session.values[index]
    val source = when {
        session.isGiven(index) -> "given"
        value != 0 -> "entered"
        else -> "empty"
    }
    val notes = session.notes[index]
        .takeIf { it.isNotEmpty() }
        ?.sorted()
        ?.joinToString(prefix = ", notes ", separator = " ")
        .orEmpty()
    val mistakeText = if (mistake) ", marked as mistake" else ""
    val valueText = if (value == 0) "empty" else "value $value"
    return "Row ${coordinate.first}, column ${coordinate.second}, $source, $valueText$notes$mistakeText"
}

@Composable
private fun NotesGrid(notes: Set<Int>) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(3.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        for (row in 0 until 3) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (column in 0 until 3) {
                    val digit = row * 3 + column + 1
                    Text(
                        text = if (digit in notes) digit.toString() else "",
                        modifier = Modifier.weight(1f),
                        color = color,
                        fontSize = 9.sp,
                        lineHeight = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun cellBackground(
    session: SudokuSession,
    playPreferences: PlayPreferences,
    index: Int,
): Color {
    val colors = MaterialTheme.colorScheme
    val selected = session.selectedIndex == index
    val selectedValue = session.selectedIndex?.let { session.values[it] } ?: 0
    val sameNumber = playPreferences.highlightSameNumbers &&
        selectedValue != 0 &&
        session.values[index] == selectedValue
    val related = session.selectedIndex?.let { selectedIndex ->
        selectedIndex != index &&
            (
                ClassicSudokuRules.rowOf(selectedIndex) == ClassicSudokuRules.rowOf(index) ||
                    ClassicSudokuRules.columnOf(selectedIndex) == ClassicSudokuRules.columnOf(index) ||
                    ClassicSudokuRules.boxOf(selectedIndex) == ClassicSudokuRules.boxOf(index)
                )
    } ?: false
    val mistake = playPreferences.showMistakes && (session.isMistake(index) || index in session.conflicts)

    return when {
        selected && mistake -> colors.errorContainer.copy(alpha = 0.94f)
        mistake -> colors.errorContainer.copy(alpha = 0.58f)
        selected -> colors.secondaryContainer
        sameNumber -> colors.primaryContainer.copy(alpha = 0.72f)
        related -> colors.surfaceVariant.copy(alpha = 0.72f)
        else -> colors.surface
    }
}

@Composable
private fun NumberPad(
    session: SudokuSession,
    enabled: Boolean,
    onDigit: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in 0 until 3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (column in 0 until 3) {
                    val digit = row * 3 + column + 1
                    val completed = session.values.indices.count { index ->
                        session.values[index] == digit && session.puzzle.solution[index] == digit
                    } == ClassicSudokuRules.Size
                    DigitButton(
                        digit = digit,
                        count = session.values.count { it == digit },
                        completed = completed,
                        notesMode = session.notesMode,
                        enabled = enabled,
                        onClick = { onDigit(digit) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun DigitButton(
    digit: Int,
    count: Int,
    completed: Boolean,
    notesMode: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val container = when {
        notesMode -> colors.secondaryContainer
        completed -> colors.surfaceVariant.copy(alpha = 0.58f)
        else -> colors.primaryContainer
    }
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier
            .height(58.dp)
            .testTag("digit_$digit")
            .semantics {
                contentDescription = if (notesMode) {
                    "Toggle note $digit"
                } else {
                    "Enter $digit"
                }
                stateDescription = if (completed) "Completed digit" else "$count of 9 placed"
            },
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = container,
            contentColor = if (notesMode) colors.onSecondaryContainer else colors.onPrimaryContainer,
        ),
        contentPadding = PaddingValues(horizontal = 4.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = digit.toString(),
                fontSize = 23.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = if (completed) "Done" else "$count/9",
                fontSize = 10.sp,
                lineHeight = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ToolRows(
    session: SudokuSession,
    enabled: Boolean,
    onToggleNotes: () -> Unit,
    onErase: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onHint: () -> Unit,
    onRestart: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ToolButton(
                label = if (session.notesMode) "Notes On" else "Notes",
                enabled = enabled,
                emphasized = session.notesMode,
                onClick = onToggleNotes,
                modifier = Modifier.weight(1f),
            )
            ToolButton(
                label = "Erase",
                enabled = enabled,
                onClick = onErase,
                modifier = Modifier.weight(1f),
            )
            ToolButton(
                label = "Hint",
                enabled = enabled,
                onClick = onHint,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ToolButton(
                label = "Undo",
                enabled = enabled && session.history.isNotEmpty(),
                onClick = onUndo,
                modifier = Modifier.weight(1f),
            )
            ToolButton(
                label = "Redo",
                enabled = enabled && session.redoStack.isNotEmpty(),
                onClick = onRedo,
                modifier = Modifier.weight(1f),
            )
            ToolButton(
                label = "Restart",
                enabled = enabled,
                onClick = onRestart,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ToolButton(
    label: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    if (emphasized) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier
                .height(48.dp)
                .testTag(label.toolTestTag())
                .semantics { contentDescription = label },
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 6.dp),
        ) {
            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier
                .height(48.dp)
                .testTag(label.toolTestTag())
                .semantics { contentDescription = label },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.36f)),
            contentPadding = PaddingValues(horizontal = 6.dp),
        ) {
            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

private fun String.toolTestTag(): String = "tool_${lowercase().replace(" ", "_")}"

@Composable
private fun NewGameDialog(
    selectedDifficulty: SudokuDifficulty,
    isGenerating: Boolean,
    generationError: String?,
    onDismiss: () -> Unit,
    onStart: (SudokuDifficulty) -> Unit,
) {
    AlertDialog(
        onDismissRequest = {
            if (!isGenerating) onDismiss()
        },
        title = { Text("Start a puzzle") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (isGenerating) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 3.dp)
                        Text(
                            text = "Preparing ${selectedDifficulty.label.lowercase()} puzzle and verifying uniqueness.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (generationError != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ) {
                        Text(
                            text = generationError,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                SudokuDifficulty.entries.forEach { difficulty ->
                    DifficultyDialogRow(
                        difficulty = difficulty,
                        selected = difficulty == selectedDifficulty,
                        enabled = !isGenerating,
                        onClick = { onStart(difficulty) },
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onStart(selectedDifficulty) },
                enabled = !isGenerating,
            ) {
                Text(if (generationError == null) "Start ${selectedDifficulty.label}" else "Retry")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isGenerating,
            ) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun ReplaceGameDialog(
    difficulty: SudokuDifficulty,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Start ${difficulty.label}?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("This replaces the current in-progress puzzle. Completed stats stay saved.")
                Text(
                    text = difficulty.generationGoal,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Start")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep current")
            }
        },
    )
}

@Composable
private fun HelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Playing Sudoku Studio") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HelpTopic(
                    title = "Numbers",
                    body = "Select an open cell, then tap a number. Given clues are locked and will show feedback if you try to change them.",
                )
                HelpTopic(
                    title = "Notes",
                    body = "Turn on Notes to add or remove pencil marks. Erase clears notes or a placed value from the selected open cell.",
                )
                HelpTopic(
                    title = "Hints",
                    body = "Hint fills the selected empty or incorrect open cell. If the selected cell is already solved or fixed, it finds the next open cell that needs help.",
                )
                HelpTopic(
                    title = "Mistakes",
                    body = "Mistake feedback highlights incorrect entries and conflicts when that preference is enabled.",
                )
                HelpTopic(
                    title = "Pause and save",
                    body = "Pause hides the board. The current puzzle, notes, timer, undo history, preferences, and stats are saved locally.",
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Done")
            }
        },
    )
}

@Composable
private fun HelpTopic(
    title: String,
    body: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PreferencesDialog(
    preferences: PlayPreferences,
    onPreferencesChanged: (PlayPreferences) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gameplay settings") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Tune the play aids without changing the puzzle.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                PreferenceRow(
                    title = "Show mistakes",
                    subtitle = "Highlight incorrect entries and row, column, or box conflicts.",
                    checked = preferences.showMistakes,
                    onCheckedChange = {
                        onPreferencesChanged(preferences.copy(showMistakes = it))
                    },
                )
                PreferenceRow(
                    title = "Match highlights",
                    subtitle = "Highlight matching placed digits when a numbered cell is selected.",
                    checked = preferences.highlightSameNumbers,
                    onCheckedChange = {
                        onPreferencesChanged(preferences.copy(highlightSameNumbers = it))
                    },
                )
                PreferenceRow(
                    title = "Pause on background",
                    subtitle = "Hide the board and save progress when the app leaves the foreground.",
                    checked = preferences.pauseOnBackground,
                    onCheckedChange = {
                        onPreferencesChanged(preferences.copy(pauseOnBackground = it))
                    },
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Done")
            }
        },
    )
}

@Composable
private fun PreferenceRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                modifier = Modifier.testTag(title.preferenceTestTag()),
                checked = checked,
                onCheckedChange = onCheckedChange,
            )
        }
    }
}

private fun String.preferenceTestTag(): String = "pref_${lowercase().replace(" ", "_")}"

@Composable
private fun DifficultyDialogRow(
    difficulty: SudokuDifficulty,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.primaryContainer else colors.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) colors.primary else colors.outline.copy(alpha = 0.22f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(difficulty.label, style = MaterialTheme.typography.titleMedium)
                Text(
                    difficulty.playerDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = difficulty.generationGoal,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) colors.primary else colors.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "${difficulty.clueRange.first}-${difficulty.clueRange.last} clues",
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) colors.primary else colors.onSurfaceVariant,
                textAlign = TextAlign.End,
            )
        }
    }
}

@Composable
private fun PauseDialog(
    elapsedSeconds: Long,
    onResume: () -> Unit,
    onNewGame: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text("Puzzle paused") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Time: ${formatElapsedTime(elapsedSeconds)}",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "The board is hidden while paused. Your current puzzle is saved on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onResume,
                modifier = Modifier.semantics { contentDescription = "Resume paused puzzle" },
            ) {
                Text("Resume")
            }
        },
        dismissButton = {
            TextButton(onClick = onNewGame) {
                Text("New game")
            }
        },
    )
}

@Composable
private fun CompletionDialog(
    session: SudokuSession,
    stats: PlayerStats,
    onDismiss: () -> Unit,
    onNewGame: () -> Unit,
) {
    val summary = completionSummary(session, stats)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(summary.title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = summary.subtitle,
                    style = MaterialTheme.typography.titleMedium,
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Text(
                        text = summary.bestTimeMessage,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompletionStatTile(
                        label = "Time",
                        value = summary.time,
                        modifier = Modifier.weight(1f),
                    )
                    CompletionStatTile(
                        label = "Difficulty",
                        value = summary.difficulty,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompletionStatTile(
                        label = "Best",
                        value = summary.bestTime,
                        modifier = Modifier.weight(1f),
                    )
                    CompletionStatTile(
                        label = "Completed",
                        value = summary.completedGames,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompletionStatTile(
                        label = "Hints",
                        value = summary.hintsUsed,
                        modifier = Modifier.weight(1f),
                    )
                    CompletionStatTile(
                        label = "Mistakes",
                        value = summary.mistakes,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onNewGame) {
                Text("New game")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep board")
            }
        },
    )
}

@Composable
private fun CompletionStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.height(62.dp),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceVariant.copy(alpha = 0.55f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, lineHeight = 13.sp),
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun GeneratingDialog(difficulty: SudokuDifficulty) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text("Preparing ${difficulty.label}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                    Text("Building a fresh grid and verifying one solution.")
                }
                Text(
                    text = difficulty.generationGoal,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {},
    )
}

@Preview(name = "Home empty - light phone", widthDp = 360, heightDp = 780, showBackground = true)
@Composable
private fun HomeEmptyLightPreview() {
    SudokuStudioTheme(darkTheme = false) {
        SudokuBackground {
            HomeScreen(
                savedSession = null,
                selectedDifficulty = SudokuDifficulty.Medium,
                stats = PlayerStats(),
                isGenerating = false,
                generationError = null,
                onContinue = {},
                onNewGame = {},
                onDifficultySelected = {},
                onPreferences = {},
                onHelp = {},
            )
        }
    }
}

@Preview(name = "Home saved - dark phone", widthDp = 360, heightDp = 780, showBackground = true)
@Composable
private fun HomeSavedDarkPreview() {
    SudokuStudioTheme(darkTheme = true) {
        SudokuBackground {
            HomeScreen(
                savedSession = previewSession(),
                selectedDifficulty = SudokuDifficulty.Medium,
                stats = previewStats(),
                isGenerating = false,
                generationError = null,
                onContinue = {},
                onNewGame = {},
                onDifficultySelected = {},
                onPreferences = {},
                onHelp = {},
            )
        }
    }
}

@Preview(name = "Gameplay compact - light", widthDp = 360, heightDp = 820, showBackground = true)
@Composable
private fun GameplayCompactLightPreview() {
    SudokuStudioTheme(darkTheme = false) {
        SudokuBackground {
            GameScreen(
                session = previewSession(),
                stats = previewStats(),
                playPreferences = PlayPreferences(),
                feedbackMessage = "Notes mode on.",
                isGenerating = false,
                onCellSelected = {},
                onDigit = {},
                onErase = {},
                onToggleNotes = {},
                onUndo = {},
                onRedo = {},
                onHint = {},
                onRestart = {},
                onPause = {},
                onResume = {},
                onNewGame = {},
                onPreferences = {},
                onHelp = {},
            )
        }
    }
}

@Preview(name = "Gameplay compact - dark", widthDp = 360, heightDp = 820, showBackground = true)
@Composable
private fun GameplayCompactDarkPreview() {
    SudokuStudioTheme(darkTheme = true) {
        SudokuBackground {
            GameScreen(
                session = previewSession(),
                stats = previewStats(),
                playPreferences = PlayPreferences(),
                feedbackMessage = null,
                isGenerating = false,
                onCellSelected = {},
                onDigit = {},
                onErase = {},
                onToggleNotes = {},
                onUndo = {},
                onRedo = {},
                onHint = {},
                onRestart = {},
                onPause = {},
                onResume = {},
                onNewGame = {},
                onPreferences = {},
                onHelp = {},
            )
        }
    }
}

@Preview(name = "New game failure", widthDp = 360, heightDp = 720, showBackground = true)
@Composable
private fun NewGameFailurePreview() {
    SudokuStudioTheme(darkTheme = false) {
        NewGameDialog(
            selectedDifficulty = SudokuDifficulty.Expert,
            isGenerating = false,
            generationError = "Could not prepare a unique Expert puzzle. Try again.",
            onDismiss = {},
            onStart = {},
        )
    }
}

@Preview(name = "Preferences", widthDp = 360, heightDp = 720, showBackground = true)
@Composable
private fun PreferencesDialogPreview() {
    SudokuStudioTheme(darkTheme = false) {
        PreferencesDialog(
            preferences = PlayPreferences(),
            onPreferencesChanged = {},
            onDismiss = {},
        )
    }
}

@Preview(name = "Help - dark", widthDp = 360, heightDp = 720, showBackground = true)
@Composable
private fun HelpDialogDarkPreview() {
    SudokuStudioTheme(darkTheme = true) {
        HelpDialog(onDismiss = {})
    }
}

@Preview(name = "Paused", widthDp = 360, heightDp = 720, showBackground = true)
@Composable
private fun PauseDialogPreview() {
    SudokuStudioTheme(darkTheme = false) {
        PauseDialog(
            elapsedSeconds = 542,
            onResume = {},
            onNewGame = {},
        )
    }
}

@Preview(name = "Completion - dark", widthDp = 360, heightDp = 720, showBackground = true)
@Composable
private fun CompletionDialogDarkPreview() {
    val session = previewCompletedSession()
    SudokuStudioTheme(darkTheme = true) {
        CompletionDialog(
            session = session,
            stats = PlayerStats().recordCompletion(session),
            onDismiss = {},
            onNewGame = {},
        )
    }
}

private fun previewStats(): PlayerStats {
    return PlayerStats().recordCompletion(previewCompletedSession())
}

private fun previewSession(): SudokuSession {
    val engine = SudokuSessionEngine()
    var session = engine.newSession(previewPuzzle())
        .copy(elapsedSeconds = 542, hintsUsed = 1, mistakes = 1)
    session = engine.selectCell(session, 2)
    session = engine.enterDigit(session, 4)
    session = engine.selectCell(session, 3)
    session = engine.toggleNotesMode(session)
    session = engine.enterDigit(session, 1)
    session = engine.enterDigit(session, 2)
    return engine.toggleNotesMode(session)
}

private fun previewCompletedSession(): SudokuSession {
    return SudokuSession.start(previewPuzzle()).copy(
        values = PreviewSolution,
        status = SessionStatus.Completed,
        elapsedSeconds = 476,
        hintsUsed = 1,
        mistakes = 0,
    )
}

private fun previewPuzzle(): SudokuPuzzle {
    return SudokuPuzzle(
        id = "preview-hard",
        difficulty = SudokuDifficulty.Hard,
        ruleSetId = ClassicSudokuRules.id,
        givens = PreviewGivens,
        solution = PreviewSolution,
    )
}

private val PreviewGivens = previewGrid(
    "530070000" +
        "600195000" +
        "098000060" +
        "800060003" +
        "400803001" +
        "700020006" +
        "060000280" +
        "000419005" +
        "000080079"
)

private val PreviewSolution = previewGrid(
    "534678912" +
        "672195348" +
        "198342567" +
        "859761423" +
        "426853791" +
        "713924856" +
        "961537284" +
        "287419635" +
        "345286179"
)

private fun previewGrid(raw: String): List<Int> {
    require(raw.length == ClassicSudokuRules.CellCount)
    return raw.map { it.digitToInt() }
}
