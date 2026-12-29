package com.example.ui.screens.loading

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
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
import com.example.ui.components.GildedDivider
import com.example.ui.theme.AgedSilver
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AstralGoldLight
import com.example.ui.theme.AstralTeal
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.LocalGameSettings
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentIvory

@Composable
fun LoadingScreen(
    viewModel: LoadingViewModel,
    onLoadingFinished: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isComplete) {
        if (uiState.isComplete) {
            onLoadingFinished()
        }
    }

    val phrases = listOf(
        stringResource(R.string.loading_phrase_1),
        stringResource(R.string.loading_phrase_2),
        stringResource(R.string.loading_phrase_3),
        stringResource(R.string.loading_phrase_4)
    )

    val infiniteTransition = rememberInfiniteTransition(label = "loading_anims")
    val bgBreath by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_breath"
    )
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rotation"
    )

    val animatedProgress by animateFloatAsState(
        targetValue = uiState.progress,
        animationSpec = tween(durationMillis = 120),
        label = "loading_progress"
    )

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_loading_landscape_bg)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("loading_screen")
    ) {
        AsyncImage(
            model = R.drawable.img_loading_landscape_bg,
            contentDescription = stringResource(R.string.loading_portal_cd),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = bgBreath
                    scaleY = bgBreath
                }
        )

        // Subtle dark gradient scrim preserving the sunset castle & traveler vista
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ObsidianVoid.copy(alpha = 0.62f),
                        0.28f to ObsidianVoid.copy(alpha = 0.14f),
                        0.64f to ObsidianVoid.copy(alpha = 0.25f),
                        1.0f to ObsidianVoid.copy(alpha = 0.90f)
                    )
                )
        )

        if (LocalGameSettings.current.astralParticlesEnabled) {
            AstralDustOverlay(particleCount = 16)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Upper-left title lockup tailored for widescreen sunset framing
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .padding(top = 6.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = stringResource(R.string.game_title_main),
                    style = MaterialTheme.typography.displayLarge.copy(
                        shadow = Shadow(
                            color = ObsidianVoid.copy(alpha = 0.85f),
                            offset = Offset(0f, 3f),
                            blurRadius = 12f
                        )
                    ),
                    color = AstralGoldLight,
                    textAlign = TextAlign.Start
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.game_subtitle),
                    style = MaterialTheme.typography.titleLarge.copy(
                        shadow = Shadow(
                            color = ObsidianVoid.copy(alpha = 0.9f),
                            offset = Offset(0f, 2f),
                            blurRadius = 8f
                        )
                    ),
                    color = ParchmentIvory,
                    textAlign = TextAlign.Start
                )
                Spacer(modifier = Modifier.height(10.dp))
                GildedDivider(modifier = Modifier.widthIn(max = 220.dp))
            }

            // Bottom landscape progress dock
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Discrete Rotating Runic Loader
                Canvas(
                    modifier = Modifier
                        .size(40.dp)
                        .padding(bottom = 2.dp)
                ) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension * 0.42f

                    drawCircle(
                        color = AntiqueBrass.copy(alpha = 0.4f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                    rotate(degrees = ringRotation, pivot = center) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(Color.Transparent, ImperialGold, AstralTeal)
                            ),
                            startAngle = 0f,
                            sweepAngle = 220f,
                            useCenter = false,
                            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    rotate(degrees = -ringRotation * 1.4f, pivot = center) {
                        drawCircle(
                            color = AstralTeal.copy(alpha = 0.75f),
                            radius = radius * 0.54f,
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }

                Spacer(modifier = Modifier.width(2.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        AnimatedContent(
                            targetState = phrases[uiState.phraseIndex],
                            transitionSpec = {
                                fadeIn(tween(420)) togetherWith fadeOut(tween(320))
                            },
                            modifier = Modifier.weight(1f),
                            label = "loading_phrase"
                        ) { phrase ->
                            Text(
                                text = phrase,
                                style = MaterialTheme.typography.titleLarge,
                                color = ParchmentIvory,
                                textAlign = TextAlign.Start
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Text(
                            text = "${(animatedProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = AstralGoldLight
                        )
                    }

                    // Gilded Progress Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(MidnightSlate.copy(alpha = 0.92f))
                            .border(1.dp, AntiqueBrass.copy(alpha = 0.75f), RoundedCornerShape(5.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            AntiqueBrass,
                                            ImperialGold,
                                            AstralGoldLight,
                                            AstralTeal
                                        )
                                    )
                                )
                        )
                    }

                    Text(
                        text = stringResource(R.string.loading_status_prefix),
                        style = MaterialTheme.typography.labelSmall,
                        color = AgedSilver
                    )
                }
            }
        }
    }
}
