package com.example.ucp2.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object NeuColors {
    val Background = Color(0xFFE0E5EC)
    val Light = Color(0xFFFFFFFF)
    val Dark = Color(0xFFA3B1C6)
    val TextPrimary = Color(0xFF44476A)
    val TextSecondary = Color(0xFF8A8FAE)
    val Accent = Color(0xFF4F8F5B)
    val Error = Color(0xFFD64545)
}

// Efek TIMBUL: bayangan gelap di kanan-bawah, bayangan terang di kiri-atas
fun Modifier.neuRaised(
    cornerRadius: Dp = 20.dp,
    elevation: Dp = 8.dp
): Modifier = this.drawBehind {
    val radius = cornerRadius.toPx()
    val offset = elevation.toPx()
    val blur = offset * 1.6f

    drawIntoCanvas { canvas ->
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            color = NeuColors.Background.toArgb()
        }
        paint.setShadowLayer(blur, offset, offset, NeuColors.Dark.toArgb())
        canvas.nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, radius, radius, paint)

        paint.setShadowLayer(blur, -offset, -offset, NeuColors.Light.toArgb())
        canvas.nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, radius, radius, paint)
    }
}

// Efek TENGGELAM (untuk kolom input dan tombol saat ditekan)
fun Modifier.neuInset(cornerRadius: Dp = 16.dp): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .background(NeuColors.Background, shape)
        .border(
            width = 2.dp,
            brush = Brush.linearGradient(colors = listOf(NeuColors.Dark, NeuColors.Light)),
            shape = shape
        )
}