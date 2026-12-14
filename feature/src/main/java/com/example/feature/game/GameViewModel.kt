package com.example.feature.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.GameData
import com.example.domain.usecases.games.GetGameByIdUseCase
import com.example.engine.GameEngine
import com.example.engine.model.Direction
import com.example.engine.model.GameStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    private val getGameByIdUseCase: GetGameByIdUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var moveX = 0
    private var moveY = 0
    private var aimDir: Direction? = null
    private var gameData: GameData? = null
    private var loopJob: Job? = null

    fun loadGame(gameId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val game = getGameByIdUseCase(gameId).getOrThrow()
                val data = Json { ignoreUnknownKeys = true; isLenient = true }
                    .decodeFromString<GameData>(game.gameDataJson)

                if (data.scenes.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Игра пустая (нет сцен). Создайте новую игру."
                        )
                    }
                    return@launch
                }

                gameData = data
                val initialState = GameEngine.createInitialState(data)
                _uiState.update { it.copy(isLoading = false, engineState = initialState) }
                startGameLoop()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Ошибка: ${e.localizedMessage}")
                }
            }
        }
    }

    private fun startGameLoop() {
        loopJob?.cancel()
        loopJob = viewModelScope.launch {
            while (isActive) {
                val current = _uiState.value.engineState ?: break
                when (current.status) {
                    GameStatus.PLAYING -> {
                        val updated = GameEngine.update(current, moveX, moveY, aimDir)
                        _uiState.update { it.copy(engineState = updated) }
                    }
                    GameStatus.SCENE_COMPLETE -> {
                        val next = GameEngine.goToNextScene(current)
                        _uiState.update { it.copy(engineState = next) }
                    }
                    GameStatus.WIN, GameStatus.LOSE -> break
                    GameStatus.PAUSED -> {}
                }
                delay(16)
            }
        }
    }

    fun onIntent(intent: GameIntent) {
        when (intent) {
            is GameIntent.Move -> {
                moveX = intent.x.coerceIn(-1, 1)
                moveY = intent.y.coerceIn(-1, 1)
                aimDir = intent.aim
            }
            GameIntent.Shoot -> {
                val current = _uiState.value.engineState ?: return
                val updated = GameEngine.shootPlayer(current)
                _uiState.update { it.copy(engineState = updated) }
            }
            GameIntent.Interact -> {
                val current = _uiState.value.engineState ?: return
                val updated = GameEngine.interact(current)
                _uiState.update { it.copy(engineState = updated) }
            }
            GameIntent.RestartScene -> {
                val current = _uiState.value.engineState ?: return
                val restarted = GameEngine.restartScene(current)
                _uiState.update { it.copy(engineState = restarted) }
                startGameLoop()
            }
            GameIntent.RestartGame -> {
                val data = gameData ?: return
                moveX = 0
                moveY = 0
                aimDir = null
                val initialState = GameEngine.createInitialState(data)
                _uiState.update { it.copy(engineState = initialState) }
                startGameLoop()
            }
        }
    }

    fun onPauseGame() { loopJob?.cancel() }

    fun onResumeGame() {
        val current = _uiState.value.engineState
        if (current != null && current.status == GameStatus.PLAYING) startGameLoop()
    }

    override fun onCleared() {
        super.onCleared()
        loopJob?.cancel()
    }
}