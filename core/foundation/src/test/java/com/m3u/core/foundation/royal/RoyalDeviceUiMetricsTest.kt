package com.m3u.core.foundation.royal

import com.m3u.core.foundation.royal.ui.RoyalCardTokens
import com.m3u.core.foundation.royal.ui.RoyalDensityBucket
import com.m3u.core.foundation.royal.ui.RoyalDeviceUiProfile
import com.m3u.core.foundation.royal.ui.RoyalFocusZoomLevel
import com.m3u.core.foundation.royal.ui.RoyalFocusZoomTokens
import com.m3u.core.foundation.royal.ui.RoyalScreenSizeClass
import com.m3u.core.foundation.royal.ui.RoyalTypographyTokens
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RoyalDeviceUiMetricsTest {
    @Test
    fun `density bucket classifies tvdpi through xxxhdpi accurately`() {
        assertEquals(RoyalDensityBucket.LDPI, RoyalDensityBucket.fromDensityDpi(120))
        assertEquals(RoyalDensityBucket.MDPI, RoyalDensityBucket.fromDensityDpi(160))
        assertEquals(RoyalDensityBucket.TVDPI, RoyalDensityBucket.fromDensityDpi(213))
        assertEquals(RoyalDensityBucket.HDPI, RoyalDensityBucket.fromDensityDpi(240))
        assertEquals(RoyalDensityBucket.XHDPI, RoyalDensityBucket.fromDensityDpi(320))
        assertEquals(RoyalDensityBucket.XXHDPI, RoyalDensityBucket.fromDensityDpi(480))
        assertEquals(RoyalDensityBucket.XXXHDPI, RoyalDensityBucket.fromDensityDpi(640))
    }

    @Test
    fun `phone and tablet profiles distinguish form factor and disable tv focus zoom`() {
        val phone = RoyalDeviceUiProfile.create(
            isTv = false,
            isTouchDevice = true,
            densityDpi = 480,
            smallestScreenWidthDp = 392,
            screenWidthDp = 850,
            screenHeightDp = 392,
        )
        assertFalse(phone.isTv)
        assertEquals(RoyalDeviceFormFactor.MOBILE, phone.formFactor)
        assertFalse(phone.autoRequestInitialFocus)
        assertTrue(phone.dpadFocusEnabled)
        assertFalse(phone.focusZoom.enabled)
        assertEquals(1.0f, phone.focusZoom.factorFor(RoyalFocusZoomLevel.LARGE, focused = true))
        assertEquals(RoyalDensityBucket.XXHDPI, phone.densityBucket)
        assertEquals(RoyalScreenSizeClass.COMPACT, phone.sizeClass)
        assertEquals(3, phone.settingsGridColumns)
        assertEquals("xxhdpi · sw392dp", phone.densityAndSizeBadge)

        val tablet = RoyalDeviceUiProfile.create(
            isTv = false,
            isTouchDevice = true,
            densityDpi = 320,
            smallestScreenWidthDp = 720,
            screenWidthDp = 1280,
            screenHeightDp = 720,
        )
        assertFalse(tablet.isTv)
        assertEquals(RoyalDeviceFormFactor.TABLET, tablet.formFactor)
        assertEquals(RoyalScreenSizeClass.EXPANDED, tablet.sizeClass)
        assertEquals(4, tablet.settingsGridColumns)
        assertFalse(tablet.focusZoom.enabled)
    }

    @Test
    fun `tv profile enables initial focus and exact fractions xml zoom factors`() {
        val tv = RoyalDeviceUiProfile.create(
            isTv = true,
            isTouchDevice = false,
            densityDpi = 213,
            smallestScreenWidthDp = 540,
            screenWidthDp = 960,
            screenHeightDp = 540,
        )
        assertTrue(tv.isTv)
        assertEquals(RoyalDeviceFormFactor.TV, tv.formFactor)
        assertTrue(tv.isLargeScreen)
        assertTrue(tv.autoRequestInitialFocus)
        assertTrue(tv.dpadFocusEnabled)
        assertEquals(RoyalDensityBucket.TVDPI, tv.densityBucket)
        assertEquals(RoyalScreenSizeClass.MEDIUM, tv.sizeClass)
        assertEquals(4, tv.settingsGridColumns)
        assertEquals("tvdpi · sw540dp", tv.densityAndSizeBadge)

        assertTrue(tv.focusZoom.enabled)
        assertEquals(RoyalFocusZoomTokens.REF_XSMALL, tv.focusZoom.xsmall)
        assertEquals(RoyalFocusZoomTokens.REF_SMALL, tv.focusZoom.small)
        assertEquals(RoyalFocusZoomTokens.REF_MEDIUM, tv.focusZoom.medium)
        assertEquals(RoyalFocusZoomTokens.REF_LARGE, tv.focusZoom.large)
        assertEquals(1.06f, tv.focusZoom.factorFor(RoyalFocusZoomLevel.XSMALL, focused = true))
        assertEquals(1.10f, tv.focusZoom.factorFor(RoyalFocusZoomLevel.SMALL, focused = true))
        assertEquals(1.14f, tv.focusZoom.factorFor(RoyalFocusZoomLevel.MEDIUM, focused = true))
        assertEquals(1.18f, tv.focusZoom.factorFor(RoyalFocusZoomLevel.LARGE, focused = true))
        assertEquals(1.0f, tv.focusZoom.factorFor(RoyalFocusZoomLevel.LARGE, focused = false))
        assertEquals(1.0f, tv.focusZoom.factorFor(RoyalFocusZoomLevel.NONE, focused = true))

        val fireTv = RoyalDeviceUiProfile.create(
            isTv = true,
            isTouchDevice = false,
            densityDpi = 320,
            smallestScreenWidthDp = 540,
            screenWidthDp = 960,
            screenHeightDp = 540,
            isAmazonTv = true,
        )
        assertEquals(RoyalDeviceFormFactor.AMAZON_TV, fireTv.formFactor)
    }

    @Test
    fun `typography and card tokens preserve exact royal reference sdp ratios across densities`() {
        val densities = listOf(213, 240, 320, 480, 640)
        for (dpi in densities) {
            val tvProfile = RoyalDeviceUiProfile.create(
                isTv = true,
                isTouchDevice = false,
                densityDpi = dpi,
                smallestScreenWidthDp = 540,
                screenWidthDp = 960,
                screenHeightDp = 540,
            )
            val phoneProfile = RoyalDeviceUiProfile.create(
                isTv = false,
                isTouchDevice = true,
                densityDpi = dpi,
                smallestScreenWidthDp = 360,
                screenWidthDp = 800,
                screenHeightDp = 360,
            )

            for (profile in listOf(tvProfile, phoneProfile)) {
                val t = profile.typography
                assertClose(t.large.value / t.fontSdpUnit, RoyalTypographyTokens.REF_LARGE_SDP)
                assertClose(t.header.value / t.fontSdpUnit, RoyalTypographyTokens.REF_HEADER_SDP)
                assertClose(t.middle.value / t.fontSdpUnit, RoyalTypographyTokens.REF_MIDDLE_SDP)
                assertClose(t.epg.value / t.fontSdpUnit, RoyalTypographyTokens.REF_EPG_SDP)
                assertClose(t.small.value / t.fontSdpUnit, RoyalTypographyTokens.REF_SMALL_SDP)
                assertClose(t.homeLive.value / t.fontSdpUnit, RoyalTypographyTokens.REF_HOME_LIVE_SDP)
                assertClose(t.button.value / t.fontSdpUnit, RoyalTypographyTokens.REF_BUTTON_SDP)
                assertClose(t.item.value / t.fontSdpUnit, RoyalTypographyTokens.REF_ITEM_SDP)
                assertEquals(t.small, t.homeLive)
                assertEquals(t.button, t.item)

                val c = profile.cards
                assertClose(c.vodWidth.value / c.vodHeight.value, 70f / 110f)
                assertClose(c.vodImageHeight.value / c.vodHeight.value, 90f / 110f)
                assertClose(c.seasonWidth.value / c.seasonHeight.value, 60f / 100f)
                assertClose(c.seasonImageHeight.value / c.seasonHeight.value, 80f / 100f)
                assertClose(c.vodAspectRatio, RoyalCardTokens.REF_VOD_WIDTH_SDP / RoyalCardTokens.REF_VOD_HEIGHT_SDP)
                assertClose(c.seasonAspectRatio, RoyalCardTokens.REF_SEASON_WIDTH_SDP / RoyalCardTokens.REF_SEASON_HEIGHT_SDP)
            }

            // TV typography and cards scale larger than compact phone for couch-distance readability
            assertTrue(tvProfile.typography.header.value > phoneProfile.typography.header.value)
            assertTrue(tvProfile.cards.vodHeight.value > phoneProfile.cards.vodHeight.value)
        }
    }

    private fun assertClose(actual: Float, expected: Float, tolerance: Float = 0.001f) {
        assertTrue(
            abs(actual - expected) <= tolerance,
            "Expected $expected ± $tolerance but got $actual",
        )
    }
}
