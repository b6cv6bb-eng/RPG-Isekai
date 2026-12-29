package com.example.ui.screens.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.SaveRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class MainMenuUiState(
    val savedGamesCount: Int = 0
)

class MainMenuViewModel(
    saveRepository: SaveRepository
) : ViewModel() {
    val uiState: StateFlow<MainMenuUiState> = saveRepository.savedGamesCount
        .map { count -> MainMenuUiState(savedGamesCount = count) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MainMenuUiState()
        )
}
