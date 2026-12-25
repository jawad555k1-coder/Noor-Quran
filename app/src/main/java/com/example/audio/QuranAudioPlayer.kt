package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.local.AyahEntity
import com.example.data.local.SurahEntity
import com.example.data.model.AudioPlayerState
import com.example.data.model.AudioTrackLanguage
import com.example.data.model.PlaybackMode
import com.example.data.model.ReciterOption
import com.example.data.model.RepeatMode
import com.example.data.model.StoryLanguage
import com.example.data.model.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

class QuranAudioPlayer(
    context: Context,
    private val preferencesProvider: () -> UserPreferences
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pashtoSupported = false
    private var progressJob: Job? = null
    private var pashtoFallbackJob: Job? = null

    private var activeSurah: SurahEntity? = null
    private var activeAyahs: List<AyahEntity> = emptyList()
    private var currentAyahIndex: Int = 0
    private var currentTrackQueue: List<AudioTrackLanguage> = emptyList()
    private var currentTrackIndex: Int = 0
    private var currentUtteranceId: String? = null
    private var isUsingTtsForCurrentTrack = false
    private var isPausedManually = false

    init {
        initTts()
    }

    private fun initTts() {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                val psLocale = Locale.forLanguageTag("ps")
                val psAvail = tts?.isLanguageAvailable(psLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
                pashtoSupported = psAvail >= TextToSpeech.LANG_AVAILABLE
                _state.value = _state.value.copy(pashtoVoiceAvailable = pashtoSupported)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        scope.launch {
                            if (utteranceId == currentUtteranceId) {
                                _state.value = _state.value.copy(
                                    isPlaying = true,
                                    isBuffering = false
                                )
                            }
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        scope.launch {
                            if (utteranceId == currentUtteranceId && !isPausedManually) {
                                if (_state.value.isStoryNarration) {
                                    _state.value = _state.value.copy(
                                        isPlaying = false,
                                        isBuffering = false,
                                        progressMs = _state.value.durationMs
                                    )
                                } else {
                                    onCurrentTrackCompleted()
                                }
                            }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        scope.launch {
                            if (utteranceId == currentUtteranceId && !isPausedManually) {
                                if (_state.value.isStoryNarration) {
                                    _state.value = _state.value.copy(
                                        isPlaying = false,
                                        isBuffering = false,
                                        errorMessage = "Speech engine could not read this language."
                                    )
                                } else {
                                    onCurrentTrackCompleted()
                                }
                            }
                        }
                    }
                })
                }
            }
        } catch (_: Throwable) {
            ttsReady = false
            pashtoSupported = false
        }
    }

    fun playSurahFromAyah(
        surah: SurahEntity,
        ayahs: List<AyahEntity>,
        startAyahNumber: Int
    ) {
        if (ayahs.isEmpty()) return
        stopInternal()
        activeSurah = surah
        activeAyahs = ayahs
        val idx = ayahs.indexOfFirst { it.numberInSurah == startAyahNumber }.takeIf { it >= 0 } ?: 0
        currentAyahIndex = idx
        startCurrentAyah()
    }

    fun playSingleAyah(
        surahNumber: Int,
        surahEnglishName: String,
        surahArabicName: String,
        ayah: AyahEntity,
        totalAyahs: Int = 1
    ) {
        val dummySurah = SurahEntity(
            number = surahNumber,
            arabicName = surahArabicName,
            englishName = surahEnglishName,
            englishTranslation = "",
            revelationType = "",
            numberOfAyahs = totalAyahs,
            globalAyahOffset = (ayah.globalNumber - ayah.numberInSurah).coerceAtLeast(0),
            isCached = true
        )
        playSurahFromAyah(dummySurah, listOf(ayah), ayah.numberInSurah)
    }

    fun playStoryNarration(title: String, bodyText: String, language: StoryLanguage) {
        stopInternal()
        isUsingTtsForCurrentTrack = true
        isPausedManually = false

        _state.value = AudioPlayerState(
            isVisible = true,
            isPlaying = false,
            isBuffering = true,
            isStoryNarration = true,
            storyTitle = title,
            surahEnglishName = "Anbiya k Waqia",
            surahArabicName = title,
            activeTrackLanguage = AudioTrackLanguage.STORY,
            trackBadgeText = "Narrating • ${language.label}",
            currentTranslationText = bodyText,
            pashtoVoiceAvailable = pashtoSupported
        )

        if (!ttsReady || tts == null) {
            _state.value = _state.value.copy(
                isBuffering = false,
                isPlaying = false,
                errorMessage = "Device speech engine is still initializing. Please try again."
            )
            return
        }

        val locale = when (language) {
            StoryLanguage.ENGLISH -> Locale.US
            StoryLanguage.URDU -> Locale.forLanguageTag("ur")
            StoryLanguage.PASHTO -> Locale.forLanguageTag("ps")
        }
        val avail = tts?.isLanguageAvailable(locale) ?: TextToSpeech.LANG_NOT_SUPPORTED
        if (avail < TextToSpeech.LANG_AVAILABLE) {
            val msg = "No ${language.label} voice is installed on this device. Switching to English voice if available."
            _state.value = _state.value.copy(statusNotice = msg)
            tts?.language = Locale.US
            if (language != StoryLanguage.ENGLISH) {
                _state.value = _state.value.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = "Install the ${language.label} voice in Android Settings → Text-to-Speech to listen."
                )
                return
            }
        } else {
            tts?.language = locale
        }

        tts?.setSpeechRate(preferencesProvider().playbackSpeed)
        val uttId = UUID.randomUUID().toString()
        currentUtteranceId = uttId
        val result = tts?.speak(bodyText, TextToSpeech.QUEUE_FLUSH, null, uttId)
        if (result == TextToSpeech.ERROR) {
            _state.value = _state.value.copy(
                isBuffering = false,
                isPlaying = false,
                errorMessage = "Unable to start speech narration."
            )
        }
    }

    fun togglePlayPause() {
        val current = _state.value
        if (!current.isVisible) return

        if (current.isStoryNarration) {
            if (current.isPlaying) {
                stop()
            }
            return
        }

        if (current.isPlaying || current.isBuffering) {
            isPausedManually = true
            if (isUsingTtsForCurrentTrack) {
                tts?.stop()
                pashtoFallbackJob?.cancel()
            } else {
                try {
                    if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
                } catch (_: IllegalStateException) {
                }
            }
            progressJob?.cancel()
            _state.value = current.copy(isPlaying = false, isBuffering = false)
        } else {
            isPausedManually = false
            if (isUsingTtsForCurrentTrack) {
                startCurrentTrack()
            } else if (mediaPlayer != null && current.progressMs > 0L && current.progressMs < current.durationMs) {
                try {
                    applyPlaybackSpeed(preferencesProvider().playbackSpeed)
                    mediaPlayer?.start()
                    _state.value = current.copy(isPlaying = true, errorMessage = null)
                    startProgressPolling()
                } catch (_: IllegalStateException) {
                    startCurrentTrack()
                }
            } else {
                startCurrentTrack()
            }
        }
    }

    fun seekTo(positionMs: Long) {
        if (isUsingTtsForCurrentTrack) return
        val mp = mediaPlayer ?: return
        try {
            val target = positionMs.coerceIn(0L, _state.value.durationMs.coerceAtLeast(1L))
            mp.seekTo(target.toInt())
            _state.value = _state.value.copy(progressMs = target)
        } catch (_: IllegalStateException) {
        }
    }

    fun nextAyah() {
        if (activeAyahs.isEmpty() || _state.value.isStoryNarration) return
        val next = currentAyahIndex + 1
        if (next < activeAyahs.size) {
            currentAyahIndex = next
            startCurrentAyah()
        } else if (preferencesProvider().repeatMode == RepeatMode.SURAH) {
            currentAyahIndex = 0
            startCurrentAyah()
        }
    }

    fun previousAyah() {
        if (activeAyahs.isEmpty() || _state.value.isStoryNarration) return
        val prev = (currentAyahIndex - 1).coerceAtLeast(0)
        currentAyahIndex = prev
        startCurrentAyah()
    }

    fun applyPlaybackModeChanged(newMode: PlaybackMode) {
        if (!_state.value.isVisible || _state.value.isStoryNarration || activeAyahs.isEmpty()) return
        currentTrackQueue = newMode.tracks
        currentTrackIndex = 0
        if (_state.value.isPlaying || _state.value.isBuffering) {
            startCurrentTrack()
        } else {
            updateTrackStatePreview()
        }
    }

    fun applyReciterChanged(newReciter: ReciterOption) {
        if (!_state.value.isVisible || _state.value.isStoryNarration || activeAyahs.isEmpty()) return
        val currentTrack = currentTrackQueue.getOrNull(currentTrackIndex)
        if (currentTrack == AudioTrackLanguage.ARABIC && (_state.value.isPlaying || _state.value.isBuffering)) {
            startCurrentTrack()
        } else {
            updateTrackStatePreview()
        }
    }

    fun applySpeedChanged(speed: Float) {
        applyPlaybackSpeed(speed)
        if (ttsReady) {
            tts?.setSpeechRate(speed)
        }
    }

    fun stop() {
        stopInternal()
        _state.value = AudioPlayerState(pashtoVoiceAvailable = pashtoSupported)
    }

    fun release() {
        stopInternal()
        tts?.shutdown()
        tts = null
        scope.cancel()
    }

    private fun startCurrentAyah() {
        val prefs = preferencesProvider()
        currentTrackQueue = prefs.playbackMode.tracks
        currentTrackIndex = 0
        isPausedManually = false
        startCurrentTrack()
    }

    private fun startCurrentTrack() {
        val surah = activeSurah ?: return
        val ayah = activeAyahs.getOrNull(currentAyahIndex) ?: return
        val track = currentTrackQueue.getOrNull(currentTrackIndex) ?: AudioTrackLanguage.ARABIC
        val prefs = preferencesProvider()

        releaseMediaPlayer()
        tts?.stop()
        pashtoFallbackJob?.cancel()
        progressJob?.cancel()

        val translationText = when (track) {
            AudioTrackLanguage.ARABIC -> ayah.englishText
            AudioTrackLanguage.URDU -> ayah.urduText
            AudioTrackLanguage.PASHTO -> ayah.pashtoText
            AudioTrackLanguage.ENGLISH -> ayah.englishText
            AudioTrackLanguage.STORY -> ayah.englishText
        }

        val badge = when (track) {
            AudioTrackLanguage.ARABIC -> "Arabic • ${prefs.reciter.displayName.substringAfterLast(' ')}"
            AudioTrackLanguage.URDU -> "Urdu • Shamshad Ali Khan"
            AudioTrackLanguage.PASHTO -> "Pashto • Speech"
            AudioTrackLanguage.ENGLISH -> "English • Ibrahim Walk"
            AudioTrackLanguage.STORY -> "Story Narration"
        }

        _state.value = AudioPlayerState(
            isVisible = true,
            isPlaying = false,
            isBuffering = true,
            isStoryNarration = false,
            surahNumber = surah.number,
            surahEnglishName = surah.englishName,
            surahArabicName = surah.arabicName,
            currentAyahNumber = ayah.numberInSurah,
            totalAyahs = activeAyahs.size,
            currentGlobalAyahNumber = ayah.globalNumber,
            currentArabicText = ayah.arabicText,
            currentTranslationText = translationText,
            activeTrackLanguage = track,
            trackBadgeText = badge,
            progressMs = 0L,
            durationMs = 0L,
            errorMessage = null,
            statusNotice = null,
            pashtoVoiceAvailable = pashtoSupported
        )

        if (track == AudioTrackLanguage.PASHTO) {
            isUsingTtsForCurrentTrack = true
            playPashtoTrackViaTts(ayah.pashtoText)
            return
        }

        isUsingTtsForCurrentTrack = false
        val url = when (track) {
            AudioTrackLanguage.ARABIC -> {
                if (prefs.reciter == ReciterOption.ALAFASY && ayah.arabicAudioUrl.isNotBlank()) {
                    ayah.arabicAudioUrl
                } else {
                    prefs.reciter.audioUrlForGlobalAyah(ayah.globalNumber)
                }
            }
            AudioTrackLanguage.URDU -> ayah.urduAudioUrl
            AudioTrackLanguage.ENGLISH -> ayah.englishAudioUrl
            else -> ayah.arabicAudioUrl
        }

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { player ->
                    if (isPausedManually) return@setOnPreparedListener
                    applyPlaybackSpeed(preferencesProvider().playbackSpeed)
                    player.start()
                    _state.value = _state.value.copy(
                        isPlaying = true,
                        isBuffering = false,
                        durationMs = player.duration.toLong().coerceAtLeast(1L),
                        errorMessage = null
                    )
                    startProgressPolling()
                }
                setOnCompletionListener {
                    if (!isPausedManually) {
                        onCurrentTrackCompleted()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    // If translation audio fails, gracefully show notice & keep playback moving
                    if (track != AudioTrackLanguage.ARABIC && currentTrackIndex < currentTrackQueue.lastIndex) {
                        _state.value = _state.value.copy(
                            statusNotice = "${track.shortCode} audio stream unavailable right now — continuing."
                        )
                        onCurrentTrackCompleted()
                    } else {
                        _state.value = _state.value.copy(
                            isPlaying = false,
                            isBuffering = false,
                            errorMessage = "Could not stream audio. Check your internet connection."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (t: Throwable) {
            _state.value = _state.value.copy(
                isPlaying = false,
                isBuffering = false,
                errorMessage = "Unable to play audio stream."
            )
        }
    }

    private fun playPashtoTrackViaTts(text: String) {
        if (text.isBlank()) {
            _state.value = _state.value.copy(
                statusNotice = "Pashto text not loaded yet for this verse."
            )
            onCurrentTrackCompleted()
            return
        }

        if (!ttsReady || tts == null || !pashtoSupported) {
            _state.value = _state.value.copy(
                isPlaying = true,
                isBuffering = false,
                statusNotice = "Pashto voice pack not installed on device — displaying Pashto text."
            )
            // Keep Pashto text highlighted briefly so the user can read along before advancing
            pashtoFallbackJob = scope.launch {
                val readDuration = (text.length * 45L).coerceIn(2800L, 6500L)
                val step = 100L
                var elapsed = 0L
                _state.value = _state.value.copy(durationMs = readDuration, progressMs = 0L)
                while (elapsed < readDuration && isActive && !isPausedManually) {
                    delay(step)
                    elapsed += step
                    _state.value = _state.value.copy(progressMs = elapsed.coerceAtMost(readDuration))
                }
                if (!isPausedManually) {
                    onCurrentTrackCompleted()
                }
            }
            return
        }

        val psLocale = Locale.forLanguageTag("ps")
        tts?.language = psLocale
        tts?.setSpeechRate(preferencesProvider().playbackSpeed)
        val uttId = UUID.randomUUID().toString()
        currentUtteranceId = uttId
        val result = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, uttId)
        if (result == TextToSpeech.ERROR) {
            onCurrentTrackCompleted()
        }
    }

    private fun onCurrentTrackCompleted() {
        val prefs = preferencesProvider()
        val nextTrackIdx = currentTrackIndex + 1
        if (nextTrackIdx < currentTrackQueue.size) {
            currentTrackIndex = nextTrackIdx
            startCurrentTrack()
            return
        }

        // Completed all tracks for current Ayah
        when {
            prefs.repeatMode == RepeatMode.AYAH -> {
                currentTrackIndex = 0
                startCurrentTrack()
            }
            !prefs.autoAdvance -> {
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isBuffering = false,
                    progressMs = _state.value.durationMs
                )
            }
            currentAyahIndex + 1 < activeAyahs.size -> {
                currentAyahIndex += 1
                startCurrentAyah()
            }
            prefs.repeatMode == RepeatMode.SURAH && activeAyahs.isNotEmpty() -> {
                currentAyahIndex = 0
                startCurrentAyah()
            }
            else -> {
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isBuffering = false,
                    progressMs = _state.value.durationMs
                )
            }
        }
    }

    private fun updateTrackStatePreview() {
        val ayah = activeAyahs.getOrNull(currentAyahIndex) ?: return
        val prefs = preferencesProvider()
        val track = currentTrackQueue.getOrNull(currentTrackIndex) ?: AudioTrackLanguage.ARABIC
        val badge = when (track) {
            AudioTrackLanguage.ARABIC -> "Arabic • ${prefs.reciter.displayName.substringAfterLast(' ')}"
            AudioTrackLanguage.URDU -> "Urdu • Shamshad Ali Khan"
            AudioTrackLanguage.PASHTO -> "Pashto • Speech"
            AudioTrackLanguage.ENGLISH -> "English • Ibrahim Walk"
            AudioTrackLanguage.STORY -> "Story Narration"
        }
        val translationText = when (track) {
            AudioTrackLanguage.URDU -> ayah.urduText
            AudioTrackLanguage.PASHTO -> ayah.pashtoText
            else -> ayah.englishText
        }
        _state.value = _state.value.copy(
            activeTrackLanguage = track,
            trackBadgeText = badge,
            currentTranslationText = translationText
        )
    }

    private fun applyPlaybackSpeed(speed: Float) {
        val mp = mediaPlayer ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val params = PlaybackParams().setSpeed(speed.coerceIn(0.75f, 1.5f))
                mp.playbackParams = params
            } catch (_: Throwable) {
            }
        }
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null) {
                    try {
                        if (mp.isPlaying) {
                            _state.value = _state.value.copy(
                                progressMs = mp.currentPosition.toLong(),
                                durationMs = mp.duration.toLong().coerceAtLeast(1L)
                            )
                        }
                    } catch (_: IllegalStateException) {
                    }
                }
                delay(250L)
            }
        }
    }

    private fun releaseMediaPlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: IllegalStateException) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Throwable) {
        }
        mediaPlayer = null
    }

    private fun stopInternal() {
        isPausedManually = true
        progressJob?.cancel()
        pashtoFallbackJob?.cancel()
        tts?.stop()
        releaseMediaPlayer()
    }
}
