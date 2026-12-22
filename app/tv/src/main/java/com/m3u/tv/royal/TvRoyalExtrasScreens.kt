package com.m3u.tv.royal

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.tv.material3.Text
import com.m3u.business.channel.royal.RoyalCatchUpUiState
import com.m3u.business.channel.royal.RoyalSearchUiState
import com.m3u.business.channel.royal.RoyalSportAndCategoryState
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
fun TvRoyalSearchScreen(
    state: RoyalSearchUiState,
    onQueryChange: (String) -> Unit,
    onOpenLiveChannel: (Channel) -> Unit,
    onOpenMovie: (Channel) -> Unit,
    onOpenSeries: (Channel) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(enabled = true, onBack = onBack)
    val backFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { backFocus.requestFocus() }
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
                modifier = Modifier.fillMaxWidth(),
            ) {
                RoyalXmlSurface(
                    drawableRes = RoyalFoundationR.drawable.circle_bg,
                    onClick = onBack,
                    focusRequester = backFocus,
                    semanticsLabel = stringResource(string.feat_royal_live_back),
                    modifier = Modifier.size(40.dp),
                ) { _, _ ->
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.image_back_icon),
                        contentDescription = stringResource(string.feat_royal_live_back),
                        modifier = Modifier.size(22.dp),
                    )
                }

                var searchFocused by remember { mutableStateOf(false) }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .royalXmlBackground(
                            drawableRes = RoyalFoundationR.drawable.search_bg_gold,
                            focused = searchFocused,
                        )
                        .padding(horizontal = 14.dp),
                ) {
                    BasicTextField(
                        value = state.query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = RoyalGoldColors.White,
                            fontSize = 15.sp,
                            fontFamily = RoyalFonts.Regular,
                        ),
                        cursorBrush = SolidColor(RoyalGoldColors.Yellow),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (state.query.isEmpty()) {
                                    Text(
                                        text = stringResource(string.feat_royal_search_placeholder),
                                        color = RoyalGoldColors.Gray,
                                        fontSize = 15.sp,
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
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.ic_search),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val hasResults = state.liveResults.isNotEmpty() ||
                state.movieResults.isNotEmpty() ||
                state.seriesResults.isNotEmpty()

            if (!hasResults) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = stringResource(string.feat_royal_search_empty),
                        color = RoyalGoldColors.Gray,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 16.sp,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    if (state.liveResults.isNotEmpty()) {
                        item {
                            TvSearchResultSection(
                                title = stringResource(string.feat_royal_search_live),
                                items = state.liveResults,
                                onSelect = onOpenLiveChannel,
                            )
                        }
                    }
                    if (state.movieResults.isNotEmpty()) {
                        item {
                            TvSearchResultSection(
                                title = stringResource(string.feat_royal_home_movies),
                                items = state.movieResults,
                                onSelect = onOpenMovie,
                            )
                        }
                    }
                    if (state.seriesResults.isNotEmpty()) {
                        item {
                            TvSearchResultSection(
                                title = stringResource(string.feat_royal_home_series),
                                items = state.seriesResults,
                                onSelect = onOpenSeries,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TvSearchResultSection(
    title: String,
    items: List<Channel>,
    onSelect: (Channel) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "$title (${items.size})",
            color = RoyalGoldColors.Gray,
            fontFamily = RoyalFonts.Regular,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(items, key = { it.id }) { item ->
                var focused by remember { mutableStateOf(false) }
                RoyalXmlSurface(
                    drawableRes = if (focused) {
                        RoyalFoundationR.drawable.search_focused_bg
                    } else {
                        RoyalFoundationR.drawable.search_item_bg
                    },
                    onClick = { onSelect(item) },
                    semanticsLabel = item.title,
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .width(200.dp)
                        .onFocusChanged { focused = it.isFocused },
                ) { _, _ ->
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = item.title,
                            color = RoyalGoldColors.White,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = item.category.ifBlank { "-" },
                            color = RoyalGoldColors.Gray,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TvRoyalCatchUpScreen(
    state: RoyalCatchUpUiState,
    onPlayLive: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(enabled = true, onBack = onBack)
    val backFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { backFocus.requestFocus() }
    }

    RoyalSplashBackdrop(
        useHomeBackground = false,
        scrimColor = RoyalGoldColors.Black50,
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Left 25% header/logo pane
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .weight(0.25f)
                    .fillMaxHeight()
                    .padding(18.dp),
            ) {
                RoyalXmlSurface(
                    drawableRes = RoyalFoundationR.drawable.circle_bg,
                    onClick = onBack,
                    focusRequester = backFocus,
                    semanticsLabel = stringResource(string.feat_royal_live_back),
                    modifier = Modifier.size(40.dp),
                ) { _, _ ->
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.image_back_icon),
                        contentDescription = stringResource(string.feat_royal_live_back),
                        modifier = Modifier.size(22.dp),
                    )
                }

                RoyalCrownLogo(
                    useAlternateLogo = false,
                    modifier = Modifier
                        .width(120.dp)
                        .height(48.dp),
                )

                Text(
                    text = stringResource(string.feat_royal_catchup_title),
                    color = RoyalGoldColors.Gray,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 14.sp,
                )
                Text(
                    text = state.channel?.title.orEmpty(),
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(RoyalGoldColors.Gray),
            )

            // Right 75% catch-up programme pane
            Box(
                modifier = Modifier
                    .weight(0.75f)
                    .fillMaxHeight()
                    .padding(24.dp),
            ) {
                val programme = state.currentProgramme
                if (programme != null) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .royalXmlBackground(RoyalFoundationR.drawable.item_channel_grid_bg_gold)
                            .padding(18.dp),
                    ) {
                        Text(
                            text = "${formatCatchUpClock(programme.start)} - ${formatCatchUpClock(programme.end)}",
                            color = RoyalGoldColors.Yellow,
                            fontFamily = RoyalFonts.Numbers,
                            fontSize = 14.sp,
                        )
                        Text(
                            text = programme.title,
                            color = RoyalGoldColors.White,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        if (programme.description.isNotBlank()) {
                            Text(
                                text = programme.description,
                                color = RoyalGoldColors.Gray,
                                fontFamily = RoyalFonts.Regular,
                                fontSize = 14.sp,
                            )
                        }
                        TvGoldActionButton(
                            label = stringResource(string.feat_royal_vod_play),
                            onClick = onPlayLive,
                            emphasized = true,
                            drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                            modifier = Modifier.width(180.dp),
                        )
                    }
                } else {
                    Text(
                        text = stringResource(string.feat_royal_catchup_empty),
                        color = RoyalGoldColors.Gray,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 16.sp,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun TvRoyalSportScreen(
    state: RoyalSportAndCategoryState,
    onOpenLive: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(enabled = true, onBack = onBack)
    val backFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { backFocus.requestFocus() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            RoyalXmlSurface(
                drawableRes = RoyalFoundationR.drawable.circle_bg,
                onClick = onBack,
                focusRequester = backFocus,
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
                text = stringResource(string.feat_royal_sport_title),
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            TvGoldActionButton(
                label = stringResource(string.feat_royal_home_live),
                onClick = onOpenLive,
                emphasized = true,
                drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                modifier = Modifier.width(160.dp),
            )
        }

        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = WebViewClient()
                    loadUrl(state.sportUrl)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
    }
}

private fun formatCatchUpClock(epochMillis: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epochMillis))
