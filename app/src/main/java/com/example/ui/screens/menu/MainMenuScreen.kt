package com.example.ui.screens.menu

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.AstralDustOverlay
import com.example.ui.components.FantasyActionButton
import com.example.ui.components.FantasyButtonVariant
import com.example.ui.components.GildedDivider
import com.example.ui.components.OrnatePanel
import com.example.ui.components.RunicCrestEmblem
import com.example.ui.theme.AgedSilver
import com.example.ui.theme.AstralGoldLight
import com.example.ui.theme.LocalGameSettings
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MutedAsh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentIvory

@Composable
fun MainMenuScreen(
    viewModel: MainMenuViewModel,
    onStartGame: () -> Unit,
    onContinueGame: () -> Unit,
    onOpenTutorial: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = LocalGameSettings.current
    val haptics = LocalHapticFeedback.current

    val withFeedback: (() -> Unit) -> () -> Unit = { action ->
        {
            if (settings.hapticsEnabled) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            action()
        }
    }

    val revealAlpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        revealAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
        )
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_citadel_menu_bg)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("main_menu_screen")
    ) {
        AsyncImage(
            model = R.drawable.img_citadel_menu_bg,
            contentDescription = stringResource(R.string.menu_bg_cd),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ObsidianVoid.copy(alpha = 0.72f),
                        0.40f to ObsidianVoid.copy(alpha = 0.34f),
                        0.72f to ObsidianVoid.copy(alpha = 0.78f),
                        1.0f to ObsidianVoid.copy(alpha = 0.96f)
                    )
                )
        )

        if (settings.astralParticlesEnabled) {
            AstralDustOverlay(particleCount = 16)
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout)
        ) {
            val isWideScreen = maxWidth >= 540.dp

            if (isWideScreen) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                        .graphicsLayer { alpha = revealAlpha.value },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    TitleLockup(
                        modifier = Modifier.weight(0.95f),
                        centered = false
                    )
                    MenuActionsColumn(
                        savedGamesCount = uiState.savedGamesCount,
                        onStartGame = withFeedback(onStartGame),
                        onContinueGame = withFeedback(onContinueGame),
                        onOpenTutorial = withFeedback(onOpenTutorial),
                        onOpenSettings = withFeedback(onOpenSettings),
                        modifier = Modifier
                            .widthIn(max = 360.dp)
                            .weight(1.05f)
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .graphicsLayer { alpha = revealAlpha.value },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    TitleLockup(
                        modifier = Modifier.fillMaxWidth(),
                        centered = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    MenuActionsColumn(
                        savedGamesCount = uiState.savedGamesCount,
                        onStartGame = withFeedback(onStartGame),
                        onContinueGame = withFeedback(onContinueGame),
                        onOpenTutorial = withFeedback(onOpenTutorial),
                        onOpenSettings = withFeedback(onOpenSettings),
                        modifier = Modifier.widthIn(max = 400.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TitleLockup(
    modifier: Modifier = Modifier,
    centered: Boolean
) {
    val alignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    val textAlign = if (centered) TextAlign.Center else TextAlign.Start

    Column(
        modifier = modifier,
        horizontalAlignment = alignment
    ) {
        RunicCrestEmblem(modifier = Modifier.size(40.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.game_title_main),
            style = MaterialTheme.typography.displayLarge,
            color = AstralGoldLight,
            textAlign = textAlign
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.game_subtitle),
            style = MaterialTheme.typography.headlineSmall,
            color = ParchmentIvory,
            textAlign = textAlign
        )
        Spacer(modifier = Modifier.height(8.dp))
        GildedDivider(modifier = Modifier.widthIn(max = 220.dp))
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.game_tagline),
            style = MaterialTheme.typography.titleLarge,
            color = AgedSilver,
            textAlign = textAlign,
            modifier = Modifier.widthIn(max = 320.dp)
        )
    }
}

@Composable
private fun MenuActionsColumn(
    savedGamesCount: Int,
    onStartGame: () -> Unit,
    onContinueGame: () -> Unit,
    onOpenTutorial: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OrnatePanel(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MidnightSlate.copy(alpha = 0.86f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FantasyActionButton(
                    text = stringResource(R.string.menu_start_game),
                    subtitle = stringResource(R.string.menu_start_game_sub),
                    leadingIcon = Icons.Filled.AutoAwesome,
                    variant = FantasyButtonVariant.PRIMARY_GOLD,
                    onClick = onStartGame,
                    testTag = "start_game_button",
                    modifier = Modifier.fillMaxWidth()
                )

                FantasyActionButton(
                    text = stringResource(R.string.menu_continue_game),
                    subtitle = stringResource(R.string.menu_continue_game_sub),
                    leadingIcon = Icons.Filled.HistoryEdu,
                    trailingBadge = if (savedGamesCount > 0) "$savedGamesCount" else null,
                    variant = FantasyButtonVariant.SECONDARY_RUNIC,
                    onClick = onContinueGame,
                    testTag = "continue_game_button",
                    modifier = Modifier.fillMaxWidth()
                )

                FantasyActionButton(
                    text = stringResource(R.string.menu_tutorial),
                    subtitle = stringResource(R.string.menu_tutorial_sub),
                    leadingIcon = Icons.AutoMirrored.Filled.MenuBook,
                    variant = FantasyButtonVariant.SUBTLE_GHOST,
                    onClick = onOpenTutorial,
                    testTag = "tutorial_button",
                    modifier = Modifier.fillMaxWidth()
                )

                FantasyActionButton(
                    text = stringResource(R.string.menu_settings),
                    subtitle = stringResource(R.string.menu_settings_sub),
                    leadingIcon = Icons.Filled.Settings,
                    variant = FantasyButtonVariant.SUBTLE_GHOST,
                    onClick = onOpenSettings,
                    testTag = "settings_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.menu_stage_footer),
            style = MaterialTheme.typography.labelSmall,
            color = MutedAsh,
            textAlign = TextAlign.Center
        )
    }
}
