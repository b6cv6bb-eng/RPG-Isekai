package com.example.ui.screens.continuegame

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.SaveSlot
import com.example.ui.components.AstralDustOverlay
import com.example.ui.components.FantasyActionButton
import com.example.ui.components.FantasyButtonVariant
import com.example.ui.components.GildedDivider
import com.example.ui.components.OrnatePanel
import com.example.ui.components.ProtagonistPortrait
import com.example.ui.components.RunicCrestEmblem
import com.example.ui.theme.AgedSilver
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AstralGoldLight
import com.example.ui.theme.AstralTeal
import com.example.ui.theme.CrimsonWax
import com.example.ui.theme.DeepManaTeal
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.LocalGameSettings
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.RunicSlate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ContinueGameScreen(
    viewModel: ContinueGameViewModel,
    onBackToMenu: () -> Unit,
    onCreateNewCharacter: () -> Unit,
    onEnterTestMode: (Long) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDeleteSlot by remember { mutableStateOf<SaveSlot?>(null) }
    var selectedSlotForInfo by remember { mutableStateOf<SaveSlot?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ObsidianVoid, MidnightSlate, ObsidianVoid)
                )
            )
            .testTag("continue_game_screen")
    ) {
        if (LocalGameSettings.current.astralParticlesEnabled) {
            AstralDustOverlay(particleCount = 10)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier
                    .widthIn(max = 820.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackToMenu,
                    modifier = Modifier.testTag("continue_top_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = AstralGoldLight
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.continue_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = AstralGoldLight
                    )
                    Text(
                        text = stringResource(R.string.continue_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = AgedSilver
                    )
                }
                Icon(
                    imageVector = Icons.Filled.HistoryEdu,
                    contentDescription = null,
                    tint = ImperialGold.copy(alpha = 0.85f),
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))
            GildedDivider(modifier = Modifier.widthIn(max = 820.dp))
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 820.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                when (val state = uiState) {
                    ContinueUiState.Loading -> {
                        CircularProgressIndicator(color = ImperialGold)
                    }

                    ContinueUiState.Empty -> {
                        EmptyChroniclesState(
                            onCreateNewCharacter = onCreateNewCharacter,
                            modifier = Modifier.widthIn(max = 480.dp)
                        )
                    }

                    is ContinueUiState.Chronicles -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 8.dp)
                        ) {
                            items(state.saves, key = { it.id }) { slot ->
                                SaveSlotCard(
                                    slot = slot,
                                    onSelect = { selectedSlotForInfo = slot },
                                    onRequestDelete = { pendingDeleteSlot = slot }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDeleteSlot?.let { slot ->
        AlertDialog(
            onDismissRequest = { pendingDeleteSlot = null },
            containerColor = MidnightSlate,
            titleContentColor = AstralGoldLight,
            textContentColor = ParchmentIvory,
            title = { Text(stringResource(R.string.continue_delete_dialog_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.continue_delete_dialog_body,
                        slot.protagonist.fullName
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSaveSlot(slot.id)
                        pendingDeleteSlot = null
                    }
                ) {
                    Text(stringResource(R.string.action_delete), color = CrimsonWax)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteSlot = null }) {
                    Text(stringResource(R.string.action_cancel), color = AgedSilver)
                }
            }
        )
    }

    selectedSlotForInfo?.let { slot ->
        AlertDialog(
            onDismissRequest = { selectedSlotForInfo = null },
            containerColor = MidnightSlate,
            titleContentColor = AstralGoldLight,
            textContentColor = ParchmentIvory,
            icon = {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = AstralTeal
                )
            },
            title = { Text(stringResource(R.string.continue_selected_dialog_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.continue_selected_dialog_body,
                        slot.protagonist.fullName
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedSlotForInfo = null
                        onEnterTestMode(slot.id)
                    },
                    modifier = Modifier.testTag("continue_enter_test_button")
                ) {
                    Text(stringResource(R.string.action_enter_test_mode), color = AstralGoldLight)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedSlotForInfo = null }) {
                    Text(stringResource(R.string.action_close), color = AgedSilver)
                }
            }
        )
    }
}

@Composable
private fun EmptyChroniclesState(
    onCreateNewCharacter: () -> Unit,
    modifier: Modifier = Modifier
) {
    OrnatePanel(
        modifier = modifier
            .fillMaxWidth()
            .testTag("continue_empty_state")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RunicCrestEmblem(modifier = Modifier.size(40.dp))
            Text(
                text = stringResource(R.string.continue_empty_title),
                style = MaterialTheme.typography.titleLarge,
                color = AstralGoldLight,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.continue_empty_body),
                style = MaterialTheme.typography.bodySmall,
                color = AgedSilver,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            FantasyActionButton(
                text = stringResource(R.string.continue_create_now),
                leadingIcon = Icons.Filled.AutoAwesome,
                variant = FantasyButtonVariant.PRIMARY_GOLD,
                onClick = onCreateNewCharacter,
                testTag = "continue_empty_create_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SaveSlotCard(
    slot: SaveSlot,
    onSelect: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val dateFormatted = remember(slot.updatedAtMillis) {
        val formatter = SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale("pt", "BR"))
        formatter.format(Date(slot.updatedAtMillis))
    }

    OrnatePanel(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("save_slot_card_${slot.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProtagonistPortrait(
                    protagonist = slot.protagonist,
                    size = 64.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = slot.protagonist.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        color = AstralGoldLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${slot.protagonist.gender.label} • ${slot.protagonist.age} anos • ${slot.protagonist.heightCm} cm",
                        style = MaterialTheme.typography.bodySmall,
                        color = ParchmentIvory
                    )
                    Text(
                        text = "Origem: ${slot.protagonist.origin.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AgedSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${slot.chapterLabel} • $dateFormatted",
                        style = MaterialTheme.typography.labelSmall,
                        color = AstralTeal
                    )
                }

                IconButton(
                    onClick = onRequestDelete,
                    modifier = Modifier.testTag("delete_save_button_${slot.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.continue_delete_cd),
                        tint = CrimsonWax
                    )
                }
            }

            if (slot.protagonist.biography.isNotBlank()) {
                Text(
                    text = slot.protagonist.biography,
                    style = MaterialTheme.typography.bodySmall,
                    color = AgedSilver,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RunicSlate.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = DeepManaTeal.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, AstralTeal.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = stringResource(R.string.continue_slot_ready_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = AstralTeal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                TextButton(
                    onClick = onSelect,
                    modifier = Modifier.testTag("select_save_button_${slot.id}")
                ) {
                    Text(
                        text = stringResource(R.string.continue_slot_load_action),
                        style = MaterialTheme.typography.labelMedium,
                        color = AstralGoldLight
                    )
                }
            }
        }
    }
}
