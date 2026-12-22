package com.m3u.data.royal

import android.util.Log
import com.m3u.core.foundation.royal.RoyalPlaylistTarget
import com.m3u.core.foundation.royal.RoyalUrlClassifier
import com.m3u.core.foundation.royal.StalkerPortalConfig
import com.m3u.data.api.ProviderOkhttpClient
import com.m3u.data.database.model.DataSource
import com.m3u.data.parser.xtream.XtreamInput
import com.m3u.data.repository.playlist.PlaylistRepository
import java.io.IOException
import java.net.URI
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import timber.log.Timber

sealed interface RoyalSyncResult {
    data object RoutedToHome : RoyalSyncResult
    data class RoutedToStalker(val config: StalkerPortalConfig) : RoyalSyncResult
    data class Failed(val message: String) : RoyalSyncResult
}

@Singleton
class RoyalPlaylistSyncCoordinator @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val stalkerPortalGateway: StalkerPortalGateway,
    private val preferencesStore: RoyalPreferencesStore,
    @ProviderOkhttpClient okHttpClient: OkHttpClient,
) {
    private val timber = Timber.tag("RoyalSyncCoordinator")
    private val validationClient: OkHttpClient = okHttpClient.newBuilder()
        .connectTimeout(VALIDATION_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(VALIDATION_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(VALIDATION_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .callTimeout(VALIDATION_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    suspend fun syncAndPrepareTarget(
        target: RoyalPlaylistTarget,
        forceRefresh: Boolean = true,
        onChannelCount: (Int) -> Unit = {},
        onPlaylistLoaded: (Boolean) -> Unit = {},
    ): RoyalSyncResult {
        val startedAtMs = System.currentTimeMillis()
        logStartup(
            "X_sync_start ts=$startedAtMs type=${target::class.java.simpleName} forceRefresh=$forceRefresh",
        )
        return try {
            val result = when (target) {
                is RoyalPlaylistTarget.Stalker -> {
                    validateStalkerPortalOrThrow(
                        portalUrl = target.portalUrl,
                        macAddress = target.macAddress,
                    )
                    val sourceId = RoyalUrlClassifier.computeSourceId(target.rawUrl)
                    preferencesStore.updateActiveSourceMeta(
                        serverUrl = target.portalUrl,
                        isM3u = false,
                        sourceId = sourceId,
                    )
                    val config = StalkerPortalConfig(
                        portalName = target.title,
                        portalUrl = target.portalUrl,
                        macAddress = target.macAddress,
                        updatedAtEpochMillis = System.currentTimeMillis(),
                    )
                    stalkerPortalGateway.activatePortal(config)
                    preferencesStore.markPlaylistSynced(System.currentTimeMillis() / 1_000L)
                    RoyalSyncResult.RoutedToStalker(config)
                }

                is RoyalPlaylistTarget.Xtream -> {
                    stalkerPortalGateway.clearPortal()
                    val sourceId = RoyalUrlClassifier.computeSourceId(target.rawUrl)
                    val isSameSource = preferencesStore.getActiveSourceId().equals(sourceId, ignoreCase = true)
                    preferencesStore.updateActiveSourceMeta(
                        serverUrl = target.basicUrl,
                        isM3u = false,
                        sourceId = sourceId,
                    )
                    val hasFreshRoomCopy = !forceRefresh &&
                        isSameSource &&
                        preferencesStore.isPlaylistCacheFresh() &&
                        hasPopulatedXtreamPlaylist(target)
                    if (!hasFreshRoomCopy) {
                        playlistRepository.xtreamOrThrow(
                            title = target.title,
                            basicUrl = target.basicUrl,
                            username = target.username,
                            password = target.password,
                            type = null,
                            callback = onChannelCount,
                        )
                        if (!hasPopulatedXtreamPlaylist(target)) {
                            throw IOException("Xtream playlist returned no channels.")
                        }
                    }
                    preferencesStore.markPlaylistSynced(System.currentTimeMillis() / 1_000L)
                    RoyalSyncResult.RoutedToHome
                }

                is RoyalPlaylistTarget.M3u -> {
                    stalkerPortalGateway.clearPortal()
                    val sourceId = RoyalUrlClassifier.computeSourceId(target.url)
                    val isSameSource = preferencesStore.getActiveSourceId().equals(sourceId, ignoreCase = true)
                    preferencesStore.updateActiveSourceMeta(
                        serverUrl = target.url,
                        isM3u = true,
                        sourceId = sourceId,
                    )
                    val existing = playlistRepository.getPlaylistWithChannels(target.url)
                    val hasFreshRoomCopy = !forceRefresh &&
                        isSameSource &&
                        preferencesStore.isPlaylistCacheFresh() &&
                        existing?.channels?.isNotEmpty() == true
                    if (!hasFreshRoomCopy) {
                        playlistRepository.m3uOrThrow(
                            title = target.title,
                            url = target.url,
                            callback = onChannelCount,
                        )
                        val synced = playlistRepository.getPlaylistWithChannels(target.url)
                        if (synced?.channels.isNullOrEmpty()) {
                            throw IOException("M3U playlist returned no channels.")
                        }
                    }
                    preferencesStore.markPlaylistSynced(System.currentTimeMillis() / 1_000L)
                    RoyalSyncResult.RoutedToHome
                }

                is RoyalPlaylistTarget.Invalid -> {
                    RoyalSyncResult.Failed("Invalid playlist URL.")
                }
            }
            val success = result !is RoyalSyncResult.Failed
            val now = System.currentTimeMillis()
            logStartup(
                "X_sync_done ts=$now elapsedMs=${now - startedAtMs} success=$success " +
                    "type=${target::class.java.simpleName} result=${result::class.java.simpleName}",
            )
            onPlaylistLoaded(success)
            result
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (exception: Exception) {
            val now = System.currentTimeMillis()
            val message = exception.message ?: "Playlist sync failed."
            timber.w(exception, "Failed syncing target %s in %dms", target::class.java.simpleName, now - startedAtMs)
            logStartup(
                "X_sync_done ts=$now elapsedMs=${now - startedAtMs} success=false " +
                    "type=${target::class.java.simpleName} error=$message",
            )
            onPlaylistLoaded(false)
            RoyalSyncResult.Failed(message)
        }
    }

    private suspend fun validateStalkerPortalOrThrow(
        portalUrl: String,
        macAddress: String,
    ) = withContext(Dispatchers.IO) {
        val trimmedPortal = portalUrl.trim()
        if (trimmedPortal.isEmpty()) {
            throw IOException("Empty Stalker portal URL.")
        }
        val handshakeUrl = buildStalkerHandshakeUrl(trimmedPortal)
        val probeUrls = listOf(handshakeUrl, trimmedPortal).distinct()
        var lastError = "Stalker portal unreachable."
        for (probeUrl in probeUrls) {
            try {
                val requestBuilder = Request.Builder()
                    .url(probeUrl)
                    .get()
                    .header("User-Agent", STALKER_USER_AGENT)
                if (macAddress.isNotBlank()) {
                    requestBuilder.header("Cookie", "mac=$macAddress; stb_lang=en; timezone=UTC")
                }
                validationClient.newCall(requestBuilder.build()).execute().use { response ->
                    val body = response.body.string().trim()
                    if (response.isSuccessful && body.isNotEmpty()) {
                        return@withContext
                    }
                    lastError = "Stalker HTTP ${response.code}"
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                lastError = exception.message ?: exception::class.java.simpleName
            }
        }
        throw IOException(lastError)
    }

    private fun buildStalkerHandshakeUrl(portalUrl: String): String {
        val trimmed = portalUrl.trimEnd('/')
        val base = when {
            trimmed.endsWith("/c", ignoreCase = true) -> trimmed.dropLast(2)
            trimmed.contains("/portal.php", ignoreCase = true) -> trimmed.substringBefore("/portal.php")
            else -> trimmed
        }.trimEnd('/')
        return "$base/portal.php?type=stb&action=handshake&token=&JsHttpRequest=1-xml"
    }

    private suspend fun hasPopulatedXtreamPlaylist(target: RoyalPlaylistTarget.Xtream): Boolean {
        val targetHost = runCatching { URI(target.basicUrl).host?.lowercase() }.getOrNull()
        val playlists = playlistRepository.getBySource(DataSource.Xtream)
        return playlists.any { playlist ->
            val decoded = XtreamInput.decodeFromPlaylistUrlOrNull(playlist.url) ?: return@any false
            val hostMatches = runCatching { URI(decoded.basicUrl).host?.lowercase() }.getOrNull() == targetHost
            hostMatches &&
                decoded.username == target.username &&
                decoded.password == target.password &&
                playlistRepository.getPlaylistWithChannels(playlist.url)?.channels?.isNotEmpty() == true
        }
    }

    private fun logStartup(message: String) {
        runCatching { Log.d(LOG_TAG, message) }
    }

    private companion object {
        const val LOG_TAG = "RoyalStartup"
        const val VALIDATION_TIMEOUT_SECONDS = 15L
        const val STALKER_USER_AGENT =
            "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3"
    }
}
