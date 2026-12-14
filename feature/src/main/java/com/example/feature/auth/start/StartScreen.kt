package com.example.feature.auth.start

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun StartScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToCommunityGames: () -> Unit,
    viewModel: StartViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(key1 = uiState.navigation) {
        when (uiState.navigation) {
            StartNavigation.ToLogin -> {
                onNavigateToLogin()
                viewModel.onIntent(StartIntent.NavigationHandled)
            }
            StartNavigation.ToCommunityGames -> {
                onNavigateToCommunityGames()
                viewModel.onIntent(StartIntent.NavigationHandled)
            }
            null -> Unit
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}