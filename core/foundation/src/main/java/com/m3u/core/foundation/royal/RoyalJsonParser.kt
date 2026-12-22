package com.m3u.core.foundation.royal

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put

object RoyalJsonParser {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun parseAuthResponse(rawBody: String): RoyalAuthResponse {
        val outer = json.parseToJsonElement(rawBody) as? JsonObject
            ?: error("Auth response is not a JSON object.")
        val dataElement = outer["data"]
        val payload = when (dataElement) {
            is JsonObject -> dataElement
            is JsonPrimitive -> {
                val rawData = dataElement.contentOrNull.orEmpty().trim()
                require(rawData.isNotEmpty()) { "Auth response data field is empty." }
                val decoded = runCatching {
                    RoyalPayloadCodec.decodeObfuscated(rawData)
                }.getOrElse {
                    if (rawData.startsWith("{")) rawData else throw it
                }
                json.parseToJsonElement(decoded) as? JsonObject
                    ?: error("Decoded auth payload is not a JSON object.")
            }

            null -> {
                val hasKnownAuthField = outer.containsKey("banned") ||
                    outer.containsKey("mac_address") ||
                    outer.containsKey("device_key") ||
                    outer.containsKey("expire_date") ||
                    outer.containsKey("urls")
                require(hasKnownAuthField) { "Auth response missing data payload." }
                outer
            }

            else -> error("Unsupported auth response data format.")
        }

        val appInfo = parseAppInfoObject(payload)
        return RoyalAuthResponse(
            banned = appInfo.banned,
            appInfo = appInfo,
            notice = RoyalServerNotice(
                msgActive = appInfo.msgActive,
                msgTitle = appInfo.msgTitle,
                msgBody = appInfo.msgBody,
                tgActive = appInfo.tgActive,
                tgUrl = appInfo.tgUrl,
            ),
        )
    }

    fun encodeAppInfo(model: AppInfoModel): String = buildJsonObject {
        put("apk_link", model.apkLink)
        put("app_version", model.appVersion)
        put("device_key", model.deviceKey)
        put("expire_date", model.expiredDate)
        put("is_google_pay", model.isGooglePay)
        put("is_trial", model.isTrial)
        put("lock", model.lock)
        put("mac_address", model.macAddress)
        put("parent_control", model.parentControl)
        put("parent_synced", model.parentSynced)
        put("pin", model.pinCode)
        put("plan_id", model.planId)
        put("price", model.price)
        put("subtitle_url", model.subtitleUrl)
        put("mac_registered", model.macRegistered)
        put("banned", model.banned)
        put("msg_active", model.msgActive)
        put("msg_title", model.msgTitle)
        put("msg_body", model.msgBody)
        put("tg_active", model.tgActive)
        put("tg_url", model.tgUrl)
        put(
            "android_testing",
            buildJsonObject {
                put("ibo", model.testingModel.isIbo)
                put("vu", model.testingModel.isVu)
            },
        )
        put(
            "urls",
            buildJsonArray {
                model.urls.forEach { entry ->
                    add(
                        buildJsonObject {
                            put("id", entry.id)
                            put("name", entry.name)
                            put("url", entry.url)
                            entry.type?.let { put("type", it) }
                            put("is_protected", entry.isProtected)
                        },
                    )
                }
            },
        )
    }.toString()

    fun decodeAppInfoOrNull(rawJson: String?): AppInfoModel? {
        if (rawJson.isNullOrBlank()) return null
        return runCatching {
            val obj = json.parseToJsonElement(rawJson) as? JsonObject ?: return null
            parseAppInfoObject(obj)
        }.getOrNull()
    }

    fun encodePanelBindings(bindings: List<RoyalPanelPlaylistBinding>): String = buildJsonArray {
        bindings.forEach { binding ->
            add(
                buildJsonObject {
                    put("binding_key", binding.bindingKey)
                    put("panel_id", binding.panelId)
                    put("raw_url", binding.rawUrl)
                    put("mac_address", binding.macAddress)
                    put("room_playlist_url", binding.roomPlaylistUrl)
                    put("credential_fingerprint", binding.credentialFingerprint)
                    put("last_synced_epoch_seconds", binding.lastSyncedEpochSeconds)
                },
            )
        }
    }.toString()

    fun decodePanelBindings(rawJson: String?): List<RoyalPanelPlaylistBinding> {
        if (rawJson.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = json.parseToJsonElement(rawJson) as? JsonArray ?: return emptyList()
            array.mapNotNull { element ->
                val obj = element as? JsonObject ?: return@mapNotNull null
                val key = obj.optString("binding_key", "").trim()
                val roomUrl = obj.optString("room_playlist_url", "").trim()
                if (key.isEmpty() || roomUrl.isEmpty()) return@mapNotNull null
                RoyalPanelPlaylistBinding(
                    bindingKey = key,
                    panelId = obj.optString("panel_id", ""),
                    rawUrl = obj.optString("raw_url", ""),
                    macAddress = obj.optString("mac_address", ""),
                    roomPlaylistUrl = roomUrl,
                    credentialFingerprint = obj.optString("credential_fingerprint", ""),
                    lastSyncedEpochSeconds = obj.optString("last_synced_epoch_seconds", "0")
                        .toLongOrNull() ?: 0L,
                )
            }
        }.getOrDefault(emptyList())
    }

    fun parseLanguages(rawJson: String?): List<LanguageModel> {
        if (rawJson.isNullOrBlank()) return emptyList()
        return runCatching {
            val root = json.parseToJsonElement(rawJson)
            val array = when (root) {
                is JsonArray -> root
                is JsonObject -> (root["languages"] as? JsonArray)
                    ?: (root["data"] as? JsonArray)
                    ?: return emptyList()

                else -> return emptyList()
            }
            array.mapNotNull { element ->
                val obj = element as? JsonObject ?: return@mapNotNull null
                val wordsObj = (obj["words"] as? JsonObject) ?: (obj["words_model"] as? JsonObject)
                LanguageModel(
                    id = obj.optString("id", ""),
                    code = obj.optString("code", ""),
                    name = obj.optString("name", ""),
                    words = parseWordModels(wordsObj),
                )
            }
        }.getOrDefault(emptyList())
    }

    fun resolveWordsForLanguage(
        languages: List<LanguageModel>,
        languageCode: String,
    ): WordModels {
        if (languages.isEmpty()) return WordModels()
        val normalized = languageCode.trim().lowercase()
        val primaryCode = normalized.substringBefore('-').substringBefore('_')
        val matched = languages.firstOrNull { it.code.equals(normalized, ignoreCase = true) }
            ?: languages.firstOrNull { it.code.equals(primaryCode, ignoreCase = true) }
            ?: languages.firstOrNull { it.code.equals("en", ignoreCase = true) }
            ?: languages.firstOrNull()
        return matched?.words ?: WordModels()
    }

    private fun parseWordModels(obj: JsonObject?): WordModels {
        val defaults = WordModels()
        if (obj == null) return defaults
        return WordModels(
            noPlaylistDescription = obj.optNonBlank("no_playlist_description", defaults.noPlaylistDescription),
            subRemaining = obj.optNonBlank("sub_remaining", defaults.subRemaining),
            days = obj.optNonBlank("days", defaults.days),
            toAddManage = obj.optNonBlank("to_add_manage", defaults.toAddManage),
            trialEnded = obj.optNonBlank("trial_ended", defaults.trialEnded),
            tvMacExpired = obj.optNonBlank("tv_mac_expired", defaults.tvMacExpired),
            toContinue = obj.optNonBlank("to_continue", defaults.toContinue),
            viaWebsite = obj.optNonBlank("via_website", defaults.viaWebsite),
            exit = obj.optNonBlank("exit", defaults.exit),
            exitDescription = obj.optNonBlank("exit_description", defaults.exitDescription),
            strYes = obj.optNonBlank("str_yes", obj.optNonBlank("yes", defaults.strYes)),
            no = obj.optNonBlank("no", defaults.no),
            playlistIsNotWorking = obj.optNonBlank("playlist_is_not_working", defaults.playlistIsNotWorking),
            strContinue = obj.optNonBlank("str_continue", obj.optNonBlank("continue", defaults.strContinue)),
            cancel = obj.optNonBlank("cancel", defaults.cancel),
            deviceKey = obj.optNonBlank("device_key", defaults.deviceKey),
            ok = obj.optNonBlank("ok", defaults.ok),
            openWebsite = obj.optNonBlank("open_website", defaults.openWebsite),
            macAddress = obj.optNonBlank("mac_address", defaults.macAddress),
        )
    }

    private fun parseAppInfoObject(obj: JsonObject): AppInfoModel {
        val testingObj = obj["android_testing"] as? JsonObject
        val urlsArray = obj["urls"] as? JsonArray
        val urls = urlsArray?.mapNotNull { element ->
            val item = element as? JsonObject ?: return@mapNotNull null
            RoyalUrlEntry(
                id = item.optString("id", ""),
                name = item.optString("name", ""),
                url = item.optString("url", ""),
                type = item.optNullableString("type"),
                isProtected = item.optString("is_protected", "0").ifEmpty { "0" },
            )
        }.orEmpty()

        return AppInfoModel(
            apkLink = obj.optString("apk_link", ""),
            appVersion = obj.optString("app_version", ROYAL_APP_VERSION)
                .ifEmpty { ROYAL_APP_VERSION },
            deviceKey = obj.optString("device_key", ""),
            expiredDate = obj.optString("expire_date", ""),
            isGooglePay = obj.optBoolean("is_google_pay", false),
            isTrial = obj.optInt("is_trial", 0),
            lock = obj.optInt("lock", 0),
            macAddress = obj.optString("mac_address", ""),
            parentControl = obj.optString("parent_control", "0000").ifEmpty { "0000" },
            parentSynced = obj.optInt("parent_synced", 0),
            pinCode = obj.optString("pin", "0000").ifEmpty { "0000" },
            planId = obj.optString("plan_id", ""),
            price = obj.optString("price", "3.99$ | 1000 DA/دج")
                .ifEmpty { "3.99$ | 1000 DA/دج" },
            urls = urls,
            subtitleUrl = obj.optString("subtitle_url", ROYAL_DEFAULT_SUBTITLE_URL)
                .ifEmpty { ROYAL_DEFAULT_SUBTITLE_URL },
            macRegistered = obj.optBoolean("mac_registered", false),
            testingModel = AndroidTestingModel(
                isIbo = testingObj?.optBoolean("ibo", false) ?: false,
                isVu = testingObj?.optBoolean("vu", false) ?: false,
            ),
            banned = obj.optBoolean("banned", false),
            msgActive = obj.optBoolean("msg_active", false),
            msgTitle = obj.optString("msg_title", ""),
            msgBody = obj.optString("msg_body", ""),
            tgActive = obj.optBoolean("tg_active", false),
            tgUrl = obj.optString("tg_url", ""),
        )
    }

    private fun JsonObject.optNonBlank(key: String, defaultValue: String): String =
        optString(key, defaultValue).trim().ifEmpty { defaultValue }

    private fun JsonObject.optString(key: String, defaultValue: String): String {
        val primitive = this[key] as? JsonPrimitive ?: return defaultValue
        return primitive.contentOrNull ?: defaultValue
    }

    private fun JsonObject.optNullableString(key: String): String? {
        val element: JsonElement = this[key] ?: return null
        val primitive = element as? JsonPrimitive ?: return null
        return primitive.contentOrNull?.takeIf(String::isNotBlank)
    }

    private fun JsonObject.optInt(key: String, defaultValue: Int): Int {
        val primitive = this[key] as? JsonPrimitive ?: return defaultValue
        return primitive.intOrNull
            ?: primitive.contentOrNull?.toIntOrNull()
            ?: if (primitive.booleanOrNull == true) 1 else defaultValue
    }

    private fun JsonObject.optBoolean(key: String, defaultValue: Boolean): Boolean {
        val primitive = this[key] as? JsonPrimitive ?: return defaultValue
        primitive.booleanOrNull?.let { return it }
        primitive.intOrNull?.let { return it != 0 }
        return when (primitive.contentOrNull?.trim()?.lowercase()) {
            "true", "1", "yes" -> true
            "false", "0", "no" -> false
            else -> defaultValue
        }
    }
}
