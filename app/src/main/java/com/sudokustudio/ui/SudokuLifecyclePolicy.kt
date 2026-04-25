package com.sudokustudio.ui

import com.sudokustudio.data.PlayPreferences

object SudokuLifecyclePolicy {
    fun shouldPauseOnActivityStop(
        isChangingConfigurations: Boolean,
        playPreferences: PlayPreferences,
    ): Boolean {
        return playPreferences.pauseOnBackground && !isChangingConfigurations
    }
}
