package com.example

import android.app.ActivityManager
import android.content.ContentResolver
import android.os.Process
import android.provider.Settings
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XSharedPreferences
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import java.util.concurrent.atomic.AtomicBoolean

class XposedHook : IXposedHookLoadPackage {

  companion object {
    private const val PKG_MODULE = BuildConfig.APPLICATION_ID
    private const val PKG_LAUNCHER = "com.sec.android.app.launcher"
    private const val PREFS_NAME = "blur_prefs"
    private const val DEFAULT_RADIUS = 85
    private const val DEFAULT_SATURATION = 130
    private const val BLUR_MODE_AUTO = -1
    private const val SPOOFED_RAM_BYTES = 8_589_934_592L // 8 GiB
    private const val SPOOFED_AVAIL_BYTES = 4_294_967_296L // 4 GiB
  }

  private val cachedPrefs: XSharedPreferences by lazy {
    XSharedPreferences(PKG_MODULE, PREFS_NAME)
  }

  private val loggedBuilderHit = AtomicBoolean(false)

  private fun getPrefs(): XSharedPreferences {
    if (cachedPrefs.hasFileChanged()) {
      cachedPrefs.reload()
    }
    return cachedPrefs
  }

  private fun isOverrideEnabled(): Boolean = getPrefs().getBoolean("enabled", true)

  override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
    if (lpparam.packageName != PKG_LAUNCHER) return

    XposedBridge.log("WidgetBlurTuner: Hooking $PKG_LAUNCHER (prefsReadable=${cachedPrefs.file.canRead()})")
    val cl = lpparam.classLoader

    hookMemoryAndRamChecks(cl)
    hookSamsungFloatingAndCscFeatures(cl)
    hookSystemPropertiesAndSettings(cl)
    hookWindowBlurApis(cl)
    hookOneUiLauncherFeatures(cl)
    hookSemBlurInfo(cl)
  }

  private fun hookMemoryAndRamChecks(cl: ClassLoader) {
    runCatching {
      XposedHelpers.findAndHookMethod(
        ActivityManager::class.java,
        "isLowRamDevice",
        object : XC_MethodHook() {
          override fun afterHookedMethod(param: MethodHookParam) {
            if (isOverrideEnabled()) {
              param.result = false
            }
          }
        },
      )
    }

    runCatching {
      XposedHelpers.findAndHookMethod(
        ActivityManager::class.java,
        "isLowRamDeviceStatic",
        object : XC_MethodHook() {
          override fun afterHookedMethod(param: MethodHookParam) {
            if (isOverrideEnabled()) {
              param.result = false
            }
          }
        },
      )
    }

    runCatching {
      XposedHelpers.findAndHookMethod(
        ActivityManager::class.java,
        "getMemoryInfo",
        ActivityManager.MemoryInfo::class.java,
        object : XC_MethodHook() {
          override fun afterHookedMethod(param: MethodHookParam) {
            if (!isOverrideEnabled()) return
            val outInfo = param.args[0] as? ActivityManager.MemoryInfo ?: return
            if (outInfo.totalMem < 8_000_000_000L) {
              outInfo.totalMem = SPOOFED_RAM_BYTES
              if (outInfo.availMem < SPOOFED_AVAIL_BYTES) {
                outInfo.availMem = SPOOFED_AVAIL_BYTES
              }
              outInfo.lowMemory = false
            }
          }
        },
      )
    }

    runCatching {
      XposedHelpers.findAndHookMethod(
        Process::class.java,
        "getTotalMemory",
        object : XC_MethodHook() {
          override fun afterHookedMethod(param: MethodHookParam) {
            if (!isOverrideEnabled()) return
            val actual = param.result as? Long ?: return
            if (actual < 8_000_000_000L) {
              param.result = SPOOFED_RAM_BYTES
            }
          }
        },
      )
    }

    // Hook Runtime.maxMemory / totalMemory checks if any helper checks heap or device tier
    runCatching {
      val sysInfoClass = XposedHelpers.findClassIfExists("com.android.internal.util.MemInfoReader", cl)
      if (sysInfoClass != null) {
        XposedHelpers.findAndHookMethod(
          sysInfoClass,
          "getTotalSize",
          object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
              if (!isOverrideEnabled()) return
              val actual = param.result as? Long ?: return
              if (actual < 8_000_000_000L) {
                param.result = SPOOFED_RAM_BYTES
              }
            }
          },
        )
      }
    }
  }

  private fun hookSamsungFloatingAndCscFeatures(cl: ClassLoader) {
    try {
      val floatingFeatureClass =
        XposedHelpers.findClass("com.samsung.android.feature.SemFloatingFeature", cl)

      val booleanHook =
        object : XC_MethodHook() {
          override fun afterHookedMethod(param: MethodHookParam) {
            if (!isOverrideEnabled()) return
            val key = param.args[0] as? String ?: return
            when {
              key.contains("BLUR", ignoreCase = true) ||
                key.contains("3D_SURFACE_TRANSITION", ignoreCase = true) -> {
                param.result = true
              }
              key.contains("LOW_END", ignoreCase = true) ||
                key.contains("LITE", ignoreCase = true) -> {
                param.result = false
              }
            }
          }
        }

      runCatching {
        XposedHelpers.findAndHookMethod(floatingFeatureClass, "getBoolean", String::class.java, booleanHook)
      }
      runCatching {
        XposedHelpers.findAndHookMethod(
          floatingFeatureClass,
          "getBoolean",
          String::class.java,
          Boolean::class.javaPrimitiveType,
          booleanHook,
        )
      }

      val stringHook =
        object : XC_MethodHook() {
          override fun afterHookedMethod(param: MethodHookParam) {
            if (!isOverrideEnabled()) return
            val key = param.args[0] as? String ?: return
            when {
              key.contains("BLUR_EFFECT", ignoreCase = true) ||
                key.contains("ANIMATION_TYPE", ignoreCase = true) ||
                key.contains("GRAPHICS_CONFIG_BLUR", ignoreCase = true) -> {
                param.result = "HighEnd"
              }
            }
          }
        }

      runCatching {
        XposedHelpers.findAndHookMethod(floatingFeatureClass, "getString", String::class.java, stringHook)
      }
      runCatching {
        XposedHelpers.findAndHookMethod(
          floatingFeatureClass,
          "getString",
          String::class.java,
          String::class.java,
          stringHook,
        )
      }

      val intHook =
        object : XC_MethodHook() {
          override fun afterHookedMethod(param: MethodHookParam) {
            if (!isOverrideEnabled()) return
            val key = param.args[0] as? String ?: return
            if (key.contains("BLUR", ignoreCase = true)) {
              val current = param.result as? Int ?: 0
              if (current <= 0) {
                param.result = 1
              }
            }
          }
        }

      runCatching {
        XposedHelpers.findAndHookMethod(floatingFeatureClass, "getInt", String::class.java, intHook)
      }
      runCatching {
        XposedHelpers.findAndHookMethod(
          floatingFeatureClass,
          "getInt",
          String::class.java,
          Int::class.javaPrimitiveType,
          intHook,
        )
      }
    } catch (t: Throwable) {
      XposedBridge.log("WidgetBlurTuner: SemFloatingFeature hook skipped: ${t.message}")
    }

    runCatching {
      val cscClass = XposedHelpers.findClassIfExists("com.samsung.android.feature.SemCscFeature", cl)
      if (cscClass != null) {
        XposedHelpers.findAndHookMethod(
          cscClass,
          "getBoolean",
          String::class.java,
          object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
              if (!isOverrideEnabled()) return
              val key = param.args[0] as? String ?: return
              if (key.contains("BLUR", ignoreCase = true)) {
                param.result = true
              }
            }
          },
        )
      }
    }
  }

  private fun hookSystemPropertiesAndSettings(cl: ClassLoader) {
    runCatching {
      val sysProps = XposedHelpers.findClass("android.os.SystemProperties", cl)
      XposedHelpers.findAndHookMethod(
        sysProps,
        "get",
        String::class.java,
        String::class.java,
        object : XC_MethodHook() {
          override fun afterHookedMethod(param: MethodHookParam) {
            if (!isOverrideEnabled()) return
            when (param.args[0] as? String) {
              "ro.config.low_ram" -> param.result = "false"
              "persist.sys.sf.disable_blurs" -> param.result = "0"
              "ro.surface_flinger.supports_background_blur" -> param.result = "1"
            }
          }
        },
      )
      XposedHelpers.findAndHookMethod(
        sysProps,
        "getBoolean",
        String::class.java,
        Boolean::class.javaPrimitiveType,
        object : XC_MethodHook() {
          override fun afterHookedMethod(param: MethodHookParam) {
            if (!isOverrideEnabled()) return
            when (param.args[0] as? String) {
              "ro.config.low_ram" -> param.result = false
              "persist.sys.sf.disable_blurs" -> param.result = false
              "ro.surface_flinger.supports_background_blur" -> param.result = true
            }
          }
        },
      )
    }

    runCatching {
      XposedHelpers.findAndHookMethod(
        Settings.Global::class.java,
        "getInt",
        ContentResolver::class.java,
        String::class.java,
        Int::class.javaPrimitiveType,
        object : XC_MethodHook() {
          override fun afterHookedMethod(param: MethodHookParam) {
            if (!isOverrideEnabled()) return
            val key = param.args[1] as? String ?: return
            if (key == "disable_window_blurs" || key == "accessibility_reduce_transparency") {
              param.result = 0
            }
          }
        },
      )
      XposedHelpers.findAndHookMethod(
        Settings.System::class.java,
        "getInt",
        ContentResolver::class.java,
        String::class.java,
        Int::class.javaPrimitiveType,
        object : XC_MethodHook() {
          override fun afterHookedMethod(param: MethodHookParam) {
            if (!isOverrideEnabled()) return
            val key = param.args[1] as? String ?: return
            if (key == "accessibility_reduce_transparency") {
              param.result = 0
            }
          }
        },
      )
    }
  }

  private fun hookWindowBlurApis(cl: ClassLoader) {
    runCatching {
      val cwBlurClass = XposedHelpers.findClassIfExists("android.view.CrossWindowBlurListeners", cl)
      if (cwBlurClass != null) {
        XposedHelpers.findAndHookMethod(
          cwBlurClass,
          "isCrossWindowBlurEnabled",
          object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
              if (isOverrideEnabled()) {
                param.result = true
              }
            }
          },
        )
      }
    }

    runCatching {
      val wmImplClass = XposedHelpers.findClassIfExists("android.view.WindowManagerImpl", cl)
      if (wmImplClass != null) {
        XposedHelpers.findAndHookMethod(
          wmImplClass,
          "isCrossWindowBlurEnabled",
          object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
              if (isOverrideEnabled()) {
                param.result = true
              }
            }
          },
        )
      }
    }
  }

  private fun hookOneUiLauncherFeatures(cl: ClassLoader) {
    val candidateClasses =
      listOf(
        "com.honeyspace.common.Rune",
        "com.android.launcher3.LauncherFeature",
        "com.sec.android.app.launcher.Rune",
      )

    for (className in candidateClasses) {
      val clazz = XposedHelpers.findClassIfExists(className, cl) ?: continue
      XposedBridge.log("WidgetBlurTuner: Inspecting feature class $className")

      // Hook boolean getter methods related to blur / low RAM / high-end effect
      for (method in clazz.declaredMethods) {
        if (method.parameterTypes.isNotEmpty()) continue
        if (method.returnType != Boolean::class.javaPrimitiveType) continue
        val name = method.name
        when {
          name.contains("BLUR", ignoreCase = true) ||
            name.contains("HIGH_END", ignoreCase = true) -> {
            runCatching {
              XposedBridge.hookMethod(
                method,
                object : XC_MethodHook() {
                  override fun afterHookedMethod(param: MethodHookParam) {
                    if (isOverrideEnabled()) {
                      param.result = true
                    }
                  }
                },
              )
            }
          }
          name.contains("LOW_RAM", ignoreCase = true) ||
            name.contains("LOW_END", ignoreCase = true) -> {
            runCatching {
              XposedBridge.hookMethod(
                method,
                object : XC_MethodHook() {
                  override fun afterHookedMethod(param: MethodHookParam) {
                    if (isOverrideEnabled()) {
                      param.result = false
                    }
                  }
                },
              )
            }
          }
        }
      }

      // Override static boolean fields if already initialized before handleLoadPackage
      for (field in clazz.declaredFields) {
        if (field.type != Boolean::class.javaPrimitiveType) continue
        val name = field.name
        runCatching {
          field.isAccessible = true
          when {
            name.contains("BLUR", ignoreCase = true) -> field.setBoolean(null, true)
            name.contains("LOW_RAM", ignoreCase = true) ||
              name.contains("LOW_END", ignoreCase = true) -> field.setBoolean(null, false)
          }
        }
      }
    }
  }

  private fun hookSemBlurInfo(cl: ClassLoader) {
    try {
      val builderClass = XposedHelpers.findClass("android.view.SemBlurInfo\$Builder", cl)

      // Allow overriding blur mode (0=Window, 1=Canvas, 2=WindowCaptured)
      runCatching {
        XposedHelpers.findAndHookConstructor(
          builderClass,
          Int::class.javaPrimitiveType,
          object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
              val currentPrefs = getPrefs()
              if (!currentPrefs.getBoolean("enabled", true)) return
              val modeOverride = currentPrefs.getInt("blur_mode", BLUR_MODE_AUTO)
              if (modeOverride >= 0) {
                param.args[0] = modeOverride
              }
            }
          },
        )
      }

      XposedHelpers.findAndHookMethod(
        builderClass,
        "setRadius",
        Int::class.javaPrimitiveType,
        object : XC_MethodHook() {
          override fun beforeHookedMethod(param: MethodHookParam) {
            val currentPrefs = getPrefs()
            if (!currentPrefs.getBoolean("enabled", true)) return
            val customRadius = currentPrefs.getInt("blur_radius", DEFAULT_RADIUS)
            param.args[0] = customRadius
          }
        },
      )

      XposedHelpers.findAndHookMethod(
        builderClass,
        "build",
        object : XC_MethodHook() {
          override fun beforeHookedMethod(param: MethodHookParam) {
            val currentPrefs = getPrefs()
            if (!currentPrefs.getBoolean("enabled", true)) return

            if (loggedBuilderHit.compareAndSet(false, true)) {
              XposedBridge.log("WidgetBlurTuner: SemBlurInfo.Builder.build() active!")
            }

            val builder = param.thisObject
            val customRadius = currentPrefs.getInt("blur_radius", DEFAULT_RADIUS)
            val saturationPercent = currentPrefs.getInt("saturation", DEFAULT_SATURATION)

            runCatching { XposedHelpers.setIntField(builder, "mBlurRadius", customRadius) }
            runCatching { XposedHelpers.callMethod(builder, "setRadius", customRadius) }
            applyCustomSaturation(cl, builder, saturationPercent)
          }
        },
      )
    } catch (t: Throwable) {
      XposedBridge.log("WidgetBlurTuner: SemBlurInfo hook error: ${t.message}")
    }
  }

  private fun applyCustomSaturation(cl: ClassLoader, builder: Any, saturationPercent: Int) {
    try {
      // SemBlurInfo$ColorCurve saturation expects [-100f, 100f]
      val curveSaturation = (saturationPercent - 100).toFloat().coerceIn(-100f, 100f)
      val colorCurveClass = XposedHelpers.findClass("android.view.SemBlurInfo\$ColorCurve", cl)
      val ctor6 = colorCurveClass.constructors.firstOrNull { it.parameterTypes.size == 6 }
      if (ctor6 != null) {
        val colorCurve = ctor6.newInstance(curveSaturation, 0f, 0f, 255f, 0f, 255f)
        XposedHelpers.callMethod(builder, "setColorCurve", colorCurve)
        return
      }
      val ctor7 = colorCurveClass.constructors.firstOrNull { it.parameterTypes.size == 7 }
      if (ctor7 != null) {
        val colorCurve = ctor7.newInstance(curveSaturation, 0f, 0f, 255f, 0f, 255f, 0f)
        XposedHelpers.callMethod(builder, "setColorCurve", colorCurve)
      }
    } catch (t: Throwable) {
      XposedBridge.log("WidgetBlurTuner: ColorCurve injection fallback: ${t.message}")
    }
  }
}
