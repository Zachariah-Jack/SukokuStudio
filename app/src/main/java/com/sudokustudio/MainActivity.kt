package com.sudokustudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.sudokustudio.ui.SudokuLifecyclePolicy
import com.sudokustudio.ui.SudokuStudioApp
import com.sudokustudio.ui.SudokuViewModel
import com.sudokustudio.ui.theme.SudokuStudioTheme

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: SudokuViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        viewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application),
        )[SudokuViewModel::class.java]

        setContent {
            SudokuStudioTheme {
                SudokuStudioApp(viewModel = viewModel)
            }
        }
    }

    override fun onStop() {
        if (SudokuLifecyclePolicy.shouldPauseOnActivityStop(
                isChangingConfigurations = isChangingConfigurations,
                playPreferences = viewModel.uiState.playPreferences,
            )
        ) {
            viewModel.onAppBackgrounded()
        } else {
            viewModel.persistNow()
        }
        super.onStop()
    }
}
