package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.model.CrosshairConfig
import com.example.model.CrosshairStyle
import com.example.model.GameSpaceUiState
import com.example.ui.components.CrosshairReticle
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
fun HudToolsScreen(
    state: GameSpaceUiState,
    onToggleCrosshair: (Boolean) -> Unit,
    onToggleSystemOverlay: (Boolean) -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onSelectStyle: (CrosshairStyle) -> Unit,
    onSelectColor: (Int) -> Unit,
    onSizeChange: (Float) -> Unit,
    onAlphaChange: (Float) -> Unit,
    onToggleEdgeGuard: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val ch = state.crosshair

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "HUD & AIM",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                Text(
                    text = "Visual RGB Crosshair & Edge Touch Guard",
                    style = MaterialTheme.typography.bodySmall,
                    color = ch.activeColor
                )
            }
        }

        // Crosshair Live Preview Stage
        item {
            MechaCard(
                glowColor = ch.activeColor,
                borderWidth = 1.5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(164.dp)
                        .clip(CutCornerShape(10.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    ch.activeColor.copy(alpha = 0.14f),
                                    ObsidianVoid
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    CrosshairReticle(
                        config = ch,
                        modifier = Modifier.testTag("crosshair_preview_reticle")
                    )
                    Text(
                        text = if (ch.enabled) "${ch.style.label.uppercase()} ACTIVE" else "PREVIEW STAGE",
                        style = MaterialTheme.typography.labelSmall,
                        color = ch.activeColor,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .background(ObsidianVoid.copy(alpha = 0.8f), CutCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // In-app toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.CenterFocusStrong, contentDescription = null, tint = ch.activeColor)
                        Column {
                            Text("HUD Crosshair Reticle", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text("Show center aim reticle in app", style = MaterialTheme.typography.bodySmall, color = HudSilver)
                        }
                    }
                    Switch(
                        checked = ch.enabled,
                        onCheckedChange = onToggleCrosshair,
                        modifier = Modifier.testTag("crosshair_enable_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianVoid,
                            checkedTrackColor = ch.activeColor
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // System Overlay Window toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Layers, contentDescription = null, tint = CryoCyan)
                        Column {
                            Text("Floating System Overlay", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(
                                text = if (state.overlayPermissionGranted) "Ready • Non-touch overlay" else "Needs Display Over Apps",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (state.overlayPermissionGranted) SafeGreen else HudSilver
                            )
                        }
                    }
                    Switch(
                        checked = ch.systemOverlayActive,
                        onCheckedChange = { want ->
                            if (want && !state.overlayPermissionGranted) {
                                onRequestOverlayPermission()
                            } else {
                                onToggleSystemOverlay(want)
                            }
                        },
                        modifier = Modifier.testTag("system_overlay_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianVoid,
                            checkedTrackColor = CryoCyan
                        )
                    )
                }
            }
        }

        // Style & RGB Palette Controls
        item {
            HudSectionHeader(title = "STYLE & RGB", tag = ch.style.label.uppercase(), accentColor = ch.activeColor)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CrosshairStyle.entries.forEach { style ->
                    val selected = ch.style == style
                    Surface(
                        onClick = { onSelectStyle(style) },
                        shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                        color = if (selected) ch.activeColor.copy(alpha = 0.22f) else ArmorPlate,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) ch.activeColor else SteelBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("crosshair_style_${style.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = style.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) ch.activeColor else HudSilver
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            MechaCard(glowColor = SteelBorder, modifier = Modifier.fillMaxWidth()) {
                Text("NEON COLOR", style = MaterialTheme.typography.labelLarge, color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CrosshairConfig.palette.forEachIndexed { idx, color ->
                        val selected = ch.colorIndex == idx
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(color.copy(alpha = if (selected) 1f else 0.72f))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) Color.White else SteelBorder,
                                    shape = CircleShape
                                )
                                .clickable { onSelectColor(idx) }
                                .testTag("crosshair_color_$idx")
                                .semantics { contentDescription = "Crosshair color option ${idx + 1}" }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("RETICLE SIZE", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    Text("${ch.sizeDp.toInt()} dp", style = MaterialTheme.typography.titleMedium, color = ch.activeColor)
                }
                Slider(
                    value = ch.sizeDp,
                    onValueChange = onSizeChange,
                    valueRange = 22f..64f,
                    colors = SliderDefaults.colors(
                        thumbColor = ch.activeColor,
                        activeTrackColor = ch.activeColor,
                        inactiveTrackColor = ArmorPlate
                    ),
                    modifier = Modifier.testTag("crosshair_size_slider")
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("OPACITY", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    Text("${(ch.alpha * 100).toInt()}%", style = MaterialTheme.typography.titleMedium, color = CryoCyan)
                }
                Slider(
                    value = ch.alpha,
                    onValueChange = onAlphaChange,
                    valueRange = 0.35f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = CryoCyan,
                        activeTrackColor = CryoCyan,
                        inactiveTrackColor = ArmorPlate
                    ),
                    modifier = Modifier.testTag("crosshair_alpha_slider")
                )
            }
        }

        // Edge Touch Guard Card
        item {
            MechaCard(
                glowColor = if (state.toggles.edgeTouchGuard) DiabloCrimson else SteelBorder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PanTool,
                            contentDescription = "Edge touch guard",
                            tint = if (state.toggles.edgeTouchGuard) DiabloCrimson else HudSilver
                        )
                        Column {
                            Text("Edge Touch Guard", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(
                                text = "Locks accidental side-swipe gestures in matches",
                                style = MaterialTheme.typography.bodySmall,
                                color = HudSilver
                            )
                        }
                    }
                    Switch(
                        checked = state.toggles.edgeTouchGuard,
                        onCheckedChange = onToggleEdgeGuard,
                        modifier = Modifier.testTag("edge_guard_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = DiabloCrimson
                        )
                    )
                }
            }
        }
    }
}
