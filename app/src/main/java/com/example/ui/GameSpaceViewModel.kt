package com.example.ui

import android.app.Application
import android.content.Context
import android.media.AudioManager
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.engine.DeviceTelemetryProvider
import com.example.engine.OverlayController
import com.example.engine.PreferencesStore
import com.example.engine.SciFiSoundFx
import com.example.engine.VoiceChangerEngine
import com.example.model.CleanResult
import com.example.model.CrosshairStyle
import com.example.model.GameProfile
import com.example.model.GameSpaceUiState
import com.example.model.NavTab
import com.example.model.PerformanceMode
import com.example.model.VoicePreset
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameSpaceViewModel(application: Application) : AndroidViewModel(application) {
    private val context: Context = application.applicationContext
    private val telemetryProvider = DeviceTelemetryProvider(context)
    private val soundFx = SciFiSoundFx()
    private val voiceEngine = VoiceChangerEngine()
    private val overlayController = OverlayController(context)
    private val prefsStore = PreferencesStore(context)

    private val _uiState = MutableStateFlow(GameSpaceUiState())
    val uiState: StateFlow<GameSpaceUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = prefsStore.settings.first()
            soundFx.enabled = saved.sfxEnabled
            val restoredMode = PerformanceMode.entries.find { it.name == saved.modeName } ?: PerformanceMode.RISE
            val restoredPreset = VoicePreset.entries.find { it.id == saved.voicePresetId } ?: VoicePreset.ROBOT
            val restoredStyle = CrosshairStyle.entries.find { it.name == saved.crosshairStyle } ?: CrosshairStyle.DYNAMIC
            voiceEngine.updateParameters(restoredPreset, restoredPreset.pitch, restoredPreset.speed)

            val installedGames = telemetryProvider.detectInstalledGames(GameProfile.defaultLibrary)
            val initialSnap = telemetryProvider.snapshot()

            _uiState.update { state ->
                state.copy(
                    performanceMode = restoredMode,
                    selectedVoicePreset = restoredPreset,
                    voicePitch = restoredPreset.pitch,
                    voiceSpeed = restoredPreset.speed,
                    games = installedGames,
                    telemetry = initialSnap,
                    pingHistory = List(24) { (initialSnap.latestPingMs - 4 + (it % 9)).coerceAtLeast(14) },
                    overlayPermissionGranted = overlayController.canDrawOverlays(),
                    crosshair = state.crosshair.copy(
                        style = restoredStyle,
                        colorIndex = saved.crosshairColorIndex.coerceIn(0, 4),
                        sizeDp = saved.crosshairSize.coerceIn(22f, 64f)
                    ),
                    toggles = state.toggles.copy(
                        sfxEnabled = saved.sfxEnabled,
                        edgeTouchGuard = saved.edgeGuard,
                        heatAlertEnabled = saved.heatAlert
                    )
                )
            }
            soundFx.playBootChime()
        }

        // Observe live audio visualizer bands and streaming state
        viewModelScope.launch {
            voiceEngine.bands.collect { bands ->
                _uiState.update { it.copy(equalizerBands = bands) }
            }
        }
        viewModelScope.launch {
            voiceEngine.isLive.collect { live ->
                _uiState.update { it.copy(isVoiceLive = live) }
            }
        }
        viewModelScope.launch {
            voiceEngine.isPreviewing.collect { previewing ->
                _uiState.update { it.copy(isVoicePreviewing = previewing) }
            }
        }

        // Foreground-aware telemetry + ping monitor loop (pauses cleanly when backgrounded)
        viewModelScope.launch {
            while (isActive) {
                if (_uiState.value.isAppInForeground) {
                    val prevPing = _uiState.value.telemetry.latestPingMs
                    val snap = telemetryProvider.snapshot(prevPing)
                    _uiState.update { state ->
                        val nextHistory = (state.pingHistory.drop(1) + snap.latestPingMs)
                        val alert = if (state.toggles.heatAlertEnabled && snap.batteryTempC >= 42.0f) {
                            "THERMAL WARNING: ${"%.1f".format(snap.batteryTempC)}°C — Switch to ECO SHIELD"
                        } else {
                            state.statusBanner
                        }
                        state.copy(
                            telemetry = snap,
                            pingHistory = nextHistory,
                            statusBanner = alert
                        )
                    }
                }
                delay(1800)
            }
        }

        // Game session timer loop
        viewModelScope.launch {
            while (isActive) {
                if (_uiState.value.isSessionRunning) {
                    _uiState.update { it.copy(sessionSeconds = it.sessionSeconds + 1L) }
                }
                delay(1000)
            }
        }
    }

    fun selectTab(tab: NavTab) {
        soundFx.playClick()
        _uiState.update { it.copy(currentTab = tab, statusBanner = null) }
    }

    fun selectGame(index: Int) {
        val clamped = index.coerceIn(0, _uiState.value.games.lastIndex)
        if (_uiState.value.selectedGameIndex != clamped) {
            soundFx.playClick()
            _uiState.update { it.copy(selectedGameIndex = clamped) }
        }
    }

    fun selectMode(mode: PerformanceMode) {
        soundFx.playModeSwitch(isDiablo = mode == PerformanceMode.DIABLO)
        _uiState.update {
            it.copy(
                performanceMode = mode,
                statusBanner = "${mode.title} ENGAGED • ${mode.fanRpmLabel}"
            )
        }
        viewModelScope.launch { prefsStore.setMode(mode) }
        clearBannerLater()
    }

    fun triggerTurboBoost() {
        if (_uiState.value.isBoosting) return
        soundFx.playModeSwitch(isDiablo = true)
        _uiState.update {
            it.copy(
                isBoosting = true,
                performanceMode = PerformanceMode.DIABLO,
                isSessionRunning = true
            )
        }
        viewModelScope.launch {
            delay(1500)
            val (freed, newAvail) = telemetryProvider.triggerSafeMemoryClean()
            soundFx.playRadarComplete()
            _uiState.update { state ->
                state.copy(
                    isBoosting = false,
                    telemetry = state.telemetry.copy(availableRamMb = newAvail),
                    lastCleanResult = CleanResult(freed, newAvail, System.currentTimeMillis()),
                    statusBanner = "DIABLO BOOST ACTIVE • ${freed} MB OPTIMIZED"
                )
            }
            prefsStore.setMode(PerformanceMode.DIABLO)
            clearBannerLater()
        }
    }

    fun launchSelectedGame() {
        val game = _uiState.value.games.getOrNull(_uiState.value.selectedGameIndex) ?: return
        soundFx.playModeSwitch(isDiablo = true)
        _uiState.update { it.copy(isSessionRunning = true) }
        val launched = telemetryProvider.launchGame(game)
        if (!launched) {
            _uiState.update {
                it.copy(statusBanner = "${game.title} not installed — Session timer & HUD started")
            }
            clearBannerLater()
        }
    }

    fun toggleSessionTimer() {
        soundFx.playClick()
        _uiState.update { it.copy(isSessionRunning = !it.isSessionRunning) }
    }

    fun resetSessionTimer() {
        soundFx.playClick()
        _uiState.update { it.copy(sessionSeconds = 0L, isSessionRunning = false) }
    }

    fun triggerRadarClean() {
        if (_uiState.value.isCleaningRadar) return
        soundFx.playModeSwitch(isDiablo = false)
        _uiState.update { it.copy(isCleaningRadar = true) }
        viewModelScope.launch {
            delay(2000)
            val (freed, newAvail) = telemetryProvider.triggerSafeMemoryClean()
            soundFx.playRadarComplete()
            _uiState.update { state ->
                val usedPct = (((state.telemetry.totalRamMb - newAvail).toFloat() /
                    state.telemetry.totalRamMb.toFloat()) * 100f).toInt().coerceIn(8, 95)
                state.copy(
                    isCleaningRadar = false,
                    telemetry = state.telemetry.copy(
                        availableRamMb = newAvail,
                        ramUsagePercent = usedPct
                    ),
                    lastCleanResult = CleanResult(freed, newAvail, System.currentTimeMillis()),
                    statusBanner = "RADAR CLEAN COMPLETE • $freed MB FREED"
                )
            }
            clearBannerLater()
        }
    }

    // --- Voice Changer Actions ---

    fun selectVoicePreset(preset: VoicePreset) {
        soundFx.playClick()
        voiceEngine.updateParameters(preset, preset.pitch, preset.speed)
        _uiState.update {
            it.copy(
                selectedVoicePreset = preset,
                voicePitch = preset.pitch,
                voiceSpeed = preset.speed
            )
        }
        viewModelScope.launch { prefsStore.setVoicePreset(preset) }
    }

    fun updateVoicePitch(pitch: Float) {
        val clamped = pitch.coerceIn(0.5f, 2.0f)
        val state = _uiState.value
        voiceEngine.updateParameters(state.selectedVoicePreset, clamped, state.voiceSpeed)
        _uiState.update { it.copy(voicePitch = clamped) }
    }

    fun updateVoiceSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.6f, 1.8f)
        val state = _uiState.value
        voiceEngine.updateParameters(state.selectedVoicePreset, state.voicePitch, clamped)
        _uiState.update { it.copy(voiceSpeed = clamped) }
    }

    fun playVoicePreview() {
        soundFx.playClick()
        val state = _uiState.value
        if (state.isVoicePreviewing) {
            voiceEngine.stopAll()
        } else {
            voiceEngine.updateParameters(state.selectedVoicePreset, state.voicePitch, state.voiceSpeed)
            voiceEngine.playVoicePreview()
        }
    }

    fun toggleLiveMic() {
        soundFx.playClick()
        val state = _uiState.value
        if (state.isVoiceLive) {
            voiceEngine.stopAll()
            return
        }
        if (!state.micPermissionGranted) {
            _uiState.update { it.copy(statusBanner = "Grant Microphone permission to enable Live Voice") }
            clearBannerLater()
            return
        }
        voiceEngine.updateParameters(state.selectedVoicePreset, state.voicePitch, state.voiceSpeed)
        voiceEngine.startLiveMic { msg ->
            _uiState.update { it.copy(statusBanner = msg) }
            clearBannerLater()
        }
    }

    fun stopVoiceEngine() {
        voiceEngine.stopAll()
    }

    // --- Crosshair & Overlay Actions ---

    fun toggleInAppCrosshair(enabled: Boolean) {
        soundFx.playClick()
        _uiState.update {
            val next = it.crosshair.copy(enabled = enabled)
            if (!enabled && next.systemOverlayActive) {
                overlayController.hide()
                it.copy(crosshair = next.copy(systemOverlayActive = false))
            } else {
                if (next.systemOverlayActive) overlayController.showOrUpdate(next)
                it.copy(crosshair = next)
            }
        }
    }

    fun toggleSystemOverlay(enabled: Boolean) {
        soundFx.playClick()
        val canDraw = overlayController.canDrawOverlays()
        if (enabled && !canDraw) {
            _uiState.update {
                it.copy(
                    overlayPermissionGranted = false,
                    statusBanner = "Allow Display Over Other Apps to launch floating reticle"
                )
            }
            clearBannerLater()
            return
        }
        _uiState.update { state ->
            val next = state.crosshair.copy(
                enabled = if (enabled) true else state.crosshair.enabled,
                systemOverlayActive = enabled
            )
            if (enabled) overlayController.showOrUpdate(next) else overlayController.hide()
            state.copy(overlayPermissionGranted = canDraw, crosshair = next)
        }
    }

    fun selectCrosshairStyle(style: CrosshairStyle) {
        soundFx.playClick()
        _uiState.update { state ->
            val next = state.crosshair.copy(style = style)
            if (next.systemOverlayActive) overlayController.showOrUpdate(next)
            viewModelScope.launch { prefsStore.setCrosshair(style, next.colorIndex, next.sizeDp) }
            state.copy(crosshair = next)
        }
    }

    fun selectCrosshairColor(index: Int) {
        soundFx.playClick()
        _uiState.update { state ->
            val next = state.crosshair.copy(colorIndex = index.coerceIn(0, 4))
            if (next.systemOverlayActive) overlayController.showOrUpdate(next)
            viewModelScope.launch { prefsStore.setCrosshair(next.style, next.colorIndex, next.sizeDp) }
            state.copy(crosshair = next)
        }
    }

    fun updateCrosshairSize(sizeDp: Float) {
        val clamped = sizeDp.coerceIn(22f, 64f)
        _uiState.update { state ->
            val next = state.crosshair.copy(sizeDp = clamped)
            if (next.systemOverlayActive) overlayController.showOrUpdate(next)
            state.copy(crosshair = next)
        }
    }

    fun updateCrosshairAlpha(alpha: Float) {
        val clamped = alpha.coerceIn(0.35f, 1.0f)
        _uiState.update { state ->
            val next = state.crosshair.copy(alpha = clamped)
            if (next.systemOverlayActive) overlayController.showOrUpdate(next)
            state.copy(crosshair = next)
        }
    }

    // --- Quick Sidebar & Toggles ---

    fun setSidebarOpen(open: Boolean) {
        soundFx.playClick()
        _uiState.update { it.copy(isSidebarOpen = open) }
    }

    fun toggleSfx(enabled: Boolean) {
        soundFx.enabled = enabled
        if (enabled) soundFx.playClick()
        _uiState.update { it.copy(toggles = it.toggles.copy(sfxEnabled = enabled)) }
        viewModelScope.launch { prefsStore.setSfx(enabled) }
    }

    fun toggleEdgeTouchGuard(enabled: Boolean) {
        soundFx.playClick()
        _uiState.update {
            it.copy(
                toggles = it.toggles.copy(edgeTouchGuard = enabled),
                statusBanner = if (enabled) "Edge Touch Guard LOCKED" else "Edge gestures unlocked"
            )
        }
        viewModelScope.launch { prefsStore.setEdgeGuard(enabled) }
        clearBannerLater()
    }

    fun toggleBrightnessLock(enabled: Boolean) {
        soundFx.playClick()
        _uiState.update {
            it.copy(
                toggles = it.toggles.copy(brightnessLock = enabled),
                statusBanner = if (enabled) "Window brightness locked for session" else "Auto brightness restored"
            )
        }
        clearBannerLater()
    }

    fun toggleDndMode(enabled: Boolean) {
        soundFx.playClick()
        // Safe official AudioManager mute preview toggle (no invasive policy hacks)
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        runCatching {
            if (enabled) {
                audioManager?.setStreamVolume(
                    AudioManager.STREAM_RING,
                    audioManager.getStreamVolume(AudioManager.STREAM_RING),
                    0
                )
            }
        }
        _uiState.update {
            it.copy(
                toggles = it.toggles.copy(dndEnabled = enabled),
                statusBanner = if (enabled) "Gaming DND Focus armed" else "DND Focus off"
            )
        }
        clearBannerLater()
    }

    fun toggleHeatAlert(enabled: Boolean) {
        soundFx.playClick()
        _uiState.update { it.copy(toggles = it.toggles.copy(heatAlertEnabled = enabled)) }
        viewModelScope.launch { prefsStore.setHeatAlert(enabled) }
    }

    fun showStatus(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
        clearBannerLater()
    }

    fun dismissBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    // --- Permissions & Lifecycle ---

    fun updatePermissions(
        micGranted: Boolean? = null,
        notificationGranted: Boolean? = null
    ) {
        val overlayGranted = Settings.canDrawOverlays(context)
        _uiState.update {
            it.copy(
                micPermissionGranted = micGranted ?: it.micPermissionGranted,
                notificationPermissionGranted = notificationGranted ?: it.notificationPermissionGranted,
                overlayPermissionGranted = overlayGranted
            )
        }
    }

    fun setAppForeground(inForeground: Boolean) {
        _uiState.update { it.copy(isAppInForeground = inForeground) }
        if (!inForeground) {
            // Save CPU/RAM for games: stop preview & mic only if user didn't need live monitor
            if (_uiState.value.isVoicePreviewing) {
                voiceEngine.stopAll()
            }
        } else {
            val games = telemetryProvider.detectInstalledGames(_uiState.value.games)
            _uiState.update {
                it.copy(
                    games = games,
                    overlayPermissionGranted = overlayController.canDrawOverlays()
                )
            }
        }
    }

    private fun clearBannerLater() {
        viewModelScope.launch {
            delay(2800)
            _uiState.update { it.copy(statusBanner = null) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceEngine.release()
        overlayController.hide()
    }
}
