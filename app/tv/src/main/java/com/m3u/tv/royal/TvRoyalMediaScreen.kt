package com.m3u.tv.royal

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.itemsIndexed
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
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
import androidx.media3.common.Player
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.m3u.business.channel.royal.RoyalMediaUiState
import com.m3u.business.channel.royal.RoyalVodKind
import com.m3u.business.channel.royal.RoyalVodStage
import com.m3u.business.channel.royal.RoyalVodTrackOption
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalFonts
import com.m3u.core.foundation.royal.ui.RoyalGifLoader
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.core.foundation.royal.ui.RoyalXmlSurface
import com.m3u.core.foundation.royal.ui.royalXmlBackground
import com.m3u.data.database.model.Channel
import com.m3u.data.parser.xtream.XtreamEpisodeInfo
import com.m3u.i18n.R.string

@Composable
fun TvRoyalMediaScreen(
    state: RoyalMediaUiState,
    player: Player?,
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
        RoyalVodStage.BROWSE -> TvVodBrowseStage(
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

        RoyalVodStage.INFO -> TvVodInfoStage(
            state = state,
            onBack = { onNavigateBackStage() },
            onPlay = { onPlayMovie(false) },
            onResume = { onPlayMovie(true) },
            onOpenSeasons = onOpenSeasons,
            onToggleFavorite = onToggleFavorite,
        )

        RoyalVodStage.SEASONS -> TvSeriesSeasonsStage(
            state = state,
            onBack = { onNavigateBackStage() },
            onPlayEpisode = onPlayEpisode,
        )

        RoyalVodStage.PLAYER -> TvVodPlayerStage(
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
private fun TvVodBrowseStage(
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
    val firstCategoryFocus = remember { FocusRequester() }
    LaunchedEffect(state.categories.isNotEmpty(), state.kind) {
        if (state.categories.isNotEmpty()) {
            withFrameNanos { }
            runCatching { firstCategoryFocus.requestFocus() }
        }
    }

    RoyalSplashBackdrop(
        useHomeBackground = false,
        scrimColor = RoyalGoldColors.Black50,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 16.dp),
            ) {
                TvVodNavTab(stringResource(string.feat_royal_live_home), false, onNavigateHome)
                TvVodDivider()
                TvVodNavTab(stringResource(string.feat_royal_home_live), false, onNavigateLive)
                TvVodDivider()
                TvVodNavTab(
                    label = stringResource(string.feat_royal_home_movies),
                    selected = state.kind == RoyalVodKind.MOVIE,
                    onClick = { onSwitchKind(RoyalVodKind.MOVIE) },
                )
                TvVodDivider()
                TvVodNavTab(
                    label = stringResource(string.feat_royal_home_series),
                    selected = state.kind == RoyalVodKind.SERIES,
                    onClick = { onSwitchKind(RoyalVodKind.SERIES) },
                )
                TvVodDivider()
                TvVodNavTab(stringResource(string.feat_royal_search_title), false, onOpenSearch)

                var searchFocused by remember { mutableStateOf(false) }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .width(190.dp)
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
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { searchFocused = it.isFocused },
                    )
                }

                TvVodNavTab(
                    label = "${stringResource(string.feat_royal_live_sort)}: ${state.sortOption.name}",
                    selected = false,
                    onClick = onCycleSort,
                )

                Spacer(modifier = Modifier.weight(1f))

                RoyalCrownLogo(
                    useAlternateLogo = true,
                    modifier = Modifier
                        .width(110.dp)
                        .height(40.dp),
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
                    contentPadding = PaddingValues(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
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
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = cat.title,
                                    color = RoyalGoldColors.White,
                                    fontFamily = RoyalFonts.Regular,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${cat.count}",
                                    color = RoyalGoldColors.Yellow,
                                    fontFamily = RoyalFonts.Numbers,
                                    fontSize = 12.sp,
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
                            fontSize = 16.sp,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 136.dp),
                            contentPadding = PaddingValues(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            itemsIndexed(state.items, key = { _, item -> item.id }) { _, item ->
                                TvVodPosterCard(
                                    item = item,
                                    onClick = { onOpenInfo(item) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TvVodPosterCard(
    item: Channel,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val frameBg = if (focused) {
        RoyalFoundationR.drawable.item_vod_selected_bg_gold
    } else {
        RoyalFoundationR.drawable.item_group_bg_gold
    }
    RoyalXmlSurface(
        drawableRes = frameBg,
        onClick = onClick,
        semanticsLabel = item.title,
        contentAlignment = Alignment.TopStart,
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp)
            .onFocusChanged { focused = it.isFocused },
    ) { _, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (focused) 2.dp else 0.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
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
                            .padding(5.dp)
                            .size(20.dp),
                    )
                }
            }
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .royalXmlBackground(RoyalFoundationR.drawable.item_vod_bottom_gold)
                    .padding(horizontal = 6.dp),
            ) {
                Text(
                    text = item.title,
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TvVodInfoStage(
    state: RoyalMediaUiState,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onResume: () -> Unit,
    onOpenSeasons: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val context = LocalContext.current
    val item = state.selectedItem ?: return
    val playFocus = remember { FocusRequester() }
    LaunchedEffect(item.id) {
        withFrameNanos { }
        runCatching { playFocus.requestFocus() }
    }

    RoyalSplashBackdrop(
        useHomeBackground = false,
        scrimColor = RoyalGoldColors.Black50,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 18.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RoyalXmlSurface(
                    drawableRes = RoyalFoundationR.drawable.circle_bg,
                    onClick = onBack,
                    semanticsLabel = stringResource(string.feat_royal_live_back),
                    modifier = Modifier.size(40.dp),
                ) { _, _ ->
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.image_back_icon),
                        contentDescription = stringResource(string.feat_royal_live_back),
                        modifier = Modifier.size(22.dp),
                    )
                }
                Text(
                    text = item.title,
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(
                    modifier = Modifier
                        .width(220.dp)
                        .height(320.dp)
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
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = item.category.ifBlank { "-" },
                        color = RoyalGoldColors.Yellow,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 15.sp,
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
                            fontSize = 14.sp,
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (state.kind == RoyalVodKind.MOVIE) {
                            TvGoldActionButton(
                                label = stringResource(string.feat_royal_vod_play),
                                onClick = onPlay,
                                emphasized = true,
                                focusRequester = playFocus,
                                drawableRes = RoyalFoundationR.drawable.btn_play_bg_gold,
                                modifier = Modifier.weight(1f),
                            )
                            if (state.resumePositionMs > 5_000L) {
                                TvGoldActionButton(
                                    label = stringResource(string.feat_royal_vod_resume),
                                    onClick = onResume,
                                    drawableRes = RoyalFoundationR.drawable.btn_play_bg_gold,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            TvGoldActionButton(
                                label = stringResource(string.feat_royal_vod_external),
                                onClick = {
                                    runCatching {
                                        val intent = Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(item.url.toUri(), "video/*")
                                        }
                                        context.startActivity(intent)
                                    }
                                },
                                drawableRes = RoyalFoundationR.drawable.btn_play_bg_gold,
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            TvGoldActionButton(
                                label = stringResource(string.feat_royal_vod_episodes),
                                onClick = onOpenSeasons,
                                emphasized = true,
                                focusRequester = playFocus,
                                drawableRes = RoyalFoundationR.drawable.btn_play_bg_gold,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        TvGoldActionButton(
                            label = if (item.favourite) {
                                stringResource(string.feat_royal_live_remove_fav)
                            } else {
                                stringResource(string.feat_royal_live_add_fav)
                            },
                            onClick = onToggleFavorite,
                            drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TvSeriesSeasonsStage(
    state: RoyalMediaUiState,
    onBack: () -> Unit,
    onPlayEpisode: (XtreamEpisodeInfo) -> Unit,
) {
    val firstEpFocus = remember { FocusRequester() }
    LaunchedEffect(state.episodes.isNotEmpty()) {
        if (state.episodes.isNotEmpty()) {
            withFrameNanos { }
            runCatching { firstEpFocus.requestFocus() }
        }
    }

    RoyalSplashBackdrop(
        useHomeBackground = false,
        scrimColor = RoyalGoldColors.Black50,
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Left 25% season summary pane (item_season.xml)
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(0.25f)
                    .fillMaxHeight()
                    .padding(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    RoyalXmlSurface(
                        drawableRes = RoyalFoundationR.drawable.circle_bg,
                        onClick = onBack,
                        semanticsLabel = stringResource(string.feat_royal_live_back),
                        modifier = Modifier.size(38.dp),
                    ) { _, _ ->
                        Image(
                            painter = painterResource(id = RoyalFoundationR.drawable.image_back_icon),
                            contentDescription = stringResource(string.feat_royal_live_back),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        text = state.selectedItem?.title.orEmpty(),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .royalXmlBackground(RoyalFoundationR.drawable.item_channel_grid_selected_bg_gold)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = stringResource(string.feat_royal_vod_episodes),
                        color = RoyalGoldColors.White,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 14.sp,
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

            // Right 75% episodes list
            Box(
                modifier = Modifier
                    .weight(0.75f)
                    .fillMaxHeight()
                    .padding(16.dp),
            ) {
                when {
                    state.isLoadingEpisodes -> {
                        RoyalGifLoader(
                            modifier = Modifier
                                .size(48.dp)
                                .align(Alignment.Center),
                        )
                    }

                    state.episodes.isEmpty() -> {
                        val episodesError = state.episodesError
                        Text(
                            text = episodesError ?: stringResource(string.feat_royal_vod_empty_episodes),
                            color = RoyalGoldColors.Gray,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = 16.sp,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }

                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            itemsIndexed(state.episodes) { index, episode ->
                                val epLabel = listOfNotNull(
                                    episode.episodeNum?.takeIf(String::isNotBlank)?.let { "E$it" },
                                    episode.title?.takeIf(String::isNotBlank),
                                ).joinToString(" • ").ifBlank { "Episode ${index + 1}" }
                                var focused by remember { mutableStateOf(false) }
                                RoyalXmlSurface(
                                    drawableRes = if (focused) {
                                        RoyalFoundationR.drawable.live_focus_selector
                                    } else {
                                        RoyalFoundationR.drawable.channel_fill_bg_gold
                                    },
                                    onClick = { onPlayEpisode(episode) },
                                    focusRequester = if (index == 0) firstEpFocus else null,
                                    semanticsLabel = epLabel,
                                    contentAlignment = Alignment.CenterStart,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { focused = it.isFocused },
                                ) { _, _ ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                    ) {
                                        Text(
                                            text = epLabel,
                                            color = RoyalGoldColors.White,
                                            fontFamily = RoyalFonts.Regular,
                                            fontSize = 15.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Image(
                                            painter = painterResource(id = RoyalFoundationR.drawable.ic_play),
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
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
private fun TvVodPlayerStage(
    state: RoyalMediaUiState,
    player: Player?,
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
    val playFocus = remember { FocusRequester() }
    LaunchedEffect(state.showTrackDialog) {
        if (!state.showTrackDialog) {
            withFrameNanos { }
            runCatching { playFocus.requestFocus() }
        }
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
            val headerTitle = state.activeEpisode?.title?.takeIf(String::isNotBlank)
                ?: state.selectedItem?.title.orEmpty()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(RoyalGoldColors.Black80)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Text(
                    text = headerTitle,
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${state.playbackSpeed}x",
                    color = RoyalGoldColors.Yellow,
                    fontFamily = RoyalFonts.Numbers,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 12.dp, vertical = 16.dp)
                    .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                if (state.kind == RoyalVodKind.SERIES) {
                    TvVodControlChip("Prev", onPrevEpisode)
                }
                TvVodControlChip("-10s", onRewind)
                TvVodControlChip(
                    label = if (isPlaying) "Pause" else "Play",
                    onClick = onPlayPause,
                    focusRequester = playFocus,
                    drawableRes = RoyalFoundationR.drawable.btn_play_bg_gold,
                    emphasized = true,
                )
                TvVodControlChip("+10s", onForward)
                if (state.kind == RoyalVodKind.SERIES) {
                    TvVodControlChip("Next", onNextEpisode)
                }
                TvVodControlChip("${stringResource(string.feat_royal_vod_speed)} ${state.playbackSpeed}x", onCycleSpeed)
                TvVodControlChip(stringResource(string.feat_royal_vod_subtitle_track), onOpenTrackDialog)
                TvVodControlChip(
                    label = if (state.selectedItem?.favourite == true) "★" else "☆",
                    onClick = onToggleFavorite,
                )
                TvVodControlChip(stringResource(string.feat_royal_live_back), onExitPlayer)
            }

            if (state.showTrackDialog) {
                TvVodTrackSelectorDialog(
                    audioTracks = state.audioTracks,
                    subtitleTracks = state.subtitleTracks,
                    onSelectTrack = onSelectTrack,
                    onDisableSubtitles = onDisableSubtitles,
                    onDismiss = onDismissTrackDialog,
                )
            }
        }
    }
}

@Composable
private fun TvVodControlChip(
    label: String,
    onClick: () -> Unit,
    focusRequester: FocusRequester? = null,
    drawableRes: Int = RoyalFoundationR.drawable.btn_fav_bg_gold,
    emphasized: Boolean = false,
) {
    RoyalXmlSurface(
        drawableRes = drawableRes,
        onClick = onClick,
        selected = emphasized,
        focusRequester = focusRequester,
        treatPrimaryAsFocusedWhenUnfocused = drawableRes == RoyalFoundationR.drawable.btn_play_bg_gold,
        semanticsLabel = label,
    ) { focused, _ ->
        Text(
            text = label,
            color = RoyalGoldColors.White,
            fontFamily = RoyalFonts.Regular,
            fontSize = 13.sp,
            fontWeight = if (focused || emphasized) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}

@Composable
private fun TvVodTrackSelectorDialog(
    audioTracks: List<RoyalVodTrackOption>,
    subtitleTracks: List<RoyalVodTrackOption>,
    onSelectTrack: (RoyalVodTrackOption) -> Unit,
    onDisableSubtitles: () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .width(460.dp)
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .padding(18.dp),
        ) {
            Text(
                text = "${stringResource(string.feat_royal_vod_audio_track)} / ${stringResource(string.feat_royal_vod_subtitle_track)}",
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            )
            audioTracks.take(4).forEach { track ->
                TvGoldActionButton(
                    label = track.label,
                    onClick = { onSelectTrack(track) },
                    drawableRes = RoyalFoundationR.drawable.subtitle_setting_bg_gold,
                )
            }
            TvGoldActionButton(
                label = "${stringResource(string.feat_royal_vod_subtitle_track)}: ${stringResource(string.feat_royal_vod_off)}",
                onClick = onDisableSubtitles,
                drawableRes = RoyalFoundationR.drawable.subtitle_setting_bg_gold,
            )
            subtitleTracks.take(4).forEach { track ->
                TvGoldActionButton(
                    label = track.label,
                    onClick = { onSelectTrack(track) },
                    drawableRes = RoyalFoundationR.drawable.subtitle_setting_bg_gold,
                )
            }
            TvGoldActionButton(
                label = stringResource(string.feat_royal_live_cancel),
                onClick = onDismiss,
                emphasized = true,
                focusRequester = closeFocus,
                drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
            )
        }
    }
}

@Composable
private fun TvVodNavTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    focusRequester: FocusRequester? = null,
) {
    RoyalXmlSurface(
        drawableRes = RoyalFoundationR.drawable.txt_button_bg,
        onClick = onClick,
        selected = selected,
        focusRequester = focusRequester,
        semanticsLabel = label,
    ) { focused, _ ->
        Text(
            text = label,
            color = if (focused || selected) RoyalGoldColors.Yellow else RoyalGoldColors.Gray,
            fontFamily = RoyalFonts.Regular,
            fontSize = 14.sp,
            fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun TvVodDivider() {
    Box(
        modifier = Modifier
            .width(1.5.dp)
            .height(20.dp)
            .background(RoyalGoldColors.ButtonColors),
    )
}
