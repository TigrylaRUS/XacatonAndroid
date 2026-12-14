package com.example.feature.game

import com.example.engine.model.EngineState

data class GameUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val engineState: EngineState? = null
)