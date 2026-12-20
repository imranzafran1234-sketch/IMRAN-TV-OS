package com.imran.tvos.ui.components

import android.view.SoundEffectConstants
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.imran.tvos.data.model.AnimationLevel
import com.imran.tvos.ui.theme.LocalImranPalette

/**
 * Kad TV boleh fokus untuk alat kawalan jauh (D-pad + OK/Enter).
 * Setiap kali fokus berpindah (kiri/kanan/atas/bawah), bunyi navigasi dimainkan
 * dan kad membesar dengan jelas supaya pilihan sentiasa mudah dilihat.
 */
@Composable
fun TvFocusCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    animationLevel: AnimationLevel = AnimationLevel.SMOOTH,
    playSound: Boolean = true,
    content: @Composable BoxScope.(isFocused: Boolean) -> Unit
) {
    val palette = LocalImranPalette.current
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    var wasFocused by remember { mutableStateOf(false) }

    // Mainkan bunyi apabila fokus berpindah masuk ke kad/bahagian ini
    LaunchedEffect(isFocused) {
        if (isFocused && !wasFocused && playSound) {
            view.playSoundEffect(SoundEffectConstants.NAVIGATION_DOWN)
        }
        wasFocused = isFocused
    }

    val targetScale = when {
        !isFocused -> 1f
        animationLevel == AnimationLevel.SMOOTH -> 1.06f
        animationLevel == AnimationLevel.MINIMAL -> 1.03f
        else -> 1f
    }

    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = if (animationLevel == AnimationLevel.NONE) 0 else 170),
        label = "tvCardScale"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val borderColor = if (isFocused) palette.accent else palette.borderSubtle
    val borderWidth = if (isFocused) 2.5.dp else 1.dp
    val bgColor = if (isFocused) palette.surfaceElevated else palette.surface

    Box(
        modifier = modifier
            .zIndex(if (isFocused) 2f else 0f)
            .scale(scale)
            .clip(shape)
            .background(bgColor, shape)
            .border(BorderStroke(borderWidth, borderColor), shape)
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && playSound) {
                    when (event.key) {
                        Key.DirectionLeft -> view.playSoundEffect(SoundEffectConstants.NAVIGATION_LEFT)
                        Key.DirectionRight -> view.playSoundEffect(SoundEffectConstants.NAVIGATION_RIGHT)
                        Key.DirectionUp -> view.playSoundEffect(SoundEffectConstants.NAVIGATION_UP)
                        Key.DirectionDown -> view.playSoundEffect(SoundEffectConstants.NAVIGATION_DOWN)
                        else -> Unit
                    }
                }
                if (event.type == KeyEventType.KeyUp &&
                    (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter)
                ) {
                    if (playSound) view.playSoundEffect(SoundEffectConstants.CLICK)
                    onClick()
                    true
                } else {
                    false
                }
            }
            .clickable(interactionSource = interactionSource, indication = null) {
                if (playSound) view.playSoundEffect(SoundEffectConstants.CLICK)
                onClick()
            }
    ) {
        content(isFocused)
    }
}
