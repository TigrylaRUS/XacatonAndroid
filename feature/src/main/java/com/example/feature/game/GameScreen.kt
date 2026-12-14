package com.example.feature.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.engine.model.Direction
import com.example.engine.model.EngineState
import com.example.engine.model.GameStatus
import com.example.engine.model.WeaponType
import com.example.feature.game.engine.GameRenderer.drawGame
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    gameId: Long,
    onGameFinished: () -> Unit,
    viewModel: GameViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val bgColor = Color(0xFFFFF8E7)
    val textColor = Color(0xFF2D2D2D)

    LaunchedEffect(gameId) { viewModel.loadGame(gameId) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onPauseGame()
                Lifecycle.Event.ON_RESUME -> viewModel.onResumeGame()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = { Text("Игра", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onGameFinished) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = textColor
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = bgColor,
                    titleContentColor = textColor
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                uiState.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = textColor
                )
                uiState.errorMessage != null -> Text(
                    uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center).padding(24.dp)
                )
                uiState.engineState != null -> GameActive(
                    state = uiState.engineState!!,
                    onIntent = viewModel::onIntent,
                    onGameFinished = onGameFinished
                )
            }
        }
    }
}

@Composable
private fun GameActive(
    state: EngineState,
    onIntent: (GameIntent) -> Unit,
    onGameFinished: () -> Unit
) {
    val textColor = Color(0xFF2D2D2D)
    val scene = state.currentScene

    Column(Modifier.fillMaxSize()) {
        // ============== HUD (только иконки) ==============
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Левая часть: сцена + враги
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(
                    icon = "🎬",
                    text = "${state.sceneIndex + 1}/${state.totalScenes}",
                    color = textColor
                )
                Spacer(Modifier.width(12.dp))
                IconBadge(
                    icon = "👾",
                    text = "${state.killedEnemies}/${state.totalEnemies}",
                    color = textColor
                )
            }
            // Правая часть: HP, броня, оружие
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge("❤", "${state.player.hp}/${state.player.maxHp}", Color(0xFFEF476F))
                if (state.player.armor > 0) {
                    Spacer(Modifier.width(8.dp))
                    IconBadge("🛡", "${state.player.armor}", Color(0xFF00B4D8))
                }
                Spacer(Modifier.width(8.dp))
                IconBadge("🔫", playerWeaponLabel(state.player.weapon), textColor)
            }
        }

        // ============== ИГРОВОЕ ПОЛЕ ==============
        Box(
            Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp)
                .border(3.dp, textColor, RoundedCornerShape(16.dp))
                .background(Color(0xFF0F0F1A), RoundedCornerShape(16.dp))
        ) {
            Canvas(Modifier.fillMaxSize()) { drawGame(state) }

            // ============== Стартовый текст сцены в карточке ==============
            if (state.sceneIntroTimer > 0f && scene.sceneText.isNotBlank()) {
                val alpha = (state.sceneIntroTimer / 3f).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .padding(16.dp)
                            .border(3.dp, textColor, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF8E7).copy(alpha = alpha)
                        )
                    ) {
                        Text(
                            text = scene.sceneText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor.copy(alpha = alpha),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            }

            // ============== Overlay победы/поражения ==============
            if (state.status == GameStatus.WIN || state.status == GameStatus.LOSE) {
                Box(
                    Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        Modifier.padding(24.dp).border(3.dp, textColor, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E7))
                    ) {
                        Column(
                            Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                if (state.status == GameStatus.WIN) "🎉 Победа!" else "💥 Проигрыш",
                                fontSize = 28.sp, fontWeight = FontWeight.Black, color = textColor
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = onGameFinished,
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                                    .border(3.dp, textColor, RoundedCornerShape(12.dp)),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFF9C74F),
                                    contentColor = textColor
                                )
                            ) {
                                Text("Завершить", fontWeight = FontWeight.Black)
                            }
                            if (state.status == GameStatus.LOSE) {
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { onIntent(GameIntent.RestartScene) },
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                        .border(3.dp, textColor, RoundedCornerShape(12.dp)),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)
                                ) {
                                    Text("Заново", fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
            }
        }

        // ============== УПРАВЛЕНИЕ ==============
        Row(
            Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Джойстик (движение + прицел)
            VirtualJoystick2D(
                modifier = Modifier.size(140.dp),
                onMove = { dx, dy, aim -> onIntent(GameIntent.Move(dx, dy, aim)) }
            )

            // Кнопка «Действие» (взаимодействие)
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .background(Color(0xFF9B59B6), CircleShape)
                    .border(3.dp, textColor, CircleShape)
                    .pointerInput(Unit) {
                        detectTapGestures(onPress = { onIntent(GameIntent.Interact) })
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("E", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White)
            }

            // Кнопка выстрела / melee
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(
                        if (state.player.weapon == WeaponType.MELEE) Color(0xFF06D6A0)
                        else Color(0xFFEF476F),
                        CircleShape
                    )
                    .border(3.dp, textColor, CircleShape)
                    .pointerInput(Unit) {
                        detectTapGestures(onPress = { onIntent(GameIntent.Shoot) })
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (state.player.weapon == WeaponType.MELEE) "⚔" else "🔫",
                    fontSize = 34.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun IconBadge(icon: String, text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(icon, fontSize = 16.sp)
        Spacer(Modifier.width(4.dp))
        Text(text, fontWeight = FontWeight.Black, fontSize = 14.sp, color = color)
    }
}

@Composable
private fun VirtualJoystick2D(
    modifier: Modifier = Modifier,
    onMove: (Int, Int, Direction?) -> Unit
) {
    var drag by remember { mutableStateOf(Offset.Zero) }
    Box(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.15f), CircleShape)
            .border(3.dp, Color(0xFF2D2D2D).copy(alpha = 0.5f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDrag = { _, dragAmount ->
                        drag = Offset(
                            (drag.x + dragAmount.x).coerceIn(-55f, 55f),
                            (drag.y + dragAmount.y).coerceIn(-55f, 55f)
                        )
                        val nx = drag.x / 55f
                        val ny = drag.y / 55f
                        val ix = when { nx < -0.4f -> -1; nx > 0.4f -> 1; else -> 0 }
                        val iy = when { ny < -0.4f -> -1; ny > 0.4f -> 1; else -> 0 }
                        val aim = Direction.fromVector(nx, ny)
                        onMove(ix, iy, aim)
                    },
                    onDragEnd = { drag = Offset.Zero; onMove(0, 0, null) },
                    onDragCancel = { drag = Offset.Zero; onMove(0, 0, null) }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .offset { IntOffset(drag.x.roundToInt(), drag.y.roundToInt()) }
                .size(58.dp)
                .background(Color(0xFFF9C74F), CircleShape)
                .border(3.dp, Color(0xFF2D2D2D), CircleShape)
        )
    }
}

private fun playerWeaponLabel(weapon: WeaponType): String = when (weapon) {
    WeaponType.PISTOL -> "Пистолет"
    WeaponType.LASER -> "Лазер"
    WeaponType.MELEE -> "Меч"
    WeaponType.SHOTGUN -> "Дробовик"
}