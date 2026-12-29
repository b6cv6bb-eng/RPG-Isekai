package com.example.ui.screens.creation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import com.example.ui.components.AstralDustOverlay
import com.example.ui.components.FantasyActionButton
import com.example.ui.components.FantasyButtonVariant
import com.example.ui.components.GildedDivider
import com.example.ui.components.OrnatePanel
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
    onBackToMenu: () -> Unit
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ObsidianVoid, MidnightSlate, ObsidianVoid)
                )
            )
            .testTag("character_creation_screen")
    ) {
        AstralDustOverlay(particleCount = 12)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = handleBack,
                    modifier = Modifier.testTag("creation_top_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = AstralGoldLight
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.creation_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = AstralGoldLight,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            GildedDivider(modifier = Modifier.widthIn(max = 1040.dp))
            Spacer(modifier = Modifier.height(10.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth()
            ) {
                val isWide = maxWidth >= 560.dp
                val isCompactHeight = maxHeight < 460.dp

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ProtagonistPreviewSidebar(
                            draft = uiState.draft,
                            compactHeight = isCompactHeight,
                            modifier = Modifier
                                .width(if (isCompactHeight) 250.dp else 310.dp)
                                .fillMaxHeight()
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            CreationTabsRow(
                                activeTab = uiState.activeTab,
                                onSelectTab = viewModel::selectTab
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            CreationFormPane(
                                uiState = uiState,
                                viewModel = viewModel,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProtagonistPreviewCompactBanner(draft = uiState.draft)

                        CreationTabsRow(
                            activeTab = uiState.activeTab,
                            onSelectTab = viewModel::selectTab
                        )

                        CreationFormPane(
                            uiState = uiState,
                            viewModel = viewModel,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Action Bar ("Voltar" & "Confirmar Personagem")
            Row(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FantasyActionButton(
                    text = stringResource(R.string.action_back),
                    leadingIcon = Icons.AutoMirrored.Filled.ArrowBack,
                    variant = FantasyButtonVariant.SECONDARY_RUNIC,
                    onClick = handleBack,
                    testTag = "creation_back_button",
                    modifier = Modifier.weight(0.42f)
                )

                FantasyActionButton(
                    text = stringResource(R.string.action_confirm_character),
                    leadingIcon = Icons.Filled.AutoAwesome,
                    variant = FantasyButtonVariant.PRIMARY_GOLD,
                    enabled = !uiState.isSaving,
                    onClick = viewModel::confirmCharacter,
                    testTag = "confirm_character_button",
                    modifier = Modifier.weight(0.58f)
                )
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
            onReturnToMenu = {
                viewModel.dismissConfirmedDialog()
                onBackToMenu()
            },
            onKeepEditing = viewModel::dismissConfirmedDialog
        )
    }
}

@Composable
private fun ProtagonistPreviewCompactBanner(
    draft: ProtagonistDraft
) {
    OrnatePanel(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("protagonist_preview_panel")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProtagonistPortrait(
                protagonist = draft,
                size = 86.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = draft.fullName.ifBlank { "Viajante Sem Nome" },
                    style = MaterialTheme.typography.headlineSmall,
                    color = AstralGoldLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${draft.gender.label} • ${draft.age} anos • ${draft.heightCm} cm",
                    style = MaterialTheme.typography.bodySmall,
                    color = ParchmentIvory
                )
                Text(
                    text = "Olhos ${draft.eyeColor.label} • Cabelo ${draft.hairColor.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AgedSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${draft.personality.label} • ${draft.origin.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AstralTeal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ProtagonistPreviewSidebar(
    draft: ProtagonistDraft,
    compactHeight: Boolean = false,
    modifier: Modifier = Modifier
) {
    OrnatePanel(
        modifier = modifier.testTag("protagonist_preview_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(if (compactHeight) 14.dp else 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compactHeight) 8.dp else 12.dp)
        ) {
            ProtagonistPortrait(
                protagonist = draft,
                size = if (compactHeight) 124.dp else 176.dp
            )

            Text(
                text = draft.fullName.ifBlank { "Viajante Sem Nome" },
                style = MaterialTheme.typography.headlineSmall,
                color = AstralGoldLight,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            GildedDivider()

            PreviewDetailRow("Gênero & Idade", "${draft.gender.label}, ${draft.age} anos")
            PreviewDetailRow("Estatura", "${draft.heightCm} cm (${draft.heightCategory.label})")
            PreviewDetailRow("Pele", draft.skinTone.label)
            PreviewDetailRow("Olhos", draft.eyeColor.label)
            PreviewDetailRow("Cabelo", "${draft.hairStyle.label} (${draft.hairColor.label})")
            PreviewDetailRow("Personalidade", draft.personality.label)
            PreviewDetailRow("Origem", draft.origin.label)

            if (draft.physicalTraits.isNotEmpty()) {
                PreviewDetailRow(
                    "Marcas",
                    draft.physicalTraits.joinToString(", ") { it.label }
                )
            }
        }
    }
}

@Composable
private fun PreviewDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = AgedSilver,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = ParchmentIvory,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CreationTabsRow(
    activeTab: CreationTab,
    onSelectTab: (CreationTab) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CreationTabButton(
            label = stringResource(R.string.creation_tab_identity),
            icon = Icons.Filled.Badge,
            selected = activeTab == CreationTab.IDENTITY,
            onClick = { onSelectTab(CreationTab.IDENTITY) },
            testTag = "creation_tab_identity",
            modifier = Modifier.weight(1f)
        )
        CreationTabButton(
            label = stringResource(R.string.creation_tab_appearance),
            icon = Icons.Filled.Face,
            selected = activeTab == CreationTab.APPEARANCE,
            onClick = { onSelectTab(CreationTab.APPEARANCE) },
            testTag = "creation_tab_appearance",
            modifier = Modifier.weight(1f)
        )
        CreationTabButton(
            label = stringResource(R.string.creation_tab_essence),
            icon = Icons.Filled.HistoryEdu,
            selected = activeTab == CreationTab.ESSENCE,
            onClick = { onSelectTab(CreationTab.ESSENCE) },
            testTag = "creation_tab_essence",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CreationTabButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = shape,
        color = if (selected) ElevatedBronzeSlate else RunicSlate.copy(alpha = 0.72f),
        border = BorderStroke(
            width = if (selected) 1.4.dp else 1.dp,
            color = if (selected) ImperialGold else BrassHairline
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) AstralGoldLight else AgedSilver,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) ParchmentIvory else AgedSilver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CreationFormPane(
    uiState: CharacterCreationUiState,
    viewModel: CharacterCreationViewModel,
    modifier: Modifier = Modifier
) {
    OrnatePanel(modifier = modifier) {
        AnimatedContent(
            targetState = uiState.activeTab,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
            label = "creation_form_tab"
        ) { tab ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                when (tab) {
                    CreationTab.IDENTITY -> IdentitySection(uiState, viewModel)
                    CreationTab.APPEARANCE -> AppearanceSection(uiState, viewModel)
                    CreationTab.ESSENCE -> EssenceSection(uiState, viewModel)
                }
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

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(stringResource(R.string.creation_field_gender))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel(stringResource(R.string.creation_field_age))
            Text(
                text = "${draft.age} anos",
                style = MaterialTheme.typography.titleMedium,
                color = AstralGoldLight
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
private fun AppearanceSection(
    uiState: CharacterCreationUiState,
    viewModel: CharacterCreationViewModel
) {
    val draft = uiState.draft

    // Skin Tone Swatches
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionLabel(stringResource(R.string.creation_field_skin_tone))
            Text(draft.skinTone.label, style = MaterialTheme.typography.bodySmall, color = AstralGoldLight)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SkinToneOption.entries.forEach { tone ->
                ColorSwatchButton(
                    color = tone.color,
                    selected = draft.skinTone == tone,
                    contentDescription = tone.label,
                    onClick = { viewModel.updateSkinTone(tone) },
                    testTag = "skin_tone_${tone.name.lowercase()}"
                )
            }
        }
    }

    // Eye Color Swatches
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionLabel(stringResource(R.string.creation_field_eye_color))
            Text(draft.eyeColor.label, style = MaterialTheme.typography.bodySmall, color = AstralGoldLight)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            EyeColorOption.entries.forEach { eye ->
                ColorSwatchButton(
                    color = eye.color,
                    selected = draft.eyeColor == eye,
                    contentDescription = eye.label,
                    onClick = { viewModel.updateEyeColor(eye) },
                    testTag = "eye_color_${eye.name.lowercase()}"
                )
            }
        }
    }

    // Hair Style
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(stringResource(R.string.creation_field_hair_style))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HairStyleOption.entries.forEach { style ->
                FantasySelectChip(
                    label = style.label,
                    selected = draft.hairStyle == style,
                    onClick = { viewModel.updateHairStyle(style) },
                    testTag = "hair_style_${style.name.lowercase()}"
                )
            }
        }
    }

    // Hair Color Swatches
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionLabel(stringResource(R.string.creation_field_hair_color))
            Text(draft.hairColor.label, style = MaterialTheme.typography.bodySmall, color = AstralGoldLight)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HairColorOption.entries.forEach { hair ->
                ColorSwatchButton(
                    color = hair.color,
                    selected = draft.hairColor == hair,
                    contentDescription = hair.label,
                    onClick = { viewModel.updateHairColor(hair) },
                    testTag = "hair_color_${hair.name.lowercase()}"
                )
            }
        }
    }

    // Height
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel(stringResource(R.string.creation_field_height))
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

    // Physical Traits
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(stringResource(R.string.creation_field_physical_traits))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(stringResource(R.string.creation_field_personality))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                .background(RunicSlate.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                .padding(10.dp)
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(stringResource(R.string.creation_field_origin))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OriginOption.entries.forEach { origin ->
                val selected = draft.origin == origin
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { viewModel.updateOrigin(origin) }
                        .testTag("origin_${origin.name.lowercase()}"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) ElevatedBronzeSlate else RunicSlate.copy(alpha = 0.6f),
                    border = BorderStroke(
                        width = if (selected) 1.4.dp else 1.dp,
                        color = if (selected) ImperialGold else BrassHairline
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(origin.auraColor)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = origin.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) AstralGoldLight else ParchmentIvory
                            )
                            Text(
                                text = origin.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = AgedSilver
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = AstralGoldLight,
                                modifier = Modifier.size(18.dp)
                            )
                        }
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
        maxLines = 5,
        colors = fantasyTextFieldColors(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("biography_input")
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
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
    val shape = RoundedCornerShape(8.dp)
    Surface(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = shape,
        color = if (selected) ImperialGold.copy(alpha = 0.2f) else RunicSlate.copy(alpha = 0.72f),
        border = BorderStroke(
            width = if (selected) 1.4.dp else 1.dp,
            color = if (selected) ImperialGold else BrassHairline
        )
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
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
private fun ColorSwatchButton(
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
            .clip(CircleShape)
            .clickable(onClickLabel = contentDescription, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(if (selected) 36.dp else 30.dp)
                .clip(CircleShape)
                .background(color)
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) AstralGoldLight else AntiqueBrass,
                    shape = CircleShape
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
    onReturnToMenu: () -> Unit,
    onKeepEditing: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onKeepEditing,
        containerColor = MidnightSlate,
        titleContentColor = AstralGoldLight,
        textContentColor = ParchmentIvory,
        icon = {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = AstralTeal,
                modifier = Modifier.size(32.dp)
            )
        },
        title = { Text(stringResource(R.string.creation_confirmed_title)) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProtagonistPortrait(protagonist = draft, size = 104.dp)
                Text(
                    text = draft.fullName,
                    style = MaterialTheme.typography.headlineSmall,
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
        },
        confirmButton = {
            TextButton(
                onClick = onReturnToMenu,
                modifier = Modifier.testTag("confirmed_return_menu_button")
            ) {
                Text(
                    text = stringResource(R.string.creation_confirmed_return_menu),
                    color = AstralGoldLight
                )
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
