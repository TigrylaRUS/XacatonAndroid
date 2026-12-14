package com.example.xakaton

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.domain.model.GameData
import com.example.feature.auth.login.LoginScreen
import com.example.feature.auth.registration.RegistrationScreen
import com.example.feature.auth.start.StartScreen
import com.example.feature.auth.welcome.WelcomeScreen
import com.example.feature.community.CommunityGamesScreen
import com.example.feature.create.CreateGameScreen
import com.example.feature.create.EditGameChoiceScreen
import com.example.feature.game.GameScreen
import com.example.feature.user.UserGamesScreen
import com.example.xakaton.ui.theme.XakatonTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.json.Json

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            XakatonTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "start"
                    ) {
                        // 1. Splash
                        composable("start") {
                            StartScreen(
                                onNavigateToLogin = {
                                    navController.navigate("welcome") {
                                        popUpTo("start") { inclusive = true }
                                    }
                                },
                                onNavigateToCommunityGames = {
                                    navController.navigate("community_games") {
                                        popUpTo("start") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 2. Welcome
                        composable("welcome") {
                            WelcomeScreen(
                                onNavigateToLogin = {
                                    navController.navigate("login") {
                                        popUpTo("welcome") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 3. Login
                        composable("login") {
                            LoginScreen(
                                onNavigateToRegistration = {
                                    navController.navigate("registration")
                                },
                                onNavigateToCommunityGames = {
                                    navController.navigate("community_games") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 4. Registration
                        composable("registration") {
                            RegistrationScreen(
                                onNavigateToLogin = {
                                    navController.popBackStack()
                                },
                                onNavigateToCommunityGames = {
                                    navController.navigate("community_games") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 5. Общая витрина
                        composable("community_games") {
                            CommunityGamesScreen(
                                onGameClick = { game ->
                                    navController.navigate("game/${game.id}")
                                },
                                onNavigateToUserGames = {
                                    navController.navigate("user_games")
                                }
                            )
                        }

                        // 6. Локальная витрина
                        composable("user_games") {
                            UserGamesScreen(
                                onGameClick = { game ->
                                    navController.navigate("game/${game.id}")
                                },
                                onEditClick = { json ->
                                    val encodedJson = android.net.Uri.encode(json)
                                    navController.navigate("edit_game/$encodedJson")
                                },
                                onCreateGameClick = {
                                    navController.navigate("create_game")
                                },
                                onNavigateToCommunity = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // 7. Создание игры
                        composable("create_game") {
                            CreateGameScreen(
                                onGameCreated = { navController.popBackStack() },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 8. Редактирование игры — экран выбора
                        composable("edit_game/{gameJson}") { backStackEntry ->
                            val gameJson = android.net.Uri.decode(
                                backStackEntry.arguments?.getString("gameJson") ?: ""
                            )
                            val encodedJson = android.net.Uri.encode(gameJson)

                            EditGameChoiceScreen(
                                onEditTheme = {
                                    navController.navigate("edit_game_theme/$encodedJson")
                                },
                                onEditHero = {
                                    navController.navigate("edit_game_hero/$encodedJson")
                                },
                                onEditGoal = {
                                    navController.navigate("edit_game_goal/$encodedJson")
                                },
                                onKeepCurrent = {
                                    navController.popBackStack()
                                },
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // 9. Редактирование темы
                        composable("edit_game_theme/{gameJson}") { backStackEntry ->
                            val gameJson = android.net.Uri.decode(
                                backStackEntry.arguments?.getString("gameJson") ?: ""
                            )
                            val gameData = parseGameData(gameJson)
                            CreateGameScreen(
                                onGameCreated = { navController.popBackStack() },
                                onBack = { navController.popBackStack() },
                                initialTheme = gameData?.theme,
                                initialHero = gameData?.scenes?.firstOrNull()?.playerSprite,
                                initialGoal = gameData?.scenes?.firstOrNull()?.objective
                            )
                        }

                        // 10. Редактирование героя
                        composable("edit_game_hero/{gameJson}") { backStackEntry ->
                            val gameJson = android.net.Uri.decode(
                                backStackEntry.arguments?.getString("gameJson") ?: ""
                            )
                            val gameData = parseGameData(gameJson)
                            CreateGameScreen(
                                onGameCreated = { navController.popBackStack() },
                                onBack = { navController.popBackStack() },
                                initialTheme = gameData?.theme,
                                initialHero = gameData?.scenes?.firstOrNull()?.playerSprite,
                                initialGoal = gameData?.scenes?.firstOrNull()?.objective
                            )
                        }

                        // 11. Редактирование цели
                        composable("edit_game_goal/{gameJson}") { backStackEntry ->
                            val gameJson = android.net.Uri.decode(
                                backStackEntry.arguments?.getString("gameJson") ?: ""
                            )
                            val gameData = parseGameData(gameJson)
                            CreateGameScreen(
                                onGameCreated = { navController.popBackStack() },
                                onBack = { navController.popBackStack() },
                                initialTheme = gameData?.theme,
                                initialHero = gameData?.scenes?.firstOrNull()?.playerSprite,
                                initialGoal = gameData?.scenes?.firstOrNull()?.objective
                            )
                        }

                        // 12. Игра
                        composable("game/{gameId}") { backStackEntry ->
                            val gameId = backStackEntry.arguments?.getString("gameId")?.toLongOrNull() ?: 0L
                            GameScreen(
                                gameId = gameId,
                                onGameFinished = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Парсит GameData из JSON (безопасно, с фолбэком на null).
     */
    private fun parseGameData(json: String): GameData? {
        return try {
            Json { ignoreUnknownKeys = true; isLenient = true }
                .decodeFromString<GameData>(json)
        } catch (e: Exception) {
            null
        }
    }
}