package com.m3u.smartphone.ui.royal

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.m3u.business.playlist.configuration.royal.RoyalDialogState
import com.m3u.business.playlist.configuration.royal.RoyalSplashStage
import com.m3u.business.playlist.configuration.royal.RoyalStartupUiState
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ROYAL_TELEGRAM_URL
import com.m3u.core.foundation.royal.RoyalDeviceFormFactor
import com.m3u.core.foundation.royal.WordModels
import com.m3u.core.foundation.royal.ui.LocalRoyalDeviceUiProfile
import com.m3u.core.foundation.royal.ui.RequestInitialTvFocus
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalFocusZoomLevel
import com.m3u.core.foundation.royal.ui.RoyalFonts
import com.m3u.core.foundation.royal.ui.RoyalGifLoader
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.core.foundation.royal.ui.RoyalXmlSurface
import com.m3u.core.foundation.royal.ui.royalXmlBackground
import com.m3u.i18n.R.string

@Composable
fun SmartphoneRoyalSplashScreen(
    state: RoyalStartupUiState,
    onContinueFromNotice: () -> Unit,
    onCancelNotice: () -> Unit,
    onReload: () -> Unit,
    onOpenWebsite: (String) -> Unit,
    onOpenTelegram: (String) -> Unit,
    onOpenWhatsApp: (String) -> Unit,
    onManagePlaylists: () -> Unit,
    onContinueOffline: () -> Unit,
    onExitApp: () -> Unit,
    onDismissExitDialog: () -> Unit,
    onBackPressed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current

    RoyalSplashBackdrop(
        useHomeBackground = false,
        scrimColor = if (uiProfile.isTv) RoyalGoldColors.Black30.copy(alpha = 0.15f) else RoyalGoldColors.Black30,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = uiProfile.screenPaddingH, vertical = uiProfile.screenPaddingV),
        ) {
            val deviceLabel = when (state.formFactor) {
                RoyalDeviceFormFactor.AMAZON_TV -> stringResource(string.feat_splash_device_amazon)
                RoyalDeviceFormFactor.TV -> stringResource(string.feat_splash_device_tv)
                RoyalDeviceFormFactor.TABLET -> stringResource(string.feat_splash_device_tablet)
                RoyalDeviceFormFactor.MOBILE -> stringResource(string.feat_splash_device_mobile)
            }
            val densityInfo = state.densityLabel.ifBlank { uiProfile.densityBucket.label }
            val badgeText = "$deviceLabel · $densityInfo · sw${uiProfile.smallestScreenWidthDp}dp"
            Text(
                text = badgeText,
                color = if (uiProfile.isTv) RoyalGoldColors.White else RoyalGoldColors.Gray,
                fontFamily = RoyalFonts.Regular,
                fontSize = uiProfile.captionTextSize,
                modifier = Modifier.align(Alignment.TopStart),
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(if (uiProfile.isTv) 4.dp else 2.dp),
                horizontalAlignment = Alignment.End,
                modifier = Modifier.align(Alignment.TopEnd),
            ) {
                val macText = if (state.macAddress.isNotBlank()) {
                    "${state.words.macAddress}: ${state.macAddress}"
                } else {
                    "${state.words.macAddress}:"
                }
                val keyText = if (state.deviceKey.isNotBlank()) {
                    "${state.words.deviceKey}: ${state.deviceKey}"
                } else {
                    "${state.words.deviceKey}:"
                }
                Text(
                    text = macText,
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Numbers,
                    fontSize = uiProfile.captionTextSize,
                )
                Text(
                    text = keyText,
                    color = RoyalGoldColors.Yellow,
                    fontFamily = RoyalFonts.Numbers,
                    fontSize = uiProfile.captionTextSize,
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = if (uiProfile.isTv) 540.dp else 460.dp)
                    .fillMaxWidth(),
            ) {
                RoyalCrownLogo(
                    useAlternateLogo = false,
                    modifier = Modifier.size(
                        width = if (uiProfile.isTv) 240.dp else 180.dp,
                        height = if (uiProfile.isTv) 144.dp else 104.dp,
                    ),
                )
                if (state.isLoaderVisible) {
                    Spacer(Modifier.height(if (uiProfile.isTv) 20.dp else 14.dp))
                    RoyalGifLoader(modifier = Modifier.size(if (uiProfile.isTv) 56.dp else 44.dp))
                    Spacer(Modifier.height(14.dp))

                    // Exact 3dp bar matching activity_main.xml progress feel without Material rounding overrides
                    val fraction = state.progressPercent.coerceIn(0, 100) / 100f
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.65f)
                            .height(3.dp)
                            .background(RoyalGoldColors.HomeItemColor),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction)
                                .background(RoyalGoldColors.Yellow),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(0.65f),
                    ) {
                        Text(
                            text = stageLabel(state),
                            color = RoyalGoldColors.White,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = uiProfile.bodyTextSize,
                        )
                        Text(
                            text = stringResource(
                                string.feat_splash_progress_percent,
                                state.progressPercent.coerceIn(0, 100),
                            ),
                            color = RoyalGoldColors.Yellow,
                            fontFamily = RoyalFonts.Numbers,
                            fontSize = uiProfile.bodyTextSize,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }

    when (val dialog = state.dialog) {
        RoyalDialogState.None -> Unit

        is RoyalDialogState.Banned -> {
            SmartphoneBanDialog(
                dialog = dialog,
                onContact = { onOpenTelegram(dialog.supportUrl) },
                onExit = onExitApp,
                onBackPressed = onBackPressed,
            )
        }

        is RoyalDialogState.SubscriptionNotice -> {
            SmartphoneSubscriptionDialog(
                dialog = dialog,
                words = state.words,
                onContinue = onContinueFromNotice,
                onCancel = onCancelNotice,
                onOpenWebsite = { onOpenWebsite(dialog.websiteUrl) },
                onContactTelegram = { onOpenTelegram(dialog.telegramUrl) },
                onContactWhatsApp = { onOpenWhatsApp(dialog.whatsappUrl) },
                onExit = onExitApp,
                onBackPressed = onBackPressed,
            )
        }

        is RoyalDialogState.NetworkError -> {
            SmartphoneNetworkErrorDialog(
                dialog = dialog,
                onRetry = onReload,
                onContinueOffline = onContinueOffline,
                onManagePlaylists = onManagePlaylists,
                onExit = onExitApp,
            )
        }

        RoyalDialogState.ExitConfirmation -> {
            SmartphoneExitDialog(
                words = state.words,
                onConfirm = onExitApp,
                onDismiss = onDismissExitDialog,
            )
        }
    }

    if (state.showExitDialog) {
        SmartphoneExitDialog(
            words = state.words,
            onConfirm = onExitApp,
            onDismiss = onDismissExitDialog,
        )
    }
}

@Composable
private fun stageLabel(state: RoyalStartupUiState): String = when (state.stage) {
    RoyalSplashStage.IDENTITY -> stringResource(string.feat_splash_stage_identity)
    RoyalSplashStage.AUTH -> stringResource(string.feat_splash_stage_auth)
    RoyalSplashStage.SUBSCRIPTION -> stringResource(string.feat_splash_stage_subscription)
    RoyalSplashStage.SYNC -> {
        if (state.syncedChannelCount > 0) {
            stringResource(string.feat_splash_stage_sync_count, state.syncedChannelCount)
        } else {
            stringResource(string.feat_splash_stage_sync)
        }
    }

    RoyalSplashStage.READY -> stringResource(string.feat_splash_stage_ready)
}

@Composable
internal fun SmartphoneBanDialog(
    dialog: RoyalDialogState.Banned,
    onContact: () -> Unit,
    onExit: () -> Unit,
    onBackPressed: () -> Unit = onExit,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    val primaryFocus = remember { FocusRequester() }
    RequestInitialTvFocus(primaryFocus)

    Dialog(
        onDismissRequest = onBackPressed,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalGoldColors.Black80)
                .padding(uiProfile.screenPaddingH),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .widthIn(max = if (uiProfile.isTv) 760.dp else 640.dp)
                    .fillMaxWidth(0.92f)
                    .royalXmlBackground(RoyalFoundationR.drawable.bg_ban_box)
                    .padding(if (uiProfile.isTv) 24.dp else 18.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(0.65f)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = dialog.copy.title,
                        color = RoyalGoldColors.BanTitleRed,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = uiProfile.titleTextSize,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = dialog.copy.description,
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = uiProfile.bodyTextSize,
                    )
                    Text(
                        text = "${dialog.copy.macLabel} ${dialog.macAddress}",
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = uiProfile.bodyTextSize,
                    )
                    Text(
                        text = "${dialog.copy.keyLabel} ${dialog.deviceKey}",
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = uiProfile.bodyTextSize,
                    )
                    Text(
                        text = dialog.supportUrl,
                        color = RoyalGoldColors.SupportLinkBlue,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = uiProfile.captionTextSize,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SmartphoneXmlButton(
                            label = dialog.copy.contactLabel,
                            drawableRes = RoyalFoundationR.drawable.btn_contact_bg,
                            focusRequester = primaryFocus,
                            onClick = onContact,
                            modifier = Modifier.weight(1f),
                        )
                        SmartphoneXmlButton(
                            label = dialog.copy.exitLabel,
                            drawableRes = RoyalFoundationR.drawable.btn_reload_bg,
                            onClick = onExit,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(0.35f),
                ) {
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.image_qrcode),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(if (uiProfile.isTv) 128.dp else 92.dp),
                    )
                    Text(
                        text = ROYAL_TELEGRAM_URL,
                        color = RoyalGoldColors.SupportLinkBlue,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = uiProfile.captionTextSize,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun SmartphoneSubscriptionDialog(
    dialog: RoyalDialogState.SubscriptionNotice,
    words: WordModels,
    onContinue: () -> Unit,
    onCancel: () -> Unit,
    onOpenWebsite: () -> Unit,
    onContactTelegram: () -> Unit,
    onContactWhatsApp: () -> Unit,
    onExit: () -> Unit,
    onBackPressed: () -> Unit,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    val primaryFocus = remember { FocusRequester() }
    RequestInitialTvFocus(primaryFocus)

    // Exact Step 5 visibility rules:
    // - state != -1: hide WhatsApp button, Telegram button, and TV WhatsApp block; keep standard QR visible.
    // - state == -1 on Mobile: show WhatsApp button, Telegram button, and standard QR.
    // - state == -1 on TV: hide WhatsApp/Telegram buttons, old QR, scan-code label, and top logo;
    //   show TV WhatsApp block (ly_tv_whatsapp) and TV QR container (ly_tv_qrs).
    val isExpired = dialog.dialogState == -1
    val isTvMode = dialog.isTvLike || uiProfile.isTv
    val primaryLabel = when {
        !isExpired -> words.strContinue
        isTvMode -> words.ok
        else -> words.openWebsite
    }
    val onPrimaryClick: () -> Unit = when {
        !isExpired -> onContinue
        isTvMode -> onExit
        else -> onOpenWebsite
    }

    Dialog(
        onDismissRequest = onBackPressed,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalGoldColors.Black80)
                .padding(uiProfile.screenPaddingH),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .widthIn(max = if (uiProfile.isTv) 780.dp else 650.dp)
                    .fillMaxWidth(0.92f)
                    .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                    .padding(if (uiProfile.isTv) 24.dp else 18.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(0.66f)
                        .verticalScroll(rememberScrollState()),
                ) {
                    if (dialog.title.isNotBlank()) {
                        Text(
                            text = dialog.title,
                            color = RoyalGoldColors.Yellow,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = uiProfile.headingTextSize,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = dialog.description,
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = uiProfile.bodyTextSize,
                    )
                    Text(
                        text = "${words.macAddress}: ${dialog.macAddress}",
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = uiProfile.bodyTextSize,
                    )
                    Text(
                        text = "${words.deviceKey}: ${dialog.deviceKey}",
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = uiProfile.bodyTextSize,
                    )
                    Text(
                        text = stringResource(string.feat_splash_portal_hint, dialog.websiteUrl),
                        color = RoyalGoldColors.GoldPrimary,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = uiProfile.captionTextSize,
                    )

                    // ly_tv_whatsapp: visible ONLY when state == -1 on TV
                    if (isExpired && isTvMode) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .royalXmlBackground(RoyalFoundationR.drawable.portal_bg_gold)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = stringResource(string.feat_splash_tv_whatsapp_title),
                                color = RoyalGoldColors.Yellow,
                                fontFamily = RoyalFonts.Regular,
                                fontSize = uiProfile.bodyTextSize,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = stringResource(string.feat_splash_tv_whatsapp_desc, dialog.websiteUrl),
                                color = RoyalGoldColors.White,
                                fontFamily = RoyalFonts.Light,
                                fontSize = uiProfile.captionTextSize,
                            )
                        }
                    }

                    Spacer(Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SmartphoneXmlButton(
                            label = primaryLabel,
                            drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                            emphasized = true,
                            focusRequester = primaryFocus,
                            onClick = onPrimaryClick,
                            modifier = Modifier.weight(1f),
                        )
                        SmartphoneXmlButton(
                            label = words.cancel,
                            drawableRes = RoyalFoundationR.drawable.btn_reload_bg,
                            onClick = onCancel,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // WhatsApp & Telegram buttons: visible ONLY when state == -1 on Mobile
                    if (isExpired && !isTvMode) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            SmartphoneXmlButton(
                                label = stringResource(string.feat_splash_action_contact_whatsapp),
                                drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                                onClick = onContactWhatsApp,
                                modifier = Modifier.weight(1f),
                            )
                            SmartphoneXmlButton(
                                label = stringResource(string.feat_splash_action_contact_telegram),
                                drawableRes = RoyalFoundationR.drawable.btn_contact_bg,
                                onClick = onContactTelegram,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                if (isExpired && isTvMode) {
                    // ly_tv_qrs: visible ONLY when state == -1 on TV
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(0.34f),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(
                                    painter = painterResource(id = RoyalFoundationR.drawable.image_qrcode),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(72.dp),
                                )
                                Text(
                                    text = dialog.websiteUrl.removePrefix("https://"),
                                    color = RoyalGoldColors.Yellow,
                                    fontFamily = RoyalFonts.Light,
                                    fontSize = 9.sp,
                                    textAlign = TextAlign.Center,
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(
                                    painter = painterResource(id = RoyalFoundationR.drawable.image_qrcode),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(72.dp),
                                )
                                Text(
                                    text = dialog.telegramUrl.removePrefix("https://"),
                                    color = RoyalGoldColors.SupportLinkBlue,
                                    fontFamily = RoyalFonts.Light,
                                    fontSize = 9.sp,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    // Standard QR + scan-code label + top logo (visible for state != -1 and state == -1 on Mobile)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(0.34f),
                    ) {
                        RoyalCrownLogo(
                            useAlternateLogo = false,
                            modifier = Modifier.size(width = 100.dp, height = 56.dp),
                        )
                        Image(
                            painter = painterResource(id = RoyalFoundationR.drawable.image_qrcode),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(84.dp),
                        )
                        Text(
                            text = stringResource(string.feat_splash_scan_code),
                            color = RoyalGoldColors.Yellow,
                            fontFamily = RoyalFonts.Light,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartphoneNetworkErrorDialog(
    dialog: RoyalDialogState.NetworkError,
    onRetry: () -> Unit,
    onContinueOffline: () -> Unit,
    onManagePlaylists: () -> Unit,
    onExit: () -> Unit,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    val retryFocus = remember { FocusRequester() }
    RequestInitialTvFocus(retryFocus)

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalGoldColors.Black80)
                .padding(uiProfile.screenPaddingH),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .widthIn(max = uiProfile.dialogMaxWidth)
                    .fillMaxWidth(0.88f)
                    .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                    .padding(if (uiProfile.isTv) 22.dp else 18.dp),
            ) {
                Image(
                    painter = painterResource(id = RoyalFoundationR.drawable.image_connection),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(if (uiProfile.isTv) 58.dp else 48.dp),
                )
                Text(
                    text = stringResource(string.feat_splash_network_error_title),
                    color = RoyalGoldColors.Yellow,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = uiProfile.headingTextSize,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(string.feat_splash_network_error_desc),
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = uiProfile.bodyTextSize,
                    textAlign = TextAlign.Center,
                )
                if (dialog.reason.isNotBlank()) {
                    Text(
                        text = dialog.reason,
                        color = RoyalGoldColors.Gray,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = uiProfile.captionTextSize,
                        textAlign = TextAlign.Center,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SmartphoneXmlButton(
                        label = stringResource(string.feat_splash_action_retry),
                        drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                        emphasized = true,
                        focusRequester = retryFocus,
                        onClick = onRetry,
                        modifier = Modifier.weight(1f),
                    )
                    SmartphoneXmlButton(
                        label = stringResource(
                            if (dialog.hasLocalPlaylists) {
                                string.feat_splash_action_open_home
                            } else {
                                string.feat_splash_action_manage_playlists
                            },
                        ),
                        drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                        onClick = if (dialog.hasLocalPlaylists) onContinueOffline else onManagePlaylists,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SmartphoneXmlButton(
                        label = stringResource(string.feat_splash_action_manage_playlists),
                        drawableRes = RoyalFoundationR.drawable.btn_reload_bg,
                        onClick = onManagePlaylists,
                        modifier = Modifier.weight(1f),
                    )
                    SmartphoneXmlButton(
                        label = stringResource(string.feat_splash_action_exit),
                        drawableRes = RoyalFoundationR.drawable.btn_reload_bg,
                        onClick = onExit,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SmartphoneExitDialog(
    words: WordModels,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    val noFocus = remember { FocusRequester() }
    RequestInitialTvFocus(noFocus)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .width(if (uiProfile.isTv) 440.dp else 340.dp)
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .padding(if (uiProfile.isTv) 22.dp else 18.dp),
        ) {
            Text(
                text = words.exit,
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = uiProfile.headingTextSize,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = words.exitDescription,
                color = RoyalGoldColors.Gray,
                fontFamily = RoyalFonts.Regular,
                fontSize = uiProfile.bodyTextSize,
                textAlign = TextAlign.Center,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                SmartphoneXmlButton(
                    label = words.no,
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    focusRequester = noFocus,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                SmartphoneXmlButton(
                    label = words.strYes,
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    emphasized = true,
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
internal fun SmartphoneXmlButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    drawableRes: Int = RoyalFoundationR.drawable.btn_fav_bg_gold,
    emphasized: Boolean = false,
    enabled: Boolean = true,
    focusRequester: FocusRequester? = null,
    focusZoomLevel: RoyalFocusZoomLevel = RoyalFocusZoomLevel.XSMALL,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    RoyalXmlSurface(
        drawableRes = drawableRes,
        onClick = onClick,
        enabled = enabled,
        selected = emphasized,
        focusable = uiProfile.dpadFocusEnabled,
        focusRequester = focusRequester,
        focusZoomLevel = focusZoomLevel,
        treatPrimaryAsFocusedWhenUnfocused = drawableRes == RoyalFoundationR.drawable.btn_play_bg_gold,
        semanticsLabel = label,
        modifier = modifier.heightIn(min = uiProfile.buttonMinHeight),
    ) { focused, _ ->
        Text(
            text = label,
            color = if (enabled) RoyalGoldColors.White else RoyalGoldColors.Gray,
            fontFamily = RoyalFonts.Regular,
            fontSize = uiProfile.typography.small,
            fontWeight = if (focused || emphasized) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(
                horizontal = if (uiProfile.isTv) 16.dp else 12.dp,
                vertical = if (uiProfile.isTv) 8.dp else 9.dp,
            ),
        )
    }
}
