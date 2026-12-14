package com.example.feature.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.repository.GameRepository
import com.example.domain.usecases.auth.common.GetNicknameUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateGameViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val getNicknameUseCase: GetNicknameUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateGameUiState())
    val uiState: StateFlow<CreateGameUiState> = _uiState.asStateFlow()

    private var currentUserNickname: String = ""

    init {
        viewModelScope.launch {
            currentUserNickname = getNicknameUseCase() ?: "unknown"
        }
    }

    fun onIntent(intent: CreateGameIntent) {
        when (intent) {
            is CreateGameIntent.ThemeChanged -> {
                _uiState.update { it.copy(theme = intent.value, errorMessage = null) }
            }
            is CreateGameIntent.HeroChanged -> {
                _uiState.update { it.copy(hero = intent.value, errorMessage = null) }
            }
            is CreateGameIntent.GoalChanged -> {
                _uiState.update { it.copy(goal = intent.value, errorMessage = null) }
            }
            CreateGameIntent.NextStep -> {
                val state = _uiState.value
                if (state.currentStep == 0 && state.theme.isBlank()) {
                    _uiState.update { it.copy(errorMessage = "Введи тему") }
                } else if (state.currentStep == 1 && state.hero.isBlank()) {
                    _uiState.update { it.copy(errorMessage = "Введи героя") }
                } else {
                    _uiState.update { it.copy(currentStep = state.currentStep + 1, errorMessage = null) }
                }
            }
            CreateGameIntent.PreviousStep -> {
                _uiState.update {
                    it.copy(currentStep = (it.currentStep - 1).coerceAtLeast(0), errorMessage = null)
                }
            }
            CreateGameIntent.Submit -> generateGame()
        }
    }

    private fun generateGame() {
        val state = _uiState.value
        if (state.goal.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Введи цель") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = gameRepository.generateGame(
                theme = state.theme,
                hero = state.hero,
                goal = state.goal,
                author = currentUserNickname
            )

            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                },
                onFailure = { error ->
                    // Если бэкенд вернул 400 (модерация не прошла)
                    val msg = if (error.message?.contains("400") == true) {
                        "Нейросеть посчитала текст неподходящим. Попробуй другие слова."
                    } else {
                        error.localizedMessage ?: "Ошибка генерации"
                    }
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            )
        }
    }
}