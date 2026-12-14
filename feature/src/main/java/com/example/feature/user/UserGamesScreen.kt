package com.example.feature.user

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.domain.model.Game
import com.example.feature.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserGamesScreen(
    onGameClick: (Game) -> Unit,
    onEditClick: (String) -> Unit,
    onCreateGameClick: () -> Unit,
    onNavigateToCommunity: () -> Unit,
    viewModel: UserGamesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val bgColor = Color(0xFFFFF8E7)
    val textColor = Color(0xFF2D2D2D)
    val accentColor = Color(0xFFF9C74F)

    var gameToDelete by remember { mutableStateOf<Game?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onIntent(UserGamesIntent.LoadGames)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = { Text("Мои игры", fontWeight = FontWeight.Black, fontSize = 24.sp) },
                navigationIcon = {
                    TextButton(onClick = onNavigateToCommunity) {
                        Text("< Назад", color = textColor, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = bgColor,
                    titleContentColor = textColor
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateGameClick,
                containerColor = accentColor,
                contentColor = textColor,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.border(3.dp, textColor, RoundedCornerShape(16.dp))
            ) {
                Text("+", fontSize = 28.sp, fontWeight = FontWeight.Black)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            BackgroundGamepads(textColor)

            when {
                uiState.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = textColor
                )
                uiState.errorMessage != null -> Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
                uiState.games.isEmpty() -> Text(
                    text = "Вы еще не создали ни одну игру",
                    modifier = Modifier.align(Alignment.Center),
                    fontWeight = FontWeight.Bold
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(uiState.games, key = { it.id }) { game ->
                        UserGameCard(
                            game = game,
                            isActionInProgress = uiState.actionInProgressGameId == game.id,
                            onPlayClick = { onGameClick(game) },
                            onEditClick = { onEditClick(game.gameDataJson) },
                            onPublishClick = { viewModel.onPublishClick(game.id) },
                            onUnpublishClick = { viewModel.onUnpublishClick(game.id) },
                            onDeleteClick = { gameToDelete = game }
                        )
                    }
                }
            }
        }
    }

    gameToDelete?.let { game ->
        AlertDialog(
            onDismissRequest = { gameToDelete = null },
            title = { Text("Удалить игру?", fontWeight = FontWeight.Black) },
            text = { Text("«${game.title}» будет удалена вместе с лайками. Это действие нельзя отменить.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onDeleteClick(game.id)
                        gameToDelete = null
                    }
                ) {
                    Text("Удалить", color = Color(0xFFEF476F), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { gameToDelete = null }) {
                    Text("Отмена", color = textColor, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun BackgroundGamepads(textColor: Color) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.gamecreate),
            contentDescription = null,
            modifier = Modifier.size(120.dp).align(Alignment.TopStart).offset(x = (-20).dp, y = 40.dp).rotate(15f).alpha(0.08f)
        )
        Image(
            painter = painterResource(id = R.drawable.gamecreate),
            contentDescription = null,
            modifier = Modifier.size(150.dp).align(Alignment.CenterEnd).offset(x = 30.dp, y = (-50).dp).rotate(-25f).alpha(0.06f)
        )
        Image(
            painter = painterResource(id = R.drawable.gamecreate),
            contentDescription = null,
            modifier = Modifier.size(100.dp).align(Alignment.BottomStart).offset(x = 40.dp, y = (-20).dp).rotate(45f).alpha(0.1f)
        )
    }
}

@Composable
fun UserGameCard(
    game: Game,
    isActionInProgress: Boolean,
    onPlayClick: () -> Unit,
    onEditClick: () -> Unit,
    onPublishClick: () -> Unit,
    onUnpublishClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val textColor = Color(0xFF2D2D2D)
    val badgeColors = listOf(Color(0xFFFFD166), Color(0xFF06D6A0), Color(0xFFEF476F), Color(0xFF118AB2))
    val badgeColor = badgeColors[game.id.toInt() % badgeColors.size]

    Card(
        modifier = Modifier.fillMaxWidth().border(2.dp, textColor, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(48.dp).border(2.dp, textColor, RoundedCornerShape(8.dp)).background(badgeColor, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🎮", fontSize = 22.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(game.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = textColor)
                    Text("Автор: ${game.authorNickname}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = textColor.copy(alpha = 0.7f))
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (game.isPublished) Color(0xFF06D6A0) else Color(0xFFEF476F),
                    modifier = Modifier.border(2.dp, textColor, RoundedCornerShape(8.dp))
                ) {
                    Text(
                        text = if (game.isPublished) "НА ВИТРИНЕ" else "ЧЕРНОВИК",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = textColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 2.dp, color = textColor.copy(alpha = 0.15f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Visibility, contentDescription = "Просмотры", tint = textColor.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${game.viewsCount}", fontWeight = FontWeight.Bold, color = textColor)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Favorite, contentDescription = "Лайки", tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${game.likesCount}", fontWeight = FontWeight.Bold, color = textColor)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onPlayClick,
                        enabled = !isActionInProgress,
                        modifier = Modifier.weight(1f).height(48.dp).border(3.dp, textColor, RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF9C74F), contentColor = textColor)
                    ) {
                        Text("Играть", fontWeight = FontWeight.Black)
                    }
                    OutlinedButton(
                        onClick = onEditClick,
                        enabled = !isActionInProgress,
                        modifier = Modifier.weight(1f).height(48.dp).border(3.dp, textColor, RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)
                    ) {
                        Text("Править", fontWeight = FontWeight.Black)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isActionInProgress) {
                        Box(modifier = Modifier.weight(1f).height(48.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = textColor)
                        }
                    } else {
                        if (game.isPublished) {
                            OutlinedButton(
                                onClick = onUnpublishClick,
                                modifier = Modifier.weight(1f).height(48.dp).border(3.dp, textColor, RoundedCornerShape(12.dp)),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)
                            ) {
                                Text("Снять", fontWeight = FontWeight.Black)
                            }
                        } else {
                            Button(
                                onClick = onPublishClick,
                                modifier = Modifier.weight(1f).height(48.dp).border(3.dp, textColor, RoundedCornerShape(12.dp)),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06D6A0), contentColor = textColor)
                            ) {
                                Text("Опубликовать", fontWeight = FontWeight.Black)
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = onDeleteClick,
                        enabled = !isActionInProgress,
                        modifier = Modifier.weight(1f).height(48.dp).border(3.dp, Color(0xFFEF476F), RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF476F))
                    ) {
                        Text("Удалить", fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}