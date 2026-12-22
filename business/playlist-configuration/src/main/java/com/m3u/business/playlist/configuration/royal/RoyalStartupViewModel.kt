package com.m3u.business.playlist.configuration.royal

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.m3u.core.foundation.royal.AppInfoModel
import com.m3u.core.foundation.royal.ROYAL_TELEGRAM_URL
import com.m3u.core.foundation.royal.ROYAL_WEBSITE_URL
import com.m3u.core.foundation.royal.RoyalBanLocalizedCopy
import com.m3u.core.foundation.royal.RoyalDeviceFormFactor
import com.m3u.core.foundation.royal.RoyalUrlClassifier
import com.m3u.data.royal.RoyalAuthOutcome
import com.m3u.data.royal.RoyalAuthRepository
import com.m3u.data.royal.RoyalPlaylistSyncCoordinator
import com.m3u.data.royal.RoyalPreferencesStore
import com.m3u.data.royal.RoyalSyncResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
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
    private var startupStarted: Boolean = false
    private var authFailureCount: Int = 0
    private var latestAppInfo: AppInfoModel? = null

    fun onPermissionsReady() {
        if (startupStarted) return
        startupStarted = true
        authFailureCount = 0
        startInternal()
    }

    fun start() {
        startupStarted = true
        authFailureCount = 0
        startInternal()
    }

    fun reload() {
        start()
    }

    private fun startInternal() {
        startupJob?.cancel()
        startupJob = viewModelScope.launch {
            val vStartMs = System.currentTimeMillis()
            logStartup("V_start ts=$vStartMs")
            _state.update {
                it.copy(
                    progressPercent = 8,
                    stage = RoyalSplashStage.IDENTITY,
                    isLoaderVisible = true,
                    syncedChannelCount = 0,
                    macAddress = "",
                    deviceKey = "",
                    dialog = RoyalDialogState.None,
                    routeTarget = null,
                    statusMessage = null,
                    toastMessage = null,
                )
            }

            val identity = preferencesStore.ensureDeviceIdentity()
            val languageCode = preferencesStore.getLanguageCode()
            val words = preferencesStore.loadLanguageWords()
            logStartup(
                "V_done ts=${System.currentTimeMillis()} elapsedMs=${System.currentTimeMillis() - vStartMs} " +
                    "deviceTag=${identity.deviceTag} lang=$languageCode",
            )

            _state.update {
                it.copy(
                    progressPercent = 20,
                    formFactor = identity.formFactor,
                    deviceTag = identity.deviceTag,
                    densityLabel = identity.densityLabel,
                    languageCode = languageCode,
                    words = words,
                    stage = RoyalSplashStage.AUTH,
                    isLoaderVisible = true,
                )
            }

            while (true) {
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
                    is RoyalAuthOutcome.Failed -> {
                        authFailureCount += 1
                        logStartup(
                            "T_retry ts=${System.currentTimeMillis()} " +
                                "attempt=$authFailureCount/$MAX_AUTH_FAILURE_RETRIES reason=${authOutcome.reason}",
                        )
                        if (authFailureCount >= MAX_AUTH_FAILURE_RETRIES) {
                            logStartup(
                                "T_stop ts=${System.currentTimeMillis()} " +
                                    "toast=$NETWORK_ERROR_TOAST",
                            )
                            _state.update {
                                it.copy(
                                    isLoaderVisible = false,
                                    statusMessage = NETWORK_ERROR_TOAST,
                                    toastMessage = NETWORK_ERROR_TOAST,
                                    routeTarget = null,
                                )
                            }
                            return@launch
                        }
                    }

                    is RoyalAuthOutcome.Authenticated -> {
                        val appInfo = authOutcome.response.appInfo
                        latestAppInfo = appInfo
                        val syncedMac = appInfo.macAddress.trim()
                        val syncedKey = appInfo.deviceKey.trim()
                        val telegramUrl = authOutcome.response.notice.tgUrl
                            .trim()
                            .ifEmpty { ROYAL_TELEGRAM_URL }

                        logStartup(
                            "b_apply ts=${System.currentTimeMillis()} fromCache=${authOutcome.fromCache} " +
                                "banned=${authOutcome.response.banned} macPresent=${syncedMac.isNotEmpty()} " +
                                "keyPresent=${syncedKey.isNotEmpty()} urls=${appInfo.urls.size}",
                        )

                        if (authOutcome.response.banned) {
                            _state.update {
                                it.copy(
                                    progressPercent = 70,
                                    stage = RoyalSplashStage.SUBSCRIPTION,
                                    isLoaderVisible = false,
                                    macAddress = syncedMac,
                                    deviceKey = syncedKey,
                                    isFromCache = authOutcome.fromCache,
                                    dialog = RoyalDialogState.Banned(
                                        copy = RoyalBanLocalizedCopy.forLanguage(languageCode),
                                        macAddress = syncedMac,
                                        deviceKey = syncedKey,
                                        supportUrl = telegramUrl,
                                    ),
                                    routeTarget = null,
                                )
                            }
                            return@launch
                        }

                        preferencesStore.saveSubtitleUrl(appInfo.subtitleUrl)
                        authFailureCount = 0

                        _state.update {
                            it.copy(
                                progressPercent = 70,
                                stage = RoyalSplashStage.SUBSCRIPTION,
                                isLoaderVisible = true,
                                macAddress = syncedMac,
                                deviceKey = syncedKey,
                                isFromCache = authOutcome.fromCache,
                            )
                        }

                        val decision = RoyalSubscriptionEvaluator.evaluate(
                            banned = false,
                            appInfo = appInfo,
                            words = words,
                        )
                        logStartup(
                            "S_done ts=${System.currentTimeMillis()} decision=${decision::class.simpleName} " +
                                "expire=${appInfo.expiredDate} urls=${appInfo.urls.size}",
                        )

                        when (decision) {
                            is RoyalSubscriptionDecision.ShowBanned -> {
                                _state.update {
                                    it.copy(
                                        progressPercent = 70,
                                        isLoaderVisible = false,
                                        dialog = RoyalDialogState.Banned(
                                            copy = RoyalBanLocalizedCopy.forLanguage(languageCode),
                                            macAddress = syncedMac,
                                            deviceKey = syncedKey,
                                            supportUrl = telegramUrl,
                                        ),
                                        routeTarget = null,
                                    )
                                }
                            }

                            is RoyalSubscriptionDecision.ShowNotice -> {
                                logStartup(
                                    "Y_dialog ts=${System.currentTimeMillis()} kind=${decision.kind} " +
                                        "dialogState=${decision.dialogState} canContinue=${decision.canContinue}",
                                )
                                _state.update {
                                    it.copy(
                                        progressPercent = 75,
                                        isLoaderVisible = false,
                                        dialog = RoyalDialogState.SubscriptionNotice(
                                            kind = decision.kind,
                                            dialogState = decision.dialogState,
                                            title = decision.title,
                                            description = decision.description,
                                            macAddress = syncedMac,
                                            deviceKey = syncedKey,
                                            canContinue = decision.canContinue,
                                            isTvLike = identity.formFactor.isTvLike,
                                            websiteUrl = ROYAL_WEBSITE_URL,
                                            telegramUrl = telegramUrl,
                                        ),
                                        routeTarget = null,
                                    )
                                }
                            }

                            is RoyalSubscriptionDecision.ProceedToRouting -> {
                                proceedToPlaylistRouting(appInfo)
                            }
                        }
                        return@launch
                    }
                }
            }
        }
    }

    fun continueFromNotice() {
        val currentDialog = _state.value.dialog
        if (currentDialog !is RoyalDialogState.SubscriptionNotice || !currentDialog.canContinue) {
            return
        }
        val appInfo = latestAppInfo
        _state.update { it.copy(dialog = RoyalDialogState.None) }
        if (currentDialog.dialogState > 0 && appInfo != null && appInfo.urls.isNotEmpty()) {
            startupJob?.cancel()
            startupJob = viewModelScope.launch {
                proceedToPlaylistRouting(appInfo)
            }
        } else {
            openChangePlaylist()
        }
    }

    fun openChangePlaylist() {
        startupJob?.cancel()
        logStartup("route_change_playlist ts=${System.currentTimeMillis()}")
        _state.update {
            it.copy(
                progressPercent = 100,
                stage = RoyalSplashStage.READY,
                isLoaderVisible = false,
                dialog = RoyalDialogState.None,
                routeTarget = RoyalRouteTarget.ChangePlaylist,
            )
        }
    }

    fun onBackPressed() {
        val current = _state.value
        when {
            current.dialog is RoyalDialogState.Banned -> {
                _state.update { it.copy(routeTarget = RoyalRouteTarget.ExitApp) }
            }

            current.isLoaderVisible -> {
                openChangePlaylist()
            }

            current.dialog is RoyalDialogState.ExitConfirmation -> {
                _state.update { it.copy(dialog = RoyalDialogState.None) }
            }

            else -> {
                _state.update { it.copy(dialog = RoyalDialogState.ExitConfirmation) }
            }
        }
    }

    fun dismissExitDialog() {
        _state.update { current ->
            if (current.dialog is RoyalDialogState.ExitConfirmation) {
                current.copy(dialog = RoyalDialogState.None)
            } else {
                current
            }
        }
    }

    fun confirmExit() {
        startupJob?.cancel()
        _state.update {
            it.copy(
                isLoaderVisible = false,
                dialog = RoyalDialogState.None,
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

    private suspend fun proceedToPlaylistRouting(appInfo: AppInfoModel) {
        val current = _state.value
        val selectedIndex = preferencesStore.getSelectedPlaylistIndex()
        logStartup(
            "X_start ts=${System.currentTimeMillis()} urls=${appInfo.urls.size} selectedIndex=$selectedIndex",
        )
        _state.update {
            it.copy(
                progressPercent = 82,
                stage = RoyalSplashStage.SYNC,
                isLoaderVisible = true,
                syncedChannelCount = 0,
                dialog = RoyalDialogState.None,
            )
        }

        val entry = RoyalSubscriptionEvaluator.resolveAutoRouteEntry(
            appInfo = appInfo,
            selectedIndex = selectedIndex,
            isAmazon = current.formFactor == RoyalDeviceFormFactor.AMAZON_TV,
        )
        if (entry == null) {
            logStartup("X_no_entry ts=${System.currentTimeMillis()} route=ChangePlaylist")
            openChangePlaylist()
            return
        }

        val target = RoyalUrlClassifier.classify(
            entry = entry,
            fallbackMac = current.macAddress,
        )
        val result = syncCoordinator.syncAndPrepareTarget(
            target = target,
            forceRefresh = true,
            onChannelCount = { count ->
                _state.update { state ->
                    state.copy(
                        syncedChannelCount = count,
                        progressPercent = minOf(97, 82 + (count / 100)),
                    )
                }
            },
            onPlaylistLoaded = { ok ->
                logStartup("z_callback ts=${System.currentTimeMillis()} ok=$ok")
            },
        )
        when (result) {
            is RoyalSyncResult.RoutedToHome -> {
                preferencesStore.markPlaylistSynced()
                logStartup("z_route ts=${System.currentTimeMillis()} ok=true target=MainHome")
                _state.update {
                    it.copy(
                        progressPercent = 100,
                        stage = RoyalSplashStage.READY,
                        isLoaderVisible = false,
                        routeTarget = RoyalRouteTarget.MainHome,
                    )
                }
            }

            is RoyalSyncResult.RoutedToStalker -> {
                preferencesStore.markPlaylistSynced()
                logStartup("z_route ts=${System.currentTimeMillis()} ok=true target=StalkerPortal")
                _state.update {
                    it.copy(
                        progressPercent = 100,
                        stage = RoyalSplashStage.READY,
                        isLoaderVisible = false,
                        routeTarget = RoyalRouteTarget.StalkerPortal(result.config),
                    )
                }
            }

            is RoyalSyncResult.Failed -> {
                logStartup(
                    "z_route ts=${System.currentTimeMillis()} ok=false target=ChangePlaylist reason=${result.message}",
                )
                _state.update {
                    it.copy(
                        progressPercent = 100,
                        stage = RoyalSplashStage.READY,
                        isLoaderVisible = false,
                        statusMessage = result.message,
                        toastMessage = current.words.playlistIsNotWorking,
                        routeTarget = RoyalRouteTarget.ChangePlaylist,
                    )
                }
            }
        }
    }

    private fun logStartup(message: String) {
        runCatching { Log.d(LOG_TAG, message) }
    }

    companion object {
        private const val LOG_TAG = "RoyalStartup"
        private const val MAX_AUTH_FAILURE_RETRIES = 3
        const val NETWORK_ERROR_TOAST = "Network Error! Please check your internet connection!"
    }
}
