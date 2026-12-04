package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class BlurSettings(
  val enabled: Boolean = DEFAULT_ENABLED,
  val blurRadius: Int = DEFAULT_BLUR_RADIUS,
  val saturation: Int = DEFAULT_SATURATION,
  val isWorldReadableActive: Boolean = false,
) {
  companion object {
    const val DEFAULT_ENABLED = true
    const val DEFAULT_BLUR_RADIUS = 85
    const val DEFAULT_SATURATION = 130
    const val MIN_RADIUS = 0
    const val MAX_RADIUS = 250
    const val RADIUS_STEP = 5
    const val MIN_SATURATION = 0
    const val MAX_SATURATION = 200
    const val SATURATION_STEP = 5
  }
}

data class BlurPreset(
  val id: String,
  val labelResId: Int,
  val blurRadius: Int,
  val saturation: Int,
)

class BlurPrefsRepository(context: Context) {

  private val appContext = context.applicationContext

  private val prefsResult: Pair<SharedPreferences, Boolean> by lazy { openSharedPreferences() }

  private val prefs: SharedPreferences
    get() = prefsResult.first

  val isWorldReadableActive: Boolean
    get() = prefsResult.second

  @SuppressLint("WorldReadableFiles")
  private fun openSharedPreferences(): Pair<SharedPreferences, Boolean> {
    return try {
      @Suppress("DEPRECATION")
      val worldPrefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_WORLD_READABLE)
      worldPrefs to true
    } catch (_: SecurityException) {
      appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) to false
    }
  }

  fun loadSettings(): BlurSettings {
    return BlurSettings(
      enabled = prefs.getBoolean(KEY_ENABLED, BlurSettings.DEFAULT_ENABLED),
      blurRadius =
        prefs
          .getInt(KEY_BLUR_RADIUS, BlurSettings.DEFAULT_BLUR_RADIUS)
          .coerceIn(BlurSettings.MIN_RADIUS, BlurSettings.MAX_RADIUS),
      saturation =
        prefs
          .getInt(KEY_SATURATION, BlurSettings.DEFAULT_SATURATION)
          .coerceIn(BlurSettings.MIN_SATURATION, BlurSettings.MAX_SATURATION),
      isWorldReadableActive = isWorldReadableActive,
    )
  }

  fun saveEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
  }

  fun saveBlurRadius(radius: Int) {
    val clamped = radius.coerceIn(BlurSettings.MIN_RADIUS, BlurSettings.MAX_RADIUS)
    prefs.edit().putInt(KEY_BLUR_RADIUS, clamped).apply()
  }

  fun saveSaturation(saturation: Int) {
    val clamped = saturation.coerceIn(BlurSettings.MIN_SATURATION, BlurSettings.MAX_SATURATION)
    prefs.edit().putInt(KEY_SATURATION, clamped).apply()
  }

  suspend fun restartOneUiHome(): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        val process =
          Runtime.getRuntime().exec(arrayOf("su", "-c", "killall $LAUNCHER_PACKAGE"))
        val exitCode = process.waitFor()
        if (exitCode != 0) {
          val errorText =
            process.errorStream.bufferedReader().use { it.readText() }.trim().ifEmpty {
              "exit code $exitCode"
            }
          throw IllegalStateException(errorText)
        }
      }
    }

  companion object {
    const val PREFS_NAME = "blur_prefs"
    const val KEY_ENABLED = "enabled"
    const val KEY_BLUR_RADIUS = "blur_radius"
    const val KEY_SATURATION = "saturation"
    const val LAUNCHER_PACKAGE = "com.sec.android.app.launcher"
  }
}
