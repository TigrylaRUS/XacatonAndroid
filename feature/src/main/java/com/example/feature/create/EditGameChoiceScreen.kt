package com.example.feature.create

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditGameChoiceScreen(
    onEditTheme: () -> Unit,
    onEditHero: () -> Unit,
    onEditGoal: () -> Unit,
    onKeepCurrent: () -> Unit,
    onBack: () -> Unit
) {
    val bgColor = Color(0xFFFFF8E7)
    val textColor = Color(0xFF2D2D2D)
    val accentColor = Color(0xFFF9C74F)

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = { Text("Редактировать игру", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("< Назад", color = textColor, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = bgColor,
                    titleContentColor = textColor
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Что хотите изменить?", fontSize = 24.sp, fontWeight = FontWeight.Black, color = textColor)
            Spacer(Modifier.height(24.dp))

            EditChoiceButton("Оставить текущие параметры", accentColor, textColor, onKeepCurrent)
            Spacer(Modifier.height(12.dp))
            EditChoiceButton("Изменить тему", Color(0xFF06D6A0), textColor, onEditTheme)
            Spacer(Modifier.height(12.dp))
            EditChoiceButton("Изменить героя", Color(0xFF118AB2), textColor, onEditHero)
            Spacer(Modifier.height(12.dp))
            EditChoiceButton("Изменить цель", Color(0xFFEF476F), textColor, onEditGoal)
        }
    }
}

@Composable
private fun EditChoiceButton(label: String, color: Color, textColor: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .border(3.dp, textColor, RoundedCornerShape(12.dp))
            .background(color, RoundedCornerShape(12.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 16.sp, fontWeight = FontWeight.Black, color = textColor)
    }
}