package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.local.AyahEntity
import com.example.data.local.SurahEntity
import com.example.data.model.AudioPlayerState
import com.example.data.model.PlaybackMode
import com.example.data.model.SurahDetailUiState
import com.example.data.model.UserPreferences
import com.example.ui.components.AyahCard
import com.example.ui.components.BismillahDivider
import com.example.ui.theme.ScriptTextStyles

@Composable
fun SurahReaderScreen(
    surah: SurahEntity?,
    ayahs: List<AyahEntity>,
    initialAyahNumber: Int?,
    detailState: SurahDetailUiState,
    preferences: UserPreferences,
    audioState: AudioPlayerState,
    bookmarkedKeys: Set<Pair<Int, Int>>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onOpenSettings: () -> Unit,
    onPlayFromAyah: (SurahEntity, List<AyahEntity>, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSelectPlaybackMode: (PlaybackMode) -> Unit,
    onBookmarkToggle: (AyahEntity, SurahEntity) -> Unit,
    onCopied: () -> Unit,
    onExpandPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val isThisSurahActive = !audioState.isStoryNarration &&
        audioState.isVisible &&
        surah != null &&
        audioState.surahNumber == surah.number

    LaunchedEffect(initialAyahNumber, ayahs.size) {
        if (initialAyahNumber != null && initialAyahNumber > 1 && ayahs.isNotEmpty()) {
            val targetIdx = ayahs.indexOfFirst { it.numberInSurah == initialAyahNumber }
            if (targetIdx >= 0) {
                listState.animateScrollToItem(targetIdx + 1)
            }
        }
    }

    LaunchedEffect(audioState.currentAyahNumber, isThisSurahActive) {
        if (isThisSurahActive && audioState.currentAyahNumber > 0 && ayahs.isNotEmpty()) {
            val targetIdx = ayahs.indexOfFirst { it.numberInSurah == audioState.currentAyahNumber }
            if (targetIdx >= 0) {
                listState.animateScrollToItem(targetIdx + 1)
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
        ) {
            // Top bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Surahs"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = surah?.englishName ?: "Surah",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (surah != null) {
                            Text(
                                text = "${surah.englishTranslation} • ${surah.revelationType} • ${surah.numberOfAyahs} Ayahs",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (surah != null && ayahs.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                if (isThisSurahActive) {
                                    onTogglePlayPause()
                                } else {
                                    onPlayFromAyah(surah, ayahs, 1)
                                    onExpandPlayer()
                                }
                            },
                            modifier = Modifier.testTag("reader_play_surah_button")
                        ) {
                            Icon(
                                imageVector = if (isThisSurahActive && audioState.isPlaying) {
                                    Icons.Rounded.Pause
                                } else {
                                    Icons.Rounded.PlayArrow
                                },
                                contentDescription = "Recite Surah",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("reader_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Reading and audio preferences"
                        )
                    }
                }
            }

            if (detailState is SurahDetailUiState.Success && detailState.isSyncing) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            when {
                detailState is SurahDetailUiState.Loading && ayahs.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Loading Surah with Urdu, Pashto & English…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 32.dp)
                            )
                        }
                    }
                }
                detailState is SurahDetailUiState.Error && ayahs.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Couldn't load this Surah",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = detailState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = onRetry, modifier = Modifier.testTag("reader_retry_button")) {
                                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Retry")
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 130.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Surah Header + Audio Mode Strip + Bismillah
                        item(key = "surah_header") {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                if (surah != null) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(22.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 20.dp, vertical = 18.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                Text(
                                                    text = surah.arabicName,
                                                    style = ScriptTextStyles.arabicBismillah,
                                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "${surah.englishName}  •  ${surah.englishTranslation}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(
                                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                listOf(
                                                    PlaybackMode.ARABIC_WITH_URDU,
                                                    PlaybackMode.ARABIC_WITH_PASHTO,
                                                    PlaybackMode.ARABIC_WITH_ENGLISH,
                                                    PlaybackMode.ARABIC_ALL,
                                                    PlaybackMode.ARABIC_ONLY
                                                ).forEach { mode ->
                                                    val selected = preferences.playbackMode == mode
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = if (selected) {
                                                            MaterialTheme.colorScheme.secondaryContainer
                                                        } else {
                                                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f)
                                                        },
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(50))
                                                            .clickable { onSelectPlaybackMode(mode) }
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.GraphicEq,
                                                                contentDescription = null,
                                                                tint = if (selected) {
                                                                    MaterialTheme.colorScheme.onSecondaryContainer
                                                                } else {
                                                                    MaterialTheme.colorScheme.onPrimary
                                                                },
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                            Text(
                                                                text = mode.shortLabel,
                                                                style = MaterialTheme.typography.labelMedium,
                                                                color = if (selected) {
                                                                    MaterialTheme.colorScheme.onSecondaryContainer
                                                                } else {
                                                                    MaterialTheme.colorScheme.onPrimary
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (surah.number != 1 && surah.number != 9) {
                                        BismillahDivider()
                                    }
                                }

                                if (detailState is SurahDetailUiState.Success && detailState.offlineNotice != null) {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                                    ) {
                                        Text(
                                            text = detailState.offlineNotice,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }

                        items(ayahs, key = { "${it.surahNumber}_${it.numberInSurah}" }) { ayah ->
                            val isActive = isThisSurahActive && audioState.currentAyahNumber == ayah.numberInSurah
                            val isBookmarked = (ayah.surahNumber to ayah.numberInSurah) in bookmarkedKeys
                            AyahCard(
                                ayah = ayah,
                                preferences = preferences,
                                isBookmarked = isBookmarked,
                                isActiveReciting = isActive,
                                isCurrentlyPlaying = isActive && audioState.isPlaying,
                                activeTrackLanguage = if (isActive) audioState.activeTrackLanguage else null,
                                onPlayPause = {
                                    if (isActive) {
                                        onTogglePlayPause()
                                    } else if (surah != null) {
                                        onPlayFromAyah(surah, ayahs, ayah.numberInSurah)
                                    }
                                },
                                onBookmarkToggle = {
                                    if (surah != null) onBookmarkToggle(ayah, surah)
                                },
                                onCopyClick = {
                                    val copyText = buildString {
                                        appendLine("${surah?.englishName ?: "Surah ${ayah.surahNumber}"} (${ayah.surahNumber}:${ayah.numberInSurah})")
                                        appendLine(ayah.arabicText)
                                        if (ayah.urduText.isNotBlank()) appendLine("UR: ${ayah.urduText}")
                                        if (ayah.pashtoText.isNotBlank()) appendLine("PS: ${ayah.pashtoText}")
                                        if (ayah.englishText.isNotBlank()) append("EN: ${ayah.englishText}")
                                    }
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Quran Verse", copyText))
                                    onCopied()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
