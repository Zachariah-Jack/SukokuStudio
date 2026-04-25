package com.sudokustudio

import android.content.pm.ActivityInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.Lifecycle
import org.junit.Rule
import org.junit.Test

class SudokuStudioSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun corePlaySurfacesAreReachableOnDevice() {
        composeRule.onNodeWithText("Sudoku Studio").assertIsDisplayed()
        composeRule.onNodeWithText("All games").assertIsDisplayed()
        composeRule.onNodeWithText("Help").performClick()
        composeRule.onNodeWithText("Playing Sudoku Studio").assertIsDisplayed()
        composeRule.onNodeWithText("Done").performClick()

        composeRule.onNodeWithText("Easy").performClick()
        composeRule.waitUntil(timeoutMillis = 60_000) {
            hasBoard() || hasText("Start Easy?")
        }
        if (hasText("Start Easy?")) {
            composeRule.onNodeWithText("Start").performClick()
        }
        composeRule.waitUntil(timeoutMillis = 60_000) {
            hasBoard()
        }

        clickTag("tool_notes")
        clickTag("digit_1")
        clickTag("tool_erase")
        clickTag("tool_undo")
        clickTag("tool_redo")
        clickTag("tool_notes_on")
        clickTag("digit_2")
        clickTag("tool_undo")
        clickTag("tool_redo")
        clickTag("tool_hint")
        clickTag("cell_0")

        clickTag("tool_restart")
        waitForText("Restart puzzle")
        composeRule.onNodeWithText("Cancel").performClick()

        clickScrollableText("New")
        composeRule.onNodeWithText("Medium").performClick()
        waitForText("Start Medium?")
        composeRule.onNodeWithText("Keep current").performClick()

        composeRule.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        composeRule.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        composeRule.waitUntil(timeoutMillis = 30_000) {
            hasText("Puzzle paused")
        }
        composeRule.onNodeWithContentDescription("Resume paused puzzle").performClick()

        composeRule.runOnUiThread {
            composeRule.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        composeRule.waitUntil(timeoutMillis = 30_000) {
            hasBoard()
        }
        composeRule.runOnUiThread {
            composeRule.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        composeRule.waitUntil(timeoutMillis = 30_000) {
            hasBoard()
        }

        composeRule.onNodeWithContentDescription("Pause puzzle").performScrollTo().performClick()
        waitForText("Puzzle paused")
        composeRule.onNodeWithContentDescription("Resume paused puzzle").performClick()

        clickScrollableText("Settings")
        composeRule.onNodeWithText("Gameplay settings").assertIsDisplayed()
        composeRule.onNodeWithTag("pref_show_mistakes").performScrollTo().performClick()
        composeRule.onNodeWithTag("pref_show_mistakes").performClick()
        composeRule.onNodeWithTag("pref_match_highlights").performScrollTo().performClick()
        composeRule.onNodeWithTag("pref_match_highlights").performClick()
        composeRule.onNodeWithText("Done").performClick()

        clickScrollableText("Help")
        composeRule.onNodeWithText("Playing Sudoku Studio").assertIsDisplayed()
        composeRule.onNodeWithText("Done").performClick()
        composeRule.onNodeWithContentDescription("Sudoku board").performScrollTo().assertIsDisplayed()
    }

    private fun hasBoard(): Boolean {
        return hasContentDescription("Sudoku board")
    }

    private fun hasContentDescription(contentDescription: String): Boolean {
        return composeRule
            .onAllNodesWithContentDescription(contentDescription)
            .fetchSemanticsNodes()
            .isNotEmpty()
    }

    private fun hasText(text: String): Boolean {
        return composeRule
            .onAllNodesWithText(text)
            .fetchSemanticsNodes()
            .isNotEmpty()
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 30_000) {
            hasText(text)
        }
    }

    private fun clickTag(tag: String) {
        composeRule.onNodeWithTag(tag).performScrollTo().performClick()
    }

    private fun clickScrollableText(text: String) {
        composeRule.onNodeWithText(text).performScrollTo().performClick()
    }

}
