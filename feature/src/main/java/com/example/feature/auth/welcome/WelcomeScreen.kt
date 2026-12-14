package com.example.feature.auth.welcome

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.feature.R
import kotlin.math.sin

@Composable
fun WelcomeScreen(
    onNavigateToLogin: () -> Unit
) {
    val bgColor = Color(0xFFFFF8E7)
    val lineColor1 = Color(0xFFF9C74F)
    val lineColor2 = Color(0xFFF9844A)
    val textColor = Color(0xFF2D2D2D)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        // 1. ФОНОВЫЕ ЛИНИИ
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawWavyLines(lineColor1.copy(alpha = 0.3f), lineColor2.copy(alpha = 0.3f), size.width, size.height)
        }

        // 2. РАЗБРОСАННЫЕ КОПИИ ИКОНКИ (ФОН)
        // Координаты, размеры, углы поворота и прозрачность
        val scatteredIcons = listOf(
            Triple(Offset(0.1f, 0.2f), 80.dp, 15f),   // Слева сверху
            Triple(Offset(0.8f, 0.25f), 60.dp, -30f), // Справа сверху
            Triple(Offset(0.15f, 0.75f), 70.dp, 45f), // Слева снизу
            Triple(Offset(0.75f, 0.85f), 90.dp, -15f),// Справа снизу
            Triple(Offset(0.5f, 0.05f), 50.dp, 60f)   // По центру сверху
        )

        scatteredIcons.forEach { (offsetFraction, size, angle) ->
            Image(
                painter = painterResource(id = R.drawable.gamecreate),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.TopStart)
                    .offset(
                        x = (offsetFraction.x * 350).dp, // Примерный сдвиг по X
                        y = (offsetFraction.y * 700).dp  // Примерный сдвиг по Y
                    )
                    .size(size)
                    .rotate(angle)
                    .alpha(0.1f), // Прозрачность 10%
                contentScale = ContentScale.Fit
            )
        }

        // 3. КОНТЕНТ (ПО ЦЕНТРУ)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // ГЛАВНАЯ ИКОНКА (без прозрачности)
            Image(
                painter = painterResource(id = R.drawable.gamecreate),
                contentDescription = "Создать игру",
                modifier = Modifier
                    .size(160.dp)
                    .padding(bottom = 24.dp),
                contentScale = ContentScale.Fit
            )

            Text(
                text = "Твой\nгенератор игр",
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                color = textColor,
                lineHeight = 48.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Придумай, играй и делись\nс друзьями!",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                color = textColor.copy(alpha = 0.7f),
                lineHeight = 28.sp
            )

            Spacer(modifier = Modifier.height(64.dp))

            // КНОПКА-ПАПКА
            Box(
                modifier = Modifier
                    .width(260.dp)
                    .height(80.dp)
                    .clickable { onNavigateToLogin() }
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 16.dp)
                        .width(140.dp)
                        .height(24.dp)
                        .background(Color(0xFFFFE082), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                        .border(3.dp, textColor, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(64.dp)
                        .background(Color(0xFFFFE082), RoundedCornerShape(16.dp))
                        .border(3.dp, textColor, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Начать",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }
            }
        }
    }
}

// Волны
fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWavyLines(
    color1: Color,
    color2: Color,
    width: Float,
    height: Float
) {
    val strokeWidth = 70f
    val path1 = Path()
    path1.moveTo(-50f, height * 0.15f)
    for (x in 0..width.toInt() step 10) {
        val y = height * 0.15f + (x * 0.05f) + sin(x * 0.01f) * 60f
        path1.lineTo(x.toFloat(), y)
    }
    drawPath(path1, color1, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))

    val path2 = Path()
    path2.moveTo(-50f, height * 0.85f)
    for (x in 0..width.toInt() step 10) {
        val y = height * 0.85f - (x * 0.05f) + sin(x * 0.015f + 2f) * 50f
        path2.lineTo(x.toFloat(), y)
    }
    drawPath(path2, color2, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
}