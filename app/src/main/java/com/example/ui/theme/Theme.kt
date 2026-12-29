package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.data.model.GameSettings

private val AethermarkDarkColorScheme = darkColorScheme(
    primary = ImperialGold,
    onPrimary = ObsidianVoid,
    primaryContainer = AntiqueBrass,
    onPrimaryContainer = ParchmentIvory,
    secondary = AstralTeal,
    onSecondary = ObsidianVoid,
    secondaryContainer = DeepManaTeal,
    onSecondaryContainer = ParchmentIvory,
    tertiary = CrimsonWax,
    onTertiary = ParchmentIvory,
    tertiaryContainer = DeepCrimsonContainer,
    onTertiaryContainer = ParchmentIvory,
    background = ObsidianVoid,
    onBackground = ParchmentIvory,
    surface = MidnightSlate,
    onSurface = ParchmentIvory,
    surfaceVariant = RunicSlate,
    onSurfaceVariant = AgedSilver,
    surfaceContainerLow = MidnightSlate,
    surfaceContainer = RunicSlate,
    surfaceContainerHigh = ElevatedBronzeSlate,
    outline = AntiqueBrass,
    outlineVariant = BrassHairline,
    error = CrimsonWax,
    onError = ParchmentIvory,
    errorContainer = DeepCrimsonContainer,
    onErrorContainer = ParchmentIvory
)

val AethermarkShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
)

val LocalGameSettings = staticCompositionLocalOf { GameSettings() }

@Composable
fun AethermarkTheme(
    settings: GameSettings = GameSettings(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalGameSettings provides settings) {
        MaterialTheme(
            colorScheme = AethermarkDarkColorScheme,
            typography = createScaledTypography(settings.textScale),
            shapes = AethermarkShapes,
            content = content
        )
    }
}
