package com.m3u.data.royal

import android.annotation.SuppressLint
import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.provider.Settings
import android.util.DisplayMetrics
import com.m3u.core.foundation.royal.RoyalDeviceFormFactor
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.Locale
import java.util.Scanner
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoyalDeviceDetector @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun detectFormFactor(): RoyalDeviceFormFactor = runCatching {
        if (isAmazonFireDevice()) return RoyalDeviceFormFactor.AMAZON_TV
        if (isTelevisionDevice()) return RoyalDeviceFormFactor.TV
        if (context.resources.configuration.smallestScreenWidthDp >= 600) {
            return RoyalDeviceFormFactor.TABLET
        }
        RoyalDeviceFormFactor.MOBILE
    }.getOrDefault(RoyalDeviceFormFactor.MOBILE)

    @SuppressLint("HardwareIds")
    fun readAndroidId(): String = runCatching {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
            ?.trim()
            .orEmpty()
    }.getOrDefault("")

    fun readLanguagesAssetOrNull(): String? = runCatching {
        context.assets.open(LANGUAGES_ASSET_FILE).bufferedReader(Charsets.UTF_8).use { reader ->
            reader.readText()
        }
    }.getOrNull()

    fun readDensityLabel(): String = runCatching {
        when {
            context.resources.displayMetrics.densityDpi <= DisplayMetrics.DENSITY_LOW -> "ldpi"
            context.resources.displayMetrics.densityDpi <= DisplayMetrics.DENSITY_MEDIUM -> "mdpi"
            context.resources.displayMetrics.densityDpi <= 220 -> "tvdpi"
            context.resources.displayMetrics.densityDpi <= DisplayMetrics.DENSITY_HIGH -> "hdpi"
            context.resources.displayMetrics.densityDpi <= DisplayMetrics.DENSITY_XHIGH -> "xhdpi"
            context.resources.displayMetrics.densityDpi <= DisplayMetrics.DENSITY_XXHIGH -> "xxhdpi"
            else -> "xxxhdpi"
        }
    }.getOrDefault("xhdpi")

    private fun isAmazonFireDevice(): Boolean {
        val manufacturer = Build.MANUFACTURER.orEmpty().lowercase(Locale.ROOT)
        val model = Build.MODEL.orEmpty()
        return manufacturer.contains("amazon") || model.contains("AFT")
    }

    private fun isTelevisionDevice(): Boolean {
        val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
        if (uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION) {
            return true
        }
        val packageManager = context.packageManager
        if (packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)) {
            return true
        }
        if (hasActiveHdmiSwitch()) {
            return true
        }
        val hasCameraApp = runCatching {
            val captureIntent = Intent(IMAGE_CAPTURE_ACTION)
            packageManager.queryIntentActivities(captureIntent, 0).isNotEmpty()
        }.getOrDefault(true)
        if (!hasCameraApp) {
            return true
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val hasUsbHost = packageManager.hasSystemFeature(PackageManager.FEATURE_USB_HOST)
            val hasEthernet = packageManager.hasSystemFeature(PackageManager.FEATURE_ETHERNET)
            val noTouchscreen =
                context.resources.configuration.touchscreen == Configuration.TOUCHSCREEN_NOTOUCH
            if (hasUsbHost && hasEthernet && noTouchscreen) {
                return true
            }
        }
        return false
    }

    private fun hasActiveHdmiSwitch(): Boolean {
        val primary = File(HDMI_STATE_PRIMARY)
        val candidate = if (primary.exists()) primary else File(HDMI_STATE_FALLBACK)
        if (!candidate.exists()) return false
        return runCatching {
            Scanner(candidate).use { scanner ->
                scanner.hasNextInt() && scanner.nextInt() > 0
            }
        }.getOrDefault(false)
    }

    private companion object {
        const val LANGUAGES_ASSET_FILE = "languages.json"
        const val IMAGE_CAPTURE_ACTION = "android.media.action.IMAGE_CAPTURE"
        const val HDMI_STATE_PRIMARY = "/sys/devices/virtual/switch/hdmi/state"
        const val HDMI_STATE_FALLBACK = "/sys/class/switch/hdmi/state"
    }
}
