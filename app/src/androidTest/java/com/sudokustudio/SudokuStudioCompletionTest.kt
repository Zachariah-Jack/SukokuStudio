package com.sudokustudio

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.sudokustudio.data.SudokuGameStorage
import com.sudokustudio.domain.ClassicSudokuRules
import com.sudokustudio.domain.SudokuDifficulty
import com.sudokustudio.domain.SudokuPuzzle
import com.sudokustudio.domain.SudokuSession
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TestRule

class SudokuStudioCompletionTest {
    private val seedStorageRule = object : ExternalResource() {
        override fun before() {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            context.getSharedPreferences(PreferencesName, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .commit()
            SudokuGameStorage(context).saveSession(nearCompleteSession())
        }
    }

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val ruleChain: TestRule = RuleChain
        .outerRule(seedStorageRule)
        .around(composeRule)

    @Test
    fun completingSeededPuzzleShowsCompletionAndPersistsStats() {
        waitForText("Continue puzzle")
        composeRule.onNodeWithText("Continue").performClick()
        waitForText("Sudoku Studio")

        composeRule.onNodeWithTag("digit_9").performScrollTo().performClick()

        waitForText("Puzzle complete")
        composeRule.onNodeWithText("Easy solved in 2:03").assertIsDisplayed()
        composeRule.onNodeWithText("Best time updated for Easy.").assertIsDisplayed()

        val stats = SudokuGameStorage(InstrumentationRegistry.getInstrumentation().targetContext).loadStats()
        assertEquals(1, stats.totalCompletedGames)
        assertEquals(1, stats.statsFor(SudokuDifficulty.Easy).completedGames)
        assertEquals(123L, stats.statsFor(SudokuDifficulty.Easy).bestTimeSeconds)

        composeRule.onNodeWithText("New game").performClick()
        waitForText("Start a puzzle")
        composeRule.onNodeWithText("Cancel").performClick()
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 30_000) {
            composeRule
                .onAllNodesWithText(text)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    private fun nearCompleteSession(): SudokuSession {
        val solution = qaGrid(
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
        val givens = solution.mapIndexed { index, digit ->
            if (index == ClassicSudokuRules.CellCount - 1) 0 else digit
        }
        val puzzle = SudokuPuzzle(
            id = "qa-near-complete-easy",
            difficulty = SudokuDifficulty.Easy,
            ruleSetId = ClassicSudokuRules.id,
            givens = givens,
            solution = solution,
        )
        return SudokuSession.start(puzzle).copy(elapsedSeconds = 123L)
    }

    private fun qaGrid(raw: String): List<Int> {
        require(raw.length == ClassicSudokuRules.CellCount)
        return raw.map { it.digitToInt() }
    }

    private companion object {
        const val PreferencesName = "sudoku_studio"
    }
}
