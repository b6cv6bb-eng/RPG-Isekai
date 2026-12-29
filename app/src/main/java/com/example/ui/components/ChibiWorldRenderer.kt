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
import com.example.game.TestWorldUiState
import com.example.game.Wildflower
import com.example.game.WorldTree
import com.example.ui.theme.AstralGoldLight
import com.example.ui.theme.AstralTeal
import com.example.ui.theme.ImperialGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private sealed class RenderEntity(val sortY: Float) {
    class Tree(val tree: WorldTree) : RenderEntity(tree.y)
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
            color = android.graphics.Color.rgb(18, 22, 34)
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

        // Base deep forest edge
        drawRect(color = Color(0xFF1D3B24))

        withTransform({
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            translate(left = -camX, top = -camY)
        }) {
            drawMeadowGround(state, ambientTime)
            drawWildflowers(state.flowers, ambientTime)

            // Y-sorted depth rendering
            val entities = buildList {
                state.trees.forEach { add(RenderEntity.Tree(it)) }
                add(
                    RenderEntity.Sign(
                        x = state.signX,
                        y = state.signY,
                        highlighted = state.nearbyInteractable == InteractableType.SIGNPOST
                    )
                )
                add(
                    RenderEntity.Dummy(
                        x = state.dummyX,
                        y = state.dummyY,
                        hitFlash = state.dummyHitFlashSec,
                        highlighted = state.nearbyInteractable == InteractableType.TRAINING_DUMMY
                    )
                )
                add(
                    RenderEntity.SeleneNpc(
                        x = state.npcX,
                        y = state.npcY,
                        facing = state.npcFacing,
                        highlighted = state.nearbyInteractable == InteractableType.NPC_SELENE
                    )
                )
                add(
                    RenderEntity.Player(
                        x = state.playerX,
                        y = state.playerY,
                        facing = state.facing,
                        isMoving = state.isMoving,
                        walkCycle = state.walkCycle,
                        attackAnim = state.attackAnimSec,
                        castAnim = state.castAnimSec,
                        protagonist = state.protagonist
                    )
                )
            }.sortedBy { it.sortY }

            entities.forEach { entity ->
                when (entity) {
                    is RenderEntity.Tree -> drawWorldTree(entity.tree, ambientTime)
                    is RenderEntity.Sign -> drawSignpost(entity.x, entity.y, entity.highlighted, ambientTime)
                    is RenderEntity.Dummy -> drawTrainingDummy(entity.x, entity.y, entity.hitFlash, entity.highlighted)
                    is RenderEntity.SeleneNpc -> drawChibiSelene(
                        x = entity.x,
                        y = entity.y,
                        facing = entity.facing,
                        highlighted = entity.highlighted,
                        ambientTime = ambientTime
                    )
                    is RenderEntity.Player -> drawChibiProtagonist(
                        x = entity.x,
                        y = entity.y,
                        facing = entity.facing,
                        isMoving = entity.isMoving,
                        walkCycle = entity.walkCycle,
                        attackAnim = entity.attackAnim,
                        castAnim = entity.castAnim,
                        protagonist = entity.protagonist,
                        ambientTime = ambientTime
                    )
                }
            }

            // Combat spells, bursts & floating numbers on top
            state.projectiles.forEach { drawMagicOrb(it) }
            state.bursts.forEach { drawImpactBurst(it) }
            state.floatingNumbers.forEach { drawFloatingDamage(it, damagePaintStroke, damagePaintFill) }

            // Soft sunlit pollen motes drifting over the meadow
            drawPollenMotes(state.worldWidth, state.worldHeight, ambientTime)
        }
    }
}

private fun DrawScope.drawMeadowGround(state: TestWorldUiState, ambientTime: Float) {
    // Rich sunlit emerald meadow
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF5FA550),
                Color(0xFF478843),
                Color(0xFF336A36),
                Color(0xFF234D2A)
            ),
            center = Offset(state.worldWidth * 0.52f, state.worldHeight * 0.48f),
            radius = state.worldWidth * 0.65f
        ),
        topLeft = Offset.Zero,
        size = Size(state.worldWidth, state.worldHeight)
    )

    // Soft dappled light & moss patches
    val patches = listOf(
        Triple(450f, 380f, 150f),
        Triple(750f, 520f, 220f),
        Triple(980f, 490f, 165f),
        Triple(620f, 660f, 130f)
    )
    patches.forEachIndexed { idx, (px, py, rad) ->
        val pulse = 1f + 0.04f * sin(ambientTime * 0.9f + idx)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x30AEEB75), Color.Transparent),
                center = Offset(px, py),
                radius = rad * pulse
            ),
            radius = rad * pulse,
            center = Offset(px, py)
        )
    }

    // Winding sandy dirt path through the clearing
    val pathStroke = Path().apply {
        moveTo(460f, 490f)
        cubicTo(580f, 455f, 650f, 555f, 760f, 530f)
        cubicTo(860f, 505f, 940f, 545f, 1080f, 525f)
    }
    drawPath(
        path = pathStroke,
        color = Color(0xFFB59A6B).copy(alpha = 0.72f),
        style = Stroke(width = 56f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawPath(
        path = pathStroke,
        color = Color(0xFFD5BE8E).copy(alpha = 0.55f),
        style = Stroke(width = 34f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Ancient sunken stone summoning ring at hero spawn
    val spawn = Offset(660f, 540f)
    drawCircle(
        color = Color(0xFF839698).copy(alpha = 0.25f),
        radius = 58f,
        center = spawn,
        style = Stroke(width = 7f)
    )
    drawCircle(
        color = AstralTeal.copy(alpha = 0.28f + 0.08f * sin(ambientTime * 2f)),
        radius = 52f,
        center = spawn,
        style = Stroke(width = 2f)
    )
    drawCircle(
        color = ImperialGold.copy(alpha = 0.22f),
        radius = 36f,
        center = spawn,
        style = Stroke(width = 1.5f)
    )

    // Grass blade tufts across clearing
    for (i in 0 until 42) {
        val gx = 160f + ((i * 197 + 31) % 1180)
        val gy = 175f + ((i * 149 + 67) % 630)
        val sway = sin(ambientTime * 2.1f + i * 0.4f) * 2.4f
        drawLine(
            color = Color(0xFF2B5B2D).copy(alpha = 0.55f),
            start = Offset(gx, gy),
            end = Offset(gx - 4f + sway, gy - 9f),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF72BA61).copy(alpha = 0.65f),
            start = Offset(gx + 3f, gy),
            end = Offset(gx + 6f + sway, gy - 11f),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
    }

    // Natural clearing border shrubbery ring
    drawRect(
        color = Color(0xFF1A3A21).copy(alpha = 0.55f),
        topLeft = Offset(95f, 120f),
        size = Size(state.worldWidth - 190f, state.worldHeight - 205f),
        style = Stroke(width = 24f)
    )
}

private fun DrawScope.drawWildflowers(flowers: List<Wildflower>, ambientTime: Float) {
    flowers.forEach { flower ->
        val swayX = sin(ambientTime * 2.2f + flower.phaseOffset) * 1.8f
        val center = Offset(flower.x + swayX, flower.y)
        val petalColor = when (flower.colorType) {
            0 -> Color(0xFFFFF5D6)
            1 -> Color(0xFF8BE2E8)
            2 -> Color(0xFFFFD670)
            else -> Color(0xFFFFA8C2)
        }
        val r = flower.size
        for (p in 0 until 4) {
            val angle = (p * PI / 2.0).toFloat()
            drawCircle(
                color = petalColor,
                radius = r * 0.46f,
                center = Offset(
                    center.x + cos(angle) * r * 0.55f,
                    center.y + sin(angle) * r * 0.55f
                )
            )
        }
        drawCircle(color = Color(0xFFE7A227), radius = r * 0.34f, center = center)
    }
}

private fun DrawScope.drawWorldTree(tree: WorldTree, ambientTime: Float) {
    val s = tree.scale
    val cx = tree.x
    val baseY = tree.y
    val sway = sin(ambientTime * 1.4f + cx * 0.01f) * 2.8f * s

    // Ground shadow
    drawOval(
        color = Color(0x45112516),
        topLeft = Offset(cx - 56f * s, baseY - 12f * s),
        size = Size(112f * s, 34f * s)
    )

    // Trunk + roots
    val trunkPath = Path().apply {
        moveTo(cx - 17f * s, baseY + 6f * s)
        quadraticTo(cx - 12f * s, baseY - 22f * s, cx - 10f * s, baseY - 46f * s)
        lineTo(cx + 10f * s, baseY - 46f * s)
        quadraticTo(cx + 12f * s, baseY - 22f * s, cx + 17f * s, baseY + 6f * s)
        close()
    }
    drawPath(
        path = trunkPath,
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFF4F3424), Color(0xFF724D35), Color(0xFF3E281B)),
            startX = cx - 18f * s,
            endX = cx + 18f * s
        )
    )
    drawPath(
        path = trunkPath,
        color = Color(0xFF2B1A12),
        style = Stroke(width = 2.2f)
    )

    // Canopy clusters
    val darkLeaf = if (tree.variant == 0) Color(0xFF1F542A) else Color(0xFF1D4D33)
    val midLeaf = if (tree.variant == 0) Color(0xFF327D3B) else Color(0xFF2D754A)
    val lightLeaf = if (tree.variant == 0) Color(0xFF61B250) else Color(0xFF52A76A)
    val outline = Color(0xFF16351C)

    val clusters = listOf(
        Triple(cx - 28f * s + sway * 0.6f, baseY - 56f * s, 34f * s),
        Triple(cx + 28f * s + sway * 0.6f, baseY - 56f * s, 34f * s),
        Triple(cx + sway * 0.8f, baseY - 46f * s, 38f * s),
        Triple(cx - 18f * s + sway, baseY - 82f * s, 36f * s),
        Triple(cx + 18f * s + sway, baseY - 82f * s, 36f * s),
        Triple(cx + sway * 1.1f, baseY - 96f * s, 35f * s)
    )

    // Outline silhouette pass
    clusters.forEach { (lx, ly, lr) ->
        drawCircle(color = outline, radius = lr + 2.5f, center = Offset(lx, ly))
    }
    // Deep shadow canopy pass
    clusters.forEach { (lx, ly, lr) ->
        drawCircle(color = darkLeaf, radius = lr, center = Offset(lx, ly))
    }
    // Midtone lit foliage
    clusters.forEach { (lx, ly, lr) ->
        drawCircle(
            color = midLeaf,
            radius = lr * 0.82f,
            center = Offset(lx - lr * 0.08f, ly - lr * 0.14f)
        )
    }
    // Sunlit crown highlights
    clusters.drop(2).forEach { (lx, ly, lr) ->
        drawCircle(
            color = lightLeaf,
            radius = lr * 0.50f,
            center = Offset(lx - lr * 0.16f, ly - lr * 0.24f)
        )
    }
}

private fun DrawScope.drawSignpost(x: Float, y: Float, highlighted: Boolean, ambientTime: Float) {
    drawOval(
        color = Color(0x45112516),
        topLeft = Offset(x - 18f, y - 4f),
        size = Size(36f, 12f)
    )
    if (highlighted) {
        drawCircle(
            color = AstralGoldLight.copy(alpha = 0.45f + 0.15f * sin(ambientTime * 4f)),
            radius = 28f,
            center = Offset(x, y - 16f),
            style = Stroke(width = 2.4f)
        )
    }
    // Post
    drawRoundRect(
        color = Color(0xFF6B472E),
        topLeft = Offset(x - 5f, y - 34f),
        size = Size(10f, 36f),
        cornerRadius = CornerRadius(3f, 3f)
    )
    drawRoundRect(
        color = Color(0xFF2B1A12),
        topLeft = Offset(x - 5f, y - 34f),
        size = Size(10f, 36f),
        cornerRadius = CornerRadius(3f, 3f),
        style = Stroke(width = 2f)
    )
    // Wooden board
    drawRoundRect(
        color = Color(0xFFA97B4F),
        topLeft = Offset(x - 22f, y - 48f),
        size = Size(44f, 22f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFF2B1A12),
        topLeft = Offset(x - 22f, y - 48f),
        size = Size(44f, 22f),
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(width = 2f)
    )
    // Carved text lines & brass pin
    drawLine(Color(0xFF5D3B22), Offset(x - 14f, y - 41f), Offset(x + 12f, y - 41f), strokeWidth = 2.2f)
    drawLine(Color(0xFF5D3B22), Offset(x - 14f, y - 34f), Offset(x + 6f, y - 34f), strokeWidth = 2.2f)
    drawCircle(color = ImperialGold, radius = 2.3f, center = Offset(x + 15f, y - 34f))
}

private fun DrawScope.drawTrainingDummy(x: Float, y: Float, hitFlash: Float, highlighted: Boolean) {
    val wobble = if (hitFlash > 0f) sin(hitFlash * 55f) * 8f else 0f
    drawOval(
        color = Color(0x45112516),
        topLeft = Offset(x - 20f, y - 4f),
        size = Size(40f, 14f)
    )
    if (highlighted) {
        drawCircle(
            color = AstralTeal.copy(alpha = 0.55f),
            radius = 30f,
            center = Offset(x, y - 20f),
            style = Stroke(width = 2.2f)
        )
    }

    withTransform({
        rotate(degrees = wobble, pivot = Offset(x, y))
    }) {
        // Wooden stake & crossbar
        drawRect(color = Color(0xFF64422C), topLeft = Offset(x - 4f, y - 44f), size = Size(8f, 45f))
        drawRect(color = Color(0xFF2B1A12), topLeft = Offset(x - 4f, y - 44f), size = Size(8f, 45f), style = Stroke(2f))
        drawRoundRect(
            color = Color(0xFF7B5337),
            topLeft = Offset(x - 23f, y - 35f),
            size = Size(46f, 7f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = Color(0xFF2B1A12),
            topLeft = Offset(x - 23f, y - 35f),
            size = Size(46f, 7f),
            cornerRadius = CornerRadius(3f, 3f),
            style = Stroke(2f)
        )

        val strawFill = if (hitFlash > 0.10f) Color(0xFFFFF6D1) else Color(0xFFD7AE67)
        // Torso sack
        drawRoundRect(
            color = strawFill,
            topLeft = Offset(x - 13f, y - 39f),
            size = Size(26f, 28f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = Color(0xFF2B1A12),
            topLeft = Offset(x - 13f, y - 39f),
            size = Size(26f, 28f),
            cornerRadius = CornerRadius(8f, 8f),
            style = Stroke(2.1f)
        )
        // Arcane target sash
        drawRect(color = AstralTeal.copy(alpha = 0.85f), topLeft = Offset(x - 12f, y - 26f), size = Size(24f, 6f))
        // Sack head
        drawCircle(color = strawFill, radius = 11.5f, center = Offset(x, y - 50f))
        drawCircle(color = Color(0xFF2B1A12), radius = 11.5f, center = Offset(x, y - 50f), style = Stroke(2.1f))
        // Painted target X eyes
        drawLine(Color(0xFF5A3921), Offset(x - 5f, y - 52f), Offset(x - 2f, y - 49f), strokeWidth = 1.8f)
        drawLine(Color(0xFF5A3921), Offset(x - 2f, y - 52f), Offset(x - 5f, y - 49f), strokeWidth = 1.8f)
        drawLine(Color(0xFF5A3921), Offset(x + 2f, y - 52f), Offset(x + 5f, y - 49f), strokeWidth = 1.8f)
        drawLine(Color(0xFF5A3921), Offset(x + 5f, y - 52f), Offset(x + 2f, y - 49f), strokeWidth = 1.8f)
    }
}

private fun DrawScope.drawChibiSelene(
    x: Float,
    y: Float,
    facing: FacingDirection,
    highlighted: Boolean,
    ambientTime: Float
) {
    val outline = Color(0xFF331D2A)
    val bob = sin(ambientTime * 2.6f) * 1.4f

    // Ground shadow + guild interaction ring
    drawOval(
        color = Color(0x4A122819),
        topLeft = Offset(x - 18f, y - 5f),
        size = Size(36f, 12f)
    )
    if (highlighted) {
        drawOval(
            color = AstralGoldLight.copy(alpha = 0.72f),
            topLeft = Offset(x - 25f, y - 9f),
            size = Size(50f, 18f),
            style = Stroke(width = 2.6f)
        )
    }

    val bodyY = y + bob
    // Boots & legs
    drawOval(color = Color(0xFF47302B), topLeft = Offset(x - 9f, bodyY - 7f), size = Size(8f, 8f))
    drawOval(color = Color(0xFF47302B), topLeft = Offset(x + 1f, bodyY - 7f), size = Size(8f, 8f))

    // Pleated guild skirt
    val skirt = Path().apply {
        moveTo(x - 10f, bodyY - 14f)
        lineTo(x + 10f, bodyY - 14f)
        lineTo(x + 13f, bodyY - 6f)
        lineTo(x - 13f, bodyY - 6f)
        close()
    }
    drawPath(skirt, color = Color(0xFF2B3D5B))
    drawPath(skirt, color = outline, style = Stroke(width = 1.8f))

    // Emerald-teal tunic + cream capelet
    val torso = Path().apply {
        moveTo(x - 9f, bodyY - 27f)
        lineTo(x + 9f, bodyY - 27f)
        lineTo(x + 11f, bodyY - 13f)
        lineTo(x - 11f, bodyY - 13f)
        close()
    }
    drawPath(torso, color = Color(0xFF256D68))
    drawPath(torso, color = outline, style = Stroke(width = 1.8f))

    // Crimson ribbon tie at collar + tiny hands
    drawCircle(color = Color(0xFFD63B54), radius = 3.2f, center = Offset(x, bodyY - 24f))
    drawCircle(color = Color(0xFFFDE3D2), radius = 3.4f, center = Offset(x - 12f, bodyY - 16f))
    drawCircle(color = Color(0xFFFDE3D2), radius = 3.4f, center = Offset(x + 12f, bodyY - 16f))

    // Cute Oversized Chibi Head (2:1 proportion like the reference!)
    val headCy = bodyY - 43f
    val headR = 19.5f
    val dirShift = when (facing) {
        FacingDirection.LEFT -> -2.2f
        FacingDirection.RIGHT -> 2.2f
        else -> 0f
    }

    // Back hair + twin side pigtails with crimson ribbons
    val hairMain = Color(0xFFE6A4C2)
    val hairDark = Color(0xFFB86B92)
    val hairHi = Color(0xFFFFD5E8)

    // Left pigtail
    drawOval(color = hairDark, topLeft = Offset(x - 27f, headCy - 12f), size = Size(12f, 16f))
    drawOval(color = hairDark, topLeft = Offset(x - 27f, headCy - 12f), size = Size(12f, 16f), style = Stroke(1.8f))
    drawCircle(color = Color(0xFFD93855), radius = 3.2f, center = Offset(x - 18f, headCy - 8f))
    // Right pigtail
    drawOval(color = hairMain, topLeft = Offset(x + 15f, headCy - 12f), size = Size(12f, 16f))
    drawOval(color = outline, topLeft = Offset(x + 15f, headCy - 12f), size = Size(12f, 16f), style = Stroke(1.8f))
    drawCircle(color = Color(0xFFD93855), radius = 3.2f, center = Offset(x + 18f, headCy - 8f))

    // Back bob silhouette
    drawRoundRect(
        color = hairMain,
        topLeft = Offset(x - headR - 1f, headCy - headR + 1f),
        size = Size((headR + 1f) * 2f, headR * 2.05f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        color = outline,
        topLeft = Offset(x - headR - 1f, headCy - headR + 1f),
        size = Size((headR + 1f) * 2f, headR * 2.05f),
        cornerRadius = CornerRadius(14f, 14f),
        style = Stroke(width = 1.9f)
    )

    // Face
    drawOval(
        color = Color(0xFFFFE9DA),
        topLeft = Offset(x - headR * 0.84f, headCy - headR * 0.65f),
        size = Size(headR * 1.68f, headR * 1.48f)
    )

    // Big cute Chibi eyes + rosy cheeks
    val eyeY = headCy + 2.5f
    val eyeSep = 6.6f
    drawOval(color = Color(0xFFFFB2C1).copy(alpha = 0.65f), topLeft = Offset(x - 12.5f + dirShift, eyeY + 4f), size = Size(5.5f, 3.2f))
    drawOval(color = Color(0xFFFFB2C1).copy(alpha = 0.65f), topLeft = Offset(x + 7f + dirShift, eyeY + 4f), size = Size(5.5f, 3.2f))

    listOf(x - eyeSep + dirShift, x + eyeSep + dirShift).forEach { ex ->
        drawOval(color = Color.White, topLeft = Offset(ex - 4.2f, eyeY - 4.8f), size = Size(8.4f, 9.6f))
        drawOval(color = Color(0xFF2FA38A), topLeft = Offset(ex - 3.3f, eyeY - 3.9f), size = Size(6.6f, 8.0f))
        drawCircle(color = Color(0xFF144B42), radius = 1.8f, center = Offset(ex, eyeY))
        drawCircle(color = Color.White, radius = 1.5f, center = Offset(ex - 1.3f, eyeY - 1.7f))
        drawLine(outline, Offset(ex - 4.4f, eyeY - 4.4f), Offset(ex + 4.4f, eyeY - 4.4f), strokeWidth = 1.7f, cap = StrokeCap.Round)
    }

    // Smile
    drawArc(
        color = outline,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(x - 2.6f + dirShift, eyeY + 5.5f),
        size = Size(5.2f, 3.2f),
        style = Stroke(width = 1.5f, cap = StrokeCap.Round)
    )

    // Chibi bangs + crimson X hairclip
    val bangs = Path().apply {
        moveTo(x - headR - 1f, headCy - 2f)
        cubicTo(x - headR, headCy - headR - 3f, x + headR, headCy - headR - 3f, x + headR + 1f, headCy - 2f)
        lineTo(x + 11f, headCy - 8f)
        lineTo(x + 4f, headCy - 1f)
        lineTo(x - 3f, headCy - 9f)
        lineTo(x - 11f, headCy - 1f)
        close()
    }
    drawPath(bangs, brush = Brush.verticalGradient(listOf(hairHi, hairMain)))
    drawPath(bangs, color = outline, style = Stroke(width = 1.8f))

    // Crimson hair ribbon clip
    drawLine(Color(0xFFD93855), Offset(x - 9f, headCy - 10f), Offset(x - 4f, headCy - 6f), strokeWidth = 2f, cap = StrokeCap.Round)
    drawLine(Color(0xFFD93855), Offset(x - 4f, headCy - 10f), Offset(x - 9f, headCy - 6f), strokeWidth = 2f, cap = StrokeCap.Round)

    // Floating quest/dialogue bubble above Selene!
    val bubbleY = headCy - headR - 14f + sin(ambientTime * 4f) * 2.5f
    drawRoundRect(
        color = if (highlighted) AstralGoldLight else Color(0xFFFFFAEC),
        topLeft = Offset(x - 10f, bubbleY - 12f),
        size = Size(20f, 15f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = outline,
        topLeft = Offset(x - 10f, bubbleY - 12f),
        size = Size(20f, 15f),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(width = 1.6f)
    )
    // Exclamation / speech dots inside bubble
    drawCircle(color = Color(0xFFB3384C), radius = 1.5f, center = Offset(x - 4.5f, bubbleY - 4.5f))
    drawCircle(color = Color(0xFFB3384C), radius = 1.5f, center = Offset(x, bubbleY - 4.5f))
    drawCircle(color = Color(0xFFB3384C), radius = 1.5f, center = Offset(x + 4.5f, bubbleY - 4.5f))
}

private fun DrawScope.drawChibiProtagonist(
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
    val outline = Color(0xFF1F1B24)
    val stepSin = if (isMoving) sin(walkCycle) else 0f
    val bob = if (isMoving) kotlin.math.abs(stepSin) * -3.5f else sin(ambientTime * 2.4f) * 1.1f

    // Magic casting circle underneath feet
    if (castAnim > 0f) {
        val alpha = (castAnim / 0.40f).coerceIn(0f, 1f)
        drawOval(
            color = AstralTeal.copy(alpha = 0.65f * alpha),
            topLeft = Offset(x - 28f, y - 10f),
            size = Size(56f, 20f),
            style = Stroke(width = 2.6f)
        )
        drawOval(
            color = AstralGoldLight.copy(alpha = 0.75f * alpha),
            topLeft = Offset(x - 19f, y - 7f),
            size = Size(38f, 14f),
            style = Stroke(width = 1.8f)
        )
    }

    // Ground shadow
    drawOval(
        color = Color(0x52102315),
        topLeft = Offset(x - 19f, y - 5f),
        size = Size(38f, 12f)
    )

    val bodyY = y + bob
    val skin = protagonist.skinTone.color
    val skinShadow = protagonist.skinTone.shadowColor
    val hair = protagonist.hairColor.color
    val hairHi = protagonist.hairColor.highlightColor

    // Boots (alternating walk swing)
    drawOval(
        color = Color(0xFF473129),
        topLeft = Offset(x - 10f, bodyY - 7f + stepSin * 2.5f),
        size = Size(8.5f, 8f)
    )
    drawOval(
        color = Color(0xFF473129),
        topLeft = Offset(x + 1.5f, bodyY - 7f - stepSin * 2.5f),
        size = Size(8.5f, 8f)
    )

    // Green adventurer cloak back silhouette
    val cloak = Path().apply {
        moveTo(x - 11f, bodyY - 27f)
        lineTo(x + 11f, bodyY - 27f)
        lineTo(x + 15f, bodyY - 8f)
        lineTo(x - 15f, bodyY - 8f)
        close()
    }
    drawPath(cloak, color = Color(0xFF476346))
    drawPath(cloak, color = outline, style = Stroke(width = 1.8f))

    // Cream tunic + leather belt
    val tunicW = if (protagonist.gender == GenderOption.MASCULINO) 11.5f else 10f
    drawRoundRect(
        color = Color(0xFFD8CEBC),
        topLeft = Offset(x - tunicW, bodyY - 26f),
        size = Size(tunicW * 2f, 16f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = outline,
        topLeft = Offset(x - tunicW, bodyY - 26f),
        size = Size(tunicW * 2f, 16f),
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(width = 1.6f)
    )
    // Belt + buckle
    drawRect(color = Color(0xFF563525), topLeft = Offset(x - tunicW, bodyY - 15.5f), size = Size(tunicW * 2f, 3.6f))
    drawRect(color = Color(0xFFC2C8CE), topLeft = Offset(x - 2.4f, bodyY - 16f), size = Size(4.8f, 4.4f))

    // Chibi hands
    drawCircle(color = skin, radius = 3.6f, center = Offset(x - tunicW - 2.5f, bodyY - 15f - stepSin * 2.5f))
    drawCircle(color = skin, radius = 3.6f, center = Offset(x + tunicW + 2.5f, bodyY - 15f + stepSin * 2.5f))

    // Head
    val headCy = bodyY - 43f
    val headR = 19.5f
    val dirShift = when (facing) {
        FacingDirection.LEFT -> -2.8f
        FacingDirection.RIGHT -> 2.8f
        else -> 0f
    }

    // Back hair for long/wavy styles
    if (protagonist.hairStyle == HairStyleOption.LONGO_FLUIDO ||
        protagonist.hairStyle == HairStyleOption.ONDULADO_NOBRE ||
        protagonist.hairStyle == HairStyleOption.TRANCA_REAL
    ) {
        drawRoundRect(
            color = hair,
            topLeft = Offset(x - headR - 2f, headCy - headR + 2f),
            size = Size((headR + 2f) * 2f, headR * 2.15f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        drawRoundRect(
            color = outline,
            topLeft = Offset(x - headR - 2f, headCy - headR + 2f),
            size = Size((headR + 2f) * 2f, headR * 2.15f),
            cornerRadius = CornerRadius(14f, 14f),
            style = Stroke(width = 1.8f)
        )
    }

    // Ears (pointed if Elven)
    if (PhysicalTraitOption.ORELHAS_ELFICAS in protagonist.physicalTraits) {
        val lEar = Path().apply {
            moveTo(x - headR + 2f, headCy)
            lineTo(x - headR - 8f, headCy - 4f)
            lineTo(x - headR + 2f, headCy + 6f)
            close()
        }
        val rEar = Path().apply {
            moveTo(x + headR - 2f, headCy)
            lineTo(x + headR + 8f, headCy - 4f)
            lineTo(x + headR - 2f, headCy + 6f)
            close()
        }
        drawPath(lEar, skinShadow)
        drawPath(rEar, skinShadow)
    } else {
        drawCircle(color = skinShadow, radius = 4.2f, center = Offset(x - headR + 0.5f, headCy + 2.5f))
        drawCircle(color = skinShadow, radius = 4.2f, center = Offset(x + headR - 0.5f, headCy + 2.5f))
    }

    // Chibi Head Sphere
    drawOval(
        brush = Brush.verticalGradient(listOf(skin, skin, skinShadow.copy(alpha = 0.9f))),
        topLeft = Offset(x - headR, headCy - headR),
        size = Size(headR * 2f, headR * 1.92f)
    )
    drawOval(
        color = outline,
        topLeft = Offset(x - headR, headCy - headR),
        size = Size(headR * 2f, headR * 1.92f),
        style = Stroke(width = 1.9f)
    )

    if (facing != FacingDirection.UP) {
        val eyeY = headCy + 2.5f
        val eyeSep = 6.5f
        // Rosy chibi cheeks
        drawOval(
            color = Color(0xFFFFA8B4).copy(alpha = 0.45f),
            topLeft = Offset(x - 12.5f + dirShift, eyeY + 4.2f),
            size = Size(5f, 3f)
        )
        drawOval(
            color = Color(0xFFFFA8B4).copy(alpha = 0.45f),
            topLeft = Offset(x + 7.5f + dirShift, eyeY + 4.2f),
            size = Size(5f, 3f)
        )

        if (PhysicalTraitOption.SARDAS in protagonist.physicalTraits) {
            listOf(-10f, -8f, 8f, 10f).forEach { dx ->
                drawCircle(skinShadow, radius = 0.9f, center = Offset(x + dx + dirShift, eyeY + 5f))
            }
        }

        listOf(x - eyeSep + dirShift, x + eyeSep + dirShift).forEach { ex ->
            if (PhysicalTraitOption.OLHAR_ASTRAL in protagonist.physicalTraits) {
                drawCircle(
                    color = protagonist.eyeColor.glowColor.copy(alpha = 0.4f),
                    radius = 5.5f,
                    center = Offset(ex, eyeY)
                )
            }
            drawOval(color = Color.White, topLeft = Offset(ex - 3.8f, eyeY - 4.4f), size = Size(7.6f, 8.8f))
            drawOval(color = protagonist.eyeColor.color, topLeft = Offset(ex - 2.9f, eyeY - 3.6f), size = Size(5.8f, 7.2f))
            drawCircle(color = Color(0xFF151822), radius = 1.7f, center = Offset(ex, eyeY))
            drawCircle(color = Color.White, radius = 1.3f, center = Offset(ex - 1.1f, eyeY - 1.5f))
        }

        if (PhysicalTraitOption.CICATRIZ_OLHO in protagonist.physicalTraits) {
            drawLine(
                color = Color(0xFFA84B58),
                start = Offset(x - eyeSep - 2.5f + dirShift, eyeY - 6f),
                end = Offset(x - eyeSep + 2.5f + dirShift, eyeY + 6f),
                strokeWidth = 1.6f
            )
        }

        if (PhysicalTraitOption.OCULOS_ERUDITO in protagonist.physicalTraits) {
            listOf(x - eyeSep + dirShift, x + eyeSep + dirShift).forEach { ex ->
                drawRoundRect(
                    color = ImperialGold,
                    topLeft = Offset(ex - 4.8f, eyeY - 4.8f),
                    size = Size(9.6f, 9.6f),
                    cornerRadius = CornerRadius(2.5f, 2.5f),
                    style = Stroke(width = 1.4f)
                )
            }
            drawLine(ImperialGold, Offset(x - 1.6f + dirShift, eyeY), Offset(x + 1.6f + dirShift, eyeY), strokeWidth = 1.3f)
        }

        if (PhysicalTraitOption.MARCA_RUNICA in protagonist.physicalTraits) {
            val ry = headCy - 9.5f
            drawCircle(color = AstralTeal, radius = 2.3f, center = Offset(x + dirShift * 0.5f, ry))
        }

        // Cute small mouth
        drawLine(
            color = outline.copy(alpha = 0.85f),
            start = Offset(x - 2.2f + dirShift, eyeY + 7.2f),
            end = Offset(x + 2.2f + dirShift, eyeY + 7.2f),
            strokeWidth = 1.5f,
            cap = StrokeCap.Round
        )
    }

    // Chibi Front/Crown Hair (unless CARECA — keeps clean cute bald shine!)
    if (protagonist.hairStyle == HairStyleOption.CARECA) {
        drawArc(
            color = Color.White.copy(alpha = 0.52f),
            startAngle = 215f,
            sweepAngle = 45f,
            useCenter = false,
            topLeft = Offset(x - 12f, headCy - 14f),
            size = Size(14f, 12f),
            style = Stroke(width = 2.2f, cap = StrokeCap.Round)
        )
    } else if (facing == FacingDirection.UP) {
        drawOval(
            brush = Brush.verticalGradient(listOf(hairHi, hair)),
            topLeft = Offset(x - headR - 0.5f, headCy - headR - 0.5f),
            size = Size((headR + 0.5f) * 2f, headR * 1.95f)
        )
        drawOval(
            color = outline,
            topLeft = Offset(x - headR - 0.5f, headCy - headR - 0.5f),
            size = Size((headR + 0.5f) * 2f, headR * 1.95f),
            style = Stroke(width = 1.8f)
        )
    } else {
        if (protagonist.hairStyle == HairStyleOption.COQUE_GUERREIRO) {
            drawCircle(color = hair, radius = 6.5f, center = Offset(x, headCy - headR - 3f))
            drawCircle(color = ImperialGold, radius = 6.8f, center = Offset(x, headCy - headR - 3f), style = Stroke(1.4f))
        }
        val bangs = Path().apply {
            moveTo(x - headR - 0.5f, headCy - 2f)
            cubicTo(x - headR, headCy - headR - 3f, x + headR, headCy - headR - 3f, x + headR + 0.5f, headCy - 2f)
            lineTo(x + 11f, headCy - 9f)
            lineTo(x + 4f, headCy - 2f)
            lineTo(x - 3f, headCy - 9f)
            lineTo(x - 11f, headCy - 2f)
            close()
        }
        drawPath(bangs, brush = Brush.verticalGradient(listOf(hairHi, hair)))
        drawPath(bangs, color = outline, style = Stroke(width = 1.8f))
    }

    // Melee Sword Crescent Slash
    if (attackAnim > 0f) {
        val progress = 1f - (attackAnim / 0.28f).coerceIn(0f, 1f)
        val baseAngle = when (facing) {
            FacingDirection.RIGHT -> 0f
            FacingDirection.DOWN -> 90f
            FacingDirection.LEFT -> 180f
            FacingDirection.UP -> 270f
        }
        val startA = baseAngle - 62f + progress * 35f
        val arcRect = Offset(x - 42f, bodyY - 58f)
        drawArc(
            color = AstralGoldLight.copy(alpha = (1f - progress) * 0.9f),
            startAngle = startA,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = arcRect,
            size = Size(84f, 84f),
            style = Stroke(width = 7f * (1f - progress * 0.5f), cap = StrokeCap.Round)
        )
        drawArc(
            color = Color.White.copy(alpha = (1f - progress)),
            startAngle = startA + 12f,
            sweepAngle = 78f,
            useCenter = false,
            topLeft = arcRect,
            size = Size(84f, 84f),
            style = Stroke(width = 2.6f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawMagicOrb(orb: MagicProjectile) {
    val center = Offset(orb.x, orb.y)
    // Comet tail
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

private fun DrawScope.drawPollenMotes(worldW: Float, worldH: Float, ambientTime: Float) {
    for (i in 0 until 18) {
        val x = ((i * 211f + ambientTime * (10f + i % 7)) % (worldW - 180f)) + 90f
        val y = ((i * 157f + sin(ambientTime + i) * 18f) % (worldH - 180f)) + 90f
        val alpha = 0.25f + 0.25f * sin(ambientTime * 2f + i)
        drawCircle(
            color = AstralGoldLight.copy(alpha = alpha.coerceIn(0.05f, 0.55f)),
            radius = 2.2f + (i % 3) * 0.8f,
            center = Offset(x, y)
        )
    }
}
