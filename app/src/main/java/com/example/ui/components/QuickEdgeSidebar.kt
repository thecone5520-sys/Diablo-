package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.model.GameSpaceUiState
import com.example.ui.theme.ArmorPlate
import com.example.ui.theme.CryoCyan
import com.example.ui.theme.DiabloCrimson
import com.example.ui.theme.HudSilver
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.ThermalAmber
import com.example.ui.theme.TitaniumHull

/**
 * RedMagic-style floating pull-out mini drawer triggered from the right edge handle.
 */
@Composable
fun QuickEdgeSidebarOverlay(
    state: GameSpaceUiState,
    onDismiss: () -> Unit,
    onToggleBrightnessLock: (Boolean) -> Unit,
    onToggleDnd: (Boolean) -> Unit,
    onToggleHeatAlert: (Boolean) -> Unit,
    onToggleEdgeGuard: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onScreenRecordShortcut: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = state.isSidebarOpen,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid.copy(alpha = 0.62f))
                .clickable(onClick = onDismiss)
        )
    }

    AnimatedVisibility(
        visible = state.isSidebarOpen,
        enter = slideInHorizontally(initialOffsetX = { it }),
        exit = slideOutHorizontally(targetOffsetX = { it }),
        modifier = modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
            Surface(
                modifier = Modifier
                    .width(292.dp)
                    .fillMaxHeight()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(vertical = 24.dp),
                shape = CutCornerShape(topStart = 20.dp, bottomStart = 20.dp),
                color = TitaniumHull.copy(alpha = 0.96f),
                border = BorderStroke(1.5.dp, state.performanceMode.accentColor.copy(alpha = 0.75f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "QUICK EDGE",
                                style = MaterialTheme.typography.titleLarge,
                                color = state.performanceMode.accentColor
                            )
                            Text(
                                text = "${state.telemetry.batteryPercent}% • ${"%.1f".format(state.telemetry.batteryTempC)}°C",
                                style = MaterialTheme.typography.bodySmall,
                                color = HudSilver
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_edge_sidebar_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close quick sidebar",
                                tint = Color.White
                            )
                        }
                    }

                    SidebarToggleRow(
                        icon = Icons.Default.BrightnessHigh,
                        title = "Brightness Lock",
                        subtitle = "Hold peak clarity in matches",
                        checked = state.toggles.brightnessLock,
                        accent = ThermalAmber,
                        onCheckedChange = onToggleBrightnessLock,
                        testTag = "sidebar_brightness_switch"
                    )

                    SidebarToggleRow(
                        icon = Icons.Default.DoNotDisturbOn,
                        title = "Gaming DND Focus",
                        subtitle = "Silence distractions",
                        checked = state.toggles.dndEnabled,
                        accent = DiabloCrimson,
                        onCheckedChange = onToggleDnd,
                        testTag = "sidebar_dnd_switch"
                    )

                    SidebarToggleRow(
                        icon = Icons.Default.PanTool,
                        title = "Edge Touch Guard",
                        subtitle = "Reduce accidental swipes",
                        checked = state.toggles.edgeTouchGuard,
                        accent = CryoCyan,
                        onCheckedChange = onToggleEdgeGuard,
                        testTag = "sidebar_edge_guard_switch"
                    )

                    SidebarToggleRow(
                        icon = Icons.Default.Thermostat,
                        title = "Battery Heat Alert",
                        subtitle = "Warn above 42°C thermal limit",
                        checked = state.toggles.heatAlertEnabled,
                        accent = if (state.telemetry.batteryTempC >= 40f) DiabloCrimson else SafeGreen,
                        onCheckedChange = onToggleHeatAlert,
                        testTag = "sidebar_heat_alert_switch"
                    )

                    SidebarToggleRow(
                        icon = if (state.toggles.sfxEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        title = "Sci-Fi Sound FX",
                        subtitle = "Mecha boot & UI chimes",
                        checked = state.toggles.sfxEnabled,
                        accent = CryoCyan,
                        onCheckedChange = onToggleSfx,
                        testTag = "sidebar_sfx_switch"
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Surface(
                        onClick = onScreenRecordShortcut,
                        shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
                        color = ArmorPlate,
                        border = BorderStroke(1.dp, DiabloCrimson.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("sidebar_screen_record_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = "Open screen recorder",
                                tint = DiabloCrimson,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "SCREEN RECORD SHORTCUT",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = "100% Anti-Ban • Official Android APIs Only",
                        style = MaterialTheme.typography.bodySmall,
                        color = SafeGreen
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Surface(
        shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
        color = ArmorPlate.copy(alpha = 0.8f),
        border = BorderStroke(1.dp, if (checked) accent.copy(alpha = 0.65f) else SteelBorder.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (checked) accent else HudSilver,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = HudSilver
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier
                    .testTag(testTag)
                    .semantics { contentDescription = title },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ObsidianVoid,
                    checkedTrackColor = accent
                )
            )
        }
    }
}
