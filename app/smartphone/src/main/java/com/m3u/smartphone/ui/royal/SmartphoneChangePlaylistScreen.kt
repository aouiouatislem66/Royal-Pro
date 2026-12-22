package com.m3u.smartphone.ui.royal

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.m3u.business.playlist.configuration.royal.RoyalChangePlaylistUiState
import com.m3u.business.playlist.configuration.royal.RoyalManualSourceInput
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ROYAL_WEBSITE_URL
import com.m3u.core.foundation.royal.RoyalPlaylistTarget
import com.m3u.core.foundation.royal.RoyalUrlClassifier
import com.m3u.core.foundation.royal.StalkerPortalSessionState
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalFonts
import com.m3u.core.foundation.royal.ui.RoyalGifLoader
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.core.foundation.royal.ui.RoyalXmlSurface
import com.m3u.core.foundation.royal.ui.royalXmlBackground
import com.m3u.data.database.model.Playlist
import com.m3u.i18n.R.string
import com.m3u.smartphone.BuildConfig

@Composable
fun SmartphoneChangePlaylistScreen(
    state: RoyalChangePlaylistUiState,
    onReload: () -> Unit,
    onActivateRemote: (Int) -> Unit,
    onOpenLocal: (Playlist) -> Unit,
    onAddManualSource: (RoyalManualSourceInput) -> Unit,
    onOpenHome: () -> Unit,
    onOpenWebsite: (String) -> Unit,
    onOpenTelegram: (String) -> Unit,
    onExitApp: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddDialog by remember { mutableStateOf(false) }

    RoyalSplashBackdrop(
        useHomeBackground = false,
        scrimColor = RoyalGoldColors.Black50,
        modifier = modifier,
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Left 70% pane matching activity_change_playlist_mobile.xml (3-column grid)
            Box(
                modifier = Modifier
                    .weight(0.70f)
                    .fillMaxHeight()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        RoyalCrownLogo(modifier = Modifier.size(width = 52.dp, height = 32.dp))
                        Box(
                            modifier = Modifier
                                .width(1.5.dp)
                                .height(20.dp)
                                .background(RoyalGoldColors.White),
                        )
                        Text(
                            text = stringResource(string.feat_splash_change_playlist_title),
                            color = RoyalGoldColors.White,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (state.localPlaylists.isNotEmpty()) {
                            SmartphoneXmlButton(
                                label = stringResource(string.feat_splash_action_open_home),
                                drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                                onClick = onOpenHome,
                            )
                        }
                    }

                    state.errorMessage?.let { rawError ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .royalXmlBackground(RoyalFoundationR.drawable.bg_ban_box)
                                .clickable(onClick = onDismissError)
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = if (rawError == "invalid_input") {
                                    stringResource(string.feat_splash_error_invalid_input)
                                } else {
                                    rawError
                                },
                                color = RoyalGoldColors.White,
                                fontFamily = RoyalFonts.Regular,
                                fontSize = 11.sp,
                            )
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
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
                                focusable = false,
                                semanticsLabel = entry.name.ifBlank { typeLabel },
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp),
                            ) { _, _ ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp),
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxSize(),
                                    ) {
                                        Image(
                                            painter = painterResource(id = RoyalFoundationR.drawable.change_m3u_icon_gold),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(26.dp),
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = entry.name.ifBlank { typeLabel },
                                            color = RoyalGoldColors.White,
                                            fontFamily = RoyalFonts.Regular,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = typeLabel,
                                            color = RoyalGoldColors.Gray,
                                            fontFamily = RoyalFonts.Regular,
                                            fontSize = 9.sp,
                                            maxLines = 1,
                                        )
                                    }
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .royalXmlBackground(RoyalFoundationR.drawable.blue_round)
                                                .padding(horizontal = 6.dp, vertical = 2.dp),
                                        ) {
                                            Text(
                                                text = stringResource(string.feat_splash_badge_active),
                                                color = RoyalGoldColors.White,
                                                fontFamily = RoyalFonts.Regular,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Matches portal_item_add tile in activity_change_playlist_mobile.xml
                        item {
                            RoyalXmlSurface(
                                drawableRes = RoyalFoundationR.drawable.playlist_item_bg_white_gold,
                                onClick = { showAddDialog = true },
                                enabled = !state.isBusy,
                                focusable = false,
                                semanticsLabel = stringResource(string.feat_splash_action_add_source),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp),
                            ) { _, _ ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .royalXmlBackground(RoyalFoundationR.drawable.circle_blue),
                                    ) {
                                        Image(
                                            painter = painterResource(id = RoyalFoundationR.drawable.icons_plus),
                                            contentDescription = stringResource(string.feat_splash_action_add_source),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(string.feat_splash_action_add_source),
                                        color = RoyalGoldColors.White,
                                        fontFamily = RoyalFonts.Regular,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        val stalkerState = state.stalkerState
                        if (stalkerState is StalkerPortalSessionState.Configured) {
                            val stalkerConfig = stalkerState.config
                            item(span = { GridItemSpan(3) }) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .royalXmlBackground(RoyalFoundationR.drawable.portal_item_bg_gold_orig)
                                        .padding(10.dp),
                                ) {
                                    Text(
                                        text = "${stringResource(string.feat_splash_source_stalker)} · ${stalkerConfig.portalName}",
                                        color = RoyalGoldColors.Yellow,
                                        fontFamily = RoyalFonts.Regular,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = stringResource(string.feat_splash_stalker_portal_url_value, stalkerConfig.portalUrl),
                                        color = RoyalGoldColors.Gray,
                                        fontFamily = RoyalFonts.Numbers,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        if (state.localPlaylists.isNotEmpty()) {
                            item(span = { GridItemSpan(3) }) {
                                Text(
                                    text = stringResource(string.feat_splash_section_local_playlists),
                                    color = RoyalGoldColors.Yellow,
                                    fontFamily = RoyalFonts.Regular,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            items(state.localPlaylists, key = { it.url }) { playlist ->
                                RoyalXmlSurface(
                                    drawableRes = RoyalFoundationR.drawable.playlist_item_bg_white_gold,
                                    onClick = { onOpenLocal(playlist) },
                                    focusable = false,
                                    semanticsLabel = playlist.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(82.dp),
                                ) { _, _ ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(8.dp),
                                    ) {
                                        Image(
                                            painter = painterResource(id = RoyalFoundationR.drawable.tv_icon_gold),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(22.dp),
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = playlist.title,
                                            color = RoyalGoldColors.White,
                                            fontFamily = RoyalFonts.Regular,
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = playlist.source.value.uppercase(),
                                            color = RoyalGoldColors.Yellow,
                                            fontFamily = RoyalFonts.Regular,
                                            fontSize = 9.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Reload button + isolated server notice (not covering playlist grid)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        RoyalXmlSurface(
                            drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                            onClick = onReload,
                            enabled = !state.isBusy,
                            focusable = false,
                            semanticsLabel = stringResource(string.feat_splash_action_reload),
                        ) { _, _ ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            ) {
                                Image(
                                    painter = painterResource(id = RoyalFoundationR.drawable.reload_icon_gold),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = stringResource(string.feat_splash_action_reload),
                                    color = RoyalGoldColors.White,
                                    fontFamily = RoyalFonts.Regular,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        if (state.noticeTitle.isNotBlank()) {
                            Text(
                                text = state.noticeTitle,
                                color = RoyalGoldColors.White,
                                fontFamily = RoyalFonts.Regular,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (state.noticeBody.isNotBlank()) {
                            Text(
                                text = state.noticeBody,
                                color = RoyalGoldColors.Gray,
                                fontFamily = RoyalFonts.Regular,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (state.isBusy) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.align(Alignment.Center),
                    ) {
                        RoyalGifLoader(modifier = Modifier.size(44.dp))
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
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .fillMaxHeight()
                    .background(RoyalGoldColors.White),
            )

            // Right 30% pane matching activity_change_playlist_mobile.xml
            Box(
                modifier = Modifier
                    .weight(0.30f)
                    .fillMaxHeight()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                ) {
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.image_qrcode),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(68.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    SmartphoneXmlButton(
                        label = stringResource(string.feat_splash_action_open_website),
                        drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                        onClick = { onOpenWebsite(ROYAL_WEBSITE_URL) },
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = ROYAL_WEBSITE_URL,
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = stringResource(string.feat_splash_change_playlist_subtitle, ROYAL_WEBSITE_URL),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 9.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(string.feat_splash_mac_label),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 10.sp,
                    )
                    Text(
                        text = state.macAddress,
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = stringResource(string.feat_splash_device_key_label),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 10.sp,
                    )
                    Text(
                        text = state.deviceKey,
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Numbers,
                    fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.BottomEnd),
                )
            }
        }
    }

    if (showAddDialog) {
        AddRoyalSourceDialog(
            defaultMac = state.macAddress,
            onDismiss = { showAddDialog = false },
            onSubmit = { input ->
                showAddDialog = false
                onAddManualSource(input)
            },
        )
    }

    state.bannedDialog?.let { banDialog ->
        SmartphoneBanDialog(
            dialog = banDialog,
            onContact = { onOpenTelegram(banDialog.supportUrl) },
            onExit = onExitApp,
        )
    }
}

@Composable
private fun AddRoyalSourceDialog(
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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(0.9f)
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
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "m3u" to stringResource(string.feat_splash_source_m3u),
                        "xtream" to stringResource(string.feat_splash_source_xtream),
                        "stalker" to stringResource(string.feat_splash_source_stalker),
                    ).forEach { (key, label) ->
                        SmartphoneXmlButton(
                            label = label,
                            drawableRes = if (mode == key) {
                                RoyalFoundationR.drawable.btn_fav_bg_gold
                            } else {
                                RoyalFoundationR.drawable.btn_reload_bg
                            },
                            emphasized = mode == key,
                            onClick = { mode = key },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                SmartphoneXmlTextField(
                    label = stringResource(string.feat_splash_field_name),
                    value = name,
                    onValueChange = { name = it },
                )

                when (mode) {
                    "m3u" -> {
                        SmartphoneXmlTextField(
                            label = stringResource(string.feat_splash_field_m3u_url),
                            value = m3uUrl,
                            onValueChange = { m3uUrl = it },
                        )
                    }

                    "xtream" -> {
                        SmartphoneXmlTextField(
                            label = stringResource(string.feat_splash_field_server_url),
                            value = serverUrl,
                            onValueChange = { serverUrl = it },
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            SmartphoneXmlTextField(
                                label = stringResource(string.feat_splash_field_username),
                                value = username,
                                onValueChange = { username = it },
                                modifier = Modifier.weight(1f),
                            )
                            SmartphoneXmlTextField(
                                label = stringResource(string.feat_splash_field_password),
                                value = password,
                                onValueChange = { password = it },
                                isPassword = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    else -> {
                        SmartphoneXmlTextField(
                            label = stringResource(string.feat_splash_field_portal_url),
                            value = portalUrl,
                            onValueChange = { portalUrl = it },
                        )
                        SmartphoneXmlTextField(
                            label = stringResource(string.feat_splash_field_stalker_mac),
                            value = stalkerMac,
                            onValueChange = { stalkerMac = it },
                            monospace = true,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SmartphoneXmlButton(
                        label = stringResource(string.feat_splash_action_cancel),
                        drawableRes = RoyalFoundationR.drawable.btn_reload_bg,
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    SmartphoneXmlButton(
                        label = stringResource(string.feat_splash_action_save_and_connect),
                        drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                        emphasized = true,
                        onClick = {
                            val input = when (mode) {
                                "m3u" -> RoyalManualSourceInput.M3u(name, m3uUrl)
                                "xtream" -> RoyalManualSourceInput.Xtream(name, serverUrl, username, password)
                                else -> RoyalManualSourceInput.Stalker(name, portalUrl, stalkerMac)
                            }
                            onSubmit(input)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
internal fun SmartphoneXmlTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    monospace: Boolean = false,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = RoyalGoldColors.Gray,
            fontFamily = RoyalFonts.Light,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 3.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .royalXmlBackground(RoyalFoundationR.drawable.item_edit_bg)
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                cursorBrush = SolidColor(RoyalGoldColors.Yellow),
                visualTransformation = if (isPassword) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
                textStyle = TextStyle(
                    color = RoyalGoldColors.Gray,
                    fontFamily = if (monospace) FontFamily.Monospace else RoyalFonts.Regular,
                    fontSize = 13.sp,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
