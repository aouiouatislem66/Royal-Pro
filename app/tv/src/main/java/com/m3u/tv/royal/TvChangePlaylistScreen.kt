package com.m3u.tv.royal

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.tv.material3.Text
import com.m3u.business.playlist.configuration.royal.RoyalChangePlaylistUiState
import com.m3u.business.playlist.configuration.royal.RoyalManualSourceInput
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ROYAL_WEBSITE_URL
import com.m3u.core.foundation.royal.RoyalPlaylistTarget
import com.m3u.core.foundation.royal.RoyalUrlClassifier
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalFonts
import com.m3u.core.foundation.royal.ui.RoyalGifLoader
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.core.foundation.royal.ui.RoyalXmlSurface
import com.m3u.core.foundation.royal.ui.royalXmlBackground
import com.m3u.data.database.model.Playlist
import com.m3u.i18n.R.string
import com.m3u.tv.BuildConfig

@Composable
fun TvChangePlaylistScreen(
    state: RoyalChangePlaylistUiState,
    onReload: () -> Unit,
    onActivateRemote: (Int) -> Unit,
    onOpenLocal: (Playlist) -> Unit,
    onAddManualSource: (RoyalManualSourceInput) -> Unit,
    onOpenHome: () -> Unit,
    onOpenTelegram: (String) -> Unit,
    onExitApp: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddModal by remember { mutableStateOf(false) }
    val reloadFocus = remember { FocusRequester() }
    val firstPortalFocus = remember { FocusRequester() }

    LaunchedEffect(state.remoteUrls.isNotEmpty(), state.localPlaylists.isNotEmpty(), showAddModal) {
        if (!showAddModal && state.bannedDialog == null) {
            withFrameNanos { }
            if (state.remoteUrls.isNotEmpty() || state.localPlaylists.isNotEmpty()) {
                runCatching { firstPortalFocus.requestFocus() }
            } else {
                runCatching { reloadFocus.requestFocus() }
            }
        }
    }

    RoyalSplashBackdrop(
        useHomeBackground = false,
        scrimColor = RoyalGoldColors.Black50,
        modifier = modifier,
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Left 70% pane matching activity_change_playlist.xml (vertical_line = 0.7)
            Box(
                modifier = Modifier
                    .weight(0.70f)
                    .fillMaxHeight()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        RoyalCrownLogo(modifier = Modifier.size(width = 64.dp, height = 40.dp))
                        Box(
                            modifier = Modifier
                                .width(1.5.dp)
                                .height(24.dp)
                                .background(RoyalGoldColors.White),
                        )
                        Text(
                            text = stringResource(string.feat_splash_change_playlist_title),
                            color = RoyalGoldColors.White,
                            fontFamily = RoyalFonts.Light,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1f),
                        )
                        if (state.localPlaylists.isNotEmpty()) {
                            TvGoldActionButton(
                                label = stringResource(string.feat_splash_action_open_home),
                                onClick = onOpenHome,
                                drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                                modifier = Modifier.widthIn(min = 120.dp, max = 160.dp),
                            )
                        }
                    }

                    state.errorMessage?.let { rawError ->
                        RoyalXmlSurface(
                            drawableRes = RoyalFoundationR.drawable.bg_ban_box,
                            onClick = onDismissError,
                            semanticsLabel = rawError,
                            modifier = Modifier.fillMaxWidth(),
                        ) { _, _ ->
                            Text(
                                text = if (rawError == "invalid_input") {
                                    stringResource(string.feat_splash_error_invalid_input)
                                } else {
                                    rawError
                                },
                                color = RoyalGoldColors.White,
                                fontFamily = RoyalFonts.Regular,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }

                    // 3-column grid matching ChangePlaylistActivity.smali setNumColumns(3) + portal_item.xml
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                        itemsIndexed(state.remoteUrls) { index, entry ->
                            val target = remember(entry, state.macAddress) {
                                RoyalUrlClassifier.classify(entry, state.macAddress)
                            }
                            val typeLabel = when (target) {
                                is RoyalPlaylistTarget.Stalker -> stringResource(string.feat_splash_source_stalker)
                                is RoyalPlaylistTarget.Xtream -> stringResource(string.feat_splash_source_xtream)
                                is RoyalPlaylistTarget.M3u,
                                is RoyalPlaylistTarget.Invalid,
                                -> stringResource(string.feat_splash_source_m3u)
                            }
                            val isSelected = index == state.selectedIndex
                            RoyalXmlSurface(
                                drawableRes = RoyalFoundationR.drawable.playlist_item_bg_white_gold,
                                onClick = { onActivateRemote(index) },
                                enabled = !state.isBusy,
                                selected = isSelected,
                                focusRequester = if (index == 0) firstPortalFocus else null,
                                semanticsLabel = entry.name.ifBlank { typeLabel },
                                contentAlignment = Alignment.TopStart,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(106.dp),
                            ) { _, _ ->
                                Column(
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp),
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = entry.name.ifBlank { typeLabel },
                                            color = RoyalGoldColors.Gray,
                                            fontFamily = RoyalFonts.Light,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = entry.url,
                                            color = RoyalGoldColors.White,
                                            fontFamily = RoyalFonts.Light,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (isSelected) {
                                            Text(
                                                text = stringResource(string.feat_splash_badge_active),
                                                color = RoyalGoldColors.White,
                                                fontFamily = RoyalFonts.Light,
                                                fontSize = 10.sp,
                                                modifier = Modifier
                                                    .royalXmlBackground(RoyalFoundationR.drawable.blue_round)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                        Text(
                                            text = typeLabel,
                                            color = RoyalGoldColors.White,
                                            fontFamily = RoyalFonts.Light,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }

                        items(state.localPlaylists, key = { it.url }) { playlist ->
                            val isFirstLocal = state.remoteUrls.isEmpty() && state.localPlaylists.firstOrNull()?.url == playlist.url
                            RoyalXmlSurface(
                                drawableRes = RoyalFoundationR.drawable.playlist_item_bg_white_gold,
                                onClick = { onOpenLocal(playlist) },
                                enabled = !state.isBusy,
                                focusRequester = if (isFirstLocal) firstPortalFocus else null,
                                semanticsLabel = playlist.title,
                                contentAlignment = Alignment.TopStart,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(106.dp),
                            ) { _, _ ->
                                Column(
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp),
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = playlist.title,
                                            color = RoyalGoldColors.Gray,
                                            fontFamily = RoyalFonts.Light,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = playlist.source.value.uppercase(),
                                            color = RoyalGoldColors.White,
                                            fontFamily = RoyalFonts.Light,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                        )
                                    }
                                    Text(
                                        text = stringResource(string.feat_splash_action_activate_source),
                                        color = RoyalGoldColors.White,
                                        fontFamily = RoyalFonts.Light,
                                        fontSize = 10.sp,
                                        modifier = Modifier
                                            .royalXmlBackground(RoyalFoundationR.drawable.blue_round)
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }

                        // Add Playlist tile matching portal_item_add.xml
                        item(key = "__royal_add_playlist__") {
                            RoyalXmlSurface(
                                drawableRes = RoyalFoundationR.drawable.playlist_item_bg_white_gold,
                                onClick = { showAddModal = true },
                                enabled = !state.isBusy,
                                semanticsLabel = stringResource(string.feat_splash_action_add_source),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(106.dp),
                            ) { _, _ ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .royalXmlBackground(RoyalFoundationR.drawable.circle_blue),
                                    ) {
                                        Image(
                                            painter = painterResource(id = RoyalFoundationR.drawable.icons_plus),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = stringResource(string.feat_splash_action_add_source),
                                        color = RoyalGoldColors.White,
                                        fontFamily = RoyalFonts.Light,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Reload button + isolated server notification matching btn_reload_fast, notiTitle, notiContent
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        TvGoldActionButton(
                            label = stringResource(string.feat_splash_action_reload),
                            onClick = onReload,
                            enabled = !state.isBusy,
                            drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                            focusRequester = reloadFocus,
                            modifier = Modifier.widthIn(min = 120.dp, max = 180.dp),
                        )
                        if (state.noticeTitle.isNotBlank()) {
                            Text(
                                text = state.noticeTitle,
                                color = RoyalGoldColors.White,
                                fontFamily = RoyalFonts.Regular,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                        if (state.noticeBody.isNotBlank()) {
                            Text(
                                text = state.noticeBody,
                                color = RoyalGoldColors.White,
                                fontFamily = RoyalFonts.Light,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                if (state.isBusy) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.align(Alignment.Center),
                    ) {
                        RoyalGifLoader(modifier = Modifier.size(56.dp))
                        val progressText = buildString {
                            if (state.syncPhase.isNotBlank()) {
                                append(state.syncPhase)
                            }
                            if (state.syncedChannelCount > 0) {
                                if (isNotEmpty()) append(" · ")
                                append(state.syncedChannelCount)
                            }
                        }
                        if (progressText.isNotBlank()) {
                            Text(
                                text = progressText,
                                color = RoyalGoldColors.Yellow,
                                fontFamily = RoyalFonts.Regular,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            // White vertical divider matching divider_view in activity_change_playlist.xml
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .fillMaxHeight()
                    .background(RoyalGoldColors.White),
            )

            // Right 30% pane matching activity_change_playlist.xml
            Box(
                modifier = Modifier
                    .weight(0.30f)
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.image_qrcode),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(100.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = ROYAL_WEBSITE_URL,
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(string.feat_splash_change_playlist_subtitle, ROYAL_WEBSITE_URL),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(string.feat_splash_mac_label),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 13.sp,
                    )
                    Text(
                        text = state.macAddress,
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = 17.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(string.feat_splash_device_key_label),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 13.sp,
                    )
                    Text(
                        text = state.deviceKey,
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = 17.sp,
                    )
                }
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.BottomEnd),
                )
            }
        }

        if (showAddModal) {
            TvAddSourceModal(
                defaultMac = state.macAddress,
                onDismiss = { showAddModal = false },
                onSubmit = { input ->
                    showAddModal = false
                    onAddManualSource(input)
                },
            )
        }

        state.bannedDialog?.let { banDialog ->
            TvRoyalBanModal(
                dialog = banDialog,
                onContact = { onOpenTelegram(banDialog.supportUrl) },
                onExit = onExitApp,
            )
        }
    }
}

@Composable
private fun TvAddSourceModal(
    defaultMac: String,
    onDismiss: () -> Unit,
    onSubmit: (RoyalManualSourceInput) -> Unit,
) {
    var mode by remember { mutableStateOf("m3u") }
    var name by remember { mutableStateOf("") }
    var m3uUrl by remember { mutableStateOf("") }
    var serverUrl by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var portalUrl by remember { mutableStateOf("") }
    var stalkerMac by remember { mutableStateOf(defaultMac) }
    val firstChipFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { firstChipFocus.requestFocus() }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black50)
            .padding(20.dp),
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .royalXmlBackground(RoyalFoundationR.drawable.dlg_top_bg_gold)
                    .padding(vertical = 10.dp),
            ) {
                Text(
                    text = stringResource(string.feat_splash_action_add_source),
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(18.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TvGoldActionButton(
                        label = stringResource(string.feat_splash_source_m3u),
                        onClick = { mode = "m3u" },
                        emphasized = mode == "m3u",
                        drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                        focusRequester = firstChipFocus,
                        modifier = Modifier.weight(1f),
                    )
                    TvGoldActionButton(
                        label = stringResource(string.feat_splash_source_xtream),
                        onClick = { mode = "xtream" },
                        emphasized = mode == "xtream",
                        drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                        modifier = Modifier.weight(1f),
                    )
                    TvGoldActionButton(
                        label = stringResource(string.feat_splash_source_stalker),
                        onClick = { mode = "stalker" },
                        emphasized = mode == "stalker",
                        drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                        modifier = Modifier.weight(1f),
                    )
                }
                TvGoldTextField(
                    label = stringResource(string.feat_splash_field_name),
                    value = name,
                    onValueChange = { name = it },
                )
                when (mode) {
                    "m3u" -> {
                        TvGoldTextField(
                            label = stringResource(string.feat_splash_field_m3u_url),
                            value = m3uUrl,
                            onValueChange = { m3uUrl = it },
                            monospace = true,
                        )
                    }

                    "xtream" -> {
                        TvGoldTextField(
                            label = stringResource(string.feat_splash_field_server_url),
                            value = serverUrl,
                            onValueChange = { serverUrl = it },
                            monospace = true,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            TvGoldTextField(
                                label = stringResource(string.feat_splash_field_username),
                                value = username,
                                onValueChange = { username = it },
                                modifier = Modifier.weight(1f),
                            )
                            TvGoldTextField(
                                label = stringResource(string.feat_splash_field_password),
                                value = password,
                                onValueChange = { password = it },
                                isPassword = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    else -> {
                        TvGoldTextField(
                            label = stringResource(string.feat_splash_field_portal_url),
                            value = portalUrl,
                            onValueChange = { portalUrl = it },
                            monospace = true,
                        )
                        TvGoldTextField(
                            label = stringResource(string.feat_splash_field_stalker_mac),
                            value = stalkerMac,
                            onValueChange = { stalkerMac = it },
                            monospace = true,
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TvGoldActionButton(
                        label = stringResource(string.feat_splash_action_cancel),
                        onClick = onDismiss,
                        drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                        modifier = Modifier.weight(1f),
                    )
                    TvGoldActionButton(
                        label = stringResource(string.feat_splash_action_save_and_connect),
                        onClick = {
                            val input = when (mode) {
                                "m3u" -> RoyalManualSourceInput.M3u(name, m3uUrl)
                                "xtream" -> RoyalManualSourceInput.Xtream(name, serverUrl, username, password)
                                else -> RoyalManualSourceInput.Stalker(name, portalUrl, stalkerMac)
                            }
                            onSubmit(input)
                        },
                        emphasized = true,
                        drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
