package com.m3u.tv.royal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.StalkerPortalConfig
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalFonts
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.core.foundation.royal.ui.royalXmlBackground
import com.m3u.i18n.R.string

@Composable
fun TvStalkerPortalScreen(
    config: StalkerPortalConfig,
    onSwitchPlaylist: () -> Unit,
    onOpenHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primaryFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { primaryFocus.requestFocus() }
    }
    RoyalSplashBackdrop(
        useHomeBackground = false,
        scrimColor = RoyalGoldColors.Black50,
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 680.dp)
                .fillMaxWidth(0.76f)
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .padding(24.dp),
        ) {
            RoyalCrownLogo(modifier = Modifier.size(width = 100.dp, height = 60.dp))
            Text(
                text = stringResource(string.feat_splash_stalker_ready_title),
                color = RoyalGoldColors.Yellow,
                fontFamily = RoyalFonts.Regular,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(string.feat_splash_stalker_ready_desc),
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Light,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .royalXmlBackground(RoyalFoundationR.drawable.portal_bg_gold)
                    .padding(16.dp),
            ) {
                Text(
                    text = config.portalName,
                    color = RoyalGoldColors.Yellow,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(string.feat_splash_stalker_portal_url_value, config.portalUrl),
                    color = RoyalGoldColors.White,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                )
                Text(
                    text = stringResource(string.feat_splash_stalker_mac_value, config.macAddress),
                    color = RoyalGoldColors.Yellow,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_action_switch_playlist),
                    onClick = onSwitchPlaylist,
                    emphasized = true,
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    focusRequester = primaryFocus,
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_action_open_home),
                    onClick = onOpenHome,
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
