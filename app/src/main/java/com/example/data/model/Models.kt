package com.example.data.model

enum class ThemePreference(val label: String) {
    SYSTEM("System"),
    LIGHT("Parchment"),
    DARK("Midnight")
}

enum class StoryLanguage(val code: String, val label: String, val isRtl: Boolean) {
    ENGLISH("en", "English", false),
    URDU("ur", "اردو", true),
    PASHTO("ps", "پښتو", true)
}

enum class ReciterOption(
    val id: String,
    val displayName: String,
    val styleLabel: String,
    val bitrate: Int
) {
    ALAFASY("ar.alafasy", "Mishary Rashid Alafasy", "Murattal", 128),
    HUSARY("ar.husary", "Mahmoud Khalil Al-Husary", "Classic", 128),
    SUDAIS("ar.abdurrahmaansudais", "Abdul Rahman Al-Sudais", "Haramain", 64);

    fun audioUrlForGlobalAyah(globalAyahNumber: Int): String {
        return "https://cdn.islamic.network/quran/audio/$bitrate/$id/$globalAyahNumber.mp3"
    }
}

enum class AudioTrackLanguage(val displayLabel: String, val shortCode: String) {
    ARABIC("Arabic Recitation", "AR"),
    URDU("Urdu • Shamshad Ali Khan", "UR"),
    PASHTO("Pashto • Speech Narration", "PS"),
    ENGLISH("English • Ibrahim Walk", "EN"),
    STORY("Story Narration", "TTS")
}

enum class PlaybackMode(
    val label: String,
    val shortLabel: String,
    val description: String,
    val tracks: List<AudioTrackLanguage>
) {
    ARABIC_WITH_URDU(
        label = "Arabic + Urdu",
        shortLabel = "AR + UR",
        description = "Mishary Alafasy followed by Urdu translation",
        tracks = listOf(AudioTrackLanguage.ARABIC, AudioTrackLanguage.URDU)
    ),
    ARABIC_WITH_PASHTO(
        label = "Arabic + Pashto",
        shortLabel = "AR + PS",
        description = "Arabic recitation followed by Pashto speech",
        tracks = listOf(AudioTrackLanguage.ARABIC, AudioTrackLanguage.PASHTO)
    ),
    ARABIC_WITH_ENGLISH(
        label = "Arabic + English",
        shortLabel = "AR + EN",
        description = "Arabic recitation followed by Ibrahim Walk",
        tracks = listOf(AudioTrackLanguage.ARABIC, AudioTrackLanguage.ENGLISH)
    ),
    ARABIC_ALL(
        label = "All Languages",
        shortLabel = "ALL",
        description = "Arabic, Urdu, Pashto & English per verse",
        tracks = listOf(
            AudioTrackLanguage.ARABIC,
            AudioTrackLanguage.URDU,
            AudioTrackLanguage.PASHTO,
            AudioTrackLanguage.ENGLISH
        )
    ),
    ARABIC_ONLY(
        label = "Arabic Only",
        shortLabel = "AR",
        description = "Continuous Arabic Tilawat",
        tracks = listOf(AudioTrackLanguage.ARABIC)
    ),
    URDU_ONLY(
        label = "Urdu Audio",
        shortLabel = "UR",
        description = "Spoken Urdu translation by Shamshad Ali Khan",
        tracks = listOf(AudioTrackLanguage.URDU)
    ),
    ENGLISH_ONLY(
        label = "English Audio",
        shortLabel = "EN",
        description = "Spoken English translation by Ibrahim Walk",
        tracks = listOf(AudioTrackLanguage.ENGLISH)
    ),
    PASHTO_ONLY(
        label = "Pashto Audio",
        shortLabel = "PS",
        description = "Pashto translation read aloud",
        tracks = listOf(AudioTrackLanguage.PASHTO)
    )
}

enum class RepeatMode(val label: String) {
    OFF("Off"),
    AYAH("Ayah"),
    SURAH("Surah")
}

data class UserPreferences(
    val showUrdu: Boolean = true,
    val showPashto: Boolean = true,
    val showEnglish: Boolean = true,
    val textScale: Float = 1.0f,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val reciter: ReciterOption = ReciterOption.ALAFASY,
    val playbackMode: PlaybackMode = PlaybackMode.ARABIC_WITH_URDU,
    val playbackSpeed: Float = 1.0f,
    val autoAdvance: Boolean = true,
    val repeatMode: RepeatMode = RepeatMode.OFF
)

data class AudioPlayerState(
    val isVisible: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isStoryNarration: Boolean = false,
    val storyTitle: String = "",
    val surahNumber: Int = 0,
    val surahEnglishName: String = "",
    val surahArabicName: String = "",
    val currentAyahNumber: Int = 0,
    val totalAyahs: Int = 0,
    val currentGlobalAyahNumber: Int = 0,
    val currentArabicText: String = "",
    val currentTranslationText: String = "",
    val activeTrackLanguage: AudioTrackLanguage = AudioTrackLanguage.ARABIC,
    val trackBadgeText: String = "",
    val progressMs: Long = 0L,
    val durationMs: Long = 0L,
    val errorMessage: String? = null,
    val statusNotice: String? = null,
    val pashtoVoiceAvailable: Boolean = true
)

sealed interface SurahDetailUiState {
    data object Loading : SurahDetailUiState
    data class Success(
        val isSyncing: Boolean = false,
        val offlineNotice: String? = null
    ) : SurahDetailUiState
    data class Error(val message: String) : SurahDetailUiState
}
