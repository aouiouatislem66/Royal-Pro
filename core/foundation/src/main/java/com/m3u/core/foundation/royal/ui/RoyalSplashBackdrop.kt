package com.m3u.core.foundation.royal.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.m3u.core.foundation.R

@Composable
fun RoyalSplashBackdrop(
    modifier: Modifier = Modifier,
    useHomeBackground: Boolean = false,
    applyDimScrim: Boolean = false,
    scrimColor: Color = Color.Transparent,
    applySafeDrawingInsets: Boolean = true,
    contentScale: ContentScale = ContentScale.Crop,
    content: @Composable BoxScope.() -> Unit,
) {
    val backgroundRes = if (useHomeBackground) {
        R.drawable.background2_gold
    } else {
        R.drawable.winget2_gold
    }
    val resolvedScrim = when {
        scrimColor != Color.Transparent -> scrimColor
        applyDimScrim -> RoyalGoldColors.Black50
        else -> Color.Transparent
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RoyalGoldColors.ObsidianBg),
    ) {
        Image(
            painter = painterResource(id = backgroundRes),
            contentDescription = null,
            contentScale = contentScale,
            modifier = Modifier.fillMaxSize(),
        )
        if (resolvedScrim != Color.Transparent) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(resolvedScrim),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (applySafeDrawingInsets) {
                        Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                    } else {
                        Modifier
                    },
                ),
            content = content,
        )
    }
}
