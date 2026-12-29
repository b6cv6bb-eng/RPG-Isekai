package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AgedSilver
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AstralGoldLight
import com.example.ui.theme.AstralTeal
import com.example.ui.theme.BrassHairline
import com.example.ui.theme.ElevatedBronzeSlate
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.LocalGameSettings
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.RunicSlate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class FantasyButtonVariant {
    PRIMARY_GOLD,
    SECONDARY_RUNIC,
    SUBTLE_GHOST
}

@Composable
fun GildedDivider(
    modifier: Modifier = Modifier,
    accentColor: Color = ImperialGold
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        val diamondRadius = 4.5.dp.toPx()

        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, accentColor.copy(alpha = 0.65f)),
                startX = 0f,
                endX = midX - diamondRadius * 2.2f
            ),
            start = Offset(0f, midY),
            end = Offset(midX - diamondRadius * 2.2f, midY),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(accentColor.copy(alpha = 0.65f), Color.Transparent),
                startX = midX + diamondRadius * 2.2f,
                endX = size.width
            ),
            start = Offset(midX + diamondRadius * 2.2f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.dp.toPx()
        )

        val diamond = Path().apply {
            moveTo(midX, midY - diamondRadius)
            lineTo(midX + diamondRadius, midY)
            lineTo(midX, midY + diamondRadius)
            lineTo(midX - diamondRadius, midY)
            close()
        }
        drawPath(diamond, color = accentColor.copy(alpha = 0.85f))

        drawCircle(
            color = accentColor.copy(alpha = 0.5f),
            radius = 1.6.dp.toPx(),
            center = Offset(midX - diamondRadius * 2.6f, midY)
        )
        drawCircle(
            color = accentColor.copy(alpha = 0.5f),
            radius = 1.6.dp.toPx(),
            center = Offset(midX + diamondRadius * 2.6f, midY)
        )
    }
}

@Composable
fun OrnatePanel(
    modifier: Modifier = Modifier,
    containerColor: Color = MidnightSlate.copy(alpha = 0.90f),
    borderColor: Color = AntiqueBrass.copy(alpha = 0.65f),
    cornerAccentColor: Color = ImperialGold.copy(alpha = 0.8f),
    cornerRadius: Dp = 10.dp,
    content: @Composable () -> Unit
) {
    val highContrast = LocalGameSettings.current.highContrastPanels
    val resolvedBg = if (highContrast) ObsidianVoid.copy(alpha = 0.96f) else containerColor
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(resolvedBg)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .drawWithContent {
                drawContent()
                val inset = 6.dp.toPx()
                val arm = 10.dp.toPx()
                val stroke = 1.4.dp.toPx()
                val corners = listOf(
                    Offset(inset, inset) to Pair(Offset(inset + arm, inset), Offset(inset, inset + arm)),
                    Offset(size.width - inset, inset) to Pair(
                        Offset(size.width - inset - arm, inset),
                        Offset(size.width - inset, inset + arm)
                    ),
                    Offset(inset, size.height - inset) to Pair(
                        Offset(inset + arm, size.height - inset),
                        Offset(inset, size.height - inset - arm)
                    ),
                    Offset(size.width - inset, size.height - inset) to Pair(
                        Offset(size.width - inset - arm, size.height - inset),
                        Offset(size.width - inset, size.height - inset - arm)
                    )
                )
                corners.forEach { (origin, ends) ->
                    drawLine(cornerAccentColor, origin, ends.first, strokeWidth = stroke)
                    drawLine(cornerAccentColor, origin, ends.second, strokeWidth = stroke)
                }
            }
    ) {
        content()
    }
}

@Composable
fun FantasyActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    trailingBadge: String? = null,
    variant: FantasyButtonVariant = FantasyButtonVariant.PRIMARY_GOLD,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            isPressed -> 0.97f
            isHovered -> 1.012f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "fantasy_btn_scale"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> BrassHairline.copy(alpha = 0.4f)
            variant == FantasyButtonVariant.PRIMARY_GOLD && (isPressed || isHovered) -> AstralGoldLight
            variant == FantasyButtonVariant.PRIMARY_GOLD -> ImperialGold
            variant == FantasyButtonVariant.SECONDARY_RUNIC && (isPressed || isHovered) -> ImperialGold
            variant == FantasyButtonVariant.SECONDARY_RUNIC -> AntiqueBrass.copy(alpha = 0.8f)
            isPressed || isHovered -> AntiqueBrass
            else -> BrassHairline.copy(alpha = 0.7f)
        },
        animationSpec = tween(180),
        label = "fantasy_btn_border"
    )

    val shape = RoundedCornerShape(10.dp)
    val bgBrush = when (variant) {
        FantasyButtonVariant.PRIMARY_GOLD -> Brush.horizontalGradient(
            colors = listOf(
                Color(0xFFD9B243),
                Color(0xFFB88C28),
                Color(0xFFD4AC3D)
            )
        )
        FantasyButtonVariant.SECONDARY_RUNIC -> Brush.horizontalGradient(
            colors = listOf(
                ElevatedBronzeSlate.copy(alpha = 0.94f),
                RunicSlate.copy(alpha = 0.94f)
            )
        )
        FantasyButtonVariant.SUBTLE_GHOST -> Brush.horizontalGradient(
            colors = listOf(
                MidnightSlate.copy(alpha = 0.82f),
                MidnightSlate.copy(alpha = 0.72f)
            )
        )
    }

    val contentColor = when (variant) {
        FantasyButtonVariant.PRIMARY_GOLD -> ObsidianVoid
        FantasyButtonVariant.SECONDARY_RUNIC -> ParchmentIvory
        FantasyButtonVariant.SUBTLE_GHOST -> ParchmentIvory.copy(alpha = 0.92f)
    }

    val subColor = when (variant) {
        FantasyButtonVariant.PRIMARY_GOLD -> ObsidianVoid.copy(alpha = 0.75f)
        else -> AgedSilver
    }

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.55f
            }
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(bgBrush)
            .border(
                width = if (variant == FantasyButtonVariant.PRIMARY_GOLD) 1.5.dp else 1.dp,
                color = borderColor,
                shape = shape
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(
                    color = if (variant == FantasyButtonVariant.PRIMARY_GOLD) ObsidianVoid else ImperialGold
                ),
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (variant == FantasyButtonVariant.PRIMARY_GOLD) ObsidianVoid else ImperialGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = subColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (trailingBadge != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = if (variant == FantasyButtonVariant.PRIMARY_GOLD) {
                        ObsidianVoid.copy(alpha = 0.16f)
                    } else {
                        ImperialGold.copy(alpha = 0.16f)
                    },
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(
                        0.8.dp,
                        if (variant == FantasyButtonVariant.PRIMARY_GOLD) {
                            ObsidianVoid.copy(alpha = 0.3f)
                        } else {
                            ImperialGold.copy(alpha = 0.55f)
                        }
                    )
                ) {
                    Text(
                        text = trailingBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (variant == FantasyButtonVariant.PRIMARY_GOLD) ObsidianVoid else AstralGoldLight,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AstralDustOverlay(
    modifier: Modifier = Modifier,
    particleCount: Int = 22
) {
    val infiniteTransition = rememberInfiniteTransition(label = "astral_dust")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dust_phase"
    )

    val seeds = remember(particleCount) {
        List(particleCount) { idx ->
            val fx = ((idx * 37 + 13) % 100) / 100f
            val fy = ((idx * 53 + 29) % 100) / 100f
            val speed = 0.6f + ((idx % 4) * 0.25f)
            val size = 1.2f + (idx % 3) * 0.8f
            val isTeal = idx % 5 == 0
            Triple(Offset(fx, fy), speed to size, isTeal)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        seeds.forEachIndexed { idx, (base, meta, isTeal) ->
            val (speed, radiusDp) = meta
            val driftX = sin(phase * speed + idx) * 14.dp.toPx()
            val driftY = cos(phase * speed * 0.7f + idx * 1.3f) * 18.dp.toPx()
            val alpha = 0.18f + 0.28f * ((sin(phase * 1.5f + idx) + 1f) * 0.5f)
            val pos = Offset(
                x = (base.x * size.width + driftX).coerceIn(0f, size.width),
                y = (base.y * size.height + driftY).coerceIn(0f, size.height)
            )
            drawCircle(
                color = (if (isTeal) AstralTeal else AstralGoldLight).copy(alpha = alpha),
                radius = radiusDp.dp.toPx(),
                center = pos
            )
        }
    }
}

@Composable
fun RunicCrestEmblem(
    modifier: Modifier = Modifier,
    accentColor: Color = ImperialGold,
    secondaryColor: Color = AstralTeal
) {
    val infiniteTransition = rememberInfiniteTransition(label = "crest_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crest_glow"
    )

    Canvas(modifier = modifier.size(54.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerR = size.minDimension * 0.44f
        val innerR = size.minDimension * 0.29f

        drawCircle(
            color = accentColor.copy(alpha = 0.35f * pulse),
            radius = outerR,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )
        drawCircle(
            color = secondaryColor.copy(alpha = 0.55f * pulse),
            radius = innerR,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )

        val starPath = Path().apply {
            moveTo(cx, cy - outerR * 1.08f)
            lineTo(cx + innerR * 0.32f, cy - innerR * 0.32f)
            lineTo(cx + outerR * 1.08f, cy)
            lineTo(cx + innerR * 0.32f, cy + innerR * 0.32f)
            lineTo(cx, cy + outerR * 1.08f)
            lineTo(cx - innerR * 0.32f, cy + innerR * 0.32f)
            lineTo(cx - outerR * 1.08f, cy)
            lineTo(cx - innerR * 0.32f, cy - innerR * 0.32f)
            close()
        }
        drawPath(
            path = starPath,
            brush = Brush.verticalGradient(listOf(AstralGoldLight, accentColor))
        )
        drawCircle(
            color = ObsidianVoid,
            radius = 3.5.dp.toPx(),
            center = Offset(cx, cy)
        )
        drawCircle(
            color = secondaryColor,
            radius = 2.dp.toPx(),
            center = Offset(cx, cy)
        )
    }
}
