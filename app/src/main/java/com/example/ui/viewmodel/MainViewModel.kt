package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.QuranAudioPlayer
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.ProphetStoryEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.SeedData
import com.example.data.local.SurahEntity
import com.example.data.model.AudioPlayerState
import com.example.data.model.PlaybackMode
import com.example.data.model.ReciterOption
import com.example.data.model.StoryLanguage
import com.example.data.model.SurahDetailUiState
import com.example.data.model.ThemePreference
import com.example.data.model.UserPreferences
import com.example.data.repository.QuranRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class SnackbarEvent(
    val message: String,
    val undoBookmark: BookmarkEntity? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: QuranRepository,
    private val preferencesManager: PreferencesManager,
    val audioPlayer: QuranAudioPlayer
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesManager.preferences
    val audioState: StateFlow<AudioPlayerState> = audioPlayer.state

    val allSurahs: StateFlow<List<SurahEntity>> = repository.allSurahs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SeedData.allSurahs)

    val allBookmarks: StateFlow<List<BookmarkEntity>> = repository.allBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedKeys: StateFlow<Set<Pair<Int, Int>>> = allBookmarks
        .map { list -> list.map { it.surahNumber to it.ayahNumber }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val allStories: StateFlow<List<ProphetStoryEntity>> = repository.allStories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedStories: StateFlow<List<ProphetStoryEntity>> = repository.bookmarkedStories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readingProgress: StateFlow<ReadingProgressEntity?> = repository.readingProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val dailyAyah: AyahEntity = run {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        SeedData.dailyAyat[dayOfYear % SeedData.dailyAyat.size]
    }

    private val _surahSearchQuery = MutableStateFlow("")
    val surahSearchQuery: StateFlow<String> = _surahSearchQuery.asStateFlow()

    private val _surahFilter = MutableStateFlow("All")
    val surahFilter: StateFlow<String> = _surahFilter.asStateFlow()

    private val _storySearchQuery = MutableStateFlow("")
    val storySearchQuery: StateFlow<String> = _storySearchQuery.asStateFlow()

    private val _storyFilter = MutableStateFlow("All")
    val storyFilter: StateFlow<String> = _storyFilter.asStateFlow()

    private val _activeSurahNumber = MutableStateFlow<Int?>(null)

    val activeSurah: StateFlow<SurahEntity?> = _activeSurahNumber
        .flatMapLatest { num ->
            if (num == null) flowOf(null) else repository.observeSurah(num)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeSurahAyahs: StateFlow<List<AyahEntity>> = _activeSurahNumber
        .flatMapLatest { num ->
            if (num == null) flowOf(emptyList()) else repository.observeAyahs(num)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _surahDetailState = MutableStateFlow<SurahDetailUiState>(SurahDetailUiState.Loading)
    val surahDetailState: StateFlow<SurahDetailUiState> = _surahDetailState.asStateFlow()

    private val _selectedStoryId = MutableStateFlow<String?>(null)
    val selectedStory: StateFlow<ProphetStoryEntity?> = _selectedStoryId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.observeStory(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _storyLanguage = MutableStateFlow(StoryLanguage.ENGLISH)
    val storyLanguage: StateFlow<StoryLanguage> = _storyLanguage.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<SnackbarEvent>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<SnackbarEvent> = _snackbarEvents.asSharedFlow()

    private val _showSettingsSheet = MutableStateFlow(false)
    val showSettingsSheet: StateFlow<Boolean> = _showSettingsSheet.asStateFlow()

    private val _showNowPlayingSheet = MutableStateFlow(false)
    val showNowPlayingSheet: StateFlow<Boolean> = _showNowPlayingSheet.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun setSurahSearchQuery(query: String) {
        _surahSearchQuery.value = query
    }

    fun setSurahFilter(filter: String) {
        _surahFilter.value = filter
    }

    fun setStorySearchQuery(query: String) {
        _storySearchQuery.value = query
    }

    fun setStoryFilter(filter: String) {
        _storyFilter.value = filter
    }

    fun setStoryLanguage(language: StoryLanguage) {
        _storyLanguage.value = language
    }

    fun openSettingsSheet(show: Boolean) {
        _showSettingsSheet.value = show
    }

    fun openNowPlayingSheet(show: Boolean) {
        _showNowPlayingSheet.value = show
    }

    fun openSurah(surahNumber: Int, forceRefresh: Boolean = false) {
        _activeSurahNumber.value = surahNumber
        viewModelScope.launch {
            val cached = repository.getCachedAyahs(surahNumber)
            _surahDetailState.value = if (cached.isNotEmpty()) {
                SurahDetailUiState.Success(isSyncing = true)
            } else {
                SurahDetailUiState.Loading
            }

            val result = repository.syncSurah(surahNumber, forceRefresh = forceRefresh)
            result.fold(
                onSuccess = { notice ->
                    _surahDetailState.value = SurahDetailUiState.Success(
                        isSyncing = false,
                        offlineNotice = notice
                    )
                },
                onFailure = { err ->
                    val stillCached = repository.getCachedAyahs(surahNumber)
                    if (stillCached.isNotEmpty()) {
                        _surahDetailState.value = SurahDetailUiState.Success(
                            isSyncing = false,
                            offlineNotice = "Offline mode: showing cached verses."
                        )
                    } else {
                        _surahDetailState.value = SurahDetailUiState.Error(
                            err.message ?: "Unable to fetch Surah. Check your connection and retry."
                        )
                    }
                }
            )
        }
    }

    fun openStory(storyId: String) {
        _selectedStoryId.value = storyId
        viewModelScope.launch {
            repository.markStoryRead(storyId)
        }
    }

    fun playSurahFromAyah(surah: SurahEntity, ayahs: List<AyahEntity>, startAyahNumber: Int) {
        viewModelScope.launch {
            repository.saveProgress(surah, startAyahNumber)
        }
        audioPlayer.playSurahFromAyah(surah, ayahs, startAyahNumber)
    }

    fun playSurahQuick(surahNumber: Int, startAyahNumber: Int = 1) {
        viewModelScope.launch {
            val surah = allSurahs.value.find { it.number == surahNumber }
                ?: SeedData.allSurahs.find { it.number == surahNumber }
                ?: return@launch
            var ayahs = repository.getCachedAyahs(surahNumber)
            if (ayahs.isEmpty()) {
                _snackbarEvents.tryEmit(SnackbarEvent("Loading ${surah.englishName} for audio recitation…"))
                repository.syncSurah(surahNumber)
                ayahs = repository.getCachedAyahs(surahNumber)
            }
            if (ayahs.isNotEmpty()) {
                repository.saveProgress(surah, startAyahNumber)
                audioPlayer.playSurahFromAyah(surah, ayahs, startAyahNumber)
                _showNowPlayingSheet.value = true
            } else {
                _snackbarEvents.tryEmit(SnackbarEvent("Connect to the internet to load ${surah.englishName}."))
            }
        }
    }

    fun playDailyAyah() {
        val surah = allSurahs.value.find { it.number == dailyAyah.surahNumber }
            ?: SeedData.allSurahs.find { it.number == dailyAyah.surahNumber }
        audioPlayer.playSingleAyah(
            surahNumber = dailyAyah.surahNumber,
            surahEnglishName = surah?.englishName ?: "Surah ${dailyAyah.surahNumber}",
            surahArabicName = surah?.arabicName ?: "",
            ayah = dailyAyah
        )
        _showNowPlayingSheet.value = true
    }

    fun playBookmark(bookmark: BookmarkEntity) {
        val ayah = AyahEntity(
            surahNumber = bookmark.surahNumber,
            numberInSurah = bookmark.ayahNumber,
            globalNumber = bookmark.globalNumber,
            arabicText = bookmark.arabicPreview,
            urduText = bookmark.urduPreview,
            pashtoText = bookmark.pashtoPreview,
            englishText = bookmark.englishPreview,
            arabicAudioUrl = SeedData.arabicAudioUrl(bookmark.globalNumber),
            urduAudioUrl = SeedData.urduAudioUrl(bookmark.globalNumber),
            englishAudioUrl = SeedData.englishAudioUrl(bookmark.globalNumber)
        )
        audioPlayer.playSingleAyah(
            surahNumber = bookmark.surahNumber,
            surahEnglishName = bookmark.surahEnglishName,
            surahArabicName = bookmark.surahArabicName,
            ayah = ayah
        )
        _showNowPlayingSheet.value = true
    }

    fun playStoryAloud(story: ProphetStoryEntity, language: StoryLanguage) {
        val title = when (language) {
            StoryLanguage.ENGLISH -> story.englishName
            StoryLanguage.URDU -> story.titleUr
            StoryLanguage.PASHTO -> story.titlePs
        }
        val body = when (language) {
            StoryLanguage.ENGLISH -> "${story.titleEn}. ${story.contentEn}"
            StoryLanguage.URDU -> "${story.titleUr}۔ ${story.contentUr}"
            StoryLanguage.PASHTO -> "${story.titlePs}. ${story.contentPs}"
        }
        audioPlayer.playStoryNarration(title, body, language)
    }

    fun toggleBookmark(ayah: AyahEntity, surah: SurahEntity) {
        viewModelScope.launch {
            val saved = repository.toggleBookmark(ayah, surah)
            repository.saveProgress(surah, ayah.numberInSurah)
            _snackbarEvents.tryEmit(
                SnackbarEvent(if (saved) "Saved to bookmarks" else "Removed from bookmarks")
            )
        }
    }

    fun deleteBookmark(bookmark: BookmarkEntity) {
        viewModelScope.launch {
            repository.deleteBookmark(bookmark.surahNumber, bookmark.ayahNumber)
            _snackbarEvents.tryEmit(
                SnackbarEvent(
                    message = "Removed ${bookmark.surahEnglishName} ${bookmark.ayahNumber}",
                    undoBookmark = bookmark
                )
            )
        }
    }

    fun undoDeleteBookmark(bookmark: BookmarkEntity) {
        viewModelScope.launch {
            repository.restoreBookmark(bookmark)
        }
    }

    fun toggleStoryBookmark(story: ProphetStoryEntity) {
        viewModelScope.launch {
            val saved = repository.toggleStoryBookmark(story)
            _snackbarEvents.tryEmit(
                SnackbarEvent(if (saved) "Story saved" else "Story removed from saved")
            )
        }
    }

    fun notifyCopied() {
        _snackbarEvents.tryEmit(SnackbarEvent("Verse copied to clipboard"))
    }

    fun saveReadingProgress(surah: SurahEntity, ayahNumber: Int) {
        viewModelScope.launch {
            repository.saveProgress(surah, ayahNumber)
        }
    }

    // Preferences delegators
    fun setShowUrdu(show: Boolean) = preferencesManager.setShowUrdu(show)
    fun setShowPashto(show: Boolean) = preferencesManager.setShowPashto(show)
    fun setShowEnglish(show: Boolean) = preferencesManager.setShowEnglish(show)
    fun setTextScale(scale: Float) = preferencesManager.setTextScale(scale)
    fun setThemePreference(theme: ThemePreference) = preferencesManager.setThemePreference(theme)
    fun setReciter(reciter: ReciterOption) {
        preferencesManager.setReciter(reciter)
        audioPlayer.applyReciterChanged(reciter)
    }

    fun setPlaybackMode(mode: PlaybackMode) {
        preferencesManager.setPlaybackMode(mode)
        audioPlayer.applyPlaybackModeChanged(mode)
    }

    fun setPlaybackSpeed(speed: Float) {
        preferencesManager.setPlaybackSpeed(speed)
        audioPlayer.applySpeedChanged(speed)
    }

    fun setAutoAdvance(auto: Boolean) = preferencesManager.setAutoAdvance(auto)
    fun cycleRepeatMode() = preferencesManager.cycleRepeatMode()

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }

    class Factory(
        private val repository: QuranRepository,
        private val preferencesManager: PreferencesManager,
        private val audioPlayer: QuranAudioPlayer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, preferencesManager, audioPlayer) as T
        }
    }
}
