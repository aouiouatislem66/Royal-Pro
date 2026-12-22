package com.m3u.core.foundation.royal

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class RoyalJsonParserTest {
    @Test
    fun `parses obfuscated data envelope with optional url fields`() {
        val innerJson = """
            {
              "banned": false,
              "mac_registered": true,
              "mac_address": "02:AA:BB:CC:DD:EE",
              "device_key": "482910",
              "expire_date": "2027-06-01 00:00:00",
              "is_trial": "0",
              "subtitle_url": "",
              "msg_active": 1,
              "msg_title": "Welcome",
              "msg_body": "Hello",
              "tg_active": true,
              "tg_url": "https://t.me/royalpro_support",
              "android_testing": { "ibo": true, "vu": false },
              "urls": [
                { "id": 1, "name": "Main Xtream", "url": "http://example.com:8080/get.php?username=u&password=p" },
                { "id": "2", "name": "Portal", "url": "http://portal.example/c/?stalker_mac=00:1A:79:11:22:33", "type": "stalker", "is_protected": "1" }
              ]
            }
        """.trimIndent()
        val wrapped = buildJsonObject {
            put("data", RoyalPayloadCodec.encodeObfuscated(innerJson, Random(3)))
        }.toString()

        val parsed = RoyalJsonParser.parseAuthResponse(wrapped)
        assertFalse(parsed.banned)
        assertTrue(parsed.appInfo.macRegistered)
        assertEquals("02:AA:BB:CC:DD:EE", parsed.appInfo.macAddress)
        assertEquals("482910", parsed.appInfo.deviceKey)
        assertEquals(ROYAL_DEFAULT_SUBTITLE_URL, parsed.appInfo.subtitleUrl)
        assertEquals(2, parsed.appInfo.urls.size)
        assertNull(parsed.appInfo.urls[0].type)
        assertEquals("stalker", parsed.appInfo.urls[1].type)
        assertEquals("1", parsed.appInfo.urls[1].isProtected)
        assertTrue(parsed.appInfo.testingModel.isIbo)
        assertFalse(parsed.appInfo.testingModel.isVu)
        assertTrue(parsed.notice.msgActive)
        assertEquals("Welcome", parsed.notice.msgTitle)
        assertTrue(parsed.notice.tgActive)
    }

    @Test
    fun `parses plain json ban response safely`() {
        val raw = """{"banned": true, "mac_address": "02:11:22:33:44:55", "device_key": "123456"}"""
        val parsed = RoyalJsonParser.parseAuthResponse(raw)
        assertTrue(parsed.banned)
        assertEquals("02:11:22:33:44:55", parsed.appInfo.macAddress)
        assertTrue(parsed.appInfo.urls.isEmpty())
    }

    @Test
    fun `encode and decode cached AppInfoModel round trips`() {
        val model = AppInfoModel(
            macAddress = "02:DE:AD:BE:EF:01",
            deviceKey = "990011",
            expiredDate = "2028-01-01 12:00:00",
            urls = listOf(RoyalUrlEntry(id = "7", name = "Backup", url = "https://example.org/list.m3u", type = "m3u")),
            msgActive = true,
            msgTitle = "Notice",
            msgBody = "Body",
            tgActive = true,
            tgUrl = "https://t.me/royalpro_support",
        )
        val encoded = RoyalJsonParser.encodeAppInfo(model)
        val decoded = RoyalJsonParser.decodeAppInfoOrNull(encoded)
        assertNotNull(decoded)
        assertEquals(model.macAddress, decoded.macAddress)
        assertEquals(model.deviceKey, decoded.deviceKey)
        assertEquals(model.urls, decoded.urls)
        assertEquals("3.99$ | 1000 DA/دج", decoded.price)
        assertEquals(ROYAL_DEFAULT_SUBTITLE_URL, decoded.subtitleUrl)
        assertTrue(decoded.msgActive)
        assertEquals("Notice", decoded.msgTitle)
        assertTrue(decoded.tgActive)
    }

    @Test
    fun `parses languages json and resolves selected language words with fallback`() {
        val raw = """
            [
              {
                "id": "1",
                "code": "en",
                "name": "English",
                "words": {
                  "str_continue": "Continue",
                  "playlist_is_not_working": "Playlist failed"
                }
              },
              {
                "id": "2",
                "code": "fr",
                "name": "Français",
                "words": {
                  "str_continue": "Continuer",
                  "cancel": "Annuler",
                  "playlist_is_not_working": "Playlist invalide"
                }
              }
            ]
        """.trimIndent()
        val parsed = RoyalJsonParser.parseLanguages(raw)
        assertEquals(2, parsed.size)
        val frWords = RoyalJsonParser.resolveWordsForLanguage(parsed, "fr-FR")
        assertEquals("Continuer", frWords.strContinue)
        assertEquals("Annuler", frWords.cancel)
        assertEquals("Playlist invalide", frWords.playlistIsNotWorking)

        val fallbackWords = RoyalJsonParser.resolveWordsForLanguage(parsed, "de")
        assertEquals("Playlist failed", fallbackWords.playlistIsNotWorking)
        assertEquals(WordModels(), RoyalJsonParser.resolveWordsForLanguage(emptyList(), "en"))
    }

    @Test
    fun `rejects error json missing data and blank data field`() {
        assertTrue(runCatching { RoyalJsonParser.parseAuthResponse("""{"error":"forbidden"}""") }.isFailure)
        assertTrue(runCatching { RoyalJsonParser.parseAuthResponse("""{"data":"   "}""") }.isFailure)
    }

    @Test
    fun `encode and decode panel playlist bindings round trips`() {
        val bindings = listOf(
            RoyalPanelPlaylistBinding(
                bindingKey = "panel|12|02:aa:bb:cc:dd:ee",
                panelId = "12",
                rawUrl = "http://panel.example:8080/get.php?username=u&password=p",
                macAddress = "02:AA:BB:CC:DD:EE",
                roomPlaylistUrl = "http://panel.example:8080/player_api.php?username=u&password=p&type=live",
                credentialFingerprint = "xtream|http://panel.example:8080|u|p",
                lastSyncedEpochSeconds = 1_766_000_000L,
            ),
        )
        val encoded = RoyalJsonParser.encodePanelBindings(bindings)
        val decoded = RoyalJsonParser.decodePanelBindings(encoded)
        assertEquals(bindings, decoded)
    }
}
