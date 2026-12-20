package com.imran.tvos.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.imran.tvos.ui.theme.LocalImranPalette

/**
 * Memaparkan logo sebenar aplikasi daripada PackageManager Android.
 * Bitmap dihadkan kepada 96x96 px supaya penggunaan RAM kekal rendah pada Tanix TX6.
 */
@Composable
fun AppLogoIcon(
    drawable: Drawable?,
    label: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    cornerRadius: Dp = 12.dp
) {
    val palette = LocalImranPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    val imageBitmap = remember(drawable) {
        drawable?.let {
            runCatching { it.toBitmap(width = 96, height = 96).asImageBitmap() }.getOrNull()
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(palette.navy, shape)
            .border(1.dp, palette.borderSubtle, shape),
        contentAlignment = Alignment.Center
    ) {
        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap,
                contentDescription = "Logo $label",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val initial = label.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A"
            Text(
                text = initial,
                color = palette.accent,
                fontSize = (size.value * 0.44f).sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
