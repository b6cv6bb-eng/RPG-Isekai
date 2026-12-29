package com.example.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AstralDustOverlay
import com.example.ui.components.GildedDivider
import com.example.ui.components.OrnatePanel
import com.example.ui.theme.AgedSilver
import com.example.ui.theme.AstralGoldLight
import com.example.ui.theme.AstralTeal
import com.example.ui.theme.BrassHairline
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.LocalGameSettings
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.RunicSlate
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBackToMenu: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val localSettings = LocalGameSettings.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ObsidianVoid, MidnightSlate, ObsidianVoid)))
            .testTag("settings_screen")
    ) {
        if (localSettings.astralParticlesEnabled) {
            AstralDustOverlay(particleCount = 10)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header
            Row(
                modifier = Modifier
                    .widthIn(max = 980.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackToMenu,
                    modifier = Modifier.testTag("settings_top_back_button")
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
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = AstralGoldLight
                    )
                    Text(
                        text = stringResource(R.string.settings_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = AgedSilver
                    )
                }
                TextButton(
                    onClick = viewModel::resetDefaults,
                    modifier = Modifier.testTag("settings_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.RestartAlt,
                        contentDescription = null,
                        tint = AgedSilver,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.settings_reset),
                        style = MaterialTheme.typography.labelMedium,
                        color = AgedSilver
                    )
                }
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = null,
                    tint = ImperialGold.copy(alpha = 0.85f),
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))
            GildedDivider(modifier = Modifier.widthIn(max = 980.dp))
            Spacer(modifier = Modifier.height(8.dp))

            // Two-column landscape settings layout (all options compact; scroll kept as fallback)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 980.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left Pane: Text & Readability
                OrnatePanel(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TextFields,
                                contentDescription = null,
                                tint = ImperialGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.settings_section_display),
                                style = MaterialTheme.typography.titleSmall,
                                color = AstralGoldLight
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.settings_text_size),
                                style = MaterialTheme.typography.bodySmall,
                                color = ParchmentIvory
                            )
                            Text(
                                text = "${(settings.textScale * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = AstralTeal
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = { viewModel.updateTextScale(settings.textScale - 0.05f) },
                                modifier = Modifier.testTag("text_scale_decrease")
                            ) {
                                Icon(
                                    Icons.Filled.Remove,
                                    contentDescription = "Diminuir texto",
                                    tint = AstralGoldLight,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Slider(
                                value = settings.textScale,
                                onValueChange = viewModel::updateTextScale,
                                valueRange = 0.80f..1.35f,
                                colors = SliderDefaults.colors(
                                    thumbColor = AstralGoldLight,
                                    activeTrackColor = ImperialGold,
                                    inactiveTrackColor = BrassHairline
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("text_scale_slider")
                            )
                            IconButton(
                                onClick = { viewModel.updateTextScale(settings.textScale + 0.05f) },
                                modifier = Modifier.testTag("text_scale_increase")
                            ) {
                                Icon(
                                    Icons.Filled.Add,
                                    contentDescription = "Aumentar texto",
                                    tint = AstralGoldLight,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.settings_text_preview),
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(RunicSlate.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )

                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_high_contrast),
                            subtitle = stringResource(R.string.settings_high_contrast_sub),
                            checked = settings.highContrastPanels,
                            onCheckedChange = viewModel::setHighContrastPanels,
                            testTag = "switch_high_contrast"
                        )

                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_particles),
                            subtitle = stringResource(R.string.settings_particles_sub),
                            checked = settings.astralParticlesEnabled,
                            onCheckedChange = viewModel::setAstralParticlesEnabled,
                            testTag = "switch_particles"
                        )
                    }
                }

                // Right Pane: Audio & Haptics
                OrnatePanel(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = ImperialGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.settings_section_audio),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AstralGoldLight
                                )
                            }

                            TextButton(
                                onClick = viewModel::testSound,
                                modifier = Modifier.testTag("test_sound_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.GraphicEq,
                                    contentDescription = null,
                                    tint = AstralTeal,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.settings_test_sound),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AstralTeal
                                )
                            }
                        }

                        VolumeSliderBlock(
                            label = stringResource(R.string.settings_music_volume),
                            value = settings.musicVolume,
                            onValueChange = viewModel::updateMusicVolume,
                            sliderTag = "music_volume_slider"
                        )

                        VolumeSliderBlock(
                            label = stringResource(R.string.settings_sfx_volume),
                            value = settings.sfxVolume,
                            onValueChange = viewModel::updateSfxVolume,
                            sliderTag = "sfx_volume_slider"
                        )

                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_haptics),
                            subtitle = stringResource(R.string.settings_haptics_sub),
                            checked = settings.hapticsEnabled,
                            onCheckedChange = viewModel::setHapticsEnabled,
                            testTag = "switch_haptics"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VolumeSliderBlock(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    sliderTag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = ParchmentIvory
            )
            Text(
                text = "${(value * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = AstralGoldLight
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = AstralGoldLight,
                activeTrackColor = ImperialGold,
                inactiveTrackColor = BrassHairline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(sliderTag)
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(RunicSlate.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = ParchmentIvory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = AgedSilver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianVoid,
                checkedTrackColor = ImperialGold,
                uncheckedThumbColor = AgedSilver,
                uncheckedTrackColor = MidnightSlate,
                uncheckedBorderColor = BrassHairline
            ),
            modifier = Modifier
                .scale(0.82f)
                .testTag(testTag)
        )
    }
}
