package com.m3u.tv.royal

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ui.RoyalFonts
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalXmlSurface
import com.m3u.core.foundation.royal.ui.royalXmlBackground

@Composable
fun TvGoldActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    enabled: Boolean = true,
    focusRequester: FocusRequester? = null,
    @DrawableRes drawableRes: Int = RoyalFoundationR.drawable.btn_fav_bg_gold,
) {
    RoyalXmlSurface(
        drawableRes = drawableRes,
        onClick = onClick,
        enabled = enabled,
        selected = emphasized,
        focusRequester = focusRequester,
        treatPrimaryAsFocusedWhenUnfocused = drawableRes == RoyalFoundationR.drawable.btn_play_bg_gold,
        semanticsLabel = label,
        modifier = modifier.heightIn(min = 38.dp),
    ) { focused, _ ->
        val contentColor = when {
            !enabled -> RoyalGoldColors.Gray.copy(alpha = 0.6f)
            else -> RoyalGoldColors.White
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                text = label,
                color = contentColor,
                fontFamily = RoyalFonts.Regular,
                fontSize = 14.sp,
                fontWeight = if (focused || emphasized) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun TvGoldTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    monospace: Boolean = false,
) {
    var focused by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = RoyalGoldColors.Gray,
            fontFamily = RoyalFonts.Light,
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .royalXmlBackground(
                    drawableRes = RoyalFoundationR.drawable.item_edit_bg,
                    focused = focused,
                )
                .padding(horizontal = 10.dp, vertical = 9.dp),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                cursorBrush = SolidColor(RoyalGoldColors.Yellow),
                visualTransformation = if (isPassword) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
                textStyle = TextStyle(
                    color = RoyalGoldColors.Gray,
                    fontFamily = if (monospace) FontFamily.Monospace else RoyalFonts.Regular,
                    fontSize = 14.sp,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused },
            )
        }
    }
}
