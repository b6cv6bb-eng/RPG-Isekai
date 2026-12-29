package com.example.ui.screens.settings

import androidx.lifecycle.ViewModel
import com.example.audio.GameAudioManager
import com.example.data.model.GameSettings
import com.example.data.repository.SettingsRepository
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val audioManager: GameAudioManager
) : ViewModel() {

    val settings: StateFlow<GameSettings> = settingsRepository.settings

    fun updateTextScale(scale: Float) {
        settingsRepository.updateTextScale(scale)
    }

    fun updateMusicVolume(volume: Float) {
        settingsRepository.updateMusicVolume(volume)
        audioManager.setMusicVolume(volume)
    }

    fun updateSfxVolume(volume: Float) {
        settingsRepository.updateSfxVolume(volume)
        audioManager.setSfxVolume(volume)
    }

    fun testSound() {
        audioManager.playUiClick(isConfirm = true)
    }

    fun setHapticsEnabled(enabled: Boolean) {
        settingsRepository.setHapticsEnabled(enabled)
    }

    fun setAstralParticlesEnabled(enabled: Boolean) {
        settingsRepository.setAstralParticlesEnabled(enabled)
    }

    fun setHighContrastPanels(enabled: Boolean) {
        settingsRepository.setHighContrastPanels(enabled)
    }

    fun resetDefaults() {
        settingsRepository.resetDefaults()
        val current = settingsRepository.settings.value
        audioManager.setMusicVolume(current.musicVolume)
        audioManager.setSfxVolume(current.sfxVolume)
    }
}
