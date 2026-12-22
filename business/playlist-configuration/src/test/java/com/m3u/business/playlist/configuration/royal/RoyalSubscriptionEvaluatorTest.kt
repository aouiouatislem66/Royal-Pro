package com.m3u.business.playlist.configuration.royal

import com.m3u.core.foundation.royal.AppInfoModel
import com.m3u.core.foundation.royal.ROYAL_FIFTEEN_DAYS_MILLIS
import com.m3u.core.foundation.royal.RoyalUrlEntry
import com.m3u.core.foundation.royal.WordModels
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RoyalSubscriptionEvaluatorTest {
    private val baseTime = Instant.parse("2026-06-01T12:00:00Z")
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneOffset.UTC)

    @Test
    fun `banned flag overrides valid expiration date`() {
        val futureDate = formatter.format(baseTime.plusMillis(ROYAL_FIFTEEN_DAYS_MILLIS * 4))
        val decision = RoyalSubscriptionEvaluator.evaluate(
            banned = true,
            appInfo = AppInfoModel(expiredDate = futureDate, urls = listOf(RoyalUrlEntry("1", "Main", "http://a"))),
            nowEpochMillis = baseTime.toEpochMilli(),
            zoneId = ZoneOffset.UTC,
        )
        assertIs<RoyalSubscriptionDecision.ShowBanned>(decision)
    }

    @Test
    fun `active subscription with playlists routes automatically`() {
        val futureDate = formatter.format(baseTime.plusMillis(ROYAL_FIFTEEN_DAYS_MILLIS + 86_400_000L))
        val decision = RoyalSubscriptionEvaluator.evaluate(
            banned = false,
            appInfo = AppInfoModel(expiredDate = futureDate, urls = listOf(RoyalUrlEntry("1", "Main", "http://a"))),
            nowEpochMillis = baseTime.toEpochMilli(),
            zoneId = ZoneOffset.UTC,
        )
        assertIs<RoyalSubscriptionDecision.ProceedToRouting>(decision)
    }

    @Test
    fun `active subscription with no playlists shows no-playlist notice`() {
        val futureDate = formatter.format(baseTime.plusMillis(ROYAL_FIFTEEN_DAYS_MILLIS * 2))
        val decision = RoyalSubscriptionEvaluator.evaluate(
            banned = false,
            appInfo = AppInfoModel(expiredDate = futureDate, urls = emptyList()),
            nowEpochMillis = baseTime.toEpochMilli(),
            zoneId = ZoneOffset.UTC,
        )
        val notice = assertIs<RoyalSubscriptionDecision.ShowNotice>(decision)
        assertEquals(RoyalNoticeKind.NO_PLAYLIST, notice.kind)
        assertEquals(0, notice.dialogState)
        assertEquals("", notice.title)
        assertEquals(WordModels().noPlaylistDescription, notice.description)
        assertTrue(notice.canContinue)
    }

    @Test
    fun `expiring within 15 days shows remaining days notice`() {
        val words = WordModels()
        val soonDate = formatter.format(baseTime.plusMillis(5L * 86_400_000L + 3_600_000L))
        val decision = RoyalSubscriptionEvaluator.evaluate(
            banned = false,
            appInfo = AppInfoModel(
                expiredDate = soonDate,
                urls = listOf(
                    RoyalUrlEntry("1", "Main", "http://a"),
                    RoyalUrlEntry("2", "Backup", "http://b"),
                ),
            ),
            words = words,
            nowEpochMillis = baseTime.toEpochMilli(),
            zoneId = ZoneOffset.UTC,
        )
        val notice = assertIs<RoyalSubscriptionDecision.ShowNotice>(decision)
        assertEquals(RoyalNoticeKind.EXPIRING_SOON, notice.kind)
        assertEquals(2, notice.dialogState)
        assertEquals(5, notice.remainingDays)
        assertEquals("${words.subRemaining} 5 ${words.days}", notice.title)
        assertEquals(words.toAddManage, notice.description)
        assertTrue(notice.canContinue)

        val demoDecision = RoyalSubscriptionEvaluator.evaluate(
            banned = false,
            appInfo = AppInfoModel(
                expiredDate = soonDate,
                urls = listOf(RoyalUrlEntry("0", "Demo", "http://demo")),
            ),
            words = words,
            nowEpochMillis = baseTime.toEpochMilli(),
            zoneId = ZoneOffset.UTC,
        )
        val demoNotice = assertIs<RoyalSubscriptionDecision.ShowNotice>(demoDecision)
        assertEquals(1, demoNotice.dialogState)
        assertEquals(words.noPlaylistDescription, demoNotice.description)
    }

    @Test
    fun `expired trial and expired paid states block continuation`() {
        val words = WordModels()
        val pastDate = formatter.format(baseTime.minusMillis(86_400_000L))
        val trialDecision = RoyalSubscriptionEvaluator.evaluate(
            banned = false,
            appInfo = AppInfoModel(expiredDate = pastDate, isTrial = 1),
            words = words,
            nowEpochMillis = baseTime.toEpochMilli(),
            zoneId = ZoneOffset.UTC,
        )
        val trialNotice = assertIs<RoyalSubscriptionDecision.ShowNotice>(trialDecision)
        assertEquals(RoyalNoticeKind.TRIAL_ENDED, trialNotice.kind)
        assertEquals(-1, trialNotice.dialogState)
        assertEquals(words.trialEnded, trialNotice.title)
        assertEquals("${words.toContinue} 3.99$ | 1000 DA/دج ${words.viaWebsite}", trialNotice.description)
        assertFalse(trialNotice.canContinue)

        val expiredDecision = RoyalSubscriptionEvaluator.evaluate(
            banned = false,
            appInfo = AppInfoModel(expiredDate = "", isTrial = 0),
            words = words,
            nowEpochMillis = baseTime.toEpochMilli(),
            zoneId = ZoneOffset.UTC,
        )
        val expiredNotice = assertIs<RoyalSubscriptionDecision.ShowNotice>(expiredDecision)
        assertEquals(RoyalNoticeKind.EXPIRED, expiredNotice.kind)
        assertEquals(-1, expiredNotice.dialogState)
        assertEquals(words.tvMacExpired, expiredNotice.title)
        assertFalse(expiredNotice.canContinue)
    }

    @Test
    fun `auto route entry respects id 0 guard for non amazon devices`() {
        val demoOnly = AppInfoModel(urls = listOf(RoyalUrlEntry(id = "0", name = "Demo", url = "")))
        assertNull(RoyalSubscriptionEvaluator.resolveAutoRouteEntry(demoOnly, selectedIndex = 0, isAmazon = false))
        assertNotNull(RoyalSubscriptionEvaluator.resolveAutoRouteEntry(demoOnly, selectedIndex = 0, isAmazon = true))

        val demoFirstMulti = AppInfoModel(
            urls = listOf(
                RoyalUrlEntry(id = "0", name = "Demo", url = "http://demo"),
                RoyalUrlEntry(id = "2", name = "Two", url = "http://two"),
            ),
        )
        assertNull(RoyalSubscriptionEvaluator.resolveAutoRouteEntry(demoFirstMulti, selectedIndex = 1, isAmazon = false))
        assertEquals("Two", RoyalSubscriptionEvaluator.resolveAutoRouteEntry(demoFirstMulti, selectedIndex = 1, isAmazon = true)?.name)

        val multi = AppInfoModel(
            urls = listOf(
                RoyalUrlEntry(id = "1", name = "One", url = "http://one"),
                RoyalUrlEntry(id = "2", name = "Two", url = "http://two"),
            ),
        )
        assertEquals("Two", RoyalSubscriptionEvaluator.resolveAutoRouteEntry(multi, selectedIndex = 1, isAmazon = false)?.name)
        assertEquals("Two", RoyalSubscriptionEvaluator.resolveAutoRouteEntry(multi, selectedIndex = 99, isAmazon = false)?.name)
    }

    @Test
    fun `startup state keeps splash gate active until READY and loader hidden`() {
        val initial = RoyalStartupUiState()
        assertTrue(initial.isLoaderVisible)
        assertTrue(initial.isStartupInProgress)
        assertEquals("", initial.macAddress)
        assertEquals("", initial.deviceKey)

        assertTrue(initial.copy(stage = RoyalSplashStage.AUTH, isLoaderVisible = true).isStartupInProgress)
        assertTrue(initial.copy(stage = RoyalSplashStage.SYNC, isLoaderVisible = true).isStartupInProgress)
        assertTrue(initial.copy(stage = RoyalSplashStage.READY, isLoaderVisible = true).isStartupInProgress)
        assertFalse(initial.copy(stage = RoyalSplashStage.READY, isLoaderVisible = false).isStartupInProgress)
    }
}
