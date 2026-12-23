package com.m3u.core.foundation.royal

import com.m3u.core.foundation.royal.ui.RoyalDensityBucket
import com.m3u.core.foundation.royal.ui.RoyalDeviceUiProfile
import com.m3u.core.foundation.royal.ui.RoyalScreenSizeClass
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
    fun `phone profile uses compact touch defaults`() {
        val phone = RoyalDeviceUiProfile.create(
            isTv = false,
            isTouchDevice = true,
            densityDpi = 480,
            smallestScreenWidthDp = 392,
            screenWidthDp = 850,
            screenHeightDp = 392,
        )
        assertFalse(phone.isTv)
        assertFalse(phone.autoRequestInitialFocus)
        assertTrue(phone.dpadFocusEnabled)
        assertEquals(RoyalDensityBucket.XXHDPI, phone.densityBucket)
        assertEquals(RoyalScreenSizeClass.COMPACT, phone.sizeClass)
        assertEquals(3, phone.settingsGridColumns)
        assertEquals("xxhdpi · sw392dp", phone.densityAndSizeBadge)
    }

    @Test
    fun `tv profile enables initial focus and expanded couch metrics`() {
        val tv = RoyalDeviceUiProfile.create(
            isTv = true,
            isTouchDevice = false,
            densityDpi = 213,
            smallestScreenWidthDp = 540,
            screenWidthDp = 960,
            screenHeightDp = 540,
        )
        assertTrue(tv.isTv)
        assertTrue(tv.isLargeScreen)
        assertTrue(tv.autoRequestInitialFocus)
        assertTrue(tv.dpadFocusEnabled)
        assertEquals(RoyalDensityBucket.TVDPI, tv.densityBucket)
        assertEquals(RoyalScreenSizeClass.MEDIUM, tv.sizeClass)
        assertEquals(4, tv.settingsGridColumns)
        assertEquals("tvdpi · sw540dp", tv.densityAndSizeBadge)
    }
}
