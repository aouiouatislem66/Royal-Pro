package com.m3u.core.foundation.royal.ui

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.util.DisplayMetrics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

enum class RoyalDensityBucket(val label: String) {
    LDPI("ldpi"),
    MDPI("mdpi"),
    TVDPI("tvdpi"),
    HDPI("hdpi"),
    XHDPI("xhdpi"),
    XXHDPI("xxhdpi"),
    XXXHDPI("xxxhdpi"),
    ;

    companion object {
        fun fromDensityDpi(densityDpi: Int): RoyalDensityBucket = when {
            densityDpi <= DisplayMetrics.DENSITY_LOW -> LDPI
            densityDpi <= DisplayMetrics.DENSITY_MEDIUM -> MDPI
            densityDpi <= 220 -> TVDPI
            densityDpi <= 280 -> HDPI
            densityDpi <= 380 -> XHDPI
            densityDpi <= 520 -> XXHDPI
            else -> XXXHDPI
        }
    }
}

enum class RoyalScreenSizeClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
    ;

    companion object {
        fun fromSmallestWidthDp(smallestWidthDp: Int): RoyalScreenSizeClass = when {
            smallestWidthDp >= 600 -> EXPANDED
            smallestWidthDp >= 480 -> MEDIUM
            else -> COMPACT
        }
    }
}

@Immutable
data class RoyalDeviceUiProfile(
    val isTv: Boolean,
    val isTouchDevice: Boolean,
    val densityBucket: RoyalDensityBucket,
    val densityDpi: Int,
    val smallestScreenWidthDp: Int,
    val screenWidthDp: Int,
    val screenHeightDp: Int,
    val sizeClass: RoyalScreenSizeClass,
    val uiScale: Float,
    val screenPaddingH: Dp,
    val screenPaddingV: Dp,
    val sectionSpacing: Dp,
    val itemSpacing: Dp,
    val topBarHeight: Dp,
    val iconButtonSize: Dp,
    val iconSize: Dp,
    val buttonMinHeight: Dp,
    val titleTextSize: TextUnit,
    val headingTextSize: TextUnit,
    val bodyTextSize: TextUnit,
    val captionTextSize: TextUnit,
    val settingsGridColumns: Int,
    val playlistGridColumns: Int,
    val homeScaleMin: Float,
    val homeScaleMax: Float,
    val dialogMaxWidth: Dp,
) {
    val isLargeScreen: Boolean
        get() = isTv || sizeClass == RoyalScreenSizeClass.EXPANDED

    val autoRequestInitialFocus: Boolean
        get() = isTv

    val dpadFocusEnabled: Boolean
        get() = true

    val densityAndSizeBadge: String
        get() = "${densityBucket.label} · sw${smallestScreenWidthDp}dp"

    fun scaledDp(baseDp: Float): Dp = (baseDp * uiScale).dp

    fun scaledSp(baseSp: Float): TextUnit = (baseSp * uiScale).sp

    companion object {
        fun create(
            isTv: Boolean,
            isTouchDevice: Boolean,
            densityDpi: Int,
            smallestScreenWidthDp: Int,
            screenWidthDp: Int,
            screenHeightDp: Int,
        ): RoyalDeviceUiProfile {
            val safeSwdp = smallestScreenWidthDp.coerceAtLeast(320)
            val safeWidthDp = screenWidthDp.coerceAtLeast(safeSwdp)
            val safeHeightDp = screenHeightDp.coerceAtLeast(320)
            val densityBucket = RoyalDensityBucket.fromDensityDpi(densityDpi)
            val sizeClass = RoyalScreenSizeClass.fromSmallestWidthDp(safeSwdp)

            val densityScaleBias = when (densityBucket) {
                RoyalDensityBucket.TVDPI -> 1.06f
                RoyalDensityBucket.LDPI,
                RoyalDensityBucket.MDPI,
                -> 0.96f
                RoyalDensityBucket.HDPI -> 1.0f
                RoyalDensityBucket.XHDPI -> 1.02f
                RoyalDensityBucket.XXHDPI -> 1.04f
                RoyalDensityBucket.XXXHDPI -> 1.06f
            }

            val baseScale = when {
                isTv && safeSwdp >= 600 -> 1.20f
                isTv -> 1.14f
                sizeClass == RoyalScreenSizeClass.EXPANDED -> 1.12f
                sizeClass == RoyalScreenSizeClass.MEDIUM -> 1.05f
                else -> 1.0f
            }
            val uiScale = (baseScale * (if (isTv) 1.0f else densityScaleBias)).coerceIn(0.92f, 1.30f)
            val isExpanded = isTv || sizeClass == RoyalScreenSizeClass.EXPANDED

            return RoyalDeviceUiProfile(
                isTv = isTv,
                isTouchDevice = isTouchDevice,
                densityBucket = densityBucket,
                densityDpi = densityDpi,
                smallestScreenWidthDp = safeSwdp,
                screenWidthDp = safeWidthDp,
                screenHeightDp = safeHeightDp,
                sizeClass = sizeClass,
                uiScale = uiScale,
                screenPaddingH = when {
                    isTv -> 24.dp
                    isExpanded -> 20.dp
                    else -> 14.dp
                },
                screenPaddingV = when {
                    isTv -> 18.dp
                    isExpanded -> 14.dp
                    else -> 12.dp
                },
                sectionSpacing = when {
                    isTv -> 14.dp
                    isExpanded -> 12.dp
                    else -> 8.dp
                },
                itemSpacing = when {
                    isTv -> 10.dp
                    isExpanded -> 8.dp
                    else -> 6.dp
                },
                topBarHeight = when {
                    isTv -> 54.dp
                    isExpanded -> 50.dp
                    else -> 46.dp
                },
                iconButtonSize = when {
                    isTv -> 40.dp
                    isExpanded -> 38.dp
                    else -> 34.dp
                },
                iconSize = when {
                    isTv -> 22.dp
                    isExpanded -> 20.dp
                    else -> 18.dp
                },
                buttonMinHeight = when {
                    isTv -> 40.dp
                    isExpanded -> 38.dp
                    else -> 34.dp
                },
                titleTextSize = when {
                    isTv -> 22.sp
                    isExpanded -> 19.sp
                    else -> 17.sp
                },
                headingTextSize = when {
                    isTv -> 18.sp
                    isExpanded -> 16.sp
                    else -> 15.sp
                },
                bodyTextSize = when {
                    isTv -> 14.sp
                    isExpanded -> 13.sp
                    else -> 12.sp
                },
                captionTextSize = when {
                    isTv -> 12.sp
                    isExpanded -> 11.sp
                    else -> 10.sp
                },
                settingsGridColumns = if (isExpanded) 4 else 3,
                playlistGridColumns = 3,
                homeScaleMin = if (isTv) 0.85f else 0.75f,
                homeScaleMax = if (isTv) 1.85f else 1.55f,
                dialogMaxWidth = when {
                    isTv -> 540.dp
                    isExpanded -> 460.dp
                    else -> 380.dp
                },
            )
        }

        val Default: RoyalDeviceUiProfile = create(
            isTv = false,
            isTouchDevice = true,
            densityDpi = DisplayMetrics.DENSITY_XHIGH,
            smallestScreenWidthDp = 360,
            screenWidthDp = 800,
            screenHeightDp = 360,
        )
    }
}

object RoyalDeviceUiClassifier {
    @Suppress("DEPRECATION")
    fun isTvDevice(context: Context): Boolean = runCatching {
        val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
        if (uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION) {
            return true
        }
        val pm = context.packageManager
        if (pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK) ||
            pm.hasSystemFeature(PackageManager.FEATURE_TELEVISION)
        ) {
            return true
        }
        val manufacturer = Build.MANUFACTURER.orEmpty().lowercase(Locale.ROOT)
        val model = Build.MODEL.orEmpty()
        if (manufacturer.contains("amazon") || model.contains("AFT")) {
            return true
        }
        false
    }.getOrDefault(false)

    fun hasTouchscreen(context: Context): Boolean = runCatching {
        val pm = context.packageManager
        val hasTouchFeature = pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN)
        val configTouch = context.resources.configuration.touchscreen != Configuration.TOUCHSCREEN_NOTOUCH
        hasTouchFeature && configTouch
    }.getOrDefault(true)

    fun classify(
        context: Context,
        configuration: Configuration = context.resources.configuration,
    ): RoyalDeviceUiProfile {
        val isTv = isTvDevice(context)
        val isTouch = !isTv || hasTouchscreen(context)
        val metrics = context.resources.displayMetrics
        val densityDpi = configuration.densityDpi
            .takeIf { it > 0 }
            ?: metrics.densityDpi.takeIf { it > 0 }
            ?: DisplayMetrics.DENSITY_XHIGH
        val swdp = configuration.smallestScreenWidthDp.takeIf { it > 0 } ?: 360
        val widthDp = configuration.screenWidthDp.takeIf { it > 0 } ?: swdp
        val heightDp = configuration.screenHeightDp.takeIf { it > 0 } ?: swdp

        return RoyalDeviceUiProfile.create(
            isTv = isTv,
            isTouchDevice = isTouch,
            densityDpi = densityDpi,
            smallestScreenWidthDp = swdp,
            screenWidthDp = widthDp,
            screenHeightDp = heightDp,
        )
    }
}

val LocalRoyalDeviceUiProfile = staticCompositionLocalOf { RoyalDeviceUiProfile.Default }

@Composable
fun rememberRoyalDeviceUiProfile(): RoyalDeviceUiProfile {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    return remember(
        context,
        configuration.uiMode,
        configuration.densityDpi,
        configuration.smallestScreenWidthDp,
        configuration.screenWidthDp,
        configuration.screenHeightDp,
        configuration.touchscreen,
    ) {
        RoyalDeviceUiClassifier.classify(context, configuration)
    }
}

@Composable
fun ProvideRoyalDeviceUiProfile(
    profile: RoyalDeviceUiProfile = rememberRoyalDeviceUiProfile(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalRoyalDeviceUiProfile provides profile,
        content = content,
    )
}

@Composable
fun RequestInitialTvFocus(
    focusRequester: FocusRequester,
    vararg keys: Any?,
    condition: Boolean = true,
) {
    val profile = LocalRoyalDeviceUiProfile.current
    LaunchedEffect(profile.autoRequestInitialFocus, condition, *keys) {
        if (profile.autoRequestInitialFocus && condition) {
            withFrameNanos { }
            runCatching { focusRequester.requestFocus() }
        }
    }
}
