package com.example.feature.auth.registration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.result.ValidationResult
import com.example.domain.usecases.auth.registration.RegistrationUseCase
import com.example.domain.usecases.auth.registration.ValidateRegistrationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val validateRegistration: ValidateRegistrationUseCase,
    private val registrationUseCase: RegistrationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState: StateFlow<RegistrationUiState> = _uiState.asStateFlow()

    fun onIntent(intent: RegistrationIntent) {
        when (intent) {
            is RegistrationIntent.NicknameChanged -> {
                _uiState.update { it.copy(nickname = intent.value, errorMessage = null) }
            }
            is RegistrationIntent.PasswordChanged -> {
                _uiState.update { it.copy(password = intent.value, errorMessage = null) }
            }
            is RegistrationIntent.ConfirmPasswordChanged -> {
                _uiState.update { it.copy(confirmPassword = intent.value, errorMessage = null) }
            }
            RegistrationIntent.Submit -> submit()
            RegistrationIntent.NavigateToLogin -> {
                _uiState.update { it.copy(navigation = RegistrationNavigation.ToLogin) }
            }
        }
    }

    private fun submit() {
        val state = _uiState.value

        // Вызываем наш UseCase вместо ручных if-ов
        when (val result = validateRegistration(
            nickname = state.nickname,
            password = state.password,
            confirmPassword = state.confirmPassword
        )) {
            is ValidationResult.Error -> {
                // Если ошибка — показываем её на UI
                _uiState.update { it.copy(errorMessage = result.message) }
            }
            ValidationResult.Success -> {
                // Если всё ок — идем на сервер (пока имитация)
                performRegistration()
            }
        }
    }

    private fun performRegistration() {
        // Защита от спама: если уже идет загрузка, игнорируем повторный вызов
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val state = _uiState.value

            // Токен сохранится автоматически внутри AuthorizationRepositoryImpl
            val result = registrationUseCase(state.nickname, state.password)

            result.fold(
                onSuccess = {
                    // Успех: убираем лоадер и переводим на общую витрину
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            navigation = RegistrationNavigation.ToCommunityGames
                        )
                    }
                },
                onFailure = { error ->
                    // Ошибка: убираем лоадер и показываем сообщение
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            // Используем localizedMessage или дефолтный текст
                            errorMessage = error.localizedMessage ?: "Ошибка сети. Попробуйте позже"
                        )
                    }
                }
            )
        }
    }

    fun navigationHandled() {
        _uiState.update { it.copy(navigation = null) }
    }
}