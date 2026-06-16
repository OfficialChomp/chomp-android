package com.example.chomp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun ChompLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF90E4D4)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            val w = size.width
            val h = size.height
            val stroke = Stroke(width = 4f)
            val outline = Color(0xFF1F2937)

            // 1. Arms
            val armSize = Size(w * 0.15f, h * 0.08f)
            drawRoundRect(Color.White, Offset(w * 0.05f, h * 0.55f), armSize, CornerRadius(20f))
            drawRoundRect(outline, Offset(w * 0.05f, h * 0.55f), armSize, CornerRadius(20f), style = stroke)
            drawRoundRect(Color.White, Offset(w * 0.8f, h * 0.55f), armSize, CornerRadius(20f))
            drawRoundRect(outline, Offset(w * 0.8f, h * 0.55f), armSize, CornerRadius(20f), style = stroke)

            // 2. Legs
            val legSize = Size(w * 0.06f, h * 0.12f)
            drawRoundRect(Color.White, Offset(w * 0.4f, h * 0.85f), legSize, CornerRadius(10f))
            drawRoundRect(outline, Offset(w * 0.4f, h * 0.85f), legSize, CornerRadius(10f), style = stroke)
            drawRoundRect(Color.White, Offset(w * 0.54f, h * 0.85f), legSize, CornerRadius(10f))
            drawRoundRect(outline, Offset(w * 0.54f, h * 0.85f), legSize, CornerRadius(10f), style = stroke)

            // 3. Body
            val body = Path().apply {
                moveTo(w * 0.5f, h * 0.15f)
                quadraticBezierTo(w * 0.85f, h * 0.35f, w * 0.85f, h * 0.85f)
                quadraticBezierTo(w * 0.5f, h * 0.92f, w * 0.15f, h * 0.85f)
                quadraticBezierTo(w * 0.15f, h * 0.35f, w * 0.5f, h * 0.15f)
                close()
            }
            drawPath(body, Color.White)
            drawPath(body, outline, style = stroke)

            // 4. Bite / Chomp
            val bite = Path().apply {
                moveTo(w * 0.65f, h * 0.18f)
                quadraticBezierTo(w * 0.62f, h * 0.25f, w * 0.68f, h * 0.32f)
                quadraticBezierTo(w * 0.78f, h * 0.38f, w * 0.88f, h * 0.32f)
                lineTo(w * 0.85f, h * 0.25f)
                close()
            }
            drawPath(bite, Color(0xFFFB923C))
            drawPath(bite, outline, style = stroke)

            // 5. Nori
            drawRoundRect(outline, Offset(w * 0.32f, h * 0.72f), Size(w * 0.36f, h * 0.18f), CornerRadius(10f))

            // 6. Face
            drawCircle(outline, radius = 5f, center = Offset(w * 0.42f, h * 0.55f))
            drawCircle(outline, radius = 5f, center = Offset(w * 0.58f, h * 0.55f))
            val mouth = Path().apply {
                moveTo(w * 0.47f, h * 0.62f)
                quadraticBezierTo(w * 0.5f, h * 0.68f, w * 0.53f, h * 0.62f)
                close()
            }
            drawPath(mouth, outline)
            drawCircle(Color(0xFFFB923C).copy(alpha = 0.6f), radius = 6f, center = Offset(w * 0.36f, h * 0.58f))
            drawCircle(Color(0xFFFB923C).copy(alpha = 0.6f), radius = 6f, center = Offset(w * 0.64f, h * 0.58f))
        }
    }
}
