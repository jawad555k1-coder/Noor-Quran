package com.example.data.local

import android.content.Context
import com.example.data.model.PlaybackMode
import com.example.data.model.ReciterOption
import com.example.data.model.RepeatMode
import com.example.data.model.ThemePreference
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences("noor_quran_prefs", Context.MODE_PRIVATE)

    private val _preferences = MutableStateFlow(loadPreferences())
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    private fun loadPreferences(): UserPreferences {
        val themeName = prefs.getString(KEY_THEME, ThemePreference.SYSTEM.name)
        val reciterName = prefs.getString(KEY_RECITER, ReciterOption.ALAFASY.name)
        val modeName = prefs.getString(KEY_PLAYBACK_MODE, PlaybackMode.ARABIC_WITH_URDU.name)
        val repeatName = prefs.getString(KEY_REPEAT_MODE, RepeatMode.OFF.name)

        return UserPreferences(
            showUrdu = prefs.getBoolean(KEY_SHOW_URDU, true),
            showPashto = prefs.getBoolean(KEY_SHOW_PASHTO, true),
            showEnglish = prefs.getBoolean(KEY_SHOW_ENGLISH, true),
            textScale = prefs.getFloat(KEY_TEXT_SCALE, 1.0f).coerceIn(0.85f, 1.45f),
            themePreference = ThemePreference.entries.find { it.name == themeName } ?: ThemePreference.SYSTEM,
            reciter = ReciterOption.entries.find { it.name == reciterName } ?: ReciterOption.ALAFASY,
            playbackMode = PlaybackMode.entries.find { it.name == modeName } ?: PlaybackMode.ARABIC_WITH_URDU,
            playbackSpeed = prefs.getFloat(KEY_SPEED, 1.0f).coerceIn(0.75f, 1.5f),
            autoAdvance = prefs.getBoolean(KEY_AUTO_ADVANCE, true),
            repeatMode = RepeatMode.entries.find { it.name == repeatName } ?: RepeatMode.OFF
        )
    }

    private fun update(transform: (UserPreferences) -> UserPreferences) {
        val next = transform(_preferences.value)
        _preferences.value = next
        prefs.edit()
            .putBoolean(KEY_SHOW_URDU, next.showUrdu)
            .putBoolean(KEY_SHOW_PASHTO, next.showPashto)
            .putBoolean(KEY_SHOW_ENGLISH, next.showEnglish)
            .putFloat(KEY_TEXT_SCALE, next.textScale)
            .putString(KEY_THEME, next.themePreference.name)
            .putString(KEY_RECITER, next.reciter.name)
            .putString(KEY_PLAYBACK_MODE, next.playbackMode.name)
            .putFloat(KEY_SPEED, next.playbackSpeed)
            .putBoolean(KEY_AUTO_ADVANCE, next.autoAdvance)
            .putString(KEY_REPEAT_MODE, next.repeatMode.name)
            .apply()
    }

    fun setShowUrdu(show: Boolean) = update { it.copy(showUrdu = show) }
    fun setShowPashto(show: Boolean) = update { it.copy(showPashto = show) }
    fun setShowEnglish(show: Boolean) = update { it.copy(showEnglish = show) }
    fun setTextScale(scale: Float) = update { it.copy(textScale = scale.coerceIn(0.85f, 1.45f)) }
    fun setThemePreference(theme: ThemePreference) = update { it.copy(themePreference = theme) }
    fun setReciter(reciter: ReciterOption) = update { it.copy(reciter = reciter) }
    fun setPlaybackMode(mode: PlaybackMode) = update { it.copy(playbackMode = mode) }
    fun setPlaybackSpeed(speed: Float) = update { it.copy(playbackSpeed = speed.coerceIn(0.75f, 1.5f)) }
    fun setAutoAdvance(auto: Boolean) = update { it.copy(autoAdvance = auto) }
    fun cycleRepeatMode() = update {
        val next = when (it.repeatMode) {
            RepeatMode.OFF -> RepeatMode.AYAH
            RepeatMode.AYAH -> RepeatMode.SURAH
            RepeatMode.SURAH -> RepeatMode.OFF
        }
        it.copy(repeatMode = next)
    }

    companion object {
        private const val KEY_SHOW_URDU = "show_urdu"
        private const val KEY_SHOW_PASHTO = "show_pashto"
        private const val KEY_SHOW_ENGLISH = "show_english"
        private const val KEY_TEXT_SCALE = "text_scale"
        private const val KEY_THEME = "theme_pref"
        private const val KEY_RECITER = "reciter_pref"
        private const val KEY_PLAYBACK_MODE = "playback_mode"
        private const val KEY_SPEED = "playback_speed"
        private const val KEY_AUTO_ADVANCE = "auto_advance"
        private const val KEY_REPEAT_MODE = "repeat_mode"
    }
}
