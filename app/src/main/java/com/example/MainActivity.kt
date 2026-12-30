package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ThemeMode
import com.example.ui.ValuationViewModel
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LandValuationTheme

class MainActivity : ComponentActivity() {
  private val viewModel: ValuationViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      val systemDark = isSystemInDarkTheme()
      val isDarkTheme = when (state.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
      }

      LandValuationTheme(darkTheme = isDarkTheme) {
        Crossfade(
          targetState = state.isSettingsOpen,
          label = "screen_transition",
        ) { showSettings ->
          if (showSettings) {
            SettingsScreen(
              currentRates = state.rates,
              themeMode = state.themeMode,
              onThemeModeChange = viewModel::setThemeMode,
              onSaveRates = viewModel::saveRateConfig,
              onRestoreDefaults = viewModel::restoreDefaultRates,
              onBack = viewModel::closeSettings,
            )
          } else {
            CalculatorScreen(
              state = state,
              isDarkTheme = isDarkTheme,
              onToggleTheme = { viewModel.toggleTheme(isDarkTheme) },
              viewModel = viewModel,
            )
          }
        }
      }
    }
  }
}
