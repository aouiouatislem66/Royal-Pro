package com.m3u.smartphone.ui.royal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.StalkerPortalConfig
import com.m3u.core.foundation.royal.ui.LocalRoyalDeviceUiProfile
import com.m3u.core.foundation.royal.ui.RequestInitialTvFocus
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalFonts
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.core.foundation.royal.ui.royalXmlBackground
import com.m3u.i18n.R.string

@Composable
fun SmartphoneStalkerPortalScreen(
    config: StalkerPortalConfig,
    onSwitchPlaylist: () -> Unit,
    onOpenHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiProfile = LocalRoyalDeviceUiProfile.current
    val primaryFocus = remember { FocusRequester() }
    RequestInitialTvFocus(primaryFocus)

    RoyalSplashBackdrop(
        useHomeBackground = false,
        scrimColor = RoyalGoldColors.Black50,
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(uiProfile.screenPaddingH)
                .widthIn(max = if (uiProfile.isTv) 680.dp else 520.dp)
                .fillMaxWidth()
                .royalXmlBackground(RoyalFoundationR.drawable.round_dlg_bg_gold)
                .padding(if (uiProfile.isTv) 26.dp else 22.dp),
        ) {
            RoyalCrownLogo(modifier = Modifier.size(if (uiProfile.isTv) 84.dp else 64.dp))
            Text(
                text = stringResource(string.feat_splash_stalker_ready_title),
                color = RoyalGoldColors.Yellow,
                fontFamily = RoyalFonts.Regular,
                fontSize = uiProfile.titleTextSize,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(string.feat_splash_stalker_ready_desc),
                color = RoyalGoldColors.White,
                fontFamily = RoyalFonts.Regular,
                fontSize = uiProfile.bodyTextSize,
                textAlign = TextAlign.Center,
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .royalXmlBackground(RoyalFoundationR.drawable.portal_bg_gold)
                    .padding(14.dp),
            ) {
                Text(
                    text = config.portalName,
                    color = RoyalGoldColors.Yellow,
                    fontFamily = RoyalFonts.Regular,
                    fontSize = uiProfile.headingTextSize,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(string.feat_splash_stalker_portal_url_value, config.portalUrl),
                    color = RoyalGoldColors.White,
                    fontFamily = RoyalFonts.Numbers,
                    fontSize = uiProfile.captionTextSize,
                )
                Text(
                    text = stringResource(string.feat_splash_stalker_mac_value, config.macAddress),
                    color = RoyalGoldColors.GoldPrimary,
                    fontFamily = RoyalFonts.Numbers,
                    fontSize = uiProfile.captionTextSize,
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                SmartphoneXmlButton(
                    label = stringResource(string.feat_splash_action_switch_playlist),
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    emphasized = true,
                    focusRequester = primaryFocus,
                    onClick = onSwitchPlaylist,
                    modifier = Modifier.weight(1f),
                )
                SmartphoneXmlButton(
                    label = stringResource(string.feat_splash_action_open_home),
                    drawableRes = RoyalFoundationR.drawable.btn_fav_bg_gold,
                    onClick = onOpenHome,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
