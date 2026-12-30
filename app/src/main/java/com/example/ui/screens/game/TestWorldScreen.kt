package com.example.ui.screens.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.game.ActiveDialogueState
import com.example.game.DialogueChoice
import com.example.game.DialogueExpression
import com.example.game.DialogueSpeaker
import com.example.game.TestWorldUiState
import com.example.game.TestWorldViewModel
import com.example.ui.components.ChibiWorldRenderer
import com.example.ui.components.DetailedProtagonistPortrait
import com.example.ui.components.DetailedSelenePortrait
import com.example.ui.components.ProtagonistPortrait
import com.example.ui.theme.AgedSilver
import com.example.ui.theme.AstralGoldLight
import com.example.ui.theme.AstralTeal
import com.example.ui.theme.BrassHairline
import com.example.ui.theme.CrimsonWax
import com.example.ui.theme.DeepManaTeal
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentIvory
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun TestWorldScreen(
    viewModel: TestWorldViewModel,
    onExitTestMode: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var joystickActive by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "world_ambient")
    val ambientTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI * 4.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_time"
    )

    val needsSimulationTick = joystickActive ||
        uiState.isMoving ||
        uiState.attackAnimSec > 0f ||
        uiState.attackCooldownSec > 0f ||
        uiState.castAnimSec > 0f ||
        uiState.magicCooldownSec > 0f ||
        uiState.dummyHitFlashSec > 0f ||
        uiState.projectiles.isNotEmpty() ||
        uiState.bursts.isNotEmpty() ||
        uiState.floatingNumbers.isNotEmpty() ||
        uiState.statusHint != null ||
        (uiState.hasMagic && uiState.mp < uiState.maxMp) ||
        (uiState.activeDialogue != null && !uiState.activeDialogue!!.isTextComplete)

    LaunchedEffect(needsSimulationTick) {
        if (!needsSimulationTick) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now
            viewModel.stepSimulation(dt)
        }
    }

    BackHandler {
        if (uiState.activeDialogue != null) {
            viewModel.closeDialogue()
        } else {
            onExitTestMode()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A3521))
            .testTag("test_world_screen")
    ) {
        // 1. Lush 2.5D Chibi Meadow Canvas
        ChibiWorldRenderer(
            state = uiState,
            ambientTime = ambientTime,
            modifier = Modifier
                .fillMaxSize()
                .testTag("test_world_canvas")
        )

        // 2. Top HUD Bar (Hero stats + Test Mode pill + Exit button)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            HeroStatusHud(
                state = uiState,
                modifier = Modifier.align(Alignment.TopStart)
            )

            // Exit Test Mode top-right compact icon button
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(
                        onClickLabel = stringResource(R.string.test_world_exit),
                        onClick = onExitTestMode
                    )
                    .testTag("test_world_back_button"),
                shape = CircleShape,
                color = MidnightSlate.copy(alpha = 0.84f),
                border = BorderStroke(1.2.dp, ImperialGold.copy(alpha = 0.7f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.test_world_exit),
                        tint = AstralGoldLight,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Status / Feedback Toast
            AnimatedVisibility(
                visible = uiState.statusHint != null && uiState.activeDialogue == null,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(200)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ObsidianVoid.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.8f))
                ) {
                    Text(
                        text = uiState.statusHint.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = AstralGoldLight,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }

            // 3. Gameplay Controls (hidden cleanly when Dialogue Overlay is active)
            if (uiState.activeDialogue == null) {
                // Bottom-Left: Virtual Analog Joystick
                VirtualAnalogJoystick(
                    onInputChange = { dx, dy, active ->
                        joystickActive = active
                        viewModel.setJoystickInput(dx, dy)
                    },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 8.dp, bottom = 6.dp)
                        .testTag("analog_joystick")
                )

                // Bottom-Right: RPG Action Cluster (Wildcard Action + Attack + Conditional Magic)
                CombatAndActionCluster(
                    state = uiState,
                    onWildcardAction = viewModel::triggerWildcardAction,
                    onAttack = viewModel::triggerMeleeAttack,
                    onCastMagic = viewModel::triggerMagicCast,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 6.dp, bottom = 6.dp)
                )
            }
        }

        // 4. Visual Novel Dialogue Overlay with Detailed Corner Portraits & Choices
        uiState.activeDialogue?.let { activeDialogue ->
            DialogueOverlay(
                state = uiState,
                dialogue = activeDialogue,
                onTapAdvance = viewModel::advanceDialogueByTap,
                onSelectChoice = viewModel::selectDialogueChoice,
                onCloseDialogue = viewModel::closeDialogue
            )
        }
    }
}

@Composable
private fun HeroStatusHud(
    state: TestWorldUiState,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.widthIn(max = 285.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF2B221D).copy(alpha = 0.88f),
        border = BorderStroke(1.6.dp, Color(0xFFD5A96A))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            ProtagonistPortrait(
                protagonist = state.protagonist,
                size = 44.dp,
                isCircular = true
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = state.protagonist.firstName.ifBlank { "Viajante" },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = AstralGoldLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // HP bar with heart icon (inspired by cozy RPG HUD)
                HudStatBar(
                    icon = Icons.Filled.Favorite,
                    iconTint = Color(0xFFE95C5C),
                    label = "HP",
                    value = state.hp,
                    max = state.maxHp,
                    fillBrush = Brush.horizontalGradient(listOf(Color(0xFF3EA846), Color(0xFF72CF56)))
                )
                // MP bar with astral spark (shown when character has magic unlocked)
                if (state.hasMagic) {
                    HudStatBar(
                        icon = Icons.Filled.Bolt,
                        iconTint = Color(0xFF5ADDF0),
                        label = "MP",
                        value = state.mp,
                        max = state.maxMp,
                        fillBrush = Brush.horizontalGradient(listOf(Color(0xFF2196AE), Color(0xFF60E4F5)))
                    )
                }
                Text(
                    text = stringResource(R.string.test_world_zone_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFE2CCA9),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun HudStatBar(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: Int,
    max: Int,
    fillBrush: Brush
) {
    val fraction = (value.toFloat() / max.coerceAtLeast(1)).coerceIn(0f, 1f)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = "$label $value",
            style = MaterialTheme.typography.labelSmall,
            color = ParchmentIvory,
            modifier = Modifier.width(44.dp)
        )
        Box(
            modifier = Modifier
                .width(102.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF1D1613))
                .border(0.8.dp, Color(0xFF9C7B52), RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .background(fillBrush)
            )
        }
    }
}

@Composable
private fun VirtualAnalogJoystick(
    onInputChange: (dx: Float, dy: Float, active: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var radiusPx by remember { mutableStateOf(1f) }

    Box(
        modifier = modifier
            .size(126.dp)
            .onSizeChanged { radiusPx = (it.width * 0.36f).coerceAtLeast(1f) }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val center = Offset(size.width * 0.5f, size.height * 0.5f)
                    fun updateFromPos(pos: Offset) {
                        val delta = pos - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > radiusPx) {
                            delta * (radiusPx / dist)
                        } else {
                            delta
                        }
                        knobOffset = clamped
                        onInputChange(clamped.x / radiusPx, clamped.y / radiusPx, true)
                    }
                    updateFromPos(down.position)
                    drag(down.id) { change ->
                        change.consume()
                        updateFromPos(change.position)
                    }
                    knobOffset = Offset.Zero
                    onInputChange(0f, 0f, false)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Outer astral directional ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width * 0.5f, size.height * 0.5f)
            val r = size.minDimension * 0.46f
            drawCircle(
                color = ObsidianVoid.copy(alpha = 0.56f),
                radius = r,
                center = c
            )
            drawCircle(
                color = ImperialGold.copy(alpha = 0.48f),
                radius = r,
                center = c,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = BrassHairline.copy(alpha = 0.4f),
                radius = r * 0.55f,
                center = c,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        // Draggable thumb knob
        Box(
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(AstralGoldLight.copy(alpha = 0.92f), ImperialGold, Color(0xFF7D5D25))
                    )
                )
                .border(1.5.dp, ParchmentIvory.copy(alpha = 0.85f), CircleShape)
        )
    }
}

@Composable
private fun CombatAndActionCluster(
    state: TestWorldUiState,
    onWildcardAction: () -> Unit,
    onAttack: () -> Unit,
    onCastMagic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nearby = state.nearbyInteractable
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Conditional Magic Button — strictly shown only when protagonist has magic!
        if (state.hasMagic) {
            RpgCircleActionButton(
                label = stringResource(R.string.test_world_action_magic),
                subLabel = "12 MP",
                fillBrush = Brush.verticalGradient(listOf(Color(0xFF287D8A), DeepManaTeal)),
                borderColor = if (state.mp >= 12) AstralTeal else BrassHairline,
                onClick = onCastMagic,
                sizeDp = 62,
                testTag = "magic_button",
                iconContent = {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = stringResource(R.string.test_world_action_magic),
                        tint = if (state.mp >= 12) Color(0xFFBDFBFF) else AgedSilver,
                        modifier = Modifier.size(24.dp)
                    )
                }
            )
        }

        // Attack (Sword) Button
        RpgCircleActionButton(
            label = stringResource(R.string.test_world_action_attack),
            subLabel = null,
            fillBrush = Brush.verticalGradient(listOf(Color(0xFF8E2F3A), Color(0xFF511922))),
            borderColor = ImperialGold,
            onClick = onAttack,
            sizeDp = 66,
            testTag = "attack_button",
            iconContent = {
                SwordVectorIcon(modifier = Modifier.size(26.dp))
            }
        )

        // Wildcard Action ("Coringa") Button — talks to NPCs, reads signs, inspects objects
        val actionHighlighted = nearby != null
        RpgCircleActionButton(
            label = nearby?.actionLabel ?: stringResource(R.string.test_world_action_wildcard),
            subLabel = if (actionHighlighted) "Ação" else null,
            fillBrush = if (actionHighlighted) {
                Brush.verticalGradient(listOf(ImperialGold, Color(0xFF8B6923)))
            } else {
                Brush.verticalGradient(listOf(MidnightSlate.copy(alpha = 0.92f), ObsidianVoid.copy(alpha = 0.92f)))
            },
            borderColor = if (actionHighlighted) AstralGoldLight else BrassHairline,
            labelColor = if (actionHighlighted) ObsidianVoid else ParchmentIvory,
            onClick = onWildcardAction,
            sizeDp = 74,
            testTag = "action_wildcard_button",
            iconContent = {
                val icon: ImageVector = if (actionHighlighted) {
                    Icons.Filled.ChatBubbleOutline
                } else {
                    Icons.Filled.TouchApp
                }
                Icon(
                    imageVector = icon,
                    contentDescription = nearby?.actionLabel ?: stringResource(R.string.test_world_action_wildcard),
                    tint = if (actionHighlighted) ObsidianVoid else AstralGoldLight,
                    modifier = Modifier.size(28.dp)
                )
            }
        )
    }
}

@Composable
private fun RpgCircleActionButton(
    label: String,
    subLabel: String?,
    fillBrush: Brush,
    borderColor: Color,
    onClick: () -> Unit,
    sizeDp: Int,
    testTag: String,
    labelColor: Color = ParchmentIvory,
    iconContent: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .clickable(onClickLabel = label, onClick = onClick)
                .testTag(testTag),
            shape = CircleShape,
            color = Color.Transparent,
            border = BorderStroke(2.dp, borderColor),
            shadowElevation = 6.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(fillBrush),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    iconContent()
                    if (subLabel != null) {
                        Text(
                            text = subLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = labelColor
                        )
                    }
                }
            }
        }
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = ObsidianVoid.copy(alpha = 0.78f)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = AstralGoldLight,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun SwordVectorIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Blade
        val blade = Path().apply {
            moveTo(w * 0.85f, h * 0.12f)
            lineTo(w * 0.72f, h * 0.40f)
            lineTo(w * 0.36f, h * 0.76f)
            lineTo(w * 0.24f, h * 0.64f)
            lineTo(w * 0.60f, h * 0.28f)
            close()
        }
        drawPath(blade, color = ParchmentIvory)
        // Guard & hilt
        drawLine(
            color = AstralGoldLight,
            start = Offset(w * 0.20f, h * 0.56f),
            end = Offset(w * 0.44f, h * 0.80f),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFFD5A96A),
            start = Offset(w * 0.30f, h * 0.70f),
            end = Offset(w * 0.14f, h * 0.86f),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun DialogueOverlay(
    state: TestWorldUiState,
    dialogue: ActiveDialogueState,
    onTapAdvance: () -> Unit,
    onSelectChoice: (DialogueChoice) -> Unit,
    onCloseDialogue: () -> Unit
) {
    val node = dialogue.node
    val isHeroSpeaking = node.speaker == DialogueSpeaker.PROTAGONIST
    val isSeleneSpeaking = node.speaker == DialogueSpeaker.NPC_SELENE
    val isSignOrDummyWithoutSelene = node.id == "signpost_read" || node.id == "dummy_inspect"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.44f))
            .pointerInput(onTapAdvance) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val up = waitForUpOrCancellation()
                    if (up != null && !up.isConsumed) {
                        val dx = up.position.x - down.position.x
                        val dy = up.position.y - down.position.y
                        if (hypot(dx, dy) < 32f) {
                            onTapAdvance()
                        }
                    }
                }
            }
            .semantics {
                onClick(label = "Avançar diálogo") {
                    onTapAdvance()
                    true
                }
            }
            .testTag("dialogue_tap_area")
    ) {
        // Detailed Corner Half-Body Portraits above the dialogue box
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout)
        ) {
            // Left Corner: Detailed Selene Portrait during Selene conversation
            if (!isSignOrDummyWithoutSelene) {
                DetailedSelenePortrait(
                    expression = if (isSeleneSpeaking) node.expression else DialogueExpression.HAPPY,
                    isActiveSpeaker = isSeleneSpeaking,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 10.dp, bottom = 92.dp)
                        .size(width = 210.dp, height = 250.dp)
                        .testTag("dialogue_selene_portrait")
                )
            }

            // Right Corner: Detailed Customized Protagonist Portrait (highlighted when speaking or choosing response!)
            if (!isSignOrDummyWithoutSelene || node.speaker == DialogueSpeaker.PROTAGONIST) {
                DetailedProtagonistPortrait(
                    protagonist = state.protagonist,
                    expression = if (isHeroSpeaking) node.expression else DialogueExpression.NEUTRAL,
                    isActiveSpeaker = isHeroSpeaking || node.choices.isNotEmpty(),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 92.dp)
                        .size(width = 210.dp, height = 250.dp)
                        .testTag("dialogue_protagonist_portrait")
                )
            }

            // Branching Protagonist Dialogue Choices
            if (dialogue.isTextComplete && node.choices.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .widthIn(max = 430.dp)
                        .padding(bottom = 86.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianVoid.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = stringResource(R.string.test_world_dialogue_choose_reply),
                            style = MaterialTheme.typography.labelMedium,
                            color = AstralGoldLight,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                    node.choices.forEachIndexed { idx, choice ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectChoice(choice) }
                                .testTag("dialogue_choice_$idx"),
                            shape = RoundedCornerShape(10.dp),
                            color = MidnightSlate.copy(alpha = 0.94f),
                            border = BorderStroke(1.4.dp, ImperialGold)
                        ) {
                            Text(
                                text = "▸ ${choice.label}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = ParchmentIvory,
                                textAlign = TextAlign.Start,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                            )
                        }
                    }
                }
            }

            // Ornate Visual-Novel Dialogue Box at the bottom
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 780.dp)
                    .padding(horizontal = 18.dp, vertical = 10.dp)
                    .testTag("dialogue_box"),
                shape = RoundedCornerShape(14.dp),
                color = ObsidianVoid.copy(alpha = 0.93f),
                border = BorderStroke(1.5.dp, ImperialGold)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val speakerTitle = when (node.speaker) {
                            DialogueSpeaker.NPC_SELENE -> "Selene Veyra • Batedora da Guilda"
                            DialogueSpeaker.PROTAGONIST -> state.protagonist.fullName.ifBlank { "Viajante" }
                            DialogueSpeaker.NARRATOR -> "Placa de Eldoria"
                        }
                        val speakerBadgeColor = when (node.speaker) {
                            DialogueSpeaker.NPC_SELENE -> AstralTeal
                            DialogueSpeaker.PROTAGONIST -> AstralGoldLight
                            DialogueSpeaker.NARRATOR -> AgedSilver
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MidnightSlate,
                            border = BorderStroke(1.dp, speakerBadgeColor.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = speakerTitle,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = speakerBadgeColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }

                        IconButton(
                            onClick = onCloseDialogue,
                            modifier = Modifier.testTag("dialogue_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.action_close),
                                tint = AgedSilver,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    val shownText = node.text.take(dialogue.visibleChars)
                    Text(
                        text = shownText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParchmentIvory,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 42.dp, max = 76.dp)
                            .verticalScroll(rememberScrollState())
                            .testTag("dialogue_text_content")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        val promptText = when {
                            !dialogue.isTextComplete -> stringResource(R.string.test_world_tap_reveal)
                            node.choices.isNotEmpty() -> stringResource(R.string.test_world_pick_option)
                            else -> stringResource(R.string.test_world_tap_continue)
                        }
                        Text(
                            text = promptText,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (dialogue.isTextComplete) AstralGoldLight else AgedSilver
                        )
                    }
                }
            }
        }
    }
}
