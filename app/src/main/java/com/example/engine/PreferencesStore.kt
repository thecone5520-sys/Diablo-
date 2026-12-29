package com.example.engine

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CrosshairStyle
import com.example.model.PerformanceMode
import com.example.model.VoicePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.diabloDataStore by preferencesDataStore(name = "diablo_space_prefs")

data class SavedSettings(
    val sfxEnabled: Boolean = true,
    val edgeGuard: Boolean = false,
    val heatAlert: Boolean = true,
    val modeName: String = PerformanceMode.RISE.name,
    val voicePresetId: String = VoicePreset.ROBOT.id,
    val crosshairStyle: String = CrosshairStyle.DYNAMIC.name,
    val crosshairColorIndex: Int = 0,
    val crosshairSize: Float = 36f
)

class PreferencesStore(private val context: Context) {
    private object Keys {
        val SFX = booleanPreferencesKey("sfx_enabled")
        val EDGE_GUARD = booleanPreferencesKey("edge_guard")
        val HEAT_ALERT = booleanPreferencesKey("heat_alert")
        val MODE = stringPreferencesKey("perf_mode")
        val VOICE_PRESET = stringPreferencesKey("voice_preset")
        val CH_STYLE = stringPreferencesKey("crosshair_style")
        val CH_COLOR = intPreferencesKey("crosshair_color")
        val CH_SIZE = floatPreferencesKey("crosshair_size")
    }

    val settings: Flow<SavedSettings> = context.diabloDataStore.data.map { p ->
        SavedSettings(
            sfxEnabled = p[Keys.SFX] ?: true,
            edgeGuard = p[Keys.EDGE_GUARD] ?: false,
            heatAlert = p[Keys.HEAT_ALERT] ?: true,
            modeName = p[Keys.MODE] ?: PerformanceMode.RISE.name,
            voicePresetId = p[Keys.VOICE_PRESET] ?: VoicePreset.ROBOT.id,
            crosshairStyle = p[Keys.CH_STYLE] ?: CrosshairStyle.DYNAMIC.name,
            crosshairColorIndex = p[Keys.CH_COLOR] ?: 0,
            crosshairSize = p[Keys.CH_SIZE] ?: 36f
        )
    }

    suspend fun setSfx(enabled: Boolean) {
        context.diabloDataStore.edit { it[Keys.SFX] = enabled }
    }

    suspend fun setEdgeGuard(enabled: Boolean) {
        context.diabloDataStore.edit { it[Keys.EDGE_GUARD] = enabled }
    }

    suspend fun setHeatAlert(enabled: Boolean) {
        context.diabloDataStore.edit { it[Keys.HEAT_ALERT] = enabled }
    }

    suspend fun setMode(mode: PerformanceMode) {
        context.diabloDataStore.edit { it[Keys.MODE] = mode.name }
    }

    suspend fun setVoicePreset(preset: VoicePreset) {
        context.diabloDataStore.edit { it[Keys.VOICE_PRESET] = preset.id }
    }

    suspend fun setCrosshair(style: CrosshairStyle, colorIdx: Int, size: Float) {
        context.diabloDataStore.edit {
            it[Keys.CH_STYLE] = style.name
            it[Keys.CH_COLOR] = colorIdx
            it[Keys.CH_SIZE] = size
        }
    }
}
