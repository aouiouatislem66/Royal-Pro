package com.m3u.smartphone.ui.royal

import android.content.Intent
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.media3.common.Player as Media3Player
import coil.compose.AsyncImage
import com.m3u.business.channel.royal.RoyalMediaUiState
import com.m3u.business.channel.royal.RoyalVodKind
import com.m3u.business.channel.royal.RoyalVodStage
import com.m3u.business.channel.royal.RoyalVodTrackOption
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
import com.m3u.data.database.model.Channel
import com.m3u.data.parser.xtream.XtreamEpisodeInfo
import com.m3u.i18n.R.string
import com.m3u.smartphone.ui.material.components.Player
import com.m3u.smartphone.ui.material.components.rememberPlayerState

@Composable
fun SmartphoneRoyalMediaScreen(
    state: RoyalMediaUiState,
    player: Media3Player?,
    isPlaying: Boolean,
    onNavigateHome: () -> Unit,
    onNavigateLive: () -> Unit,
    onSwitchKind: (RoyalVodKind) -> Unit,
    onOpenSearch: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCycleSort: () -> Unit,
    onOpenInfo: (Channel) -> Unit,
    onOpenSeasons: () -> Unit,
    onPlayMovie: (Boolean) -> Unit,
    onPlayEpisode: (XtreamEpisodeInfo) -> Unit,
    onNextEpisode: () -> Unit,
    onPrevEpisode: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekBy: (Long) -> Unit,
    onCycleSpeed: () -> Unit,
    onOpenTrackDialog: () -> Unit,
    onDismissTrackDialog: () -> Unit,
    onSelectTrack: (RoyalVodTrackOption) -> Unit,
    onDisableSubtitles: () -> Unit,
    onToggleFavorite: () -> Unit,
    onNavigateBackStage: () -> Boolean,
    onReleasePlayer: () -> Unit,
) {
    DisposableEffect(Unit) {
        onDispose { onReleasePlayer() }
    }

    BackHandler(enabled = true) {
        if (!onNavigateBackStage()) {
            onNavigateHome()
        }
    }

    when (state.stage) {
        RoyalVodStage.BROWSE -> MobileVodBrowseStage(
            state = state,
            onNavigateHome = onNavigateHome,
            onNavigateLive = onNavigateLive,
            onSwitchKind = onSwitchKind,
            onOpenSearch = onOpenSearch,
            onSelectCategory = onSelectCategory,
            onSearchQueryChange = onSearchQueryChange,
            onCycleSort = onCycleSort,
            onOpenInfo = onOpenInfo,
        )

        RoyalVodStage.INFO -> MobileVodInfoStage(
            state = state,
            onBack = { onNavigateBackStage() },
            onPlay = { onPlayMovie(false) },
            onResume = { onPlayMovie(true) },
            onOpenSeasons = onOpenSeasons,
            onToggleFavorite = onToggleFavorite,
        )

        RoyalVodStage.SEASONS -> MobileSeriesSeasonsStage(
            state = state,
            onBack = { onNavigateBackStage() },
            onPlayEpisode = onPlayEpisode,
        )

        RoyalVodStage.PLAYER -> MobileVodPlayerStage(
            state = state,
            player = player,
            isPlaying = isPlaying,
            onPlayPause = onTogglePlayPause,
            onRewind = { onSeekBy(-10_000L) },
            onForward = { onSeekBy(10_000L) },
            onNextEpisode = onNextEpisode,
            onPrevEpisode = onPrevEpisode,
            onCycleSpeed = onCycleSpeed,
            onOpenTrackDialog = onOpenTrackDialog,
            onDismissTrackDialog = onDismissTrackDialog,
            onSelectTrack = onSelectTrack,
            onDisableSubtitles = onDisableSubtitles,
            onToggleFavorite = onToggleFavorite,
            onExitPlayer = { onNavigateBackStage() },
        )
    }
}

@Composable
private fun MobileVodBrowseStage(
    state: RoyalMediaUiState,
    onNavigateHome: () -> Unit,
    onNavigateLive: () -> Unit,
    onSwitchKind: (RoyalVodKind) -> Unit,
    onOpenSearch: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCycleSort: () -> Unit,
    onOpenInfo: (Channel) -> Unit,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    val firstCategoryFocus = remember { FocusRequester() }
    RequestInitialTvFocus(
        focusRequester = firstCategoryFocus,
        state.categories.isNotEmpty(),
        state.kind,
        condition = state.categories.isNotEmpty(),
    )

    RoyalSplashBackdrop(
        useHomeBackground = false,
        scrimColor = RoyalGoldColors.Black50,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(uiProfile.itemSpacing),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(uiProfile.topBarHeight)
                    .padding(horizontal = uiProfile.screenPaddingH),
            ) {
                MobileVodTab(stringResource(string.feat_royal_live_home), false, onNavigateHome)
                MobileVodDivider()
                MobileVodTab(stringResource(string.feat_royal_home_live), false, onNavigateLive)
                MobileVodDivider()
                MobileVodTab(
                    stringResource(string.feat_royal_home_movies),
                    state.kind == RoyalVodKind.MOVIE,
                ) { onSwitchKind(RoyalVodKind.MOVIE) }
                MobileVodDivider()
                MobileVodTab(
                    stringResource(string.feat_royal_home_series),
                    state.kind == RoyalVodKind.SERIES,
                ) { onSwitchKind(RoyalVodKind.SERIES) }
                MobileVodDivider()
                MobileVodTab(stringResource(string.feat_royal_search_title), false, onOpenSearch)

                var searchFocused by remember { mutableStateOf(false) }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .width(if (uiProfile.isTv) 190.dp else 140.dp)
                        .height(if (uiProfile.isTv) 34.dp else 28.dp)
                        .royalXmlBackground(
                            drawableRes = RoyalFoundationR.drawable.home_search_bg_gold,
                            focused = searchFocused,
                        )
                        .padding(horizontal = 8.dp),
                ) {
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.ic_search),
                        contentDescription = null,
                        modifier = Modifier.size(if (uiProfile.isTv) 16.dp else 13.dp),
                    )
                    BasicTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = RoyalGoldColors.White,
                            fontSize = uiProfile.bodyTextSize,
                            fontFamily = RoyalFonts.Regular,
                        ),
                        cursorBrush = SolidColor(RoyalGoldColors.Yellow),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { searchFocused = it.isFocused },
                    )
                }

                MobileVodTab(stringResource(string.feat_royal_live_sort), false, onCycleSort)
                Spacer(modifier = Modifier.weight(1f))
                RoyalCrownLogo(
                    useAlternateLogo = true,
                    modifier = Modifier
                        .width(if (uiProfile.isTv) 110.dp else 80.dp)
                        .height(if (uiProfile.isTv) 38.dp else 28.dp),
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
                LazyColumn(
                    contentPadding = PaddingValues(if (uiProfile.isTv) 6.dp else 4.dp),
                    verticalArrangement = Arrangement.spacedBy(if (uiProfile.isTv) 4.dp else 3.dp),
                    modifier = Modifier
                        .weight(0.25f)
                        .fillMaxHeight(),
                ) {
                    itemsIndexed(state.categories, key = { _, c -> c.id }) { index, cat ->
                        val selected = cat.id == state.selectedCategoryId
                        var focused by remember { mutableStateOf(false) }
                        val catBg = when {
                            focused -> RoyalFoundationR.drawable.live_focus_selector
                            selected -> RoyalFoundationR.drawable.item_channel_grid_selected_bg_gold
                            else -> RoyalFoundationR.drawable.channel_fill_bg_gold
                        }
                        RoyalXmlSurface(
                            drawableRes = catBg,
                            onClick = { onSelectCategory(cat.id) },
                            selected = selected,
                            focusable = uiProfile.dpadFocusEnabled,
                            focusRequester = if (index == 0) firstCategoryFocus else null,
                            semanticsLabel = cat.title,
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { focused = it.isFocused },
                        ) { _, _ ->
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = if (uiProfile.isTv) 10.dp else 8.dp,
                                        vertical = if (uiProfile.isTv) 10.dp else 7.dp,
                                    ),
                            ) {
                                Text(
                                    text = cat.title,
                                    color = if (focused || selected) RoyalGoldColors.White else RoyalGoldColors.Gray,
                                    fontFamily = RoyalFonts.Regular,
                                    fontSize = uiProfile.bodyTextSize,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${cat.count}",
                                    color = RoyalGoldColors.Yellow,
                                    fontFamily = RoyalFonts.Numbers,
                                    fontSize = uiProfile.captionTextSize,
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

                Box(
                    modifier = Modifier
                        .weight(0.75f)
                        .fillMaxHeight(),
                ) {
                    if (state.items.isEmpty()) {
                        Text(
                            text = if (state.kind == RoyalVodKind.MOVIE) {
                                stringResource(string.feat_royal_vod_empty_movies)
                            } else {
                                stringResource(string.feat_royal_vod_empty_series)
                            },
                            color = RoyalGoldColors.Gray,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = uiProfile.bodyTextSize,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = uiProfile.cards.vodWidth),
                            contentPadding = PaddingValues(if (uiProfile.isTv) 12.dp else 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(uiProfile.itemSpacing),
                            verticalArrangement = Arrangement.spacedBy(uiProfile.itemSpacing),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(state.items, key = { it.id }) { item ->
                                var cardFocused by remember { mutableStateOf(false) }
                                RoyalXmlSurface(
                                    drawableRes = if (cardFocused) {
                                        RoyalFoundationR.drawable.item_vod_selected_bg_gold
                                    } else {
                                        RoyalFoundationR.drawable.item_group_bg_gold
                                    },
                                    onClick = { onOpenInfo(item) },
                                    focusable = uiProfile.dpadFocusEnabled,
                                    focusZoomLevel = RoyalFocusZoomLevel.MEDIUM,
                                    semanticsLabel = item.title,
                                    contentAlignment = Alignment.TopStart,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(uiProfile.cards.vodHeight)
                                        .onFocusChanged { cardFocused = it.isFocused },
                                ) { _, _ ->
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(uiProfile.cards.vodImageHeight)
                                                .background(RoyalGoldColors.Black),
                                        ) {
                                            if (!item.cover.isNullOrBlank()) {
                                                AsyncImage(
                                                    model = item.cover,
                                                    contentDescription = item.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize(),
                                                )
                                            } else {
                                                Image(
                                                    painter = painterResource(id = RoyalFoundationR.drawable.def_image),
                                                    contentDescription = item.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize(),
                                                )
                                            }
                                            if (item.favourite) {
                                                Image(
                                                    painter = painterResource(id = RoyalFoundationR.drawable.ic_fav),
                                                    contentDescription = null,
                                                    colorFilter = ColorFilter.tint(RoyalGoldColors.Yellow),
                                                    modifier = Modifier
                                                        .align(Alignment.TopStart)
                                                        .padding(4.dp)
                                                        .size(16.dp),
                                                )
                                            }
                                        }
                                        Box(
                                            contentAlignment = Alignment.CenterStart,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                                .royalXmlBackground(RoyalFoundationR.drawable.item_vod_bottom_gold)
                                                .padding(horizontal = 5.dp),
                                        ) {
                                            Text(
                                                text = item.title,
                                                color = RoyalGoldColors.White,
                                                fontFamily = RoyalFonts.Regular,
                                                fontSize = uiProfile.typography.item,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MobileVodInfoStage(
    state: RoyalMediaUiState,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onResume: () -> Unit,
    onOpenSeasons: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val context = LocalContext.current
    val uiProfile = LocalRoyalDeviceUiProfile.current
    val item = state.selectedItem ?: return
    val primaryActionFocus = remember { FocusRequester() }
    RequestInitialTvFocus(primaryActionFocus, item.id)

    RoyalSplashBackdrop(
        useHomeBackground = false,
        scrimColor = RoyalGoldColors.Black50,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = uiProfile.screenPaddingH, vertical = uiProfile.screenPaddingV),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RoyalXmlSurface(
                    drawableRes = RoyalFoundationR.drawable.circle_bg,
                    onClick = onBack,
                    focusable = uiProfile.dpadFocusEnabled,
                    semanticsLabel = stringResource(string.feat_royal_live_back),
                    modifier = Modifier.size(uiProfile.iconButtonSize),
                ) { _, _ ->
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.image_back_icon),
                        contentDescription = stringResource(string.feat_royal_live_back),
                        modifier = Modifier.size(uiProfile.iconSize),
                    )
                }
                Text(
                    text = item.title,
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = uiProfile.titleTextSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                val posterWidth = if (state.kind == RoyalVodKind.SERIES) {
                    uiProfile.cards.seasonWidth * 1.25f
                } else {
                    uiProfile.cards.vodWidth * 1.25f
                }
                val posterHeight = if (state.kind == RoyalVodKind.SERIES) {
                    uiProfile.cards.seasonHeight * 1.25f
                } else {
                    uiProfile.cards.vodHeight * 1.25f
                }
                Box(
                    modifier = Modifier
                        .width(posterWidth)
                        .height(posterHeight)
                        .royalXmlBackground(RoyalFoundationR.drawable.item_group_bg_gold)
                        .padding(3.dp),
                ) {
                    if (!item.cover.isNullOrBlank()) {
                        AsyncImage(
                            model = item.cover,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Image(
                            painter = painterResource(id = RoyalFoundationR.drawable.def_image),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = item.category.ifBlank { "-" },
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 13.sp,
                    )
                    if (state.kind == RoyalVodKind.SERIES) {
                        val episodesError = state.episodesError
                        Text(
                            text = when {
                                state.isLoadingEpisodes -> stringResource(string.feat_royal_vod_loading_episodes)
                                state.episodes.isNotEmpty() -> "${state.episodes.size} episodes"
                                !episodesError.isNullOrBlank() -> episodesError
                                else -> stringResource(string.feat_royal_vod_empty_episodes)
                            },
                            color = RoyalGoldColors.Gray,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = 12.sp,
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        if (state.kind == RoyalVodKind.MOVIE) {
                            SmartphoneXmlButton(
                                label = stringResource(string.feat_royal_vod_play),
                                drawableRes = RoyalFoundationR.drawable.btn_play_bg_gold,
                                emphasized = true,
                                focusRequester = primaryActionFocus,
                                onClick = onPlay,
                            )
                            if (state.resumePositionMs > 5_000L) {
                                SmartphoneXmlButton(
                                    label = stringResource(string.feat_royal_vod_resume),
                                    drawableRes = RoyalFoundationR.drawable.btn_play_bg_gold,
                                    onClick = onResume,
                                )
                            }
                            SmartphoneXmlButton(
                                label = stringResource(string.feat_royal_vod_external),
                                drawableRes = RoyalFoundationR.drawable.btn_play_bg_gold,
                                onClick = {
                                    runCatching {
                                        val intent = Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(item.url.toUri(), "video/*")
                                        }
                                        context.startActivity(intent)
                                    }
                                },
                            )
                        } else {
                            SmartphoneXmlButton(
                                label = stringResource(string.feat_royal_vod_episodes),
                                drawableRes = RoyalFoundationR.drawable.btn_play_bg_gold,
                                emphasized = true,
                                focusRequester = primaryActionFocus,
                                onClick = onOpenSeasons,
                            )
                        }
                        SmartphoneXmlButton(
                            label = if (item.favourite) {
                                stringResource(string.feat_royal_live_remove_fav)
                            } else {
                                stringResource(string.feat_royal_live_add_fav)
                            },
                            drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                            onClick = onToggleFavorite,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MobileSeriesSeasonsStage(
    state: RoyalMediaUiState,
    onBack: () -> Unit,
    onPlayEpisode: (XtreamEpisodeInfo) -> Unit,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    val firstEpisodeFocus = remember { FocusRequester() }
    val backFocus = remember { FocusRequester() }
    RequestInitialTvFocus(
        focusRequester = if (state.episodes.isNotEmpty()) firstEpisodeFocus else backFocus,
        state.episodes.isNotEmpty(),
    )

    RoyalSplashBackdrop(
        useHomeBackground = false,
        scrimColor = RoyalGoldColors.Black50,
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(0.25f)
                    .fillMaxHeight()
                    .padding(uiProfile.screenPaddingV),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RoyalXmlSurface(
                        drawableRes = RoyalFoundationR.drawable.circle_bg,
                        onClick = onBack,
                        focusable = uiProfile.dpadFocusEnabled,
                        focusRequester = backFocus,
                        semanticsLabel = stringResource(string.feat_royal_live_back),
                        modifier = Modifier.size(uiProfile.iconButtonSize),
                    ) { _, _ ->
                        Image(
                            painter = painterResource(id = RoyalFoundationR.drawable.image_back_icon),
                            contentDescription = stringResource(string.feat_royal_live_back),
                            modifier = Modifier.size(uiProfile.iconSize),
                        )
                    }
                    Text(
                        text = state.selectedItem?.title.orEmpty(),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .royalXmlBackground(RoyalFoundationR.drawable.item_channel_grid_selected_bg_gold)
                        .padding(horizontal = 10.dp),
                ) {
                    Text(
                        text = stringResource(string.feat_royal_vod_episodes),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 12.sp,
                        maxLines = 1,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .fillMaxHeight()
                    .background(RoyalGoldColors.ButtonColors),
            )

            Box(
                modifier = Modifier
                    .weight(0.75f)
                    .fillMaxHeight()
                    .padding(12.dp),
            ) {
                when {
                    state.isLoadingEpisodes -> {
                        RoyalGifLoader(
                            modifier = Modifier
                                .size(36.dp)
                                .align(Alignment.Center),
                        )
                    }

                    state.episodes.isEmpty() -> {
                        val episodesError = state.episodesError
                        Text(
                            text = episodesError ?: stringResource(string.feat_royal_vod_empty_episodes),
                            color = RoyalGoldColors.Gray,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = 13.sp,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }

                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            itemsIndexed(state.episodes) { index, episode ->
                                val epLabel = listOfNotNull(
                                    episode.episodeNum?.takeIf(String::isNotBlank)?.let { "E$it" },
                                    episode.title?.takeIf(String::isNotBlank),
                                ).joinToString(" • ").ifBlank { "Episode ${index + 1}" }
                                var epFocused by remember { mutableStateOf(false) }
                                RoyalXmlSurface(
                                    drawableRes = if (epFocused) {
                                        RoyalFoundationR.drawable.live_focus_selector
                                    } else {
                                        RoyalFoundationR.drawable.channel_fill_bg_gold
                                    },
                                    onClick = { onPlayEpisode(episode) },
                                    focusable = uiProfile.dpadFocusEnabled,
                                    focusRequester = if (index == 0) firstEpisodeFocus else null,
                                    semanticsLabel = epLabel,
                                    contentAlignment = Alignment.CenterStart,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { epFocused = it.isFocused },
                                ) { _, _ ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                    ) {
                                        Text(
                                            text = epLabel,
                                            color = RoyalGoldColors.White,
                                            fontFamily = RoyalFonts.Regular,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Image(
                                            painter = painterResource(id = RoyalFoundationR.drawable.ic_play),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MobileVodPlayerStage(
    state: RoyalMediaUiState,
    player: Media3Player?,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onRewind: () -> Unit,
    onForward: () -> Unit,
    onNextEpisode: () -> Unit,
    onPrevEpisode: () -> Unit,
    onCycleSpeed: () -> Unit,
    onOpenTrackDialog: () -> Unit,
    onDismissTrackDialog: () -> Unit,
    onSelectTrack: (RoyalVodTrackOption) -> Unit,
    onDisableSubtitles: () -> Unit,
    onToggleFavorite: () -> Unit,
    onExitPlayer: () -> Unit,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    var controlsVisible by remember { mutableStateOf(true) }
    val playPauseFocus = remember { FocusRequester() }
    val trackDialogFocus = remember { FocusRequester() }
    RequestInitialTvFocus(
        focusRequester = playPauseFocus,
        controlsVisible,
        state.showTrackDialog,
        condition = controlsVisible && !state.showTrackDialog,
    )
    RequestInitialTvFocus(
        focusRequester = trackDialogFocus,
        state.showTrackDialog,
        condition = state.showTrackDialog,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && !controlsVisible && !state.showTrackDialog) {
                    when (event.key) {
                        Key.DirectionCenter, Key.Enter, Key.NumPadEnter,
                        Key.DirectionUp, Key.DirectionDown,
                        Key.DirectionLeft, Key.DirectionRight, Key.Menu,
                        -> {
                            controlsVisible = true
                            true
                        }

                        else -> false
                    }
                } else {
                    false
                }
            }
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
                val headerTitle = state.activeEpisode?.title?.takeIf(String::isNotBlank)
                    ?: state.selectedItem?.title.orEmpty()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(RoyalGoldColors.Black80)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = headerTitle,
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${state.playbackSpeed}x",
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Numbers,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 10.dp, vertical = 12.dp)
                        .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    if (state.kind == RoyalVodKind.SERIES) {
                        SmartphoneXmlButton("Prev", onPrevEpisode)
                    }
                    SmartphoneXmlButton("-10s", onRewind)
                    SmartphoneXmlButton(
                        label = if (isPlaying) "Pause" else "Play",
                        drawableRes = RoyalFoundationR.drawable.btn_play_bg_gold,
                        emphasized = true,
                        focusRequester = playPauseFocus,
                        onClick = onPlayPause,
                    )
                    SmartphoneXmlButton("+10s", onForward)
                    if (state.kind == RoyalVodKind.SERIES) {
                        SmartphoneXmlButton("Next", onNextEpisode)
                    }
                    SmartphoneXmlButton("${state.playbackSpeed}x", onCycleSpeed)
                    SmartphoneXmlButton(stringResource(string.feat_royal_vod_subtitle_track), onOpenTrackDialog)
                    SmartphoneXmlButton(if (state.selectedItem?.favourite == true) "★" else "☆", onToggleFavorite)
                    SmartphoneXmlButton(stringResource(string.feat_royal_live_back), onExitPlayer)
                }
            }
        }

        if (state.showTrackDialog) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(RoyalGoldColors.Black80)
                    .clickable(onClick = onDismissTrackDialog),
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
                        text = "${stringResource(string.feat_royal_vod_audio_track)} / ${stringResource(string.feat_royal_vod_subtitle_track)}",
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    state.audioTracks.take(4).forEach { track ->
                        SmartphoneXmlButton(
                            label = track.label,
                            drawableRes = RoyalFoundationR.drawable.subtitle_setting_bg_gold,
                            onClick = { onSelectTrack(track) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    SmartphoneXmlButton(
                        label = "${stringResource(string.feat_royal_vod_subtitle_track)}: ${stringResource(string.feat_royal_vod_off)}",
                        drawableRes = RoyalFoundationR.drawable.subtitle_setting_bg_gold,
                        focusRequester = trackDialogFocus,
                        onClick = onDisableSubtitles,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    state.subtitleTracks.take(4).forEach { track ->
                        SmartphoneXmlButton(
                            label = track.label,
                            drawableRes = RoyalFoundationR.drawable.subtitle_setting_bg_gold,
                            onClick = { onSelectTrack(track) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    SmartphoneXmlButton(
                        label = stringResource(string.feat_royal_live_cancel),
                        drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                        emphasized = true,
                        onClick = onDismissTrackDialog,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun MobileVodTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    RoyalXmlSurface(
        drawableRes = RoyalFoundationR.drawable.txt_button_bg,
        onClick = onClick,
        selected = selected,
        focusable = uiProfile.dpadFocusEnabled,
        focusZoomLevel = RoyalFocusZoomLevel.XSMALL,
        semanticsLabel = label,
    ) { focused, _ ->
        Text(
            text = label,
            color = if (focused || selected) RoyalGoldColors.Yellow else RoyalGoldColors.Gray,
            fontFamily = RoyalFonts.Regular,
            fontSize = uiProfile.bodyTextSize,
            fontWeight = if (focused || selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            modifier = Modifier.padding(
                horizontal = if (uiProfile.isTv) 10.dp else 5.dp,
                vertical = if (uiProfile.isTv) 6.dp else 4.dp,
            ),
        )
    }
}

@Composable
private fun MobileVodDivider() {
    Box(
        modifier = Modifier
            .width(1.5.dp)
            .height(16.dp)
            .background(RoyalGoldColors.ButtonColors),
    )
}
