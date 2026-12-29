package com.example.ui.components

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.Icons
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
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
import com.example.ui.theme.RunicSlate
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class CameraFocusMode {
    FULL_BODY,
    FACE
}

@Composable
fun Character3DViewport(
    protagonist: ProtagonistDraft,
    cameraMode: CameraFocusMode,
    onCameraModeChange: (CameraFocusMode) -> Unit,
    modifier: Modifier = Modifier
) {
    var yawDegrees by remember { mutableFloatStateOf(-18f) }
    var autoSpin by remember { mutableStateOf(false) }

    val isInspection = LocalInspectionMode.current

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        protagonist.origin.auraColor.copy(alpha = 0.22f),
                        Color(0xFF0C101A),
                        ObsidianVoid
                    )
                )
            )
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    autoSpin = false
                    yawDegrees = (yawDegrees + dragAmount.x * 0.55f) % 360f
                }
            }
            .testTag("character_3d_viewport")
    ) {
        if (isInspection) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                ProtagonistPortrait(protagonist = protagonist, size = 180.dp)
            }
        } else {
            val renderer = remember { Character3DRenderer() }
            renderer.updateState(
                protagonist = protagonist,
                targetYaw = yawDegrees,
                targetCameraMode = cameraMode,
                autoRotate = autoSpin
            )

            var glViewRef by remember { mutableStateOf<GLSurfaceView?>(null) }

            DisposableEffect(glViewRef) {
                onDispose {
                    glViewRef?.onPause()
                }
            }

            AndroidView(
                factory = { ctx ->
                    createSafeGLSurfaceView(ctx, renderer).also { glViewRef = it }
                },
                update = { view ->
                    renderer.updateState(
                        protagonist = protagonist,
                        targetYaw = yawDegrees,
                        targetCameraMode = cameraMode,
                        autoRotate = autoSpin
                    )
                    view.requestRender()
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top-left subtle identity & rotation hint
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
        }

        // Top-right 360 spin / reset buttons
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { autoSpin = !autoSpin },
                modifier = Modifier.testTag("toggle_auto_spin_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Autorenew,
                    contentDescription = "Girar automaticamente",
                    tint = if (autoSpin) AstralTeal else AgedSilver,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = {
                    autoSpin = false
                    yawDegrees = -18f
                },
                modifier = Modifier.testTag("reset_rotation_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Resetar ângulo",
                    tint = AgedSilver,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Bottom HUD: Full Body / Face Zoom Switch + Drag Hint
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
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
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

@Composable
private fun CameraPresetChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
        color = if (selected) ImperialGold.copy(alpha = 0.22f) else MidnightSlate.copy(alpha = 0.84f),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) ImperialGold else BrassHairline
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

private fun createSafeGLSurfaceView(
    context: Context,
    renderer: Character3DRenderer
): GLSurfaceView {
    return GLSurfaceView(context).apply {
        setEGLContextClientVersion(2)
        setEGLConfigChooser(8, 8, 8, 8, 16, 0)
        holder.setFormat(android.graphics.PixelFormat.TRANSLUCENT)
        setZOrderOnTop(false)
        setRenderer(renderer)
        renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
    }
}

private class Character3DRenderer : GLSurfaceView.Renderer {
    @Volatile
    private var draft: ProtagonistDraft = ProtagonistDraft()

    @Volatile
    private var targetYawDeg: Float = -18f

    @Volatile
    private var cameraMode: CameraFocusMode = CameraFocusMode.FULL_BODY

    @Volatile
    private var autoSpin: Boolean = false

    private var currentYawDeg = -18f
    private var currentCamDist = 3.35f
    private var currentCamY = 0.96f
    private var timeSec = 0f

    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    private val mvMatrix = FloatArray(16)

    private var program = 0
    private var posHandle = 0
    private var normalHandle = 0
    private var mvpHandle = 0
    private var mvHandle = 0
    private var colorHandle = 0
    private var emitHandle = 0

    private lateinit var sphereMesh: Mesh3D
    private lateinit var cylinderMesh: Mesh3D
    private lateinit var boxMesh: Mesh3D
    private lateinit var ringMesh: Mesh3D

    fun updateState(
        protagonist: ProtagonistDraft,
        targetYaw: Float,
        targetCameraMode: CameraFocusMode,
        autoRotate: Boolean
    ) {
        draft = protagonist
        targetYawDeg = targetYaw
        cameraMode = targetCameraMode
        autoSpin = autoRotate
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.03f, 0.04f, 0.07f, 0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        val vs = compileShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
        program = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs)
            GLES20.glAttachShader(it, fs)
            GLES20.glLinkProgram(it)
        }

        posHandle = GLES20.glGetAttribLocation(program, "aPosition")
        normalHandle = GLES20.glGetAttribLocation(program, "aNormal")
        mvpHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix")
        mvHandle = GLES20.glGetUniformLocation(program, "uMVMatrix")
        colorHandle = GLES20.glGetUniformLocation(program, "uColor")
        emitHandle = GLES20.glGetUniformLocation(program, "uEmission")

        sphereMesh = createSphereMesh(stacks = 14, slices = 20)
        cylinderMesh = createCylinderMesh(slices = 18)
        boxMesh = createBoxMesh()
        ringMesh = createRingMesh(segments = 42, innerR = 0.88f, outerR = 1.0f)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / maxOf(1, height).toFloat()
        Matrix.perspectiveM(projectionMatrix, 0, 38f, ratio, 0.2f, 20f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)

        timeSec += 0.016f
        val activeDraft = draft

        if (autoSpin) {
            targetYawDeg = (targetYawDeg + 0.65f) % 360f
        }
        currentYawDeg += (targetYawDeg - currentYawDeg) * 0.16f

        val heightScale = 0.88f + ((activeDraft.heightCm - 150f) / 55f) * 0.22f
        val headY = 1.62f * heightScale

        val desiredDist = if (cameraMode == CameraFocusMode.FACE) 1.18f else 3.25f
        val desiredY = if (cameraMode == CameraFocusMode.FACE) headY - 0.04f else 0.94f * heightScale
        currentCamDist += (desiredDist - currentCamDist) * 0.14f
        currentCamY += (desiredY - currentCamY) * 0.14f

        Matrix.setLookAtM(
            viewMatrix,
            0,
            0f, currentCamY + 0.08f, currentCamDist,
            0f, currentCamY, 0f,
            0f, 1f, 0f
        )

        val breath = sin(timeSec * 2.1f) * 0.008f
        val yawRad = currentYawDeg

        // 1. Glowing Astral Pedestal on floor
        drawPedestal(activeDraft, yawRad)

        // 2. Character Root Transform (scale height + rotation)
        val isMale = activeDraft.gender == GenderOption.MASCULINO
        val isFemale = activeDraft.gender == GenderOption.FEMININO
        val isAthletic = PhysicalTraitOption.PORTE_ATLETICO in activeDraft.physicalTraits

        val shoulderW = when {
            isMale -> 0.23f
            isFemale -> 0.185f
            else -> 0.205f
        } * (if (isAthletic) 1.10f else 1f)

        val waistW = when {
            isMale -> 0.145f
            isFemale -> 0.118f
            else -> 0.132f
        }

        val hipW = when {
            isMale -> 0.155f
            isFemale -> 0.17f
            else -> 0.158f
        }

        val skin = activeDraft.skinTone.color
        val hair = activeDraft.hairColor.color
        val eye = activeDraft.eyeColor.color
        val aura = activeDraft.origin.auraColor
        val tunicColor = Color(0xFF1F273D)
        val leatherColor = Color(0xFF3E2B22)
        val trouserColor = Color(0xFF161A26)
        val goldColor = ImperialGold

        // Legs & Boots
        val legX = hipW * 0.56f
        for (side in listOf(-1f, 1f)) {
            // Boot
            drawPart(
                mesh = cylinderMesh,
                tx = side * legX, ty = 0.21f * heightScale, tz = 0.01f,
                sx = 0.062f, sy = 0.42f * heightScale, sz = 0.068f,
                rx = 0f, ry = yawRad, rz = side * -1.8f,
                color = leatherColor
            )
            // Foot tip
            drawPart(
                mesh = boxMesh,
                tx = side * legX, ty = 0.04f * heightScale, tz = 0.045f,
                sx = 0.072f, sy = 0.07f, sz = 0.13f,
                rx = 0f, ry = yawRad, rz = 0f,
                color = leatherColor
            )
            // Upper leg
            drawPart(
                mesh = cylinderMesh,
                tx = side * legX, ty = 0.62f * heightScale, tz = 0f,
                sx = 0.074f, sy = 0.44f * heightScale, sz = 0.076f,
                rx = 0f, ry = yawRad, rz = side * -2.2f,
                color = trouserColor
            )
        }

        // Hips & Belt
        drawPart(
            mesh = sphereMesh,
            tx = 0f, ty = 0.86f * heightScale, tz = 0f,
            sx = hipW, sy = 0.11f * heightScale, sz = 0.115f,
            rx = 0f, ry = yawRad, rz = 0f,
            color = trouserColor
        )
        drawPart(
            mesh = cylinderMesh,
            tx = 0f, ty = 0.93f * heightScale + breath, tz = 0f,
            sx = waistW * 1.05f, sy = 0.065f * heightScale, sz = 0.11f,
            rx = 0f, ry = yawRad, rz = 0f,
            color = leatherColor
        )
        // Belt buckle
        drawPart(
            mesh = boxMesh,
            tx = 0f, ty = 0.93f * heightScale + breath, tz = 0.112f,
            sx = 0.055f, sy = 0.05f, sz = 0.02f,
            rx = 0f, ry = yawRad, rz = 0f,
            color = goldColor,
            emission = 0.2f
        )

        // Torso & Chest Tunic
        drawPart(
            mesh = cylinderMesh,
            tx = 0f, ty = 1.15f * heightScale + breath, tz = 0f,
            sx = shoulderW * 0.84f, sy = 0.42f * heightScale, sz = 0.125f,
            rx = 0f, ry = yawRad, rz = 0f,
            color = tunicColor
        )
        // Chestplate / Vest accent
        drawPart(
            mesh = sphereMesh,
            tx = 0f, ty = 1.24f * heightScale + breath, tz = 0.02f,
            sx = shoulderW * 0.86f, sy = 0.16f * heightScale, sz = 0.128f,
            rx = 0f, ry = yawRad, rz = 0f,
            color = Color(0xFF2B3552)
        )
        // Origin chest crest gem
        drawPart(
            mesh = sphereMesh,
            tx = 0f, ty = 1.26f * heightScale + breath, tz = 0.145f,
            sx = 0.026f, sy = 0.032f, sz = 0.015f,
            rx = 0f, ry = yawRad, rz = 0f,
            color = aura,
            emission = 0.65f
        )

        // Isekai Traveler Cloak (back cape + shoulder mantle)
        drawPart(
            mesh = boxMesh,
            tx = 0f, ty = 1.01f * heightScale + breath, tz = -0.11f,
            sx = shoulderW * 1.92f, sy = 0.68f * heightScale, sz = 0.035f,
            rx = 7f, ry = yawRad, rz = 0f,
            color = Color(0xFF1A2236)
        )
        // Golden cloak collar trim
        drawPart(
            mesh = cylinderMesh,
            tx = 0f, ty = 1.37f * heightScale + breath, tz = -0.01f,
            sx = shoulderW * 0.72f, sy = 0.04f, sz = 0.135f,
            rx = 8f, ry = yawRad, rz = 0f,
            color = goldColor,
            emission = 0.18f
        )

        // Arms & Hands
        for (side in listOf(-1f, 1f)) {
            val shX = side * (shoulderW + 0.025f)
            // Shoulder pauldron
            drawPart(
                mesh = sphereMesh,
                tx = shX, ty = 1.32f * heightScale + breath, tz = 0f,
                sx = 0.072f, sy = 0.068f, sz = 0.072f,
                rx = 0f, ry = yawRad, rz = 0f,
                color = Color(0xFF2B3552)
            )
            // Upper arm
            drawPart(
                mesh = cylinderMesh,
                tx = shX + side * 0.03f, ty = 1.15f * heightScale + breath, tz = 0f,
                sx = 0.048f, sy = 0.28f * heightScale, sz = 0.048f,
                rx = 0f, ry = yawRad, rz = side * 9f,
                color = tunicColor
            )
            // Forearm / gauntlet
            drawPart(
                mesh = cylinderMesh,
                tx = shX + side * 0.06f, ty = 0.91f * heightScale + breath, tz = 0.03f,
                sx = 0.042f, sy = 0.25f * heightScale, sz = 0.042f,
                rx = -10f, ry = yawRad, rz = side * 5f,
                color = leatherColor
            )
            // Hand
            drawPart(
                mesh = sphereMesh,
                tx = shX + side * 0.065f, ty = 0.77f * heightScale + breath, tz = 0.055f,
                sx = 0.035f, sy = 0.042f, sz = 0.035f,
                rx = 0f, ry = yawRad, rz = 0f,
                color = skin
            )
        }

        // Neck
        drawPart(
            mesh = cylinderMesh,
            tx = 0f, ty = 1.44f * heightScale + breath, tz = 0f,
            sx = if (isMale) 0.055f else 0.046f,
            sy = 0.12f * heightScale,
            sz = 0.052f,
            rx = 0f, ry = yawRad, rz = 0f,
            color = skin
        )
        if (PhysicalTraitOption.TATUAGEM_ANTIGA in activeDraft.physicalTraits) {
            drawPart(
                mesh = cylinderMesh,
                tx = 0f, ty = 1.43f * heightScale + breath, tz = 0.005f,
                sx = 0.058f, sy = 0.02f, sz = 0.058f,
                rx = 0f, ry = yawRad, rz = 0f,
                color = AstralTeal,
                emission = 0.75f
            )
        }

        // Head
        val hCenterY = headY + breath
        drawPart(
            mesh = sphereMesh,
            tx = 0f, ty = hCenterY, tz = 0f,
            sx = if (isMale) 0.112f else 0.105f,
            sy = 0.132f,
            sz = 0.116f,
            rx = 0f, ry = yawRad, rz = 0f,
            color = skin
        )
        // Subtle jawline / nose bridge
        drawPart(
            mesh = boxMesh,
            tx = 0f, ty = hCenterY - 0.01f, tz = 0.112f,
            sx = 0.018f, sy = 0.035f, sz = 0.022f,
            rx = -8f, ry = yawRad, rz = 0f,
            color = skin
        )

        // Ears (or Elven pointed ears)
        val earOffset = if (isMale) 0.114f else 0.106f
        for (side in listOf(-1f, 1f)) {
            if (PhysicalTraitOption.ORELHAS_ELFICAS in activeDraft.physicalTraits) {
                drawPart(
                    mesh = boxMesh,
                    tx = side * (earOffset + 0.032f), ty = hCenterY + 0.015f, tz = -0.01f,
                    sx = 0.075f, sy = 0.022f, sz = 0.018f,
                    rx = 0f, ry = yawRad, rz = side * 22f,
                    color = skin
                )
            } else {
                drawPart(
                    mesh = sphereMesh,
                    tx = side * earOffset, ty = hCenterY - 0.005f, tz = 0f,
                    sx = 0.018f, sy = 0.032f, sz = 0.022f,
                    rx = 0f, ry = yawRad, rz = 0f,
                    color = skin
                )
            }
        }

        // Eyes & Brows
        val eyeZ = 0.102f
        val eyeY = hCenterY + 0.012f
        val astralEyes = PhysicalTraitOption.OLHAR_ASTRAL in activeDraft.physicalTraits
        for (side in listOf(-1f, 1f)) {
            val ex = side * 0.041f
            // Sclera
            drawPart(
                mesh = sphereMesh,
                tx = ex, ty = eyeY, tz = eyeZ,
                sx = 0.019f, sy = 0.014f, sz = 0.012f,
                rx = 0f, ry = yawRad, rz = 0f,
                color = Color(0xFFF4F2EC)
            )
            // Iris
            drawPart(
                mesh = sphereMesh,
                tx = ex, ty = eyeY, tz = eyeZ + 0.009f,
                sx = 0.011f, sy = 0.011f, sz = 0.008f,
                rx = 0f, ry = yawRad, rz = 0f,
                color = eye,
                emission = if (astralEyes) 0.85f else 0.15f
            )
            // Eyebrow
            drawPart(
                mesh = boxMesh,
                tx = ex, ty = eyeY + 0.024f, tz = eyeZ + 0.004f,
                sx = 0.034f, sy = 0.007f, sz = 0.008f,
                rx = 0f, ry = yawRad, rz = side * -5f,
                color = hair
            )
        }

        // Mouth
        drawPart(
            mesh = boxMesh,
            tx = 0f, ty = hCenterY - 0.052f, tz = 0.104f,
            sx = 0.036f, sy = 0.007f, sz = 0.008f,
            rx = 0f, ry = yawRad, rz = 0f,
            color = activeDraft.skinTone.shadowColor
        )

        // Visual Marks: Scar, Rune, Glasses
        if (PhysicalTraitOption.CICATRIZ_OLHO in activeDraft.physicalTraits) {
            drawPart(
                mesh = boxMesh,
                tx = -0.042f, ty = eyeY - 0.005f, tz = eyeZ + 0.014f,
                sx = 0.008f, sy = 0.068f, sz = 0.006f,
                rx = 0f, ry = yawRad, rz = 22f,
                color = Color(0xFFB54958)
            )
        }
        if (PhysicalTraitOption.MARCA_RUNICA in activeDraft.physicalTraits) {
            drawPart(
                mesh = boxMesh,
                tx = 0f, ty = hCenterY + 0.058f, tz = 0.104f,
                sx = 0.018f, sy = 0.018f, sz = 0.008f,
                rx = 0f, ry = yawRad, rz = 45f,
                color = AstralTeal,
                emission = 0.9f
            )
        }
        if (PhysicalTraitOption.OCULOS_ERUDITO in activeDraft.physicalTraits) {
            for (side in listOf(-1f, 1f)) {
                drawPart(
                    mesh = boxMesh,
                    tx = side * 0.041f, ty = eyeY, tz = eyeZ + 0.018f,
                    sx = 0.044f, sy = 0.028f, sz = 0.005f,
                    rx = 0f, ry = yawRad, rz = 0f,
                    color = goldColor,
                    emission = 0.2f
                )
            }
            drawPart(
                mesh = boxMesh,
                tx = 0f, ty = eyeY + 0.003f, tz = eyeZ + 0.018f,
                sx = 0.022f, sy = 0.005f, sz = 0.005f,
                rx = 0f, ry = yawRad, rz = 0f,
                color = goldColor
            )
        }

        // 3D Hair Styling
        drawHair3D(activeDraft.hairStyle, hCenterY, yawRad, hair, goldColor)
    }

    private fun drawHair3D(
        style: HairStyleOption,
        hCenterY: Float,
        yawRad: Float,
        hair: Color,
        goldColor: Color
    ) {
        // Crown cap
        drawPart(
            mesh = sphereMesh,
            tx = 0f, ty = hCenterY + 0.032f, tz = -0.012f,
            sx = 0.122f, sy = 0.118f, sz = 0.124f,
            rx = 0f, ry = yawRad, rz = 0f,
            color = hair
        )

        when (style) {
            HairStyleOption.CURTO_DESFIADO -> {
                for (i in -2..2) {
                    drawPart(
                        mesh = boxMesh,
                        tx = i * 0.034f, ty = hCenterY + 0.068f, tz = 0.095f,
                        sx = 0.032f, sy = 0.065f, sz = 0.028f,
                        rx = 22f, ry = yawRad, rz = i * -10f,
                        color = hair
                    )
                }
            }
            HairStyleOption.LONGO_FLUIDO -> {
                // Bangs
                for (side in listOf(-1f, 1f)) {
                    drawPart(
                        mesh = boxMesh,
                        tx = side * 0.065f, ty = hCenterY - 0.02f, tz = 0.065f,
                        sx = 0.048f, sy = 0.17f, sz = 0.048f,
                        rx = 0f, ry = yawRad, rz = side * -6f,
                        color = hair
                    )
                }
                // Long flowing back cascade
                drawPart(
                    mesh = boxMesh,
                    tx = 0f, ty = hCenterY - 0.19f, tz = -0.095f,
                    sx = 0.21f, sy = 0.42f, sz = 0.068f,
                    rx = 6f, ry = yawRad, rz = 0f,
                    color = hair
                )
            }
            HairStyleOption.TRANCA_REAL -> {
                // Side bangs + sculpted rear royal braid
                drawPart(
                    mesh = boxMesh,
                    tx = 0f, ty = hCenterY + 0.055f, tz = 0.088f,
                    sx = 0.15f, sy = 0.055f, sz = 0.035f,
                    rx = 16f, ry = yawRad, rz = 0f,
                    color = hair
                )
                for (idx in 0..4) {
                    drawPart(
                        mesh = sphereMesh,
                        tx = 0.045f, ty = hCenterY - 0.04f - idx * 0.065f, tz = -0.105f,
                        sx = 0.038f - idx * 0.003f, sy = 0.042f, sz = 0.038f,
                        rx = 0f, ry = yawRad, rz = 0f,
                        color = hair
                    )
                }
                drawPart(
                    mesh = sphereMesh,
                    tx = 0.045f, ty = hCenterY - 0.34f, tz = -0.105f,
                    sx = 0.022f, sy = 0.022f, sz = 0.022f,
                    rx = 0f, ry = yawRad, rz = 0f,
                    color = goldColor,
                    emission = 0.3f
                )
            }
            HairStyleOption.CORTE_ASSIMETRICO -> {
                drawPart(
                    mesh = boxMesh,
                    tx = 0.042f, ty = hCenterY + 0.035f, tz = 0.095f,
                    sx = 0.11f, sy = 0.095f, sz = 0.035f,
                    rx = 14f, ry = yawRad, rz = -22f,
                    color = hair
                )
                drawPart(
                    mesh = boxMesh,
                    tx = -0.07f, ty = hCenterY - 0.03f, tz = 0.04f,
                    sx = 0.045f, sy = 0.13f, sz = 0.045f,
                    rx = 0f, ry = yawRad, rz = 8f,
                    color = hair
                )
            }
            HairStyleOption.ONDULADO_NOBRE -> {
                for (side in listOf(-1f, 1f)) {
                    drawPart(
                        mesh = sphereMesh,
                        tx = side * 0.095f, ty = hCenterY - 0.03f, tz = 0.01f,
                        sx = 0.055f, sy = 0.125f, sz = 0.085f,
                        rx = 0f, ry = yawRad, rz = 0f,
                        color = hair
                    )
                }
                drawPart(
                    mesh = boxMesh,
                    tx = 0f, ty = hCenterY - 0.11f, tz = -0.085f,
                    sx = 0.22f, sy = 0.22f, sz = 0.075f,
                    rx = 6f, ry = yawRad, rz = 0f,
                    color = hair
                )
            }
            HairStyleOption.COQUE_GUERREIRO -> {
                // High rear/top bun + golden hair band
                drawPart(
                    mesh = sphereMesh,
                    tx = 0f, ty = hCenterY + 0.14f, tz = -0.06f,
                    sx = 0.062f, sy = 0.058f, sz = 0.062f,
                    rx = 0f, ry = yawRad, rz = 0f,
                    color = hair
                )
                drawPart(
                    mesh = cylinderMesh,
                    tx = 0f, ty = hCenterY + 0.11f, tz = -0.055f,
                    sx = 0.048f, sy = 0.024f, sz = 0.048f,
                    rx = -18f, ry = yawRad, rz = 0f,
                    color = goldColor,
                    emission = 0.25f
                )
            }
        }
    }

    private fun drawPedestal(activeDraft: ProtagonistDraft, yawRad: Float) {
        drawPart(
            mesh = cylinderMesh,
            tx = 0f, ty = -0.03f, tz = 0f,
            sx = 0.62f, sy = 0.05f, sz = 0.62f,
            rx = 0f, ry = yawRad, rz = 0f,
            color = Color(0xFF121726)
        )
        drawPart(
            mesh = ringMesh,
            tx = 0f, ty = 0.002f, tz = 0f,
            sx = 0.68f, sy = 1f, sz = 0.68f,
            rx = 0f, ry = timeSec * 18f, rz = 0f,
            color = ImperialGold,
            emission = 0.7f
        )
        drawPart(
            mesh = ringMesh,
            tx = 0f, ty = 0.004f, tz = 0f,
            sx = 0.50f, sy = 1f, sz = 0.50f,
            rx = 0f, ry = -timeSec * 28f, rz = 0f,
            color = activeDraft.origin.auraColor,
            emission = 0.85f
        )
    }

    private fun drawPart(
        mesh: Mesh3D,
        tx: Float,
        ty: Float,
        tz: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        rx: Float,
        ry: Float,
        rz: Float,
        color: Color,
        emission: Float = 0f
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        // Rotate whole character around Y by yawRad (origin at 0,0,0), then place part!
        Matrix.rotateM(modelMatrix, 0, ry, 0f, 1f, 0f)
        Matrix.translateM(modelMatrix, 0, tx, ty, tz)
        if (rx != 0f) Matrix.rotateM(modelMatrix, 0, rx, 1f, 0f, 0f)
        if (rz != 0f) Matrix.rotateM(modelMatrix, 0, rz, 0f, 0f, 1f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)

        Matrix.multiplyMM(mvMatrix, 0, viewMatrix, 0, modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, mvMatrix, 0)

        GLES20.glUniformMatrix4fv(mvpHandle, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(mvHandle, 1, false, mvMatrix, 0)
        GLES20.glUniform4f(colorHandle, color.red, color.green, color.blue, color.alpha)
        GLES20.glUniform1f(emitHandle, emission)

        mesh.draw(posHandle, normalHandle)
    }

    private fun compileShader(type: Int, src: String): Int {
        return GLES20.glCreateShader(type).also { shader ->
            GLES20.glShaderSource(shader, src)
            GLES20.glCompileShader(shader)
        }
    }

    private companion object {
        const val VERTEX_SHADER = """
            uniform mat4 uMVPMatrix;
            uniform mat4 uMVMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            varying vec3 vNormal;
            varying vec3 vViewPos;
            void main() {
                vec4 mvPos = uMVMatrix * vec4(aPosition, 1.0);
                vViewPos = -mvPos.xyz;
                vNormal = normalize((uMVMatrix * vec4(aNormal, 0.0)).xyz);
                gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
            }
        """

        const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec4 uColor;
            uniform float uEmission;
            varying vec3 vNormal;
            varying vec3 vViewPos;
            void main() {
                vec3 n = normalize(vNormal);
                vec3 v = normalize(vViewPos);
                vec3 keyDir = normalize(vec3(0.55, 0.80, 0.65));
                vec3 rimDir = normalize(vec3(-0.75, 0.35, -0.55));
                float keyDiff = max(dot(n, keyDir), 0.0);
                float rimDiff = max(dot(n, rimDir), 0.0);
                float fresnel = pow(1.0 - max(dot(n, v), 0.0), 2.4);
                vec3 lit = uColor.rgb * (0.42 + keyDiff * 0.68)
                         + vec3(0.24, 0.78, 0.72) * (rimDiff * 0.28 + fresnel * 0.22)
                         + uColor.rgb * uEmission;
                gl_FragColor = vec4(clamp(lit, 0.0, 1.0), uColor.a);
            }
        """
    }
}

private class Mesh3D(vertices: FloatArray, normals: FloatArray) {
    private val vertexCount = vertices.size / 3
    private val vertexBuffer: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
        .order(ByteOrder.nativeOrder()).asFloatBuffer().apply { put(vertices); position(0) }
    private val normalBuffer: FloatBuffer = ByteBuffer.allocateDirect(normals.size * 4)
        .order(ByteOrder.nativeOrder()).asFloatBuffer().apply { put(normals); position(0) }

    fun draw(posHandle: Int, normalHandle: Int) {
        GLES20.glEnableVertexAttribArray(posHandle)
        GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, 0, vertexBuffer)
        GLES20.glEnableVertexAttribArray(normalHandle)
        GLES20.glVertexAttribPointer(normalHandle, 3, GLES20.GL_FLOAT, false, 0, normalBuffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
        GLES20.glDisableVertexAttribArray(posHandle)
        GLES20.glDisableVertexAttribArray(normalHandle)
    }
}

private fun createSphereMesh(stacks: Int, slices: Int): Mesh3D {
    val verts = ArrayList<Float>()
    val norms = ArrayList<Float>()
    for (i in 0 until stacks) {
        val phi1 = (PI * i / stacks).toFloat()
        val phi2 = (PI * (i + 1) / stacks).toFloat()
        for (j in 0 until slices) {
            val th1 = (2.0 * PI * j / slices).toFloat()
            val th2 = (2.0 * PI * (j + 1) / slices).toFloat()

            fun pt(p: Float, t: Float): FloatArray {
                val sp = sin(p); val cp = cos(p)
                val st = sin(t); val ct = cos(t)
                return floatArrayOf(sp * ct, cp, sp * st)
            }
            val a = pt(phi1, th1); val b = pt(phi2, th1)
            val c = pt(phi2, th2); val d = pt(phi1, th2)
            for (v in listOf(a, b, c, a, c, d)) {
                verts.add(v[0]); verts.add(v[1]); verts.add(v[2])
                norms.add(v[0]); norms.add(v[1]); norms.add(v[2])
            }
        }
    }
    return Mesh3D(verts.toFloatArray(), norms.toFloatArray())
}

private fun createCylinderMesh(slices: Int): Mesh3D {
    val verts = ArrayList<Float>()
    val norms = ArrayList<Float>()
    for (i in 0 until slices) {
        val a1 = (2.0 * PI * i / slices).toFloat()
        val a2 = (2.0 * PI * (i + 1) / slices).toFloat()
        val x1 = cos(a1); val z1 = sin(a1)
        val x2 = cos(a2); val z2 = sin(a2)
        val sideTris = listOf(
            floatArrayOf(x1, -0.5f, z1) to floatArrayOf(x1, 0f, z1),
            floatArrayOf(x2, -0.5f, z2) to floatArrayOf(x2, 0f, z2),
            floatArrayOf(x2, 0.5f, z2) to floatArrayOf(x2, 0f, z2),
            floatArrayOf(x1, -0.5f, z1) to floatArrayOf(x1, 0f, z1),
            floatArrayOf(x2, 0.5f, z2) to floatArrayOf(x2, 0f, z2),
            floatArrayOf(x1, 0.5f, z1) to floatArrayOf(x1, 0f, z1)
        )
        sideTris.forEach { (v, n) ->
            verts.add(v[0]); verts.add(v[1]); verts.add(v[2])
            norms.add(n[0]); norms.add(n[1]); norms.add(n[2])
        }
        // Top cap
        for (v in listOf(
            floatArrayOf(0f, 0.5f, 0f),
            floatArrayOf(x2, 0.5f, z2),
            floatArrayOf(x1, 0.5f, z1)
        )) {
            verts.add(v[0]); verts.add(v[1]); verts.add(v[2])
            norms.add(0f); norms.add(1f); norms.add(0f)
        }
        // Bottom cap
        for (v in listOf(
            floatArrayOf(0f, -0.5f, 0f),
            floatArrayOf(x1, -0.5f, z1),
            floatArrayOf(x2, -0.5f, z2)
        )) {
            verts.add(v[0]); verts.add(v[1]); verts.add(v[2])
            norms.add(0f); norms.add(-1f); norms.add(0f)
        }
    }
    return Mesh3D(verts.toFloatArray(), norms.toFloatArray())
}

private fun createBoxMesh(): Mesh3D {
    val faces = listOf(
        // Front (+Z)
        floatArrayOf(0f, 0f, 1f) to arrayOf(
            floatArrayOf(-0.5f, -0.5f, 0.5f), floatArrayOf(0.5f, -0.5f, 0.5f), floatArrayOf(0.5f, 0.5f, 0.5f),
            floatArrayOf(-0.5f, -0.5f, 0.5f), floatArrayOf(0.5f, 0.5f, 0.5f), floatArrayOf(-0.5f, 0.5f, 0.5f)
        ),
        // Back (-Z)
        floatArrayOf(0f, 0f, -1f) to arrayOf(
            floatArrayOf(0.5f, -0.5f, -0.5f), floatArrayOf(-0.5f, -0.5f, -0.5f), floatArrayOf(-0.5f, 0.5f, -0.5f),
            floatArrayOf(0.5f, -0.5f, -0.5f), floatArrayOf(-0.5f, 0.5f, -0.5f), floatArrayOf(0.5f, 0.5f, -0.5f)
        ),
        // Left (-X)
        floatArrayOf(-1f, 0f, 0f) to arrayOf(
            floatArrayOf(-0.5f, -0.5f, -0.5f), floatArrayOf(-0.5f, -0.5f, 0.5f), floatArrayOf(-0.5f, 0.5f, 0.5f),
            floatArrayOf(-0.5f, -0.5f, -0.5f), floatArrayOf(-0.5f, 0.5f, 0.5f), floatArrayOf(-0.5f, 0.5f, -0.5f)
        ),
        // Right (+X)
        floatArrayOf(1f, 0f, 0f) to arrayOf(
            floatArrayOf(0.5f, -0.5f, 0.5f), floatArrayOf(0.5f, -0.5f, -0.5f), floatArrayOf(0.5f, 0.5f, -0.5f),
            floatArrayOf(0.5f, -0.5f, 0.5f), floatArrayOf(0.5f, 0.5f, -0.5f), floatArrayOf(0.5f, 0.5f, 0.5f)
        ),
        // Top (+Y)
        floatArrayOf(0f, 1f, 0f) to arrayOf(
            floatArrayOf(-0.5f, 0.5f, 0.5f), floatArrayOf(0.5f, 0.5f, 0.5f), floatArrayOf(0.5f, 0.5f, -0.5f),
            floatArrayOf(-0.5f, 0.5f, 0.5f), floatArrayOf(0.5f, 0.5f, -0.5f), floatArrayOf(-0.5f, 0.5f, -0.5f)
        ),
        // Bottom (-Y)
        floatArrayOf(0f, -1f, 0f) to arrayOf(
            floatArrayOf(-0.5f, -0.5f, -0.5f), floatArrayOf(0.5f, -0.5f, -0.5f), floatArrayOf(0.5f, -0.5f, 0.5f),
            floatArrayOf(-0.5f, -0.5f, -0.5f), floatArrayOf(0.5f, -0.5f, 0.5f), floatArrayOf(-0.5f, -0.5f, 0.5f)
        )
    )
    val verts = ArrayList<Float>()
    val norms = ArrayList<Float>()
    faces.forEach { (n, pts) ->
        pts.forEach { p ->
            verts.add(p[0]); verts.add(p[1]); verts.add(p[2])
            norms.add(n[0]); norms.add(n[1]); norms.add(n[2])
        }
    }
    return Mesh3D(verts.toFloatArray(), norms.toFloatArray())
}

private fun createRingMesh(segments: Int, innerR: Float, outerR: Float): Mesh3D {
    val verts = ArrayList<Float>()
    val norms = ArrayList<Float>()
    for (i in 0 until segments) {
        val a1 = (2.0 * PI * i / segments).toFloat()
        val a2 = (2.0 * PI * (i + 1) / segments).toFloat()
        val c1 = cos(a1); val s1 = sin(a1)
        val c2 = cos(a2); val s2 = sin(a2)
        val pts = listOf(
            floatArrayOf(c1 * innerR, 0f, s1 * innerR),
            floatArrayOf(c1 * outerR, 0f, s1 * outerR),
            floatArrayOf(c2 * outerR, 0f, s2 * outerR),
            floatArrayOf(c1 * innerR, 0f, s1 * innerR),
            floatArrayOf(c2 * outerR, 0f, s2 * outerR),
            floatArrayOf(c2 * innerR, 0f, s2 * innerR)
        )
        pts.forEach { p ->
            verts.add(p[0]); verts.add(p[1]); verts.add(p[2])
            norms.add(0f); norms.add(1f); norms.add(0f)
        }
    }
    return Mesh3D(verts.toFloatArray(), norms.toFloatArray())
}
