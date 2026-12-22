package com.m3u.smartphone.ui.royal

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player as Media3Player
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
import com.m3u.smartphone.ui.material.components.Player
import com.m3u.smartphone.ui.material.components.rememberPlayerState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SmartphoneRoyalLiveScreen(
    state: RoyalLiveUiState,
    player: Media3Player?,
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
        MobileRoyalFullscreenLivePlayer(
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

    val isChannelsOnly = state.mode == RoyalLiveViewMode.CHANNELS_ONLY

    RoyalSplashBackdrop(
        useHomeBackground = true,
        scrimColor = RoyalGoldColors.Black50,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .padding(horizontal = 12.dp),
                ) {
                    if (isChannelsOnly) {
                        MobileLiveTopTab(
                            label = stringResource(string.feat_royal_live_back),
                            selected = false,
                            onClick = onToggleChannelsOnly,
                        )
                        MobileVerticalGoldDivider()
                    }
                    MobileLiveTopTab(
                        label = stringResource(string.feat_royal_live_home),
                        selected = false,
                        onClick = onNavigateHome,
                    )
                    MobileVerticalGoldDivider()
                    MobileLiveTopTab(
                        label = stringResource(string.feat_royal_home_live),
                        selected = true,
                        onClick = {
                            if (isChannelsOnly) onToggleChannelsOnly()
                        },
                    )
                    MobileVerticalGoldDivider()
                    MobileLiveTopTab(
                        label = stringResource(string.feat_royal_home_movies),
                        selected = false,
                        onClick = onNavigateMovies,
                    )
                    MobileVerticalGoldDivider()
                    MobileLiveTopTab(
                        label = stringResource(string.feat_royal_home_series),
                        selected = false,
                        onClick = onNavigateSeries,
                    )
                    MobileVerticalGoldDivider()

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .width(155.dp)
                            .height(28.dp)
                            .royalXmlBackground(RoyalFoundationR.drawable.home_search_bg_gold)
                            .padding(horizontal = 8.dp),
                    ) {
                        Image(
                            painter = painterResource(id = RoyalFoundationR.drawable.ic_search),
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                        )
                        BasicTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = TextStyle(
                                color = RoyalGoldColors.White,
                                fontSize = 11.sp,
                                fontFamily = RoyalFonts.Regular,
                            ),
                            cursorBrush = SolidColor(RoyalGoldColors.Yellow),
                            decorationBox = { inner ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (state.searchQuery.isEmpty()) {
                                        Text(
                                            text = stringResource(string.feat_royal_live_search_hint),
                                            color = RoyalGoldColors.Gray,
                                            fontFamily = RoyalFonts.Regular,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    inner()
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    RoyalCrownLogo(
                        useAlternateLogo = !isChannelsOnly,
                        modifier = Modifier
                            .width(84.dp)
                            .height(30.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.5.dp)
                        .background(RoyalGoldColors.ButtonColors),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) {
                    if (!isChannelsOnly) {
                        LazyColumn(
                            contentPadding = PaddingValues(4.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .weight(0.23f)
                                .fillMaxHeight(),
                        ) {
                            itemsIndexed(
                                items = state.categories,
                                key = { _, item -> item.id },
                            ) { _, category ->
                                MobileLiveCategoryRow(
                                    category = category,
                                    selected = category.id == state.selectedCategoryId,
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
                            .weight(if (isChannelsOnly) 0.50f else 0.27f)
                            .fillMaxHeight(),
                    ) {
                        if (state.channels.isEmpty()) {
                            Text(
                                text = stringResource(string.feat_royal_live_empty),
                                color = RoyalGoldColors.Gray,
                                fontFamily = RoyalFonts.Regular,
                                fontSize = 12.sp,
                                modifier = Modifier.align(Alignment.Center),
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(4.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                itemsIndexed(
                                    items = state.channels,
                                    key = { _, channel -> channel.id },
                                ) { index, channel ->
                                    MobileLiveChannelRow(
                                        index = index + 1,
                                        channel = channel,
                                        selected = channel.id == state.selectedChannel?.id,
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
                            .weight(0.50f)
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
                                val playerState = rememberPlayerState(player = player)
                                Player(
                                    state = playerState,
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
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp),
                                    )
                                }
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.4f)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = state.selectedChannel?.title ?: state.playlistTitle,
                                    color = RoyalGoldColors.White,
                                    fontFamily = RoyalFonts.Regular,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )

                                val programme = state.currentProgramme
                                if (programme != null) {
                                    Text(
                                        text = "${formatMobileEpgTime(programme.start)} - ${formatMobileEpgTime(programme.end)}  ${programme.title}",
                                        color = RoyalGoldColors.Yellow,
                                        fontFamily = RoyalFonts.Regular,
                                        fontSize = 11.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                } else {
                                    Text(
                                        text = stringResource(string.feat_royal_live_no_epg),
                                        color = RoyalGoldColors.Gray,
                                        fontFamily = RoyalFonts.Regular,
                                        fontSize = 11.sp,
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                            ) {
                                MobileLiveSmallButton(
                                    label = stringResource(string.feat_royal_live_catch_up),
                                    onClick = { onOpenCatchUp(state.selectedChannel) },
                                )
                                MobileLiveSmallButton(
                                    label = stringResource(string.feat_royal_live_fullscreen),
                                    onClick = onEnterFullscreen,
                                )
                                MobileLiveSmallButton(
                                    label = stringResource(string.feat_royal_live_channels_mode),
                                    onClick = onToggleChannelsOnly,
                                )
                                MobileLiveSmallButton(
                                    label = if (state.selectedChannel?.favourite == true) {
                                        stringResource(string.feat_royal_live_remove_fav)
                                    } else {
                                        stringResource(string.feat_royal_live_add_fav)
                                    },
                                    onClick = { onToggleFavorite(state.selectedChannel) },
                                )
                                MobileLiveSmallButton(
                                    label = stringResource(string.feat_royal_live_sort),
                                    onClick = onOpenSortDialog,
                                )
                                MobileLiveSmallButton(
                                    label = stringResource(string.feat_royal_search_title),
                                    onClick = onOpenSearch,
                                )
                            }
                        }
                    }
                }
            }

            if (state.showSortDialog) {
                MobileRoyalLiveSortDialog(
                    currentOption = state.sortOption,
                    onApply = onApplySort,
                    onDismiss = onDismissSortDialog,
                )
            }
        }
    }
}

@Composable
private fun MobileRoyalFullscreenLivePlayer(
    channel: Channel?,
    programmeTitle: String,
    player: Media3Player?,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onRewind: () -> Unit,
    onFastForward: () -> Unit,
    onToggleFavorite: () -> Unit,
    onExitFullscreen: () -> Unit,
) {
    var controlsVisible by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black)
            .clickable { controlsVisible = !controlsVisible },
    ) {
        if (player != null) {
            val playerState = rememberPlayerState(player = player)
            Player(
                state = playerState,
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (controlsVisible) {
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
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = channel?.title.orEmpty(),
                            color = RoyalGoldColors.White,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (programmeTitle.isNotBlank()) {
                            Text(
                                text = programmeTitle,
                                color = RoyalGoldColors.Yellow,
                                fontFamily = RoyalFonts.Regular,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    RoyalCrownLogo(
                        useAlternateLogo = true,
                        modifier = Modifier
                            .width(80.dp)
                            .height(30.dp),
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    MobileExoIconButton(RoyalFoundationR.drawable.ic_previous, "Previous", onPrevious)
                    MobileExoIconButton(RoyalFoundationR.drawable.ic_rewind_30, "Rewind", onRewind)
                    MobileExoIconButton(
                        if (isPlaying) RoyalFoundationR.drawable.ic_pause else RoyalFoundationR.drawable.ic_play,
                        "Play or Pause",
                        onPlayPause,
                    )
                    MobileExoIconButton(RoyalFoundationR.drawable.ic_reply_10, "Forward", onFastForward)
                    MobileExoIconButton(RoyalFoundationR.drawable.ic_next, "Next", onNext)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(RoyalGoldColors.Black80)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Image(
                            painter = painterResource(id = RoyalFoundationR.drawable.live_blink),
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = stringResource(string.feat_royal_home_live),
                            color = RoyalGoldColors.Yellow,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MobileExoIconButton(
                            iconRes = if (channel?.favourite == true) {
                                RoyalFoundationR.drawable.ic_star_selected
                            } else {
                                RoyalFoundationR.drawable.ic_star
                            },
                            contentDescription = "Favorite",
                            onClick = onToggleFavorite,
                        )
                        MobileExoIconButton(RoyalFoundationR.drawable.image_audio, "Audio") { }
                        MobileExoIconButton(RoyalFoundationR.drawable.image_subtitle, "Subtitles") { }
                        MobileExoIconButton(RoyalFoundationR.drawable.image_resolution, "Resolution") { }
                        MobileLiveSmallButton(
                            label = stringResource(string.feat_royal_live_back),
                            onClick = onExitFullscreen,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MobileExoIconButton(
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
) {
    RoyalXmlSurface(
        drawableRes = RoyalFoundationR.drawable.circle_bg,
        onClick = onClick,
        focusable = false,
        semanticsLabel = contentDescription,
        modifier = Modifier.size(38.dp),
    ) { _, _ ->
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun MobileLiveTopTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    RoyalXmlSurface(
        drawableRes = RoyalFoundationR.drawable.txt_button_bg,
        onClick = onClick,
        selected = selected,
        focusable = false,
        semanticsLabel = label,
    ) { _, _ ->
        Text(
            text = label,
            color = if (selected) RoyalGoldColors.Yellow else RoyalGoldColors.Gray,
            fontFamily = RoyalFonts.Regular,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun MobileVerticalGoldDivider() {
    Box(
        modifier = Modifier
            .width(1.5.dp)
            .height(16.dp)
            .background(RoyalGoldColors.ButtonColors),
    )
}

@Composable
private fun MobileLiveCategoryRow(
    category: RoyalLiveCategory,
    selected: Boolean,
    onClick: () -> Unit,
) {
    RoyalXmlSurface(
        drawableRes = if (selected) {
            RoyalFoundationR.drawable.item_channel_grid_selected_bg_gold
        } else {
            RoyalFoundationR.drawable.channel_fill_bg_gold
        },
        onClick = onClick,
        selected = selected,
        focusable = false,
        semanticsLabel = category.title,
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier.fillMaxWidth(),
    ) { _, _ ->
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
        ) {
            Text(
                text = category.title,
                color = if (selected) RoyalGoldColors.White else RoyalGoldColors.Gray,
                fontFamily = RoyalFonts.Regular,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${category.count}",
                color = RoyalGoldColors.Yellow,
                fontFamily = RoyalFonts.Numbers,
                fontSize = 11.sp,
            )
        }
    }
}

@Composable
private fun MobileLiveChannelRow(
    index: Int,
    channel: Channel,
    selected: Boolean,
    onClick: () -> Unit,
) {
    RoyalXmlSurface(
        drawableRes = if (selected) {
            RoyalFoundationR.drawable.item_channel_grid_selected_bg_gold
        } else {
            RoyalFoundationR.drawable.channel_fill_bg_gold
        },
        onClick = onClick,
        selected = selected,
        focusable = false,
        semanticsLabel = channel.title,
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier.fillMaxWidth(),
    ) { _, _ ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
        ) {
            Text(
                text = "$index",
                color = RoyalGoldColors.Yellow,
                fontFamily = RoyalFonts.Numbers,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.width(24.dp),
            )
            Image(
                painter = painterResource(id = RoyalFoundationR.drawable.icon_live),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = channel.title,
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (channel.favourite) {
                Image(
                    painter = painterResource(id = RoyalFoundationR.drawable.live_fav_icon),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun MobileLiveSmallButton(
    label: String,
    onClick: () -> Unit,
) {
    RoyalXmlSurface(
        drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
        onClick = onClick,
        focusable = false,
        semanticsLabel = label,
    ) { _, _ ->
        Text(
            text = label,
            color = RoyalGoldColors.White,
            fontFamily = RoyalFonts.Regular,
            fontSize = 10.sp,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun MobileRoyalLiveSortDialog(
    currentOption: RoyalLiveSortOption,
    onApply: (RoyalLiveSortOption) -> Unit,
    onDismiss: () -> Unit,
) {
    var pendingOption by remember(currentOption) { mutableStateOf(currentOption) }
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
            .background(RoyalGoldColors.Black80)
            .clickable(onClick = onDismiss),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .width(340.dp)
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .clickable(enabled = false) { }
                .padding(14.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_live_sort_title),
                color = RoyalGoldColors.Gray,
                fontFamily = RoyalFonts.Regular,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(RoyalGoldColors.ButtonColors),
            )
            options.forEach { (option, label) ->
                val selected = option == pendingOption
                RoyalXmlSurface(
                    drawableRes = if (selected) {
                        RoyalFoundationR.drawable.item_channel_grid_selected_bg_gold
                    } else {
                        RoyalFoundationR.drawable.channel_fill_bg_gold
                    },
                    onClick = { pendingOption = option },
                    selected = selected,
                    focusable = false,
                    semanticsLabel = label,
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier.fillMaxWidth(),
                ) { _, _ ->
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = label,
                            color = RoyalGoldColors.White,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = 13.sp,
                        )
                        if (selected) {
                            Text(
                                text = "●",
                                color = RoyalGoldColors.Yellow,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                modifier = Modifier.fillMaxWidth(),
            ) {
                MobileLiveSmallButton(
                    label = stringResource(string.feat_royal_live_ok),
                    onClick = { onApply(pendingOption) },
                )
                MobileLiveSmallButton(
                    label = stringResource(string.feat_royal_live_cancel),
                    onClick = onDismiss,
                )
            }
        }
    }
}

private fun formatMobileEpgTime(epochMillis: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epochMillis))
