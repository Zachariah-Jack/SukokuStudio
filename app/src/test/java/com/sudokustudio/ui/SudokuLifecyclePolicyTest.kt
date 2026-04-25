package com.sudokustudio.ui

import com.sudokustudio.data.PlayPreferences
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SudokuLifecyclePolicyTest {
    @Test
    fun activityStopPausesOnlyForRealBackgroundWithPreferenceEnabled() {
        assertTrue(
            SudokuLifecyclePolicy.shouldPauseOnActivityStop(
                isChangingConfigurations = false,
                playPreferences = PlayPreferences(pauseOnBackground = true),
            )
        )
    }

    @Test
    fun activityStopDoesNotPauseForConfigurationChanges() {
        assertFalse(
            SudokuLifecyclePolicy.shouldPauseOnActivityStop(
                isChangingConfigurations = true,
                playPreferences = PlayPreferences(pauseOnBackground = true),
            )
        )
    }

    @Test
    fun activityStopDoesNotPauseWhenPreferenceIsDisabled() {
        assertFalse(
            SudokuLifecyclePolicy.shouldPauseOnActivityStop(
                isChangingConfigurations = false,
                playPreferences = PlayPreferences(pauseOnBackground = false),
            )
        )
    }
}
