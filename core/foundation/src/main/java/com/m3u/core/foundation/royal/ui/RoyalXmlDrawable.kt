package com.m3u.core.foundation.royal.ui

import android.R as AndroidR
import androidx.annotation.DrawableRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected as semanticsSelected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.zIndex
import kotlin.math.roundToInt

/**
 * Renders a native Android XML drawable (selector, shape, gradient, or layer-list)
 * with exact state fidelity and bounds clipping (so negative insets such as
 * `txt_button_bg_selected.xml` do not bleed outside the composable bounds).
 */
fun Modifier.royalXmlBackground(
    @DrawableRes drawableRes: Int,
    focused: Boolean = false,
    selected: Boolean = false,
    pressed: Boolean = false,
    enabled: Boolean = true,
): Modifier = composed {
    val context = LocalContext.current
    val drawable = remember(context, drawableRes) {
        AppCompatResources.getDrawable(context, drawableRes)?.mutate()
    }
    val stateSet = remember(focused, selected, pressed, enabled) {
        buildList {
            if (enabled) add(AndroidR.attr.state_enabled)
            if (focused) add(AndroidR.attr.state_focused)
            if (selected) add(AndroidR.attr.state_selected)
            if (pressed) add(AndroidR.attr.state_pressed)
        }.toIntArray()
    }
    this.drawBehind {
        val current = drawable ?: return@drawBehind
        val width = size.width.roundToInt()
        val height = size.height.roundToInt()
        if (width <= 0 || height <= 0) return@drawBehind
        current.state = stateSet
        current.setBounds(0, 0, width, height)
        val canvas = drawContext.canvas
        canvas.save()
        canvas.nativeCanvas.clipRect(0f, 0f, size.width, size.height)
        current.draw(canvas.nativeCanvas)
        canvas.restore()
    }
}

/**
 * Interactive container that draws strictly using the provided reference XML drawable
 * with zero invented fills, shadows, scaling, or extra borders.
 */
@Composable
fun RoyalXmlSurface(
    @DrawableRes drawableRes: Int,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    focusable: Boolean = onClick != null,
    focusRequester: FocusRequester? = null,
    focusZoomLevel: RoyalFocusZoomLevel = RoyalFocusZoomLevel.NONE,
    treatPrimaryAsFocusedWhenUnfocused: Boolean = false,
    semanticsLabel: String? = null,
    contentAlignment: Alignment = Alignment.Center,
    onFocus: () -> Unit = {},
    onKey: (KeyEvent) -> Boolean = { false },
    content: @Composable BoxScope.(focused: Boolean, pressed: Boolean) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var focused by remember { mutableStateOf(false) }

    val effectiveFocused = focused || (treatPrimaryAsFocusedWhenUnfocused && (pressed || selected))
    val uiProfile = LocalRoyalDeviceUiProfile.current
    val targetZoom = uiProfile.focusZoom.factorFor(focusZoomLevel, focused)
    val zoomScale by animateFloatAsState(
        targetValue = targetZoom,
        label = "royal_focus_zoom",
    )
    val zoomModifier = if (focusZoomLevel != RoyalFocusZoomLevel.NONE && uiProfile.focusZoom.enabled) {
        Modifier
            .zIndex(if (focused && targetZoom > 1.0f) 1f else 0f)
            .graphicsLayer {
                scaleX = zoomScale
                scaleY = zoomScale
            }
    } else {
        Modifier
    }

    val interactiveModifier = if (onClick != null && enabled) {
        Modifier
            .then(focusRequester?.let { Modifier.focusRequester(it) } ?: Modifier)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocus()
            }
            .onKeyEvent { event ->
                when {
                    onKey(event) -> true
                    event.type == KeyEventType.KeyUp && event.key.isRoyalConfirmKey() -> {
                        onClick()
                        true
                    }
                    else -> false
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = true,
                onClick = onClick,
            )
            .then(if (focusable) Modifier.focusable(interactionSource = interactionSource) else Modifier)
            .semantics {
                role = Role.Button
                if (selected) semanticsSelected = true
                if (!semanticsLabel.isNullOrBlank()) {
                    contentDescription = semanticsLabel
                }
            }
    } else if (focusable && enabled) {
        Modifier
            .then(focusRequester?.let { Modifier.focusRequester(it) } ?: Modifier)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocus()
            }
            .focusable(interactionSource = interactionSource)
    } else {
        Modifier
    }

    Box(
        contentAlignment = contentAlignment,
        modifier = modifier
            .then(zoomModifier)
            .then(interactiveModifier)
            .royalXmlBackground(
                drawableRes = drawableRes,
                focused = effectiveFocused,
                selected = selected,
                pressed = pressed,
                enabled = enabled,
            ),
    ) {
        content(effectiveFocused, pressed)
    }
}

private fun Key.isRoyalConfirmKey(): Boolean = this == Key.DirectionCenter ||
    this == Key.Enter ||
    this == Key.NumPadEnter
