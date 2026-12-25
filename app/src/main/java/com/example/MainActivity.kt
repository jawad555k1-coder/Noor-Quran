package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.audio.QuranAudioPlayer
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.remote.NetworkModule
import com.example.data.repository.QuranRepository
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.NowPlayingModalSheet
import com.example.ui.components.SettingsModalSheet
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuranListScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.screens.StoryReaderScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.theme.NoorQuranTheme
import com.example.ui.viewmodel.MainViewModel

private const val ROUTE_HOME = "home"
private const val ROUTE_QURAN = "quran"
private const val ROUTE_STORIES = "stories"
private const val ROUTE_BOOKMARKS = "bookmarks"
private const val ROUTE_SURAH = "surah/{surahNumber}?ayah={ayahNumber}"
private const val ROUTE_STORY = "story/{storyId}"

private data class BottomNavDest(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topDestinations = listOf(
    BottomNavDest(ROUTE_HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    BottomNavDest(
        ROUTE_QURAN,
        "Quran",
        Icons.AutoMirrored.Rounded.MenuBook,
        Icons.AutoMirrored.Outlined.MenuBook,
        "nav_quran"
    ),
    BottomNavDest(ROUTE_STORIES, "Anbiya", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "nav_stories"),
    BottomNavDest(ROUTE_BOOKMARKS, "Saved", Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder, "nav_bookmarks")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(applicationContext)
        val preferencesManager = PreferencesManager(applicationContext)
        val repository = QuranRepository(
            surahDao = db.surahDao(),
            ayahDao = db.ayahDao(),
            bookmarkDao = db.bookmarkDao(),
            prophetStoryDao = db.prophetStoryDao(),
            readingProgressDao = db.readingProgressDao(),
            alQuranCloudApi = NetworkModule.alQuranCloudApi,
            quranEncApi = NetworkModule.quranEncApi,
            fawazQuranApi = NetworkModule.fawazQuranApi
        )
        val audioPlayer = QuranAudioPlayer(
            context = applicationContext,
            preferencesProvider = { preferencesManager.preferences.value }
        )

        setContent {
            val viewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(repository, preferencesManager, audioPlayer)
            )
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()

            NoorQuranTheme(themePreference = preferences.themePreference) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NoorQuranApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun NoorQuranApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val allSurahs by viewModel.allSurahs.collectAsStateWithLifecycle()
    val allBookmarks by viewModel.allBookmarks.collectAsStateWithLifecycle()
    val bookmarkedKeys by viewModel.bookmarkedKeys.collectAsStateWithLifecycle()
    val allStories by viewModel.allStories.collectAsStateWithLifecycle()
    val bookmarkedStories by viewModel.bookmarkedStories.collectAsStateWithLifecycle()
    val readingProgress by viewModel.readingProgress.collectAsStateWithLifecycle()
    val surahSearch by viewModel.surahSearchQuery.collectAsStateWithLifecycle()
    val surahFilter by viewModel.surahFilter.collectAsStateWithLifecycle()
    val storySearch by viewModel.storySearchQuery.collectAsStateWithLifecycle()
    val storyFilter by viewModel.storyFilter.collectAsStateWithLifecycle()
    val activeSurah by viewModel.activeSurah.collectAsStateWithLifecycle()
    val activeSurahAyahs by viewModel.activeSurahAyahs.collectAsStateWithLifecycle()
    val surahDetailState by viewModel.surahDetailState.collectAsStateWithLifecycle()
    val selectedStory by viewModel.selectedStory.collectAsStateWithLifecycle()
    val storyLanguage by viewModel.storyLanguage.collectAsStateWithLifecycle()
    val showSettings by viewModel.showSettingsSheet.collectAsStateWithLifecycle()
    val showNowPlaying by viewModel.showNowPlayingSheet.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { event ->
            val result = snackbarHostState.showSnackbar(
                message = event.message,
                actionLabel = if (event.undoBookmark != null) "Undo" else null,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed && event.undoBookmark != null) {
                viewModel.undoDeleteBookmark(event.undoBookmark)
            }
        }
    }

    val isTopLevel = currentRoute in topDestinations.map { it.route }

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openSurah(surahNumber: Int, ayahNumber: Int? = null) {
        val route = "surah/$surahNumber?ayah=${ayahNumber ?: 0}"
        navController.navigate(route)
    }

    fun openStory(storyId: String) {
        navController.navigate("story/$storyId")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    AnimatedVisibility(
                        visible = audioState.isVisible,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                    ) {
                        MiniAudioPlayerBar(
                            audioState = audioState,
                            onExpand = { viewModel.openNowPlayingSheet(true) },
                            onTogglePlayPause = { viewModel.audioPlayer.togglePlayPause() },
                            onNext = { viewModel.audioPlayer.nextAyah() },
                            onClose = { viewModel.audioPlayer.stop() },
                            modifier = if (!isTopLevel || useRail) Modifier.navigationBarsPadding() else Modifier
                        )
                    }

                    if (!useRail && isTopLevel) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            tonalElevation = 2.dp
                        ) {
                            topDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTop(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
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
                if (useRail && isTopLevel) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                dailyAyah = viewModel.dailyAyah,
                                readingProgress = readingProgress,
                                featuredStory = allStories.firstOrNull { it.id == "yusuf" } ?: allStories.firstOrNull(),
                                preferences = preferences,
                                onOpenSurah = { s, a -> openSurah(s, a) },
                                onPlaySurahQuick = { s, a -> viewModel.playSurahQuick(s, a) },
                                onPlayDailyAyah = { viewModel.playDailyAyah() },
                                onOpenStories = { navigateTop(ROUTE_STORIES) },
                                onOpenStoryDetail = { id -> openStory(id) },
                                onOpenQuranList = { navigateTop(ROUTE_QURAN) },
                                onOpenSettings = { viewModel.openSettingsSheet(true) },
                                onSelectPlaybackMode = { mode -> viewModel.setPlaybackMode(mode) }
                            )
                        }

                        composable(ROUTE_QURAN) {
                            QuranListScreen(
                                surahs = allSurahs,
                                searchQuery = surahSearch,
                                activeFilter = surahFilter,
                                onSearchChange = viewModel::setSurahSearchQuery,
                                onFilterChange = viewModel::setSurahFilter,
                                onOpenSurah = { num -> openSurah(num) },
                                onPlaySurah = { num -> viewModel.playSurahQuick(num, 1) },
                                onOpenSettings = { viewModel.openSettingsSheet(true) }
                            )
                        }

                        composable(ROUTE_STORIES) {
                            StoriesScreen(
                                stories = allStories,
                                searchQuery = storySearch,
                                activeFilter = storyFilter,
                                onSearchChange = viewModel::setStorySearchQuery,
                                onFilterChange = viewModel::setStoryFilter,
                                onOpenStory = { id -> openStory(id) },
                                onToggleBookmark = viewModel::toggleStoryBookmark
                            )
                        }

                        composable(ROUTE_BOOKMARKS) {
                            BookmarksScreen(
                                bookmarks = allBookmarks,
                                bookmarkedStories = bookmarkedStories,
                                onOpenSurah = { s, a -> openSurah(s, a) },
                                onPlayBookmark = viewModel::playBookmark,
                                onDeleteBookmark = viewModel::deleteBookmark,
                                onOpenStory = { id -> openStory(id) },
                                onToggleStoryBookmark = viewModel::toggleStoryBookmark,
                                onBrowseQuran = { navigateTop(ROUTE_QURAN) },
                                onBrowseStories = { navigateTop(ROUTE_STORIES) }
                            )
                        }

                        composable(
                            route = ROUTE_SURAH,
                            arguments = listOf(
                                navArgument("surahNumber") { type = NavType.IntType },
                                navArgument("ayahNumber") { type = NavType.IntType; defaultValue = 0 }
                            )
                        ) { entry ->
                            val surahNum = entry.arguments?.getInt("surahNumber") ?: 1
                            val ayahNum = entry.arguments?.getInt("ayahNumber")?.takeIf { it > 0 }

                            LaunchedEffect(surahNum) {
                                viewModel.openSurah(surahNum)
                            }
                            LaunchedEffect(activeSurah, ayahNum) {
                                val s = activeSurah
                                if (s != null) {
                                    viewModel.saveReadingProgress(s, ayahNum ?: 1)
                                }
                            }

                            SurahReaderScreen(
                                surah = activeSurah,
                                ayahs = activeSurahAyahs,
                                initialAyahNumber = ayahNum,
                                detailState = surahDetailState,
                                preferences = preferences,
                                audioState = audioState,
                                bookmarkedKeys = bookmarkedKeys,
                                onBack = { navController.popBackStack() },
                                onRetry = { viewModel.openSurah(surahNum, forceRefresh = true) },
                                onOpenSettings = { viewModel.openSettingsSheet(true) },
                                onPlayFromAyah = viewModel::playSurahFromAyah,
                                onTogglePlayPause = { viewModel.audioPlayer.togglePlayPause() },
                                onSelectPlaybackMode = viewModel::setPlaybackMode,
                                onBookmarkToggle = viewModel::toggleBookmark,
                                onCopied = viewModel::notifyCopied,
                                onExpandPlayer = { viewModel.openNowPlayingSheet(true) }
                            )
                        }

                        composable(
                            route = ROUTE_STORY,
                            arguments = listOf(
                                navArgument("storyId") { type = NavType.StringType }
                            )
                        ) { entry ->
                            val storyId = entry.arguments?.getString("storyId") ?: return@composable
                            LaunchedEffect(storyId) {
                                viewModel.openStory(storyId)
                            }
                            StoryReaderScreen(
                                story = selectedStory,
                                language = storyLanguage,
                                onLanguageChange = viewModel::setStoryLanguage,
                                onBack = { navController.popBackStack() },
                                onToggleBookmark = viewModel::toggleStoryBookmark,
                                onListenAloud = viewModel::playStoryAloud,
                                onOpenQuranReference = { s, a -> openSurah(s, a) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNowPlaying && audioState.isVisible) {
        NowPlayingModalSheet(
            audioState = audioState,
            preferences = preferences,
            onDismiss = { viewModel.openNowPlayingSheet(false) },
            onTogglePlayPause = { viewModel.audioPlayer.togglePlayPause() },
            onPrevious = { viewModel.audioPlayer.previousAyah() },
            onNext = { viewModel.audioPlayer.nextAyah() },
            onSeekTo = { ms -> viewModel.audioPlayer.seekTo(ms) },
            onSelectPlaybackMode = viewModel::setPlaybackMode,
            onSelectReciter = viewModel::setReciter,
            onSelectSpeed = viewModel::setPlaybackSpeed,
            onToggleAutoAdvance = viewModel::setAutoAdvance,
            onCycleRepeat = viewModel::cycleRepeatMode
        )
    }

    if (showSettings) {
        SettingsModalSheet(
            preferences = preferences,
            onDismiss = { viewModel.openSettingsSheet(false) },
            onShowUrduChange = viewModel::setShowUrdu,
            onShowPashtoChange = viewModel::setShowPashto,
            onShowEnglishChange = viewModel::setShowEnglish,
            onTextScaleChange = viewModel::setTextScale,
            onThemeChange = viewModel::setThemePreference,
            onReciterChange = viewModel::setReciter,
            onPlaybackModeChange = viewModel::setPlaybackMode
        )
    }
}
