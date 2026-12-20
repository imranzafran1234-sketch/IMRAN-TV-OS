package com.imran.tvos.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imran.tvos.ui.components.TvFocusCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class LightParticle(
    val xFrac: Float,
    val yFrac: Float,
    val radius: Float,
    val speed: Float,
    val color: Color
)

/**
 * IMRAN SMART TV — Cinematic Startup Animation (~4 saat, landskap 16:9).
 * Dimainkan hanya apabila aplikasi dilancarkan. Tidak mengubah animasi boot sistem Android 9.
 */
@Composable
fun BootScreen(onFinished: () -> Unit) {
    var skipped by remember { mutableStateOf(false) }

    val lineProgress = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.76f) }
    val poweredAlpha = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }

    val infinite = rememberInfiniteTransition(label = "cinemaLoop")
    val glowPulse by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )
    val particleDrift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particleDrift"
    )

    val particles = remember {
        listOf(
            LightParticle(0.22f, 0.68f, 4.5f, 1.0f, Color(0xFF38BDF8)),
            LightParticle(0.31f, 0.36f, 3.5f, 0.8f, Color(0xFFA855F7)),
            LightParticle(0.41f, 0.74f, 5f, 1.2f, Color(0xFF22D3EE)),
            LightParticle(0.49f, 0.25f, 3.5f, 0.9f, Color(0xFF818CF8)),
            LightParticle(0.58f, 0.70f, 4f, 1.1f, Color(0xFFC084FC)),
            LightParticle(0.67f, 0.34f, 4.5f, 0.75f, Color(0xFF38BDF8)),
            LightParticle(0.76f, 0.62f, 3.5f, 1.05f, Color(0xFF22D3EE)),
            LightParticle(0.81f, 0.40f, 4f, 0.95f, Color(0xFFA855F7)),
            LightParticle(0.27f, 0.50f, 3f, 0.7f, Color(0xFF93C5FD)),
            LightParticle(0.71f, 0.52f, 3f, 1.15f, Color(0xFFC084FC))
        )
    }

    LaunchedEffect(skipped) {
        if (skipped) {
            exitAlpha.animateTo(0f, tween(320))
            onFinished()
            return@LaunchedEffect
        }
        // Urutan sinematik: garisan neon -> logo zoom -> powered by -> transisi halus
        launch { lineProgress.animateTo(1f, tween(1300, easing = FastOutSlowInEasing)) }
        delay(450L)
        launch { logoAlpha.animateTo(1f, tween(1000, easing = FastOutSlowInEasing)) }
        launch { logoScale.animateTo(1f, tween(1150, easing = FastOutSlowInEasing)) }
        delay(1050L)
        launch { poweredAlpha.animateTo(1f, tween(850, easing = FastOutSlowInEasing)) }
        delay(1450L)
        exitAlpha.animateTo(0f, tween(450))
        onFinished()
    }

    val neonBlue = Color(0xFF38BDF8)
    val neonPurple = Color(0xFFA855F7)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(exitAlpha.value)
            .background(Color(0xFF020308))
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp &&
                    (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.Back)
                ) {
                    skipped = true
                    true
                } else {
                    false
                }
            }
    ) {
        // Partikel cahaya terapung ringan untuk Mali-T720
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Cahaya latar lembut biru-ungu
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        neonBlue.copy(alpha = 0.24f * glowPulse),
                        neonPurple.copy(alpha = 0.16f * glowPulse),
                        Color.Transparent
                    ),
                    center = Offset(w / 2f, h / 2f),
                    radius = w * 0.42f
                ),
                radius = w * 0.42f,
                center = Offset(w / 2f, h / 2f)
            )

            // Partikel terapung perlahan ke atas
            particles.forEach { p ->
                val driftY = ((particleDrift * p.speed) % 1f) * 90f
                val alpha = kotlin.math.sin(((particleDrift * p.speed) % 1f) * Math.PI).toFloat().coerceIn(0f, 1f)
                drawCircle(
                    color = p.color.copy(alpha = alpha * 0.85f),
                    radius = p.radius,
                    center = Offset(w * p.xFrac, h * p.yFrac - driftY)
                )
            }

            // Garisan cahaya biru & ungu memanjang keluar dari tengah
            val centerY = h * 0.36f
            val maxHalf = w * 0.38f * lineProgress.value
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, neonBlue, neonPurple)
                ),
                start = Offset(w / 2f - maxHalf, centerY),
                end = Offset(w / 2f, centerY),
                strokeWidth = 3f
            )
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(neonPurple, neonBlue, Color.Transparent)
                ),
                start = Offset(w / 2f, centerY),
                end = Offset(w / 2f + maxHalf, centerY),
                strokeWidth = 3f
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(logoAlpha.value)
                .scale(logoScale.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(listOf(neonBlue, neonPurple)),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .background(Color(0xD0060B1A), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "I",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        shadow = Shadow(
                            color = neonBlue.copy(alpha = glowPulse),
                            offset = Offset.Zero,
                            blurRadius = 26f
                        )
                    )
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "IMRAN SMART TV",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 6.sp,
                    shadow = Shadow(
                        color = neonBlue.copy(alpha = 0.72f * glowPulse),
                        offset = Offset.Zero,
                        blurRadius = 28f
                    )
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .width(260.dp)
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, neonBlue, neonPurple, Color.Transparent)
                        )
                    )
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "POWERED BY IMRAN AI",
                modifier = Modifier.alpha(poweredAlpha.value),
                color = Color(0xFFBAE6FD),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 4.sp
            )
        }

        // Butang Skip Animation mesra remote TV
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(32.dp)
        ) {
            TvFocusCard(
                onClick = { skipped = true },
                cornerRadius = 12.dp
            ) {
                Text(
                    text = "Skip Animation",
                    color = Color(0xFFE2E8F0),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }
    }
}
