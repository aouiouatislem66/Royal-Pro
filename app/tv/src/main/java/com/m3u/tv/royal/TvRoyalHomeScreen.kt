package com.m3u.tv.royal

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.tv.material3.Text
import com.m3u.business.playlist.configuration.royal.RoyalHomeUiState
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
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
fun TvRoyalHomeScreen(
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
    val liveFocusRequester = remember { FocusRequester() }
    var clockText by remember { mutableStateOf(formatRoyalClock()) }

    LaunchedEffect(Unit) {
        while (true) {
            clockText = formatRoyalClock()
            delay(30_000L)
        }
    }

    LaunchedEffect(state.showAccountDialog, state.showExitDialog) {
        if (!state.showAccountDialog && !state.showExitDialog) {
            withFrameNanos { }
            runCatching { liveFocusRequester.requestFocus() }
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
            // Exact activity_home.xml geometry: 90+10+70+10+70+10+200 = 460sdp wide; 110+10+160 = 280sdp tall
            val scale = min(maxWidth.value / 490f, maxHeight.value / 295f).coerceIn(0.85f, 1.85f)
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
                        .height(sdp(110f)),
                )

                Spacer(modifier = Modifier.height(sdp(6f)))

                // activity_home.xml: ly_live (90x160) | 2x2 grid (70x75) | ly_banner_container (200x115) + 3 small tiles (60x35)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(sdp(10f)),
                    verticalAlignment = Alignment.Top,
                ) {
                    TvHomeLargeTile(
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
                            TvHomeMediumTile(
                                label = stringResource(string.feat_royal_home_movies),
                                iconRes = RoyalFoundationR.drawable.movie_icon_gold,
                                iconSize = sdp(30f),
                                fontSize = ssp(9f),
                                onClick = onOpenMovies,
                                modifier = Modifier
                                    .width(sdp(70f))
                                    .height(sdp(75f)),
                            )
                            TvHomeMediumTile(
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
                            TvHomeMediumTile(
                                label = stringResource(string.feat_royal_home_account),
                                iconRes = RoyalFoundationR.drawable.account_icon_gold,
                                iconSize = sdp(30f),
                                fontSize = ssp(9f),
                                onClick = onOpenAccount,
                                modifier = Modifier
                                    .width(sdp(70f))
                                    .height(sdp(75f)),
                            )
                            TvHomeMediumTile(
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
                        TvHomeBannerTile(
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
                            TvHomeSmallIconTile(
                                label = stringResource(string.feat_royal_home_settings),
                                iconRes = RoyalFoundationR.drawable.ic_setting_gold,
                                iconSize = sdp(17f),
                                onClick = onOpenSettings,
                                modifier = Modifier
                                    .width(sdp(60f))
                                    .height(sdp(35f)),
                            )
                            TvHomeSmallIconTile(
                                label = stringResource(string.feat_royal_home_reload),
                                iconRes = RoyalFoundationR.drawable.reload_icon_gold,
                                iconSize = sdp(15f),
                                onClick = onReload,
                                modifier = Modifier
                                    .width(sdp(60f))
                                    .height(sdp(35f)),
                            )
                            TvHomeSmallIconTile(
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

                Spacer(modifier = Modifier.height(sdp(8f)))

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
                fontSize = ssp(13f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = sdp(15f), bottom = sdp(10f)),
            )

            if (state.showAccountDialog) {
                TvRoyalAccountDialog(
                    state = state,
                    onDismiss = onDismissAccount,
                )
            }

            if (state.showExitDialog) {
                TvRoyalHomeExitDialog(
                    onConfirmExit = onConfirmExit,
                    onDismiss = onDismissExit,
                )
            }
        }
    }
}

@Composable
private fun TvHomeLargeTile(
    label: String,
    iconRes: Int,
    iconSize: Dp,
    fontSize: TextUnit,
    focusRequester: FocusRequester,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RoyalXmlSurface(
        drawableRes = RoyalFoundationR.drawable.home_item_bg_gold,
        onClick = onClick,
        focusRequester = focusRequester,
        semanticsLabel = label,
        modifier = modifier,
    ) { _, _ ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 10.dp),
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
private fun TvHomeMediumTile(
    label: String,
    iconRes: Int,
    iconSize: Dp,
    fontSize: TextUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RoyalXmlSurface(
        drawableRes = RoyalFoundationR.drawable.home_item_bg_gold,
        onClick = onClick,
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
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TvHomeBannerTile(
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
    RoyalXmlSurface(
        drawableRes = RoyalFoundationR.drawable.home_item_bg_gold,
        onClick = onClick,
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
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Image(
                    painter = painterResource(id = RoyalFoundationR.drawable.icon_live),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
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

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
private fun TvHomeSmallIconTile(
    label: String,
    iconRes: Int,
    iconSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RoyalXmlSurface(
        drawableRes = RoyalFoundationR.drawable.home_small_item_bg_gold,
        onClick = onClick,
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
private fun TvRoyalAccountDialog(
    state: RoyalHomeUiState,
    onDismiss: () -> Unit,
) {
    val closeFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { closeFocusRequester.requestFocus() }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black80),
    ) {
        Column(
            modifier = Modifier
                .width(500.dp)
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .royalXmlBackground(RoyalFoundationR.drawable.dlg_top_bg_gold)
                    .padding(vertical = 12.dp),
            ) {
                Text(
                    text = stringResource(string.feat_royal_home_account),
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(20.dp),
            ) {
                AccountInfoRow(
                    label = stringResource(string.feat_splash_mac_label),
                    value = state.macAddress,
                )
                AccountInfoRow(
                    label = stringResource(string.feat_splash_device_key_label),
                    value = state.deviceKey,
                )
                AccountInfoRow(
                    label = stringResource(string.feat_royal_home_account_state),
                    value = state.accountState,
                )
                AccountInfoRow(
                    label = stringResource(string.feat_royal_home_expiry_date),
                    value = state.expiryDate,
                )
                AccountInfoRow(
                    label = stringResource(string.feat_royal_home_playlist_expiry),
                    value = state.playlistExpiryDate,
                )
                Spacer(modifier = Modifier.height(6.dp))
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_live_ok),
                    onClick = onDismiss,
                    emphasized = true,
                    focusRequester = closeFocusRequester,
                )
            }
        }
    }
}

@Composable
private fun AccountInfoRow(
    label: String,
    value: String,
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = label,
            color = RoyalGoldColors.Gray,
            fontFamily = RoyalFonts.Regular,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            color = RoyalGoldColors.White,
            fontFamily = RoyalFonts.Regular,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TvRoyalHomeExitDialog(
    onConfirmExit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val noFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { noFocusRequester.requestFocus() }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black80),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .width(460.dp)
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .padding(24.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_home_exit),
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(string.feat_royal_home_exit_confirm),
                color = RoyalGoldColors.Gray,
                fontFamily = RoyalFonts.Regular,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_home_yes),
                    onClick = onConfirmExit,
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_home_no),
                    onClick = onDismiss,
                    emphasized = true,
                    focusRequester = noFocusRequester,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

private fun formatRoyalClock(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
