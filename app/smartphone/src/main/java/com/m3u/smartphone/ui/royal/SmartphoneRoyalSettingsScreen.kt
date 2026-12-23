package com.m3u.smartphone.ui.royal

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.m3u.business.playlist.configuration.royal.RoyalCategoryVisibilityItem
import com.m3u.business.playlist.configuration.royal.RoyalSettingsUiState
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ui.LocalRoyalDeviceUiProfile
import com.m3u.core.foundation.royal.ui.RequestInitialTvFocus
import com.m3u.core.foundation.royal.ui.RoyalFocusZoomLevel
import com.m3u.core.foundation.royal.ui.RoyalFonts
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.core.foundation.royal.ui.RoyalXmlSurface
import com.m3u.core.foundation.royal.ui.openExternalUrlSafely
import com.m3u.core.foundation.royal.ui.royalXmlBackground
import com.m3u.i18n.R.string

private data class MobileSettingTileItem(
    val title: String,
    val value: String,
    @DrawableRes val iconRes: Int,
    val showUpdateBadge: Boolean = false,
    val onClick: () -> Unit,
)

@Composable
fun SmartphoneRoyalSettingsScreen(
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
    val uiProfile = LocalRoyalDeviceUiProfile.current
    val firstTileFocus = remember { FocusRequester() }

    RequestInitialTvFocus(
        focusRequester = firstTileFocus,
        state.showParentPinDialog,
        state.showSubtitleDialog,
        state.showHideCategoriesDialog,
        condition = !state.showParentPinDialog &&
            !state.showSubtitleDialog &&
            !state.showHideCategoriesDialog,
    )

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        onStatusMessageShown()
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
        MobileSettingTileItem(
            title = stringResource(string.feat_royal_home_change_playlist),
            value = state.activePlaylist?.title.orEmpty().ifBlank { "-" },
            iconRes = RoyalFoundationR.drawable.image_playlist,
            onClick = onOpenChangePlaylist,
        ),
        MobileSettingTileItem(
            title = stringResource(string.feat_royal_settings_parent_control),
            value = if (state.settings.parentControlEnabled) enabledText else disabledText,
            iconRes = RoyalFoundationR.drawable.ic_lock,
            onClick = onOpenParentPin,
        ),
        MobileSettingTileItem(
            title = stringResource(string.feat_royal_settings_language),
            value = state.settings.languageCode.uppercase(),
            iconRes = RoyalFoundationR.drawable.image_languange,
            onClick = onCycleLanguage,
        ),
        MobileSettingTileItem(
            title = stringResource(string.feat_royal_settings_hide_categories),
            value = "${state.activePlaylist?.hiddenCategories?.size ?: 0}",
            iconRes = RoyalFoundationR.drawable.image_hiding,
            onClick = onOpenHideCategories,
        ),
        MobileSettingTileItem(
            title = stringResource(string.feat_royal_settings_stream_format),
            value = state.settings.streamFormat.label,
            iconRes = RoyalFoundationR.drawable.ic_devices,
            onClick = onToggleStreamFormat,
        ),
        MobileSettingTileItem(
            title = stringResource(string.feat_royal_settings_external_player),
            value = state.settings.externalPlayer.label,
            iconRes = RoyalFoundationR.drawable.ic_external_player,
            onClick = onToggleExternalPlayer,
        ),
        MobileSettingTileItem(
            title = stringResource(string.feat_royal_settings_auto_refresh),
            value = if (state.settings.autoRefreshPlaylist) enabledText else disabledText,
            iconRes = RoyalFoundationR.drawable.ic_auto,
            onClick = onToggleAutoRefresh,
        ),
        MobileSettingTileItem(
            title = stringResource(string.feat_royal_settings_time_format),
            value = if (state.settings.use24HourTime) "24H" else "12H",
            iconRes = RoyalFoundationR.drawable.ic_clock_black_24dp,
            onClick = onToggleTimeFormat,
        ),
        MobileSettingTileItem(
            title = stringResource(string.feat_royal_settings_subtitle),
            value = "${state.settings.subtitleTextSizeSp}sp",
            iconRes = RoyalFoundationR.drawable.ic_subtitle_color,
            onClick = onOpenSubtitleDialog,
        ),
        MobileSettingTileItem(
            title = stringResource(string.feat_royal_settings_clear_history),
            value = "",
            iconRes = RoyalFoundationR.drawable.ic_delete,
            onClick = onClearWatchHistory,
        ),
        MobileSettingTileItem(
            title = stringResource(string.feat_royal_settings_device_type),
            value = state.settings.deviceFormFactor.name,
            iconRes = RoyalFoundationR.drawable.ic_devices,
            onClick = onCycleDeviceType,
        ),
        MobileSettingTileItem(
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
                    .padding(horizontal = uiProfile.screenPaddingH, vertical = uiProfile.screenPaddingV),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    RoyalXmlSurface(
                        drawableRes = RoyalFoundationR.drawable.circle_bg,
                        onClick = onBack,
                        focusable = uiProfile.dpadFocusEnabled,
                        focusZoomLevel = RoyalFocusZoomLevel.XSMALL,
                        semanticsLabel = stringResource(string.feat_royal_live_back),
                        modifier = Modifier
                            .size(uiProfile.iconButtonSize)
                            .align(Alignment.CenterStart),
                    ) { _, _ ->
                        Image(
                            painter = painterResource(id = RoyalFoundationR.drawable.image_back_icon),
                            contentDescription = stringResource(string.feat_royal_live_back),
                            modifier = Modifier.size(uiProfile.iconSize),
                        )
                    }
                    Text(
                        text = stringResource(string.feat_royal_settings_title),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Light,
                        fontSize = uiProfile.typography.large,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                Spacer(modifier = Modifier.height(uiProfile.sectionSpacing))

                // Responsive grid: 4 columns on TV / large screens, 3 columns on compact phone
                LazyVerticalGrid(
                    columns = GridCells.Fixed(uiProfile.settingsGridColumns),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(uiProfile.itemSpacing),
                    verticalArrangement = Arrangement.spacedBy(uiProfile.itemSpacing),
                    modifier = Modifier.weight(1f),
                ) {
                    itemsIndexed(tiles) { index, item ->
                        RoyalXmlSurface(
                            drawableRes = RoyalFoundationR.drawable.home_item_bg_gold,
                            onClick = item.onClick,
                            focusable = uiProfile.dpadFocusEnabled,
                            focusRequester = if (index == 0) firstTileFocus else null,
                            focusZoomLevel = RoyalFocusZoomLevel.XSMALL,
                            semanticsLabel = item.title,
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (uiProfile.isTv) 72.dp else 60.dp),
                        ) { _, _ ->
                            Box(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(if (uiProfile.isTv) 10.dp else 8.dp),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(
                                            horizontal = if (uiProfile.isTv) 12.dp else 10.dp,
                                            vertical = if (uiProfile.isTv) 10.dp else 8.dp,
                                        ),
                                ) {
                                    Image(
                                        painter = painterResource(id = item.iconRes),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        colorFilter = ColorFilter.tint(RoyalGoldColors.White),
                                        modifier = Modifier.size(if (uiProfile.isTv) 24.dp else 20.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            color = RoyalGoldColors.White,
                                            fontFamily = RoyalFonts.Regular,
                                            fontSize = uiProfile.bodyTextSize,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (item.value.isNotBlank()) {
                                            Text(
                                                text = item.value,
                                                color = RoyalGoldColors.Yellow,
                                                fontFamily = RoyalFonts.Regular,
                                                fontSize = uiProfile.captionTextSize,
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
                                            .padding(top = 4.dp, end = 6.dp)
                                            .size(if (uiProfile.isTv) 14.dp else 12.dp),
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
                    fontSize = uiProfile.bodyTextSize,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                )
            }

            if (state.showParentPinDialog) {
                MobileParentPinDialog(
                    enabled = state.settings.parentControlEnabled,
                    initialPin = state.settings.parentControlPin,
                    onSave = onSaveParentPin,
                    onDismiss = onDismissParentPin,
                )
            }

            if (state.showSubtitleDialog) {
                MobileSubtitleSettingsDialog(
                    initialSize = state.settings.subtitleTextSizeSp,
                    initialTextColor = state.settings.subtitleTextColorHex,
                    initialBgColor = state.settings.subtitleBackgroundColorHex,
                    onSave = onSaveSubtitleStyle,
                    onDismiss = onDismissSubtitleDialog,
                )
            }

            if (state.showHideCategoriesDialog) {
                MobileHideCategoriesDialog(
                    items = state.categories,
                    onToggle = onToggleCategoryHidden,
                    onDismiss = onDismissHideCategories,
                )
            }
        }
    }
}

@Composable
private fun MobileParentPinDialog(
    enabled: Boolean,
    initialPin: String,
    onSave: (Boolean, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    val toggleFocus = remember { FocusRequester() }
    RequestInitialTvFocus(toggleFocus)
    var pendingEnabled by remember(enabled) { mutableStateOf(enabled) }
    var pin by remember(initialPin) { mutableStateOf(initialPin) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black80)
            .clickable(onClick = onDismiss),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .width(if (uiProfile.isTv) 420.dp else 340.dp)
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .clickable(enabled = false) { }
                .padding(16.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_settings_parent_control),
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = uiProfile.headingTextSize,
                fontWeight = FontWeight.Bold,
            )
            SmartphoneXmlButton(
                label = if (pendingEnabled) {
                    stringResource(string.feat_royal_settings_enabled)
                } else {
                    stringResource(string.feat_royal_settings_disabled)
                },
                drawableRes = RoyalFoundationR.drawable.subtitle_setting_bg_gold,
                focusRequester = toggleFocus,
                onClick = { pendingEnabled = !pendingEnabled },
                modifier = Modifier.fillMaxWidth(),
            )
            SmartphoneXmlTextField(
                label = stringResource(string.feat_royal_settings_pin_hint),
                value = pin,
                onValueChange = { pin = it.filter(Char::isDigit).take(4) },
                isPassword = true,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SmartphoneXmlButton(
                    label = stringResource(string.feat_royal_live_ok),
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    emphasized = true,
                    onClick = { onSave(pendingEnabled, pin) },
                    modifier = Modifier.weight(1f),
                )
                SmartphoneXmlButton(
                    label = stringResource(string.feat_royal_live_cancel),
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MobileSubtitleSettingsDialog(
    initialSize: Int,
    initialTextColor: String,
    initialBgColor: String,
    onSave: (Int, String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    val firstFocus = remember { FocusRequester() }
    RequestInitialTvFocus(firstFocus)
    val textColors = stringArrayResource(id = RoyalFoundationR.array.royal_subtitle_colors)
    val bgColors = stringArrayResource(id = RoyalFoundationR.array.royal_subtitle_background_colors)
    var sizeSp by remember(initialSize) { mutableIntStateOf(initialSize) }
    var textColorIdx by remember(initialTextColor) {
        mutableIntStateOf(textColors.indexOfFirst { it.equals(initialTextColor, ignoreCase = true) }.coerceAtLeast(0))
    }
    var bgColorIdx by remember(initialBgColor) {
        mutableIntStateOf(bgColors.indexOfFirst { it.equals(initialBgColor, ignoreCase = true) }.coerceAtLeast(0))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black80)
            .clickable(onClick = onDismiss),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .width(if (uiProfile.isTv) 440.dp else 360.dp)
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .clickable(enabled = false) { }
                .padding(16.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_settings_subtitle),
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = uiProfile.headingTextSize,
                fontWeight = FontWeight.Bold,
            )
            SmartphoneXmlButton(
                label = "${stringResource(string.feat_royal_settings_subtitle_size)}: ${sizeSp}sp",
                drawableRes = RoyalFoundationR.drawable.subtitle_setting_bg_gold,
                focusRequester = firstFocus,
                onClick = { sizeSp = if (sizeSp >= 30) 14 else sizeSp + 2 },
                modifier = Modifier.fillMaxWidth(),
            )
            SmartphoneXmlButton(
                label = "${stringResource(string.feat_royal_settings_subtitle_color)}: ${textColors[textColorIdx]}",
                drawableRes = RoyalFoundationR.drawable.subtitle_setting_bg_gold,
                onClick = { textColorIdx = (textColorIdx + 1) % textColors.size },
                modifier = Modifier.fillMaxWidth(),
            )
            SmartphoneXmlButton(
                label = "${stringResource(string.feat_royal_settings_subtitle_bg)}: ${bgColors[bgColorIdx]}",
                drawableRes = RoyalFoundationR.drawable.subtitle_setting_bg_gold,
                onClick = { bgColorIdx = (bgColorIdx + 1) % bgColors.size },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SmartphoneXmlButton(
                    label = stringResource(string.feat_royal_live_ok),
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    emphasized = true,
                    onClick = { onSave(sizeSp, textColors[textColorIdx], bgColors[bgColorIdx]) },
                    modifier = Modifier.weight(1f),
                )
                SmartphoneXmlButton(
                    label = stringResource(string.feat_royal_live_cancel),
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MobileHideCategoriesDialog(
    items: List<RoyalCategoryVisibilityItem>,
    onToggle: (RoyalCategoryVisibilityItem) -> Unit,
    onDismiss: () -> Unit,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    val firstItemFocus = remember { FocusRequester() }
    val okFocus = remember { FocusRequester() }
    RequestInitialTvFocus(
        focusRequester = if (items.isNotEmpty()) firstItemFocus else okFocus,
        items.isNotEmpty(),
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black80)
            .clickable(onClick = onDismiss),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .width(if (uiProfile.isTv) 480.dp else 380.dp)
                .height(if (uiProfile.isTv) 380.dp else 300.dp)
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .clickable(enabled = false) { }
                .padding(14.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_settings_hide_categories),
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = uiProfile.headingTextSize,
                fontWeight = FontWeight.Bold,
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f),
            ) {
                itemsIndexed(items) { index, item ->
                    var focused by remember { mutableStateOf(false) }
                    RoyalXmlSurface(
                        drawableRes = if (focused) {
                            RoyalFoundationR.drawable.live_focus_selector
                        } else {
                            RoyalFoundationR.drawable.channel_fill_bg_gold
                        },
                        onClick = { onToggle(item) },
                        focusable = uiProfile.dpadFocusEnabled,
                        focusRequester = if (index == 0) firstItemFocus else null,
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
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = item.categoryName,
                                color = RoyalGoldColors.White,
                                fontFamily = RoyalFonts.Regular,
                                fontSize = uiProfile.bodyTextSize,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = if (item.hidden) "HIDDEN" else "VISIBLE",
                                color = if (item.hidden) RoyalGoldColors.Yellow else RoyalGoldColors.Gray,
                                fontFamily = RoyalFonts.Regular,
                                fontSize = uiProfile.captionTextSize,
                            )
                        }
                    }
                }
            }
            SmartphoneXmlButton(
                label = stringResource(string.feat_royal_live_ok),
                drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                emphasized = true,
                focusRequester = okFocus,
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
