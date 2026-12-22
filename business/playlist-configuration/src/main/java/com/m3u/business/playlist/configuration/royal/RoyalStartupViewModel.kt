package com.m3u.business.playlist.configuration.royal

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.m3u.core.foundation.royal.AppInfoModel
import com.m3u.core.foundation.royal.ROYAL_TELEGRAM_URL
import com.m3u.core.foundation.royal.ROYAL_WEBSITE_URL
import com.m3u.core.foundation.royal.ROYAL_WHATSAPP_URL
import com.m3u.core.foundation.royal.RoyalActivePlaylistSelection
import com.m3u.core.foundation.royal.RoyalBanLocalizedCopy
import com.m3u.core.foundation.royal.RoyalDeviceFormFactor
import com.m3u.core.foundation.royal.RoyalPlaylistOrigin
import com.m3u.core.foundation.royal.RoyalUrlClassifier
import com.m3u.core.foundation.royal.StalkerPortalConfig
import com.m3u.data.royal.RoyalAuthOutcome
import com.m3u.data.royal.RoyalAuthRepository
import com.m3u.data.royal.RoyalPlaylistSyncCoordinator
import com.m3u.data.royal.RoyalPreferencesStore
import com.m3u.data.royal.RoyalSyncResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class RoyalStartupViewModel @Inject constructor(
    private val preferencesStore: RoyalPreferencesStore,
    private val authRepository: RoyalAuthRepository,
    private val syncCoordinator: RoyalPlaylistSyncCoordinator,
) : ViewModel() {
    private val _state = MutableStateFlow(RoyalStartupUiState())
    val state: StateFlow<RoyalStartupUiState> = _state.asStateFlow()

    private var startupJob: Job? = null
    private var latestAppInfo: AppInfoModel? = null
    private var failedAttempts: Int = 0
    private var startupStartedAtMs: Long = 0L

    init {
        start()
    }

    fun start() {
        startupJob?.cancel()
        failedAttempts = 0
        startupStartedAtMs = System.currentTimeMillis()
        startupJob = viewModelScope.launch {
            // Step 1: Display Splash UI with loader.gif visible and empty MAC/Key until auth returns.
            _state.update {
                it.copy(
                    progressPercent = 8,
                    stage = RoyalSplashStage.IDENTITY,
                    isLoaderVisible = true,
                    syncedChannelCount = 0,
                    macAddress = "",
                    deviceKey = "",
                    dialog = RoyalDialogState.None,
                    showExitDialog = false,
                    routeTarget = null,
                    statusMessage = null,
                    toastMessage = null,
                )
            }

            val identity = preferencesStore.ensureDeviceIdentity()
            val languageCode = preferencesStore.getLanguageCode()
            val words = preferencesStore.loadLanguageWords()
            _state.update {
                it.copy(
                    progressPercent = 20,
                    deviceTag = identity.deviceTag,
                    formFactor = identity.formFactor,
                    densityLabel = identity.densityLabel,
                    languageCode = languageCode,
                    words = words,
                    stage = RoyalSplashStage.AUTH,
                    isLoaderVisible = true,
                )
            }

            // Steps 2 & 3: Encrypted Auth Request with 3-retry fallback policy when cache is missing.
            var authenticatedOutcome: RoyalAuthOutcome.Authenticated? = null
            while (authenticatedOutcome == null) {
                val authOutcome = authRepository.authenticate { attempt, maxAttempts ->
                    val computedProgress = 25 + ((attempt * 30) / maxAttempts.coerceAtLeast(1))
                    _state.update { current ->
                        current.copy(
                            progressPercent = maxOf(current.progressPercent, computedProgress),
                            stage = RoyalSplashStage.AUTH,
                            isLoaderVisible = true,
                        )
                    }
                }

                when (authOutcome) {
                    is RoyalAuthOutcome.Authenticated -> {
                        authenticatedOutcome = authOutcome
                    }

                    is RoyalAuthOutcome.Failed -> {
                        failedAttempts += 1
                        if (failedAttempts >= MAX_AUTH_FAILURE_RETRIES) {
                            logStartup(
                                "eval_done elapsedMs=${elapsedSinceStartMs()} outcome=network_error " +
                                    "attempts=$failedAttempts reason=${authOutcome.reason}",
                            )
                            _state.update { current ->
                                current.copy(
                                    isLoaderVisible = false,
                                    statusMessage = authOutcome.reason,
                                    toastMessage = NETWORK_ERROR_TOAST,
                                )
                            }
                            return@launch
                        }
                    }
                }
            }

            val appInfo = authenticatedOutcome.response.appInfo
            latestAppInfo = appInfo
            val resolvedMac = appInfo.macAddress.trim()
            val resolvedKey = appInfo.deviceKey.trim()
            val telegramUrl = authenticatedOutcome.response.notice.tgUrl
                .trim()
                .ifEmpty { ROYAL_TELEGRAM_URL }

            // Step 3 Ban check: if banned == true, hide loader, show Ban Dialog, and STOP.
            if (authenticatedOutcome.response.banned) {
                logStartup(
                    "eval_done elapsedMs=${elapsedSinceStartMs()} decision=ShowBanned " +
                        "fromCache=${authenticatedOutcome.fromCache}",
                )
                _state.update { current ->
                    current.copy(
                        progressPercent = 70,
                        stage = RoyalSplashStage.SUBSCRIPTION,
                        isLoaderVisible = false,
                        macAddress = resolvedMac,
                        deviceKey = resolvedKey,
                        isFromCache = authenticatedOutcome.fromCache,
                        dialog = RoyalDialogState.Banned(
                            copy = RoyalBanLocalizedCopy.forLanguage(languageCode),
                            macAddress = resolvedMac,
                            deviceKey = resolvedKey,
                            supportUrl = telegramUrl,
                        ),
                    )
                }
                return@launch
            }

            // Update Splash TextViews with returned MAC Address & Device Key.
            _state.update { current ->
                current.copy(
                    progressPercent = 70,
                    stage = RoyalSplashStage.SUBSCRIPTION,
                    macAddress = resolvedMac,
                    deviceKey = resolvedKey,
                    isFromCache = authenticatedOutcome.fromCache,
                )
            }

            // Step 4: Save subtitle_url (with fallback), reset retry counter to 0, evaluate expiry.
            preferencesStore.saveSubtitleUrl(appInfo.subtitleUrl)
            failedAttempts = 0

            val decision = RoyalSubscriptionEvaluator.evaluate(
                banned = false,
                appInfo = appInfo,
                words = words,
            )
            logStartup(
                "eval_done elapsedMs=${elapsedSinceStartMs()} decision=${decision::class.java.simpleName} " +
                    "fromCache=${authenticatedOutcome.fromCache} urls=${appInfo.urls.size} " +
                    "expireDate=${appInfo.expiredDate}",
            )
            when (decision) {
                is RoyalSubscriptionDecision.ShowBanned -> {
                    _state.update { current ->
                        current.copy(
                            isLoaderVisible = false,
                            dialog = RoyalDialogState.Banned(
                                copy = RoyalBanLocalizedCopy.forLanguage(languageCode),
                                macAddress = resolvedMac,
                                deviceKey = resolvedKey,
                                supportUrl = telegramUrl,
                            ),
                        )
                    }
                }

                is RoyalSubscriptionDecision.ShowNotice -> {
                    _state.update { current ->
                        current.copy(
                            progressPercent = 75,
                            isLoaderVisible = false,
                            dialog = RoyalDialogState.SubscriptionNotice(
                                kind = decision.kind,
                                dialogState = decision.dialogState,
                                title = decision.title,
                                description = decision.description,
                                macAddress = resolvedMac,
                                deviceKey = resolvedKey,
                                canContinue = decision.canContinue,
                                isTvLike = identity.formFactor.isTvLike,
                                websiteUrl = ROYAL_WEBSITE_URL,
                                telegramUrl = telegramUrl,
                                whatsappUrl = ROYAL_WHATSAPP_URL,
                            ),
                        )
                    }
                }

                is RoyalSubscriptionDecision.ProceedToRouting -> {
                    proceedToPlaylistRouting(appInfo)
                }
            }
        }
    }

    fun reload() {
        start()
    }

    fun continueFromNotice() {
        val currentDialog = _state.value.dialog
        if (currentDialog !is RoyalDialogState.SubscriptionNotice || currentDialog.dialogState == -1) {
            return
        }
        val appInfo = latestAppInfo
        _state.update { it.copy(dialog = RoyalDialogState.None) }
        if (appInfo != null) {
            startupJob?.cancel()
            startupJob = viewModelScope.launch {
                proceedToPlaylistRouting(appInfo)
            }
        } else {
            openChangePlaylist()
        }
    }

    fun dismissNoticeDialog() {
        _state.update { current ->
            if (current.dialog is RoyalDialogState.SubscriptionNotice) {
                current.copy(
                    dialog = RoyalDialogState.None,
                    isLoaderVisible = false,
                )
            } else {
                current
            }
        }
    }

    fun openChangePlaylist() {
        startupJob?.cancel()
        logStartup(
            "route_target elapsedMs=${elapsedSinceStartMs()} target=ChangePlaylist reason=explicit_or_cancel",
        )
        _state.update {
            it.copy(
                progressPercent = 100,
                stage = RoyalSplashStage.READY,
                isLoaderVisible = false,
                dialog = RoyalDialogState.None,
                showExitDialog = false,
                routeTarget = RoyalRouteTarget.ChangePlaylist,
            )
        }
    }

    fun continueOfflineToHome() {
        // Never allow bypassing auth/playlist validation straight to Home; route to ChangePlaylist instead.
        openChangePlaylist()
    }

    // Step 7: Back Key on Splash
    // - If loader.gif is visible -> cancel loading and open ChangePlaylist.
    // - Else -> toggle Exit Confirmation Dialog.
    fun onBackPressed() {
        val current = _state.value
        if (current.isLoaderVisible) {
            openChangePlaylist()
        } else {
            _state.update { state ->
                state.copy(showExitDialog = !state.showExitDialog)
            }
        }
    }

    fun dismissExitDialog() {
        _state.update { current ->
            if (current.showExitDialog) {
                current.copy(showExitDialog = false)
            } else {
                current
            }
        }
    }

    fun confirmExit() {
        startupJob?.cancel()
        logStartup("route_target elapsedMs=${elapsedSinceStartMs()} target=ExitApp")
        _state.update {
            it.copy(
                isLoaderVisible = false,
                dialog = RoyalDialogState.None,
                showExitDialog = false,
                routeTarget = RoyalRouteTarget.ExitApp,
            )
        }
    }

    fun consumeRouteTarget() {
        _state.update { it.copy(routeTarget = null) }
    }

    fun consumeToastMessage() {
        _state.update { it.copy(toastMessage = null) }
    }

    // Step 6: Playlist Loading & Final Routing (X & z)
    private suspend fun proceedToPlaylistRouting(appInfo: AppInfoModel) {
        val current = _state.value
        _state.update {
            it.copy(
                progressPercent = 82,
                stage = RoyalSplashStage.SYNC,
                isLoaderVisible = true,
                syncedChannelCount = 0,
            )
        }

        // Preserve locally added / selected playlist across restarts without panel sync overwriting it.
        val savedLocalSelection = preferencesStore.readActivePlaylistSelection()
            ?.takeIf { it.origin == RoyalPlaylistOrigin.LOCAL }
        if (savedLocalSelection != null && tryRouteSavedLocalSelection(savedLocalSelection)) {
            return
        }

        val selectedIndex = preferencesStore.getSelectedPlaylistIndex()
        val entry = RoyalSubscriptionEvaluator.resolveAutoRouteEntry(
            appInfo = appInfo,
            selectedIndex = selectedIndex,
            isAmazon = current.formFactor == RoyalDeviceFormFactor.AMAZON_TV,
        )
        if (entry == null) {
            openChangePlaylist()
            return
        }

        val target = RoyalUrlClassifier.classify(
            entry = entry,
            fallbackMac = current.macAddress,
        )
        var callbackSuccess: Boolean? = null
        var resolved = false
        try {
            val result = syncCoordinator.syncAndPrepareTarget(
                target = target,
                forceRefresh = false,
                panelEntryId = entry.id,
                macAddress = current.macAddress,
                origin = RoyalPlaylistOrigin.PANEL,
                selectedIndex = selectedIndex,
                onChannelCount = { count ->
                    _state.update { state ->
                        state.copy(
                            syncedChannelCount = count,
                            progressPercent = minOf(97, 82 + (count / 100)),
                        )
                    }
                },
                onPhase = { phase ->
                    _state.update { state ->
                        state.copy(statusMessage = phase)
                    }
                },
                onPlaylistLoaded = { success ->
                    callbackSuccess = success
                },
            )
            val loadedOk = callbackSuccess == true && result !is RoyalSyncResult.Failed
            when {
                loadedOk && result is RoyalSyncResult.RoutedToHome -> {
                    resolved = true
                    onPlaylistLoaded(
                        success = true,
                        fromCache = result.fromCache,
                    )
                }

                loadedOk && result is RoyalSyncResult.RoutedToStalker -> {
                    resolved = true
                    onPlaylistLoaded(
                        success = true,
                        stalkerConfig = result.config,
                        fromCache = result.fromCache,
                    )
                }

                else -> {
                    resolved = true
                    onPlaylistLoaded(
                        success = false,
                        failureMessage = (result as? RoyalSyncResult.Failed)?.message ?: "Playlist validation failed.",
                    )
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            resolved = true
            onPlaylistLoaded(
                success = false,
                failureMessage = error.message ?: "Playlist validation failed.",
            )
        } finally {
            if (!resolved) {
                _state.update { it.copy(isLoaderVisible = false) }
            }
        }
    }

    private suspend fun tryRouteSavedLocalSelection(
        selection: RoyalActivePlaylistSelection,
    ): Boolean {
        _state.update {
            it.copy(
                progressPercent = 82,
                stage = RoyalSplashStage.SYNC,
                isLoaderVisible = true,
            )
        }
        var callbackSuccess: Boolean? = null
        val result = syncCoordinator.validateLocalSelection(
            selection = selection,
            onPlaylistLoaded = { success -> callbackSuccess = success },
        )
        val loadedOk = callbackSuccess == true && result !is RoyalSyncResult.Failed
        return when {
            loadedOk && result is RoyalSyncResult.RoutedToHome -> {
                onPlaylistLoaded(success = true, fromCache = true)
                true
            }

            loadedOk && result is RoyalSyncResult.RoutedToStalker -> {
                onPlaylistLoaded(success = true, stalkerConfig = result.config, fromCache = true)
                true
            }

            else -> false
        }
    }

    private fun onPlaylistLoaded(
        success: Boolean,
        stalkerConfig: StalkerPortalConfig? = null,
        fromCache: Boolean = false,
        failureMessage: String? = null,
    ) {
        if (success) {
            if (!fromCache) {
                preferencesStore.markPlaylistSynced(System.currentTimeMillis() / 1_000L)
            }
            val destination = if (stalkerConfig != null) {
                RoyalRouteTarget.StalkerPortal(stalkerConfig)
            } else {
                RoyalRouteTarget.MainHome
            }
            logStartup(
                "route_target elapsedMs=${elapsedSinceStartMs()} target=${destination::class.java.simpleName} " +
                    "success=true fromCache=$fromCache",
            )
            _state.update { current ->
                current.copy(
                    progressPercent = 100,
                    stage = RoyalSplashStage.READY,
                    isLoaderVisible = false,
                    routeTarget = destination,
                )
            }
        } else {
            logStartup(
                "route_target elapsedMs=${elapsedSinceStartMs()} target=ChangePlaylist success=false error=$failureMessage",
            )
            _state.update { current ->
                current.copy(
                    progressPercent = 100,
                    stage = RoyalSplashStage.READY,
                    isLoaderVisible = false,
                    statusMessage = failureMessage,
                    toastMessage = current.words.playlistIsNotWorking,
                    routeTarget = RoyalRouteTarget.ChangePlaylist,
                )
            }
        }
    }

    private fun elapsedSinceStartMs(): Long =
        (System.currentTimeMillis() - startupStartedAtMs).coerceAtLeast(0L)

    private fun logStartup(message: String) {
        runCatching { Log.d(LOG_TAG, message) }
    }

    companion object {
        const val LOG_TAG = "RoyalStartup"
        const val MAX_AUTH_FAILURE_RETRIES = 3
        const val NETWORK_ERROR_TOAST = "Network Error! Please check your internet connection!"
    }
}
