package com.m3u.data.royal

import android.util.Log
import com.m3u.core.foundation.royal.AppInfoModel
import com.m3u.core.foundation.royal.ROYAL_APP_VERSION
import com.m3u.core.foundation.royal.ROYAL_AUTH_PATH_PREFIX
import com.m3u.core.foundation.royal.ROYAL_FALLBACK_API_URL
import com.m3u.core.foundation.royal.ROYAL_PRIMARY_API_URL
import com.m3u.core.foundation.royal.RoyalAuthResponse
import com.m3u.core.foundation.royal.RoyalJsonParser
import com.m3u.core.foundation.royal.RoyalPayloadCodec
import com.m3u.data.api.ProviderOkhttpClient
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import timber.log.Timber

@Singleton
internal class RoyalAuthRepositoryImpl @Inject constructor(
    @ProviderOkhttpClient okHttpClient: OkHttpClient,
    private val preferencesStore: RoyalPreferencesStore,
    private val headerProvider: RoyalAuthHeaderProvider,
) : RoyalAuthRepository {
    private val timber = Timber.tag("RoyalAuthRepository")
    private val client: OkHttpClient = okHttpClient.newBuilder()
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .callTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .retryOnConnectionFailure(false)
        .build()

    private val endpoints = listOf(
        ROYAL_PRIMARY_API_URL,
        ROYAL_FALLBACK_API_URL,
    )

    override suspend fun authenticate(
        onAttemptProgress: (attempt: Int, maxAttempts: Int) -> Unit,
    ): RoyalAuthOutcome = withContext(Dispatchers.IO) {
        val authStartedAtMs = System.currentTimeMillis()
        val identity = preferencesStore.ensureDeviceIdentity()
        val languageCode = preferencesStore.getLanguageCode()
        val totalAttempts = endpoints.size * ATTEMPTS_PER_SERVER
        var attemptNumber = 0
        var lastError = "Unable to connect to Royal Pro server."

        logStartup(
            "auth_start endpoints=${endpoints.joinToString(",")} " +
                "appType=${identity.formFactor.apiAppType} version=$ROYAL_APP_VERSION lang=$languageCode",
        )

        for (rawEndpoint in endpoints) {
            val baseUrl = rawEndpoint.trimEnd('/')
            repeat(ATTEMPTS_PER_SERVER) { serverAttempt ->
                attemptNumber += 1
                onAttemptProgress(attemptNumber, totalAttempts)
                val attemptStartedAtMs = System.currentTimeMillis()
                logStartup(
                    "auth_start attempt=$attemptNumber/$totalAttempts " +
                        "server=$baseUrl serverAttempt=${serverAttempt + 1}/$ATTEMPTS_PER_SERVER",
                )
                try {
                    val queryPayload = RoyalPayloadCodec.buildAuthQueryPayload(
                        androidId = identity.androidId,
                        appType = identity.formFactor.apiAppType,
                        version = ROYAL_APP_VERSION,
                    )
                    val encodedPayload = URLEncoder.encode(queryPayload, StandardCharsets.UTF_8.name())
                    val encodedLang = URLEncoder.encode(languageCode, StandardCharsets.UTF_8.name())
                    val url = "$baseUrl$ROYAL_AUTH_PATH_PREFIX$encodedPayload&lang=$encodedLang"
                    val postBodyJson = RoyalPayloadCodec.buildAuthPostBodyJson(
                        androidId = identity.androidId,
                        appType = identity.formFactor.apiAppType,
                        version = ROYAL_APP_VERSION,
                        isPaid = false,
                    )
                    val headers = headerProvider.createHeaders(
                        RoyalAuthHeaderContext(
                            androidId = identity.androidId,
                            appType = identity.formFactor.apiAppType,
                            version = ROYAL_APP_VERSION,
                            timestampMillis = System.currentTimeMillis(),
                        ),
                    )
                    val requestBuilder = Request.Builder()
                        .url(url)
                        .post(postBodyJson.toRequestBody(JSON_MEDIA_TYPE))
                    headers.forEach { (name, value) ->
                        requestBuilder.header(name, value)
                    }

                    client.newCall(requestBuilder.build()).execute().use { response ->
                        val attemptElapsedMs = System.currentTimeMillis() - attemptStartedAtMs
                        if (!response.isSuccessful) {
                            lastError = "HTTP ${response.code}: ${response.message}"
                            timber.w(
                                "Auth attempt %d/%d failed against %s in %dms: %s",
                                serverAttempt + 1,
                                ATTEMPTS_PER_SERVER,
                                baseUrl,
                                attemptElapsedMs,
                                lastError,
                            )
                        } else {
                            val rawBody = response.body.string()
                            if (rawBody.isBlank()) {
                                lastError = "Empty auth response."
                            } else {
                                val parsed = RoyalJsonParser.parseAuthResponse(rawBody)
                                if (!parsed.banned) {
                                    preferencesStore.syncFromAuthResponse(parsed)
                                }
                                val totalElapsedMs = System.currentTimeMillis() - authStartedAtMs
                                logStartup(
                                    "auth_done elapsedMs=$totalElapsedMs fromCache=false " +
                                        "server=$baseUrl banned=${parsed.banned} " +
                                        "urls=${parsed.appInfo.urls.size} " +
                                        "macPresent=${parsed.appInfo.macAddress.isNotBlank()} " +
                                        "keyPresent=${parsed.appInfo.deviceKey.isNotBlank()}",
                                )
                                return@withContext RoyalAuthOutcome.Authenticated(
                                    response = parsed,
                                    fromCache = false,
                                )
                            }
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (exception: Exception) {
                    val attemptElapsedMs = System.currentTimeMillis() - attemptStartedAtMs
                    lastError = exception.message ?: exception::class.java.simpleName
                    timber.w(
                        exception,
                        "Auth attempt %d/%d threw against %s after %dms",
                        serverAttempt + 1,
                        ATTEMPTS_PER_SERVER,
                        baseUrl,
                        attemptElapsedMs,
                    )
                }
            }
        }

        // Only consult log.txt / prefs cache AFTER both primary and fallback servers fail or time out.
        val cached = preferencesStore.readCachedAppInfo()
        val totalElapsedMs = System.currentTimeMillis() - authStartedAtMs
        if (cached != null) {
            logStartup(
                "auth_done elapsedMs=$totalElapsedMs fromCache=true " +
                    "banned=${cached.banned} urls=${cached.urls.size} " +
                    "macPresent=${cached.macAddress.isNotBlank()} " +
                    "keyPresent=${cached.deviceKey.isNotBlank()} lastError=$lastError",
            )
            RoyalAuthOutcome.Authenticated(
                response = RoyalAuthResponse(
                    banned = cached.banned,
                    appInfo = cached,
                    notice = preferencesStore.readServerNotice(),
                ),
                fromCache = true,
            )
        } else {
            logStartup(
                "auth_done elapsedMs=$totalElapsedMs fromCache=false outcome=failed reason=$lastError",
            )
            RoyalAuthOutcome.Failed(lastError)
        }
    }

    override fun getCachedAppInfo(): AppInfoModel? = preferencesStore.readCachedAppInfo()

    private fun logStartup(message: String) {
        runCatching { Log.d(LOG_TAG, message) }
    }

    private companion object {
        const val LOG_TAG = "RoyalStartup"
        // 1 attempt per server before switching to fallback (matches MainActivity.a server switch).
        const val ATTEMPTS_PER_SERVER = 1
        const val TIMEOUT_SECONDS = 10L
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}