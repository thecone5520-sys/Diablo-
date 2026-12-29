package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.GameSpaceUiState
import com.example.model.VoicePreset
import com.example.ui.components.AudioEqualizerVisualizer
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.MechaCard
import com.example.ui.theme.ArmorPlate
import com.example.ui.theme.CryoCyan
import com.example.ui.theme.DiabloCrimson
import com.example.ui.theme.HudSilver
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SteelBorder

@Composable
fun VoiceChangerScreen(
    state: GameSpaceUiState,
    onSelectPreset: (VoicePreset) -> Unit,
    onPitchChange: (Float) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPreviewClick: () -> Unit,
    onLiveMicClick: () -> Unit,
    onRequestMicPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = state.selectedVoicePreset.accentColor
    val audioActive = state.isVoiceLive || state.isVoicePreviewing

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Title
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "VOICE MOD",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Text(
                        text = "AudioRecord + AudioTrack • PlaybackParams DSP",
                        style = MaterialTheme.typography.bodySmall,
                        color = activeColor
                    )
                }
                Text(
                    text = when {
                        state.isVoiceLive -> "LIVE MIC"
                        state.isVoicePreviewing -> "PREVIEW"
                        else -> "STANDBY"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (audioActive) DiabloCrimson else SafeGreen,
                    modifier = Modifier
                        .background(
                            (if (audioActive) DiabloCrimson else SafeGreen).copy(alpha = 0.16f),
                            CutCornerShape(4.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Live Audio Equalizer Visualizer Deck
        item {
            MechaCard(
                glowColor = activeColor,
                borderWidth = 1.5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Audio equalizer",
                            tint = activeColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "${state.selectedVoicePreset.label.uppercase()} • ${state.selectedVoicePreset.tag}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "20-BAND EQ",
                        style = MaterialTheme.typography.labelSmall,
                        color = HudSilver
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .background(ObsidianVoid.copy(alpha = 0.85f), CutCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AudioEqualizerVisualizer(
                        bands = state.equalizerBands,
                        primaryColor = activeColor,
                        secondaryColor = CryoCyan,
                        isLive = audioActive,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("voice_equalizer_visualizer")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Glowing Preview & Live Mic Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onPreviewClick,
                        shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.isVoicePreviewing) DiabloCrimson else activeColor,
                            contentColor = if (state.isVoicePreviewing) Color.White else ObsidianVoid
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("voice_preview_button")
                    ) {
                        Icon(
                            imageVector = if (state.isVoicePreviewing) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.isVoicePreviewing) "STOP" else "TEST VOICE",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            if (state.micPermissionGranted) onLiveMicClick() else onRequestMicPermission()
                        },
                        shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
                        border = BorderStroke(
                            width = 1.5.dp,
                            color = if (state.isVoiceLive) DiabloCrimson else CryoCyan
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (state.isVoiceLive) DiabloCrimson.copy(alpha = 0.22f) else ArmorPlate,
                            contentColor = if (state.isVoiceLive) DiabloCrimson else CryoCyan
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("voice_live_mic_button")
                    ) {
                        Icon(
                            imageVector = if (state.isVoiceLive) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                state.isVoiceLive -> "MUTE MIC"
                                state.micPermissionGranted -> "LIVE MIC"
                                else -> "ALLOW MIC"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Preset Cards Grid (2 columns)
        item {
            HudSectionHeader(
                title = "PRESETS",
                tag = "${VoicePreset.entries.size} MODES",
                accentColor = activeColor
            )
            Spacer(modifier = Modifier.height(10.dp))

            val rows = VoicePreset.entries.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { preset ->
                            VoicePresetCard(
                                preset = preset,
                                selected = state.selectedVoicePreset == preset,
                                onClick = { onSelectPreset(preset) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Live Pitch & Speed Sliders
        item {
            MechaCard(
                glowColor = CryoCyan,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PITCH SHIFT",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                    Text(
                        text = "${"%.2f".format(state.voicePitch)}x",
                        style = MaterialTheme.typography.titleMedium,
                        color = activeColor
                    )
                }
                Slider(
                    value = state.voicePitch,
                    onValueChange = onPitchChange,
                    valueRange = 0.50f..2.00f,
                    colors = SliderDefaults.colors(
                        thumbColor = activeColor,
                        activeTrackColor = activeColor,
                        inactiveTrackColor = ArmorPlate
                    ),
                    modifier = Modifier.testTag("voice_pitch_slider")
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SPEED / TEMPO",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                    Text(
                        text = "${"%.2f".format(state.voiceSpeed)}x",
                        style = MaterialTheme.typography.titleMedium,
                        color = CryoCyan
                    )
                }
                Slider(
                    value = state.voiceSpeed,
                    onValueChange = onSpeedChange,
                    valueRange = 0.60f..1.80f,
                    colors = SliderDefaults.colors(
                        thumbColor = CryoCyan,
                        activeTrackColor = CryoCyan,
                        inactiveTrackColor = ArmorPlate
                    ),
                    modifier = Modifier.testTag("voice_speed_slider")
                )
            }
        }
    }
}

@Composable
private fun VoicePresetCard(
    preset: VoicePreset,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp),
        color = if (selected) preset.accentColor.copy(alpha = 0.18f) else ArmorPlate.copy(alpha = 0.85f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) preset.accentColor else SteelBorder
        ),
        modifier = modifier
            .height(68.dp)
            .testTag("voice_preset_${preset.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        preset.accentColor.copy(alpha = if (selected) 0.3f else 0.14f),
                        CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = presetIcon(preset),
                    contentDescription = preset.label,
                    tint = preset.accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = preset.label.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) Color.White else HudSilver
                )
                Text(
                    text = "${preset.tag} • ${"%.2f".format(preset.pitch)}x",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) preset.accentColor else HudSilver.copy(alpha = 0.7f)
                )
            }
        }
    }
}

private fun presetIcon(preset: VoicePreset): ImageVector = when (preset) {
    VoicePreset.ORIGINAL -> Icons.Default.RecordVoiceOver
    VoicePreset.ROBOT -> Icons.Default.SmartToy
    VoicePreset.MECHA -> Icons.Default.PrecisionManufacturing
    VoicePreset.GIRL -> Icons.Default.GraphicEq
    VoicePreset.MONSTER -> Icons.Default.Warning
    VoicePreset.KID -> Icons.Default.ChildCare
    VoicePreset.FAST -> Icons.Default.Speed
}
