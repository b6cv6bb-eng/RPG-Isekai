package com.example.data.repository

import android.content.Context
import com.example.data.model.GameSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "aethermark_settings",
        Context.MODE_PRIVATE
    )

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<GameSettings> = _settings.asStateFlow()

    private fun loadSettings(): GameSettings = GameSettings(
        textScale = prefs.getFloat(KEY_TEXT_SCALE, 1.0f).coerceIn(0.80f, 1.35f),
        musicVolume = prefs.getFloat(KEY_MUSIC_VOLUME, 0.45f).coerceIn(0f, 1f),
        sfxVolume = prefs.getFloat(KEY_SFX_VOLUME, 0.70f).coerceIn(0f, 1f),
        hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
        astralParticlesEnabled = prefs.getBoolean(KEY_PARTICLES, true),
        highContrastPanels = prefs.getBoolean(KEY_HIGH_CONTRAST, false)
    )

    fun updateTextScale(scale: Float) {
        val clamped = scale.coerceIn(0.80f, 1.35f)
        prefs.edit().putFloat(KEY_TEXT_SCALE, clamped).apply()
        _settings.update { it.copy(textScale = clamped) }
    }

    fun updateMusicVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        prefs.edit().putFloat(KEY_MUSIC_VOLUME, clamped).apply()
        _settings.update { it.copy(musicVolume = clamped) }
    }

    fun updateSfxVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        prefs.edit().putFloat(KEY_SFX_VOLUME, clamped).apply()
        _settings.update { it.copy(sfxVolume = clamped) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS, enabled).apply()
        _settings.update { it.copy(hapticsEnabled = enabled) }
    }

    fun setAstralParticlesEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PARTICLES, enabled).apply()
        _settings.update { it.copy(astralParticlesEnabled = enabled) }
    }

    fun setHighContrastPanels(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HIGH_CONTRAST, enabled).apply()
        _settings.update { it.copy(highContrastPanels = enabled) }
    }

    fun resetDefaults() {
        val defaults = GameSettings()
        prefs.edit()
            .putFloat(KEY_TEXT_SCALE, defaults.textScale)
            .putFloat(KEY_MUSIC_VOLUME, defaults.musicVolume)
            .putFloat(KEY_SFX_VOLUME, defaults.sfxVolume)
            .putBoolean(KEY_HAPTICS, defaults.hapticsEnabled)
            .putBoolean(KEY_PARTICLES, defaults.astralParticlesEnabled)
            .putBoolean(KEY_HIGH_CONTRAST, defaults.highContrastPanels)
            .apply()
        _settings.value = defaults
    }

    private companion object {
        const val KEY_TEXT_SCALE = "text_scale"
        const val KEY_MUSIC_VOLUME = "music_volume"
        const val KEY_SFX_VOLUME = "sfx_volume"
        const val KEY_HAPTICS = "haptics_enabled"
        const val KEY_PARTICLES = "astral_particles"
        const val KEY_HIGH_CONTRAST = "high_contrast"
    }
}
