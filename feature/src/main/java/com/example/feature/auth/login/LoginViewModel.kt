package com.example.feature.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.result.ValidationResult
import com.example.domain.usecases.auth.login.LoginUseCase
import com.example.domain.usecases.auth.login.ValidateLoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val validateLogin: ValidateLoginUseCase,
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.NicknameChanged -> {
                _uiState.update { it.copy(nickname = intent.value, errorMessage = null) }
            }
            is LoginIntent.PasswordChanged -> {
                _uiState.update { it.copy(password = intent.value, errorMessage = null) }
            }
            LoginIntent.Submit -> submit()
            LoginIntent.NavigateToRegistration -> {
                _uiState.update { it.copy(navigation = LoginNavigation.ToRegistration) }
            }
        }
    }

    private fun submit() {
        val state = _uiState.value

        // Вызываем наш UseCase вместо ручной проверки
        when (val result = validateLogin(state.nickname, state.password)) {
            is ValidationResult.Error -> {
                _uiState.update { it.copy(errorMessage = result.message) }
            }
            ValidationResult.Success -> {
                // Валидация пройдена — идем на сервер (пока имитация)
                performLogin()
            }
        }
    }

    private fun performLogin() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val state = _uiState.value

            // Вызов реального UseCase
            val result = loginUseCase(state.nickname, state.password)

            result.fold(
                onSuccess = { authResponse ->
                    // Сохраняем токен (позже сделаем SessionManager)
                    _uiState.update {
                        it.copy(isLoading = false, navigation = LoginNavigation.ToCommunityGames)
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "Ошибка сети")
                    }
                }
            )
        }
    }

    fun navigationHandled() {
        _uiState.update { it.copy(navigation = null) }
    }
}