package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.GenderOption
import com.example.data.model.HairStyleOption
import com.example.data.model.PhysicalTraitOption
import com.example.data.model.ProtagonistDraft
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AstralGoldLight
import com.example.ui.theme.AstralTeal
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.ObsidianVoid

@Composable
fun ProtagonistPortrait(
    protagonist: ProtagonistDraft,
    modifier: Modifier = Modifier,
    size: Dp = 140.dp,
    isCircular: Boolean = false
) {
    val shape = if (isCircular) CircleShape else RoundedCornerShape(14.dp)
    val aura = protagonist.origin.auraColor
    val description = buildString {
        append("Retrato de ")
        append(protagonist.fullName.ifBlank { "protagonista" })
        append(", cabelo ${protagonist.hairColor.label.lowercase()}, olhos ${protagonist.eyeColor.label.lowercase()}")
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        aura.copy(alpha = 0.28f),
                        MidnightSlate,
                        ObsidianVoid
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    listOf(ImperialGold, AntiqueBrass, AstralGoldLight.copy(alpha = 0.7f))
                ),
                shape = shape
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f

            // Subtle astral summoning halo behind head
            drawCircle(
                color = aura.copy(alpha = 0.20f),
                radius = w * 0.36f,
                center = Offset(cx, h * 0.40f)
            )
            drawCircle(
                color = ImperialGold.copy(alpha = 0.22f),
                radius = w * 0.38f,
                center = Offset(cx, h * 0.40f),
                style = Stroke(width = 1.dp.toPx())
            )

            val hairBase = protagonist.hairColor.color
            val hairHi = protagonist.hairColor.highlightColor
            val skinBase = protagonist.skinTone.color
            val skinShadow = protagonist.skinTone.shadowColor

            val athleticFactor = if (PhysicalTraitOption.PORTE_ATLETICO in protagonist.physicalTraits) 1.09f else 1f
            val shoulderHalf = when (protagonist.gender) {
                GenderOption.MASCULINO -> w * 0.36f * athleticFactor
                GenderOption.ANDROGINO -> w * 0.32f * athleticFactor
                GenderOption.FEMININO -> w * 0.29f * athleticFactor
            }

            // Back hair layers (long/braid/wavy/bun)
            drawBackHair(
                style = protagonist.hairStyle,
                cx = cx,
                w = w,
                h = h,
                base = hairBase,
                highlight = hairHi
            )

            // Tunic & Isekai Traveler Cloak
            val cloakPath = Path().apply {
                moveTo(cx - shoulderHalf, h * 1.02f)
                quadraticTo(cx - shoulderHalf * 0.98f, h * 0.72f, cx - w * 0.14f, h * 0.67f)
                lineTo(cx + w * 0.14f, h * 0.67f)
                quadraticTo(cx + shoulderHalf * 0.98f, h * 0.72f, cx + shoulderHalf, h * 1.02f)
                close()
            }
            drawPath(
                path = cloakPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF232B42), Color(0xFF121726)),
                    startY = h * 0.65f,
                    endY = h
                )
            )
            // Gold cloak trim & clasp
            drawLine(
                color = ImperialGold.copy(alpha = 0.75f),
                start = Offset(cx - w * 0.13f, h * 0.69f),
                end = Offset(cx, h * 0.85f),
                strokeWidth = 1.6.dp.toPx()
            )
            drawLine(
                color = ImperialGold.copy(alpha = 0.75f),
                start = Offset(cx + w * 0.13f, h * 0.69f),
                end = Offset(cx, h * 0.85f),
                strokeWidth = 1.6.dp.toPx()
            )
            drawCircle(
                color = aura,
                radius = w * 0.025f,
                center = Offset(cx, h * 0.84f)
            )
            drawCircle(
                color = ImperialGold,
                radius = w * 0.028f,
                center = Offset(cx, h * 0.84f),
                style = Stroke(width = 1.2.dp.toPx())
            )

            // Neck
            val neckW = when (protagonist.gender) {
                GenderOption.MASCULINO -> w * 0.14f
                GenderOption.ANDROGINO -> w * 0.12f
                GenderOption.FEMININO -> w * 0.105f
            }
            drawRect(
                color = skinShadow,
                topLeft = Offset(cx - neckW * 0.5f, h * 0.55f),
                size = Size(neckW, h * 0.17f)
            )
            if (PhysicalTraitOption.TATUAGEM_ANTIGA in protagonist.physicalTraits) {
                drawLine(
                    color = AstralTeal.copy(alpha = 0.85f),
                    start = Offset(cx - neckW * 0.28f, h * 0.64f),
                    end = Offset(cx + neckW * 0.28f, h * 0.64f),
                    strokeWidth = 1.3.dp.toPx()
                )
                drawCircle(
                    color = AstralTeal,
                    radius = w * 0.014f,
                    center = Offset(cx, h * 0.67f)
                )
            }

            // Ears (or Elven pointed ears)
            val faceHalfW = when (protagonist.gender) {
                GenderOption.MASCULINO -> w * 0.19f
                GenderOption.ANDROGINO -> w * 0.18f
                GenderOption.FEMININO -> w * 0.172f
            }
            val headCenterY = h * 0.42f
            if (PhysicalTraitOption.ORELHAS_ELFICAS in protagonist.physicalTraits) {
                val leftEar = Path().apply {
                    moveTo(cx - faceHalfW * 0.95f, headCenterY - h * 0.01f)
                    lineTo(cx - faceHalfW * 1.45f, headCenterY - h * 0.08f)
                    lineTo(cx - faceHalfW * 0.92f, headCenterY + h * 0.05f)
                    close()
                }
                val rightEar = Path().apply {
                    moveTo(cx + faceHalfW * 0.95f, headCenterY - h * 0.01f)
                    lineTo(cx + faceHalfW * 1.45f, headCenterY - h * 0.08f)
                    lineTo(cx + faceHalfW * 0.92f, headCenterY + h * 0.05f)
                    close()
                }
                drawPath(leftEar, color = skinShadow)
                drawPath(rightEar, color = skinShadow)
            } else {
                drawOval(
                    color = skinShadow,
                    topLeft = Offset(cx - faceHalfW * 1.07f, headCenterY - h * 0.02f),
                    size = Size(w * 0.045f, h * 0.085f)
                )
                drawOval(
                    color = skinShadow,
                    topLeft = Offset(cx + faceHalfW * 0.84f, headCenterY - h * 0.02f),
                    size = Size(w * 0.045f, h * 0.085f)
                )
            }

            // Head & Jawline
            val chinY = h * 0.61f
            val topHeadY = h * 0.20f
            val jawCurve = when (protagonist.gender) {
                GenderOption.MASCULINO -> 0.72f
                GenderOption.ANDROGINO -> 0.62f
                GenderOption.FEMININO -> 0.54f
            }
            val headPath = Path().apply {
                moveTo(cx, topHeadY)
                cubicTo(
                    cx + faceHalfW * 1.08f, topHeadY,
                    cx + faceHalfW, headCenterY + h * 0.05f,
                    cx + faceHalfW * jawCurve, chinY - h * 0.05f
                )
                quadraticTo(cx, chinY + h * 0.01f, cx - faceHalfW * jawCurve, chinY - h * 0.05f)
                cubicTo(
                    cx - faceHalfW, headCenterY + h * 0.05f,
                    cx - faceHalfW * 1.08f, topHeadY,
                    cx, topHeadY
                )
                close()
            }
            drawPath(
                path = headPath,
                brush = Brush.verticalGradient(
                    colors = listOf(skinBase, skinBase, skinShadow.copy(alpha = 0.85f)),
                    startY = topHeadY,
                    endY = chinY
                )
            )

            // Freckles
            if (PhysicalTraitOption.SARDAS in protagonist.physicalTraits) {
                val freckleColor = skinShadow.copy(alpha = 0.65f)
                listOf(-0.11f, -0.08f, -0.06f, 0.06f, 0.08f, 0.11f).forEachIndexed { i, dx ->
                    drawCircle(
                        color = freckleColor,
                        radius = w * 0.006f,
                        center = Offset(cx + w * dx, h * (0.465f + (i % 2) * 0.012f))
                    )
                }
            }

            // Eyes
            val eyeY = h * 0.42f
            val eyeOffset = w * 0.075f
            val eyeW = w * 0.062f
            val eyeH = when (protagonist.gender) {
                GenderOption.FEMININO -> h * 0.044f
                else -> h * 0.036f
            }
            val irisColor = protagonist.eyeColor.color
            val irisGlow = protagonist.eyeColor.glowColor

            listOf(cx - eyeOffset, cx + eyeOffset).forEach { ex ->
                if (PhysicalTraitOption.OLHAR_ASTRAL in protagonist.physicalTraits) {
                    drawCircle(
                        color = irisGlow.copy(alpha = 0.42f),
                        radius = eyeW * 0.72f,
                        center = Offset(ex, eyeY)
                    )
                }
                // Sclera
                drawOval(
                    color = Color(0xFFF6F4EE),
                    topLeft = Offset(ex - eyeW * 0.5f, eyeY - eyeH * 0.5f),
                    size = Size(eyeW, eyeH)
                )
                // Iris
                val irisR = eyeH * 0.43f
                drawCircle(
                    color = irisColor,
                    radius = irisR,
                    center = Offset(ex, eyeY)
                )
                // Pupil
                drawCircle(
                    color = ObsidianVoid,
                    radius = irisR * 0.46f,
                    center = Offset(ex, eyeY)
                )
                // Sparkle
                drawCircle(
                    color = irisGlow,
                    radius = irisR * 0.25f,
                    center = Offset(ex - irisR * 0.28f, eyeY - irisR * 0.25f)
                )
                // Upper lash line
                drawLine(
                    color = ObsidianVoid,
                    start = Offset(ex - eyeW * 0.54f, eyeY - eyeH * 0.15f),
                    end = Offset(ex + eyeW * 0.54f, eyeY - eyeH * 0.15f),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Eyebrows
            val browY = eyeY - eyeH * 0.95f
            val browThickness = if (protagonist.gender == GenderOption.MASCULINO) 2.2.dp.toPx() else 1.5.dp.toPx()
            drawLine(
                color = hairBase,
                start = Offset(cx - eyeOffset - eyeW * 0.48f, browY + h * 0.005f),
                end = Offset(cx - eyeOffset + eyeW * 0.42f, browY - h * 0.005f),
                strokeWidth = browThickness,
                cap = StrokeCap.Round
            )
            drawLine(
                color = hairBase,
                start = Offset(cx + eyeOffset - eyeW * 0.42f, browY - h * 0.005f),
                end = Offset(cx + eyeOffset + eyeW * 0.48f, browY + h * 0.005f),
                strokeWidth = browThickness,
                cap = StrokeCap.Round
            )

            // Nose & Mouth
            drawLine(
                color = skinShadow,
                start = Offset(cx, h * 0.44f),
                end = Offset(cx - w * 0.008f, h * 0.495f),
                strokeWidth = 1.3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = skinShadow.copy(alpha = 0.9f),
                start = Offset(cx - w * 0.038f, h * 0.542f),
                end = Offset(cx + w * 0.038f, h * 0.542f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Scar across left eye
            if (PhysicalTraitOption.CICATRIZ_OLHO in protagonist.physicalTraits) {
                drawLine(
                    color = Color(0xFFA84B58),
                    start = Offset(cx - eyeOffset - w * 0.025f, eyeY - h * 0.055f),
                    end = Offset(cx - eyeOffset + w * 0.03f, eyeY + h * 0.065f),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Forehead Rune Mark
            if (PhysicalTraitOption.MARCA_RUNICA in protagonist.physicalTraits) {
                val runeY = h * 0.305f
                val runePath = Path().apply {
                    moveTo(cx, runeY - h * 0.025f)
                    lineTo(cx + w * 0.018f, runeY)
                    lineTo(cx, runeY + h * 0.025f)
                    lineTo(cx - w * 0.018f, runeY)
                    close()
                }
                drawPath(runePath, color = AstralTeal, style = Stroke(width = 1.5.dp.toPx()))
                drawCircle(color = AstralGoldLight, radius = w * 0.007f, center = Offset(cx, runeY))
            }

            // Scholar Glasses
            if (PhysicalTraitOption.OCULOS_ERUDITO in protagonist.physicalTraits) {
                val glassW = eyeW * 1.35f
                val glassH = eyeH * 1.65f
                listOf(cx - eyeOffset, cx + eyeOffset).forEach { ex ->
                    drawRoundRect(
                        color = ImperialGold,
                        topLeft = Offset(ex - glassW * 0.5f, eyeY - glassH * 0.5f),
                        size = Size(glassW, glassH),
                        cornerRadius = CornerRadius(4.dp.toPx()),
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                }
                drawLine(
                    color = ImperialGold,
                    start = Offset(cx - eyeOffset + glassW * 0.5f, eyeY),
                    end = Offset(cx + eyeOffset - glassW * 0.5f, eyeY),
                    strokeWidth = 1.4.dp.toPx()
                )
            }

            // Front Hair & Crown
            drawFrontHair(
                style = protagonist.hairStyle,
                cx = cx,
                w = w,
                h = h,
                faceHalfW = faceHalfW,
                base = hairBase,
                highlight = hairHi
            )
        }
    }
}

private fun DrawScope.drawBackHair(
    style: HairStyleOption,
    cx: Float,
    w: Float,
    h: Float,
    base: Color,
    highlight: Color
) {
    when (style) {
        HairStyleOption.CARECA -> Unit
        HairStyleOption.LONGO_FLUIDO -> {
            val back = Path().apply {
                moveTo(cx - w * 0.25f, h * 0.24f)
                quadraticTo(cx - w * 0.30f, h * 0.60f, cx - w * 0.24f, h * 0.88f)
                lineTo(cx + w * 0.24f, h * 0.88f)
                quadraticTo(cx + w * 0.30f, h * 0.60f, cx + w * 0.25f, h * 0.24f)
                close()
            }
            drawPath(back, Brush.verticalGradient(listOf(base, highlight.copy(alpha = 0.7f), base)))
        }
        HairStyleOption.TRANCA_REAL -> {
            val crown = Path().apply {
                moveTo(cx - w * 0.22f, h * 0.26f)
                lineTo(cx - w * 0.24f, h * 0.62f)
                lineTo(cx + w * 0.24f, h * 0.62f)
                lineTo(cx + w * 0.22f, h * 0.26f)
                close()
            }
            drawPath(crown, base)
            // Side royal braid
            listOf(0.58f, 0.66f, 0.74f, 0.82f).forEachIndexed { idx, py ->
                drawCircle(
                    color = if (idx % 2 == 0) base else highlight,
                    radius = w * 0.042f,
                    center = Offset(cx + w * 0.16f, h * py)
                )
            }
            drawCircle(
                color = ImperialGold,
                radius = w * 0.02f,
                center = Offset(cx + w * 0.16f, h * 0.86f)
            )
        }
        HairStyleOption.ONDULADO_NOBRE -> {
            val wave = Path().apply {
                moveTo(cx - w * 0.24f, h * 0.26f)
                cubicTo(cx - w * 0.31f, h * 0.45f, cx - w * 0.27f, h * 0.64f, cx - w * 0.21f, h * 0.74f)
                lineTo(cx + w * 0.21f, h * 0.74f)
                cubicTo(cx + w * 0.27f, h * 0.64f, cx + w * 0.31f, h * 0.45f, cx + w * 0.24f, h * 0.26f)
                close()
            }
            drawPath(wave, base)
        }
        HairStyleOption.COQUE_GUERREIRO -> {
            drawCircle(
                color = base,
                radius = w * 0.11f,
                center = Offset(cx, h * 0.16f)
            )
            drawCircle(
                color = ImperialGold,
                radius = w * 0.115f,
                center = Offset(cx, h * 0.16f),
                style = Stroke(width = 1.4.dp.toPx())
            )
        }
        else -> {
            // Short/asymmetric subtle back silhouette
            drawOval(
                color = base,
                topLeft = Offset(cx - w * 0.21f, h * 0.18f),
                size = Size(w * 0.42f, h * 0.28f)
            )
        }
    }
}

private fun DrawScope.drawFrontHair(
    style: HairStyleOption,
    cx: Float,
    w: Float,
    h: Float,
    faceHalfW: Float,
    base: Color,
    highlight: Color
) {
    if (style == HairStyleOption.CARECA) return
    val crown = Path().apply {
        moveTo(cx - faceHalfW * 1.12f, h * 0.36f)
        cubicTo(
            cx - faceHalfW * 1.05f, h * 0.15f,
            cx + faceHalfW * 1.05f, h * 0.15f,
            cx + faceHalfW * 1.12f, h * 0.36f
        )
        when (style) {
            HairStyleOption.CURTO_DESFIADO -> {
                lineTo(cx + faceHalfW * 0.75f, h * 0.29f)
                lineTo(cx + faceHalfW * 0.38f, h * 0.37f)
                lineTo(cx + faceHalfW * 0.08f, h * 0.28f)
                lineTo(cx - faceHalfW * 0.28f, h * 0.38f)
                lineTo(cx - faceHalfW * 0.70f, h * 0.30f)
            }
            HairStyleOption.CORTE_ASSIMETRICO -> {
                lineTo(cx + faceHalfW * 0.85f, h * 0.45f)
                lineTo(cx + faceHalfW * 0.25f, h * 0.33f)
                lineTo(cx - faceHalfW * 0.45f, h * 0.27f)
                lineTo(cx - faceHalfW * 0.92f, h * 0.34f)
            }
            HairStyleOption.COQUE_GUERREIRO -> {
                quadraticTo(cx, h * 0.26f, cx - faceHalfW * 1.12f, h * 0.36f)
            }
            else -> {
                lineTo(cx + faceHalfW * 0.88f, h * 0.43f)
                quadraticTo(cx + faceHalfW * 0.32f, h * 0.28f, cx, h * 0.26f)
                quadraticTo(cx - faceHalfW * 0.32f, h * 0.28f, cx - faceHalfW * 0.88f, h * 0.43f)
            }
        }
        close()
    }
    drawPath(
        path = crown,
        brush = Brush.verticalGradient(
            colors = listOf(highlight, base),
            startY = h * 0.16f,
            endY = h * 0.42f
        )
    )
}
