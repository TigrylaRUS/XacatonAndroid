package com.example.feature.community

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.domain.model.Game
import com.example.feature.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityGamesScreen(
    onGameClick: (Game) -> Unit,
    onNavigateToUserGames: () -> Unit,
    viewModel: CommunityGamesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val bgColor = Color(0xFFFFF8E7)
    val textColor = Color(0xFF2D2D2D)

    LaunchedEffect(Unit) {
        viewModel.onIntent(CommunityGamesIntent.LoadGames)
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = { Text("Общая витрина", fontWeight = FontWeight.Black, fontSize = 24.sp) },
                actions = {
                    TextButton(onClick = onNavigateToUserGames) {
                        Text("Мои игры", color = textColor, fontWeight = FontWeight.Bold)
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
            BackgroundGamepads(textColor)

            when {
                uiState.isLoading && uiState.games.isEmpty() -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center), color = textColor
                )
                uiState.errorMessage != null -> Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
                uiState.games.isEmpty() -> Text(
                    text = "Пока никто не опубликовал игры",
                    modifier = Modifier.align(Alignment.Center),
                    fontWeight = FontWeight.Bold
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(uiState.games, key = { it.id }) { game ->
                        CommunityGameCard(
                            game = game,
                            isLiked = game.id in uiState.likedGameIds,
                            onPlayClick = {
                                viewModel.onGamePlayClick(game)
                                onGameClick(game)
                            },
                            onLikeClick = { viewModel.onLikeClick(game.id) }
                        )
                    }
                }
            }
        }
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
fun CommunityGameCard(
    game: Game,
    isLiked: Boolean,
    onPlayClick: () -> Unit,
    onLikeClick: () -> Unit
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
                    modifier = Modifier.size(48.dp).border(2.dp, textColor, RoundedCornerShape(8.dp))
                        .background(badgeColor, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🎮", fontSize = 22.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(game.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = textColor)
                    Text("Автор: ${game.authorNickname}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = textColor.copy(alpha = 0.7f))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 2.dp, color = textColor.copy(alpha = 0.15f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Visibility, contentDescription = "Просмотры", tint = textColor.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${game.viewsCount}", fontWeight = FontWeight.Bold, color = textColor)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onLikeClick() }
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Лайки",
                        tint = if (isLiked) Color.Red else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${game.likesCount}", fontWeight = FontWeight.Bold, color = textColor)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onPlayClick,
                modifier = Modifier.fillMaxWidth().height(56.dp).border(3.dp, textColor, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF9C74F), contentColor = textColor)
            ) {
                Text("Играть", fontSize = 18.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}