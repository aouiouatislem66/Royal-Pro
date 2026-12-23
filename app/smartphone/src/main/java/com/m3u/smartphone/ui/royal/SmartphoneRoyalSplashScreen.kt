package com.m3u.smartphone.ui.royal

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.m3u.business.playlist.configuration.royal.RoyalDialogState
import com.m3u.business.playlist.configuration.royal.RoyalStartupUiState
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ROYAL_TELEGRAM_URL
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
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle

@Composable
private fun rememberRoyalSdpScale(): Float {
    val sw = LocalRoyalDeviceUiProfile.current.smallestScreenWidthDp
    return remember(sw) {
        if (sw < 300) {
            1f
        } else {
            val bucketSw = ((sw.coerceAtMost(1080) / 30) * 30).coerceAtLeast(300)
            bucketSw / 300f
        }
    }
}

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
    val sdpScale = rememberRoyalSdpScale()
    val density = LocalDensity.current
    fun sdp(value: Int): Dp = (value * sdpScale).dp
    val macKeyTextSize = with(density) { sdp(8).toSp() }
    val macKeyTextStyle = TextStyle(
        color = RoyalGoldColors.White,
        fontFamily = RoyalFonts.Regular,
        fontSize = macKeyTextSize,
        lineHeight = with(density) { (sdp(8) * 1.15f).toSp() },
        platformStyle = PlatformTextStyle(includeFontPadding = false),
    )

    // activity_main.xml: root background = @drawable/winget2 (FillBounds), no safeDrawing padding
    RoyalSplashBackdrop(
        useHomeBackground = false,
        scrimColor = Color.Transparent,
        applySafeDrawingInsets = false,
        contentScale = ContentScale.FillBounds,
        modifier = modifier,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(sdp(3)),
                horizontalAlignment = Alignment.Start,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = sdp(10), end = sdp(15)),
            ) {
                val macText = if (state.macAddress.isNotBlank()) {
                    "Mac Address: ${state.macAddress}"
                } else {
                    ""
                }
                val keyText = if (state.deviceKey.isNotBlank()) {
                    "Device Key: ${state.deviceKey}"
                } else {
                    ""
                }
                Text(
                    text = macText,
                    style = macKeyTextStyle,
                    maxLines = 1,
                )
                Text(
                    text = keyText,
                    style = macKeyTextStyle,
                    maxLines = 1,
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = sdp(10)),
            ) {
                RoyalCrownLogo(
                    useAlternateLogo = false,
                    modifier = Modifier.size(width = sdp(200), height = sdp(120)),
                )
                Spacer(Modifier.height(sdp(20)))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(sdp(50)),
                ) {
                    if (state.isLoaderVisible) {
                        RoyalGifLoader(modifier = Modifier.fillMaxSize())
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