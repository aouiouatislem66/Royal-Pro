package com.m3u.tv.royal

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.m3u.business.playlist.configuration.royal.RoyalCategoryVisibilityItem
import com.m3u.business.playlist.configuration.royal.RoyalSettingsUiState
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ui.RoyalFonts
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.core.foundation.royal.ui.RoyalXmlSurface
import com.m3u.core.foundation.royal.ui.openExternalUrlSafely
import com.m3u.core.foundation.royal.ui.royalXmlBackground
import com.m3u.i18n.R.string

private data class TvSettingTileItem(
    val title: String,
    val value: String,
    @DrawableRes val iconRes: Int,
    val showUpdateBadge: Boolean = false,
    val onClick: () -> Unit,
)

@Composable
fun TvRoyalSettingsScreen(
    state: RoyalSettingsUiState,
    onBack: () -> Unit,
    onOpenChangePlaylist: () -> Unit,
    onOpenParentPin: () -> Unit,
    onDismissParentPin: () -> Unit,
    onSaveParentPin: (Boolean, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onToggleStreamFormat: () -> Unit,
    onToggleExternalPlayer: () -> Unit,
    onToggleAutoRefresh: () -> Unit,
    onToggleTimeFormat: () -> Unit,
    onOpenSubtitleDialog: () -> Unit,
    onDismissSubtitleDialog: () -> Unit,
    onSaveSubtitleStyle: (Int, String, String) -> Unit,
    onOpenHideCategories: () -> Unit,
    onDismissHideCategories: () -> Unit,
    onToggleCategoryHidden: (RoyalCategoryVisibilityItem) -> Unit,
    onClearWatchHistory: () -> Unit,
    onCycleDeviceType: () -> Unit,
    onStatusMessageShown: () -> Unit,
) {
    val context = LocalContext.current
    val firstFocus = remember { FocusRequester() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        onStatusMessageShown()
    }

    LaunchedEffect(
        state.showParentPinDialog,
        state.showSubtitleDialog,
        state.showHideCategoriesDialog,
    ) {
        if (!state.showParentPinDialog && !state.showSubtitleDialog && !state.showHideCategoriesDialog) {
            withFrameNanos { }
            runCatching { firstFocus.requestFocus() }
        }
    }

    BackHandler(enabled = true) {
        when {
            state.showParentPinDialog -> onDismissParentPin()
            state.showSubtitleDialog -> onDismissSubtitleDialog()
            state.showHideCategoriesDialog -> onDismissHideCategories()
            else -> onBack()
        }
    }

    val enabledText = stringResource(string.feat_royal_settings_enabled)
    val disabledText = stringResource(string.feat_royal_settings_disabled)

    val tiles = listOf(
        TvSettingTileItem(
            title = stringResource(string.feat_royal_home_change_playlist),
            value = state.activePlaylist?.title.orEmpty().ifBlank { "-" },
            iconRes = RoyalFoundationR.drawable.image_playlist,
            onClick = onOpenChangePlaylist,
        ),
        TvSettingTileItem(
            title = stringResource(string.feat_royal_settings_parent_control),
            value = if (state.settings.parentControlEnabled) enabledText else disabledText,
            iconRes = RoyalFoundationR.drawable.ic_lock,
            onClick = onOpenParentPin,
        ),
        TvSettingTileItem(
            title = stringResource(string.feat_royal_settings_language),
            value = state.settings.languageCode.uppercase(),
            iconRes = RoyalFoundationR.drawable.image_languange,
            onClick = onCycleLanguage,
        ),
        TvSettingTileItem(
            title = stringResource(string.feat_royal_settings_hide_categories),
            value = "${state.activePlaylist?.hiddenCategories?.size ?: 0}",
            iconRes = RoyalFoundationR.drawable.image_hiding,
            onClick = onOpenHideCategories,
        ),
        TvSettingTileItem(
            title = stringResource(string.feat_royal_settings_stream_format),
            value = state.settings.streamFormat.label,
            iconRes = RoyalFoundationR.drawable.ic_devices,
            onClick = onToggleStreamFormat,
        ),
        TvSettingTileItem(
            title = stringResource(string.feat_royal_settings_external_player),
            value = state.settings.externalPlayer.label,
            iconRes = RoyalFoundationR.drawable.ic_external_player,
            onClick = onToggleExternalPlayer,
        ),
        TvSettingTileItem(
            title = stringResource(string.feat_royal_settings_auto_refresh),
            value = if (state.settings.autoRefreshPlaylist) enabledText else disabledText,
            iconRes = RoyalFoundationR.drawable.ic_auto,
            onClick = onToggleAutoRefresh,
        ),
        TvSettingTileItem(
            title = stringResource(string.feat_royal_settings_time_format),
            value = if (state.settings.use24HourTime) "24H" else "12H",
            iconRes = RoyalFoundationR.drawable.ic_clock_black_24dp,
            onClick = onToggleTimeFormat,
        ),
        TvSettingTileItem(
            title = stringResource(string.feat_royal_settings_subtitle),
            value = "${state.settings.subtitleTextSizeSp}sp",
            iconRes = RoyalFoundationR.drawable.ic_subtitle_color,
            onClick = onOpenSubtitleDialog,
        ),
        TvSettingTileItem(
            title = stringResource(string.feat_royal_settings_clear_history),
            value = "",
            iconRes = RoyalFoundationR.drawable.ic_delete,
            onClick = onClearWatchHistory,
        ),
        TvSettingTileItem(
            title = stringResource(string.feat_royal_settings_device_type),
            value = state.settings.deviceFormFactor.name,
            iconRes = RoyalFoundationR.drawable.ic_devices,
            onClick = onCycleDeviceType,
        ),
        TvSettingTileItem(
            title = stringResource(string.feat_royal_settings_update),
            value = "v${state.appVersion}",
            iconRes = RoyalFoundationR.drawable.ic_update_available,
            showUpdateBadge = state.apkUpdateLink.isNotBlank(),
            onClick = {
                val url = state.apkUpdateLink
                if (url.isNotBlank()) {
                    openExternalUrlSafely(context, url)
                } else {
                    Toast.makeText(context, "v${state.appVersion}", Toast.LENGTH_SHORT).show()
                }
            },
        ),
    )

    RoyalSplashBackdrop(
        useHomeBackground = true,
        scrimColor = RoyalGoldColors.Black80,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    RoyalXmlSurface(
                        drawableRes = RoyalFoundationR.drawable.circle_bg,
                        onClick = onBack,
                        semanticsLabel = stringResource(string.feat_royal_live_back),
                        modifier = Modifier
                            .size(40.dp)
                            .align(Alignment.CenterStart),
                    ) { _, _ ->
                        Image(
                            painter = painterResource(id = RoyalFoundationR.drawable.image_back_icon),
                            contentDescription = stringResource(string.feat_royal_live_back),
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    Text(
                        text = stringResource(string.feat_royal_settings_title),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Light,
                        fontSize = 24.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Matches SettingActivity.smali: GridLayoutManager(this, 4) with item_setting.xml (home_item_bg_gold)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    itemsIndexed(tiles) { index, item ->
                        RoyalXmlSurface(
                            drawableRes = RoyalFoundationR.drawable.home_item_bg_gold,
                            onClick = item.onClick,
                            focusRequester = if (index == 0) firstFocus else null,
                            semanticsLabel = item.title,
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp),
                        ) { _, _ ->
                            Box(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                ) {
                                    Image(
                                        painter = painterResource(id = item.iconRes),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        colorFilter = ColorFilter.tint(RoyalGoldColors.White),
                                        modifier = Modifier.size(24.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            color = RoyalGoldColors.White,
                                            fontFamily = RoyalFonts.Regular,
                                            fontSize = 13.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (item.value.isNotBlank()) {
                                            Text(
                                                text = item.value,
                                                color = RoyalGoldColors.Yellow,
                                                fontFamily = RoyalFonts.Regular,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                                if (item.showUpdateBadge) {
                                    Image(
                                        painter = painterResource(id = RoyalFoundationR.drawable.ic_update_available),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 6.dp, end = 8.dp)
                                            .size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "${stringResource(string.feat_splash_mac_label)}: ${state.macAddress}   •   ${stringResource(string.feat_splash_device_key_label)}: ${state.deviceKey}",
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Numbers,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                )
            }

            if (state.showParentPinDialog) {
                TvParentControlDialog(
                    enabled = state.settings.parentControlEnabled,
                    initialPin = state.settings.parentControlPin,
                    onSave = onSaveParentPin,
                    onDismiss = onDismissParentPin,
                )
            }

            if (state.showSubtitleDialog) {
                TvSubtitleSettingsDialog(
                    initialSize = state.settings.subtitleTextSizeSp,
                    initialTextColor = state.settings.subtitleTextColorHex,
                    initialBgColor = state.settings.subtitleBackgroundColorHex,
                    onSave = onSaveSubtitleStyle,
                    onDismiss = onDismissSubtitleDialog,
                )
            }

            if (state.showHideCategoriesDialog) {
                TvHideCategoriesDialog(
                    items = state.categories,
                    onToggle = onToggleCategoryHidden,
                    onDismiss = onDismissHideCategories,
                )
            }
        }
    }
}

@Composable
private fun TvParentControlDialog(
    enabled: Boolean,
    initialPin: String,
    onSave: (Boolean, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var pendingEnabled by remember(enabled) { mutableStateOf(enabled) }
    var pin by remember(initialPin) { mutableStateOf(initialPin) }
    val saveFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { saveFocus.requestFocus() }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black80),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .width(440.dp)
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .padding(20.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_settings_parent_control),
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            TvGoldActionButton(
                label = if (pendingEnabled) {
                    stringResource(string.feat_royal_settings_enabled)
                } else {
                    stringResource(string.feat_royal_settings_disabled)
                },
                onClick = { pendingEnabled = !pendingEnabled },
                drawableRes = RoyalFoundationR.drawable.subtitle_setting_bg_gold,
            )
            TvGoldTextField(
                label = stringResource(string.feat_royal_settings_pin_hint),
                value = pin,
                onValueChange = { pin = it.filter(Char::isDigit).take(4) },
                isPassword = true,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_live_ok),
                    onClick = { onSave(pendingEnabled, pin) },
                    emphasized = true,
                    focusRequester = saveFocus,
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_live_cancel),
                    onClick = onDismiss,
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TvSubtitleSettingsDialog(
    initialSize: Int,
    initialTextColor: String,
    initialBgColor: String,
    onSave: (Int, String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val textColors = stringArrayResource(id = RoyalFoundationR.array.royal_subtitle_colors)
    val bgColors = stringArrayResource(id = RoyalFoundationR.array.royal_subtitle_background_colors)
    var sizeSp by remember(initialSize) { mutableIntStateOf(initialSize) }
    var textColorIdx by remember(initialTextColor) {
        mutableIntStateOf(textColors.indexOfFirst { it.equals(initialTextColor, ignoreCase = true) }.coerceAtLeast(0))
    }
    var bgColorIdx by remember(initialBgColor) {
        mutableIntStateOf(bgColors.indexOfFirst { it.equals(initialBgColor, ignoreCase = true) }.coerceAtLeast(0))
    }
    val okFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { okFocus.requestFocus() }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black80),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .width(460.dp)
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .padding(20.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_settings_subtitle),
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            TvGoldActionButton(
                label = "${stringResource(string.feat_royal_settings_subtitle_size)}: ${sizeSp}sp",
                onClick = { sizeSp = if (sizeSp >= 30) 14 else sizeSp + 2 },
                drawableRes = RoyalFoundationR.drawable.subtitle_setting_bg_gold,
            )
            TvGoldActionButton(
                label = "${stringResource(string.feat_royal_settings_subtitle_color)}: ${textColors[textColorIdx]}",
                onClick = { textColorIdx = (textColorIdx + 1) % textColors.size },
                drawableRes = RoyalFoundationR.drawable.subtitle_setting_bg_gold,
            )
            TvGoldActionButton(
                label = "${stringResource(string.feat_royal_settings_subtitle_bg)}: ${bgColors[bgColorIdx]}",
                onClick = { bgColorIdx = (bgColorIdx + 1) % bgColors.size },
                drawableRes = RoyalFoundationR.drawable.subtitle_setting_bg_gold,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_live_ok),
                    onClick = { onSave(sizeSp, textColors[textColorIdx], bgColors[bgColorIdx]) },
                    emphasized = true,
                    focusRequester = okFocus,
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_live_cancel),
                    onClick = onDismiss,
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TvHideCategoriesDialog(
    items: List<RoyalCategoryVisibilityItem>,
    onToggle: (RoyalCategoryVisibilityItem) -> Unit,
    onDismiss: () -> Unit,
) {
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { closeFocus.requestFocus() }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black80),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .width(480.dp)
                .height(420.dp)
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .padding(18.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_settings_hide_categories),
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                itemsIndexed(items) { _, item ->
                    var focused by remember { mutableStateOf(false) }
                    RoyalXmlSurface(
                        drawableRes = if (focused) {
                            RoyalFoundationR.drawable.live_focus_selector
                        } else {
                            RoyalFoundationR.drawable.channel_fill_bg_gold
                        },
                        onClick = { onToggle(item) },
                        semanticsLabel = item.categoryName,
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { focused = it.isFocused },
                    ) { _, _ ->
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = item.categoryName,
                                color = RoyalGoldColors.White,
                                fontFamily = RoyalFonts.Regular,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = if (item.hidden) "HIDDEN" else "VISIBLE",
                                color = if (item.hidden) RoyalGoldColors.Yellow else RoyalGoldColors.Gray,
                                fontFamily = RoyalFonts.Regular,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }
            TvGoldActionButton(
                label = stringResource(string.feat_royal_live_ok),
                onClick = onDismiss,
                emphasized = true,
                focusRequester = closeFocus,
                drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
            )
        }
    }
}
