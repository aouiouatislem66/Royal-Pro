package com.m3u.smartphone.ui.royal

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m3u.business.playlist.configuration.royal.RoyalHomeUiState
import com.m3u.core.foundation.R as RoyalFoundationR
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min
import kotlinx.coroutines.delay

@Composable
fun SmartphoneRoyalHomeScreen(
    state: RoyalHomeUiState,
    onOpenLive: () -> Unit,
    onOpenMovies: () -> Unit,
    onOpenSeries: () -> Unit,
    onOpenSports: () -> Unit,
    onOpenChangePlaylist: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAccount: () -> Unit,
    onDismissAccount: () -> Unit,
    onReload: () -> Unit,
    onRequestExit: () -> Unit,
    onDismissExit: () -> Unit,
    onConfirmExit: () -> Unit,
    onStatusMessageShown: () -> Unit,
) {
    val context = LocalContext.current
    val uiProfile = LocalRoyalDeviceUiProfile.current
    val liveFocusRequester = remember { FocusRequester() }
    var clockText by remember { mutableStateOf(formatMobileClock()) }

    RequestInitialTvFocus(
        focusRequester = liveFocusRequester,
        state.showAccountDialog,
        state.showExitDialog,
        condition = !state.showAccountDialog && !state.showExitDialog,
    )

    LaunchedEffect(Unit) {
        while (true) {
            clockText = formatMobileClock()
            delay(30_000L)
        }
    }

    LaunchedEffect(state.statusMessage) {
        val message = state.statusMessage ?: return@LaunchedEffect
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        onStatusMessageShown()
    }

    BackHandler(enabled = true) {
        when {
            state.showAccountDialog -> onDismissAccount()
            state.showExitDialog -> onDismissExit()
            else -> onRequestExit()
        }
    }

    RoyalSplashBackdrop(
        useHomeBackground = true,
        scrimColor = RoyalGoldColors.Black30,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val scale = min(maxWidth.value / 490f, maxHeight.value / 295f)
                .coerceIn(uiProfile.homeScaleMin, uiProfile.homeScaleMax)
            fun sdp(value: Float) = (value * scale).dp
            fun ssp(value: Float) = (value * scale).sp

            Text(
                text = clockText,
                color = RoyalGoldColors.Gray,
                fontFamily = RoyalFonts.Numbers,
                fontSize = ssp(11f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(sdp(15f)),
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.align(Alignment.Center),
            ) {
                RoyalCrownLogo(
                    useAlternateLogo = true,
                    modifier = Modifier
                        .width(sdp(210f))
                        .height(sdp(104f)),
                )

                Spacer(modifier = Modifier.height(sdp(6f)))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(sdp(10f)),
                    verticalAlignment = Alignment.Top,
                ) {
                    MobileHomeLargeTile(
                        label = stringResource(string.feat_royal_home_live),
                        iconRes = RoyalFoundationR.drawable.tv_icon_gold,
                        iconSize = sdp(60f),
                        fontSize = ssp(13f),
                        focusRequester = liveFocusRequester,
                        onClick = onOpenLive,
                        modifier = Modifier
                            .width(sdp(90f))
                            .height(sdp(160f)),
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(sdp(10f))) {
                        Row(horizontalArrangement = Arrangement.spacedBy(sdp(10f))) {
                            MobileHomeMediumTile(
                                label = stringResource(string.feat_royal_home_movies),
                                iconRes = RoyalFoundationR.drawable.movie_icon_gold,
                                iconSize = sdp(30f),
                                fontSize = ssp(9f),
                                onClick = onOpenMovies,
                                modifier = Modifier
                                    .width(sdp(70f))
                                    .height(sdp(75f)),
                            )
                            MobileHomeMediumTile(
                                label = stringResource(string.feat_royal_home_series),
                                iconRes = RoyalFoundationR.drawable.icon_series_gold,
                                iconSize = sdp(30f),
                                fontSize = ssp(9f),
                                onClick = onOpenSeries,
                                modifier = Modifier
                                    .width(sdp(70f))
                                    .height(sdp(75f)),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(sdp(10f))) {
                            MobileHomeMediumTile(
                                label = stringResource(string.feat_royal_home_account),
                                iconRes = RoyalFoundationR.drawable.account_icon_gold,
                                iconSize = sdp(30f),
                                fontSize = ssp(9f),
                                onClick = onOpenAccount,
                                modifier = Modifier
                                    .width(sdp(70f))
                                    .height(sdp(75f)),
                            )
                            MobileHomeMediumTile(
                                label = stringResource(string.feat_royal_home_change_playlist),
                                iconRes = RoyalFoundationR.drawable.change_m3u_icon_gold,
                                iconSize = sdp(30f),
                                fontSize = ssp(9f),
                                onClick = onOpenChangePlaylist,
                                modifier = Modifier
                                    .width(sdp(70f))
                                    .height(sdp(75f)),
                            )
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(sdp(10f)),
                        modifier = Modifier.width(sdp(200f)),
                    ) {
                        MobileHomeBannerTile(
                            state = state,
                            titleSize = ssp(10f),
                            bodySize = ssp(8f),
                            metaSize = ssp(7f),
                            iconSize = sdp(16f),
                            padding = sdp(8f),
                            onClick = onOpenSports,
                            modifier = Modifier
                                .width(sdp(200f))
                                .height(sdp(115f))
                                .clipToBounds(),
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(sdp(10f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            MobileHomeSmallIconTile(
                                label = stringResource(string.feat_royal_home_settings),
                                iconRes = RoyalFoundationR.drawable.ic_setting_gold,
                                iconSize = sdp(17f),
                                onClick = onOpenSettings,
                                modifier = Modifier
                                    .width(sdp(60f))
                                    .height(sdp(35f)),
                            )
                            MobileHomeSmallIconTile(
                                label = stringResource(string.feat_royal_home_reload),
                                iconRes = RoyalFoundationR.drawable.reload_icon_gold,
                                iconSize = sdp(15f),
                                onClick = onReload,
                                modifier = Modifier
                                    .width(sdp(60f))
                                    .height(sdp(35f)),
                            )
                            MobileHomeSmallIconTile(
                                label = stringResource(string.feat_royal_home_exit),
                                iconRes = RoyalFoundationR.drawable.exit_icon_gold,
                                iconSize = sdp(15f),
                                onClick = onRequestExit,
                                modifier = Modifier
                                    .width(sdp(60f))
                                    .height(sdp(35f)),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(sdp(6f)))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.height(sdp(28f)),
                ) {
                    if (state.isReloading) {
                        RoyalGifLoader(modifier = Modifier.size(sdp(25f)))
                    }
                }
            }

            Text(
                text = "v${state.appVersion}",
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = ssp(12f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = sdp(15f), bottom = sdp(8f)),
            )

            if (state.showAccountDialog) {
                MobileRoyalAccountDialog(
                    state = state,
                    onDismiss = onDismissAccount,
                )
            }

            if (state.showExitDialog) {
                MobileRoyalHomeExitDialog(
                    onConfirmExit = onConfirmExit,
                    onDismiss = onDismissExit,
                )
            }
        }
    }
}

@Composable
private fun MobileHomeLargeTile(
    label: String,
    iconRes: Int,
    iconSize: Dp,
    fontSize: TextUnit,
    focusRequester: FocusRequester,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    RoyalXmlSurface(
        drawableRes = RoyalFoundationR.drawable.home_item_bg_gold,
        onClick = onClick,
        focusable = uiProfile.dpadFocusEnabled,
        focusRequester = focusRequester,
        focusZoomLevel = RoyalFocusZoomLevel.SMALL,
        semanticsLabel = label,
        modifier = modifier,
    ) { _, _ ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(iconSize),
            )
            Text(
                text = label,
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = fontSize,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MobileHomeMediumTile(
    label: String,
    iconRes: Int,
    iconSize: Dp,
    fontSize: TextUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    RoyalXmlSurface(
        drawableRes = RoyalFoundationR.drawable.home_item_bg_gold,
        onClick = onClick,
        focusable = uiProfile.dpadFocusEnabled,
        focusZoomLevel = RoyalFocusZoomLevel.SMALL,
        semanticsLabel = label,
        modifier = modifier,
    ) { _, _ ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(iconSize),
            )
            Text(
                text = label,
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = fontSize,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MobileHomeBannerTile(
    state: RoyalHomeUiState,
    titleSize: TextUnit,
    bodySize: TextUnit,
    metaSize: TextUnit,
    iconSize: Dp,
    padding: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = state.bannerMessageTitle.ifBlank {
        state.activePlaylistTitle.ifBlank { stringResource(string.feat_royal_home_sports) }
    }
    val subtitle = state.bannerMessageBody.ifBlank {
        "${state.accountState} • ${stringResource(string.feat_royal_home_expiry_date)}: ${state.expiryDate}"
    }
    val uiProfile = LocalRoyalDeviceUiProfile.current
    RoyalXmlSurface(
        drawableRes = RoyalFoundationR.drawable.home_item_bg_gold,
        onClick = onClick,
        focusable = uiProfile.dpadFocusEnabled,
        focusZoomLevel = RoyalFocusZoomLevel.SMALL,
        semanticsLabel = title,
        contentAlignment = Alignment.TopStart,
        modifier = modifier,
    ) { _, _ ->
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Image(
                    painter = painterResource(id = RoyalFoundationR.drawable.icon_live),
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                )
                Text(
                    text = title,
                    color = RoyalGoldColors.Yellow,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = titleSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = subtitle,
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = bodySize,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${stringResource(string.feat_royal_home_live)}: ${state.liveCount}",
                    color = RoyalGoldColors.Gray,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = metaSize,
                    maxLines = 1,
                )
                Text(
                    text = "${stringResource(string.feat_royal_home_movies)}: ${state.moviesCount}",
                    color = RoyalGoldColors.Gray,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = metaSize,
                    maxLines = 1,
                )
                Text(
                    text = "${stringResource(string.feat_royal_home_series)}: ${state.seriesCount}",
                    color = RoyalGoldColors.Gray,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = metaSize,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun MobileHomeSmallIconTile(
    label: String,
    iconRes: Int,
    iconSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    RoyalXmlSurface(
        drawableRes = RoyalFoundationR.drawable.home_small_item_bg_gold,
        onClick = onClick,
        focusable = uiProfile.dpadFocusEnabled,
        focusZoomLevel = RoyalFocusZoomLevel.XSMALL,
        semanticsLabel = label,
        modifier = modifier,
    ) { _, _ ->
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
private fun MobileRoyalAccountDialog(
    state: RoyalHomeUiState,
    onDismiss: () -> Unit,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    val closeFocus = remember { FocusRequester() }
    RequestInitialTvFocus(closeFocus)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black80)
            .clickable(onClick = onDismiss),
    ) {
        Column(
            modifier = Modifier
                .width(if (uiProfile.isTv) 500.dp else 380.dp)
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .clickable(enabled = false) { },
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .royalXmlBackground(RoyalFoundationR.drawable.dlg_top_bg_gold)
                    .padding(vertical = 10.dp),
            ) {
                Text(
                    text = stringResource(string.feat_royal_home_account),
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = uiProfile.headingTextSize,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(if (uiProfile.isTv) 10.dp else 8.dp),
                modifier = Modifier.padding(if (uiProfile.isTv) 20.dp else 16.dp),
            ) {
                MobileAccountRow(stringResource(string.feat_splash_mac_label), state.macAddress)
                MobileAccountRow(stringResource(string.feat_splash_device_key_label), state.deviceKey)
                MobileAccountRow(stringResource(string.feat_royal_home_account_state), state.accountState)
                MobileAccountRow(stringResource(string.feat_royal_home_expiry_date), state.expiryDate)
                MobileAccountRow(stringResource(string.feat_royal_home_playlist_expiry), state.playlistExpiryDate)
                Spacer(modifier = Modifier.height(4.dp))
                SmartphoneXmlButton(
                    label = stringResource(string.feat_royal_live_ok),
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    emphasized = true,
                    focusRequester = closeFocus,
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun MobileAccountRow(
    label: String,
    value: String,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = label,
            color = RoyalGoldColors.Gray,
            fontFamily = RoyalFonts.Regular,
            fontSize = uiProfile.bodyTextSize,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            color = RoyalGoldColors.White,
            fontFamily = RoyalFonts.Regular,
            fontSize = uiProfile.bodyTextSize,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MobileRoyalHomeExitDialog(
    onConfirmExit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    val noFocus = remember { FocusRequester() }
    RequestInitialTvFocus(noFocus)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black80)
            .clickable(onClick = onDismiss),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (uiProfile.isTv) 16.dp else 12.dp),
            modifier = Modifier
                .width(if (uiProfile.isTv) 460.dp else 360.dp)
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .clickable(enabled = false) { }
                .padding(if (uiProfile.isTv) 24.dp else 18.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_home_exit),
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = uiProfile.headingTextSize,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(string.feat_royal_home_exit_confirm),
                color = RoyalGoldColors.Gray,
                fontFamily = RoyalFonts.Regular,
                fontSize = uiProfile.bodyTextSize,
                textAlign = TextAlign.Center,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                SmartphoneXmlButton(
                    label = stringResource(string.feat_royal_home_yes),
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    onClick = onConfirmExit,
                    modifier = Modifier.weight(1f),
                )
                SmartphoneXmlButton(
                    label = stringResource(string.feat_royal_home_no),
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    emphasized = true,
                    focusRequester = noFocus,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

private fun formatMobileClock(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
