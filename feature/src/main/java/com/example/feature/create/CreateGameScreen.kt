package com.example.feature.create

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGameScreen(
    onGameCreated: () -> Unit,
    onBack: () -> Unit,
    initialTheme: String? = null,
    initialHero: String? = null,
    initialGoal: String? = null,
    viewModel: CreateGameViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val bgColor = Color(0xFFFFF8E7)
    val textColor = Color(0xFF2D2D2D)
    val accentColor = Color(0xFFF9C74F)

    // Предзаполнение при входе
    LaunchedEffect(initialTheme, initialHero, initialGoal) {
        if (initialTheme != null) viewModel.onIntent(CreateGameIntent.ThemeChanged(initialTheme))
        if (initialHero != null) viewModel.onIntent(CreateGameIntent.HeroChanged(initialHero))
        if (initialGoal != null) viewModel.onIntent(CreateGameIntent.GoalChanged(initialGoal))
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onGameCreated()
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = { Text("Создание игры", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    TextButton(onClick = {
                        if (uiState.currentStep > 0 && !uiState.isLoading) {
                            viewModel.onIntent(CreateGameIntent.PreviousStep)
                        } else if (!uiState.isLoading) {
                            onBack()
                        }
                    }) {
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
        Box(
            modifier = Modifier.fillMaxSize().padding(padding).imePadding()
        ) {
            if (uiState.isLoading) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize().padding(24.dp)
                ) {
                    CircularProgressIndicator(color = accentColor, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Нейросеть создает игру...", fontSize = 22.sp, fontWeight = FontWeight.Black, color = textColor)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Это займет 2-3 минуты.\nПожалуйста, не закрывайте приложение.", fontSize = 16.sp, color = textColor.copy(alpha = 0.7f), textAlign = TextAlign.Center)
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Шаг ${uiState.currentStep + 1} из 3", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(32.dp))

                    when (uiState.currentStep) {
                        0 -> StepTheme(uiState, viewModel)
                        1 -> StepHero(uiState, viewModel)
                        2 -> StepGoal(uiState, viewModel)
                    }

                    if (uiState.errorMessage != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(uiState.errorMessage!!, color = MaterialTheme.colorScheme.error, fontSize = 14.sp, textAlign = TextAlign.Center)
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = {
                            if (uiState.currentStep == 2) viewModel.onIntent(CreateGameIntent.Submit)
                            else viewModel.onIntent(CreateGameIntent.NextStep)
                        },
                        modifier = Modifier.fillMaxWidth().height(64.dp).border(3.dp, textColor, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = textColor)
                    ) {
                        Text(
                            text = if (uiState.currentStep == 2) "Создать игру" else "Далее",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun StepTheme(uiState: CreateGameUiState, viewModel: CreateGameViewModel) {
    val textColor = Color(0xFF2D2D2D)
    Text("О чем будет игра?", fontSize = 28.sp, fontWeight = FontWeight.Black, color = textColor, textAlign = TextAlign.Center)
    Spacer(modifier = Modifier.height(8.dp))
    Text("Например: Космос, Подводный мир, Замок дракона", fontSize = 14.sp, color = textColor.copy(alpha = 0.6f), textAlign = TextAlign.Center)
    Spacer(modifier = Modifier.height(24.dp))
    OutlinedTextField(
        value = uiState.theme,
        onValueChange = { viewModel.onIntent(CreateGameIntent.ThemeChanged(it)) },
        label = { Text("Тема игры") },
        modifier = Modifier.fillMaxWidth().border(2.dp, textColor, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = textColor,
            unfocusedBorderColor = textColor.copy(alpha = 0.3f),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        )
    )
}

@Composable
private fun StepHero(uiState: CreateGameUiState, viewModel: CreateGameViewModel) {
    val textColor = Color(0xFF2D2D2D)
    Text("Кто главный герой?", fontSize = 28.sp, fontWeight = FontWeight.Black, color = textColor, textAlign = TextAlign.Center)
    Spacer(modifier = Modifier.height(8.dp))
    Text("Например: Робот, Котенок, Смелый рыцарь", fontSize = 14.sp, color = textColor.copy(alpha = 0.6f), textAlign = TextAlign.Center)
    Spacer(modifier = Modifier.height(24.dp))
    OutlinedTextField(
        value = uiState.hero,
        onValueChange = { viewModel.onIntent(CreateGameIntent.HeroChanged(it)) },
        label = { Text("Имя или тип героя") },
        modifier = Modifier.fillMaxWidth().border(2.dp, textColor, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = textColor,
            unfocusedBorderColor = textColor.copy(alpha = 0.3f),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        )
    )
}

@Composable
private fun StepGoal(uiState: CreateGameUiState, viewModel: CreateGameViewModel) {
    val textColor = Color(0xFF2D2D2D)
    Text("Какая цель у героя?", fontSize = 28.sp, fontWeight = FontWeight.Black, color = textColor, textAlign = TextAlign.Center)
    Spacer(modifier = Modifier.height(8.dp))
    Text("Например: Найти клад, Спасти принцессу, Победить злодея", fontSize = 14.sp, color = textColor.copy(alpha = 0.6f), textAlign = TextAlign.Center)
    Spacer(modifier = Modifier.height(24.dp))
    OutlinedTextField(
        value = uiState.goal,
        onValueChange = { viewModel.onIntent(CreateGameIntent.GoalChanged(it)) },
        label = { Text("Цель") },
        modifier = Modifier.fillMaxWidth().border(2.dp, textColor, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = textColor,
            unfocusedBorderColor = textColor.copy(alpha = 0.3f),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        )
    )
}