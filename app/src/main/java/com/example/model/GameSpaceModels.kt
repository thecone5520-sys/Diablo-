package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CryoCyan
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.DiabloCrimson
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.ThermalAmber

enum class NavTab(val labelRes: Int) {
    SPACE(R.string.nav_space),
    VOICE(R.string.nav_voice),
    HUD(R.string.nav_tools),
    RADAR(R.string.nav_monitor)
}

enum class PerformanceMode(
    val title: String,
    val subtitle: String,
    val fanRpmLabel: String,
    val accentColor: Color
) {
    ECO("ECO SHIELD", "Balanced thermals & battery", "2,400 RPM", SafeGreen),
    RISE("RISE TURBO", "High refresh priority mode", "4,800 RPM", CryoCyan),
    DIABLO("DIABLO MODE", "Max turbine HUD & overdrive", "6,800 RPM", DiabloCrimson)
}

data class GameProfile(
    val id: String,
    val title: String,
    val shortCode: String,
    val genre: String,
    val packageNames: List<String>,
    @param:DrawableRes val bannerRes: Int,
    val recommendedFps: String,
    val accentColor: Color,
    val isInstalled: Boolean = false
) {
    companion object {
        val defaultLibrary: List<GameProfile> = listOf(
            GameProfile(
                id = "ff_max",
                title = "Free Fire MAX",
                shortCode = "FF MAX",
                genre = "Battle Royale",
                packageNames = listOf("com.dts.freefiremax", "com.dts.freefireth"),
                bannerRes = R.drawable.img_game_ff_1798561819608,
                recommendedFps = "90 FPS",
                accentColor = DiabloCrimson
            ),
            GameProfile(
                id = "bgmi",
                title = "BGMI",
                shortCode = "BGMI",
                genre = "Tactical Royale",
                packageNames = listOf("com.pubg.imobile", "com.tencent.ig"),
                bannerRes = R.drawable.img_game_bgmi_1798561818769,
                recommendedFps = "120 FPS",
                accentColor = CryoCyan
            ),
            GameProfile(
                id = "codm",
                title = "COD Mobile",
                shortCode = "CODM",
                genre = "Cyber FPS",
                packageNames = listOf("com.activision.callofduty.shooter"),
                bannerRes = R.drawable.img_game_cod_1798561817520,
                recommendedFps = "120 FPS",
                accentColor = ThermalAmber
            )
        )
    }
}

enum class VoicePreset(
    val id: String,
    val label: String,
    val tag: String,
    val pitch: Float,
    val speed: Float,
    val ringModHz: Float,
    val distortion: Float,
    val accentColor: Color
) {
    ORIGINAL("original", "Original", "CLEAN", 1.0f, 1.0f, 0f, 0f, SafeGreen),
    ROBOT("robot", "Robot", "MOD-70", 0.92f, 1.0f, 70f, 0.25f, CryoCyan),
    MECHA("mecha", "Mecha", "HEAVY", 0.78f, 0.94f, 42f, 0.45f, DiabloCrimson),
    GIRL("girl", "High Pitch", "BRIGHT", 1.42f, 1.04f, 0f, 0f, CyberViolet),
    MONSTER("monster", "Monster", "SUB-BASS", 0.62f, 0.88f, 24f, 0.55f, DiabloCrimson),
    KID("kid", "Kid", "MINI", 1.55f, 1.08f, 0f, 0f, ThermalAmber),
    FAST("fast", "Fast Pitch", "TURBO", 1.32f, 1.35f, 0f, 0.1f, CryoCyan)
}

enum class CrosshairStyle(val label: String) {
    DOT("Dot"),
    PLUS("Plus"),
    CIRCLE("Circle"),
    DYNAMIC("Dynamic")
}

data class CrosshairConfig(
    val enabled: Boolean = false,
    val systemOverlayActive: Boolean = false,
    val style: CrosshairStyle = CrosshairStyle.DYNAMIC,
    val colorIndex: Int = 0,
    val sizeDp: Float = 36f,
    val alpha: Float = 0.92f
) {
    val activeColor: Color
        get() = palette.getOrElse(colorIndex) { CryoCyan }

    companion object {
        val palette = listOf(CryoCyan, DiabloCrimson, SafeGreen, ThermalAmber, CyberViolet)
    }
}

data class DeviceTelemetry(
    val totalRamMb: Long = 8192L,
    val availableRamMb: Long = 4200L,
    val ramUsagePercent: Int = 48,
    val batteryPercent: Int = 84,
    val batteryTempC: Float = 33.4f,
    val isCharging: Boolean = false,
    val networkLabel: String = "Wi-Fi 5GHz",
    val isOnline: Boolean = true,
    val latestPingMs: Int = 24
)

data class CleanResult(
    val freedMb: Int,
    val newAvailableMb: Long,
    val timestampMs: Long
)

data class QuickToggles(
    val sfxEnabled: Boolean = true,
    val edgeTouchGuard: Boolean = false,
    val brightnessLock: Boolean = false,
    val dndEnabled: Boolean = false,
    val heatAlertEnabled: Boolean = true
)

data class GameSpaceUiState(
    val currentTab: NavTab = NavTab.SPACE,
    val performanceMode: PerformanceMode = PerformanceMode.RISE,
    val games: List<GameProfile> = GameProfile.defaultLibrary,
    val selectedGameIndex: Int = 0,
    val isBoosting: Boolean = false,
    val isCleaningRadar: Boolean = false,
    val lastCleanResult: CleanResult? = null,
    val sessionSeconds: Long = 0L,
    val isSessionRunning: Boolean = false,
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val pingHistory: List<Int> = List(24) { 26 },
    val selectedVoicePreset: VoicePreset = VoicePreset.ROBOT,
    val voicePitch: Float = VoicePreset.ROBOT.pitch,
    val voiceSpeed: Float = VoicePreset.ROBOT.speed,
    val isVoiceLive: Boolean = false,
    val isVoicePreviewing: Boolean = false,
    val equalizerBands: List<Float> = List(20) { 0.08f },
    val micPermissionGranted: Boolean = false,
    val notificationPermissionGranted: Boolean = false,
    val overlayPermissionGranted: Boolean = false,
    val crosshair: CrosshairConfig = CrosshairConfig(),
    val toggles: QuickToggles = QuickToggles(),
    val isSidebarOpen: Boolean = false,
    val isAppInForeground: Boolean = true,
    val statusBanner: String? = null
)
