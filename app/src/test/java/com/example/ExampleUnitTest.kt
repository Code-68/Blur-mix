package com.example

import com.example.data.BlurMode
import com.example.data.BlurSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun defaultBlurSettings_matchExpectedBounds() {
    val defaults = BlurSettings()
    assertTrue(defaults.enabled)
    assertEquals(85, defaults.blurRadius)
    assertEquals(130, defaults.saturation)
    assertEquals(BlurMode.AUTO, defaults.blurMode)
    assertEquals(BlurMode.CAPTURED, BlurMode.fromValue(2))
    assertTrue(defaults.blurRadius in BlurSettings.MIN_RADIUS..BlurSettings.MAX_RADIUS)
    assertTrue(defaults.saturation in BlurSettings.MIN_SATURATION..BlurSettings.MAX_SATURATION)
  }
}
