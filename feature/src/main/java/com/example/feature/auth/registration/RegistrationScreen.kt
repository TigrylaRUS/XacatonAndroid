package com.example.feature.auth.registration

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.feature.R
import com.example.feature.auth.login.drawWavyLines

@Composable
fun RegistrationScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToCommunityGames: () -> Unit,
    viewModel: RegistrationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.navigation) {
        when (uiState.navigation) {
            RegistrationNavigation.ToLogin -> {
                onNavigateToLogin()
                viewModel.navigationHandled()
            }
            RegistrationNavigation.ToCommunityGames -> {
                onNavigateToCommunityGames()
                viewModel.navigationHandled()
            }
            null -> Unit
        }
    }

    RegistrationContent(
        uiState = uiState,
        onIntent = viewModel::onIntent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegistrationContent(
    uiState: RegistrationUiState,
    onIntent: (RegistrationIntent) -> Unit
) {
    val bgColor = Color(0xFFFFF8E7)
    val textColor = Color(0xFF2D2D2D)
    val accentColor = Color(0xFF06D6A0) // Мятный для кнопки и линий

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        // 1. ЛИНИИ (под цвет кнопки)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawWavyLines(accentColor.copy(alpha = 0.15f), accentColor.copy(alpha = 0.15f), size.width, size.height)
        }

        // 2. ГЕЙМПАДЫ
        val scatteredIcons = listOf(
            Triple(Offset(0.1f, 0.15f), 80.dp, 15f),
            Triple(Offset(0.85f, 0.25f), 60.dp, -30f),
            Triple(Offset(0.15f, 0.85f), 70.dp, 45f),
            Triple(Offset(0.8f, 0.9f), 50.dp, -15f)
        )

        scatteredIcons.forEach { (offsetFraction, size, angle) ->
            Image(
                painter = painterResource(id = R.drawable.gamecreate),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.TopStart)
                    .offset(
                        x = (offsetFraction.x * 350).dp,
                        y = (offsetFraction.y * 700).dp
                    )
                    .size(size)
                    .rotate(angle)
                    .alpha(0.1f),
                contentScale = androidx.compose.ui.layout.ContentScale.Fit
            )
        }

        // 3. КОНТЕНТ
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // ... (текст "Регистрация", поля, кнопка — как было)
            Text(
                text = "Регистрация",
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                color = textColor,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            OutlinedTextField(
                value = uiState.nickname,
                onValueChange = { onIntent(RegistrationIntent.NicknameChanged(it)) },
                label = { Text("Никнейм") },
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, textColor, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = textColor,
                    unfocusedBorderColor = textColor.copy(alpha = 0.3f),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.password,
                onValueChange = { onIntent(RegistrationIntent.PasswordChanged(it)) },
                label = { Text("Пароль") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, textColor, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = textColor,
                    unfocusedBorderColor = textColor.copy(alpha = 0.3f),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.confirmPassword,
                onValueChange = { onIntent(RegistrationIntent.ConfirmPasswordChanged(it)) },
                label = { Text("Повторите пароль") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, textColor, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = textColor,
                    unfocusedBorderColor = textColor.copy(alpha = 0.3f),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { onIntent(RegistrationIntent.Submit) },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(3.dp, textColor, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = textColor
                )
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = textColor
                    )
                } else {
                    Text("Зарегистрироваться", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Уже есть аккаунт? Войти",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor.copy(alpha = 0.8f),
                modifier = Modifier.clickable { onIntent(RegistrationIntent.NavigateToLogin) }
            )
        }
    }
}