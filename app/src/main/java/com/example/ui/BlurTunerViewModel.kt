package com.example.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.BlurMode
import com.example.data.BlurPrefsRepository
import com.example.data.BlurPreset
import com.example.data.BlurSettings
import com.example.data.DeviceDiagnostics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface RestartEvent {
  data object Success : RestartEvent

  data class Failure(val reason: String) : RestartEvent
}

data class BlurTunerUiState(
  val settings: BlurSettings = BlurSettings(),
  val diagnostics: DeviceDiagnostics =
    DeviceDiagnostics(
      totalRamGb = "--",
      isLowRamDevice = false,
      sfBackgroundBlurSupported = null,
      crossWindowBlurEnabled = null,
      launcherVersion = null,
    ),
  val isRestarting: Boolean = false,
  val hooksExpanded: Boolean = false,
  val restartEvent: RestartEvent? = null,
)

class BlurTunerViewModel(private val repository: BlurPrefsRepository) : ViewModel() {

  private val _uiState =
    MutableStateFlow(
      BlurTunerUiState(
        settings = repository.loadSettings(),
        diagnostics = repository.readDiagnostics(),
      )
    )
  val uiState: StateFlow<BlurTunerUiState> = _uiState.asStateFlow()

  val presets: List<BlurPreset> =
    listOf(
      BlurPreset("subtle", R.string.preset_subtle, blurRadius = 45, saturation = 110),
      BlurPreset("stock", R.string.preset_stock, blurRadius = 85, saturation = 130),
      BlurPreset("vibrant", R.string.preset_vibrant, blurRadius = 140, saturation = 160),
      BlurPreset("max", R.string.preset_max, blurRadius = 200, saturation = 145),
    )

  fun setEnabled(enabled: Boolean) {
    repository.saveEnabled(enabled)
    _uiState.update { it.copy(settings = it.settings.copy(enabled = enabled)) }
  }

  fun setBlurRadius(radius: Int) {
    val clamped =
      snapAndClamp(radius, BlurSettings.MIN_RADIUS, BlurSettings.MAX_RADIUS, BlurSettings.RADIUS_STEP)
    repository.saveBlurRadius(clamped)
    _uiState.update { it.copy(settings = it.settings.copy(blurRadius = clamped)) }
  }

  fun stepBlurRadius(delta: Int) {
    setBlurRadius(_uiState.value.settings.blurRadius + delta)
  }

  fun setSaturation(saturation: Int) {
    val clamped =
      snapAndClamp(
        saturation,
        BlurSettings.MIN_SATURATION,
        BlurSettings.MAX_SATURATION,
        BlurSettings.SATURATION_STEP,
      )
    repository.saveSaturation(clamped)
    _uiState.update { it.copy(settings = it.settings.copy(saturation = clamped)) }
  }

  fun stepSaturation(delta: Int) {
    setSaturation(_uiState.value.settings.saturation + delta)
  }

  fun setBlurMode(mode: BlurMode) {
    repository.saveBlurMode(mode)
    _uiState.update { it.copy(settings = it.settings.copy(blurMode = mode)) }
  }

  fun applyPreset(preset: BlurPreset) {
    repository.saveEnabled(true)
    repository.saveBlurRadius(preset.blurRadius)
    repository.saveSaturation(preset.saturation)
    _uiState.update {
      it.copy(
        settings =
          it.settings.copy(
            enabled = true,
            blurRadius = preset.blurRadius,
            saturation = preset.saturation,
          )
      )
    }
  }

  fun resetDefaults() {
    repository.saveEnabled(BlurSettings.DEFAULT_ENABLED)
    repository.saveBlurRadius(BlurSettings.DEFAULT_BLUR_RADIUS)
    repository.saveSaturation(BlurSettings.DEFAULT_SATURATION)
    repository.saveBlurMode(BlurMode.AUTO)
    _uiState.update {
      it.copy(
        settings =
          it.settings.copy(
            enabled = BlurSettings.DEFAULT_ENABLED,
            blurRadius = BlurSettings.DEFAULT_BLUR_RADIUS,
            saturation = BlurSettings.DEFAULT_SATURATION,
            blurMode = BlurMode.AUTO,
          )
      )
    }
  }

  fun toggleHooksExpanded() {
    _uiState.update { it.copy(hooksExpanded = !it.hooksExpanded) }
  }

  fun restartOneUiHome() {
    if (_uiState.value.isRestarting) return
    viewModelScope.launch {
      _uiState.update { it.copy(isRestarting = true) }
      val result = repository.restartOneUiHome()
      _uiState.update { state ->
        state.copy(
          isRestarting = false,
          restartEvent =
            result.fold(
              onSuccess = { RestartEvent.Success },
              onFailure = { RestartEvent.Failure(it.message ?: "Unknown error") },
            ),
        )
      }
    }
  }

  fun clearRestartEvent() {
    _uiState.update { it.copy(restartEvent = null) }
  }

  private fun snapAndClamp(value: Int, min: Int, max: Int, step: Int): Int {
    val clamped = value.coerceIn(min, max)
    return ((clamped + step / 2) / step) * step
  }

  class Factory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return BlurTunerViewModel(BlurPrefsRepository(application)) as T
    }
  }
}
