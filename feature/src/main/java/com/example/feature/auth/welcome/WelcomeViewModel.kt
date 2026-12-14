package com.example.feature.auth.welcome

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class WelcomeViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(WelcomeUiState())
    val uiState: StateFlow<WelcomeUiState> = _uiState.asStateFlow()

    fun onIntent(intent: WelcomeIntent) {
        when (intent) {
            WelcomeIntent.NavigateToLogin -> {
                _uiState.update { it.copy(navigation = WelcomeNavigation.ToLogin) }
            }
            WelcomeIntent.NavigationHandled -> {
                _uiState.update { it.copy(navigation = null) }
            }
        }
    }
}