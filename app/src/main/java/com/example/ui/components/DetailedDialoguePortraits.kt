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
        targetValue = if (isActiveSpeaker) 1.0f else 0.91f,
        animationSpec = tween(220),
        label = "selene_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (isActiveSpeaker) 1.0f else 0.56f,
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
        val cx = w * 0.49f

        // Colored variable-weight lineart (warm rosewood-brown like Reference #3!)
        val hairInk = Color(0xFF7B334E)
        val skinInk = Color(0xFF9E5A50)
        val clothInk = Color(0xFF34272F)

        val hairHi = Color(0xFFFFE0EE)
        val hairMid = Color(0xFFF09EC1)
        val hairShade = Color(0xFFC36B93)
        val skin = Color(0xFFFFECE0)
        val skinShade = Color(0xFFE7BEA9)

        // Flowing left & right twin-tails with tapered spiky locks & fluttering crimson ribbons
        val farTail = Path().apply {
            moveTo(cx + w * 0.14f, h * 0.21f)
            cubicTo(cx + w * 0.30f, h * 0.18f, cx + w * 0.36f, h * 0.30f, cx + w * 0.28f, h * 0.39f)
            lineTo(cx + w * 0.24f, h * 0.34f)
            quadraticTo(cx + w * 0.21f, h * 0.38f, cx + w * 0.15f, h * 0.31f)
            close()
        }
        drawPath(farTail, Brush.verticalGradient(listOf(hairMid, hairShade)))
        drawPath(farTail, color = hairInk, style = Stroke(2.0f, join = StrokeJoin.Round))

        val nearTail = Path().apply {
            moveTo(cx - w * 0.17f, h * 0.19f)
            cubicTo(cx - w * 0.38f, h * 0.11f, cx - w * 0.44f, h * 0.26f, cx - w * 0.42f, h * 0.34f)
            lineTo(cx - w * 0.34f, h * 0.30f)
            lineTo(cx - w * 0.36f, h * 0.38f)
            cubicTo(cx - w * 0.28f, h * 0.37f, cx - w * 0.22f, h * 0.31f, cx - w * 0.18f, h * 0.29f)
            close()
        }
        drawPath(nearTail, Brush.verticalGradient(listOf(hairHi, hairMid, hairShade)))
        drawPath(nearTail, color = hairInk, style = Stroke(2.2f, join = StrokeJoin.Round))

        // Fluttering tail ribbons
        drawLine(Color(0xFFC2213C), Offset(cx - w * 0.19f, h * 0.21f), Offset(cx - w * 0.44f, h * 0.38f), 2.8f, StrokeCap.Round)
        drawLine(Color(0xFFC2213C), Offset(cx - w * 0.19f, h * 0.22f), Offset(cx - w * 0.38f, h * 0.41f), 2.3f, StrokeCap.Round)
        drawLine(Color(0xFFC2213C), Offset(cx + w * 0.17f, h * 0.22f), Offset(cx + w * 0.38f, h * 0.34f), 2.6f, StrokeCap.Round)

        // Draped back bob framing neck & shoulders
        val backHair = Path().apply {
            moveTo(cx - w * 0.22f, h * 0.24f)
            cubicTo(cx - w * 0.27f, h * 0.41f, cx - w * 0.24f, h * 0.54f, cx - w * 0.15f, h * 0.57f)
            quadraticTo(cx, h * 0.55f, cx + w * 0.18f, h * 0.56f)
            cubicTo(cx + w * 0.26f, h * 0.51f, cx + w * 0.26f, h * 0.38f, cx + w * 0.20f, h * 0.24f)
            close()
        }
        drawPath(backHair, color = hairShade)
        drawPath(backHair, color = hairInk, style = Stroke(2.1f, join = StrokeJoin.Round))

        // Expressive bent arms on hips (inspired by Reference #3's natural anime stance!)
        val coatMid = Color(0xFF2D6B65)
        val coatShadow = Color(0xFF1A4340)
        val leftSleeve = Path().apply {
            moveTo(cx - w * 0.17f, h * 0.54f)
            lineTo(cx - w * 0.36f, h * 0.77f)
            lineTo(cx - w * 0.20f, h * 0.96f)
            lineTo(cx - w * 0.11f, h * 0.90f)
            lineTo(cx - w * 0.23f, h * 0.76f)
            lineTo(cx - w * 0.13f, h * 0.64f)
            close()
        }
        val rightSleeve = Path().apply {
            moveTo(cx + w * 0.15f, h * 0.53f)
            lineTo(cx + w * 0.34f, h * 0.76f)
            lineTo(cx + w * 0.20f, h * 0.94f)
            lineTo(cx + w * 0.12f, h * 0.88f)
            lineTo(cx + w * 0.22f, h * 0.75f)
            lineTo(cx + w * 0.13f, h * 0.63f)
            close()
        }
        drawPath(leftSleeve, Brush.verticalGradient(listOf(coatMid, coatShadow)))
        drawPath(leftSleeve, color = clothInk, style = Stroke(2.2f, join = StrokeJoin.Round))
        // Sleeve crease ticks at elbow
        drawLine(clothInk.copy(alpha = 0.7f), Offset(cx - w * 0.30f, h * 0.76f), Offset(cx - w * 0.24f, h * 0.74f), 1.6f, StrokeCap.Round)

        drawPath(rightSleeve, Brush.verticalGradient(listOf(coatMid, coatShadow)))
        drawPath(rightSleeve, color = clothInk, style = Stroke(2.2f, join = StrokeJoin.Round))
        drawLine(clothInk.copy(alpha = 0.7f), Offset(cx + w * 0.28f, h * 0.75f), Offset(cx + w * 0.22f, h * 0.73f), 1.6f, StrokeCap.Round)

        // Tailored guild blazer & open vest
        val torso = Path().apply {
            moveTo(cx - w * 0.17f, h * 0.54f)
            quadraticTo(cx - w * 0.08f, h * 0.49f, cx + w * 0.01f, h * 0.50f)
            quadraticTo(cx + w * 0.10f, h * 0.49f, cx + w * 0.16f, h * 0.53f)
            lineTo(cx + w * 0.14f, h * 0.79f)
            lineTo(cx + w * 0.18f, h * 1.02f)
            lineTo(cx - w * 0.16f, h * 1.02f)
            lineTo(cx - w * 0.13f, h * 0.80f)
            close()
        }
        drawPath(torso, Brush.verticalGradient(listOf(coatMid, coatShadow)))
        drawPath(torso, color = clothInk, style = Stroke(2.2f, join = StrokeJoin.Round))

        // Inner cream knit vest + V-lapels
        val vest = Path().apply {
            moveTo(cx - w * 0.06f, h * 0.51f)
            lineTo(cx + w * 0.08f, h * 0.51f)
            lineTo(cx + w * 0.01f, h * 0.78f)
            close()
        }
        drawPath(vest, color = Color(0xFFF3E6D8))
        drawPath(vest, color = clothInk, style = Stroke(1.6f))
        // Subtle knit diamond texture lines
        drawLine(Color(0xFFD5B59B), Offset(cx - w * 0.02f, h * 0.61f), Offset(cx + w * 0.04f, h * 0.66f), 1.2f)
        drawLine(Color(0xFFD5B59B), Offset(cx + w * 0.04f, h * 0.61f), Offset(cx - w * 0.02f, h * 0.66f), 1.2f)

        // Brass guild coat buttons
        drawCircle(ImperialGold, w * 0.012f, Offset(cx + w * 0.02f, h * 0.85f))
        drawCircle(ImperialGold, w * 0.012f, Offset(cx + w * 0.02f, h * 0.92f))

        // Crisp folded white shirt collar & delicate crimson ribbon tie
        val lCollar = Path().apply { moveTo(cx - w * 0.06f, h * 0.49f); lineTo(cx - w * 0.12f, h * 0.56f); lineTo(cx - w * 0.01f, h * 0.59f); close() }
        val rCollar = Path().apply { moveTo(cx + w * 0.07f, h * 0.49f); lineTo(cx + w * 0.12f, h * 0.56f); lineTo(cx + w * 0.02f, h * 0.59f); close() }
        drawPath(lCollar, Color(0xFFF9FBFF)); drawPath(lCollar, clothInk, style = Stroke(1.7f, join = StrokeJoin.Round))
        drawPath(rCollar, Color(0xFFF9FBFF)); drawPath(rCollar, clothInk, style = Stroke(1.7f, join = StrokeJoin.Round))

        // Hand-inked crimson ribbon bow
        val ribbonRed = Color(0xFFC8243E)
        drawLine(ribbonRed, Offset(cx + w * 0.01f, h * 0.57f), Offset(cx - w * 0.05f, h * 0.68f), 3.6f, StrokeCap.Round)
        drawLine(ribbonRed, Offset(cx + w * 0.01f, h * 0.57f), Offset(cx + w * 0.07f, h * 0.67f), 3.6f, StrokeCap.Round)
        drawOval(ribbonRed, Offset(cx - w * 0.055f, h * 0.55f), Size(w * 0.05f, h * 0.036f), style = Stroke(2.6f))
        drawOval(ribbonRed, Offset(cx + w * 0.015f, h * 0.55f), Size(w * 0.05f, h * 0.036f), style = Stroke(2.6f))
        drawCircle(ribbonRed, w * 0.015f, Offset(cx + w * 0.01f, h * 0.57f))

        // Slender angled neck + soft triangular chin cast shadow + collarbone ticks
        val neckPath = Path().apply {
            moveTo(cx - w * 0.048f, h * 0.41f)
            lineTo(cx + w * 0.045f, h * 0.41f)
            lineTo(cx + w * 0.052f, h * 0.52f)
            quadraticTo(cx, h * 0.54f, cx - w * 0.052f, h * 0.52f)
            close()
        }
        drawPath(neckPath, Brush.verticalGradient(listOf(skinShade, skin)))
        drawPath(neckPath, color = skinInk, style = Stroke(1.6f))

        // 3/4 Hand-Drawn Anime Face (angled slightly right toward player!)
        val faceW = w * 0.175f
        val headTop = h * 0.135f
        val chinY = h * 0.465f
        val chinX = cx + w * 0.022f
        val headPath = Path().apply {
            moveTo(cx, headTop)
            cubicTo(cx + faceW * 1.02f, headTop, cx + faceW * 0.96f, h * 0.34f, chinX + faceW * 0.42f, chinY - h * 0.035f)
            quadraticTo(chinX, chinY + h * 0.012f, chinX - faceW * 0.58f, chinY - h * 0.032f)
            cubicTo(cx - faceW * 1.04f, h * 0.34f, cx - faceW * 1.02f, headTop, cx, headTop)
            close()
        }
        drawPath(headPath, Brush.verticalGradient(listOf(skin, skin, skinShade.copy(alpha = 0.65f))))
        drawPath(headPath, color = skinInk, style = Stroke(2.0f, join = StrokeJoin.Round))

        // Left ear peeking delicately
        drawOval(skinShade, Offset(cx - faceW * 1.06f, h * 0.31f), Size(w * 0.038f, h * 0.068f))
        drawOval(skinInk, Offset(cx - faceW * 1.06f, h * 0.31f), Size(w * 0.038f, h * 0.068f), style = Stroke(1.6f))

        // Soft cheek blush & tiny anime hatch marks
        val blushAlpha = if (expression == DialogueExpression.SHY) 0.55f else 0.32f
        drawOval(
            brush = Brush.radialGradient(listOf(Color(0xFFFF869C).copy(alpha = blushAlpha), Color.Transparent)),
            topLeft = Offset(cx - faceW * 0.68f, h * 0.335f),
            size = Size(faceW * 0.48f, h * 0.055f)
        )
        drawOval(
            brush = Brush.radialGradient(listOf(Color(0xFFFF869C).copy(alpha = blushAlpha), Color.Transparent)),
            topLeft = Offset(cx + faceW * 0.30f, h * 0.335f),
            size = Size(faceW * 0.42f, h * 0.052f)
        )
        if (expression == DialogueExpression.SHY || expression == DialogueExpression.HAPPY) {
            listOf(-0.46f, -0.36f, 0.46f, 0.56f).forEach { ox ->
                drawLine(
                    Color(0xFFE06E84).copy(alpha = 0.55f),
                    Offset(cx + faceW * ox, h * 0.368f),
                    Offset(cx + faceW * (ox - 0.06f), h * 0.352f),
                    1.3f,
                    StrokeCap.Round
                )
            }
        }

        // 3/4 Hand-Drawn Anime Eyes (near eye full width, far eye slightly foreshortened!)
        drawThreeQuarterAnimeEyes(
            leftEyeX = cx - w * 0.064f,
            rightEyeX = cx + w * 0.088f,
            eyeY = h * 0.322f,
            nearEyeW = w * 0.066f,
            farEyeW = w * 0.057f,
            eyeH = h * 0.054f,
            irisDark = Color(0xFF14564C),
            irisMid = Color(0xFF2EA98F),
            irisLight = Color(0xFFAEFBE5),
            browColor = hairInk,
            expression = expression,
            lashInk = Color(0xFF3E1C28),
            hasAstralGlow = false
        )

        // Small anime nose highlight & expressive mouth
        drawLine(skinInk, Offset(chinX + w * 0.008f, h * 0.358f), Offset(chinX + w * 0.013f, h * 0.368f), 1.6f, StrokeCap.Round)
        drawAnimeMouth(cx = chinX, mouthY = h * 0.408f, w = w, expression = expression, ink = skinInk)

        // Multi-strand feathered hand-drawn bangs + sweeping anime highlight + crimson X clip
        val bangs = Path().apply {
            moveTo(cx - faceW * 1.15f, h * 0.35f)
            cubicTo(cx - faceW * 1.16f, h * 0.08f, cx + faceW * 1.12f, h * 0.08f, cx + faceW * 1.08f, h * 0.33f)
            lineTo(cx + faceW * 0.88f, h * 0.41f)
            lineTo(cx + faceW * 0.72f, h * 0.25f)
            lineTo(cx + faceW * 0.44f, h * 0.32f)
            lineTo(cx + faceW * 0.20f, h * 0.22f)
            lineTo(cx - faceW * 0.02f, h * 0.34f)
            lineTo(cx - faceW * 0.26f, h * 0.24f)
            lineTo(cx - faceW * 0.56f, h * 0.34f)
            lineTo(cx - faceW * 0.86f, h * 0.44f)
            close()
        }
        drawPath(bangs, Brush.verticalGradient(listOf(hairHi, hairMid, hairShade.copy(alpha = 0.85f))))
        // Wispy strand divider lines inside hair
        drawLine(hairInk.copy(alpha = 0.45f), Offset(cx - w * 0.06f, h * 0.16f), Offset(cx - w * 0.09f, h * 0.28f), 1.4f)
        drawLine(hairInk.copy(alpha = 0.45f), Offset(cx + w * 0.06f, h * 0.16f), Offset(cx + w * 0.08f, h * 0.27f), 1.4f)
        // Broken glossy anime hair highlight
        drawArc(Color.White.copy(alpha = 0.62f), 205f, 48f, false, Offset(cx - faceW * 0.72f, h * 0.145f), Size(faceW * 1.35f, h * 0.10f), style = Stroke(3.8f, cap = StrokeCap.Round))
        drawArc(Color.White.copy(alpha = 0.58f), 265f, 44f, false, Offset(cx - faceW * 0.72f, h * 0.145f), Size(faceW * 1.35f, h * 0.10f), style = Stroke(3.2f, cap = StrokeCap.Round))
        drawPath(bangs, color = hairInk, style = Stroke(2.1f, join = StrokeJoin.Round))

        // Crimson X hair clip angled gracefully
        drawLine(Color(0xFFC2213C), Offset(cx - w * 0.04f, h * 0.185f), Offset(cx + w * 0.015f, h * 0.228f), 3.0f, StrokeCap.Round)
        drawLine(Color(0xFFC2213C), Offset(cx + w * 0.015f, h * 0.185f), Offset(cx - w * 0.04f, h * 0.228f), 3.0f, StrokeCap.Round)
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
        targetValue = if (isActiveSpeaker) 1.0f else 0.91f,
        animationSpec = tween(220),
        label = "protagonist_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (isActiveSpeaker) 1.0f else 0.56f,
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
        val cx = w * 0.51f

        val hairBase = protagonist.hairColor.color
        val hairHi = protagonist.hairColor.highlightColor
        val hairInk = hairBase.copy(
            red = (hairBase.red * 0.45f).coerceAtLeast(0.14f),
            green = (hairBase.green * 0.42f).coerceAtLeast(0.10f),
            blue = (hairBase.blue * 0.48f).coerceAtLeast(0.14f)
        )
        val skin = protagonist.skinTone.color
        val skinShade = protagonist.skinTone.shadowColor
        val skinInk = Color(0xFF8C5348)
        val clothInk = Color(0xFF2D272B)

        val shoulderW = when (protagonist.gender) {
            GenderOption.MASCULINO -> w * 0.27f
            GenderOption.ANDROGINO -> w * 0.24f
            GenderOption.FEMININO -> w * 0.22f
        }

        // Back hair volume
        if (protagonist.hairStyle == HairStyleOption.LONGO_FLUIDO ||
            protagonist.hairStyle == HairStyleOption.ONDULADO_NOBRE ||
            protagonist.hairStyle == HairStyleOption.TRANCA_REAL
        ) {
            val back = Path().apply {
                moveTo(cx - w * 0.20f, h * 0.22f)
                cubicTo(cx - w * 0.27f, h * 0.44f, cx - w * 0.26f, h * 0.62f, cx - w * 0.17f, h * 0.67f)
                lineTo(cx + w * 0.18f, h * 0.67f)
                cubicTo(cx + w * 0.27f, h * 0.62f, cx + w * 0.26f, h * 0.44f, cx + w * 0.21f, h * 0.22f)
                close()
            }
            drawPath(back, color = hairBase)
            drawPath(back, color = hairInk, style = Stroke(2.1f, join = StrokeJoin.Round))
        } else if (protagonist.hairStyle == HairStyleOption.COQUE_GUERREIRO) {
            drawCircle(hairBase, w * 0.082f, Offset(cx + w * 0.02f, h * 0.105f))
            drawCircle(ImperialGold, w * 0.086f, Offset(cx + w * 0.02f, h * 0.105f), style = Stroke(2.0f))
        }

        // Draped Isekai traveler cloak & cream adventurer tunic with angled arms
        val cloak = Path().apply {
            moveTo(cx - shoulderW * 1.10f, h * 1.02f)
            quadraticTo(cx - shoulderW * 1.02f, h * 0.56f, cx - w * 0.09f, h * 0.50f)
            lineTo(cx + w * 0.09f, h * 0.50f)
            quadraticTo(cx + shoulderW * 1.04f, h * 0.56f, cx + shoulderW * 1.10f, h * 1.02f)
            close()
        }
        drawPath(cloak, Brush.verticalGradient(listOf(Color(0xFF537550), Color(0xFF314830))))
        drawPath(cloak, color = clothInk, style = Stroke(2.2f, join = StrokeJoin.Round))

        val tunic = Path().apply {
            moveTo(cx - shoulderW * 0.64f, h * 0.55f)
            lineTo(cx + shoulderW * 0.64f, h * 0.55f)
            lineTo(cx + shoulderW * 0.72f, h * 1.02f)
            lineTo(cx - shoulderW * 0.72f, h * 1.02f)
            close()
        }
        drawPath(tunic, Brush.verticalGradient(listOf(Color(0xFFEBE1CD), Color(0xFFCBBFA6))))
        drawPath(tunic, color = clothInk, style = Stroke(2.0f))

        // Cloth fold creases + diagonal leather baldric strap & brass buckle
        drawLine(Color(0xFFAE9F87), Offset(cx - shoulderW * 0.25f, h * 0.66f), Offset(cx - shoulderW * 0.12f, h * 0.78f), 1.6f, StrokeCap.Round)
        drawLine(
            color = Color(0xFF633E2B),
            start = Offset(cx + shoulderW * 0.58f, h * 0.54f),
            end = Offset(cx - shoulderW * 0.48f, h * 0.98f),
            strokeWidth = 8.5f,
            cap = StrokeCap.Round
        )
        drawCircle(ImperialGold, w * 0.023f, Offset(cx + w * 0.01f, h * 0.76f))
        drawCircle(clothInk, w * 0.024f, Offset(cx + w * 0.01f, h * 0.76f), style = Stroke(1.4f))

        // Neck + Ancient Tattoo
        val neckW = if (protagonist.gender == GenderOption.MASCULINO) w * 0.115f else w * 0.092f
        val neckPath = Path().apply {
            moveTo(cx - neckW * 0.5f, h * 0.42f)
            lineTo(cx + neckW * 0.5f, h * 0.42f)
            lineTo(cx + neckW * 0.56f, h * 0.53f)
            quadraticTo(cx, h * 0.55f, cx - neckW * 0.56f, h * 0.53f)
            close()
        }
        drawPath(neckPath, Brush.verticalGradient(listOf(skinShade, skin)))
        drawPath(neckPath, color = skinInk, style = Stroke(1.6f))
        if (PhysicalTraitOption.TATUAGEM_ANTIGA in protagonist.physicalTraits) {
            drawLine(AstralTeal, Offset(cx - neckW * 0.28f, h * 0.49f), Offset(cx + neckW * 0.28f, h * 0.49f), 2.1f)
            drawCircle(AstralTeal, 2.5f, Offset(cx, h * 0.52f))
        }

        // 3/4 Hand-Drawn Face facing gently left toward Selene
        val faceW = when (protagonist.gender) {
            GenderOption.MASCULINO -> w * 0.180f
            GenderOption.ANDROGINO -> w * 0.172f
            GenderOption.FEMININO -> w * 0.168f
        }
        val headTop = h * 0.135f
        val chinY = h * 0.465f
        val chinX = cx - w * 0.022f
        val jawFactor = when (protagonist.gender) {
            GenderOption.MASCULINO -> 0.66f
            GenderOption.ANDROGINO -> 0.59f
            GenderOption.FEMININO -> 0.54f
        }
        val headPath = Path().apply {
            moveTo(cx, headTop)
            cubicTo(cx + faceW * 1.03f, headTop, cx + faceW * 1.02f, h * 0.34f, chinX + faceW * jawFactor, chinY - h * 0.032f)
            quadraticTo(chinX, chinY + h * 0.012f, chinX - faceW * (jawFactor * 0.80f), chinY - h * 0.035f)
            cubicTo(cx - faceW * 0.96f, h * 0.34f, cx - faceW * 1.02f, headTop, cx, headTop)
            close()
        }

        // Ears (Elven or Human on right side)
        if (PhysicalTraitOption.ORELHAS_ELFICAS in protagonist.physicalTraits) {
            val rEar = Path().apply {
                moveTo(cx + faceW * 0.94f, h * 0.31f)
                lineTo(cx + faceW * 1.48f, h * 0.24f)
                lineTo(cx + faceW * 0.90f, h * 0.36f)
                close()
            }
            drawPath(rEar, skinShade); drawPath(rEar, skinInk, style = Stroke(1.8f))
        } else {
            drawOval(skinShade, Offset(cx + faceW * 0.86f, h * 0.31f), Size(w * 0.038f, h * 0.068f))
            drawOval(skinInk, Offset(cx + faceW * 0.86f, h * 0.31f), Size(w * 0.038f, h * 0.068f), style = Stroke(1.6f))
        }

        drawPath(headPath, Brush.verticalGradient(listOf(skin, skin, skinShade.copy(alpha = 0.65f))))
        drawPath(headPath, color = skinInk, style = Stroke(2.0f, join = StrokeJoin.Round))

        if (PhysicalTraitOption.SARDAS in protagonist.physicalTraits) {
            listOf(-0.52f, -0.36f, 0.32f, 0.48f).forEachIndexed { i, dx ->
                drawCircle(skinShade, 1.5f, Offset(chinX + faceW * dx, h * (0.355f + (i % 2) * 0.012f)))
            }
        }

        // 3/4 Hand-Drawn Eyes
        val eyeColor = protagonist.eyeColor.color
        val eyeGlow = protagonist.eyeColor.glowColor
        drawThreeQuarterAnimeEyes(
            leftEyeX = cx - w * 0.088f,
            rightEyeX = cx + w * 0.064f,
            eyeY = h * 0.318f,
            nearEyeW = w * 0.065f,
            farEyeW = w * 0.056f,
            eyeH = if (protagonist.gender == GenderOption.FEMININO) h * 0.051f else h * 0.045f,
            irisDark = eyeColor.copy(red = eyeColor.red * 0.5f, green = eyeColor.green * 0.5f, blue = eyeColor.blue * 0.5f),
            irisMid = eyeColor,
            irisLight = eyeGlow,
            browColor = if (protagonist.hairStyle == HairStyleOption.CARECA) Color(0xFF533A30) else hairInk,
            expression = expression,
            lashInk = Color(0xFF281D24),
            hasAstralGlow = PhysicalTraitOption.OLHAR_ASTRAL in protagonist.physicalTraits
        )

        if (PhysicalTraitOption.CICATRIZ_OLHO in protagonist.physicalTraits) {
            drawLine(Color(0xFFA84B58), Offset(cx - w * 0.105f, h * 0.27f), Offset(cx - w * 0.065f, h * 0.37f), 2.5f, StrokeCap.Round)
        }
        if (PhysicalTraitOption.OCULOS_ERUDITO in protagonist.physicalTraits) {
            val gw = w * 0.082f
            val gh = h * 0.066f
            drawRoundRect(ImperialGold, Offset(cx - w * 0.088f - gw * 0.45f, h * 0.318f - gh * 0.5f), Size(gw * 0.90f, gh), CornerRadius(4f, 4f), style = Stroke(2.1f))
            drawRoundRect(ImperialGold, Offset(cx + w * 0.064f - gw * 0.50f, h * 0.318f - gh * 0.5f), Size(gw, gh), CornerRadius(4f, 4f), style = Stroke(2.1f))
            drawLine(ImperialGold, Offset(cx - w * 0.050f, h * 0.318f), Offset(cx + w * 0.023f, h * 0.318f), 1.9f)
        }

        drawLine(skinInk, Offset(chinX - w * 0.008f, h * 0.358f), Offset(chinX - w * 0.012f, h * 0.368f), 1.6f, StrokeCap.Round)
        drawAnimeMouth(cx = chinX, mouthY = h * 0.408f, w = w, expression = expression, ink = skinInk)

        if (PhysicalTraitOption.MARCA_RUNICA in protagonist.physicalTraits) {
            val ry = h * 0.222f
            val rx = cx - w * 0.015f
            val rune = Path().apply {
                moveTo(rx, ry - h * 0.016f); lineTo(rx + w * 0.015f, ry)
                lineTo(rx, ry + h * 0.016f); lineTo(rx - w * 0.015f, ry); close()
            }
            drawPath(rune, AstralTeal, style = Stroke(1.9f))
            drawCircle(AstralGoldLight, 2.0f, Offset(rx, ry))
        }

        // Front Hair or Clean Bald Dome
        if (protagonist.hairStyle == HairStyleOption.CARECA) {
            drawArc(Color.White.copy(alpha = 0.58f), 215f, 52f, false, Offset(cx - faceW * 0.65f, h * 0.148f), Size(faceW * 0.85f, h * 0.10f), style = Stroke(3.4f, cap = StrokeCap.Round))
        } else {
            val bangs = Path().apply {
                moveTo(cx - faceW * 1.08f, h * 0.31f)
                cubicTo(cx - faceW * 1.12f, h * 0.08f, cx + faceW * 1.14f, h * 0.08f, cx + faceW * 1.14f, h * 0.33f)
                when (protagonist.hairStyle) {
                    HairStyleOption.COQUE_GUERREIRO -> quadraticTo(cx, h * 0.20f, cx - faceW * 1.08f, h * 0.31f)
                    HairStyleOption.CORTE_ASSIMETRICO -> {
                        lineTo(cx + faceW * 0.88f, h * 0.40f)
                        lineTo(cx + faceW * 0.28f, h * 0.27f)
                        lineTo(cx - faceW * 0.38f, h * 0.23f)
                        lineTo(cx - faceW * 0.88f, h * 0.30f)
                    }
                    else -> {
                        lineTo(cx + faceW * 0.88f, h * 0.39f)
                        lineTo(cx + faceW * 0.56f, h * 0.25f)
                        lineTo(cx + faceW * 0.20f, h * 0.33f)
                        lineTo(cx - faceW * 0.12f, h * 0.22f)
                        lineTo(cx - faceW * 0.46f, h * 0.31f)
                        lineTo(cx - faceW * 0.82f, h * 0.36f)
                    }
                }
                close()
            }
            drawPath(bangs, Brush.verticalGradient(listOf(hairHi, hairBase)))
            drawArc(Color.White.copy(alpha = 0.50f), 205f, 88f, false, Offset(cx - faceW * 0.65f, h * 0.145f), Size(faceW * 1.25f, h * 0.095f), style = Stroke(3.2f, cap = StrokeCap.Round))
            drawPath(bangs, color = hairInk, style = Stroke(2.0f, join = StrokeJoin.Round))
        }
    }
}

private fun DrawScope.drawThreeQuarterAnimeEyes(
    leftEyeX: Float,
    rightEyeX: Float,
    eyeY: Float,
    nearEyeW: Float,
    farEyeW: Float,
    eyeH: Float,
    irisDark: Color,
    irisMid: Color,
    irisLight: Color,
    browColor: Color,
    expression: DialogueExpression,
    lashInk: Color,
    hasAstralGlow: Boolean
) {
    val openScaleY = when (expression) {
        DialogueExpression.SURPRISED -> 1.18f
        DialogueExpression.HAPPY -> 0.88f
        else -> 1.0f
    }
    val effectiveH = eyeH * openScaleY

    listOf(leftEyeX to nearEyeW, rightEyeX to farEyeW).forEach { (ex, ew) ->
        if (hasAstralGlow) {
            drawCircle(irisLight.copy(alpha = 0.36f), ew * 0.72f, Offset(ex, eyeY))
        }
        // Sclera with subtle upper eyelid shadow band
        drawOval(Color(0xFFFFFDF9), Offset(ex - ew * 0.52f, eyeY - effectiveH * 0.5f), Size(ew * 1.04f, effectiveH))
        val irisW = ew * 0.68f
        val irisH = effectiveH * 0.88f
        drawOval(
            Brush.verticalGradient(listOf(irisDark, irisMid, irisLight)),
            Offset(ex - irisW * 0.5f, eyeY - irisH * 0.46f),
            Size(irisW, irisH)
        )
        drawCircle(Color(0xFF19131C), irisW * 0.25f, Offset(ex, eyeY))
        drawCircle(Color.White, irisW * 0.23f, Offset(ex - irisW * 0.23f, eyeY - irisH * 0.22f))
        drawCircle(Color.White.copy(alpha = 0.88f), irisW * 0.11f, Offset(ex + irisW * 0.21f, eyeY + irisH * 0.22f))

        // Upper curved lash + subtle floating eyelid crease line
        drawArc(lashInk, 192f, 156f, false, Offset(ex - ew * 0.58f, eyeY - effectiveH * 0.56f), Size(ew * 1.16f, effectiveH * 0.90f), style = Stroke(3.1f, cap = StrokeCap.Round))
        drawArc(lashInk.copy(alpha = 0.42f), 205f, 130f, false, Offset(ex - ew * 0.50f, eyeY - effectiveH * 0.72f), Size(ew * 1.0f, effectiveH * 0.55f), style = Stroke(1.3f, cap = StrokeCap.Round))
    }

    val browY = eyeY - effectiveH * 0.82f
    val (innerDelta, outerDelta) = when (expression) {
        DialogueExpression.DETERMINED -> 3.2f to -2.8f
        DialogueExpression.SURPRISED -> -5.0f to -3.2f
        DialogueExpression.SHY, DialogueExpression.CURIOUS -> -2.8f to 2.2f
        else -> 0f to 1.4f
    }
    drawLine(browColor, Offset(leftEyeX - nearEyeW * 0.54f, browY + outerDelta), Offset(leftEyeX + nearEyeW * 0.45f, browY + innerDelta), 2.4f, StrokeCap.Round)
    drawLine(browColor, Offset(rightEyeX - farEyeW * 0.45f, browY + innerDelta), Offset(rightEyeX + farEyeW * 0.54f, browY + outerDelta), 2.4f, StrokeCap.Round)
}

private fun DrawScope.drawAnimeMouth(
    cx: Float,
    mouthY: Float,
    w: Float,
    expression: DialogueExpression,
    ink: Color
) {
    when (expression) {
        DialogueExpression.HAPPY -> {
            val smile = Path().apply {
                moveTo(cx - w * 0.028f, mouthY - 1.5f)
                quadraticTo(cx, mouthY + 11f, cx + w * 0.028f, mouthY - 1.5f)
                close()
            }
            drawPath(smile, Color(0xFFDF7282))
            drawPath(smile, ink, style = Stroke(1.6f, join = StrokeJoin.Round))
        }
        DialogueExpression.SURPRISED -> {
            drawOval(Color(0xFFC95A6E), Offset(cx - w * 0.013f, mouthY - 3.5f), Size(w * 0.026f, 9.5f))
            drawOval(ink, Offset(cx - w * 0.013f, mouthY - 3.5f), Size(w * 0.026f, 9.5f), style = Stroke(1.5f))
        }
        DialogueExpression.CURIOUS -> {
            drawCircle(Color(0xFFD56D7F), 3.3f, Offset(cx, mouthY + 1f))
            drawCircle(ink, 3.3f, Offset(cx, mouthY + 1f), style = Stroke(1.4f))
        }
        DialogueExpression.DETERMINED -> {
            drawArc(ink, 15f, 135f, false, Offset(cx - w * 0.023f, mouthY - 3f), Size(w * 0.048f, 7.5f), style = Stroke(1.9f, cap = StrokeCap.Round))
        }
        DialogueExpression.SHY -> {
            drawArc(ink, 200f, 140f, false, Offset(cx - w * 0.016f, mouthY), Size(w * 0.032f, 5.5f), style = Stroke(1.8f, cap = StrokeCap.Round))
        }
        DialogueExpression.NEUTRAL -> {
            drawLine(ink, Offset(cx - w * 0.020f, mouthY), Offset(cx + w * 0.020f, mouthY), 1.8f, StrokeCap.Round)
        }
    }
}
