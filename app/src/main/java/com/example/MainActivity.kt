package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppScreen
import com.example.ui.EditorViewModel
import com.example.ui.KlipSlideEditorScreen
import com.example.ui.KlipSlideHomeScreen
import com.example.ui.theme.KlipSlideTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            KlipSlideTheme {
                val editorViewModel: EditorViewModel = viewModel()
                val uiState by editorViewModel.uiState.collectAsStateWithLifecycle()

                Crossfade(
                    targetState = uiState.currentScreen,
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        AppScreen.HOME -> KlipSlideHomeScreen(
                            uiState = uiState,
                            viewModel = editorViewModel
                        )
                        AppScreen.EDITOR -> KlipSlideEditorScreen(
                            viewModel = editorViewModel
                        )
                    }
                }
            }
        }
    }
}
