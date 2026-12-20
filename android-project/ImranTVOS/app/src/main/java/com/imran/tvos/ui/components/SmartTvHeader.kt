package com.imran.tvos.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imran.tvos.data.model.AnimationLevel
import com.imran.tvos.ui.theme.LocalImranPalette

/**
 * Tajuk rasmi tengah bahagian atas untuk semua halaman baharu IMRAN SMART TV V2.
 */
@Composable
fun SmartTvHeader(
    sectionLabel: String,
    subtitle: String? = null,
    animationLevel: AnimationLevel = AnimationLevel.SMOOTH,
    playSound: Boolean = true,
    onBack: () -> Unit,
    rightAction: @Composable (() -> Unit)? = null
) {
    val palette = LocalImranPalette.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Butang Kembali di kiri
            TvFocusCard(
                onClick = onBack,
                animationLevel = animationLevel,
                playSound = playSound,
                cornerRadius = 12.dp,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Text(
                    text = "← Kembali",
                    color = palette.accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }

            // Tajuk tengah rasmi IMRAN SMART TV
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "IMRAN SMART TV",
                    style = TextStyle(
                        color = palette.textPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp,
                        shadow = Shadow(
                            color = palette.accentBlue.copy(alpha = 0.7f),
                            offset = Offset(0f, 0f),
                            blurRadius = 18f
                        )
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = sectionLabel,
                    color = palette.accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp
                )
            }

            // Tindakan kanan pilihan
            if (rightAction != null) {
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rightAction()
                }
            } else {
                Spacer(modifier = Modifier.width(100.dp).align(Alignment.CenterEnd))
            }
        }

        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                color = palette.textSecondary,
                fontSize = 13.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}
