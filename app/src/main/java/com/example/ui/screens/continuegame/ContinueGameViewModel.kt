package com.example.ui.screens.continuegame

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.SaveSlot
import com.example.data.repository.SaveRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ContinueUiState {
    data object Loading : ContinueUiState
    data object Empty : ContinueUiState
    data class Chronicles(val saves: List<SaveSlot>) : ContinueUiState
}

class ContinueGameViewModel(
    private val saveRepository: SaveRepository
) : ViewModel() {

    val uiState: StateFlow<ContinueUiState> = saveRepository.savedGames
        .map { saves ->
            if (saves.isEmpty()) {
                ContinueUiState.Empty
            } else {
                ContinueUiState.Chronicles(saves)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ContinueUiState.Loading
        )

    fun deleteSaveSlot(id: Long) {
        viewModelScope.launch {
            saveRepository.deleteSaveSlot(id)
        }
    }
}
