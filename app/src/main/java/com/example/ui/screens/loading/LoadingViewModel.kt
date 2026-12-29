package com.example.ui.screens.loading

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoadingUiState(
    val progress: Float = 0f,
    val phraseIndex: Int = 0,
    val isComplete: Boolean = false
)

class LoadingViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(LoadingUiState())
    val uiState: StateFlow<LoadingUiState> = _uiState.asStateFlow()

    init {
        startSynchronization()
    }

    private fun startSynchronization() {
        viewModelScope.launch {
            val totalSteps = 80
            for (step in 1..totalSteps) {
                delay(42L)
                val fraction = step / totalSteps.toFloat()
                val nextPhrase = when {
                    fraction < 0.28f -> 0
                    fraction < 0.56f -> 1
                    fraction < 0.84f -> 2
                    else -> 3
                }
                _uiState.update {
                    it.copy(
                        progress = fraction,
                        phraseIndex = nextPhrase,
                        isComplete = step == totalSteps
                    )
                }
            }
        }
    }
}
