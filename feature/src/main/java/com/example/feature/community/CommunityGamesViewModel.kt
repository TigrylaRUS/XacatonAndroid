package com.example.feature.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Game
import com.example.domain.repository.GameRepository
import com.example.domain.usecases.auth.common.GetNicknameUseCase
import com.example.domain.usecases.games.GetCommunityGamesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommunityGamesViewModel @Inject constructor(
    private val getCommunityGamesUseCase: GetCommunityGamesUseCase,
    private val getNicknameUseCase: GetNicknameUseCase,
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CommunityGamesUiState())
    val uiState: StateFlow<CommunityGamesUiState> = _uiState.asStateFlow()

    private var currentUserNickname: String = ""

    init {
        loadNicknameAndGames()
    }

    private fun loadNicknameAndGames() {
        viewModelScope.launch {
            currentUserNickname = getNicknameUseCase() ?: "unknown"
            loadGames()
        }
    }

    fun onIntent(intent: CommunityGamesIntent) {
        when (intent) {
            CommunityGamesIntent.LoadGames -> loadGames()
        }
    }

    fun onLikeClick(gameId: Long) {
        if (currentUserNickname.isBlank()) return

        // 1. Оптимистичное обновление
        val isCurrentlyLiked = gameId in _uiState.value.likedGameIds
        val newLikedIds = if (isCurrentlyLiked) {
            _uiState.value.likedGameIds - gameId
        } else {
            _uiState.value.likedGameIds + gameId
        }
        val updatedGames = _uiState.value.games.map { game ->
            if (game.id == gameId) {
                val delta = if (isCurrentlyLiked) -1 else 1
                game.copy(
                    isLikedByMe = !isCurrentlyLiked,
                    likesCount = (game.likesCount + delta).coerceAtLeast(0)
                )
            } else game
        }
        _uiState.update { it.copy(games = updatedGames, likedGameIds = newLikedIds) }

        // 2. Отправляем на сервер
        viewModelScope.launch {
            val result = gameRepository.toggleLike(gameId, currentUserNickname)
            if (result.isFailure) {
                // Откат при ошибке
                loadGames()
            } else {
                // Синхронизация с сервером
                loadGames()
            }
        }
    }

    fun onGamePlayClick(game: Game) {
        viewModelScope.launch {
            gameRepository.incrementViews(game.id)
        }
    }

    private fun loadGames() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = getCommunityGamesUseCase(currentUserNickname)
            result.fold(
                onSuccess = { games ->
                    // Синхронизируем likedGameIds с сервером
                    val likedFromServer = games.filter { it.isLikedByMe }.map { it.id }.toSet()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            games = games.filter { g -> g.isPublished },
                            likedGameIds = likedFromServer
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.localizedMessage)
                    }
                }
            )
        }
    }
}