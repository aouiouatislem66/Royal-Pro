package com.m3u.tv.royal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import androidx.tv.material3.Text
import com.m3u.business.channel.royal.RoyalLiveCategory
import com.m3u.business.channel.royal.RoyalLiveSortOption
import com.m3u.business.channel.royal.RoyalLiveUiState
import com.m3u.business.channel.royal.RoyalLiveViewMode
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalFonts
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.core.foundation.royal.ui.RoyalXmlSurface
import com.m3u.core.foundation.royal.ui.royalXmlBackground
import com.m3u.data.database.model.Channel
import com.m3u.i18n.R.string
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TvRoyalLiveScreen(
    state: RoyalLiveUiState,
    player: Player?,
    isPlaying: Boolean,
    onNavigateHome: () -> Unit,
    onNavigateMovies: () -> Unit,
    onNavigateSeries: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectChannel: (Channel) -> Unit,
    onEnterFullscreen: () -> Unit,
    onExitFullscreen: () -> Unit,
    onToggleChannelsOnly: () -> Unit,
    onPlayNext: () -> Unit,
    onPlayPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekBy: (Long) -> Unit,
    onToggleFavorite: (Channel?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenSortDialog: () -> Unit,
    onDismissSortDialog: () -> Unit,
    onApplySort: (RoyalLiveSortOption) -> Unit,
    onReleasePlayer: () -> Unit,
    onOpenSearch: () -> Unit = {},
    onOpenCatchUp: (Channel?) -> Unit = {},
) {
    DisposableEffect(Unit) {
        onDispose { onReleasePlayer() }
    }

    BackHandler(enabled = true) {
        when {
            state.showSortDialog -> onDismissSortDialog()
            state.mode == RoyalLiveViewMode.FULLSCREEN_PLAYER -> onExitFullscreen()
            state.mode == RoyalLiveViewMode.CHANNELS_ONLY -> onToggleChannelsOnly()
            else -> onNavigateHome()
        }
    }

    if (state.mode == RoyalLiveViewMode.FULLSCREEN_PLAYER) {
        TvRoyalFullscreenLivePlayer(
            channel = state.selectedChannel,
            programmeTitle = state.currentProgramme?.title.orEmpty(),
            player = player,
            isPlaying = isPlaying,
            onPlayPause = onTogglePlayPause,
            onNext = onPlayNext,
            onPrevious = onPlayPrevious,
            onRewind = { onSeekBy(-10_000L) },
            onFastForward = { onSeekBy(10_000L) },
            onToggleFavorite = { onToggleFavorite(state.selectedChannel) },
            onExitFullscreen = onExitFullscreen,
        )
        return
    }

    val firstCategoryFocus = remember { FocusRequester() }
    LaunchedEffect(state.categories.isNotEmpty(), state.mode) {
        if (state.categories.isNotEmpty() && !state.showSortDialog) {
            withFrameNanos { }
            runCatching { firstCategoryFocus.requestFocus() }
        }
    }

    val isChannelsOnly = state.mode == RoyalLiveViewMode.CHANNELS_ONLY

    RoyalSplashBackdrop(
        useHomeBackground = true,
        scrimColor = RoyalGoldColors.Black50,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top navigation bar matching activity_live.xml / activity_live_channel.xml
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .padding(horizontal = 16.dp),
                ) {
                    TvLiveTopTab(
                        label = stringResource(string.feat_royal_live_home),
                        selected = false,
                        onClick = onNavigateHome,
                    )
                    VerticalGoldDivider()
                    TvLiveTopTab(
                        label = stringResource(string.feat_royal_home_live),
                        selected = true,
                        onClick = {
                            if (isChannelsOnly) onToggleChannelsOnly()
                        },
                    )
                    VerticalGoldDivider()
                    TvLiveTopTab(
                        label = stringResource(string.feat_royal_home_movies),
                        selected = false,
                        onClick = onNavigateMovies,
                    )
                    VerticalGoldDivider()
                    TvLiveTopTab(
                        label = stringResource(string.feat_royal_home_series),
                        selected = false,
                        onClick = onNavigateSeries,
                    )
                    VerticalGoldDivider()

                    var searchFocused by remember { mutableStateOf(false) }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .width(210.dp)
                            .height(34.dp)
                            .royalXmlBackground(
                                drawableRes = RoyalFoundationR.drawable.home_search_bg_gold,
                                focused = searchFocused,
                            )
                            .padding(horizontal = 10.dp),
                    ) {
                        Image(
                            painter = painterResource(id = RoyalFoundationR.drawable.ic_search),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        BasicTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = TextStyle(
                                color = RoyalGoldColors.White,
                                fontSize = 13.sp,
                                fontFamily = RoyalFonts.Regular,
                            ),
                            cursorBrush = SolidColor(RoyalGoldColors.Yellow),
                            decorationBox = { inner ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (state.searchQuery.isEmpty()) {
                                        Text(
                                            text = stringResource(string.feat_royal_live_search_hint),
                                            color = RoyalGoldColors.Gray,
                                            fontSize = 13.sp,
                                            fontFamily = RoyalFonts.Regular,
                                        )
                                    }
                                    inner()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { searchFocused = it.isFocused },
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    RoyalCrownLogo(
                        useAlternateLogo = !isChannelsOnly,
                        modifier = Modifier
                            .width(116.dp)
                            .height(40.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.5.dp)
                        .background(RoyalGoldColors.ButtonColors),
                )

                // Main split content: 23% Categories | 27% Channels | 50% Preview+EPG (or 45% | 55% in channels-only)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) {
                    if (!isChannelsOnly) {
                        LazyColumn(
                            contentPadding = PaddingValues(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .weight(0.23f)
                                .fillMaxHeight(),
                        ) {
                            itemsIndexed(
                                items = state.categories,
                                key = { _, item -> item.id },
                            ) { index, category ->
                                TvLiveCategoryRow(
                                    category = category,
                                    selected = category.id == state.selectedCategoryId,
                                    focusRequester = if (index == 0) firstCategoryFocus else null,
                                    onClick = { onSelectCategory(category.id) },
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .width(1.5.dp)
                                .fillMaxHeight()
                                .background(RoyalGoldColors.ButtonColors),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(if (isChannelsOnly) 0.45f else 0.27f)
                            .fillMaxHeight(),
                    ) {
                        if (state.channels.isEmpty()) {
                            Text(
                                text = stringResource(string.feat_royal_live_empty),
                                color = RoyalGoldColors.Gray,
                                fontFamily = RoyalFonts.Regular,
                                fontSize = 15.sp,
                                modifier = Modifier.align(Alignment.Center),
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                itemsIndexed(
                                    items = state.channels,
                                    key = { _, channel -> channel.id },
                                ) { index, channel ->
                                    TvLiveChannelRow(
                                        index = index + 1,
                                        channel = channel,
                                        selected = channel.id == state.selectedChannel?.id,
                                        focusRequester = if (isChannelsOnly && index == 0) firstCategoryFocus else null,
                                        onClick = { onSelectChannel(channel) },
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(1.5.dp)
                            .fillMaxHeight()
                            .background(RoyalGoldColors.ButtonColors),
                    )

                    Column(
                        modifier = Modifier
                            .weight(if (isChannelsOnly) 0.55f else 0.50f)
                            .fillMaxHeight(),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.6f)
                                .background(RoyalGoldColors.Black)
                                .clickable { onEnterFullscreen() },
                        ) {
                            if (player != null && state.selectedChannel != null) {
                                PlayerSurface(
                                    player = player,
                                    surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = RoyalFoundationR.drawable.def_image),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }

                            state.selectedChannel?.let { channel ->
                                val number = state.channels.indexOfFirst { it.id == channel.id } + 1
                                if (number > 0) {
                                    Text(
                                        text = "#$number",
                                        color = RoyalGoldColors.Yellow,
                                        fontFamily = RoyalFonts.Numbers,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(12.dp),
                                    )
                                }
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.4f)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = state.selectedChannel?.title ?: state.playlistTitle,
                                    color = RoyalGoldColors.White,
                                    fontFamily = RoyalFonts.Regular,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )

                                val programme = state.currentProgramme
                                if (programme != null) {
                                    Text(
                                        text = "${formatEpgTime(programme.start)} - ${formatEpgTime(programme.end)}  ${programme.title}",
                                        color = RoyalGoldColors.Yellow,
                                        fontFamily = RoyalFonts.Regular,
                                        fontSize = 14.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                } else {
                                    Text(
                                        text = stringResource(string.feat_royal_live_no_epg),
                                        color = RoyalGoldColors.Gray,
                                        fontFamily = RoyalFonts.Regular,
                                        fontSize = 13.sp,
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                            ) {
                                TvLiveSmallActionButton(
                                    label = stringResource(string.feat_royal_live_catch_up),
                                    onClick = { onOpenCatchUp(state.selectedChannel) },
                                )
                                TvLiveSmallActionButton(
                                    label = stringResource(string.feat_royal_live_fullscreen),
                                    onClick = onEnterFullscreen,
                                )
                                TvLiveSmallActionButton(
                                    label = stringResource(string.feat_royal_live_channels_mode),
                                    onClick = onToggleChannelsOnly,
                                )
                                TvLiveSmallActionButton(
                                    label = if (state.selectedChannel?.favourite == true) {
                                        stringResource(string.feat_royal_live_remove_fav)
                                    } else {
                                        stringResource(string.feat_royal_live_add_fav)
                                    },
                                    onClick = { onToggleFavorite(state.selectedChannel) },
                                )
                                TvLiveSmallActionButton(
                                    label = stringResource(string.feat_royal_live_sort),
                                    onClick = onOpenSortDialog,
                                )
                                TvLiveSmallActionButton(
                                    label = stringResource(string.feat_royal_search_title),
                                    onClick = onOpenSearch,
                                )
                            }
                        }
                    }
                }
            }

            if (state.showSortDialog) {
                TvRoyalLiveSortDialog(
                    currentOption = state.sortOption,
                    onApply = onApplySort,
                    onDismiss = onDismissSortDialog,
                )
            }
        }
    }
}

@Composable
private fun TvRoyalFullscreenLivePlayer(
    channel: Channel?,
    programmeTitle: String,
    player: Player?,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onRewind: () -> Unit,
    onFastForward: () -> Unit,
    onToggleFavorite: () -> Unit,
    onExitFullscreen: () -> Unit,
) {
    val playPauseFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { playPauseFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black),
    ) {
        if (player != null) {
            PlayerSurface(
                player = player,
                surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(RoyalGoldColors.Black80)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = channel?.title.orEmpty(),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (programmeTitle.isNotBlank()) {
                        Text(
                            text = programmeTitle,
                            color = RoyalGoldColors.Yellow,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                RoyalCrownLogo(
                    useAlternateLogo = true,
                    modifier = Modifier
                        .width(96.dp)
                        .height(36.dp),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.Center)
                    .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                    .padding(horizontal = 22.dp, vertical = 12.dp),
            ) {
                TvExoControlIcon(
                    iconRes = RoyalFoundationR.drawable.ic_previous,
                    contentDescription = "Previous",
                    onClick = onPrevious,
                )
                TvExoControlIcon(
                    iconRes = RoyalFoundationR.drawable.ic_rewind_30,
                    contentDescription = "Rewind",
                    onClick = onRewind,
                )
                TvExoControlIcon(
                    iconRes = if (isPlaying) RoyalFoundationR.drawable.ic_pause else RoyalFoundationR.drawable.ic_play,
                    contentDescription = "Play or Pause",
                    focusRequester = playPauseFocus,
                    onClick = onPlayPause,
                )
                TvExoControlIcon(
                    iconRes = RoyalFoundationR.drawable.ic_reply_10,
                    contentDescription = "Forward",
                    onClick = onFastForward,
                )
                TvExoControlIcon(
                    iconRes = RoyalFoundationR.drawable.ic_next,
                    contentDescription = "Next",
                    onClick = onNext,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(RoyalGoldColors.Black80)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.live_blink),
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(string.feat_royal_home_live),
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TvExoControlIcon(
                        iconRes = if (channel?.favourite == true) {
                            RoyalFoundationR.drawable.ic_star_selected
                        } else {
                            RoyalFoundationR.drawable.ic_star
                        },
                        contentDescription = "Favorite",
                        onClick = onToggleFavorite,
                    )
                    TvExoControlIcon(
                        iconRes = RoyalFoundationR.drawable.image_audio,
                        contentDescription = "Audio",
                        onClick = { },
                    )
                    TvExoControlIcon(
                        iconRes = RoyalFoundationR.drawable.image_subtitle,
                        contentDescription = "Subtitles",
                        onClick = { },
                    )
                    TvExoControlIcon(
                        iconRes = RoyalFoundationR.drawable.image_resolution,
                        contentDescription = "Resolution",
                        onClick = { },
                    )
                    TvLiveSmallActionButton(
                        label = stringResource(string.feat_royal_live_back),
                        onClick = onExitFullscreen,
                    )
                }
            }
        }
    }
}

@Composable
private fun TvExoControlIcon(
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    focusRequester: FocusRequester? = null,
) {
    RoyalXmlSurface(
        drawableRes = RoyalFoundationR.drawable.circle_bg,
        onClick = onClick,
        focusRequester = focusRequester,
        semanticsLabel = contentDescription,
        modifier = Modifier.size(44.dp),
    ) { _, _ ->
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun TvLiveTopTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    RoyalXmlSurface(
        drawableRes = RoyalFoundationR.drawable.txt_button_bg,
        onClick = onClick,
        selected = selected,
        semanticsLabel = label,
    ) { focused, _ ->
        Text(
            text = label,
            color = when {
                focused || selected -> RoyalGoldColors.Yellow
                else -> RoyalGoldColors.Gray
            },
            fontFamily = RoyalFonts.Regular,
            fontSize = 15.sp,
            fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun VerticalGoldDivider() {
    Box(
        modifier = Modifier
            .width(1.5.dp)
            .height(22.dp)
            .background(RoyalGoldColors.ButtonColors),
    )
}

@Composable
private fun TvLiveCategoryRow(
    category: RoyalLiveCategory,
    selected: Boolean,
    focusRequester: FocusRequester?,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val bgRes = when {
        focused -> RoyalFoundationR.drawable.live_focus_selector
        selected -> RoyalFoundationR.drawable.item_channel_grid_selected_bg_gold
        else -> RoyalFoundationR.drawable.channel_fill_bg_gold
    }
    RoyalXmlSurface(
        drawableRes = bgRes,
        onClick = onClick,
        selected = selected,
        focusRequester = focusRequester,
        semanticsLabel = category.title,
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused },
    ) { isFocused, _ ->
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            Text(
                text = category.title,
                color = if (isFocused || selected) RoyalGoldColors.White else RoyalGoldColors.Gray,
                fontFamily = RoyalFonts.Regular,
                fontSize = 14.sp,
                fontWeight = if (selected || isFocused) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${category.count}",
                color = RoyalGoldColors.Yellow,
                fontFamily = RoyalFonts.Numbers,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun TvLiveChannelRow(
    index: Int,
    channel: Channel,
    selected: Boolean,
    focusRequester: FocusRequester?,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val bgRes = when {
        focused -> RoyalFoundationR.drawable.live_focus_selector
        selected -> RoyalFoundationR.drawable.item_channel_grid_selected_bg_gold
        else -> RoyalFoundationR.drawable.channel_fill_bg_gold
    }
    RoyalXmlSurface(
        drawableRes = bgRes,
        onClick = onClick,
        selected = selected,
        focusRequester = focusRequester,
        semanticsLabel = channel.title,
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused },
    ) { isFocused, _ ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
        ) {
            Text(
                text = "$index",
                color = RoyalGoldColors.Yellow,
                fontFamily = RoyalFonts.Numbers,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.width(28.dp),
            )
            Image(
                painter = painterResource(id = RoyalFoundationR.drawable.icon_live),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = channel.title,
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = 14.sp,
                fontWeight = if (selected || isFocused) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (channel.favourite) {
                Image(
                    painter = painterResource(id = RoyalFoundationR.drawable.live_fav_icon),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun TvLiveSmallActionButton(
    label: String,
    onClick: () -> Unit,
) {
    RoyalXmlSurface(
        drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
        onClick = onClick,
        semanticsLabel = label,
    ) { focused, _ ->
        Text(
            text = label,
            color = RoyalGoldColors.White,
            fontFamily = RoyalFonts.Regular,
            fontSize = 12.sp,
            fontWeight = if (focused) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}

@Composable
private fun TvRoyalLiveSortDialog(
    currentOption: RoyalLiveSortOption,
    onApply: (RoyalLiveSortOption) -> Unit,
    onDismiss: () -> Unit,
) {
    var pendingOption by remember(currentOption) { mutableStateOf(currentOption) }
    val firstFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { firstFocus.requestFocus() }
    }

    val options = listOf(
        RoyalLiveSortOption.DEFAULT to stringResource(string.feat_royal_live_sort_default),
        RoyalLiveSortOption.A_TO_Z to stringResource(string.feat_royal_live_sort_az),
        RoyalLiveSortOption.Z_TO_A to stringResource(string.feat_royal_live_sort_za),
        RoyalLiveSortOption.FAVORITES_FIRST to stringResource(string.feat_royal_live_sort_fav),
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black80),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .width(420.dp)
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .padding(18.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_live_sort_title),
                color = RoyalGoldColors.Gray,
                fontFamily = RoyalFonts.Regular,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(RoyalGoldColors.ButtonColors),
            )
            options.forEachIndexed { index, (option, label) ->
                val selected = option == pendingOption
                var focused by remember { mutableStateOf(false) }
                val rowBg = when {
                    focused -> RoyalFoundationR.drawable.live_focus_selector
                    selected -> RoyalFoundationR.drawable.item_channel_grid_selected_bg_gold
                    else -> RoyalFoundationR.drawable.channel_fill_bg_gold
                }
                RoyalXmlSurface(
                    drawableRes = rowBg,
                    onClick = { pendingOption = option },
                    selected = selected,
                    focusRequester = if (index == 0) firstFocus else null,
                    semanticsLabel = label,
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
                            text = label,
                            color = RoyalGoldColors.White,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = 15.sp,
                        )
                        if (selected) {
                            Text(
                                text = "●",
                                color = RoyalGoldColors.Yellow,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvLiveSmallActionButton(
                    label = stringResource(string.feat_royal_live_ok),
                    onClick = { onApply(pendingOption) },
                )
                TvLiveSmallActionButton(
                    label = stringResource(string.feat_royal_live_cancel),
                    onClick = onDismiss,
                )
            }
        }
    }
}

private fun formatEpgTime(epochMillis: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epochMillis))
