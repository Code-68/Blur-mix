package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.BlurPrefsRepository
import com.example.data.BlurSettings
import com.example.ui.BlurTunerViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `app name matches Blur Tuner`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Blur Tuner", appName)
  }

  @Test
  fun `viewModel updates and persists blur parameters`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = BlurPrefsRepository(context)
    val viewModel = BlurTunerViewModel(repository)

    assertTrue(viewModel.uiState.value.settings.enabled)
    assertEquals(BlurSettings.DEFAULT_BLUR_RADIUS, viewModel.uiState.value.settings.blurRadius)
    assertEquals(BlurSettings.DEFAULT_SATURATION, viewModel.uiState.value.settings.saturation)

    viewModel.stepBlurRadius(15)
    assertEquals(100, viewModel.uiState.value.settings.blurRadius)

    viewModel.stepSaturation(-10)
    assertEquals(120, viewModel.uiState.value.settings.saturation)

    viewModel.setEnabled(false)
    assertFalse(viewModel.uiState.value.settings.enabled)

    val vibrantPreset = viewModel.presets.first { it.id == "vibrant" }
    viewModel.applyPreset(vibrantPreset)
    assertTrue(viewModel.uiState.value.settings.enabled)
    assertEquals(140, viewModel.uiState.value.settings.blurRadius)
    assertEquals(160, viewModel.uiState.value.settings.saturation)

    viewModel.resetDefaults()
    assertEquals(BlurSettings.DEFAULT_BLUR_RADIUS, repository.loadSettings().blurRadius)
    assertEquals(BlurSettings.DEFAULT_SATURATION, repository.loadSettings().saturation)
  }
}
