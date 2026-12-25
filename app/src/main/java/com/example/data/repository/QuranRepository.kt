package com.example.data.repository

import com.example.data.local.AyahDao
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkDao
import com.example.data.local.BookmarkEntity
import com.example.data.local.ProphetStoryDao
import com.example.data.local.ProphetStoryEntity
import com.example.data.local.ProphetStoriesSeed
import com.example.data.local.ReadingProgressDao
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.SeedData
import com.example.data.local.SurahDao
import com.example.data.local.SurahEntity
import com.example.data.remote.AlQuranCloudApi
import com.example.data.remote.FawazQuranApi
import com.example.data.remote.QuranEncApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext

class QuranRepository(
    private val surahDao: SurahDao,
    private val ayahDao: AyahDao,
    private val bookmarkDao: BookmarkDao,
    private val prophetStoryDao: ProphetStoryDao,
    private val readingProgressDao: ReadingProgressDao,
    private val alQuranCloudApi: AlQuranCloudApi,
    private val quranEncApi: QuranEncApi,
    private val fawazQuranApi: FawazQuranApi
) {
    val allSurahs: Flow<List<SurahEntity>> = surahDao.observeAllSurahs()
    val allBookmarks: Flow<List<BookmarkEntity>> = bookmarkDao.observeAllBookmarks()
    val allStories: Flow<List<ProphetStoryEntity>> = prophetStoryDao.observeAllStories()
    val bookmarkedStories: Flow<List<ProphetStoryEntity>> = prophetStoryDao.observeBookmarkedStories()
    val readingProgress: Flow<ReadingProgressEntity?> = readingProgressDao.observeProgress()

    fun observeSurah(surahNumber: Int): Flow<SurahEntity?> = surahDao.observeSurah(surahNumber)

    fun observeAyahs(surahNumber: Int): Flow<List<AyahEntity>> = ayahDao.observeAyahsForSurah(surahNumber)

    fun observeStory(id: String): Flow<ProphetStoryEntity?> = prophetStoryDao.observeStory(id)

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (surahDao.getSurahCount() < 114) {
            surahDao.insertAll(SeedData.allSurahs)
        }
        val fatihahCount = ayahDao.countForSurah(1)
        if (fatihahCount == 0) {
            ayahDao.insertAll(SeedData.prebundledAyahs)
            surahDao.setCached(1, true)
            surahDao.setCached(112, true)
            surahDao.setCached(113, true)
            surahDao.setCached(114, true)
        }
        prophetStoryDao.insertAllIgnore(ProphetStoriesSeed.allStories)
    }

    suspend fun getCachedAyahs(surahNumber: Int): List<AyahEntity> = withContext(Dispatchers.IO) {
        ayahDao.getAyahsForSurah(surahNumber)
    }

    /**
     * Fetches a full Surah with Arabic, Urdu, English, Arabic Audio URLs, and Pashto translation.
     * Returns null on full success, or a user-facing notice string if partially synced.
     */
    suspend fun syncSurah(surahNumber: Int, forceRefresh: Boolean = false): Result<String?> =
        withContext(Dispatchers.IO) {
            val existing = ayahDao.getAyahsForSurah(surahNumber)
            val surahMeta = surahDao.getSurah(surahNumber)
            val hasFullCache = surahMeta != null && existing.size >= surahMeta.numberOfAyahs
            val hasPashto = existing.isNotEmpty() && existing.all { it.pashtoText.isNotBlank() }

            if (!forceRefresh && hasFullCache && hasPashto) {
                return@withContext Result.success(null)
            }

            try {
                supervisorScope {
                    val multiDeferred = if (!forceRefresh && hasFullCache) {
                        null
                    } else {
                        async { runCatching { alQuranCloudApi.getSurahMultiEdition(surahNumber) } }
                    }

                    val pashtoDeferred = if (!forceRefresh && hasPashto) {
                        null
                    } else {
                        async { fetchPashtoMap(surahNumber) }
                    }

                    val multiResult = multiDeferred?.await()
                    val pashtoMap = pashtoDeferred?.await() ?: emptyMap()

                    if (multiResult != null && multiResult.isSuccess) {
                        val editions = multiResult.getOrNull()?.data.orEmpty()
                        val arabicEd = editions.find { it.edition?.identifier == "quran-uthmani" }
                            ?: editions.getOrNull(0)
                        val audioEd = editions.find { it.edition?.identifier == "ar.alafasy" }
                        val urduEd = editions.find { it.edition?.identifier == "ur.jalandhry" }
                        val englishEd = editions.find { it.edition?.identifier == "en.sahih" }

                        if (arabicEd != null && arabicEd.ayahs.isNotEmpty()) {
                            val existingByNum = existing.associateBy { it.numberInSurah }
                            val merged = arabicEd.ayahs.mapIndexed { idx, arAyah ->
                                val numInSurah = arAyah.numberInSurah.takeIf { it > 0 } ?: (idx + 1)
                                val globalNum = arAyah.number.takeIf { it > 0 }
                                    ?: ((surahMeta?.globalAyahOffset ?: 0) + numInSurah)
                                val cleanArabic = stripLeadingBismillahIfNeeded(
                                    surahNumber = surahNumber,
                                    ayahNumber = numInSurah,
                                    text = arAyah.text
                                )
                                val audioUrl = audioEd?.ayahs?.getOrNull(idx)?.audio?.takeIf { it.isNotBlank() }
                                    ?: SeedData.arabicAudioUrl(globalNum)
                                val urdu = urduEd?.ayahs?.getOrNull(idx)?.text
                                    ?: existingByNum[numInSurah]?.urduText.orEmpty()
                                val english = englishEd?.ayahs?.getOrNull(idx)?.text
                                    ?: existingByNum[numInSurah]?.englishText.orEmpty()
                                val pashto = pashtoMap[numInSurah]?.takeIf { it.isNotBlank() }
                                    ?: existingByNum[numInSurah]?.pashtoText.orEmpty()

                                AyahEntity(
                                    surahNumber = surahNumber,
                                    numberInSurah = numInSurah,
                                    globalNumber = globalNum,
                                    arabicText = cleanArabic,
                                    urduText = urdu.trim(),
                                    pashtoText = pashto.trim(),
                                    englishText = english.trim(),
                                    arabicAudioUrl = audioUrl,
                                    urduAudioUrl = SeedData.urduAudioUrl(globalNum),
                                    englishAudioUrl = SeedData.englishAudioUrl(globalNum)
                                )
                            }
                            ayahDao.insertAll(merged)
                            surahDao.setCached(surahNumber, true)
                            val notice = if (pashtoMap.isEmpty() && !hasPashto) {
                                "Pashto translation will sync when connection improves."
                            } else null
                            return@supervisorScope Result.success(notice)
                        }
                    }

                    // If only Pashto needed refreshing and we already have the surah cached
                    if (hasFullCache && pashtoMap.isNotEmpty()) {
                        pashtoMap.forEach { (ayahNum, text) ->
                            if (text.isNotBlank()) {
                                ayahDao.updatePashtoText(surahNumber, ayahNum, text.trim())
                            }
                        }
                        return@supervisorScope Result.success(null)
                    }

                    if (existing.isNotEmpty()) {
                        return@supervisorScope Result.success("Showing offline cached verses.")
                    }

                    val error = multiResult?.exceptionOrNull()
                    Result.failure(error ?: IllegalStateException("Unable to load Surah $surahNumber right now."))
                }
            } catch (t: Throwable) {
                if (existing.isNotEmpty()) {
                    Result.success("Showing offline cached verses.")
                } else {
                    Result.failure(t)
                }
            }
        }

    private suspend fun fetchPashtoMap(surahNumber: Int): Map<Int, String> {
        val primary = runCatching { quranEncApi.getPashtoSurah(surahNumber) }.getOrNull()
        if (primary != null && primary.result.isNotEmpty()) {
            val map = mutableMapOf<Int, String>()
            primary.result.forEach { dto ->
                val num = dto.aya.toIntOrNull()
                if (num != null && dto.translation.isNotBlank()) {
                    map[num] = dto.translation.trim()
                }
            }
            if (map.isNotEmpty()) return map
        }

        val fallback = runCatching { fawazQuranApi.getPashtoSurahFallback(surahNumber) }.getOrNull()
        if (fallback != null && fallback.chapter.isNotEmpty()) {
            val map = mutableMapOf<Int, String>()
            fallback.chapter.forEach { dto ->
                if (dto.verse > 0 && dto.text.isNotBlank()) {
                    map[dto.verse] = dto.text.trim()
                }
            }
            return map
        }

        return emptyMap()
    }

    private fun stripLeadingBismillahIfNeeded(
        surahNumber: Int,
        ayahNumber: Int,
        text: String
    ): String {
        if (surahNumber == 1 || surahNumber == 9 || ayahNumber != 1) return text.trim()
        val prefixes = listOf(
            "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ",
            "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ ",
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ "
        )
        var cleaned = text.trim()
        for (prefix in prefixes) {
            if (cleaned.startsWith(prefix)) {
                cleaned = cleaned.removePrefix(prefix).trim()
                break
            }
        }
        return cleaned
    }

    suspend fun toggleBookmark(ayah: AyahEntity, surah: SurahEntity): Boolean =
        withContext(Dispatchers.IO) {
            val existing = bookmarkDao.getBookmark(ayah.surahNumber, ayah.numberInSurah)
            if (existing != null) {
                bookmarkDao.delete(ayah.surahNumber, ayah.numberInSurah)
                false
            } else {
                bookmarkDao.insert(
                    BookmarkEntity(
                        surahNumber = ayah.surahNumber,
                        ayahNumber = ayah.numberInSurah,
                        surahEnglishName = surah.englishName,
                        surahArabicName = surah.arabicName,
                        arabicPreview = ayah.arabicText,
                        englishPreview = ayah.englishText,
                        urduPreview = ayah.urduText,
                        pashtoPreview = ayah.pashtoText,
                        globalNumber = ayah.globalNumber
                    )
                )
                true
            }
        }

    suspend fun restoreBookmark(bookmark: BookmarkEntity) = withContext(Dispatchers.IO) {
        bookmarkDao.insert(bookmark)
    }

    suspend fun deleteBookmark(surahNumber: Int, ayahNumber: Int) = withContext(Dispatchers.IO) {
        bookmarkDao.delete(surahNumber, ayahNumber)
    }

    suspend fun saveProgress(surah: SurahEntity, ayahNumber: Int) = withContext(Dispatchers.IO) {
        readingProgressDao.saveProgress(
            ReadingProgressEntity(
                id = 1,
                surahNumber = surah.number,
                ayahNumber = ayahNumber,
                surahEnglishName = surah.englishName,
                surahArabicName = surah.arabicName,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleStoryBookmark(story: ProphetStoryEntity): Boolean =
        withContext(Dispatchers.IO) {
            val next = !story.isBookmarked
            prophetStoryDao.setBookmarked(story.id, next)
            next
        }

    suspend fun markStoryRead(id: String) = withContext(Dispatchers.IO) {
        prophetStoryDao.setRead(id, true)
    }
}
