package com.example.feature.auth.start

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.usecases.auth.common.CheckAuthUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StartViewModel @Inject constructor(
    private val checkAuthUseCase: CheckAuthUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(StartUiState())
    val uiState: StateFlow<StartUiState> = _uiState.asStateFlow()

    init {
        onIntent(StartIntent.CheckSession)
    }

    fun onIntent(intent: StartIntent) {
        when (intent) {
            StartIntent.CheckSession -> checkSession()
            StartIntent.NavigationHandled -> {
                _uiState.update { it.copy(navigation = null) }
            }
        }
    }

    private fun checkSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val isAuthorized = checkAuthUseCase()

            val destination = if (isAuthorized) {
                StartNavigation.ToCommunityGames
            } else {
                StartNavigation.ToLogin
            }

            _uiState.update {
                it.copy(isLoading = false, navigation = destination)
            }
        }
    }
}