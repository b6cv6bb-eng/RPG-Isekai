package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.data.model.GenderOption
import com.example.data.model.HairStyleOption
import com.example.data.model.PhysicalTraitOption
import com.example.data.model.ProtagonistDraft
import com.example.game.DialogueExpression
import com.example.ui.theme.AstralGoldLight
import com.example.ui.theme.AstralTeal
import com.example.ui.theme.ImperialGold

@Composable
fun DetailedSelenePortrait(
    expression: DialogueExpression,
    isActiveSpeaker: Boolean,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isActiveSpeaker) 1.0f else 0.90f,
        animationSpec = tween(220),
        label = "selene_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (isActiveSpeaker) 1.0f else 0.52f,
        animationSpec = tween(220),
        label = "selene_alpha"
    )

    Canvas(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .semantics { contentDescription = "Retrato detalhado de Selene Veyra" }
    ) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val lineInk = Color(0xFF2B1822)

        val hairHi = Color(0xFFFFDEEE)
        val hairMid = Color(0xFFE79DC0)
        val hairShadow = Color(0xFFB5668D)
        val skin = Color(0xFFFFECDF)
        val skinShade = Color(0xFFEAC2AF)

        // Back hair volume + flowing twin side-tails with crimson ribbons
        val leftTail = Path().apply {
            moveTo(cx - w * 0.21f, h * 0.22f)
            cubicTo(cx - w * 0.42f, h * 0.14f, cx - w * 0.48f, h * 0.34f, cx - w * 0.38f, h * 0.44f)
            quadraticTo(cx - w * 0.29f, h * 0.36f, cx - w * 0.20f, h * 0.32f)
            close()
        }
        val rightTail = Path().apply {
            moveTo(cx + w * 0.21f, h * 0.22f)
            cubicTo(cx + w * 0.42f, h * 0.14f, cx + w * 0.48f, h * 0.34f, cx + w * 0.38f, h * 0.44f)
            quadraticTo(cx + w * 0.29f, h * 0.36f, cx + w * 0.20f, h * 0.32f)
            close()
        }
        drawPath(leftTail, Brush.verticalGradient(listOf(hairHi, hairMid, hairShadow)))
        drawPath(leftTail, color = lineInk, style = Stroke(width = 2.2f))
        drawPath(rightTail, Brush.verticalGradient(listOf(hairHi, hairMid, hairShadow)))
        drawPath(rightTail, color = lineInk, style = Stroke(width = 2.2f))

        // Crimson flowing tail ribbons
        drawLine(Color(0xFFC92B46), Offset(cx - w * 0.22f, h * 0.24f), Offset(cx - w * 0.44f, h * 0.40f), strokeWidth = 3.2f, cap = StrokeCap.Round)
        drawLine(Color(0xFFC92B46), Offset(cx + w * 0.22f, h * 0.24f), Offset(cx + w * 0.44f, h * 0.40f), strokeWidth = 3.2f, cap = StrokeCap.Round)

        // Back bob drape behind shoulders
        val backHair = Path().apply {
            moveTo(cx - w * 0.24f, h * 0.20f)
            cubicTo(cx - w * 0.31f, h * 0.40f, cx - w * 0.28f, h * 0.56f, cx - w * 0.18f, h * 0.60f)
            lineTo(cx + w * 0.18f, h * 0.60f)
            cubicTo(cx + w * 0.28f, h * 0.56f, cx + w * 0.31f, h * 0.40f, cx + w * 0.24f, h * 0.20f)
            close()
        }
        drawPath(backHair, color = hairShadow)
        drawPath(backHair, color = lineInk, style = Stroke(width = 2.2f))

        // Arms & guild scout jacket silhouette (confident waist-up pose)
        val leftArm = Path().apply {
            moveTo(cx - w * 0.22f, h * 0.56f)
            lineTo(cx - w * 0.36f, h * 0.80f)
            lineTo(cx - w * 0.23f, h * 0.96f)
            lineTo(cx - w * 0.14f, h * 0.92f)
            lineTo(cx - w * 0.23f, h * 0.78f)
            lineTo(cx - w * 0.15f, h * 0.64f)
            close()
        }
        val rightArm = Path().apply {
            moveTo(cx + w * 0.22f, h * 0.56f)
            lineTo(cx + w * 0.36f, h * 0.80f)
            lineTo(cx + w * 0.23f, h * 0.96f)
            lineTo(cx + w * 0.14f, h * 0.92f)
            lineTo(cx + w * 0.23f, h * 0.78f)
            lineTo(cx + w * 0.15f, h * 0.64f)
            close()
        }
        drawPath(leftArm, color = Color(0xFF1F5D59))
        drawPath(leftArm, color = lineInk, style = Stroke(width = 2.2f))
        drawPath(rightArm, color = Color(0xFF1F5D59))
        drawPath(rightArm, color = lineInk, style = Stroke(width = 2.2f))

        // Emerald-teal tailored guild coat & cream blouse
        val torso = Path().apply {
            moveTo(cx - w * 0.23f, h * 0.56f)
            quadraticTo(cx - w * 0.12f, h * 0.50f, cx, h * 0.51f)
            quadraticTo(cx + w * 0.12f, h * 0.50f, cx + w * 0.23f, h * 0.56f)
            lineTo(cx + w * 0.19f, h * 1.02f)
            lineTo(cx - w * 0.19f, h * 1.02f)
            close()
        }
        drawPath(
            torso,
            brush = Brush.verticalGradient(listOf(Color(0xFF2B7A72), Color(0xFF164743)))
        )
        drawPath(torso, color = lineInk, style = Stroke(width = 2.3f))

        // Inner cream vest & laced V-opening
        val blouse = Path().apply {
            moveTo(cx - w * 0.09f, h * 0.52f)
            lineTo(cx + w * 0.09f, h * 0.52f)
            lineTo(cx, h * 0.79f)
            close()
        }
        drawPath(blouse, color = Color(0xFFF6ECE2))
        drawPath(blouse, color = lineInk, style = Stroke(width = 1.8f))

        // Gold trim & guild brooch buttons
        drawCircle(color = ImperialGold, radius = w * 0.015f, center = Offset(cx, h * 0.85f))
        drawCircle(color = ImperialGold, radius = w * 0.015f, center = Offset(cx, h * 0.92f))

        // Crisp white collar & crimson ribbon tie
        val leftCollar = Path().apply {
            moveTo(cx - w * 0.08f, h * 0.50f)
            lineTo(cx - w * 0.15f, h * 0.57f)
            lineTo(cx - w * 0.03f, h * 0.61f)
            close()
        }
        val rightCollar = Path().apply {
            moveTo(cx + w * 0.08f, h * 0.50f)
            lineTo(cx + w * 0.15f, h * 0.57f)
            lineTo(cx + w * 0.03f, h * 0.61f)
            close()
        }
        drawPath(leftCollar, color = Color.White)
        drawPath(leftCollar, color = lineInk, style = Stroke(1.8f))
        drawPath(rightCollar, color = Color.White)
        drawPath(rightCollar, color = lineInk, style = Stroke(1.8f))

        // Crimson ribbon loops
        drawLine(Color(0xFFC92B46), Offset(cx, h * 0.58f), Offset(cx - w * 0.06f, h * 0.68f), strokeWidth = 4.2f, cap = StrokeCap.Round)
        drawLine(Color(0xFFC92B46), Offset(cx, h * 0.58f), Offset(cx + w * 0.06f, h * 0.68f), strokeWidth = 4.2f, cap = StrokeCap.Round)
        drawCircle(color = Color(0xFFE03A58), radius = w * 0.022f, center = Offset(cx, h * 0.58f))
        drawCircle(color = lineInk, radius = w * 0.022f, center = Offset(cx, h * 0.58f), style = Stroke(1.6f))

        // Neck with soft chin cast shadow
        drawRect(
            brush = Brush.verticalGradient(listOf(skinShade, skin)),
            topLeft = Offset(cx - w * 0.055f, h * 0.43f),
            size = Size(w * 0.11f, h * 0.11f)
        )

        // Anime jawline face
        val headTop = h * 0.13f
        val chinY = h * 0.465f
        val faceW = w * 0.185f
        val headPath = Path().apply {
            moveTo(cx, headTop)
            cubicTo(cx + faceW * 1.05f, headTop, cx + faceW, h * 0.34f, cx + faceW * 0.62f, chinY - h * 0.035f)
            quadraticTo(cx, chinY + h * 0.01f, cx - faceW * 0.62f, chinY - h * 0.035f)
            cubicTo(cx - faceW, h * 0.34f, cx - faceW * 1.05f, headTop, cx, headTop)
            close()
        }
        drawPath(headPath, Brush.verticalGradient(listOf(skin, skin, skinShade.copy(alpha = 0.72f))))
        drawPath(headPath, color = lineInk, style = Stroke(width = 2.0f))

        // Soft anime blush & shy hatch lines
        val blushAlpha = if (expression == DialogueExpression.SHY) 0.55f else 0.30f
        drawOval(
            brush = Brush.radialGradient(listOf(Color(0xFFFF8EA4).copy(alpha = blushAlpha), Color.Transparent)),
            topLeft = Offset(cx - faceW * 0.78f, h * 0.34f),
            size = Size(faceW * 0.52f, h * 0.055f)
        )
        drawOval(
            brush = Brush.radialGradient(listOf(Color(0xFFFF8EA4).copy(alpha = blushAlpha), Color.Transparent)),
            topLeft = Offset(cx + faceW * 0.26f, h * 0.34f),
            size = Size(faceW * 0.52f, h * 0.055f)
        )

        // Detailed anime eyes
        drawDetailedAnimeEyes(
            cx = cx,
            eyeY = h * 0.32f,
            eyeOffset = w * 0.082f,
            eyeW = w * 0.068f,
            eyeH = h * 0.054f,
            irisDark = Color(0xFF14594E),
            irisMid = Color(0xFF2FA88E),
            irisLight = Color(0xFF9DF7DF),
            browColor = hairShadow,
            expression = expression,
            outline = lineInk,
            hasAstralGlow = false
        )

        // Delicate anime nose & expressive mouth
        drawCircle(color = skinShade, radius = 1.6f, center = Offset(cx, h * 0.365f))
        drawDetailedMouth(
            cx = cx,
            mouthY = h * 0.408f,
            w = w,
            expression = expression,
            outline = lineInk
        )

        // Layered front bangs + crown highlight ribbon + crimson X clip
        val crownHair = Path().apply {
            moveTo(cx - faceW * 1.15f, h * 0.34f)
            cubicTo(cx - faceW * 1.20f, h * 0.08f, cx + faceW * 1.20f, h * 0.08f, cx + faceW * 1.15f, h * 0.34f)
            lineTo(cx + faceW * 0.90f, h * 0.44f)
            lineTo(cx + faceW * 0.72f, h * 0.26f)
            lineTo(cx + faceW * 0.40f, h * 0.33f)
            lineTo(cx + faceW * 0.14f, h * 0.23f)
            lineTo(cx - faceW * 0.08f, h * 0.34f)
            lineTo(cx - faceW * 0.34f, h * 0.24f)
            lineTo(cx - faceW * 0.68f, h * 0.34f)
            lineTo(cx - faceW * 0.90f, h * 0.45f)
            close()
        }
        drawPath(crownHair, Brush.verticalGradient(listOf(hairHi, hairMid, hairShadow.copy(alpha = 0.85f))))
        drawPath(crownHair, color = lineInk, style = Stroke(width = 2.1f, join = StrokeJoin.Round))

        // Glossy anime hair shine arc
        drawArc(
            color = Color.White.copy(alpha = 0.52f),
            startAngle = 205f,
            sweepAngle = 115f,
            useCenter = false,
            topLeft = Offset(cx - faceW * 0.75f, h * 0.14f),
            size = Size(faceW * 1.50f, h * 0.11f),
            style = Stroke(width = 4.2f, cap = StrokeCap.Round)
        )

        // Crimson X hairpin clip on bangs
        drawLine(Color(0xFFC92B46), Offset(cx - w * 0.06f, h * 0.19f), Offset(cx - w * 0.01f, h * 0.23f), strokeWidth = 3.2f, cap = StrokeCap.Round)
        drawLine(Color(0xFFC92B46), Offset(cx - w * 0.01f, h * 0.19f), Offset(cx - w * 0.06f, h * 0.23f), strokeWidth = 3.2f, cap = StrokeCap.Round)
    }
}

@Composable
fun DetailedProtagonistPortrait(
    protagonist: ProtagonistDraft,
    expression: DialogueExpression,
    isActiveSpeaker: Boolean,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isActiveSpeaker) 1.0f else 0.90f,
        animationSpec = tween(220),
        label = "protagonist_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (isActiveSpeaker) 1.0f else 0.52f,
        animationSpec = tween(220),
        label = "protagonist_alpha"
    )

    Canvas(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .semantics { contentDescription = "Retrato detalhado de ${protagonist.fullName}" }
    ) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val lineInk = Color(0xFF1D1B24)

        val hairBase = protagonist.hairColor.color
        val hairHi = protagonist.hairColor.highlightColor
        val skin = protagonist.skinTone.color
        val skinShade = protagonist.skinTone.shadowColor

        val shoulderW = when (protagonist.gender) {
            GenderOption.MASCULINO -> w * 0.30f
            GenderOption.ANDROGINO -> w * 0.26f
            GenderOption.FEMININO -> w * 0.24f
        }

        // Back Hair Silhouette
        if (protagonist.hairStyle == HairStyleOption.LONGO_FLUIDO ||
            protagonist.hairStyle == HairStyleOption.ONDULADO_NOBRE
        ) {
            val back = Path().apply {
                moveTo(cx - w * 0.23f, h * 0.20f)
                cubicTo(cx - w * 0.30f, h * 0.44f, cx - w * 0.28f, h * 0.62f, cx - w * 0.20f, h * 0.68f)
                lineTo(cx + w * 0.20f, h * 0.68f)
                cubicTo(cx + w * 0.28f, h * 0.62f, cx + w * 0.30f, h * 0.44f, cx + w * 0.23f, h * 0.20f)
                close()
            }
            drawPath(back, color = hairBase)
            drawPath(back, color = lineInk, style = Stroke(2.2f))
        } else if (protagonist.hairStyle == HairStyleOption.COQUE_GUERREIRO) {
            drawCircle(color = hairBase, radius = w * 0.085f, center = Offset(cx, h * 0.105f))
            drawCircle(color = ImperialGold, radius = w * 0.09f, center = Offset(cx, h * 0.105f), style = Stroke(2.2f))
        }

        // Green Isekai Traveler Cloak + Cream Tunic + Leather Strap
        val cloak = Path().apply {
            moveTo(cx - shoulderW * 1.08f, h * 1.02f)
            quadraticTo(cx - shoulderW * 1.02f, h * 0.56f, cx - w * 0.10f, h * 0.50f)
            lineTo(cx + w * 0.10f, h * 0.50f)
            quadraticTo(cx + shoulderW * 1.02f, h * 0.56f, cx + shoulderW * 1.08f, h * 1.02f)
            close()
        }
        drawPath(
            cloak,
            brush = Brush.verticalGradient(listOf(Color(0xFF4F6F4E), Color(0xFF2B412D)))
        )
        drawPath(cloak, color = lineInk, style = Stroke(2.3f))

        // Inner Cream Tunic
        val tunic = Path().apply {
            moveTo(cx - shoulderW * 0.65f, h * 0.56f)
            lineTo(cx + shoulderW * 0.65f, h * 0.56f)
            lineTo(cx + shoulderW * 0.72f, h * 1.02f)
            lineTo(cx - shoulderW * 0.72f, h * 1.02f)
            close()
        }
        drawPath(tunic, Brush.verticalGradient(listOf(Color(0xFFE7DEC9), Color(0xFFC8BCA3))))
        drawPath(tunic, color = lineInk, style = Stroke(2.0f))

        // Diagonal sword baldric leather strap & brass buckle
        drawLine(
            color = Color(0xFF5D3A28),
            start = Offset(cx - shoulderW * 0.62f, h * 0.54f),
            end = Offset(cx + shoulderW * 0.52f, h * 0.98f),
            strokeWidth = 9f,
            cap = StrokeCap.Round
        )
        drawCircle(color = ImperialGold, radius = w * 0.024f, center = Offset(cx, h * 0.76f))

        // Cloak lapel mantle
        drawLine(ImperialGold.copy(alpha = 0.75f), Offset(cx - w * 0.10f, h * 0.52f), Offset(cx - shoulderW * 0.68f, h * 0.68f), strokeWidth = 2.4f)
        drawLine(ImperialGold.copy(alpha = 0.75f), Offset(cx + w * 0.10f, h * 0.52f), Offset(cx + shoulderW * 0.68f, h * 0.68f), strokeWidth = 2.4f)

        // Neck + Ancient Tattoo if present
        val neckW = if (protagonist.gender == GenderOption.MASCULINO) w * 0.125f else w * 0.10f
        drawRect(
            brush = Brush.verticalGradient(listOf(skinShade, skin)),
            topLeft = Offset(cx - neckW * 0.5f, h * 0.43f),
            size = Size(neckW, h * 0.12f)
        )
        if (PhysicalTraitOption.TATUAGEM_ANTIGA in protagonist.physicalTraits) {
            drawLine(AstralTeal, Offset(cx - neckW * 0.3f, h * 0.50f), Offset(cx + neckW * 0.3f, h * 0.50f), strokeWidth = 2.2f)
            drawCircle(AstralTeal, radius = 2.8f, center = Offset(cx, h * 0.53f))
        }

        // Ears (Elven or Human)
        val faceW = when (protagonist.gender) {
            GenderOption.MASCULINO -> w * 0.19f
            GenderOption.ANDROGINO -> w * 0.18f
            GenderOption.FEMININO -> w * 0.175f
        }
        if (PhysicalTraitOption.ORELHAS_ELFICAS in protagonist.physicalTraits) {
            val lEar = Path().apply {
                moveTo(cx - faceW * 0.94f, h * 0.31f)
                lineTo(cx - faceW * 1.48f, h * 0.25f)
                lineTo(cx - faceW * 0.90f, h * 0.36f)
                close()
            }
            val rEar = Path().apply {
                moveTo(cx + faceW * 0.94f, h * 0.31f)
                lineTo(cx + faceW * 1.48f, h * 0.25f)
                lineTo(cx + faceW * 0.90f, h * 0.36f)
                close()
            }
            drawPath(lEar, skinShade)
            drawPath(lEar, lineInk, style = Stroke(1.8f))
            drawPath(rEar, skinShade)
            drawPath(rEar, lineInk, style = Stroke(1.8f))
        }

        // Head & Jawline
        val headTop = h * 0.13f
        val chinY = h * 0.465f
        val jawFactor = when (protagonist.gender) {
            GenderOption.MASCULINO -> 0.72f
            GenderOption.ANDROGINO -> 0.64f
            GenderOption.FEMININO -> 0.58f
        }
        val headPath = Path().apply {
            moveTo(cx, headTop)
            cubicTo(cx + faceW * 1.04f, headTop, cx + faceW, h * 0.35f, cx + faceW * jawFactor, chinY - h * 0.03f)
            quadraticTo(cx, chinY + h * 0.01f, cx - faceW * jawFactor, chinY - h * 0.03f)
            cubicTo(cx - faceW, h * 0.35f, cx - faceW * 1.04f, headTop, cx, headTop)
            close()
        }
        drawPath(headPath, Brush.verticalGradient(listOf(skin, skin, skinShade.copy(alpha = 0.7f))))
        drawPath(headPath, color = lineInk, style = Stroke(2.0f))

        // Freckles
        if (PhysicalTraitOption.SARDAS in protagonist.physicalTraits) {
            listOf(-0.11f, -0.08f, 0.08f, 0.11f).forEachIndexed { i, dx ->
                drawCircle(skinShade, radius = 1.6f, center = Offset(cx + w * dx, h * (0.355f + (i % 2) * 0.012f)))
            }
        }

        // Detailed Anime Eyes in chosen EyeColor
        val eyeColor = protagonist.eyeColor.color
        val eyeGlow = protagonist.eyeColor.glowColor
        drawDetailedAnimeEyes(
            cx = cx,
            eyeY = h * 0.315f,
            eyeOffset = w * 0.080f,
            eyeW = w * 0.064f,
            eyeH = if (protagonist.gender == GenderOption.FEMININO) h * 0.050f else h * 0.044f,
            irisDark = eyeColor.copy(red = eyeColor.red * 0.5f, green = eyeColor.green * 0.5f, blue = eyeColor.blue * 0.5f),
            irisMid = eyeColor,
            irisLight = eyeGlow,
            browColor = if (protagonist.hairStyle == HairStyleOption.CARECA) Color(0xFF47372E) else hairBase,
            expression = expression,
            outline = lineInk,
            hasAstralGlow = PhysicalTraitOption.OLHAR_ASTRAL in protagonist.physicalTraits
        )

        // Scar
        if (PhysicalTraitOption.CICATRIZ_OLHO in protagonist.physicalTraits) {
            drawLine(
                color = Color(0xFFA84B58),
                start = Offset(cx - w * 0.10f, h * 0.27f),
                end = Offset(cx - w * 0.055f, h * 0.37f),
                strokeWidth = 2.6f,
                cap = StrokeCap.Round
            )
        }

        // Scholar Glasses
        if (PhysicalTraitOption.OCULOS_ERUDITO in protagonist.physicalTraits) {
            val gw = w * 0.088f
            val gh = h * 0.068f
            listOf(cx - w * 0.080f, cx + w * 0.080f).forEach { ex ->
                drawRoundRect(
                    color = ImperialGold,
                    topLeft = Offset(ex - gw * 0.5f, h * 0.315f - gh * 0.5f),
                    size = Size(gw, gh),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(width = 2.2f)
                )
            }
            drawLine(ImperialGold, Offset(cx - w * 0.036f, h * 0.315f), Offset(cx + w * 0.036f, h * 0.315f), strokeWidth = 2.0f)
        }

        // Nose & Mouth
        drawCircle(color = skinShade, radius = 1.6f, center = Offset(cx, h * 0.362f))
        drawDetailedMouth(cx = cx, mouthY = h * 0.405f, w = w, expression = expression, outline = lineInk)

        // Forehead Rune
        if (PhysicalTraitOption.MARCA_RUNICA in protagonist.physicalTraits) {
            val ry = h * 0.225f
            val rune = Path().apply {
                moveTo(cx, ry - h * 0.018f)
                lineTo(cx + w * 0.016f, ry)
                lineTo(cx, ry + h * 0.018f)
                lineTo(cx - w * 0.016f, ry)
                close()
            }
            drawPath(rune, color = AstralTeal, style = Stroke(2.0f))
            drawCircle(color = AstralGoldLight, radius = 2.2f, center = Offset(cx, ry))
        }

        // Front Hair (unless CARECA — crisp specular dome shine matching bald model!)
        if (protagonist.hairStyle == HairStyleOption.CARECA) {
            drawArc(
                color = Color.White.copy(alpha = 0.55f),
                startAngle = 215f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = Offset(cx - faceW * 0.72f, h * 0.145f),
                size = Size(faceW * 0.9f, h * 0.11f),
                style = Stroke(width = 3.5f, cap = StrokeCap.Round)
            )
        } else {
            val frontHair = Path().apply {
                moveTo(cx - faceW * 1.12f, h * 0.30f)
                cubicTo(cx - faceW * 1.14f, h * 0.08f, cx + faceW * 1.14f, h * 0.08f, cx + faceW * 1.12f, h * 0.30f)
                when (protagonist.hairStyle) {
                    HairStyleOption.COQUE_GUERREIRO -> {
                        quadraticTo(cx, h * 0.20f, cx - faceW * 1.12f, h * 0.30f)
                    }
                    HairStyleOption.CORTE_ASSIMETRICO -> {
                        lineTo(cx + faceW * 0.85f, h * 0.38f)
                        lineTo(cx + faceW * 0.22f, h * 0.27f)
                        lineTo(cx - faceW * 0.38f, h * 0.23f)
                        lineTo(cx - faceW * 0.92f, h * 0.29f)
                    }
                    else -> {
                        lineTo(cx + faceW * 0.88f, h * 0.35f)
                        lineTo(cx + faceW * 0.50f, h * 0.24f)
                        lineTo(cx + faceW * 0.16f, h * 0.32f)
                        lineTo(cx - faceW * 0.12f, h * 0.23f)
                        lineTo(cx - faceW * 0.52f, h * 0.32f)
                        lineTo(cx - faceW * 0.88f, h * 0.36f)
                    }
                }
                close()
            }
            drawPath(frontHair, Brush.verticalGradient(listOf(hairHi, hairBase)))
            drawPath(frontHair, color = lineInk, style = Stroke(width = 2.0f, join = StrokeJoin.Round))
        }
    }
}

private fun DrawScope.drawDetailedAnimeEyes(
    cx: Float,
    eyeY: Float,
    eyeOffset: Float,
    eyeW: Float,
    eyeH: Float,
    irisDark: Color,
    irisMid: Color,
    irisLight: Color,
    browColor: Color,
    expression: DialogueExpression,
    outline: Color,
    hasAstralGlow: Boolean
) {
    val openScaleY = when (expression) {
        DialogueExpression.SURPRISED -> 1.18f
        DialogueExpression.HAPPY -> 0.88f
        else -> 1.0f
    }
    val effectiveH = eyeH * openScaleY

    listOf(cx - eyeOffset, cx + eyeOffset).forEach { ex ->
        if (hasAstralGlow) {
            drawCircle(
                color = irisLight.copy(alpha = 0.38f),
                radius = eyeW * 0.72f,
                center = Offset(ex, eyeY)
            )
        }
        // Sclera
        drawOval(
            color = Color(0xFFFFFCF8),
            topLeft = Offset(ex - eyeW * 0.52f, eyeY - effectiveH * 0.5f),
            size = Size(eyeW * 1.04f, effectiveH)
        )
        // Gradient Iris
        val irisW = eyeW * 0.68f
        val irisH = effectiveH * 0.88f
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(irisDark, irisMid, irisLight),
                startY = eyeY - irisH * 0.5f,
                endY = eyeY + irisH * 0.5f
            ),
            topLeft = Offset(ex - irisW * 0.5f, eyeY - irisH * 0.48f),
            size = Size(irisW, irisH)
        )
        // Pupil
        drawCircle(
            color = Color(0xFF14131B),
            radius = irisW * 0.25f,
            center = Offset(ex, eyeY)
        )
        // Dual anime catchlights
        drawCircle(
            color = Color.White,
            radius = irisW * 0.22f,
            center = Offset(ex - irisW * 0.24f, eyeY - irisH * 0.22f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.88f),
            radius = irisW * 0.11f,
            center = Offset(ex + irisW * 0.22f, eyeY + irisH * 0.22f)
        )
        // Crisp curved upper lash
        drawArc(
            color = outline,
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(ex - eyeW * 0.56f, eyeY - effectiveH * 0.56f),
            size = Size(eyeW * 1.12f, effectiveH * 0.90f),
            style = Stroke(width = 3.2f, cap = StrokeCap.Round)
        )
    }

    // Expressive eyebrows
    val browY = eyeY - effectiveH * 0.78f
    val (lInnerOffset, lOuterOffset) = when (expression) {
        DialogueExpression.DETERMINED -> 3.5f to -3.0f
        DialogueExpression.SURPRISED -> -5.5f to -3.5f
        DialogueExpression.SHY, DialogueExpression.CURIOUS -> -3.0f to 2.5f
        else -> 0f to 1.5f
    }
    drawLine(
        color = browColor,
        start = Offset(cx - eyeOffset - eyeW * 0.55f, browY + lOuterOffset),
        end = Offset(cx - eyeOffset + eyeW * 0.45f, browY + lInnerOffset),
        strokeWidth = 2.6f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = browColor,
        start = Offset(cx + eyeOffset - eyeW * 0.45f, browY + lInnerOffset),
        end = Offset(cx + eyeOffset + eyeW * 0.55f, browY + lOuterOffset),
        strokeWidth = 2.6f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawDetailedMouth(
    cx: Float,
    mouthY: Float,
    w: Float,
    expression: DialogueExpression,
    outline: Color
) {
    when (expression) {
        DialogueExpression.HAPPY -> {
            val smile = Path().apply {
                moveTo(cx - w * 0.032f, mouthY - 2f)
                quadraticTo(cx, mouthY + 12f, cx + w * 0.032f, mouthY - 2f)
                close()
            }
            drawPath(smile, color = Color(0xFFD96A7D))
            drawPath(smile, color = outline, style = Stroke(1.8f, join = StrokeJoin.Round))
        }
        DialogueExpression.SURPRISED -> {
            drawOval(
                color = Color(0xFFC95A6E),
                topLeft = Offset(cx - w * 0.015f, mouthY - 4f),
                size = Size(w * 0.030f, 11f)
            )
            drawOval(
                color = outline,
                topLeft = Offset(cx - w * 0.015f, mouthY - 4f),
                size = Size(w * 0.030f, 11f),
                style = Stroke(1.6f)
            )
        }
        DialogueExpression.CURIOUS -> {
            drawCircle(color = Color(0xFFD56D7F), radius = 3.6f, center = Offset(cx, mouthY + 1f))
            drawCircle(color = outline, radius = 3.6f, center = Offset(cx, mouthY + 1f), style = Stroke(1.5f))
        }
        DialogueExpression.DETERMINED -> {
            drawArc(
                color = outline,
                startAngle = 15f,
                sweepAngle = 135f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.025f, mouthY - 4f),
                size = Size(w * 0.052f, 8f),
                style = Stroke(width = 2.0f, cap = StrokeCap.Round)
            )
        }
        DialogueExpression.SHY -> {
            // Slight pout / shy curve like the attached expression
            drawArc(
                color = outline,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.018f, mouthY - 1f),
                size = Size(w * 0.036f, 6f),
                style = Stroke(width = 2.0f, cap = StrokeCap.Round)
            )
        }
        DialogueExpression.NEUTRAL -> {
            drawLine(
                color = outline,
                start = Offset(cx - w * 0.022f, mouthY),
                end = Offset(cx + w * 0.022f, mouthY),
                strokeWidth = 2.0f,
                cap = StrokeCap.Round
            )
        }
    }
}
