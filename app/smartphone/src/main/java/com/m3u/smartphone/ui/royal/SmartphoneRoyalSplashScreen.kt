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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.m3u.core.foundation.royal.ROYAL_WEBSITE_URL
import com.m3u.core.foundation.royal.RoyalDeviceFormFactor
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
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
        scrimColor = RoyalGoldColors.Black30,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            val deviceLabel = when (state.formFactor) {
                RoyalDeviceFormFactor.AMAZON_TV -> stringResource(string.feat_splash_device_amazon)
                RoyalDeviceFormFactor.TV -> stringResource(string.feat_splash_device_tv)
                RoyalDeviceFormFactor.TABLET -> stringResource(string.feat_splash_device_tablet)
                RoyalDeviceFormFactor.MOBILE -> stringResource(string.feat_splash_device_mobile)
            }
            val badgeText = if (state.densityLabel.isNotBlank()) {
                "$deviceLabel · ${state.densityLabel}"
            } else {
                deviceLabel
            }
            Text(
                text = badgeText,
                color = RoyalGoldColors.Gray,
                fontFamily = RoyalFonts.Regular,
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.TopStart),
            )

            if (state.macAddress.isNotBlank() || state.deviceKey.isNotBlank()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Text(
                        text = stringResource(string.feat_splash_mac_value, state.macAddress),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = 11.sp,
                    )
                    Text(
                        text = stringResource(string.feat_splash_device_key_value, state.deviceKey),
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = 11.sp,
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 460.dp)
                    .fillMaxWidth(),
            ) {
                RoyalCrownLogo(
                    useAlternateLogo = false,
                    modifier = Modifier.size(width = 180.dp, height = 104.dp),
                )
                Spacer(Modifier.height(14.dp))
                RoyalGifLoader(modifier = Modifier.size(44.dp))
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
                        fontSize = 12.sp,
                    )
                    Text(
                        text = stringResource(string.feat_splash_progress_percent, state.progressPercent.coerceIn(0, 100)),
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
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
            )
        }

        is RoyalDialogState.SubscriptionNotice -> {
            SmartphoneSubscriptionDialog(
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
                onConfirm = onExitApp,
                onDismiss = onDismissExitDialog,
            )
        }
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
) {
    Dialog(
        onDismissRequest = onExit,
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
                .padding(16.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(0.92f)
                    .royalXmlBackground(RoyalFoundationR.drawable.bg_ban_box)
                    .padding(18.dp),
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
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = dialog.copy.description,
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 12.sp,
                    )
                    Text(
                        text = "${dialog.copy.macLabel} ${dialog.macAddress}",
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = 12.sp,
                    )
                    Text(
                        text = "${dialog.copy.keyLabel} ${dialog.deviceKey}",
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = 12.sp,
                    )
                    Text(
                        text = dialog.supportUrl,
                        color = RoyalGoldColors.SupportLinkBlue,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 11.sp,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SmartphoneXmlButton(
                            label = dialog.copy.contactLabel,
                            drawableRes = RoyalFoundationR.drawable.btn_contact_bg,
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
                        modifier = Modifier.size(92.dp),
                    )
                    Text(
                        text = ROYAL_TELEGRAM_URL,
                        color = RoyalGoldColors.SupportLinkBlue,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 10.sp,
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
    onContinue: () -> Unit,
    onReload: () -> Unit,
    onOpenWebsite: () -> Unit,
    onContactTelegram: () -> Unit,
    onManagePlaylists: () -> Unit,
    onExit: () -> Unit,
) {
    Dialog(
        onDismissRequest = if (dialog.canContinue) onContinue else onExit,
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
                .padding(16.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .widthIn(max = 650.dp)
                    .fillMaxWidth(0.92f)
                    .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                    .padding(18.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(0.68f)
                        .verticalScroll(rememberScrollState()),
                ) {
                    if (dialog.title.isNotBlank()) {
                        Text(
                            text = dialog.title,
                            color = RoyalGoldColors.Yellow,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = dialog.description,
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 12.sp,
                    )
                    Text(
                        text = stringResource(string.feat_splash_mac_value, dialog.macAddress),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = 12.sp,
                    )
                    Text(
                        text = stringResource(string.feat_splash_device_key_value, dialog.deviceKey),
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = 12.sp,
                    )
                    Text(
                        text = stringResource(string.feat_splash_portal_hint, ROYAL_WEBSITE_URL),
                        color = RoyalGoldColors.GoldPrimary,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 11.sp,
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (dialog.canContinue) {
                            SmartphoneXmlButton(
                                label = stringResource(string.feat_splash_action_continue),
                                drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                                emphasized = true,
                                onClick = onContinue,
                                modifier = Modifier.weight(1f),
                            )
                            SmartphoneXmlButton(
                                label = stringResource(string.feat_splash_action_manage_playlists),
                                drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                                onClick = onManagePlaylists,
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            SmartphoneXmlButton(
                                label = stringResource(string.feat_splash_action_reload),
                                drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                                emphasized = true,
                                onClick = onReload,
                                modifier = Modifier.weight(1f),
                            )
                            SmartphoneXmlButton(
                                label = stringResource(string.feat_splash_action_open_website),
                                drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                                onClick = onOpenWebsite,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SmartphoneXmlButton(
                            label = stringResource(string.feat_splash_action_contact_telegram),
                            drawableRes = RoyalFoundationR.drawable.btn_contact_bg,
                            onClick = onContactTelegram,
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

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(0.32f),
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
                .padding(16.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth(0.88f)
                    .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                    .padding(18.dp),
            ) {
                Image(
                    painter = painterResource(id = RoyalFoundationR.drawable.image_connection),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(48.dp),
                )
                Text(
                    text = stringResource(string.feat_splash_network_error_title),
                    color = RoyalGoldColors.Yellow,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(string.feat_splash_network_error_desc),
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                )
                if (dialog.reason.isNotBlank()) {
                    Text(
                        text = dialog.reason,
                        color = RoyalGoldColors.Gray,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = 10.sp,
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
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .width(340.dp)
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .padding(18.dp),
        ) {
            Text(
                text = stringResource(string.feat_splash_action_exit),
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                SmartphoneXmlButton(
                    label = stringResource(string.feat_splash_action_no),
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                SmartphoneXmlButton(
                    label = stringResource(string.feat_splash_action_yes),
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
) {
    RoyalXmlSurface(
        drawableRes = drawableRes,
        onClick = onClick,
        enabled = enabled,
        selected = emphasized,
        focusable = false,
        treatPrimaryAsFocusedWhenUnfocused = drawableRes == RoyalFoundationR.drawable.btn_play_bg_gold,
        semanticsLabel = label,
        modifier = modifier,
    ) { _, _ ->
        Text(
            text = label,
            color = if (enabled) RoyalGoldColors.White else RoyalGoldColors.Gray,
            fontFamily = RoyalFonts.Regular,
            fontSize = 12.sp,
            fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
        )
    }
}
