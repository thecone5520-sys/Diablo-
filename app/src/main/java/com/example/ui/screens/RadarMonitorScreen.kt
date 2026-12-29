package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.GameSpaceUiState
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.MechaCard
import com.example.ui.components.MetricPill
import com.example.ui.components.PingLineGraph
import com.example.ui.components.RadarCleanSweep
import com.example.ui.theme.CryoCyan
import com.example.ui.theme.DiabloCrimson
import com.example.ui.theme.HudSilver
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.ThermalAmber

@Composable
fun RadarMonitorScreen(
    state: GameSpaceUiState,
    onTriggerClean: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snap = state.telemetry
    val avgPing = state.pingHistory.average().toInt()
    val peakPing = state.pingHistory.maxOrNull() ?: snap.latestPingMs

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "RADAR & NET",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                Text(
                    text = "Memory Telemetry • Live Ping Monitor",
                    style = MaterialTheme.typography.bodySmall,
                    color = CryoCyan
                )
            }
        }

        // One-Tap Boost Clean Radar Sweep
        item {
            MechaCard(
                glowColor = if (state.isCleaningRadar) CryoCyan else SafeGreen,
                borderWidth = 1.5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val centerLabel = when {
                        state.isCleaningRadar -> "SCAN"
                        state.lastCleanResult != null -> "+${state.lastCleanResult.freedMb}M"
                        else -> "${snap.ramUsagePercent}%"
                    }
                    val centerSub = when {
                        state.isCleaningRadar -> "OPTIMIZING"
                        state.lastCleanResult != null -> "READY"
                        else -> "RAM USED"
                    }

                    RadarCleanSweep(
                        isScanning = state.isCleaningRadar,
                        isActive = state.isAppInForeground,
                        accentColor = if (state.isCleaningRadar) CryoCyan else SafeGreen,
                        centerLabel = centerLabel,
                        centerSubLabel = centerSub,
                        modifier = Modifier.size(190.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "${snap.availableRamMb} MB free of ${snap.totalRamMb} MB",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HudSilver
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = onTriggerClean,
                        enabled = !state.isCleaningRadar,
                        shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CryoCyan,
                            contentColor = ObsidianVoid
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("radar_boost_clean_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CleaningServices,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (state.isCleaningRadar) "SCANNING..." else "BOOST CLEAN",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Live Ping Graph & Network Monitor
        item {
            HudSectionHeader(
                title = "PING MONITOR",
                tag = snap.networkLabel.uppercase(),
                accentColor = SafeGreen
            )
            Spacer(modifier = Modifier.height(10.dp))

            MechaCard(
                glowColor = if (snap.latestPingMs <= 45) SafeGreen else ThermalAmber,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricPill(
                        label = "LIVE",
                        value = if (snap.isOnline) "${snap.latestPingMs}ms" else "--",
                        accentColor = if (snap.latestPingMs <= 45) SafeGreen else ThermalAmber,
                        modifier = Modifier.weight(1f)
                    )
                    MetricPill(
                        label = "AVG",
                        value = "${avgPing}ms",
                        accentColor = CryoCyan,
                        modifier = Modifier.weight(1f)
                    )
                    MetricPill(
                        label = "PEAK",
                        value = "${peakPing}ms",
                        accentColor = if (peakPing > 80) DiabloCrimson else ThermalAmber,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                PingLineGraph(
                    samples = state.pingHistory,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .testTag("live_ping_graph")
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NetworkCheck,
                        contentDescription = null,
                        tint = SafeGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Simulated latency curve tied to real Android network state",
                        style = MaterialTheme.typography.bodySmall,
                        color = HudSilver
                    )
                }
            }
        }

        // Battery & Thermal Status + Anti-Ban Verification
        item {
            MechaCard(
                glowColor = if (snap.batteryTempC >= 40f) DiabloCrimson else ThermalAmber,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(
                            imageVector = Icons.Default.Thermostat,
                            contentDescription = "Battery temperature",
                            tint = if (snap.batteryTempC >= 40f) DiabloCrimson else ThermalAmber,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text("THERMAL STATUS", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            Text(
                                text = "Battery ${snap.batteryPercent}% ${if (snap.isCharging) "(Charging)" else "(On Battery)"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = HudSilver
                            )
                        }
                    }
                    Text(
                        text = "${"%.1f".format(snap.batteryTempC)}°C",
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (snap.batteryTempC >= 40f) DiabloCrimson else SafeGreen
                    )
                }
            }
        }

        item {
            MechaCard(
                glowColor = SafeGreen,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = SafeGreen)
                    Text("ANTI-BAN ARCHITECTURE", style = MaterialTheme.typography.titleLarge, color = SafeGreen)
                }
                Spacer(modifier = Modifier.height(8.dp))
                listOf(
                    "Zero game OBB / data / config modification",
                    "Zero memory injection, DLL/SO hooks, or root",
                    "Official Android AudioRecord / AudioTrack / ActivityManager",
                    "Background animations auto-pause during active gaming"
                ).forEach { rule ->
                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SafeGreen, modifier = Modifier.size(16.dp))
                        Text(rule, style = MaterialTheme.typography.bodyMedium, color = HudSilver)
                    }
                }
            }
        }
    }
}
