package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.BlurTunerScreen
import com.example.ui.BlurTunerViewModel
import com.example.ui.theme.WidgetBlurTunerTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: BlurTunerViewModel =
        viewModel(factory = BlurTunerViewModel.Factory(application))
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      WidgetBlurTunerTheme {
        BlurTunerScreen(
          uiState = uiState,
          presets = viewModel.presets,
          onEnabledChange = viewModel::setEnabled,
          onBlurRadiusChange = viewModel::setBlurRadius,
          onStepBlurRadius = viewModel::stepBlurRadius,
          onSaturationChange = viewModel::setSaturation,
          onStepSaturation = viewModel::stepSaturation,
          onBlurModeChange = viewModel::setBlurMode,
          onSelectPreset = viewModel::applyPreset,
          onResetDefaults = viewModel::resetDefaults,
          onToggleHooksExpanded = viewModel::toggleHooksExpanded,
          onRestartLauncher = viewModel::restartOneUiHome,
          onDismissRestartEvent = viewModel::clearRestartEvent,
        )
      }
    }
  }
}
