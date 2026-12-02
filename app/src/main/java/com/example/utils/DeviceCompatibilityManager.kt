package com.example.utils

import android.app.ActivityManager
import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build

enum class ScreenBucket(
  val label: String,
  val isTv: Boolean,
  val isWideTablet: Boolean,
  val tvOverscanDp: Int = if (isTv) 27 else 0,
) {
  PHONE("Phone", isTv = false, isWideTablet = false),
  FIRE_7("Fire 7", isTv = false, isWideTablet = false),
  FIRE_HD_8("Fire HD 8", isTv = false, isWideTablet = true),
  FIRE_HD_10("Fire HD 10", isTv = false, isWideTablet = true),
  FIRE_MAX_11("Fire Max 11", isTv = false, isWideTablet = true),
  FIRE_TV_STICK("Fire TV Stick", isTv = true, isWideTablet = true),
  FIRE_TV_4K("Fire TV 4K", isTv = true, isWideTablet = true),
  FIRE_TV_CUBE("Fire TV Cube", isTv = true, isWideTablet = true),
}

object DeviceCompatibilityManager {

  private val fireTabletModels = setOf(
    "KFFOWI", "KFAUWI", "KFMUWI", "KFARWI", "KFASWI", "KFGIWI",
    "KFKAWI", "KFONWI", "KFSUWI", "KFMAWI", "KFATWI", "KFTRWI",
    "KFRAWI", "KFTUWI", "KFRAPWI",
  )

  fun isFireDevice(
    manufacturer: String = Build.MANUFACTURER ?: "",
    brand: String = Build.BRAND ?: "",
    model: String = Build.MODEL ?: "",
  ): Boolean {
    val upperModel = model.uppercase()
    return manufacturer.equals("Amazon", ignoreCase = true) ||
      brand.equals("Amazon", ignoreCase = true) ||
      upperModel.startsWith("KF") ||
      upperModel.startsWith("AFT")
  }

  fun isFireTV(context: Context): Boolean {
    val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    val isTvMode = uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
    val pm = context.packageManager
    val hasLeanback = pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    val hasAmazonTv = pm.hasSystemFeature("amazon.hardware.fire_tv")
    val model = (Build.MODEL ?: "").uppercase()
    return isTvMode || hasAmazonTv || model.contains("AFT") || (isFireDevice() && hasLeanback)
  }

  fun isFireTablet(context: Context): Boolean = isFireDevice() && !isFireTV(context)

  fun isFireKids(
    model: String = Build.MODEL ?: "",
    device: String = Build.DEVICE ?: "",
    manufacturer: String = Build.MANUFACTURER ?: "",
    brand: String = Build.BRAND ?: "",
  ): Boolean {
    if (!isFireDevice(manufacturer = manufacturer, brand = brand, model = model)) return false
    return model.contains("Kids", ignoreCase = true) ||
      device.contains("kids", ignoreCase = true)
  }

  fun getFireGeneration(
    model: String = Build.MODEL ?: "",
    sdkInt: Int = Build.VERSION.SDK_INT,
  ): String = detectFireGeneration(model = model, sdkInt = sdkInt)

  fun detectFireGeneration(model: String, sdkInt: Int = Build.VERSION.SDK_INT): String {
    val upper = model.trim().uppercase()
    return when {
      upper.startsWith("KFFOWI") -> when {
        sdkInt <= 19 -> "Fire 7 (2014 • Fire OS 4)"
        else -> "Fire 7 (2015 5th Gen • Fire OS 5)"
      }
      upper.startsWith("KFAUWI") -> "Fire 7 / HD 8 (2017 7th Gen)"
      upper.startsWith("KFMUWI") -> when {
        sdkInt >= 30 -> "Fire 7 (2022 12th Gen • Fire OS 8)"
        else -> "Fire 7 (2019 9th Gen • Fire OS 6)"
      }
      upper.startsWith("KFARWI") -> "Fire HD 6 (2014)"
      upper.startsWith("KFASWI") -> "Fire HD 7 / HD 8 (2014 4th Gen)"
      upper.startsWith("KFGIWI") -> "Fire HD 8 (2015/2016)"
      upper.startsWith("KFKAWI") -> "Fire HD 8 (2018 8th Gen)"
      upper.startsWith("KFONWI") -> when {
        sdkInt >= 30 -> "Fire HD 8 / Plus (2022 12th Gen)"
        else -> "Fire HD 8 / Plus (2020 10th Gen)"
      }
      upper.startsWith("KFSUWI") -> "Fire HD 10 (2015/2017)"
      upper.startsWith("KFMAWI") -> when {
        sdkInt >= 30 -> "Fire HD 10 / Max 11 (2023 13th Gen)"
        else -> "Fire HD 10 / Plus (2019/2021)"
      }
      upper.startsWith("KFRAPWI") -> "Fire Max 11 (2023 13th Gen)"
      upper.startsWith("AFTKA") || upper.startsWith("AFTMM") -> "Fire TV Stick 4K Max"
      upper.startsWith("AFTR") || upper.startsWith("AFTGAZL") -> "Fire TV Cube"
      upper.startsWith("AFTKM") || upper.startsWith("AFTT") -> "Fire TV Stick 4K"
      upper.startsWith("AFTSS") || upper.startsWith("AFTL") -> "Fire TV Stick Lite"
      upper.startsWith("AFT") -> "Amazon Fire TV"
      upper in fireTabletModels || upper.startsWith("KF") -> "Amazon Fire Tablet"
      else -> "Android Device"
    }
  }

  fun hasGooglePlayServices(context: Context): Boolean {
    if (isFireDevice()) return false
    return try {
      @Suppress("DEPRECATION")
      context.packageManager.getPackageInfo("com.google.android.gms", 0)
      true
    } catch (_: Throwable) {
      false
    }
  }

  fun isLowRamDevice(context: Context): Boolean {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val osLowRam = am?.isLowRamDevice ?: false
    val maxHeapMb = Runtime.getRuntime().maxMemory() / (1024L * 1024L)
    return osLowRam || maxHeapMb <= 144L || (Build.MODEL ?: "").uppercase().startsWith("KFFOWI")
  }

  fun getScreenBucket(context: Context): ScreenBucket {
    val isTv = isFireTV(context)
    val metrics = context.resources.displayMetrics
    val maxDimPx = maxOf(metrics.widthPixels, metrics.heightPixels)
    val swDp = context.resources.configuration.smallestScreenWidthDp
    return detectScreenBucket(
      isTv = isTv,
      swDp = swDp,
      maxDimPx = maxDimPx,
      model = Build.MODEL ?: "",
      isFire = isFireDevice(),
    )
  }

  fun detectScreenBucket(
    isTv: Boolean,
    swDp: Int,
    maxDimPx: Int,
    model: String,
    isFire: Boolean = isFireDevice(model = model),
  ): ScreenBucket {
    val upper = model.trim().uppercase()
    if (isTv) {
      return when {
        upper.startsWith("AFTR") || upper.startsWith("AFTGAZL") -> ScreenBucket.FIRE_TV_CUBE
        maxDimPx >= 3000 || upper.contains("4K") || upper.startsWith("AFTKA") || upper.startsWith("AFTMM") || upper.startsWith("AFTKM") ->
          ScreenBucket.FIRE_TV_4K
        else -> ScreenBucket.FIRE_TV_STICK
      }
    }
    if (upper.startsWith("KFRAPWI") || maxDimPx >= 1980 && swDp >= 720) {
      return ScreenBucket.FIRE_MAX_11
    }
    if (upper.startsWith("KFSUWI") || upper.startsWith("KFMAWI") || swDp >= 720) {
      return ScreenBucket.FIRE_HD_10
    }
    if (upper.startsWith("KFASWI") || upper.startsWith("KFGIWI") || upper.startsWith("KFKAWI") || upper.startsWith("KFONWI") || swDp >= 600) {
      return ScreenBucket.FIRE_HD_8
    }
    if (isFire || upper.startsWith("KFFOWI") || upper.startsWith("KFAUWI") || upper.startsWith("KFMUWI") || upper.startsWith("KFARWI")) {
      return ScreenBucket.FIRE_7
    }
    return ScreenBucket.PHONE
  }

  fun supportsNotificationChannels(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O

  fun isAndroid14Plus(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

  fun requiresNotificationPermission(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
}
