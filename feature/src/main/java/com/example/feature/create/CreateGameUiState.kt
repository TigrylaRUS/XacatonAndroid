package com.example.feature.create

data class CreateGameUiState(
    val theme: String = "",
    val hero: String = "",
    val goal: String = "",
    val currentStep: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)