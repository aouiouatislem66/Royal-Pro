package com.m3u.smartphone.ui.royal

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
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
fun SmartphoneRoyalSearchScreen(
    state: RoyalSearchUiState,
    onQueryChange: (String) -> Unit,
    onOpenLiveChannel: (Channel) -> Unit,
    onOpenMovie: (Channel) -> Unit,
    onOpenSeries: (Channel) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(enabled = true, onBack = onBack)

    RoyalSplashBackdrop(
        useHomeBackground = false,
        scrimColor = RoyalGoldColors.Black50,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                RoyalXmlSurface(
                    drawableRes = RoyalFoundationR.drawable.circle_bg,
                    onClick = onBack,
                    focusable = false,
                    semanticsLabel = stringResource(string.feat_royal_live_back),
                    modifier = Modifier.size(34.dp),
                ) { _, _ ->
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.image_back_icon),
                        contentDescription = stringResource(string.feat_royal_live_back),
                        modifier = Modifier.size(18.dp),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .royalXmlBackground(RoyalFoundationR.drawable.search_bg_gold)
                        .padding(horizontal = 12.dp),
                ) {
                    BasicTextField(
                        value = state.query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = RoyalGoldColors.White,
                            fontSize = 13.sp,
                            fontFamily = RoyalFonts.Regular,
                        ),
                        cursorBrush = SolidColor(RoyalGoldColors.Yellow),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (state.query.isEmpty()) {
                                    Text(
                                        text = stringResource(string.feat_royal_search_placeholder),
                                        color = RoyalGoldColors.Gray,
                                        fontFamily = RoyalFonts.Regular,
                                        fontSize = 13.sp,
                                    )
                                }
                                inner()
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.ic_search),
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val hasResults = state.liveResults.isNotEmpty() ||
                state.movieResults.isNotEmpty() ||
                state.seriesResults.isNotEmpty()

            if (!hasResults) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = stringResource(string.feat_royal_search_empty),
                        color = RoyalGoldColors.Gray,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 13.sp,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    if (state.liveResults.isNotEmpty()) {
                        item {
                            MobileSearchSection(
                                title = stringResource(string.feat_royal_search_live),
                                items = state.liveResults,
                                onSelect = onOpenLiveChannel,
                            )
                        }
                    }
                    if (state.movieResults.isNotEmpty()) {
                        item {
                            MobileSearchSection(
                                title = stringResource(string.feat_royal_home_movies),
                                items = state.movieResults,
                                onSelect = onOpenMovie,
                            )
                        }
                    }
                    if (state.seriesResults.isNotEmpty()) {
                        item {
                            MobileSearchSection(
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
private fun MobileSearchSection(
    title: String,
    items: List<Channel>,
    onSelect: (Channel) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "$title (${items.size})",
            color = RoyalGoldColors.Gray,
            fontFamily = RoyalFonts.Regular,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items, key = { it.id }) { item ->
                RoyalXmlSurface(
                    drawableRes = RoyalFoundationR.drawable.search_item_bg,
                    onClick = { onSelect(item) },
                    focusable = false,
                    semanticsLabel = item.title,
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier.width(160.dp),
                ) { _, _ ->
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = item.title,
                            color = RoyalGoldColors.White,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = item.category.ifBlank { "-" },
                            color = RoyalGoldColors.Gray,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = 11.sp,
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
fun SmartphoneRoyalCatchUpScreen(
    state: RoyalCatchUpUiState,
    onPlayLive: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(enabled = true, onBack = onBack)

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
                    .padding(14.dp),
            ) {
                RoyalXmlSurface(
                    drawableRes = RoyalFoundationR.drawable.circle_bg,
                    onClick = onBack,
                    focusable = false,
                    semanticsLabel = stringResource(string.feat_royal_live_back),
                    modifier = Modifier.size(34.dp),
                ) { _, _ ->
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.image_back_icon),
                        contentDescription = stringResource(string.feat_royal_live_back),
                        modifier = Modifier.size(18.dp),
                    )
                }

                RoyalCrownLogo(
                    useAlternateLogo = false,
                    modifier = Modifier
                        .width(92.dp)
                        .height(38.dp),
                )

                Text(
                    text = stringResource(string.feat_royal_catchup_title),
                    color = RoyalGoldColors.Gray,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 12.sp,
                )
                Text(
                    text = state.channel?.title.orEmpty(),
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 14.sp,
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

            Box(
                modifier = Modifier
                    .weight(0.75f)
                    .fillMaxHeight()
                    .padding(16.dp),
            ) {
                val programme = state.currentProgramme
                if (programme != null) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .royalXmlBackground(RoyalFoundationR.drawable.item_channel_grid_bg_gold)
                            .padding(14.dp),
                    ) {
                        Text(
                            text = "${formatMobileCatchUpClock(programme.start)} - ${formatMobileCatchUpClock(programme.end)}",
                            color = RoyalGoldColors.Yellow,
                            fontFamily = RoyalFonts.Numbers,
                            fontSize = 12.sp,
                        )
                        Text(
                            text = programme.title,
                            color = RoyalGoldColors.White,
                            fontFamily = RoyalFonts.Regular,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        if (programme.description.isNotBlank()) {
                            Text(
                                text = programme.description,
                                color = RoyalGoldColors.Gray,
                                fontFamily = RoyalFonts.Regular,
                                fontSize = 12.sp,
                            )
                        }
                        SmartphoneXmlButton(
                            label = stringResource(string.feat_royal_vod_play),
                            drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                            emphasized = true,
                            onClick = onPlayLive,
                        )
                    }
                } else {
                    Text(
                        text = stringResource(string.feat_royal_catchup_empty),
                        color = RoyalGoldColors.Gray,
                        fontFamily = RoyalFonts.Regular,
                        fontSize = 13.sp,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SmartphoneRoyalSportScreen(
    state: RoyalSportAndCategoryState,
    onOpenLive: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(enabled = true, onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            RoyalXmlSurface(
                drawableRes = RoyalFoundationR.drawable.circle_bg,
                onClick = onBack,
                focusable = false,
                semanticsLabel = stringResource(string.feat_royal_live_back),
                modifier = Modifier.size(34.dp),
            ) { _, _ ->
                Image(
                    painter = painterResource(id = RoyalFoundationR.drawable.image_back_icon),
                    contentDescription = stringResource(string.feat_royal_live_back),
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = stringResource(string.feat_royal_sport_title),
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            SmartphoneXmlButton(
                label = stringResource(string.feat_royal_home_live),
                drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                emphasized = true,
                onClick = onOpenLive,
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

private fun formatMobileCatchUpClock(epochMillis: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epochMillis))
