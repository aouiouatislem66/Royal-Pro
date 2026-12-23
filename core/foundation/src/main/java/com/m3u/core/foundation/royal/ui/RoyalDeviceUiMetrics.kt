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
import com.m3u.core.foundation.royal.RoyalDeviceFormFactor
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

enum class RoyalFocusZoomLevel {
    NONE,
    XSMALL,
    SMALL,
    MEDIUM,
    LARGE,
}

/**
 * Reference typography scale aligned with ROYAL Pro v5.1 `dimens.xml` sdp ratios:
 * - large: `_15sdp`
 * - header: `_13sdp`
 * - middle: `_11sdp`
 * - epg: `_10sdp`
 * - small / homeLive: `_9sdp`
 * - button / item: `_7sdp`
 */
@Immutable
data class RoyalTypographyTokens(
    val fontSdpUnit: Float,
    val large: TextUnit,
    val header: TextUnit,
    val middle: TextUnit,
    val epg: TextUnit,
    val small: TextUnit,
    val homeLive: TextUnit,
    val button: TextUnit,
    val item: TextUnit,
) {
    companion object {
        const val REF_LARGE_SDP = 15f
        const val REF_HEADER_SDP = 13f
        const val REF_MIDDLE_SDP = 11f
        const val REF_EPG_SDP = 10f
        const val REF_SMALL_SDP = 9f
        const val REF_HOME_LIVE_SDP = 9f
        const val REF_BUTTON_SDP = 7f
        const val REF_ITEM_SDP = 7f

        fun fromUnit(fontSdpUnit: Float): RoyalTypographyTokens = RoyalTypographyTokens(
            fontSdpUnit = fontSdpUnit,
            large = (REF_LARGE_SDP * fontSdpUnit).sp,
            header = (REF_HEADER_SDP * fontSdpUnit).sp,
            middle = (REF_MIDDLE_SDP * fontSdpUnit).sp,
            epg = (REF_EPG_SDP * fontSdpUnit).sp,
            small = (REF_SMALL_SDP * fontSdpUnit).sp,
            homeLive = (REF_HOME_LIVE_SDP * fontSdpUnit).sp,
            button = (REF_BUTTON_SDP * fontSdpUnit).sp,
            item = (REF_ITEM_SDP * fontSdpUnit).sp,
        )
    }
}

/**
 * Reference card geometry aligned with ROYAL Pro v5.1 `dimens.xml`:
 * - VOD card: `70:110`, image height `90`
 * - Season card: `60:100`, image height `80`
 */
@Immutable
data class RoyalCardTokens(
    val cardSdpUnit: Float,
    val vodWidth: Dp,
    val vodHeight: Dp,
    val vodImageHeight: Dp,
    val seasonWidth: Dp,
    val seasonHeight: Dp,
    val seasonImageHeight: Dp,
) {
    val vodAspectRatio: Float
        get() = REF_VOD_WIDTH_SDP / REF_VOD_HEIGHT_SDP

    val seasonAspectRatio: Float
        get() = REF_SEASON_WIDTH_SDP / REF_SEASON_HEIGHT_SDP

    companion object {
        const val REF_VOD_WIDTH_SDP = 70f
        const val REF_VOD_HEIGHT_SDP = 110f
        const val REF_VOD_IMAGE_HEIGHT_SDP = 90f
        const val REF_SEASON_WIDTH_SDP = 60f
        const val REF_SEASON_HEIGHT_SDP = 100f
        const val REF_SEASON_IMAGE_HEIGHT_SDP = 80f

        fun fromUnit(cardSdpUnit: Float): RoyalCardTokens = RoyalCardTokens(
            cardSdpUnit = cardSdpUnit,
            vodWidth = (REF_VOD_WIDTH_SDP * cardSdpUnit).dp,
            vodHeight = (REF_VOD_HEIGHT_SDP * cardSdpUnit).dp,
            vodImageHeight = (REF_VOD_IMAGE_HEIGHT_SDP * cardSdpUnit).dp,
            seasonWidth = (REF_SEASON_WIDTH_SDP * cardSdpUnit).dp,
            seasonHeight = (REF_SEASON_HEIGHT_SDP * cardSdpUnit).dp,
            seasonImageHeight = (REF_SEASON_IMAGE_HEIGHT_SDP * cardSdpUnit).dp,
        )
    }
}

/**
 * Reference D-Pad focus zoom fractions from `fractions.xml` (`1.06f`, `1.10f`, `1.14f`, `1.18f`).
 * Active on TV devices for couch-distance focus legibility; returns `1.0f` on touch-first devices.
 */
@Immutable
data class RoyalFocusZoomTokens(
    val enabled: Boolean,
    val xsmall: Float = REF_XSMALL,
    val small: Float = REF_SMALL,
    val medium: Float = REF_MEDIUM,
    val large: Float = REF_LARGE,
) {
    fun factorFor(level: RoyalFocusZoomLevel, focused: Boolean): Float {
        if (!enabled || !focused) return 1.0f
        return when (level) {
            RoyalFocusZoomLevel.NONE -> 1.0f
            RoyalFocusZoomLevel.XSMALL -> xsmall
            RoyalFocusZoomLevel.SMALL -> small
            RoyalFocusZoomLevel.MEDIUM -> medium
            RoyalFocusZoomLevel.LARGE -> large
        }
    }

    companion object {
        const val REF_XSMALL = 1.06f
        const val REF_SMALL = 1.10f
        const val REF_MEDIUM = 1.14f
        const val REF_LARGE = 1.18f

        val Tv = RoyalFocusZoomTokens(enabled = true)
        val Touch = RoyalFocusZoomTokens(enabled = false)
    }
}

@Immutable
data class RoyalDeviceUiProfile(
    val isTv: Boolean,
    val isTouchDevice: Boolean,
    val formFactor: RoyalDeviceFormFactor,
    val densityBucket: RoyalDensityBucket,
    val densityDpi: Int,
    val smallestScreenWidthDp: Int,
    val screenWidthDp: Int,
    val screenHeightDp: Int,
    val sizeClass: RoyalScreenSizeClass,
    val uiScale: Float,
    val typography: RoyalTypographyTokens,
    val cards: RoyalCardTokens,
    val focusZoom: RoyalFocusZoomTokens,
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
            isAmazonTv: Boolean = false,
        ): RoyalDeviceUiProfile {
            val safeSwdp = smallestScreenWidthDp.coerceAtLeast(320)
            val safeWidthDp = screenWidthDp.coerceAtLeast(safeSwdp)
            val safeHeightDp = screenHeightDp.coerceAtLeast(320)
            val densityBucket = RoyalDensityBucket.fromDensityDpi(densityDpi)
            val sizeClass = RoyalScreenSizeClass.fromSmallestWidthDp(safeSwdp)
            val formFactor = when {
                isAmazonTv -> RoyalDeviceFormFactor.AMAZON_TV
                isTv -> RoyalDeviceFormFactor.TV
                sizeClass == RoyalScreenSizeClass.EXPANDED -> RoyalDeviceFormFactor.TABLET
                else -> RoyalDeviceFormFactor.MOBILE
            }

            val densityScaleBias = when (densityBucket) {
                RoyalDensityBucket.LDPI,
                RoyalDensityBucket.MDPI,
                -> 0.94f
                RoyalDensityBucket.TVDPI -> 1.04f
                RoyalDensityBucket.HDPI -> 0.98f
                RoyalDensityBucket.XHDPI -> 1.00f
                RoyalDensityBucket.XXHDPI -> 1.03f
                RoyalDensityBucket.XXXHDPI -> 1.06f
            }

            val swdpFactor = (safeSwdp / 300f).coerceIn(1.05f, 2.20f)
            val baseScale = when {
                isTv && safeSwdp >= 600 -> 1.20f
                isTv -> 1.14f
                sizeClass == RoyalScreenSizeClass.EXPANDED -> 1.12f
                sizeClass == RoyalScreenSizeClass.MEDIUM -> 1.05f
                else -> 1.0f
            }
            val uiScale = (baseScale * (if (isTv) 1.0f else densityScaleBias)).coerceIn(0.92f, 1.30f)

            val fontSdpUnit = when {
                isTv -> (swdpFactor * 0.92f * densityScaleBias).coerceIn(1.48f, 1.84f)
                sizeClass == RoyalScreenSizeClass.EXPANDED -> (swdpFactor * 0.80f * densityScaleBias).coerceIn(1.42f, 1.72f)
                else -> (swdpFactor * 1.16f * densityScaleBias).coerceIn(1.38f, 1.60f)
            }
            val cardSdpUnit = when {
                isTv -> (swdpFactor * 1.02f * densityScaleBias).coerceIn(1.75f, 2.05f)
                sizeClass == RoyalScreenSizeClass.EXPANDED -> (swdpFactor * 0.90f * densityScaleBias).coerceIn(1.65f, 1.90f)
                else -> (swdpFactor * 1.25f * densityScaleBias).coerceIn(1.50f, 1.72f)
            }

            val typography = RoyalTypographyTokens.fromUnit(fontSdpUnit)
            val cards = RoyalCardTokens.fromUnit(cardSdpUnit)
            val focusZoom = if (isTv) RoyalFocusZoomTokens.Tv else RoyalFocusZoomTokens.Touch
            val isExpanded = isTv || sizeClass == RoyalScreenSizeClass.EXPANDED

            return RoyalDeviceUiProfile(
                isTv = isTv,
                isTouchDevice = isTouchDevice,
                formFactor = formFactor,
                densityBucket = densityBucket,
                densityDpi = densityDpi,
                smallestScreenWidthDp = safeSwdp,
                screenWidthDp = safeWidthDp,
                screenHeightDp = safeHeightDp,
                sizeClass = sizeClass,
                uiScale = uiScale,
                typography = typography,
                cards = cards,
                focusZoom = focusZoom,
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
                titleTextSize = typography.header,
                headingTextSize = typography.middle,
                bodyTextSize = typography.small,
                captionTextSize = typography.button,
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
    fun isAmazonTvDevice(): Boolean = runCatching {
        val manufacturer = Build.MANUFACTURER.orEmpty().lowercase(Locale.ROOT)
        val model = Build.MODEL.orEmpty()
        manufacturer.contains("amazon") || model.contains("AFT")
    }.getOrDefault(false)

    @Suppress("DEPRECATION")
    fun isTvDevice(context: Context): Boolean = runCatching {
        if (isAmazonTvDevice()) return true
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
        val isAmazon = isAmazonTvDevice()
        val isTv = isAmazon || isTvDevice(context)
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
            isAmazonTv = isAmazon,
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
