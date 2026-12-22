package com.m3u.tv.royal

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.m3u.business.playlist.configuration.royal.RoyalDialogState
import com.m3u.business.playlist.configuration.royal.RoyalSplashStage
import com.m3u.business.playlist.configuration.royal.RoyalStartupUiState
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ROYAL_TELEGRAM_URL
import com.m3u.core.foundation.royal.ROYAL_WEBSITE_URL
import com.m3u.core.foundation.royal.RoyalDeviceFormFactor
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalFonts
import com.m3u.core.foundation.royal.ui.RoyalGifLoader
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.core.foundation.royal.ui.royalXmlBackground
import com.m3u.i18n.R.string

@Composable
fun TvRoyalSplashScreen(
    state: RoyalStartupUiState,
    onContinueFromNotice: () -> Unit,
    onReload: () -> Unit,
    onOpenWebsite: (String) -> Unit,
    onOpenTelegram: (String) -> Unit,
    onManagePlaylists: () -> Unit,
    onContinueOffline: () -> Unit,
    onExitApp: () -> Unit,
    onDismissExitDialog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RoyalSplashBackdrop(
        useHomeBackground = false,
        scrimColor = Color.Transparent,
        modifier = modifier,
    ) {
        // Matches activity_main.xml: plain top-left resolution/device label, top-right MAC & Device Key,
        // centered home_logo + loader.gif, minimal progress bar below loader.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            val deviceLabel = when (state.formFactor) {
                RoyalDeviceFormFactor.AMAZON_TV -> stringResource(string.feat_splash_device_amazon)
                RoyalDeviceFormFactor.TV -> stringResource(string.feat_splash_device_tv)
                RoyalDeviceFormFactor.TABLET -> stringResource(string.feat_splash_device_tablet)
                RoyalDeviceFormFactor.MOBILE -> stringResource(string.feat_splash_device_mobile)
            }
            val topLeftText = if (state.densityLabel.isNotBlank()) {
                "$deviceLabel · ${state.densityLabel}"
            } else {
                deviceLabel
            }
            Text(
                text = topLeftText,
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = 15.sp,
                modifier = Modifier.align(Alignment.TopStart),
            )

            if (state.macAddress.isNotBlank() || state.deviceKey.isNotBlank()) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Text(
                        text = stringResource(string.feat_splash_mac_value, state.macAddress),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 12.sp,
                    )
                    Text(
                        text = stringResource(string.feat_splash_device_key_value, state.deviceKey),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 12.sp,
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.align(Alignment.Center),
            ) {
                RoyalCrownLogo(modifier = Modifier.size(width = 240.dp, height = 144.dp))
                Spacer(Modifier.height(22.dp))
                RoyalGifLoader(modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(14.dp))

                val fraction = (state.progressPercent.coerceIn(0, 100)) / 100f
                Box(
                    modifier = Modifier
                        .width(260.dp)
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
                    modifier = Modifier.width(260.dp),
                ) {
                    Text(
                        text = tvStageLabel(state),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Light,
                        fontSize = 13.sp,
                    )
                    Text(
                        text = stringResource(
                            string.feat_splash_progress_percent,
                            state.progressPercent.coerceIn(0, 100),
                        ),
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = 13.sp,
                    )
                }
            }
        }

        when (val dialog = state.dialog) {
            RoyalDialogState.None -> Unit

            is RoyalDialogState.Banned -> {
                TvRoyalBanModal(
                    dialog = dialog,
                    onContact = { onOpenTelegram(dialog.supportUrl) },
                    onExit = onExitApp,
                )
            }

            is RoyalDialogState.SubscriptionNotice -> {
                TvRoyalSubscriptionModal(
                    dialog = dialog,
                    onContinue = onContinueFromNotice,
                    onReload = onReload,
                    onOpenWebsite = { onOpenWebsite(dialog.websiteUrl) },
                    onContactTelegram = { onOpenTelegram(dialog.telegramUrl) },
                    onManagePlaylists = onManagePlaylists,
                    onExit = onExitApp,
                )
            }

            is RoyalDialogState.NetworkError -> {
                TvRoyalNetworkErrorModal(
                    dialog = dialog,
                    onRetry = onReload,
                    onContinueOffline = onContinueOffline,
                    onManagePlaylists = onManagePlaylists,
                    onExit = onExitApp,
                )
            }

            RoyalDialogState.ExitConfirmation -> {
                TvRoyalExitModal(
                    onConfirm = onExitApp,
                    onDismiss = onDismissExitDialog,
                )
            }
        }
    }
}

@Composable
private fun tvStageLabel(state: RoyalStartupUiState): String = when (state.stage) {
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
internal fun TvRoyalBanModal(
    dialog: RoyalDialogState.Banned,
    onContact: () -> Unit,
    onExit: () -> Unit,
) {
    // Matches dialog_banned.xml: 65%/35% split over @color/black_80
    val primaryFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { primaryFocus.requestFocus() }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black80)
            .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(0.65f)
                    .fillMaxHeight()
                    .padding(horizontal = 24.dp),
            ) {
                Text(
                    text = dialog.copy.title,
                    color = RoyalGoldColors.BanTitleRed,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = dialog.copy.description,
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = ROYAL_TELEGRAM_URL.removePrefix("https://"),
                    color = RoyalGoldColors.SupportLinkBlue,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    text = dialog.copy.macLabel,
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 15.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = dialog.macAddress,
                    color = RoyalGoldColors.Yellow,
                    fontFamily = RoyalFonts.Numbers,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = dialog.copy.keyLabel,
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 15.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = dialog.deviceKey,
                    color = RoyalGoldColors.Yellow,
                    fontFamily = RoyalFonts.Numbers,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(28.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.widthIn(max = 420.dp),
                ) {
                    TvGoldActionButton(
                        label = dialog.copy.contactLabel,
                        onClick = onContact,
                        drawableRes = RoyalFoundationR.drawable.btn_contact_bg,
                        focusRequester = primaryFocus,
                        modifier = Modifier.weight(1f),
                    )
                    TvGoldActionButton(
                        label = dialog.copy.exitLabel,
                        onClick = onExit,
                        drawableRes = RoyalFoundationR.drawable.btn_reload_bg,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp),
            ) {
                Image(
                    painter = painterResource(id = RoyalFoundationR.drawable.image_qrcode),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(180.dp),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(string.feat_splash_telegram_hint, ROYAL_TELEGRAM_URL),
                    color = RoyalGoldColors.Yellow,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun TvRoyalSubscriptionModal(
    dialog: RoyalDialogState.SubscriptionNotice,
    onContinue: () -> Unit,
    onReload: () -> Unit,
    onOpenWebsite: () -> Unit,
    onContactTelegram: () -> Unit,
    onManagePlaylists: () -> Unit,
    onExit: () -> Unit,
) {
    // Matches fragment_description.xml layout over round_dlg_bg_gold
    val primaryFocus = remember { FocusRequester() }
    LaunchedEffect(dialog) {
        withFrameNanos { }
        runCatching { primaryFocus.requestFocus() }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black80)
            .padding(24.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxWidth()
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .padding(24.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(0.68f)
                    .padding(end = 20.dp),
            ) {
                if (dialog.title.isNotBlank()) {
                    Text(
                        text = dialog.title,
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = dialog.description,
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 15.sp,
                )
                Text(
                    text = stringResource(string.feat_splash_mac_value, dialog.macAddress),
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Numbers,
                    fontSize = 15.sp,
                )
                Text(
                    text = stringResource(string.feat_splash_device_key_value, dialog.deviceKey),
                    color = RoyalGoldColors.Yellow,
                    fontFamily = RoyalFonts.Numbers,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(string.feat_splash_portal_hint, ROYAL_WEBSITE_URL),
                    color = RoyalGoldColors.Yellow,
                    fontFamily = RoyalFonts.Light,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (dialog.canContinue) {
                        TvGoldActionButton(
                            label = stringResource(string.feat_splash_action_continue),
                            onClick = onContinue,
                            drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                            focusRequester = primaryFocus,
                            modifier = Modifier.weight(1f),
                        )
                        TvGoldActionButton(
                            label = stringResource(string.feat_splash_action_manage_playlists),
                            onClick = onManagePlaylists,
                            drawableRes = RoyalFoundationR.drawable.btn_reload_bg,
                            modifier = Modifier.weight(1f),
                        )
                        TvGoldActionButton(
                            label = stringResource(string.feat_splash_action_exit),
                            onClick = onExit,
                            drawableRes = RoyalFoundationR.drawable.btn_reload_bg,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        TvGoldActionButton(
                            label = stringResource(string.feat_splash_action_reload),
                            onClick = onReload,
                            drawableRes = RoyalFoundationR.drawable.btn_reload_bg,
                            focusRequester = primaryFocus,
                            modifier = Modifier.weight(1f),
                        )
                        TvGoldActionButton(
                            label = stringResource(string.feat_splash_action_open_website),
                            onClick = onOpenWebsite,
                            drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                            modifier = Modifier.weight(1f),
                        )
                        TvGoldActionButton(
                            label = stringResource(string.feat_splash_action_contact_telegram),
                            onClick = onContactTelegram,
                            drawableRes = RoyalFoundationR.drawable.btn_contact_bg,
                            modifier = Modifier.weight(1f),
                        )
                        TvGoldActionButton(
                            label = stringResource(string.feat_splash_action_exit),
                            onClick = onExit,
                            drawableRes = RoyalFoundationR.drawable.btn_reload_bg,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(0.32f),
            ) {
                RoyalCrownLogo(modifier = Modifier.size(width = 110.dp, height = 66.dp))
                Image(
                    painter = painterResource(id = RoyalFoundationR.drawable.image_qrcode),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(120.dp),
                )
                Text(
                    text = stringResource(string.feat_splash_telegram_hint, ROYAL_TELEGRAM_URL),
                    color = RoyalGoldColors.Yellow,
                    fontFamily = RoyalFonts.Light,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun TvRoyalNetworkErrorModal(
    dialog: RoyalDialogState.NetworkError,
    onRetry: () -> Unit,
    onContinueOffline: () -> Unit,
    onManagePlaylists: () -> Unit,
    onExit: () -> Unit,
) {
    // Matches fragment_no_connection.xml
    val primaryFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { primaryFocus.requestFocus() }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black50)
            .padding(24.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .padding(20.dp),
        ) {
            Image(
                painter = painterResource(id = RoyalFoundationR.drawable.image_connection),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(width = 64.dp, height = 52.dp),
            )
            Text(
                text = stringResource(string.feat_splash_network_error_title),
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(string.feat_splash_network_error_desc),
                color = RoyalGoldColors.Gray,
                fontFamily = RoyalFonts.Regular,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
            if (dialog.reason.isNotBlank()) {
                Text(
                    text = dialog.reason,
                    color = RoyalGoldColors.Gray,
                    fontFamily = RoyalFonts.Light,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_action_retry),
                    onClick = onRetry,
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    focusRequester = primaryFocus,
                    modifier = Modifier.weight(1f),
                )
                if (dialog.hasLocalPlaylists) {
                    TvGoldActionButton(
                        label = stringResource(string.feat_splash_action_open_home),
                        onClick = onContinueOffline,
                        drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                        modifier = Modifier.weight(1f),
                    )
                }
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_action_manage_playlists),
                    onClick = onManagePlaylists,
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_action_exit),
                    onClick = onExit,
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TvRoyalExitModal(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    // Matches fragment_exit.xml
    val cancelFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { cancelFocus.requestFocus() }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black50)
            .padding(24.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .padding(horizontal = 16.dp, vertical = 20.dp),
        ) {
            Text(
                text = stringResource(string.feat_splash_action_exit),
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(string.feat_royal_home_exit_confirm),
                color = RoyalGoldColors.Gray,
                fontFamily = RoyalFonts.Regular,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_action_yes),
                    onClick = onConfirm,
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_action_no),
                    onClick = onDismiss,
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    focusRequester = cancelFocus,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
