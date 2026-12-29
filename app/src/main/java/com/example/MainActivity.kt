package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.model.NavTab
import com.example.ui.GameSpaceViewModel
import com.example.ui.components.CrosshairReticle
import com.example.ui.components.HexHudGrid
import com.example.ui.components.QuickEdgeSidebarOverlay
import com.example.ui.screens.GameSpaceScreen
import com.example.ui.screens.HudToolsScreen
import com.example.ui.screens.RadarMonitorScreen
import com.example.ui.screens.VoiceChangerScreen
import com.example.ui.theme.CryoCyan
import com.example.ui.theme.DiabloCrimson
import com.example.ui.theme.DiabloSpaceTheme
import com.example.ui.theme.HudSilver
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TitaniumHull

class MainActivity : ComponentActivity() {
    private val viewModel: GameSpaceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        setContent {
            DiabloSpaceTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val context = LocalContext.current
                val lifecycleOwner = LocalLifecycleOwner.current

                // Runtime permission launchers (Android 7.0 – 16+)
                val micLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    viewModel.updatePermissions(micGranted = granted)
                    if (granted) {
                        viewModel.toggleLiveMic()
                    } else {
                        viewModel.showStatus("Microphone denied — Use TEST VOICE preview anytime")
                    }
                }

                val notifLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    viewModel.updatePermissions(notificationGranted = granted)
                }

                val overlaySettingsLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) {
                    viewModel.updatePermissions()
                    if (Settings.canDrawOverlays(context)) {
                        viewModel.toggleSystemOverlay(true)
                        viewModel.showStatus("Floating Crosshair Overlay ENABLED")
                    }
                }

                // Initial permission status sync & notification prompt on API 33+
                LaunchedEffect(Unit) {
                    val micOk = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    val notifOk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        ContextCompat.checkSelfPermission(
                            context, Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED
                    } else true
                    viewModel.updatePermissions(micGranted = micOk, notificationGranted = notifOk)
                    if (!notifOk && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                // Pause heavy animations and telemetry when backgrounded
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_RESUME -> viewModel.setAppForeground(true)
                            Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> viewModel.setAppForeground(false)
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                // Apply safe window brightness lock toggle
                LaunchedEffect(state.toggles.brightnessLock) {
                    val params = window.attributes
                    params.screenBrightness = if (state.toggles.brightnessLock) 0.92f else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                    window.attributes = params
                }

                // Back navigation for Quick Edge Sidebar and secondary tabs
                BackHandler(enabled = state.isSidebarOpen) {
                    viewModel.setSidebarOpen(false)
                }
                BackHandler(enabled = !state.isSidebarOpen && state.currentTab != NavTab.SPACE) {
                    viewModel.selectTab(NavTab.SPACE)
                }

                val requestOverlay: () -> Unit = {
                    runCatching {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        overlaySettingsLauncher.launch(intent)
                    }.onFailure {
                        viewModel.showStatus("Enable Display Over Other Apps in system settings")
                    }
                }

                val openScreenRecordShortcut = {
                    viewModel.setSidebarOpen(false)
                    runCatching {
                        startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
                    }.onFailure {
                        viewModel.showStatus("Use your device Quick Settings tile to record screen")
                    }
                    viewModel.showStatus("Swipe down Quick Settings for built-in Screen Record")
                }

                DiabloSpaceRoot(
                    state = state,
                    viewModel = viewModel,
                    onRequestMic = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                    onRequestOverlay = requestOverlay,
                    onScreenRecordShortcut = openScreenRecordShortcut
                )
            }
        }
    }
}

@Composable
private fun DiabloSpaceRoot(
    state: com.example.model.GameSpaceUiState,
    viewModel: GameSpaceViewModel,
    onRequestMic: () -> Unit,
    onRequestOverlay: () -> Unit,
    onScreenRecordShortcut: () -> Unit
) {
    val bgPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_mecha_hud_bg_1798561818148)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        // Atmospheric Mecha HUD background image
        AsyncImage(
            model = R.drawable.img_mecha_hud_bg_1798561818148,
            contentDescription = null,
            placeholder = bgPainter,
            error = bgPainter,
            contentScale = ContentScale.Crop,
            alpha = 0.55f,
            modifier = Modifier.fillMaxSize()
        )
        HexHudGrid(lineColor = state.performanceMode.accentColor.copy(alpha = 0.055f))

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = TitaniumHull.copy(alpha = 0.94f),
                            contentColor = Color.White,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            NavTab.entries.forEach { tab ->
                                val selected = state.currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes).uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ObsidianVoid,
                                        selectedTextColor = state.performanceMode.accentColor,
                                        indicatorColor = state.performanceMode.accentColor,
                                        unselectedIconColor = HudSilver,
                                        unselectedTextColor = HudSilver
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = TitaniumHull.copy(alpha = 0.92f),
                            contentColor = Color.White,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            NavTab.entries.forEach { tab ->
                                val selected = state.currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes).uppercase(),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ObsidianVoid,
                                        selectedTextColor = state.performanceMode.accentColor,
                                        indicatorColor = state.performanceMode.accentColor,
                                        unselectedIconColor = HudSilver,
                                        unselectedTextColor = HudSilver
                                    ),
                                    modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp)

                        when (state.currentTab) {
                            NavTab.SPACE -> GameSpaceScreen(
                                state = state,
                                onSelectMode = viewModel::selectMode,
                                onTriggerBoost = viewModel::triggerTurboBoost,
                                onSelectGame = viewModel::selectGame,
                                onLaunchGame = viewModel::launchSelectedGame,
                                onToggleSession = viewModel::toggleSessionTimer,
                                onResetSession = viewModel::resetSessionTimer,
                                onOpenSidebar = { viewModel.setSidebarOpen(true) },
                                modifier = contentModifier
                            )
                            NavTab.VOICE -> VoiceChangerScreen(
                                state = state,
                                onSelectPreset = viewModel::selectVoicePreset,
                                onPitchChange = viewModel::updateVoicePitch,
                                onSpeedChange = viewModel::updateVoiceSpeed,
                                onPreviewClick = viewModel::playVoicePreview,
                                onLiveMicClick = viewModel::toggleLiveMic,
                                onRequestMicPermission = onRequestMic,
                                modifier = contentModifier
                            )
                            NavTab.HUD -> HudToolsScreen(
                                state = state,
                                onToggleCrosshair = viewModel::toggleInAppCrosshair,
                                onToggleSystemOverlay = viewModel::toggleSystemOverlay,
                                onRequestOverlayPermission = onRequestOverlay,
                                onSelectStyle = viewModel::selectCrosshairStyle,
                                onSelectColor = viewModel::selectCrosshairColor,
                                onSizeChange = viewModel::updateCrosshairSize,
                                onAlphaChange = viewModel::updateCrosshairAlpha,
                                onToggleEdgeGuard = viewModel::toggleEdgeTouchGuard,
                                modifier = contentModifier
                            )
                            NavTab.RADAR -> RadarMonitorScreen(
                                state = state,
                                onTriggerClean = viewModel::triggerRadarClean,
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }

        // Right-edge pull-out handle for RedMagic-style Quick Edge Sidebar
        if (!state.isSidebarOpen) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .minimumInteractiveComponentSize()
                    .width(12.dp)
                    .height(84.dp)
                    .background(
                        state.performanceMode.accentColor.copy(alpha = 0.72f),
                        CutCornerShape(topStart = 8.dp, bottomStart = 8.dp)
                    )
                    .clickable { viewModel.setSidebarOpen(true) }
                    .testTag("edge_sidebar_handle")
            )
        }

        // In-app RGB Crosshair center reticle overlay (purely visual)
        if (state.crosshair.enabled) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CrosshairReticle(config = state.crosshair)
            }
        }

        // Animated floating status HUD banner
        AnimatedVisibility(
            visible = state.statusBanner != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 10.dp, start = 16.dp, end = 16.dp)
        ) {
            Surface(
                onClick = viewModel::dismissBanner,
                shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
                color = ObsidianVoid.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, state.performanceMode.accentColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(state.performanceMode.accentColor)
                    )
                    Text(
                        text = state.statusBanner.orEmpty(),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Edge Touch Guard active corner indicator
        if (state.toggles.edgeTouchGuard) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 62.dp, end = 16.dp)
            ) {
                Text(
                    text = "EDGE GUARD ON",
                    style = MaterialTheme.typography.labelSmall,
                    color = DiabloCrimson,
                    modifier = Modifier
                        .background(ObsidianVoid.copy(alpha = 0.85f), CutCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // RedMagic-style Quick Edge Sidebar drawer overlay
        QuickEdgeSidebarOverlay(
            state = state,
            onDismiss = { viewModel.setSidebarOpen(false) },
            onToggleBrightnessLock = viewModel::toggleBrightnessLock,
            onToggleDnd = viewModel::toggleDndMode,
            onToggleHeatAlert = viewModel::toggleHeatAlert,
            onToggleEdgeGuard = viewModel::toggleEdgeTouchGuard,
            onToggleSfx = viewModel::toggleSfx,
            onScreenRecordShortcut = onScreenRecordShortcut
        )
    }
}

private fun tabIcon(tab: NavTab, selected: Boolean) = when (tab) {
    NavTab.SPACE -> if (selected) Icons.Filled.SportsEsports else Icons.Outlined.SportsEsports
    NavTab.VOICE -> if (selected) Icons.Filled.GraphicEq else Icons.Outlined.GraphicEq
    NavTab.HUD -> if (selected) Icons.Filled.CenterFocusStrong else Icons.Outlined.CenterFocusStrong
    NavTab.RADAR -> if (selected) Icons.Filled.Radar else Icons.Outlined.Radar
}
