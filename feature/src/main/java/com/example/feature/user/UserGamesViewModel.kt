package com.example.feature.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.repository.GameRepository
import com.example.domain.usecases.auth.common.GetNicknameUseCase
import com.example.domain.usecases.games.GetMyGamesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserGamesViewModel @Inject constructor(
    private val getMyGamesUseCase: GetMyGamesUseCase,
    private val getNicknameUseCase: GetNicknameUseCase,
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserGamesUiState())
    val uiState: StateFlow<UserGamesUiState> = _uiState.asStateFlow()

    private var currentUserNickname: String = ""

    init {
        loadNicknameAndGames()
    }

    fun onIntent(intent: UserGamesIntent) {
        when (intent) {
            UserGamesIntent.LoadGames -> loadMyGames()
        }
    }

    private fun loadNicknameAndGames() {
        viewModelScope.launch {
            currentUserNickname = getNicknameUseCase() ?: "unknown"
            loadMyGames()
        }
    }

    private fun loadMyGames() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = getMyGamesUseCase(currentUserNickname)
            result.fold(
                onSuccess = { games ->
                    _uiState.update { it.copy(isLoading = false, games = games) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage
                        )
                    }
                }
            )
        }
    }

    fun onPublishClick(gameId: Long) {
        if (currentUserNickname.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgressGameId = gameId, errorMessage = null) }
            gameRepository.publishGame(gameId, currentUserNickname).fold(
                onSuccess = {
                    _uiState.update { it.copy(actionInProgressGameId = null) }
                    loadMyGames()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            actionInProgressGameId = null,
                            errorMessage = error.localizedMessage
                        )
                    }
                }
            )
        }
    }

    fun onUnpublishClick(gameId: Long) {
        if (currentUserNickname.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgressGameId = gameId, errorMessage = null) }
            gameRepository.unpublishGame(gameId, currentUserNickname).fold(
                onSuccess = {
                    _uiState.update { it.copy(actionInProgressGameId = null) }
                    loadMyGames()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            actionInProgressGameId = null,
                            errorMessage = error.localizedMessage
                        )
                    }
                }
            )
        }
    }

    fun onDeleteClick(gameId: Long) {
        if (currentUserNickname.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgressGameId = gameId, errorMessage = null) }
            gameRepository.deleteGame(gameId, currentUserNickname).fold(
                onSuccess = {
                    _uiState.update { it.copy(actionInProgressGameId = null) }
                    loadMyGames()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            actionInProgressGameId = null,
                            errorMessage = error.localizedMessage
                        )
                    }
                }
            )
        }
    }
}