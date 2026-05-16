package com.example.santepriceindexmicrofinancetool2

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.drawText

@Composable
fun SanteLogo(modifier: Modifier = Modifier) {
    val textMeasurer = rememberTextMeasurer()
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            val canvasSize = size.width
            val center = Offset(size.width / 2, size.height / 2)
            
            // 1. Smooth Gradient Ring (Green, Red, Blue)
            val gradientBrush = Brush.sweepGradient(
                colors = listOf(Color.Green, Color.Red, Color.Blue, Color.Green),
                center = center
            )
            drawCircle(
                brush = gradientBrush,
                radius = size.width / 2,
                style = Stroke(width = 8.dp.toPx())
            )

            // 2. Bar Chart (Left Side)
            val barWidth = 10.dp.toPx()
            val barSpacing = 4.dp.toPx()
            val startX = center.x - 60.dp.toPx()
            val startY = center.y + 20.dp.toPx()
            
            drawRect(Color.Green.copy(alpha = 0.7f), Offset(startX, startY - 20.dp.toPx()), Size(barWidth, 20.dp.toPx()))
            drawRect(Color.Green.copy(alpha = 0.8f), Offset(startX + barWidth + barSpacing, startY - 40.dp.toPx()), Size(barWidth, 40.dp.toPx()))
            drawRect(Color.Green, Offset(startX + (barWidth + barSpacing) * 2, startY - 60.dp.toPx()), Size(barWidth, 60.dp.toPx()))

            // 3. Upward Growth Arrow
            val arrowPath = Path().apply {
                moveTo(startX, startY - 10.dp.toPx())
                lineTo(startX + 60.dp.toPx(), startY - 70.dp.toPx())
                // Arrow Head
                relativeLineTo(-10.dp.toPx(), 0f)
                relativeMoveTo(10.dp.toPx(), 0f)
                relativeLineTo(0f, 10.dp.toPx())
            }
            drawPath(arrowPath, Color.Green, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

            // 4. Red Medical Finance Cross (Right Side)
            val crossSize = 30.dp.toPx()
            val crossCenter = Offset(center.x + 45.dp.toPx(), center.y - 30.dp.toPx())
            drawRect(Color.Red, Offset(crossCenter.x - crossSize/6, crossCenter.y - crossSize/2), Size(crossSize/3, crossSize))
            drawRect(Color.Red, Offset(crossCenter.x - crossSize/2, crossCenter.y - crossSize/6), Size(crossSize, crossSize/3))
            
            // Pulse Line (White)
            val pulsePath = Path().apply {
                moveTo(crossCenter.x - 20.dp.toPx(), crossCenter.y)
                lineTo(crossCenter.x - 5.dp.toPx(), crossCenter.y)
                lineTo(crossCenter.x, crossCenter.y - 15.dp.toPx())
                lineTo(crossCenter.x + 5.dp.toPx(), crossCenter.y + 15.dp.toPx())
                lineTo(crossCenter.x + 10.dp.toPx(), crossCenter.y)
                lineTo(crossCenter.x + 20.dp.toPx(), crossCenter.y)
            }
            drawPath(pulsePath, Color.White, style = Stroke(width = 2.dp.toPx()))

            // 5. Golden Coin (Center)
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFFD700), Color(0xFFB8860B))),
                radius = 25.dp.toPx(),
                center = center
            )
            drawCircle(Color.Black.copy(0.2f), radius = 25.dp.toPx(), center = center, style = Stroke(2.dp.toPx()))
            
            // Dollar Symbol in center of coin
            val dollarResult = textMeasurer.measure("$", TextStyle(color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp))
            drawText(dollarResult, topLeft = Offset(center.x - dollarResult.size.width/2, center.y - dollarResult.size.height/2))
        }
    }
}

@Composable
fun SanteBrandText() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("SANTÉ ", color = Color.Green, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
        Text("PRICE INDEX", color = Color(0xFF2196F3), fontWeight = FontWeight.Bold, fontSize = 28.sp)
    }
    Text("Micro Finance Tool", color = Color.Gray, fontSize = 12.sp, letterSpacing = 2.sp)
}
