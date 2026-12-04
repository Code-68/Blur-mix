package com.example.data

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.view.WindowManager
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class BlurMode(val value: Int, val labelResId: Int) {
  AUTO(-1, R.string.blur_mode_auto),
  WINDOW(0, R.string.blur_mode_window),
  CANVAS(1, R.string.blur_mode_canvas),
  CAPTURED(2, R.string.blur_mode_captured);

  companion object {
    fun fromValue(value: Int): BlurMode = entries.firstOrNull { it.value == value } ?: AUTO
  }
}

data class BlurSettings(
  val enabled: Boolean = DEFAULT_ENABLED,
  val blurRadius: Int = DEFAULT_BLUR_RADIUS,
  val saturation: Int = DEFAULT_SATURATION,
  val blurMode: BlurMode = BlurMode.AUTO,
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

data class DeviceDiagnostics(
  val totalRamGb: String,
  val isLowRamDevice: Boolean,
  val sfBackgroundBlurSupported: Boolean?,
  val crossWindowBlurEnabled: Boolean?,
  val launcherVersion: String?,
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
      blurMode = BlurMode.fromValue(prefs.getInt(KEY_BLUR_MODE, BlurMode.AUTO.value)),
      isWorldReadableActive = isWorldReadableActive,
    )
  }

  fun readDiagnostics(): DeviceDiagnostics {
    val am = appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val memInfo = ActivityManager.MemoryInfo()
    am?.getMemoryInfo(memInfo)
    val ramGb =
      if (memInfo.totalMem > 0L) {
        String.format("%.1f GB", memInfo.totalMem / 1_073_741_824.0)
      } else {
        "Unknown"
      }

    val sfBlur = readSystemProperty("ro.surface_flinger.supports_background_blur")
    val sfSupported =
      when (sfBlur.lowercase()) {
        "1",
        "true" -> true
        "0",
        "false" -> false
        else -> null
      }

    val crossWindowEnabled =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        runCatching {
            val wm = appContext.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            wm?.isCrossWindowBlurEnabled
          }
          .getOrNull()
      } else {
        null
      }

    val launcherVersion =
      runCatching {
          @Suppress("DEPRECATION")
          appContext.packageManager.getPackageInfo(LAUNCHER_PACKAGE, 0).versionName
        }
        .getOrNull()

    return DeviceDiagnostics(
      totalRamGb = ramGb,
      isLowRamDevice = am?.isLowRamDevice == true,
      sfBackgroundBlurSupported = sfSupported,
      crossWindowBlurEnabled = crossWindowEnabled,
      launcherVersion = launcherVersion,
    )
  }

  private fun readSystemProperty(key: String): String {
    return runCatching {
        val sysProps = Class.forName("android.os.SystemProperties")
        val getMethod = sysProps.getMethod("get", String::class.java, String::class.java)
        getMethod.invoke(null, key, "") as? String ?: ""
      }
      .getOrDefault("")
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

  fun saveBlurMode(mode: BlurMode) {
    prefs.edit().putInt(KEY_BLUR_MODE, mode.value).apply()
  }

  @SuppressLint("ApplySharedPref")
  suspend fun restartOneUiHome(): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        // Ensure latest values are flushed to disk before restarting One UI Home
        prefs.edit().commit()
        val process =
          Runtime.getRuntime()
            .exec(
              arrayOf(
                "su",
                "-c",
                "am force-stop $LAUNCHER_PACKAGE || killall $LAUNCHER_PACKAGE",
              )
            )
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
    const val KEY_BLUR_MODE = "blur_mode"
    const val LAUNCHER_PACKAGE = "com.sec.android.app.launcher"
  }
}
