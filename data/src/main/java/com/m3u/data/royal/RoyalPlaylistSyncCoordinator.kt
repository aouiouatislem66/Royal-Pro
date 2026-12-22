package com.m3u.data.royal

import android.util.Log
import com.m3u.core.foundation.royal.RoyalActivePlaylistSelection
import com.m3u.core.foundation.royal.RoyalPanelPlaylistBinding
import com.m3u.core.foundation.royal.RoyalPlaylistOrigin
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
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import timber.log.Timber

sealed interface RoyalSyncResult {
    data class RoutedToHome(
        val playlistUrl: String = "",
        val fromCache: Boolean = false,
    ) : RoyalSyncResult

    data class RoutedToStalker(
        val config: StalkerPortalConfig,
        val fromCache: Boolean = false,
    ) : RoyalSyncResult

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
        forceRefresh: Boolean = false,
        panelEntryId: String? = null,
        macAddress: String = "",
        origin: RoyalPlaylistOrigin = RoyalPlaylistOrigin.PANEL,
        selectedIndex: Int? = null,
        onChannelCount: (Int) -> Unit = {},
        onPhase: (String) -> Unit = {},
        onPlaylistLoaded: (Boolean) -> Unit = {},
    ): RoyalSyncResult = withContext(Dispatchers.IO) {
        val startedAtMs = System.currentTimeMillis()
        val nowSeconds = startedAtMs / 1_000L
        var callbackSuccess = false
        var callbackInvoked = false
        logStartup(
            "sync_start type=${target::class.java.simpleName} origin=${origin.storageValue} " +
                "forceRefresh=$forceRefresh panelId=${panelEntryId.orEmpty()}",
        )
        try {
            val result = withTimeout(IMPORT_TIMEOUT_MILLIS) {
                val autoRefreshEnabled = preferencesStore.readSettingsState().autoRefreshPlaylist
                val fingerprint = RoyalUrlClassifier.computeCredentialFingerprint(target)
                when (target) {
                    is RoyalPlaylistTarget.Stalker -> {
                        onPhase("Validating")
                        val bindingKey = RoyalUrlClassifier.computePanelBindingKey(
                            panelId = panelEntryId,
                            rawUrl = target.rawUrl,
                            macAddress = macAddress.ifBlank { target.macAddress },
                        )
                        val existingBinding = preferencesStore.readPanelPlaylistBinding(bindingKey)
                        val existingPortal = stalkerPortalGateway.currentPortal()
                        val canReuseCache = !forceRefresh &&
                            existingBinding != null &&
                            existingBinding.credentialFingerprint == fingerprint &&
                            (!autoRefreshEnabled || preferencesStore.isPanelBindingFresh(existingBinding, nowSeconds = nowSeconds)) &&
                            existingPortal != null &&
                            existingPortal.portalUrl == target.portalUrl &&
                            existingPortal.macAddress.equals(target.macAddress, ignoreCase = true)

                        if (!canReuseCache) {
                            validateStalkerPortalOrThrow(
                                portalUrl = target.portalUrl,
                                macAddress = target.macAddress,
                            )
                        }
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
                        val syncedAtSeconds = if (canReuseCache) {
                            existingBinding.lastSyncedEpochSeconds
                        } else {
                            nowSeconds
                        }
                        if (origin == RoyalPlaylistOrigin.PANEL) {
                            preferencesStore.savePanelPlaylistBinding(
                                RoyalPanelPlaylistBinding(
                                    bindingKey = bindingKey,
                                    panelId = panelEntryId.orEmpty(),
                                    rawUrl = target.rawUrl,
                                    macAddress = macAddress.ifBlank { target.macAddress },
                                    roomPlaylistUrl = target.portalUrl,
                                    credentialFingerprint = fingerprint,
                                    lastSyncedEpochSeconds = syncedAtSeconds,
                                ),
                            )
                        }
                        preferencesStore.saveActivePlaylistSelection(
                            RoyalActivePlaylistSelection(
                                origin = origin,
                                playlistId = if (origin == RoyalPlaylistOrigin.PANEL) {
                                    panelEntryId?.trim().orEmpty().ifEmpty { sourceId }
                                } else {
                                    "local:$sourceId"
                                },
                                playlistUrl = target.portalUrl,
                                title = target.title,
                                selectedIndex = selectedIndex ?: preferencesStore.getSelectedPlaylistIndex(),
                                sourceId = sourceId,
                            ),
                        )
                        if (!canReuseCache) {
                            preferencesStore.markPlaylistSynced(nowSeconds)
                        }
                        RoyalSyncResult.RoutedToStalker(config = config, fromCache = canReuseCache)
                    }

                    is RoyalPlaylistTarget.Xtream -> {
                        stalkerPortalGateway.clearPortal()
                        val sourceId = RoyalUrlClassifier.computeSourceId(target.rawUrl)
                        val bindingKey = RoyalUrlClassifier.computePanelBindingKey(
                            panelId = panelEntryId,
                            rawUrl = target.rawUrl,
                            macAddress = macAddress,
                        )
                        val existingBinding = preferencesStore.readPanelPlaylistBinding(bindingKey)
                        val isSameSource = preferencesStore.getActiveSourceId().equals(sourceId, ignoreCase = true)
                        val cachedRoomUrl = findPopulatedXtreamPlaylistUrl(
                            target = target,
                            preferredRoomUrl = existingBinding?.roomPlaylistUrl,
                        )
                        val bindingMatchesAndFresh = existingBinding != null &&
                            existingBinding.credentialFingerprint == fingerprint &&
                            (!autoRefreshEnabled || preferencesStore.isPanelBindingFresh(existingBinding, nowSeconds = nowSeconds))
                        val legacyFresh = existingBinding == null &&
                            isSameSource &&
                            (!autoRefreshEnabled || preferencesStore.isPlaylistCacheFresh(nowSeconds = nowSeconds))
                        val canReuseCache = !forceRefresh &&
                            cachedRoomUrl != null &&
                            (bindingMatchesAndFresh || legacyFresh)

                        val resolvedRoomUrl = if (canReuseCache) {
                            cachedRoomUrl
                        } else {
                            playlistRepository.xtreamOrThrow(
                                title = target.title,
                                basicUrl = target.basicUrl,
                                username = target.username,
                                password = target.password,
                                type = null,
                                callback = onChannelCount,
                                onPhase = onPhase,
                            )
                            findPopulatedXtreamPlaylistUrl(target = target)
                                ?: throw IOException("Xtream playlist returned no channels.")
                        }

                        preferencesStore.updateActiveSourceMeta(
                            serverUrl = target.basicUrl,
                            isM3u = false,
                            sourceId = sourceId,
                        )
                        val syncedAtSeconds = if (canReuseCache && existingBinding != null) {
                            existingBinding.lastSyncedEpochSeconds
                        } else {
                            nowSeconds
                        }
                        if (origin == RoyalPlaylistOrigin.PANEL) {
                            preferencesStore.savePanelPlaylistBinding(
                                RoyalPanelPlaylistBinding(
                                    bindingKey = bindingKey,
                                    panelId = panelEntryId.orEmpty(),
                                    rawUrl = target.rawUrl,
                                    macAddress = macAddress,
                                    roomPlaylistUrl = resolvedRoomUrl,
                                    credentialFingerprint = fingerprint,
                                    lastSyncedEpochSeconds = syncedAtSeconds,
                                ),
                            )
                        }
                        preferencesStore.saveActivePlaylistSelection(
                            RoyalActivePlaylistSelection(
                                origin = origin,
                                playlistId = if (origin == RoyalPlaylistOrigin.PANEL) {
                                    panelEntryId?.trim().orEmpty().ifEmpty { sourceId }
                                } else {
                                    "local:$sourceId"
                                },
                                playlistUrl = resolvedRoomUrl,
                                title = target.title,
                                selectedIndex = selectedIndex ?: preferencesStore.getSelectedPlaylistIndex(),
                                sourceId = sourceId,
                            ),
                        )
                        if (!canReuseCache) {
                            preferencesStore.markPlaylistSynced(nowSeconds)
                        }
                        RoyalSyncResult.RoutedToHome(
                            playlistUrl = resolvedRoomUrl,
                            fromCache = canReuseCache,
                        )
                    }

                    is RoyalPlaylistTarget.M3u -> {
                        stalkerPortalGateway.clearPortal()
                        val sourceId = RoyalUrlClassifier.computeSourceId(target.url)
                        val bindingKey = RoyalUrlClassifier.computePanelBindingKey(
                            panelId = panelEntryId,
                            rawUrl = target.url,
                            macAddress = macAddress,
                        )
                        val existingBinding = preferencesStore.readPanelPlaylistBinding(bindingKey)
                        val isSameSource = preferencesStore.getActiveSourceId().equals(sourceId, ignoreCase = true)
                        val preferredRoomUrl = existingBinding?.roomPlaylistUrl?.takeIf { it.isNotBlank() }
                            ?: target.url
                        val cachedM3uUrl = when {
                            playlistRepository.getChannelCount(preferredRoomUrl) > 0 -> preferredRoomUrl
                            preferredRoomUrl != target.url && playlistRepository.getChannelCount(target.url) > 0 -> target.url
                            else -> null
                        }
                        val bindingMatchesAndFresh = existingBinding != null &&
                            existingBinding.credentialFingerprint == fingerprint &&
                            (!autoRefreshEnabled || preferencesStore.isPanelBindingFresh(existingBinding, nowSeconds = nowSeconds))
                        val legacyFresh = existingBinding == null &&
                            isSameSource &&
                            (!autoRefreshEnabled || preferencesStore.isPlaylistCacheFresh(nowSeconds = nowSeconds))
                        val canReuseCache = !forceRefresh &&
                            cachedM3uUrl != null &&
                            (bindingMatchesAndFresh || legacyFresh)

                        val resolvedRoomUrl = if (canReuseCache) {
                            cachedM3uUrl
                        } else {
                            playlistRepository.m3uOrThrow(
                                title = target.title,
                                url = target.url,
                                callback = onChannelCount,
                                onPhase = onPhase,
                            )
                            val syncedCount = playlistRepository.getChannelCount(target.url)
                            if (syncedCount <= 0) {
                                throw IOException("M3U playlist returned no channels.")
                            }
                            target.url
                        }

                        preferencesStore.updateActiveSourceMeta(
                            serverUrl = target.url,
                            isM3u = true,
                            sourceId = sourceId,
                        )
                        val syncedAtSeconds = if (canReuseCache && existingBinding != null) {
                            existingBinding.lastSyncedEpochSeconds
                        } else {
                            nowSeconds
                        }
                        if (origin == RoyalPlaylistOrigin.PANEL) {
                            preferencesStore.savePanelPlaylistBinding(
                                RoyalPanelPlaylistBinding(
                                    bindingKey = bindingKey,
                                    panelId = panelEntryId.orEmpty(),
                                    rawUrl = target.url,
                                    macAddress = macAddress,
                                    roomPlaylistUrl = resolvedRoomUrl,
                                    credentialFingerprint = fingerprint,
                                    lastSyncedEpochSeconds = syncedAtSeconds,
                                ),
                            )
                        }
                        preferencesStore.saveActivePlaylistSelection(
                            RoyalActivePlaylistSelection(
                                origin = origin,
                                playlistId = if (origin == RoyalPlaylistOrigin.PANEL) {
                                    panelEntryId?.trim().orEmpty().ifEmpty { sourceId }
                                } else {
                                    "local:$sourceId"
                                },
                                playlistUrl = resolvedRoomUrl,
                                title = target.title,
                                selectedIndex = selectedIndex ?: preferencesStore.getSelectedPlaylistIndex(),
                                sourceId = sourceId,
                            ),
                        )
                        if (!canReuseCache) {
                            preferencesStore.markPlaylistSynced(nowSeconds)
                        }
                        RoyalSyncResult.RoutedToHome(
                            playlistUrl = resolvedRoomUrl,
                            fromCache = canReuseCache,
                        )
                    }

                    is RoyalPlaylistTarget.Invalid -> {
                        RoyalSyncResult.Failed("Invalid playlist URL.")
                    }
                }
            }
            callbackSuccess = result !is RoyalSyncResult.Failed
            val fromCache = when (result) {
                is RoyalSyncResult.RoutedToHome -> result.fromCache
                is RoyalSyncResult.RoutedToStalker -> result.fromCache
                is RoyalSyncResult.Failed -> false
            }
            val elapsedMs = System.currentTimeMillis() - startedAtMs
            logStartup(
                "sync_done elapsedMs=$elapsedMs success=$callbackSuccess fromCache=$fromCache " +
                    "type=${target::class.java.simpleName} result=${result::class.java.simpleName}",
            )
            result
        } catch (timeout: TimeoutCancellationException) {
            val elapsedMs = System.currentTimeMillis() - startedAtMs
            val message = "Playlist import timed out. Please check your connection and try again."
            timber.w(timeout, "Timed out syncing target %s after %dms", target::class.java.simpleName, elapsedMs)
            logStartup(
                "sync_done elapsedMs=$elapsedMs success=false fromCache=false " +
                    "type=${target::class.java.simpleName} error=timeout",
            )
            RoyalSyncResult.Failed(message)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            val elapsedMs = System.currentTimeMillis() - startedAtMs
            val message = error.message ?: "Playlist sync failed."
            timber.w(error, "Failed syncing target %s in %dms", target::class.java.simpleName, elapsedMs)
            logStartup(
                "sync_done elapsedMs=$elapsedMs success=false fromCache=false " +
                    "type=${target::class.java.simpleName} error=$message",
            )
            RoyalSyncResult.Failed(message)
        } finally {
            if (!callbackInvoked) {
                callbackInvoked = true
                runCatching { onPlaylistLoaded(callbackSuccess) }
            }
        }
    }

    suspend fun validateLocalSelection(
        selection: RoyalActivePlaylistSelection,
        onPlaylistLoaded: (Boolean) -> Unit = {},
    ): RoyalSyncResult = withContext(Dispatchers.IO) {
        val startedAtMs = System.currentTimeMillis()
        var callbackSuccess = false
        logStartup(
            "sync_start type=LocalSelection origin=${selection.origin.storageValue} " +
                "playlistId=${selection.playlistId}",
        )
        try {
            val savedStalker = stalkerPortalGateway.currentPortal()
            if (savedStalker != null && savedStalker.portalUrl == selection.playlistUrl) {
                val elapsedMs = System.currentTimeMillis() - startedAtMs
                logStartup("sync_done elapsedMs=$elapsedMs success=true fromCache=true type=LocalStalker")
                callbackSuccess = true
                return@withContext RoyalSyncResult.RoutedToStalker(config = savedStalker, fromCache = true)
            }

            val allPlaylists = playlistRepository.getAll()
            val matched = allPlaylists.firstOrNull { it.url == selection.playlistUrl }
                ?: allPlaylists.firstOrNull {
                    selection.sourceId.isNotBlank() &&
                        RoyalUrlClassifier.computeSourceId(it.url).equals(selection.sourceId, ignoreCase = true)
                }
            if (matched != null) {
                val channelCount = playlistRepository.getChannelCount(matched.url)
                if (channelCount > 0) {
                    val elapsedMs = System.currentTimeMillis() - startedAtMs
                    logStartup(
                        "sync_done elapsedMs=$elapsedMs success=true fromCache=true " +
                            "type=LocalRoom channels=$channelCount",
                    )
                    callbackSuccess = true
                    return@withContext RoyalSyncResult.RoutedToHome(playlistUrl = matched.url, fromCache = true)
                }
            }

            val elapsedMs = System.currentTimeMillis() - startedAtMs
            logStartup("sync_done elapsedMs=$elapsedMs success=false fromCache=false type=LocalMissing")
            RoyalSyncResult.Failed("Saved local playlist is empty or missing.")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            val elapsedMs = System.currentTimeMillis() - startedAtMs
            val message = error.message ?: "Local playlist validation failed."
            logStartup("sync_done elapsedMs=$elapsedMs success=false type=LocalError error=$message")
            RoyalSyncResult.Failed(message)
        } finally {
            runCatching { onPlaylistLoaded(callbackSuccess) }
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

    private suspend fun findPopulatedXtreamPlaylistUrl(
        target: RoyalPlaylistTarget.Xtream,
        preferredRoomUrl: String? = null,
    ): String? {
        if (!preferredRoomUrl.isNullOrBlank()) {
            if (playlistRepository.getChannelCount(preferredRoomUrl) > 0) {
                return preferredRoomUrl
            }
        }
        val targetHost = runCatching { URI(target.basicUrl).host?.lowercase() }.getOrNull()
        val playlists = playlistRepository.getBySource(DataSource.Xtream)
        val matched = playlists.firstOrNull { playlist ->
            val decoded = XtreamInput.decodeFromPlaylistUrlOrNull(playlist.url) ?: return@firstOrNull false
            val hostMatches = runCatching { URI(decoded.basicUrl).host?.lowercase() }.getOrNull() == targetHost
            hostMatches &&
                decoded.username == target.username &&
                decoded.password == target.password &&
                playlistRepository.getChannelCount(playlist.url) > 0
        }
        return matched?.url
    }

    private fun logStartup(message: String) {
        runCatching { Log.d(LOG_TAG, message) }
    }

    private companion object {
        const val LOG_TAG = "RoyalStartup"
        const val VALIDATION_TIMEOUT_SECONDS = 15L
        const val IMPORT_TIMEOUT_MILLIS = 180_000L
        const val STALKER_USER_AGENT =
            "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3"
    }
}
