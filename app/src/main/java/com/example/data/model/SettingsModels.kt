package com.example.data.model

data class GameSettings(
    val textScale: Float = 1.0f,
    val musicVolume: Float = 0.45f,
    val sfxVolume: Float = 0.70f,
    val hapticsEnabled: Boolean = true,
    val astralParticlesEnabled: Boolean = true,
    val highContrastPanels: Boolean = false
)
