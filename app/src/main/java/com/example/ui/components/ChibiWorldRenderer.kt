package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.data.model.GenderOption
import com.example.data.model.HairStyleOption
import com.example.data.model.PhysicalTraitOption
import com.example.data.model.ProtagonistDraft
import com.example.game.FacingDirection
import com.example.game.FloatingNumber
import com.example.game.InteractableType
import com.example.game.MagicImpactBurst
import com.example.game.MagicProjectile
import com.example.game.MeadowProp
import com.example.game.MeadowPropKind
import com.example.game.TestWorldUiState
import com.example.game.Wildflower
import com.example.game.WorldTree
import com.example.ui.theme.AstralGoldLight
import com.example.ui.theme.AstralTeal
import com.example.ui.theme.ImperialGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private sealed class RenderEntity(val sortY: Float) {
    class Tree(val tree: WorldTree) : RenderEntity(tree.y)
    class Prop(val prop: MeadowProp) : RenderEntity(prop.y)
    class Sign(val x: Float, val y: Float, val highlighted: Boolean) : RenderEntity(y)
    class Dummy(val x: Float, val y: Float, val hitFlash: Float, val highlighted: Boolean) : RenderEntity(y)
    class SeleneNpc(
        val x: Float,
        val y: Float,
        val facing: FacingDirection,
        val highlighted: Boolean
    ) : RenderEntity(y)

    class Player(
        val x: Float,
        val y: Float,
        val facing: FacingDirection,
        val isMoving: Boolean,
        val walkCycle: Float,
        val attackAnim: Float,
        val castAnim: Float,
        val protagonist: ProtagonistDraft
    ) : RenderEntity(y)
}

@Composable
fun ChibiWorldRenderer(
    state: TestWorldUiState,
    ambientTime: Float,
    modifier: Modifier = Modifier
) {
    val damagePaintStroke = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            style = Paint.Style.STROKE
            strokeWidth = 4.5f
            color = android.graphics.Color.rgb(42, 29, 25)
        }
    }
    val damagePaintFill = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            style = Paint.Style.FILL
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val scale = (size.height / 440f).coerceIn(0.85f, 3.2f)
        val viewW = size.width / scale
        val viewH = size.height / scale

        val maxCamX = (state.worldWidth - viewW).coerceAtLeast(0f)
        val maxCamY = (state.worldHeight - viewH).coerceAtLeast(0f)
        val camX = if (maxCamX == 0f) -(viewW - state.worldWidth) * 0.5f
        else (state.playerX - viewW * 0.5f).coerceIn(0f, maxCamX)
        val camY = if (maxCamY == 0f) -(viewH - state.worldHeight) * 0.5f
        else (state.playerY - viewH * 0.5f).coerceIn(0f, maxCamY)

        // Cozy woodland base backdrop
        drawRect(color = Color(0xFF476332))

        withTransform({
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            translate(left = -camX, top = -camY)
        }) {
            drawHandPaintedMeadow(state, ambientTime)
            drawWildflowersAndClovers(state.flowers, ambientTime)

            val entities = buildList {
                state.trees.forEach { add(RenderEntity.Tree(it)) }
                state.props.forEach { add(RenderEntity.Prop(it)) }
                add(RenderEntity.Sign(state.signX, state.signY, state.nearbyInteractable == InteractableType.SIGNPOST))
                add(
                    RenderEntity.Dummy(
                        state.dummyX,
                        state.dummyY,
                        state.dummyHitFlashSec,
                        state.nearbyInteractable == InteractableType.TRAINING_DUMMY
                    )
                )
                add(
                    RenderEntity.SeleneNpc(
                        state.npcX,
                        state.npcY,
                        state.npcFacing,
                        state.nearbyInteractable == InteractableType.NPC_SELENE
                    )
                )
                add(
                    RenderEntity.Player(
                        state.playerX,
                        state.playerY,
                        state.facing,
                        state.isMoving,
                        state.walkCycle,
                        state.attackAnimSec,
                        state.castAnimSec,
                        state.protagonist
                    )
                )
            }.sortedBy { it.sortY }

            entities.forEach { entity ->
                when (entity) {
                    is RenderEntity.Tree -> drawHandDrawnTree(entity.tree, ambientTime)
                    is RenderEntity.Prop -> drawMeadowProp(entity.prop)
                    is RenderEntity.Sign -> drawSignpost(entity.x, entity.y, entity.highlighted, ambientTime)
                    is RenderEntity.Dummy -> drawTrainingDummy(entity.x, entity.y, entity.hitFlash, entity.highlighted)
                    is RenderEntity.SeleneNpc -> drawHandInkedChibiSelene(
                        entity.x,
                        entity.y,
                        entity.facing,
                        entity.highlighted,
                        ambientTime
                    )
                    is RenderEntity.Player -> drawHandInkedChibiProtagonist(
                        entity.x,
                        entity.y,
                        entity.facing,
                        entity.isMoving,
                        entity.walkCycle,
                        entity.attackAnim,
                        entity.castAnim,
                        entity.protagonist,
                        ambientTime
                    )
                }
            }

            state.projectiles.forEach { drawMagicOrb(it) }
            state.bursts.forEach { drawImpactBurst(it) }
            state.floatingNumbers.forEach { drawFloatingDamage(it, damagePaintStroke, damagePaintFill) }
            drawSunlitMotes(state.worldWidth, state.worldHeight, ambientTime)
        }
    }
}

private fun DrawScope.drawHandPaintedMeadow(state: TestWorldUiState, ambientTime: Float) {
    // Warm sage-meadow grass base (inspired by hand-painted cozy RPGs)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF6B8E44), Color(0xFF759A4B), Color(0xFF62843E))
        ),
        topLeft = Offset.Zero,
        size = Size(state.worldWidth, state.worldHeight)
    )

    // Subtle painterly moss & meadow value variations (soft organic blotches)
    val mossBlotches = listOf(
        Triple(280f, 340f, 145f) to Color(0xFF5B7B3A),
        Triple(650f, 430f, 185f) to Color(0xFF81A754),
        Triple(1020f, 420f, 160f) to Color(0xFF7CA251),
        Triple(820f, 670f, 175f) to Color(0xFF5D7F3C),
        Triple(490f, 650f, 130f) to Color(0xFF7DA352),
        Triple(1180f, 640f, 145f) to Color(0xFF587638)
    )
    mossBlotches.forEach { (geom, tint) ->
        drawOval(
            color = tint.copy(alpha = 0.42f),
            topLeft = Offset(geom.first - geom.third, geom.second - geom.third * 0.68f),
            size = Size(geom.third * 2f, geom.third * 1.36f)
        )
    }

    // Organic hand-drawn sandy clearing & connecting footpath (scalloped dirt lobes)
    val dirtLobes = listOf(
        Triple(540f, 480f, 62f),
        Triple(635f, 515f, 88f),
        Triple(730f, 510f, 76f),
        Triple(830f, 495f, 72f),
        Triple(935f, 518f, 68f),
        Triple(1035f, 526f, 76f),
        Triple(670f, 565f, 68f)
    )
    // Dirt shadow rim
    dirtLobes.forEach { (dx, dy, r) ->
        drawOval(
            color = Color(0xFF9F8156),
            topLeft = Offset(dx - r * 1.12f, dy - r * 0.68f),
            size = Size(r * 2.24f, r * 1.36f)
        )
    }
    // Warm packed earth
    dirtLobes.forEach { (dx, dy, r) ->
        drawOval(
            color = Color(0xFFCBB184),
            topLeft = Offset(dx - r * 1.03f, dy - r * 0.61f),
            size = Size(r * 2.06f, r * 1.22f)
        )
    }
    // Sunlit inner sand highlights
    dirtLobes.forEachIndexed { idx, (dx, dy, r) ->
        drawOval(
            color = Color(0xFFD9C398).copy(alpha = 0.72f),
            topLeft = Offset(dx - r * 0.72f + (idx % 2) * 8f, dy - r * 0.38f),
            size = Size(r * 1.44f, r * 0.76f)
        )
    }

    // Tiny hand-drawn path pebbles
    val pebbles = listOf(
        Triple(590f, 525f, 4.5f), Triple(645f, 560f, 3.8f), Triple(775f, 518f, 5.2f),
        Triple(885f, 530f, 4.0f), Triple(985f, 542f, 4.6f), Triple(710f, 488f, 3.6f)
    )
    pebbles.forEach { (px, py, pr) ->
        drawOval(Color(0xFF8A7B6A), Offset(px - pr, py - pr * 0.65f), Size(pr * 2f, pr * 1.3f))
        drawOval(Color(0xFFB5A996), Offset(px - pr * 0.7f, py - pr * 0.5f), Size(pr * 1.3f, pr * 0.8f))
    }

    // Weathered stone summoning flagstone ring near spawn (integrated into dirt & grass)
    val flagCenter = Offset(660f, 540f)
    for (i in 0 until 8) {
        val a = (i * PI / 4.0).toFloat()
        val sx = flagCenter.x + cos(a) * 44f
        val sy = flagCenter.y + sin(a) * 28f
        drawOval(color = Color(0xFF6B6E68), topLeft = Offset(sx - 9f, sy - 5.5f), size = Size(18f, 11f))
        drawOval(color = Color(0xFF93968D), topLeft = Offset(sx - 7f, sy - 4.5f), size = Size(14f, 8.5f))
    }

    // Hand-inked grass tufts scattered warmly across the meadow
    for (i in 0 until 54) {
        val gx = 155f + ((i * 193 + 29) % 1190)
        val gy = 195f + ((i * 149 + 73) % 610)
        val sway = sin(ambientTime * 2.0f + i * 0.45f) * 2.0f
        drawLine(Color(0xFF47632D), Offset(gx, gy), Offset(gx - 4.5f + sway, gy - 8.5f), strokeWidth = 2.0f, cap = StrokeCap.Round)
        drawLine(Color(0xFF47632D), Offset(gx + 2.5f, gy + 1f), Offset(gx + 2f + sway, gy - 11f), strokeWidth = 2.0f, cap = StrokeCap.Round)
        drawLine(Color(0xFF8BB25B), Offset(gx + 5f, gy), Offset(gx + 7.5f + sway, gy - 7.5f), strokeWidth = 1.9f, cap = StrokeCap.Round)
    }

    // Natural clearing cliff bank along the upper rim (like Reference #2)
    val bankPath = Path().apply {
        moveTo(105f, 155f)
        lineTo(state.worldWidth - 105f, 155f)
        lineTo(state.worldWidth - 105f, 192f)
        for (step in 16 downTo 0) {
            val bx = 105f + (state.worldWidth - 210f) * (step / 16f)
            val by = 188f + ((step * 17) % 16)
            lineTo(bx, by)
        }
        close()
    }
    drawPath(bankPath, color = Color(0xFF6B483E))
    drawPath(bankPath, color = Color(0xFF3E2620), style = Stroke(width = 2.2f))
    // Grassy overhang edge along the top bank
    val grassLip = Path().apply {
        moveTo(105f, 130f)
        lineTo(state.worldWidth - 105f, 130f)
        lineTo(state.worldWidth - 105f, 162f)
        for (step in 18 downTo 0) {
            val bx = 105f + (state.worldWidth - 210f) * (step / 18f)
            val by = 160f + ((step * 13) % 14)
            lineTo(bx, by)
        }
        close()
    }
    drawPath(grassLip, color = Color(0xFF5D803D))
    drawPath(grassLip, color = Color(0xFF385225), style = Stroke(width = 2.2f))
}

private fun DrawScope.drawWildflowersAndClovers(flowers: List<Wildflower>, ambientTime: Float) {
    flowers.forEach { flower ->
        val swayX = sin(ambientTime * 2.1f + flower.phaseOffset) * 1.5f
        val cx = flower.x + swayX
        val cy = flower.y
        val r = flower.size
        // Tiny leaf base
        drawOval(Color(0xFF47692E), Offset(cx - r * 0.9f, cy + r * 0.1f), Size(r * 1.8f, r * 0.8f))
        val petalColor = when (flower.colorType) {
            0 -> Color(0xFFFFF8E6)
            1 -> Color(0xFFAEDCE8)
            2 -> Color(0xFFF6D668)
            else -> Color(0xFFF8B9C7)
        }
        val ink = Color(0xFF4D4234)
        for (p in 0 until 5) {
            val angle = (p * 2.0 * PI / 5.0).toFloat()
            val px = cx + cos(angle) * r * 0.56f
            val py = cy + sin(angle) * r * 0.56f
            drawCircle(color = petalColor, radius = r * 0.44f, center = Offset(px, py))
            drawCircle(color = ink.copy(alpha = 0.45f), radius = r * 0.44f, center = Offset(px, py), style = Stroke(0.9f))
        }
        drawCircle(color = Color(0xFFE09F36), radius = r * 0.34f, center = Offset(cx, cy))
    }
}

private fun DrawScope.drawMeadowProp(prop: MeadowProp) {
    val s = prop.scale
    val x = prop.x
    val y = prop.y
    val rockInk = Color(0xFF3E2924)
    val woodInk = Color(0xFF422C21)

    when (prop.kind) {
        MeadowPropKind.ROCK_LEDGE -> {
            val cliff = Path().apply {
                moveTo(x - 62f * s, y + 14f * s)
                lineTo(x - 54f * s, y - 16f * s)
                lineTo(x + 54f * s, y - 18f * s)
                lineTo(x + 64f * s, y + 14f * s)
                close()
            }
            drawPath(cliff, color = Color(0xFF6B483E))
            drawPath(cliff, color = rockInk, style = Stroke(2.2f, join = StrokeJoin.Round))
            // Vertical rock cracks
            drawLine(Color(0xFF4C3028), Offset(x - 22f * s, y - 8f * s), Offset(x - 26f * s, y + 12f * s), 2f)
            drawLine(Color(0xFF4C3028), Offset(x + 18f * s, y - 10f * s), Offset(x + 15f * s, y + 12f * s), 2f)
            // Moss cap
            drawOval(Color(0xFF5F843F), Offset(x - 56f * s, y - 24f * s), Size(112f * s, 16f * s))
            drawOval(Color(0xFF355022), Offset(x - 56f * s, y - 24f * s), Size(112f * s, 16f * s), style = Stroke(2f))
        }
        MeadowPropKind.FALLEN_LOG -> {
            drawOval(Color(0x3D1E2E14), Offset(x - 36f * s, y + 2f * s), Size(74f * s, 16f * s))
            drawRoundRect(
                color = Color(0xFF7B543D),
                topLeft = Offset(x - 34f * s, y - 14f * s),
                size = Size(68f * s, 20f * s),
                cornerRadius = CornerRadius(9f, 9f)
            )
            drawRoundRect(
                color = woodInk,
                topLeft = Offset(x - 34f * s, y - 14f * s),
                size = Size(68f * s, 20f * s),
                cornerRadius = CornerRadius(9f, 9f),
                style = Stroke(2.2f)
            )
            // Bark grain & moss patches
            drawLine(Color(0xFF5A3B29), Offset(x - 16f * s, y - 6f * s), Offset(x + 12f * s, y - 6f * s), 1.8f)
            drawOval(Color(0xFF6B9343), Offset(x - 14f * s, y - 17f * s), Size(24f * s, 9f * s))
            drawOval(Color(0xFFD2AF7E), Offset(x + 24f * s, y - 13f * s), Size(11f * s, 18f * s))
            drawOval(woodInk, Offset(x + 24f * s, y - 13f * s), Size(11f * s, 18f * s), style = Stroke(1.8f))
        }
        MeadowPropKind.STUMP -> {
            drawOval(Color(0x3D1E2E14), Offset(x - 21f * s, y - 2f * s), Size(42f * s, 13f * s))
            val stump = Path().apply {
                moveTo(x - 16f * s, y + 4f * s)
                lineTo(x - 13f * s, y - 17f * s)
                lineTo(x + 13f * s, y - 17f * s)
                lineTo(x + 16f * s, y + 4f * s)
                close()
            }
            drawPath(stump, color = Color(0xFF77513A))
            drawPath(stump, color = woodInk, style = Stroke(2.1f))
            // Cut top with rings
            drawOval(Color(0xFFD6B586), Offset(x - 13f * s, y - 22f * s), Size(26f * s, 11f * s))
            drawOval(woodInk, Offset(x - 13f * s, y - 22f * s), Size(26f * s, 11f * s), style = Stroke(1.9f))
            drawOval(Color(0xFFA88355), Offset(x - 7f * s, y - 19f * s), Size(14f * s, 5.5f * s), style = Stroke(1.2f))
        }
        MeadowPropKind.BOULDER -> {
            drawOval(Color(0x3D1E2E14), Offset(x - 24f * s, y - 1f * s), Size(48f * s, 14f * s))
            val rock = Path().apply {
                moveTo(x - 21f * s, y + 4f * s)
                cubicTo(x - 24f * s, y - 14f * s, x - 8f * s, y - 24f * s, x + 6f * s, y - 22f * s)
                cubicTo(x + 22f * s, y - 20f * s, x + 23f * s, y - 4f * s, x + 20f * s, y + 4f * s)
                close()
            }
            drawPath(rock, color = Color(0xFF8C8982))
            drawOval(Color(0xFFB3B0A8), Offset(x - 12f * s, y - 19f * s), Size(20f * s, 10f * s))
            drawPath(rock, color = Color(0xFF47443F), style = Stroke(2.2f, join = StrokeJoin.Round))
        }
        MeadowPropKind.MUSHROOMS -> {
            val spots = listOf(Triple(-8f, 0f, 1.0f), Triple(5f, 3f, 0.78f), Triple(11f, -3f, 0.68f))
            spots.forEach { (ox, oy, ms) ->
                val mx = x + ox * s
                val my = y + oy * s
                drawRoundRect(
                    color = Color(0xFFF3E7D2),
                    topLeft = Offset(mx - 2.4f * ms, my - 7f * ms),
                    size = Size(4.8f * ms, 8f * ms),
                    cornerRadius = CornerRadius(2f, 2f)
                )
                drawOval(Color(0xFFC94B3E), Offset(mx - 7f * ms, my - 13f * ms), Size(14f * ms, 8.5f * ms))
                drawOval(Color(0xFF4D241E), Offset(mx - 7f * ms, my - 13f * ms), Size(14f * ms, 8.5f * ms), style = Stroke(1.4f))
                drawCircle(Color(0xFFFFF4DC), radius = 1.4f * ms, center = Offset(mx - 2f * ms, my - 9.5f * ms))
                drawCircle(Color(0xFFFFF4DC), radius = 1.1f * ms, center = Offset(mx + 3f * ms, my - 8.5f * ms))
            }
        }
    }
}

private fun DrawScope.drawHandDrawnTree(tree: WorldTree, ambientTime: Float) {
    val s = tree.scale
    val cx = tree.x
    val baseY = tree.y
    val sway = sin(ambientTime * 1.3f + cx * 0.01f) * 2.2f * s

    // Cozy soft woodland shadow under canopy
    drawOval(
        color = Color(0x42213318),
        topLeft = Offset(cx - 56f * s, baseY - 12f * s),
        size = Size(112f * s, 32f * s)
    )

    // Gnarled reddish-brown bark trunk with root flare (matching Reference #2!)
    val trunkInk = Color(0xFF3E261E)
    val trunkPath = Path().apply {
        moveTo(cx - 21f * s, baseY + 8f * s)
        quadraticTo(cx - 13f * s, baseY - 10f * s, cx - 12f * s, baseY - 42f * s)
        lineTo(cx + 12f * s, baseY - 42f * s)
        quadraticTo(cx + 13f * s, baseY - 10f * s, cx + 21f * s, baseY + 8f * s)
        quadraticTo(cx + 6f * s, baseY + 3f * s, cx, baseY + 9f * s)
        quadraticTo(cx - 6f * s, baseY + 3f * s, cx - 21f * s, baseY + 8f * s)
        close()
    }
    drawPath(trunkPath, color = Color(0xFF724B3E))
    // Trunk highlight & bark texture lines
    drawLine(Color(0xFF8C6151), Offset(cx - 6f * s, baseY - 38f * s), Offset(cx - 7f * s, baseY + 1f * s), 3.2f * s, StrokeCap.Round)
    drawLine(Color(0xFF53342A), Offset(cx + 4f * s, baseY - 34f * s), Offset(cx + 6f * s, baseY + 3f * s), 2.4f * s, StrokeCap.Round)
    drawPath(trunkPath, color = trunkInk, style = Stroke(2.4f, join = StrokeJoin.Round))

    // Hand-drawn scalloped multi-tier foliage canopy
    val leafInk = Color(0xFF223D1E)
    val shadowGreen = if (tree.variant == 0) Color(0xFF2D552A) else Color(0xFF295033)
    val midGreen = if (tree.variant == 0) Color(0xFF45763B) else Color(0xFF3E6F46)
    val sunGreen = if (tree.variant == 0) Color(0xFF639A4A) else Color(0xFF58925A)

    fun drawScallopedTier(tcx: Float, tcy: Float, rx: Float, ry: Float, lobes: Int) {
        val tierPath = Path()
        val pts = lobes * 2
        for (i in 0..pts) {
            val t = i.toFloat() / pts
            val a = t * (2f * PI.toFloat())
            val bump = if (i % 2 == 0) 1.07f else 0.90f
            val px = tcx + cos(a) * rx * bump
            val py = tcy + sin(a) * ry * bump
            if (i == 0) {
                tierPath.moveTo(px, py)
            } else {
                val prevA = (i - 1).toFloat() / pts * (2f * PI.toFloat())
                val midA = (prevA + a) * 0.5f
                val ctrlScale = if (i % 2 == 1) 1.13f else 0.98f
                tierPath.quadraticTo(
                    tcx + cos(midA) * rx * ctrlScale,
                    tcy + sin(midA) * ry * ctrlScale,
                    px,
                    py
                )
            }
        }
        tierPath.close()

        // Deep shadowed underside
        drawPath(tierPath, color = shadowGreen)
        // Main mid-green foliage clipped nicely inside
        withTransform({
            translate(left = 0f, top = -ry * 0.14f)
            scale(0.95f, 0.88f, pivot = Offset(tcx, tcy))
        }) {
            drawPath(tierPath, color = midGreen)
        }
        // Top-left sunlit leaf tufts
        drawOval(
            color = sunGreen,
            topLeft = Offset(tcx - rx * 0.68f, tcy - ry * 0.78f),
            size = Size(rx * 1.12f, ry * 0.72f)
        )
        // Hand-inked scalloped contour
        drawPath(tierPath, color = leafInk, style = Stroke(width = 2.4f, join = StrokeJoin.Round))
    }

    // 3 overlapping hand-painted canopy tiers (matching Reference #2 trees!)
    drawScallopedTier(cx + sway * 0.5f, baseY - 46f * s, 53f * s, 29f * s, lobes = 9)
    drawScallopedTier(cx + sway * 0.8f, baseY - 72f * s, 45f * s, 27f * s, lobes = 8)
    drawScallopedTier(cx + sway * 1.1f, baseY - 96f * s, 33f * s, 22f * s, lobes = 7)
}

private fun DrawScope.drawSignpost(x: Float, y: Float, highlighted: Boolean, ambientTime: Float) {
    val ink = Color(0xFF422C21)
    drawOval(Color(0x3D1E2E14), Offset(x - 18f, y - 4f), Size(36f, 12f))
    if (highlighted) {
        drawCircle(
            color = AstralGoldLight.copy(alpha = 0.55f + 0.15f * sin(ambientTime * 4f)),
            radius = 28f,
            center = Offset(x, y - 16f),
            style = Stroke(width = 2.4f)
        )
    }
    drawRoundRect(Color(0xFF6E4A34), Offset(x - 5f, y - 34f), Size(10f, 36f), CornerRadius(3f, 3f))
    drawRoundRect(ink, Offset(x - 5f, y - 34f), Size(10f, 36f), CornerRadius(3f, 3f), style = Stroke(2f))
    drawRoundRect(Color(0xFFB78A5B), Offset(x - 23f, y - 49f), Size(46f, 23f), CornerRadius(4f, 4f))
    drawRoundRect(ink, Offset(x - 23f, y - 49f), Size(46f, 23f), CornerRadius(4f, 4f), style = Stroke(2.1f))
    drawLine(Color(0xFF6B462B), Offset(x - 14f, y - 41f), Offset(x + 12f, y - 41f), 2.1f)
    drawLine(Color(0xFF6B462B), Offset(x - 14f, y - 34f), Offset(x + 7f, y - 34f), 2.1f)
    drawCircle(ImperialGold, radius = 2.3f, center = Offset(x + 16f, y - 34f))
}

private fun DrawScope.drawTrainingDummy(x: Float, y: Float, hitFlash: Float, highlighted: Boolean) {
    val wobble = if (hitFlash > 0f) sin(hitFlash * 55f) * 8f else 0f
    val ink = Color(0xFF422C21)
    drawOval(Color(0x3D1E2E14), Offset(x - 20f, y - 4f), Size(40f, 13f))
    if (highlighted) {
        drawCircle(AstralTeal.copy(alpha = 0.60f), radius = 30f, center = Offset(x, y - 20f), style = Stroke(2.3f))
    }

    withTransform({ rotate(degrees = wobble, pivot = Offset(x, y)) }) {
        drawRect(Color(0xFF6E4A34), Offset(x - 4f, y - 44f), Size(8f, 45f))
        drawRect(ink, Offset(x - 4f, y - 44f), Size(8f, 45f), style = Stroke(2f))
        drawRoundRect(Color(0xFF83593D), Offset(x - 23f, y - 35f), Size(46f, 7f), CornerRadius(3f, 3f))
        drawRoundRect(ink, Offset(x - 23f, y - 35f), Size(46f, 7f), CornerRadius(3f, 3f), style = Stroke(2f))

        val strawFill = if (hitFlash > 0.10f) Color(0xFFFFF6D1) else Color(0xFFD9B472)
        drawRoundRect(strawFill, Offset(x - 13f, y - 39f), Size(26f, 28f), CornerRadius(8f, 8f))
        drawRoundRect(ink, Offset(x - 13f, y - 39f), Size(26f, 28f), CornerRadius(8f, 8f), style = Stroke(2.1f))
        drawRect(Color(0xFF3E8E87), Offset(x - 12f, y - 26f), Size(24f, 6f))
        drawCircle(strawFill, 11.5f, Offset(x, y - 50f))
        drawCircle(ink, 11.5f, Offset(x, y - 50f), style = Stroke(2.1f))
        drawLine(ink, Offset(x - 5f, y - 52f), Offset(x - 2f, y - 49f), 1.8f)
        drawLine(ink, Offset(x - 2f, y - 52f), Offset(x - 5f, y - 49f), 1.8f)
        drawLine(ink, Offset(x + 2f, y - 52f), Offset(x + 5f, y - 49f), 1.8f)
        drawLine(ink, Offset(x + 5f, y - 52f), Offset(x + 2f, y - 49f), 1.8f)
    }
}

private fun DrawScope.drawHandInkedChibiSelene(
    x: Float,
    y: Float,
    facing: FacingDirection,
    highlighted: Boolean,
    ambientTime: Float
) {
    // Warm colored lineart matching hair & clothing (Reference #1 style!)
    val hairInk = Color(0xFF8E3D5D)
    val clothInk = Color(0xFF3D3447)
    val skinInk = Color(0xFFB57B6D)
    val bob = sin(ambientTime * 2.5f) * 1.3f

    drawOval(Color(0x4522361B), Offset(x - 17f, y - 5f), Size(34f, 11f))
    if (highlighted) {
        drawOval(AstralGoldLight.copy(alpha = 0.78f), Offset(x - 24f, y - 8f), Size(48f, 16f), style = Stroke(2.5f))
    }

    val by = y + bob
    // Dainty Chibi legs & white knee socks + boots (like Reference #1 silhouette!)
    drawRoundRect(Color(0xFFF3F6FA), Offset(x - 6.5f, by - 10f), Size(5f, 9.5f), CornerRadius(2.5f, 2.5f))
    drawRoundRect(clothInk, Offset(x - 6.5f, by - 10f), Size(5f, 9.5f), CornerRadius(2.5f, 2.5f), style = Stroke(1.3f))
    drawRoundRect(Color(0xFFF3F6FA), Offset(x + 1.5f, by - 10f), Size(5f, 9.5f), CornerRadius(2.5f, 2.5f))
    drawRoundRect(clothInk, Offset(x + 1.5f, by - 10f), Size(5f, 9.5f), CornerRadius(2.5f, 2.5f), style = Stroke(1.3f))

    // Pleated skirt with fold lines
    val skirt = Path().apply {
        moveTo(x - 8.5f, by - 15f)
        lineTo(x + 8.5f, by - 15f)
        lineTo(x + 12f, by - 7.5f)
        lineTo(x - 12f, by - 7.5f)
        close()
    }
    drawPath(skirt, color = Color(0xFF34527A))
    drawLine(Color(0xFF233857), Offset(x - 3f, by - 14f), Offset(x - 4.5f, by - 8f), 1.2f)
    drawLine(Color(0xFF233857), Offset(x + 3f, by - 14f), Offset(x + 4.5f, by - 8f), 1.2f)
    drawPath(skirt, color = clothInk, style = Stroke(1.5f, join = StrokeJoin.Round))

    // Cozy fitted guild jacket & crimson ribbon bow
    val jacket = Path().apply {
        moveTo(x - 8f, by - 26f)
        lineTo(x + 8f, by - 26f)
        lineTo(x + 9.5f, by - 14f)
        lineTo(x, by - 15.5f)
        lineTo(x - 9.5f, by - 14f)
        close()
    }
    drawPath(jacket, color = Color(0xFF2D6F6A))
    drawPath(jacket, color = clothInk, style = Stroke(1.5f, join = StrokeJoin.Round))
    // Tiny angled arms & hands
    drawLine(Color(0xFF2D6F6A), Offset(x - 8f, by - 24f), Offset(x - 12.5f, by - 16f), 4.5f, StrokeCap.Round)
    drawLine(Color(0xFF2D6F6A), Offset(x + 8f, by - 24f), Offset(x + 12.5f, by - 16f), 4.5f, StrokeCap.Round)
    drawCircle(Color(0xFFFFECDF), 2.5f, Offset(x - 13f, by - 15.5f))
    drawCircle(Color(0xFFFFECDF), 2.5f, Offset(x + 13f, by - 15.5f))
    // Crimson collar ribbon
    drawCircle(Color(0xFFD9324A), 2.5f, Offset(x, by - 24f))

    // Hand-inked Chibi Head
    val hcy = by - 42f
    val dirShift = when (facing) {
        FacingDirection.LEFT -> -2.2f
        FacingDirection.RIGHT -> 2.2f
        else -> 0f
    }

    val hairBase = Color(0xFFF3B0CA)
    val hairShade = Color(0xFFD47CA1)
    val hairHi = Color(0xFFFFE5F0)

    // Twin side-tails with notched spiky ends + crimson ribbons (Reference #1!)
    val leftPigtail = Path().apply {
        moveTo(x - 17f, hcy - 9f)
        quadraticTo(x - 27f, hcy - 13f, x - 31f, hcy - 2f)
        lineTo(x - 24f, hcy - 4f)
        lineTo(x - 22f, hcy + 1f)
        quadraticTo(x - 18f, hcy - 2f, x - 16f, hcy - 7f)
        close()
    }
    val rightPigtail = Path().apply {
        moveTo(x + 17f, hcy - 9f)
        quadraticTo(x + 27f, hcy - 13f, x + 31f, hcy - 2f)
        lineTo(x + 24f, hcy - 4f)
        lineTo(x + 22f, hcy + 1f)
        quadraticTo(x + 18f, hcy - 2f, x + 16f, hcy - 7f)
        close()
    }
    drawPath(leftPigtail, hairShade)
    drawPath(leftPigtail, hairInk, style = Stroke(1.6f, join = StrokeJoin.Round))
    drawPath(rightPigtail, hairBase)
    drawPath(rightPigtail, hairInk, style = Stroke(1.6f, join = StrokeJoin.Round))
    drawLine(Color(0xFFC92842), Offset(x - 18f, hcy - 9f), Offset(x - 22f, hcy + 1f), 2.1f, StrokeCap.Round)
    drawLine(Color(0xFFC92842), Offset(x + 18f, hcy - 9f), Offset(x + 22f, hcy + 1f), 2.1f, StrokeCap.Round)

    // Back spiky bob silhouette behind face
    val backBob = Path().apply {
        moveTo(x - 19f, hcy - 2f)
        cubicTo(x - 21f, hcy - 22f, x + 21f, hcy - 22f, x + 19f, hcy - 2f)
        lineTo(x + 21f, hcy + 14f)
        lineTo(x + 15f, hcy + 17f)
        lineTo(x + 11f, hcy + 12f)
        lineTo(x - 11f, hcy + 12f)
        lineTo(x - 15f, hcy + 17f)
        lineTo(x - 21f, hcy + 14f)
        close()
    }
    drawPath(backBob, hairShade)
    drawPath(backBob, hairInk, style = Stroke(1.7f, join = StrokeJoin.Round))

    // Delicate Chibi Face
    val facePath = Path().apply {
        moveTo(x - 15.5f, hcy - 4f)
        cubicTo(x - 16f, hcy + 11f, x - 6f, hcy + 14.5f, x, hcy + 14.5f)
        cubicTo(x + 6f, hcy + 14.5f, x + 16f, hcy + 11f, x + 15.5f, hcy - 4f)
        cubicTo(x + 14f, hcy - 15f, x - 14f, hcy - 15f, x - 15.5f, hcy - 4f)
        close()
    }
    drawPath(facePath, color = Color(0xFFFFEFE3))
    drawPath(facePath, color = skinInk.copy(alpha = 0.72f), style = Stroke(1.3f))

    // Big expressive Chibi eyes & rosy cheeks
    val ey = hcy + 3.5f
    drawOval(Color(0xFFFFB2B8).copy(alpha = 0.55f), Offset(x - 13f + dirShift, ey + 3.5f), Size(6f, 3.8f))
    drawOval(Color(0xFFFFB2B8).copy(alpha = 0.55f), Offset(x + 7f + dirShift, ey + 3.5f), Size(6f, 3.8f))

    listOf(x - 6.4f + dirShift, x + 6.4f + dirShift).forEach { ex ->
        drawOval(Color.White, Offset(ex - 4.1f, ey - 4.8f), Size(8.2f, 9.2f))
        drawOval(
            Brush.verticalGradient(listOf(Color(0xFF196E60), Color(0xFF39B79C), Color(0xFFAAF9E3))),
            Offset(ex - 3.3f, ey - 4.0f),
            Size(6.6f, 8.0f)
        )
        drawCircle(Color(0xFF144B42), 1.6f, Offset(ex, ey))
        drawCircle(Color.White, 1.5f, Offset(ex - 1.2f, ey - 1.6f))
        drawArc(Color(0xFF361E24), 195f, 150f, false, Offset(ex - 4.4f, ey - 5.0f), Size(8.8f, 6.5f), style = Stroke(1.9f, cap = StrokeCap.Round))
    }

    // Mouth
    drawArc(Color(0xFF8C493F), 15f, 150f, false, Offset(x - 2.3f + dirShift, ey + 5.8f), Size(4.6f, 2.8f), style = Stroke(1.4f, cap = StrokeCap.Round))

    // Layered spiky front bangs + swooping shine band + crimson X hairclip
    val bangs = Path().apply {
        moveTo(x - 19f, hcy + 5f)
        cubicTo(x - 21f, hcy - 22f, x + 21f, hcy - 22f, x + 19f, hcy + 5f)
        lineTo(x + 14.5f, hcy + 10f)
        lineTo(x + 11.5f, hcy - 3f)
        lineTo(x + 6.5f, hcy + 2f)
        lineTo(x + 2.5f, hcy - 7f)
        lineTo(x - 2.5f, hcy - 1f)
        lineTo(x - 7.5f, hcy + 1f)
        lineTo(x - 15f, hcy + 8f)
        close()
    }
    drawPath(bangs, color = hairBase)
    // Glossy diagonal anime hair highlight
    drawArc(
        color = hairHi.copy(alpha = 0.78f),
        startAngle = 200f,
        sweepAngle = 72f,
        useCenter = false,
        topLeft = Offset(x - 14f, hcy - 15f),
        size = Size(26f, 14f),
        style = Stroke(width = 3.4f, cap = StrokeCap.Round)
    )
    drawPath(bangs, color = hairInk, style = Stroke(1.7f, join = StrokeJoin.Round))

    // Crimson X clip
    drawLine(Color(0xFFD0223E), Offset(x - 8f, hcy - 10f), Offset(x - 3f, hcy - 6f), 2.1f, StrokeCap.Round)
    drawLine(Color(0xFFD0223E), Offset(x - 3f, hcy - 10f), Offset(x - 8f, hcy - 6f), 2.1f, StrokeCap.Round)

    // Floating cozy dialogue bubble
    val bubbleY = hcy - 27f + sin(ambientTime * 3.8f) * 2.2f
    drawRoundRect(
        color = if (highlighted) AstralGoldLight else Color(0xFFFFFAED),
        topLeft = Offset(x - 10f, bubbleY - 12f),
        size = Size(20f, 14f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = clothInk,
        topLeft = Offset(x - 10f, bubbleY - 12f),
        size = Size(20f, 14f),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(1.6f)
    )
    drawCircle(Color(0xFFC2364E), 1.4f, Offset(x - 4.2f, bubbleY - 5f))
    drawCircle(Color(0xFFC2364E), 1.4f, Offset(x, bubbleY - 5f))
    drawCircle(Color(0xFFC2364E), 1.4f, Offset(x + 4.2f, bubbleY - 5f))
}

private fun DrawScope.drawHandInkedChibiProtagonist(
    x: Float,
    y: Float,
    facing: FacingDirection,
    isMoving: Boolean,
    walkCycle: Float,
    attackAnim: Float,
    castAnim: Float,
    protagonist: ProtagonistDraft,
    ambientTime: Float
) {
    val clothInk = Color(0xFF342E2A)
    val skinInk = Color(0xFF9C695A)
    val hairInk = protagonist.hairColor.color.copy(
        red = protagonist.hairColor.color.red * 0.48f,
        green = protagonist.hairColor.color.green * 0.48f,
        blue = protagonist.hairColor.color.blue * 0.48f
    )
    val stepSin = if (isMoving) sin(walkCycle) else 0f
    val bob = if (isMoving) abs(stepSin) * -3.0f else sin(ambientTime * 2.4f) * 1.1f

    if (castAnim > 0f) {
        val alpha = (castAnim / 0.40f).coerceIn(0f, 1f)
        drawOval(AstralTeal.copy(alpha = 0.65f * alpha), Offset(x - 27f, y - 9f), Size(54f, 18f), style = Stroke(2.4f))
        drawOval(AstralGoldLight.copy(alpha = 0.72f * alpha), Offset(x - 18f, y - 6f), Size(36f, 12f), style = Stroke(1.6f))
    }

    drawOval(Color(0x4A1D2F17), Offset(x - 17f, y - 5f), Size(34f, 11f))

    val by = y + bob
    val skin = protagonist.skinTone.color
    val skinShadow = protagonist.skinTone.shadowColor
    val hair = protagonist.hairColor.color
    val hairHi = protagonist.hairColor.highlightColor

    // Boots & step motion
    drawRoundRect(Color(0xFF53372B), Offset(x - 8.5f, by - 8f + stepSin * 2.6f), Size(7f, 8.5f), CornerRadius(3f, 3f))
    drawRoundRect(clothInk, Offset(x - 8.5f, by - 8f + stepSin * 2.6f), Size(7f, 8.5f), CornerRadius(3f, 3f), style = Stroke(1.4f))
    drawRoundRect(Color(0xFF53372B), Offset(x + 1.5f, by - 8f - stepSin * 2.6f), Size(7f, 8.5f), CornerRadius(3f, 3f))
    drawRoundRect(clothInk, Offset(x + 1.5f, by - 8f - stepSin * 2.6f), Size(7f, 8.5f), CornerRadius(3f, 3f), style = Stroke(1.4f))

    // Draped olive-green traveler cloak (hand-inked folds)
    val cloak = Path().apply {
        moveTo(x - 10f, by - 26f)
        lineTo(x + 10f, by - 26f)
        lineTo(x + 14.5f, by - 8.5f)
        quadraticTo(x, by - 6.5f, x - 14.5f, by - 8.5f)
        close()
    }
    drawPath(cloak, color = Color(0xFF55754F))
    drawPath(cloak, color = clothInk, style = Stroke(1.6f, join = StrokeJoin.Round))

    // Cream tunic + leather belt + bracer arms
    val tunicW = if (protagonist.gender == GenderOption.MASCULINO) 10.5f else 9.2f
    drawRoundRect(Color(0xFFE6DCC7), Offset(x - tunicW, by - 26f), Size(tunicW * 2f, 16f), CornerRadius(4f, 4f))
    drawRoundRect(clothInk, Offset(x - tunicW, by - 26f), Size(tunicW * 2f, 16f), CornerRadius(4f, 4f), style = Stroke(1.5f))
    drawRect(Color(0xFF633E2B), Offset(x - tunicW, by - 15.5f), Size(tunicW * 2f, 3.6f))
    drawRect(Color(0xFFD5DCE0), Offset(x - 2.3f, by - 16f), Size(4.6f, 4.4f))

    drawLine(Color(0xFFE6DCC7), Offset(x - tunicW, by - 23f), Offset(x - tunicW - 3.5f, by - 15f - stepSin * 2.4f), 4.6f, StrokeCap.Round)
    drawLine(Color(0xFFE6DCC7), Offset(x + tunicW, by - 23f), Offset(x + tunicW + 3.5f, by - 15f + stepSin * 2.4f), 4.6f, StrokeCap.Round)
    drawCircle(skin, 3.2f, Offset(x - tunicW - 4f, by - 14.5f - stepSin * 2.4f))
    drawCircle(skin, 3.2f, Offset(x + tunicW + 4f, by - 14.5f + stepSin * 2.4f))

    // Hand-inked Chibi Head
    val hcy = by - 42f
    val headR = 18.5f
    val dirShift = when (facing) {
        FacingDirection.LEFT -> -2.5f
        FacingDirection.RIGHT -> 2.5f
        else -> 0f
    }

    if (protagonist.hairStyle == HairStyleOption.LONGO_FLUIDO ||
        protagonist.hairStyle == HairStyleOption.ONDULADO_NOBRE ||
        protagonist.hairStyle == HairStyleOption.TRANCA_REAL
    ) {
        val back = Path().apply {
            moveTo(x - 19f, hcy - 2f)
            cubicTo(x - 21f, hcy - 22f, x + 21f, hcy - 22f, x + 19f, hcy - 2f)
            lineTo(x + 21f, hcy + 16f)
            lineTo(x + 12f, hcy + 12f)
            lineTo(x - 12f, hcy + 12f)
            lineTo(x - 21f, hcy + 16f)
            close()
        }
        drawPath(back, hair)
        drawPath(back, hairInk, style = Stroke(1.6f, join = StrokeJoin.Round))
    }

    // Ears
    if (PhysicalTraitOption.ORELHAS_ELFICAS in protagonist.physicalTraits) {
        val lEar = Path().apply { moveTo(x - 15f, hcy - 1f); lineTo(x - 25f, hcy - 5f); lineTo(x - 15f, hcy + 5f); close() }
        val rEar = Path().apply { moveTo(x + 15f, hcy - 1f); lineTo(x + 25f, hcy - 5f); lineTo(x + 15f, hcy + 5f); close() }
        drawPath(lEar, skinShadow); drawPath(lEar, skinInk, style = Stroke(1.3f))
        drawPath(rEar, skinShadow); drawPath(rEar, skinInk, style = Stroke(1.3f))
    } else {
        drawCircle(skinShadow, 3.8f, Offset(x - 16.5f, hcy + 2.5f))
        drawCircle(skinShadow, 3.8f, Offset(x + 16.5f, hcy + 2.5f))
    }

    // Tapered soft Chibi face contour
    val facePath = Path().apply {
        moveTo(x - 16.5f, hcy - 3f)
        cubicTo(x - 16.5f, hcy + 12f, x - 6f, hcy + 15f, x, hcy + 15f)
        cubicTo(x + 6f, hcy + 15f, x + 16.5f, hcy + 12f, x + 16.5f, hcy - 3f)
        cubicTo(x + 15.5f, hcy - 18f, x - 15.5f, hcy - 18f, x - 16.5f, hcy - 3f)
        close()
    }
    drawPath(facePath, Brush.verticalGradient(listOf(skin, skin, skinShadow.copy(alpha = 0.8f))))
    drawPath(facePath, color = skinInk.copy(alpha = 0.78f), style = Stroke(1.4f))

    if (facing != FacingDirection.UP) {
        val ey = hcy + 3.2f
        drawOval(Color(0xFFFFA8B0).copy(alpha = 0.45f), Offset(x - 12.5f + dirShift, ey + 3.8f), Size(5.4f, 3.4f))
        drawOval(Color(0xFFFFA8B0).copy(alpha = 0.45f), Offset(x + 7.1f + dirShift, ey + 3.8f), Size(5.4f, 3.4f))

        if (PhysicalTraitOption.SARDAS in protagonist.physicalTraits) {
            listOf(-10f, -8f, 8f, 10f).forEach { dx ->
                drawCircle(skinShadow, 0.9f, Offset(x + dx + dirShift, ey + 4.5f))
            }
        }

        val eyeBase = protagonist.eyeColor.color
        val eyeGlow = protagonist.eyeColor.glowColor
        listOf(x - 6.2f + dirShift, x + 6.2f + dirShift).forEach { ex ->
            if (PhysicalTraitOption.OLHAR_ASTRAL in protagonist.physicalTraits) {
                drawCircle(eyeGlow.copy(alpha = 0.4f), 5.4f, Offset(ex, ey))
            }
            drawOval(Color.White, Offset(ex - 3.8f, ey - 4.4f), Size(7.6f, 8.8f))
            drawOval(
                Brush.verticalGradient(listOf(eyeBase.copy(red = eyeBase.red * 0.6f), eyeBase, eyeGlow)),
                Offset(ex - 3.0f, ey - 3.6f),
                Size(6.0f, 7.4f)
            )
            drawCircle(Color(0xFF1A1822), 1.5f, Offset(ex, ey))
            drawCircle(Color.White, 1.4f, Offset(ex - 1.1f, ey - 1.5f))
            drawArc(Color(0xFF342228), 195f, 150f, false, Offset(ex - 4.0f, ey - 4.7f), Size(8.0f, 6.0f), style = Stroke(1.8f, cap = StrokeCap.Round))
        }

        if (PhysicalTraitOption.CICATRIZ_OLHO in protagonist.physicalTraits) {
            drawLine(Color(0xFFA84B58), Offset(x - 8.5f + dirShift, ey - 5.5f), Offset(x - 3.5f + dirShift, ey + 5.5f), 1.6f)
        }
        if (PhysicalTraitOption.OCULOS_ERUDITO in protagonist.physicalTraits) {
            listOf(x - 6.2f + dirShift, x + 6.2f + dirShift).forEach { ex ->
                drawRoundRect(ImperialGold, Offset(ex - 4.8f, ey - 4.6f), Size(9.6f, 9.2f), CornerRadius(2.5f, 2.5f), style = Stroke(1.4f))
            }
            drawLine(ImperialGold, Offset(x - 1.4f + dirShift, ey), Offset(x + 1.4f + dirShift, ey), 1.3f)
        }
        if (PhysicalTraitOption.MARCA_RUNICA in protagonist.physicalTraits) {
            drawCircle(AstralTeal, 2.2f, Offset(x + dirShift * 0.5f, hcy - 9f))
        }
        drawLine(skinInk, Offset(x - 2f + dirShift, ey + 6.8f), Offset(x + 2f + dirShift, ey + 6.8f), 1.4f, StrokeCap.Round)
    }

    // Hair / Bald dome
    if (protagonist.hairStyle == HairStyleOption.CARECA) {
        drawArc(Color.White.copy(alpha = 0.55f), 215f, 45f, false, Offset(x - 11f, hcy - 14f), Size(14f, 12f), style = Stroke(2.2f, cap = StrokeCap.Round))
    } else if (facing == FacingDirection.UP) {
        drawOval(Brush.verticalGradient(listOf(hairHi, hair)), Offset(x - headR, hcy - headR), Size(headR * 2f, headR * 1.92f))
        drawOval(hairInk, Offset(x - headR, hcy - headR), Size(headR * 2f, headR * 1.92f), style = Stroke(1.6f))
    } else {
        if (protagonist.hairStyle == HairStyleOption.COQUE_GUERREIRO) {
            drawCircle(hair, 6.2f, Offset(x, hcy - headR - 2.5f))
            drawCircle(ImperialGold, 6.5f, Offset(x, hcy - headR - 2.5f), style = Stroke(1.4f))
        }
        val bangs = Path().apply {
            moveTo(x - 18f, hcy + 3f)
            cubicTo(x - 19f, hcy - 21f, x + 19f, hcy - 21f, x + 18f, hcy + 3f)
            lineTo(x + 12f, hcy - 6f)
            lineTo(x + 6f, hcy + 1f)
            lineTo(x + 1f, hcy - 8f)
            lineTo(x - 5f, hcy + 1f)
            lineTo(x - 12f, hcy - 5f)
            close()
        }
        drawPath(bangs, hair)
        drawArc(hairHi.copy(alpha = 0.72f), 200f, 70f, false, Offset(x - 13f, hcy - 14f), Size(24f, 12f), style = Stroke(3.0f, cap = StrokeCap.Round))
        drawPath(bangs, hairInk, style = Stroke(1.6f, join = StrokeJoin.Round))
    }

    // Crisp hand-drawn RPG sword slash arc (sky-cyan & white swoosh like Reference #2!)
    if (attackAnim > 0f) {
        val progress = 1f - (attackAnim / 0.28f).coerceIn(0f, 1f)
        val baseAngle = when (facing) {
            FacingDirection.RIGHT -> 0f
            FacingDirection.DOWN -> 90f
            FacingDirection.LEFT -> 180f
            FacingDirection.UP -> 270f
        }
        val startA = baseAngle - 62f + progress * 35f
        val arcRect = Offset(x - 42f, by - 58f)
        drawArc(
            color = Color(0xFF7AE1FF).copy(alpha = (1f - progress) * 0.92f),
            startAngle = startA,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = arcRect,
            size = Size(84f, 84f),
            style = Stroke(width = 7.2f * (1f - progress * 0.45f), cap = StrokeCap.Round)
        )
        drawArc(
            color = Color.White.copy(alpha = 1f - progress),
            startAngle = startA + 12f,
            sweepAngle = 78f,
            useCenter = false,
            topLeft = arcRect,
            size = Size(84f, 84f),
            style = Stroke(width = 2.8f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawMagicOrb(orb: MagicProjectile) {
    val center = Offset(orb.x, orb.y)
    drawLine(
        brush = Brush.linearGradient(
            colors = listOf(Color.Transparent, AstralTeal.copy(alpha = 0.7f), AstralGoldLight),
            start = Offset(orb.x - orb.vx * 0.06f, orb.y - orb.vy * 0.06f),
            end = center
        ),
        start = Offset(orb.x - orb.vx * 0.06f, orb.y - orb.vy * 0.06f),
        end = center,
        strokeWidth = 9f,
        cap = StrokeCap.Round
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, AstralTeal, Color(0x0041E6D6)),
            center = center,
            radius = 18f
        ),
        radius = 18f,
        center = center
    )
    drawCircle(color = Color.White, radius = 5.5f, center = center)
}

private fun DrawScope.drawImpactBurst(burst: MagicImpactBurst) {
    val p = (burst.ageSec / 0.45f).coerceIn(0f, 1f)
    val radius = 12f + p * 34f
    val color = if (burst.isMagic) AstralTeal else AstralGoldLight
    drawCircle(
        color = color.copy(alpha = (1f - p) * 0.9f),
        radius = radius,
        center = Offset(burst.x, burst.y),
        style = Stroke(width = 4f * (1f - p))
    )
    for (i in 0 until 6) {
        val a = (i * PI / 3.0 + p * 0.6).toFloat()
        val dist = 8f + p * 26f
        drawCircle(
            color = Color.White.copy(alpha = 1f - p),
            radius = 2.6f * (1f - p * 0.5f),
            center = Offset(burst.x + cos(a) * dist, burst.y + sin(a) * dist)
        )
    }
}

private fun DrawScope.drawFloatingDamage(
    num: FloatingNumber,
    strokePaint: Paint,
    fillPaint: Paint
) {
    val p = (num.ageSec / 0.95f).coerceIn(0f, 1f)
    val alphaInt = ((1f - p * p) * 255f).toInt().coerceIn(0, 255)
    strokePaint.alpha = alphaInt
    fillPaint.color = if (num.isMagic) AstralTeal.toArgb() else AstralGoldLight.toArgb()
    fillPaint.alpha = alphaInt
    drawContext.canvas.nativeCanvas.apply {
        drawText(num.text, num.x, num.y, strokePaint)
        drawText(num.text, num.x, num.y, fillPaint)
    }
}

private fun DrawScope.drawSunlitMotes(worldW: Float, worldH: Float, ambientTime: Float) {
    for (i in 0 until 16) {
        val x = ((i * 211f + ambientTime * (9f + i % 6)) % (worldW - 180f)) + 90f
        val y = ((i * 157f + sin(ambientTime + i) * 16f) % (worldH - 180f)) + 90f
        val alpha = 0.22f + 0.20f * sin(ambientTime * 2f + i)
        drawCircle(
            color = Color(0xFFFFF2B8).copy(alpha = alpha.coerceIn(0.05f, 0.45f)),
            radius = 2.0f + (i % 3) * 0.7f,
            center = Offset(x, y)
        )
    }
}
