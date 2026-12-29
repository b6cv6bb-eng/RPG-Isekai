package com.example.ui.screens.creation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.EyeColorOption
import com.example.data.model.GenderOption
import com.example.data.model.HairColorOption
import com.example.data.model.HairStyleOption
import com.example.data.model.OriginOption
import com.example.data.model.PersonalityTrait
import com.example.data.model.PhysicalTraitOption
import com.example.data.model.ProtagonistDraft
import com.example.data.model.SkinToneOption
import com.example.ui.components.Character3DViewport
import com.example.ui.components.ProtagonistPortrait
import com.example.ui.theme.AgedSilver
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AstralGoldLight
import com.example.ui.theme.AstralTeal
import com.example.ui.theme.BrassHairline
import com.example.ui.theme.CrimsonWax
import com.example.ui.theme.ElevatedBronzeSlate
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.RunicSlate

@Composable
fun CharacterCreationScreen(
    viewModel: CharacterCreationViewModel,
    onBackToMenu: () -> Unit,
    onEnterTestMode: (Long) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDiscardDialog by remember { mutableStateOf(false) }

    val handleBack: () -> Unit = {
        if (uiState.hasUnsavedEdits) {
            showDiscardDialog = true
        } else {
            onBackToMenu()
        }
    }

    BackHandler(onBack = handleBack)

    // Destiny-inspired dark studio void backdrop + 3-column landscape architecture
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    0.0f to Color(0xFF07090F),
                    0.32f to Color(0xFF101624),
                    1.0f to ObsidianVoid
                )
            )
            .windowInsetsPadding(WindowInsets.displayCutout)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("character_creation_screen")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // LEFT: Full-height interactive 3D Character Model Viewport
            Character3DViewport(
                protagonist = uiState.draft,
                cameraMode = uiState.cameraMode,
                onCameraModeChange = viewModel::setCameraMode,
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight()
                    .testTag("protagonist_preview_panel")
            )

            // CENTER: Vertical Destiny-style Category Column + Confirm/Back
            Column(
                modifier = Modifier
                    .weight(0.23f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.creation_title).uppercase(),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = ParchmentIvory,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )

                    DestinyCategoryRow(
                        label = stringResource(R.string.creation_tab_identity),
                        selected = uiState.activeTab == CreationTab.IDENTITY,
                        onClick = { viewModel.selectTab(CreationTab.IDENTITY) },
                        testTag = "creation_tab_identity"
                    )
                    DestinyCategoryRow(
                        label = stringResource(R.string.creation_tab_face),
                        selected = uiState.activeTab == CreationTab.FACE_SKIN,
                        onClick = { viewModel.selectTab(CreationTab.FACE_SKIN) },
                        testTag = "creation_tab_face"
                    )
                    DestinyCategoryRow(
                        label = stringResource(R.string.creation_tab_hair),
                        selected = uiState.activeTab == CreationTab.HAIR,
                        onClick = { viewModel.selectTab(CreationTab.HAIR) },
                        testTag = "creation_tab_hair"
                    )
                    DestinyCategoryRow(
                        label = stringResource(R.string.creation_tab_marks),
                        selected = uiState.activeTab == CreationTab.MARKS,
                        onClick = { viewModel.selectTab(CreationTab.MARKS) },
                        testTag = "creation_tab_marks"
                    )
                    DestinyCategoryRow(
                        label = stringResource(R.string.creation_tab_essence),
                        selected = uiState.activeTab == CreationTab.ESSENCE,
                        onClick = { viewModel.selectTab(CreationTab.ESSENCE) },
                        testTag = "creation_tab_essence"
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Voltar
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .clickable(
                                onClickLabel = stringResource(R.string.action_back),
                                onClick = handleBack
                            )
                            .testTag("creation_back_button"),
                        color = MidnightSlate.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, BrassHairline)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                                tint = AgedSilver,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Concluir / Confirmar Personagem
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .clickable(enabled = !uiState.isSaving, onClick = viewModel::confirmCharacter)
                            .testTag("confirm_character_button"),
                        color = ImperialGold.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, AstralGoldLight)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.action_confirm_character).uppercase(),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = ObsidianVoid,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // RIGHT: Destiny-style Visual Grid & Attribute Panel
            Box(
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight()
                    .background(Color(0xFF0E131F).copy(alpha = 0.78f), RoundedCornerShape(6.dp))
                    .border(1.dp, BrassHairline.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                    .padding(10.dp)
            ) {
                AnimatedContent(
                    targetState = uiState.activeTab,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "destiny_right_panel"
                ) { tab ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when (tab) {
                            CreationTab.IDENTITY -> IdentitySection(uiState, viewModel)
                            CreationTab.FACE_SKIN -> FaceAndSkinSection(uiState, viewModel)
                            CreationTab.HAIR -> HairGridSection(uiState, viewModel)
                            CreationTab.MARKS -> MarksSection(uiState, viewModel)
                            CreationTab.ESSENCE -> EssenceSection(uiState, viewModel)
                        }
                    }
                }
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            containerColor = MidnightSlate,
            titleContentColor = AstralGoldLight,
            textContentColor = ParchmentIvory,
            title = { Text(stringResource(R.string.creation_discard_title)) },
            text = { Text(stringResource(R.string.creation_discard_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onBackToMenu()
                    }
                ) {
                    Text(stringResource(R.string.creation_discard_confirm), color = CrimsonWax)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(stringResource(R.string.action_cancel), color = AgedSilver)
                }
            }
        )
    }

    if (uiState.showConfirmedDialog) {
        ConfirmedProtagonistDialog(
            draft = uiState.draft,
            onEnterTestMode = {
                val saveId = uiState.confirmedSaveId ?: 0L
                viewModel.dismissConfirmedDialog()
                onEnterTestMode(saveId)
            },
            onReturnToMenu = {
                viewModel.dismissConfirmedDialog()
                onBackToMenu()
            },
            onKeepEditing = viewModel::dismissConfirmedDialog
        )
    }
}

@Composable
private fun DestinyCategoryRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(3.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(3.dp),
        color = if (selected) ElevatedBronzeSlate.copy(alpha = 0.85f) else Color(0xFF0C101A).copy(alpha = 0.72f),
        border = BorderStroke(
            width = if (selected) 1.8.dp else 0.8.dp,
            color = if (selected) ParchmentIvory else BrassHairline.copy(alpha = 0.75f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) ParchmentIvory else AgedSilver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(16.dp)
                        .background(ImperialGold)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IdentitySection(
    uiState: CharacterCreationUiState,
    viewModel: CharacterCreationViewModel
) {
    val draft = uiState.draft
    DestinyHeader(stringResource(R.string.creation_tab_identity))

    OutlinedTextField(
        value = draft.firstName,
        onValueChange = viewModel::updateFirstName,
        label = { Text(stringResource(R.string.creation_field_first_name)) },
        placeholder = { Text(stringResource(R.string.creation_field_first_name_hint)) },
        isError = uiState.nameError,
        supportingText = if (uiState.nameError) {
            { Text(stringResource(R.string.creation_error_name_required), color = CrimsonWax) }
        } else null,
        singleLine = true,
        colors = fantasyTextFieldColors(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("first_name_input")
    )

    OutlinedTextField(
        value = draft.lastName,
        onValueChange = viewModel::updateLastName,
        label = { Text(stringResource(R.string.creation_field_last_name)) },
        placeholder = { Text(stringResource(R.string.creation_field_last_name_hint)) },
        singleLine = true,
        colors = fantasyTextFieldColors(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("last_name_input")
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        DestinySubHeader(stringResource(R.string.creation_field_gender))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GenderOption.entries.forEach { option ->
                FantasySelectChip(
                    label = option.label,
                    selected = draft.gender == option,
                    onClick = { viewModel.updateGender(option) },
                    testTag = "gender_option_${option.name.lowercase()}"
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DestinySubHeader(stringResource(R.string.creation_field_age))
            Text("${draft.age} anos", style = MaterialTheme.typography.titleSmall, color = AstralGoldLight)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.updateAge(draft.age - 1) },
                modifier = Modifier.testTag("age_decrease_button")
            ) {
                Icon(Icons.Filled.Remove, contentDescription = "Diminuir idade", tint = AstralGoldLight)
            }
            Slider(
                value = draft.age.toFloat(),
                onValueChange = { viewModel.updateAge(it.toInt()) },
                valueRange = 16f..65f,
                colors = SliderDefaults.colors(
                    thumbColor = AstralGoldLight,
                    activeTrackColor = ImperialGold,
                    inactiveTrackColor = BrassHairline
                ),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { viewModel.updateAge(draft.age + 1) },
                modifier = Modifier.testTag("age_increase_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Aumentar idade", tint = AstralGoldLight)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FaceAndSkinSection(
    uiState: CharacterCreationUiState,
    viewModel: CharacterCreationViewModel
) {
    val draft = uiState.draft
    DestinyHeader(stringResource(R.string.creation_tab_face))

    // Skin Tone Swatches Grid
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            DestinySubHeader(stringResource(R.string.creation_field_skin_tone))
            Text(draft.skinTone.label, style = MaterialTheme.typography.bodySmall, color = AstralGoldLight)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SkinToneOption.entries.forEach { tone ->
                SquareSwatchButton(
                    color = tone.color,
                    selected = draft.skinTone == tone,
                    contentDescription = tone.label,
                    onClick = { viewModel.updateSkinTone(tone) },
                    testTag = "skin_tone_${tone.name.lowercase()}"
                )
            }
        }
    }

    // Eye Color Swatches Grid
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            DestinySubHeader(stringResource(R.string.creation_field_eye_color))
            Text(draft.eyeColor.label, style = MaterialTheme.typography.bodySmall, color = AstralGoldLight)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EyeColorOption.entries.forEach { eye ->
                SquareSwatchButton(
                    color = eye.color,
                    selected = draft.eyeColor == eye,
                    contentDescription = eye.label,
                    onClick = { viewModel.updateEyeColor(eye) },
                    testTag = "eye_color_${eye.name.lowercase()}"
                )
            }
        }
    }

    // Height
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DestinySubHeader(stringResource(R.string.creation_field_height))
            Text(
                text = "${draft.heightCm} cm • ${draft.heightCategory.label}",
                style = MaterialTheme.typography.bodySmall,
                color = AstralGoldLight
            )
        }
        Slider(
            value = draft.heightCm.toFloat(),
            onValueChange = { viewModel.updateHeightCm(it.toInt()) },
            valueRange = 150f..205f,
            colors = SliderDefaults.colors(
                thumbColor = AstralGoldLight,
                activeTrackColor = ImperialGold,
                inactiveTrackColor = BrassHairline
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HairGridSection(
    uiState: CharacterCreationUiState,
    viewModel: CharacterCreationViewModel
) {
    val draft = uiState.draft
    DestinyHeader("${stringResource(R.string.creation_field_hair_style)} — ${draft.hairStyle.label}")

    // Visual Hairstyle Silhouette Grid (Careca + 6 hairstyles)
    val styles = HairStyleOption.entries
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        styles.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { style ->
                    HairStyleGridTile(
                        style = style,
                        selected = draft.hairStyle == style,
                        onClick = { viewModel.updateHairStyle(style) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(2.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        DestinyHeader(stringResource(R.string.creation_field_hair_color))
        Text(draft.hairColor.label, style = MaterialTheme.typography.bodySmall, color = AstralGoldLight)
    }

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        HairColorOption.entries.forEach { hair ->
            SquareSwatchButton(
                color = hair.color,
                selected = draft.hairColor == hair,
                contentDescription = hair.label,
                onClick = { viewModel.updateHairColor(hair) },
                testTag = "hair_color_${hair.name.lowercase()}"
            )
        }
    }
}

@Composable
private fun HairStyleGridTile(
    style: HairStyleOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClickLabel = style.label, onClick = onClick)
            .testTag("hair_style_${style.name.lowercase()}"),
        shape = RoundedCornerShape(4.dp),
        color = if (selected) ElevatedBronzeSlate else RunicSlate.copy(alpha = 0.65f),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) ParchmentIvory else BrassHairline
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cx = w * 0.5f
                val fill = if (selected) ParchmentIvory else AgedSilver.copy(alpha = 0.85f)

                if (style == HairStyleOption.CARECA) {
                    // Smooth bald head dome outline + specular shine arc
                    val headRadius = minOf(w, h) * 0.34f
                    val center = Offset(cx, h * 0.54f)
                    drawCircle(
                        color = fill,
                        radius = headRadius,
                        center = center,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.2.dp.toPx())
                    )
                    drawArc(
                        color = fill,
                        startAngle = 215f,
                        sweepAngle = 52f,
                        useCenter = false,
                        topLeft = Offset(center.x - headRadius * 0.68f, center.y - headRadius * 0.68f),
                        size = androidx.compose.ui.geometry.Size(headRadius * 1.36f, headRadius * 1.36f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 2.dp.toPx(),
                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                    )
                } else {
                    val p = Path().apply {
                        when (style) {
                            HairStyleOption.CARECA -> Unit
                            HairStyleOption.CURTO_DESFIADO -> {
                                moveTo(cx - w * 0.28f, h * 0.65f)
                                quadraticTo(cx - w * 0.28f, h * 0.16f, cx, h * 0.16f)
                                quadraticTo(cx + w * 0.28f, h * 0.16f, cx + w * 0.28f, h * 0.65f)
                                lineTo(cx + w * 0.16f, h * 0.42f)
                                lineTo(cx, h * 0.56f)
                                lineTo(cx - w * 0.16f, h * 0.42f)
                                close()
                            }
                            HairStyleOption.LONGO_FLUIDO -> {
                                moveTo(cx - w * 0.30f, h * 0.90f)
                                quadraticTo(cx - w * 0.34f, h * 0.18f, cx, h * 0.16f)
                                quadraticTo(cx + w * 0.34f, h * 0.18f, cx + w * 0.30f, h * 0.90f)
                                lineTo(cx + w * 0.15f, h * 0.84f)
                                lineTo(cx + w * 0.14f, h * 0.44f)
                                lineTo(cx - w * 0.14f, h * 0.44f)
                                lineTo(cx - w * 0.15f, h * 0.84f)
                                close()
                            }
                            HairStyleOption.TRANCA_REAL -> {
                                moveTo(cx - w * 0.26f, h * 0.55f)
                                quadraticTo(cx - w * 0.28f, h * 0.18f, cx, h * 0.16f)
                                quadraticTo(cx + w * 0.28f, h * 0.18f, cx + w * 0.26f, h * 0.55f)
                                lineTo(cx + w * 0.16f, h * 0.90f)
                                lineTo(cx + w * 0.06f, h * 0.88f)
                                lineTo(cx + w * 0.08f, h * 0.45f)
                                lineTo(cx - w * 0.16f, h * 0.45f)
                                close()
                            }
                            HairStyleOption.CORTE_ASSIMETRICO -> {
                                moveTo(cx - w * 0.28f, h * 0.72f)
                                quadraticTo(cx - w * 0.28f, h * 0.16f, cx, h * 0.16f)
                                quadraticTo(cx + w * 0.30f, h * 0.18f, cx + w * 0.28f, h * 0.58f)
                                lineTo(cx + w * 0.05f, h * 0.40f)
                                lineTo(cx - w * 0.16f, h * 0.75f)
                                close()
                            }
                            HairStyleOption.ONDULADO_NOBRE -> {
                                moveTo(cx - w * 0.32f, h * 0.78f)
                                cubicTo(cx - w * 0.36f, h * 0.30f, cx - w * 0.16f, h * 0.14f, cx, h * 0.16f)
                                cubicTo(cx + w * 0.16f, h * 0.14f, cx + w * 0.36f, h * 0.30f, cx + w * 0.32f, h * 0.78f)
                                lineTo(cx + w * 0.16f, h * 0.50f)
                                lineTo(cx, h * 0.38f)
                                lineTo(cx - w * 0.16f, h * 0.50f)
                                close()
                            }
                            HairStyleOption.COQUE_GUERREIRO -> {
                                moveTo(cx - w * 0.25f, h * 0.60f)
                                quadraticTo(cx - w * 0.26f, h * 0.26f, cx, h * 0.24f)
                                quadraticTo(cx + w * 0.26f, h * 0.26f, cx + w * 0.25f, h * 0.60f)
                                close()
                            }
                        }
                    }
                    drawPath(p, color = fill)
                    if (style == HairStyleOption.COQUE_GUERREIRO) {
                        drawCircle(color = fill, radius = w * 0.14f, center = Offset(cx, h * 0.19f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MarksSection(
    uiState: CharacterCreationUiState,
    viewModel: CharacterCreationViewModel
) {
    val draft = uiState.draft
    DestinyHeader(stringResource(R.string.creation_field_physical_traits))

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        PhysicalTraitOption.entries.forEach { trait ->
            FantasySelectChip(
                label = trait.label,
                selected = trait in draft.physicalTraits,
                onClick = { viewModel.togglePhysicalTrait(trait) },
                testTag = "trait_${trait.name.lowercase()}"
            )
        }
    }

    OutlinedTextField(
        value = draft.visualNotes,
        onValueChange = viewModel::updateVisualNotes,
        label = { Text(stringResource(R.string.creation_field_visual_notes)) },
        placeholder = { Text(stringResource(R.string.creation_field_visual_notes_hint)) },
        maxLines = 2,
        colors = fantasyTextFieldColors(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("visual_notes_input")
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EssenceSection(
    uiState: CharacterCreationUiState,
    viewModel: CharacterCreationViewModel
) {
    val draft = uiState.draft
    DestinyHeader(stringResource(R.string.creation_tab_essence))

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        DestinySubHeader(stringResource(R.string.creation_field_personality))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PersonalityTrait.entries.forEach { trait ->
                FantasySelectChip(
                    label = trait.label,
                    selected = draft.personality == trait,
                    onClick = { viewModel.updatePersonality(trait) },
                    testTag = "personality_${trait.name.lowercase()}"
                )
            }
        }
        Text(
            text = draft.personality.description,
            style = MaterialTheme.typography.bodySmall,
            color = AgedSilver,
            modifier = Modifier
                .fillMaxWidth()
                .background(RunicSlate.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                .padding(8.dp)
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        DestinySubHeader(stringResource(R.string.creation_field_origin))
        OriginOption.entries.forEach { origin ->
            val selected = draft.origin == origin
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { viewModel.updateOrigin(origin) }
                    .testTag("origin_${origin.name.lowercase()}"),
                shape = RoundedCornerShape(6.dp),
                color = if (selected) ElevatedBronzeSlate else RunicSlate.copy(alpha = 0.55f),
                border = BorderStroke(
                    width = if (selected) 1.4.dp else 0.8.dp,
                    color = if (selected) ImperialGold else BrassHairline
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(origin.auraColor)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = origin.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) AstralGoldLight else ParchmentIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = origin.summary,
                            style = MaterialTheme.typography.labelSmall,
                            color = AgedSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = AstralGoldLight,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }

    OutlinedTextField(
        value = draft.customOriginDetail,
        onValueChange = viewModel::updateCustomOriginDetail,
        label = { Text(stringResource(R.string.creation_field_custom_origin)) },
        placeholder = { Text(stringResource(R.string.creation_field_custom_origin_hint)) },
        maxLines = 2,
        colors = fantasyTextFieldColors(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_origin_input")
    )

    OutlinedTextField(
        value = draft.biography,
        onValueChange = viewModel::updateBiography,
        label = { Text("${stringResource(R.string.creation_field_bio)} *") },
        placeholder = { Text(stringResource(R.string.creation_field_bio_hint)) },
        isError = uiState.bioError,
        supportingText = if (uiState.bioError) {
            { Text(stringResource(R.string.creation_error_bio_required), color = CrimsonWax) }
        } else null,
        minLines = 3,
        maxLines = 4,
        colors = fantasyTextFieldColors(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("biography_input")
    )
}

@Composable
private fun DestinyHeader(title: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = ParchmentIvory
        )
        HorizontalDivider(color = BrassHairline, thickness = 1.dp)
    }
}

@Composable
private fun DestinySubHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = AstralGoldLight
    )
}

@Composable
private fun FantasySelectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val shape = RoundedCornerShape(4.dp)
    Surface(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = shape,
        color = if (selected) ImperialGold.copy(alpha = 0.22f) else RunicSlate.copy(alpha = 0.72f),
        border = BorderStroke(
            width = if (selected) 1.4.dp else 1.dp,
            color = if (selected) ImperialGold else BrassHairline
        )
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) AstralGoldLight else ParchmentIvory
            )
        }
    }
}

@Composable
private fun SquareSwatchButton(
    color: Color,
    selected: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clickable(onClickLabel = contentDescription, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(if (selected) 36.dp else 32.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
                .border(
                    width = if (selected) 2.2.dp else 0.8.dp,
                    color = if (selected) ParchmentIvory else AntiqueBrass,
                    shape = RoundedCornerShape(3.dp)
                )
        )
    }
}

@Composable
private fun fantasyTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ImperialGold,
    unfocusedBorderColor = BrassHairline,
    errorBorderColor = CrimsonWax,
    focusedLabelColor = AstralGoldLight,
    unfocusedLabelColor = AgedSilver,
    focusedTextColor = ParchmentIvory,
    unfocusedTextColor = ParchmentIvory,
    focusedPlaceholderColor = AgedSilver.copy(alpha = 0.55f),
    unfocusedPlaceholderColor = AgedSilver.copy(alpha = 0.55f),
    cursorColor = AstralGoldLight,
    focusedContainerColor = RunicSlate.copy(alpha = 0.55f),
    unfocusedContainerColor = RunicSlate.copy(alpha = 0.4f)
)

@Composable
private fun ConfirmedProtagonistDialog(
    draft: ProtagonistDraft,
    onEnterTestMode: () -> Unit,
    onReturnToMenu: () -> Unit,
    onKeepEditing: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onKeepEditing,
        containerColor = MidnightSlate,
        titleContentColor = AstralGoldLight,
        textContentColor = ParchmentIvory,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = AstralTeal,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = stringResource(R.string.creation_confirmed_title),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProtagonistPortrait(protagonist = draft, size = 72.dp)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = draft.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        color = AstralGoldLight
                    )
                    Text(
                        text = "${draft.gender.label} • ${draft.age} anos • ${draft.heightCm} cm",
                        style = MaterialTheme.typography.bodySmall,
                        color = ParchmentIvory
                    )
                    Text(
                        text = "Personalidade: ${draft.personality.label} | Origem: ${draft.origin.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AgedSilver
                    )
                    Text(
                        text = stringResource(R.string.creation_confirmed_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = AstralTeal
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(
                    onClick = onReturnToMenu,
                    modifier = Modifier.testTag("confirmed_return_menu_button")
                ) {
                    Text(
                        text = stringResource(R.string.creation_confirmed_return_menu),
                        color = AgedSilver
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ImperialGold,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onEnterTestMode)
                        .testTag("confirmed_enter_test_button")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.action_enter_test_mode),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianVoid
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onKeepEditing,
                modifier = Modifier.testTag("confirmed_keep_editing_button")
            ) {
                Text(
                    text = stringResource(R.string.creation_confirmed_keep_editing),
                    color = AgedSilver
                )
            }
        }
    )
}
