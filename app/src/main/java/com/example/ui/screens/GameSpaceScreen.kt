package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import coil.compose.AsyncImage
import com.example.model.GameProfile
import com.example.model.GameSpaceUiState
import com.example.model.PerformanceMode
import com.example.ui.components.CoolingTurbineFan
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.MechaCard
import com.example.ui.components.MetricPill
import com.example.ui.theme.ArmorPlate
import com.example.ui.theme.CryoCyan
import com.example.ui.theme.DiabloCrimson
import com.example.ui.theme.HudSilver
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.ThermalAmber
import kotlin.math.absoluteValue

@Composable
fun GameSpaceScreen(
    state: GameSpaceUiState,
    onSelectMode: (PerformanceMode) -> Unit,
    onTriggerBoost: () -> Unit,
    onSelectGame: (Int) -> Unit,
    onLaunchGame: () -> Unit,
    onToggleSession: () -> Unit,
    onResetSession: () -> Unit,
    onOpenSidebar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeAccent by animateColorAsState(
        targetValue = state.performanceMode.accentColor,
        label = "mode_accent"
    )
    val pagerState = rememberPagerState(
        initialPage = state.selectedGameIndex,
        pageCount = { state.games.size }
    )

    LaunchedEffect(pagerState.currentPage) {
        onSelectGame(pagerState.currentPage)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Command Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(activeAccent)
                        )
                        Text(
                            text = "DIABLO SPACE",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "${state.performanceMode.title} • ${state.telemetry.networkLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = activeAccent
                    )
                }

                IconButton(
                    onClick = onOpenSidebar,
                    modifier = Modifier.testTag("open_edge_sidebar_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Open Quick Edge Sidebar",
                        tint = CryoCyan
                    )
                }
            }
        }

        // Turbo Core Ignition Hub
        item {
            MechaCard(
                glowColor = activeAccent,
                borderWidth = 1.5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CoolingTurbineFan(
                        accentColor = activeAccent,
                        isBoosting = state.isBoosting || state.performanceMode == PerformanceMode.DIABLO,
                        isActive = state.isAppInForeground,
                        rpmLabel = state.performanceMode.fanRpmLabel,
                        modifier = Modifier.size(126.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = state.performanceMode.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = activeAccent
                        )
                        Text(
                            text = state.performanceMode.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = HudSilver
                        )
                        Button(
                            onClick = onTriggerBoost,
                            enabled = !state.isBoosting,
                            shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.performanceMode == PerformanceMode.DIABLO) DiabloCrimson else activeAccent,
                                contentColor = if (state.performanceMode == PerformanceMode.DIABLO) Color.White else ObsidianVoid
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("turbo_boost_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.isBoosting) "IGNITING..." else "BOOST",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Mode Switch Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PerformanceMode.entries.forEach { mode ->
                        val selected = state.performanceMode == mode
                        Surface(
                            onClick = { onSelectMode(mode) },
                            shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                            color = if (selected) mode.accentColor.copy(alpha = 0.22f) else ArmorPlate,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) mode.accentColor else SteelBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("mode_${mode.name.lowercase()}_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = mode.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) mode.accentColor else HudSilver
                                )
                            }
                        }
                    }
                }
            }
        }

        // Telemetry Readout Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricPill(
                    label = "RAM",
                    value = "${state.telemetry.ramUsagePercent}%",
                    accentColor = if (state.telemetry.ramUsagePercent > 80) DiabloCrimson else CryoCyan,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "TEMP",
                    value = "${"%.1f".format(state.telemetry.batteryTempC)}°C",
                    accentColor = if (state.telemetry.batteryTempC >= 40f) DiabloCrimson else ThermalAmber,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "PING",
                    value = if (state.telemetry.isOnline) "${state.telemetry.latestPingMs}ms" else "--",
                    accentColor = if (state.telemetry.latestPingMs <= 45) SafeGreen else ThermalAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Holographic 3D-Tilt Game Carousel
        item {
            HudSectionHeader(
                title = "GAME DECK",
                tag = "${state.games.size} TITLES",
                accentColor = CryoCyan
            )
            Spacer(modifier = Modifier.height(10.dp))

            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 24.dp),
                pageSpacing = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("game_carousel")
            ) { page ->
                val game = state.games[page]
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                    .coerceIn(-1f, 1f)
                val absOffset = pageOffset.absoluteValue

                HolographicGameCard(
                    game = game,
                    isSelected = page == pagerState.currentPage,
                    onLaunch = onLaunchGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            rotationY = pageOffset * -14f
                            cameraDistance = 12f * density
                            val scale = lerp(1f, 0.90f, absOffset)
                            scaleX = scale
                            scaleY = scale
                            alpha = lerp(1f, 0.65f, absOffset)
                        }
                )
            }
        }

        // Session Timer & Anti-Ban Status
        item {
            MechaCard(
                glowColor = if (state.isSessionRunning) SafeGreen else SteelBorder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Session timer",
                            tint = if (state.isSessionRunning) SafeGreen else HudSilver,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "SESSION TIMER",
                                style = MaterialTheme.typography.labelSmall,
                                color = HudSilver
                            )
                            Text(
                                text = formatSessionTime(state.sessionSeconds),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleSession,
                            modifier = Modifier.testTag("session_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (state.isSessionRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (state.isSessionRunning) "Pause session timer" else "Start session timer",
                                tint = CryoCyan
                            )
                        }
                        IconButton(
                            onClick = onResetSession,
                            modifier = Modifier.testTag("session_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset session timer",
                                tint = HudSilver
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CutCornerShape(6.dp))
                        .background(SafeGreen.copy(alpha = 0.1f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Account safe shield",
                        tint = SafeGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "100% Account-Safe • No game-file modification or injection",
                        style = MaterialTheme.typography.bodySmall,
                        color = SafeGreen
                    )
                }
            }
        }
    }
}

@Composable
private fun HolographicGameCard(
    game: GameProfile,
    isSelected: Boolean,
    onLaunch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(game.bannerRes)
    } else {
        null
    }

    Surface(
        modifier = modifier
            .clickable(onClick = onLaunch)
            .testTag("game_card_${game.id}"),
        shape = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp),
        color = ObsidianVoid,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    game.accentColor.copy(alpha = if (isSelected) 0.95f else 0.4f),
                    CryoCyan.copy(alpha = if (isSelected) 0.65f else 0.2f)
                )
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
        ) {
            AsyncImage(
                model = game.bannerRes,
                contentDescription = "${game.title} banner",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Bottom HUD gradient scrim for crisp text legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.45f to ObsidianVoid.copy(alpha = 0.28f),
                            1f to ObsidianVoid.copy(alpha = 0.94f)
                        )
                    )
            )

            // Top badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = game.recommendedFps,
                    style = MaterialTheme.typography.labelSmall,
                    color = game.accentColor,
                    modifier = Modifier
                        .background(ObsidianVoid.copy(alpha = 0.82f), CutCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Text(
                    text = if (game.isInstalled) "READY" else "PROFILE",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (game.isInstalled) SafeGreen else HudSilver,
                    modifier = Modifier
                        .background(ObsidianVoid.copy(alpha = 0.82f), CutCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Bottom title & launch action
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.genre.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = game.accentColor
                    )
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }

                Button(
                    onClick = onLaunch,
                    shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = game.accentColor,
                        contentColor = ObsidianVoid
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("launch_${game.id}_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (game.isInstalled) "PLAY" else "ARM",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

private fun formatSessionTime(totalSec: Long): String {
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) {
        "%02d:%02d:%02d".format(h, m, s)
    } else {
        "%02d:%02d".format(m, s)
    }
}
