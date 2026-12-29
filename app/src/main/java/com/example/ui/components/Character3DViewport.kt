package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GenderOption
import com.example.data.model.HairStyleOption
import com.example.data.model.PhysicalTraitOption
import com.example.data.model.ProtagonistDraft
import com.example.ui.theme.AgedSilver
import com.example.ui.theme.AstralGoldLight
import com.example.ui.theme.AstralTeal
import com.example.ui.theme.BrassHairline
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentIvory
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class CameraFocusMode {
    FULL_BODY,
    FACE
}

private data class Vec3(val x: Float, val y: Float, val z: Float)

private sealed interface Primitive3D {
    val depthZ: Float
    fun draw(scope: DrawScope)
}

private class Sphere3D(
    val sx: Float,
    val sy: Float,
    val rx: Float,
    val ry: Float,
    override val depthZ: Float,
    val baseColor: Color,
    val highlightColor: Color,
    val shadowColor: Color,
    val strokeColor: Color? = null,
    val strokeWidth: Float = 0f
) : Primitive3D {
    override fun draw(scope: DrawScope) {
        val topLeft = Offset(sx - rx, sy - ry)
        val size = Size(rx * 2f, ry * 2f)
        val lightCenter = Offset(sx - rx * 0.34f, sy - ry * 0.38f)
        scope.drawOval(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to highlightColor,
                    0.55f to baseColor,
                    1.0f to shadowColor
                ),
                center = lightCenter,
                radius = maxOf(rx, ry) * 1.45f
            ),
            topLeft = topLeft,
            size = size
        )
        if (strokeColor != null && strokeWidth > 0f) {
            scope.drawOval(
                color = strokeColor,
                topLeft = topLeft,
                size = size,
                style = Stroke(width = strokeWidth)
            )
        }
    }
}

private class Capsule3D(
    val p1: Offset,
    val p2: Offset,
    val radius1: Float,
    val radius2: Float,
    override val depthZ: Float,
    val baseColor: Color,
    val shadowColor: Color,
    val highlightColor: Color
) : Primitive3D {
    override fun draw(scope: DrawScope) {
        val dx = p2.x - p1.x
        val dy = p2.y - p1.y
        val len = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
        val nx = -dy / len
        val ny = dx / len

        val path = Path().apply {
            moveTo(p1.x + nx * radius1, p1.y + ny * radius1)
            lineTo(p2.x + nx * radius2, p2.y + ny * radius2)
            lineTo(p2.x - nx * radius2, p2.y - ny * radius2)
            lineTo(p1.x - nx * radius1, p1.y - ny * radius1)
            close()
        }
        scope.drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(highlightColor, baseColor, shadowColor),
                start = Offset(p1.x - nx * radius1, p1.y - ny * radius1),
                end = Offset(p1.x + nx * radius1, p1.y + ny * radius1)
            )
        )
        scope.drawCircle(
            color = baseColor,
            radius = radius1,
            center = p1
        )
        scope.drawCircle(
            color = baseColor,
            radius = radius2,
            center = p2
        )
    }
}

private class Quad3D(
    val pts: List<Offset>,
    override val depthZ: Float,
    val topColor: Color,
    val bottomColor: Color,
    val borderColor: Color? = null
) : Primitive3D {
    override fun draw(scope: DrawScope) {
        if (pts.size < 3) return
        val path = Path().apply {
            moveTo(pts[0].x, pts[0].y)
            for (i in 1 until pts.size) {
                lineTo(pts[i].x, pts[i].y)
            }
            close()
        }
        val minY = pts.minOf { it.y }
        val maxY = pts.maxOf { it.y }.coerceAtLeast(minY + 1f)
        scope.drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(topColor, bottomColor),
                startY = minY,
                endY = maxY
            )
        )
        if (borderColor != null) {
            scope.drawPath(path = path, color = borderColor, style = Stroke(width = 1.2f))
        }
    }
}

private class Line3D(
    val start: Offset,
    val end: Offset,
    override val depthZ: Float,
    val color: Color,
    val width: Float
) : Primitive3D {
    override fun draw(scope: DrawScope) {
        scope.drawLine(
            color = color,
            start = start,
            end = end,
            strokeWidth = width,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun Character3DViewport(
    protagonist: ProtagonistDraft,
    cameraMode: CameraFocusMode,
    onCameraModeChange: (CameraFocusMode) -> Unit,
    modifier: Modifier = Modifier
) {
    var yawDegrees by remember { mutableFloatStateOf(0f) }
    var pitchDegrees by remember { mutableFloatStateOf(6f) }
    var autoSpin by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "idle_breath")
    val breathPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breath_phase"
    )

    LaunchedEffect(autoSpin) {
        if (!autoSpin) return@LaunchedEffect
        var lastNanos = 0L
        while (autoSpin) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    yawDegrees = (yawDegrees + dt * 52f) % 360f
                }
                lastNanos = nanos
            }
        }
    }

    val animatedZoom by animateFloatAsState(
        targetValue = if (cameraMode == CameraFocusMode.FACE) 2.28f else 1.0f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "camera_zoom"
    )
    val animatedFocusY by animateFloatAsState(
        targetValue = if (cameraMode == CameraFocusMode.FACE) 0.34f else -0.02f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "camera_focus_y"
    )

    val normalizedYaw = ((yawDegrees % 360f) + 360f) % 360f
    val angleLabel = when {
        normalizedYaw < 35f || normalizedYaw >= 325f -> "Frente"
        normalizedYaw in 35f..135f -> "Lateral Dir."
        normalizedYaw in 135f..225f -> "Costas"
        else -> "Lateral Esq."
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1A202E),
                        Color(0xFF10131C),
                        Color(0xFF090B10)
                    )
                )
            )
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    autoSpin = false
                    yawDegrees = ((yawDegrees + dragAmount.x * 0.65f) % 360f + 360f) % 360f
                    pitchDegrees = (pitchDegrees + dragAmount.y * 0.18f).coerceIn(-16f, 22f)
                }
            }
            .testTag("character_3d_viewport")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            draw3DCharacterScene(
                protagonist = protagonist,
                yawDeg = yawDegrees,
                pitchDeg = pitchDegrees,
                zoom = animatedZoom,
                focusY = animatedFocusY,
                breathPhase = breathPhase
            )
        }

        // Top-left live character name & orientation readout
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = protagonist.fullName.ifBlank { "Viajante Sem Nome" },
                style = MaterialTheme.typography.headlineSmall,
                color = AstralGoldLight
            )
            Text(
                text = "${protagonist.gender.label} • ${protagonist.age} anos • ${protagonist.heightCm} cm",
                style = MaterialTheme.typography.bodySmall,
                color = AgedSilver
            )
            Text(
                text = "$angleLabel (${normalizedYaw.toInt()}°)",
                style = MaterialTheme.typography.labelSmall,
                color = AstralTeal,
                modifier = Modifier.testTag("camera_angle_readout")
            )
        }

        // Right-edge vertical rotation controls rail (no overlap with top-left title or bottom zoom chips)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 4.dp)
                .background(
                    color = MidnightSlate.copy(alpha = 0.68f),
                    shape = RoundedCornerShape(10.dp)
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconButton(
                onClick = {
                    autoSpin = false
                    yawDegrees = ((yawDegrees - 45f) % 360f + 360f) % 360f
                },
                modifier = Modifier.testTag("rotate_left_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.RotateLeft,
                    contentDescription = "Girar para esquerda",
                    tint = ParchmentIvory,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = { autoSpin = !autoSpin },
                modifier = Modifier.testTag("toggle_auto_spin_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Autorenew,
                    contentDescription = "Girar automaticamente",
                    tint = if (autoSpin) AstralTeal else ParchmentIvory,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = {
                    autoSpin = false
                    yawDegrees = ((yawDegrees + 45f) % 360f + 360f) % 360f
                },
                modifier = Modifier.testTag("rotate_right_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.RotateRight,
                    contentDescription = "Girar para direita",
                    tint = ParchmentIvory,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = {
                    autoSpin = false
                    yawDegrees = 0f
                    pitchDegrees = 6f
                },
                modifier = Modifier.testTag("reset_rotation_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Resetar ângulo",
                    tint = AgedSilver,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Bottom HUD: Full Body / Face Zoom buttons
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CameraPresetChip(
                    label = stringResource(R.string.creation_camera_full),
                    icon = Icons.Filled.AccessibilityNew,
                    selected = cameraMode == CameraFocusMode.FULL_BODY,
                    onClick = { onCameraModeChange(CameraFocusMode.FULL_BODY) },
                    testTag = "camera_mode_full"
                )
                CameraPresetChip(
                    label = stringResource(R.string.creation_camera_face),
                    icon = Icons.Filled.Face,
                    selected = cameraMode == CameraFocusMode.FACE,
                    onClick = { onCameraModeChange(CameraFocusMode.FACE) },
                    testTag = "camera_mode_face"
                )
            }

            Text(
                text = stringResource(R.string.creation_rotate_hint),
                style = MaterialTheme.typography.labelSmall,
                color = AgedSilver.copy(alpha = 0.85f),
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
                maxLines = 2,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CameraPresetChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val shape = RoundedCornerShape(6.dp)
    Surface(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = shape,
        color = if (selected) ImperialGold.copy(alpha = 0.26f) else MidnightSlate.copy(alpha = 0.88f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) AstralGoldLight else BrassHairline
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) AstralGoldLight else AgedSilver,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) ParchmentIvory else AgedSilver
            )
        }
    }
}

private fun DrawScope.draw3DCharacterScene(
    protagonist: ProtagonistDraft,
    yawDeg: Float,
    pitchDeg: Float,
    zoom: Float,
    focusY: Float,
    breathPhase: Float
) {
    val yaw = (yawDeg * PI / 180.0).toFloat()
    val pitch = (pitchDeg * PI / 180.0).toFloat()
    val cosY = cos(yaw)
    val sinY = sin(yaw)
    val cosP = cos(pitch)
    val sinP = sin(pitch)

    val heightScale = 0.90f + ((protagonist.heightCm - 150f) / 55f) * 0.20f
    val breath = sin(breathPhase) * 0.008f

    val baseScale = minOf(size.width * 0.52f, size.height * 0.58f) * zoom
    val centerX = size.width * 0.5f
    val centerY = size.height * 0.56f
    val cameraDist = 3.6f

    fun transform(p: Vec3): Vec3 {
        val sx = p.x
        val sy = (p.y * heightScale) - focusY
        val sz = p.z
        val rx = sx * cosY + sz * sinY
        val rz1 = -sx * sinY + sz * cosY
        val ry = sy * cosP - rz1 * sinP
        val rz = sy * sinP + rz1 * cosP
        return Vec3(rx, ry, rz)
    }

    fun project(v: Vec3): Pair<Offset, Float> {
        val persp = cameraDist / (cameraDist - v.z).coerceAtLeast(0.6f)
        val px = centerX + v.x * baseScale * persp
        val py = centerY - v.y * baseScale * persp
        return Offset(px, py) to persp
    }

    fun shade(c: Color, factor: Float): Color =
        if (factor >= 1f) lerp(c, Color.White, (factor - 1f).coerceIn(0f, 0.45f))
        else lerp(c, Color.Black, (1f - factor).coerceIn(0f, 0.65f))

    val primitives = mutableListOf<Primitive3D>()

    fun addSphere(
        pos: Vec3,
        rx: Float,
        ry: Float,
        base: Color,
        highlightColor: Color = shade(base, 1.24f),
        shadowColor: Color = shade(base, 0.62f),
        strokeColor: Color? = null,
        strokeWidth: Float = 0f,
        zBias: Float = 0f
    ) {
        val tv = transform(pos)
        val (pt, persp) = project(tv)
        primitives += Sphere3D(
            sx = pt.x,
            sy = pt.y,
            rx = rx * baseScale * persp,
            ry = ry * heightScale * baseScale * persp,
            depthZ = tv.z + zBias,
            baseColor = base,
            highlightColor = highlightColor,
            shadowColor = shadowColor,
            strokeColor = strokeColor,
            strokeWidth = strokeWidth
        )
    }

    fun addCapsule(
        a: Vec3,
        b: Vec3,
        r1: Float,
        r2: Float = r1,
        base: Color,
        zBias: Float = 0f
    ) {
        val ta = transform(a)
        val tb = transform(b)
        val (pa, perspA) = project(ta)
        val (pb, perspB) = project(tb)
        primitives += Capsule3D(
            p1 = pa,
            p2 = pb,
            radius1 = r1 * baseScale * perspA,
            radius2 = r2 * baseScale * perspB,
            depthZ = (ta.z + tb.z) * 0.5f + zBias,
            baseColor = base,
            shadowColor = shade(base, 0.65f),
            highlightColor = shade(base, 1.18f)
        )
    }

    fun addQuad(
        corners: List<Vec3>,
        topColor: Color,
        bottomColor: Color = shade(topColor, 0.72f),
        borderColor: Color? = null,
        zBias: Float = 0f
    ) {
        val transformed = corners.map { transform(it) }
        val avgZ = transformed.map { it.z }.average().toFloat() + zBias
        val pts = transformed.map { project(it).first }
        primitives += Quad3D(
            pts = pts,
            depthZ = avgZ,
            topColor = topColor,
            bottomColor = bottomColor,
            borderColor = borderColor
        )
    }

    fun addLine(
        a: Vec3,
        b: Vec3,
        color: Color,
        widthDp: Float,
        zBias: Float = 0f
    ) {
        val ta = transform(a)
        val tb = transform(b)
        val (pa, persp) = project(ta)
        val (pb, _) = project(tb)
        primitives += Line3D(
            start = pa,
            end = pb,
            depthZ = (ta.z + tb.z) * 0.5f + zBias,
            color = color,
            width = widthDp.dp.toPx() * persp * zoom.coerceAtMost(1.8f)
        )
    }

    // Studio Shadow & Pedestal Ring beneath boots
    val floorPt = project(transform(Vec3(0f, -0.58f, 0f)))
    if (zoom < 1.5f) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.Black.copy(alpha = 0.68f), Color.Transparent),
                center = floorPt.first,
                radius = 0.36f * baseScale * floorPt.second
            ),
            topLeft = Offset(
                floorPt.first.x - 0.36f * baseScale * floorPt.second,
                floorPt.first.y - 0.08f * baseScale * floorPt.second
            ),
            size = Size(
                0.72f * baseScale * floorPt.second,
                0.16f * baseScale * floorPt.second
            )
        )
        drawOval(
            color = ImperialGold.copy(alpha = 0.35f),
            topLeft = Offset(
                floorPt.first.x - 0.32f * baseScale * floorPt.second,
                floorPt.first.y - 0.06f * baseScale * floorPt.second
            ),
            size = Size(
                0.64f * baseScale * floorPt.second,
                0.12f * baseScale * floorPt.second
            ),
            style = Stroke(width = 1.4.dp.toPx())
        )
    }

    // Colors matching the user's bald chibi adventurer reference image
    val skin = protagonist.skinTone.color
    val skinHi = lerp(skin, Color.White, 0.25f)
    val skinSh = protagonist.skinTone.shadowColor
    val hair = protagonist.hairColor.color
    val hairHi = protagonist.hairColor.highlightColor
    val eyeColor = protagonist.eyeColor.color
    val tunicColor = Color(0xFFD6C9B8)
    val cloakColor = Color(0xFF5D6F57)
    val cloakDark = Color(0xFF3E4C3A)
    val beltColor = Color(0xFF5A3B2E)
    val buckleColor = Color(0xFFA7AFB8)
    val pantsColor = Color(0xFF382C29)
    val bootColor = Color(0xFF4F3229)

    val isMale = protagonist.gender == GenderOption.MASCULINO
    val isFemale = protagonist.gender == GenderOption.FEMININO
    val isAthletic = PhysicalTraitOption.PORTE_ATLETICO in protagonist.physicalTraits
    val shoulderSpan = when {
        isMale -> 0.165f
        isFemale -> 0.145f
        else -> 0.155f
    } * (if (isAthletic) 1.09f else 1f)

    // 1. Boots & Trousers (bottom = -0.56)
    val legX = 0.072f
    for (side in listOf(-1f, 1f)) {
        // Upper leg / trouser
        addCapsule(
            a = Vec3(side * legX, -0.22f, 0f),
            b = Vec3(side * legX, -0.37f, 0f),
            r1 = 0.052f, r2 = 0.048f,
            base = pantsColor
        )
        // Boot shaft
        addCapsule(
            a = Vec3(side * legX, -0.38f, 0f),
            b = Vec3(side * legX, -0.52f, 0f),
            r1 = 0.048f, r2 = 0.045f,
            base = bootColor
        )
        // Boot cuff
        addSphere(
            pos = Vec3(side * legX, -0.38f, 0f),
            rx = 0.056f, ry = 0.024f,
            base = shade(bootColor, 1.12f),
            zBias = 0.01f
        )
        // Boot toe
        addSphere(
            pos = Vec3(side * legX, -0.535f, 0.032f),
            rx = 0.048f, ry = 0.028f,
            base = bootColor,
            zBias = 0.01f
        )
    }

    // 2. Flowing Sage-Green Cloak (Back drape & Mantle)
    addQuad(
        corners = listOf(
            Vec3(-shoulderSpan * 0.95f, 0.06f + breath, -0.075f),
            Vec3(shoulderSpan * 0.95f, 0.06f + breath, -0.075f),
            Vec3(shoulderSpan * 1.25f, -0.40f, -0.135f),
            Vec3(-shoulderSpan * 1.25f, -0.40f, -0.135f)
        ),
        topColor = cloakColor,
        bottomColor = cloakDark,
        borderColor = shade(cloakDark, 0.8f)
    )
    // Cloak inner shadow side panels so it looks full in 3/4 view
    for (side in listOf(-1f, 1f)) {
        addQuad(
            corners = listOf(
                Vec3(side * shoulderSpan * 0.88f, 0.06f + breath, -0.03f),
                Vec3(side * shoulderSpan * 0.95f, 0.06f + breath, -0.075f),
                Vec3(side * shoulderSpan * 1.25f, -0.40f, -0.135f),
                Vec3(side * shoulderSpan * 1.05f, -0.38f, -0.04f)
            ),
            topColor = shade(cloakColor, 0.9f),
            bottomColor = cloakDark
        )
    }

    // 3. Torso Tunic + Belt + Buckle
    addCapsule(
        a = Vec3(0f, 0.04f + breath, 0f),
        b = Vec3(0f, -0.20f + breath, 0f),
        r1 = shoulderSpan * 0.78f,
        r2 = shoulderSpan * 0.86f,
        base = tunicColor
    )
    // Tunic skirt hem
    addSphere(
        pos = Vec3(0f, -0.20f + breath, 0f),
        rx = shoulderSpan * 0.90f,
        ry = 0.06f,
        base = shade(tunicColor, 0.94f)
    )
    // V-neck collar detail
    addLine(
        a = Vec3(-0.022f, 0.09f + breath, 0.105f),
        b = Vec3(0f, 0.035f + breath, 0.115f),
        color = shade(tunicColor, 0.6f),
        widthDp = 1.6f,
        zBias = 0.02f
    )
    addLine(
        a = Vec3(0.022f, 0.09f + breath, 0.105f),
        b = Vec3(0f, 0.035f + breath, 0.115f),
        color = shade(tunicColor, 0.6f),
        widthDp = 1.6f,
        zBias = 0.02f
    )
    // Brown Leather Belt wrapping 360° around the waist
    val beltRx = shoulderSpan * 0.80f
    val beltRz = shoulderSpan * 0.68f
    addCapsule(
        a = Vec3(-beltRx, -0.13f + breath, beltRz),
        b = Vec3(beltRx, -0.13f + breath, beltRz),
        r1 = 0.026f, r2 = 0.026f,
        base = beltColor,
        zBias = 0.02f
    )
    addCapsule(
        a = Vec3(-beltRx, -0.13f + breath, -beltRz),
        b = Vec3(beltRx, -0.13f + breath, -beltRz),
        r1 = 0.026f, r2 = 0.026f,
        base = shade(beltColor, 0.85f),
        zBias = -0.01f
    )
    for (side in listOf(-1f, 1f)) {
        addCapsule(
            a = Vec3(side * beltRx, -0.13f + breath, -beltRz),
            b = Vec3(side * beltRx, -0.13f + breath, beltRz),
            r1 = 0.026f, r2 = 0.026f,
            base = shade(beltColor, 0.92f),
            zBias = 0.005f
        )
    }
    // Silver Belt Buckle
    addSphere(
        pos = Vec3(0f, -0.13f + breath, beltRz + 0.024f),
        rx = 0.036f, ry = 0.028f,
        base = buckleColor,
        strokeColor = shade(buckleColor, 0.55f),
        strokeWidth = 1.6f,
        zBias = 0.03f
    )

    // Cloak shoulder mantle + rounded front collar folds framing the V-neck tunic
    addSphere(
        pos = Vec3(0f, 0.085f + breath, -0.015f),
        rx = shoulderSpan * 0.96f,
        ry = 0.052f,
        base = cloakColor,
        zBias = 0.015f
    )
    for (side in listOf(-1f, 1f)) {
        addCapsule(
            a = Vec3(side * shoulderSpan * 0.82f, 0.082f + breath, 0.01f),
            b = Vec3(side * 0.048f, 0.075f + breath, 0.085f),
            r1 = 0.032f, r2 = 0.026f,
            base = cloakColor,
            zBias = 0.02f
        )
    }

    // 4. Arms, Leather Bracers & Hands
    for (side in listOf(-1f, 1f)) {
        val sh = Vec3(side * shoulderSpan, 0.055f + breath, 0f)
        val el = Vec3(side * (shoulderSpan + 0.055f), -0.075f + breath, 0.01f)
        val wr = Vec3(side * (shoulderSpan + 0.095f), -0.195f + breath, 0.025f)
        val hand = Vec3(side * (shoulderSpan + 0.105f), -0.245f + breath, 0.032f)

        // Tunic sleeve
        addCapsule(sh, el, 0.044f, 0.042f, tunicColor)
        // Leather bracer
        addCapsule(el, wr, 0.043f, 0.038f, beltColor, zBias = 0.005f)
        // Hand
        addSphere(hand, 0.034f, 0.040f, skin, skinHi, skinSh)
    }

    // 5. Neck (+ optional neck seal tattoo)
    addCapsule(
        a = Vec3(0f, 0.08f + breath, 0f),
        b = Vec3(0f, 0.145f + breath, 0f),
        r1 = 0.055f, r2 = 0.052f,
        base = skinSh
    )
    if (PhysicalTraitOption.TATUAGEM_ANTIGA in protagonist.physicalTraits) {
        addLine(
            a = Vec3(-0.035f, 0.115f + breath, 0.052f),
            b = Vec3(0.035f, 0.115f + breath, 0.052f),
            color = AstralTeal,
            widthDp = 2.0f,
            zBias = 0.02f
        )
    }

    // 6. Chibi Head (smooth bald dome by default!)
    val headCenter = Vec3(0f, 0.34f + breath, 0.005f)
    val headRx = if (isMale) 0.245f else 0.236f
    val headRy = 0.230f

    addSphere(
        pos = headCenter,
        rx = headRx,
        ry = headRy,
        base = skin,
        highlightColor = skinHi,
        shadowColor = skinSh
    )

    // Ears (Rounded or Elven Pointed)
    for (side in listOf(-1f, 1f)) {
        if (PhysicalTraitOption.ORELHAS_ELFICAS in protagonist.physicalTraits) {
            addQuad(
                corners = listOf(
                    Vec3(side * (headRx - 0.02f), headCenter.y + 0.02f, -0.01f),
                    Vec3(side * (headRx + 0.11f), headCenter.y + 0.07f, -0.03f),
                    Vec3(side * (headRx - 0.01f), headCenter.y - 0.05f, 0.01f)
                ),
                topColor = skin,
                bottomColor = skinSh,
                zBias = -0.01f
            )
        } else {
            addSphere(
                pos = Vec3(side * (headRx + 0.018f), headCenter.y - 0.02f, -0.015f),
                rx = 0.044f,
                ry = 0.052f,
                base = skin,
                highlightColor = skinHi,
                shadowColor = skinSh,
                zBias = -0.015f
            )
        }
    }

    // 7. Facial Features (rendered relative to head front Z = +0.23)
    val faceZ = 0.228f
    val eyeY = headCenter.y - 0.015f
    val eyeX = 0.088f
    val astralEyes = PhysicalTraitOption.OLHAR_ASTRAL in protagonist.physicalTraits

    for (side in listOf(-1f, 1f)) {
        val ex = side * eyeX
        // Eye iris / pupil
        addSphere(
            pos = Vec3(ex, eyeY, faceZ),
            rx = 0.023f,
            ry = if (isFemale) 0.030f else 0.027f,
            base = eyeColor,
            highlightColor = if (astralEyes) AstralTeal else lerp(eyeColor, Color.White, 0.25f),
            shadowColor = shade(eyeColor, 0.55f),
            strokeColor = if (astralEyes) AstralGoldLight else null,
            strokeWidth = if (astralEyes) 2.0f else 0f,
            zBias = 0.02f
        )
        // Eye white catchlight
        addSphere(
            pos = Vec3(ex - 0.007f, eyeY + 0.011f, faceZ + 0.012f),
            rx = 0.008f,
            ry = 0.008f,
            base = Color.White,
            highlightColor = Color.White,
            shadowColor = Color.White,
            zBias = 0.035f
        )
        // Arched Eyebrow
        addLine(
            a = Vec3(ex - side * 0.022f, eyeY + 0.058f, faceZ - 0.005f),
            b = Vec3(ex + side * 0.022f, eyeY + 0.050f, faceZ - 0.012f),
            color = Color(0xFF2B221E),
            widthDp = if (isMale) 3.2f else 2.4f,
            zBias = 0.025f
        )
    }

    // Subtle Nose & Mouth
    addLine(
        a = Vec3(-0.024f, headCenter.y - 0.105f, faceZ - 0.012f),
        b = Vec3(0.024f, headCenter.y - 0.105f, faceZ - 0.012f),
        color = shade(skinSh, 0.78f),
        widthDp = 1.6f,
        zBias = 0.02f
    )

    // Freckles
    if (PhysicalTraitOption.SARDAS in protagonist.physicalTraits) {
        for (side in listOf(-1f, 1f)) {
            for (dx in listOf(0.08f, 0.105f, 0.125f)) {
                addSphere(
                    pos = Vec3(side * dx, eyeY - 0.042f, faceZ - 0.015f),
                    rx = 0.005f, ry = 0.005f,
                    base = shade(skinSh, 0.7f),
                    zBias = 0.025f
                )
            }
        }
    }

    // Eye Scar
    if (PhysicalTraitOption.CICATRIZ_OLHO in protagonist.physicalTraits) {
        addLine(
            a = Vec3(-eyeX - 0.022f, eyeY + 0.045f, faceZ + 0.01f),
            b = Vec3(-eyeX + 0.028f, eyeY - 0.055f, faceZ + 0.01f),
            color = Color(0xFFB84958),
            widthDp = 2.6f,
            zBias = 0.03f
        )
    }

    // Forehead Rune Mark
    if (PhysicalTraitOption.MARCA_RUNICA in protagonist.physicalTraits) {
        addSphere(
            pos = Vec3(0f, headCenter.y + 0.095f, faceZ - 0.01f),
            rx = 0.016f, ry = 0.022f,
            base = AstralTeal,
            highlightColor = Color.White,
            shadowColor = AstralTeal,
            strokeColor = AstralGoldLight,
            strokeWidth = 1.5f,
            zBias = 0.03f
        )
    }

    // Scholar Glasses
    if (PhysicalTraitOption.OCULOS_ERUDITO in protagonist.physicalTraits) {
        for (side in listOf(-1f, 1f)) {
            addSphere(
                pos = Vec3(side * eyeX, eyeY, faceZ + 0.022f),
                rx = 0.048f, ry = 0.040f,
                base = Color(0x223EC6B6),
                highlightColor = Color(0x44FFFFFF),
                shadowColor = Color(0x11000000),
                strokeColor = ImperialGold,
                strokeWidth = 2.2f,
                zBias = 0.04f
            )
        }
        addLine(
            a = Vec3(-0.04f, eyeY + 0.004f, faceZ + 0.024f),
            b = Vec3(0.04f, eyeY + 0.004f, faceZ + 0.024f),
            color = ImperialGold,
            widthDp = 2.0f,
            zBias = 0.045f
        )
    }

    // 8. 3D Hair Styles (only added when NOT CARECA!)
    if (protagonist.hairStyle != HairStyleOption.CARECA) {
        // Main top/back hair dome
        addSphere(
            pos = Vec3(0f, headCenter.y + 0.055f, -0.02f),
            rx = headRx * 1.06f,
            ry = headRy * 0.92f,
            base = hair,
            highlightColor = hairHi,
            shadowColor = shade(hair, 0.58f),
            zBias = -0.008f
        )
        // Back skull hair coverage so 180° back view is covered
        addSphere(
            pos = Vec3(0f, headCenter.y + 0.01f, -0.095f),
            rx = headRx * 0.96f,
            ry = headRy * 0.85f,
            base = shade(hair, 0.92f),
            highlightColor = hairHi,
            shadowColor = shade(hair, 0.52f),
            zBias = -0.015f
        )

        when (protagonist.hairStyle) {
            HairStyleOption.CARECA -> Unit
            HairStyleOption.CURTO_DESFIADO -> {
                for (i in -2..2) {
                    addSphere(
                        pos = Vec3(i * 0.068f, headCenter.y + 0.145f, 0.145f - abs(i) * 0.02f),
                        rx = 0.052f, ry = 0.058f,
                        base = hair, highlightColor = hairHi,
                        zBias = 0.01f
                    )
                }
            }
            HairStyleOption.LONGO_FLUIDO -> {
                // Front bangs + side locks
                for (side in listOf(-1f, 1f)) {
                    addCapsule(
                        a = Vec3(side * 0.18f, headCenter.y + 0.10f, 0.08f),
                        b = Vec3(side * 0.21f, headCenter.y - 0.19f, 0.05f),
                        r1 = 0.052f, r2 = 0.042f,
                        base = hair, zBias = 0.01f
                    )
                }
                addSphere(
                    pos = Vec3(0f, headCenter.y + 0.155f, 0.155f),
                    rx = 0.17f, ry = 0.065f,
                    base = hair, highlightColor = hairHi,
                    zBias = 0.015f
                )
                // Long flowing back cascade
                addQuad(
                    corners = listOf(
                        Vec3(-0.22f, headCenter.y + 0.06f, -0.14f),
                        Vec3(0.22f, headCenter.y + 0.06f, -0.14f),
                        Vec3(0.25f, headCenter.y - 0.42f, -0.17f),
                        Vec3(-0.25f, headCenter.y - 0.42f, -0.17f)
                    ),
                    topColor = hair,
                    bottomColor = shade(hair, 0.65f),
                    zBias = -0.02f
                )
            }
            HairStyleOption.TRANCA_REAL -> {
                addSphere(
                    pos = Vec3(0f, headCenter.y + 0.15f, 0.14f),
                    rx = 0.16f, ry = 0.055f,
                    base = hair, highlightColor = hairHi,
                    zBias = 0.01f
                )
                // Sculpted 3D rear braid beads
                for (idx in 0..4) {
                    addSphere(
                        pos = Vec3(0.06f, headCenter.y - 0.05f - idx * 0.085f, -0.18f),
                        rx = 0.055f - idx * 0.005f,
                        ry = 0.052f,
                        base = hair,
                        highlightColor = hairHi,
                        zBias = -0.02f
                    )
                }
                addSphere(
                    pos = Vec3(0.06f, headCenter.y - 0.44f, -0.18f),
                    rx = 0.032f, ry = 0.032f,
                    base = ImperialGold,
                    zBias = -0.01f
                )
            }
            HairStyleOption.CORTE_ASSIMETRICO -> {
                addSphere(
                    pos = Vec3(0.07f, headCenter.y + 0.125f, 0.165f),
                    rx = 0.145f, ry = 0.075f,
                    base = hair, highlightColor = hairHi,
                    zBias = 0.02f
                )
                addCapsule(
                    a = Vec3(-0.18f, headCenter.y + 0.09f, 0.06f),
                    b = Vec3(-0.20f, headCenter.y - 0.14f, 0.04f),
                    r1 = 0.048f, r2 = 0.034f,
                    base = hair, zBias = 0.01f
                )
            }
            HairStyleOption.ONDULADO_NOBRE -> {
                for (side in listOf(-1f, 1f)) {
                    addSphere(
                        pos = Vec3(side * 0.21f, headCenter.y - 0.02f, 0.02f),
                        rx = 0.082f, ry = 0.135f,
                        base = hair, highlightColor = hairHi,
                        zBias = 0.005f
                    )
                    addSphere(
                        pos = Vec3(side * 0.18f, headCenter.y - 0.14f, -0.06f),
                        rx = 0.075f, ry = 0.085f,
                        base = hair, highlightColor = hairHi,
                        zBias = -0.01f
                    )
                }
                addSphere(
                    pos = Vec3(0f, headCenter.y + 0.155f, 0.145f),
                    rx = 0.175f, ry = 0.062f,
                    base = hair, highlightColor = hairHi,
                    zBias = 0.015f
                )
            }
            HairStyleOption.COQUE_GUERREIRO -> {
                // High rear bun + golden band
                addSphere(
                    pos = Vec3(0f, headCenter.y + 0.26f, -0.09f),
                    rx = 0.095f, ry = 0.085f,
                    base = hair, highlightColor = hairHi,
                    zBias = -0.01f
                )
                addSphere(
                    pos = Vec3(0f, headCenter.y + 0.20f, -0.075f),
                    rx = 0.075f, ry = 0.024f,
                    base = ImperialGold,
                    zBias = -0.005f
                )
            }
        }
    }

    // Painter's algorithm: draw back-to-front by depthZ
    primitives.sortBy { it.depthZ }
    primitives.forEach { it.draw(this) }
}
