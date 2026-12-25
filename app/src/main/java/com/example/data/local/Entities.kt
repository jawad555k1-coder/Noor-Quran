package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishTranslation: String,
    val revelationType: String,
    val numberOfAyahs: Int,
    val globalAyahOffset: Int,
    val isCached: Boolean = false
)

@Entity(
    tableName = "ayahs",
    primaryKeys = ["surahNumber", "numberInSurah"],
    indices = [Index(value = ["surahNumber"])]
)
data class AyahEntity(
    val surahNumber: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val arabicText: String,
    val urduText: String,
    val pashtoText: String,
    val englishText: String,
    val arabicAudioUrl: String,
    val urduAudioUrl: String,
    val englishAudioUrl: String
)

@Entity(
    tableName = "bookmarks",
    primaryKeys = ["surahNumber", "ayahNumber"]
)
data class BookmarkEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahEnglishName: String,
    val surahArabicName: String,
    val arabicPreview: String,
    val englishPreview: String,
    val urduPreview: String,
    val pashtoPreview: String,
    val globalNumber: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "prophet_stories")
data class ProphetStoryEntity(
    @PrimaryKey val id: String,
    val orderIndex: Int,
    val englishName: String,
    val arabicName: String,
    val titleEn: String,
    val titleUr: String,
    val titlePs: String,
    val category: String,
    val eraLabel: String,
    val summaryEn: String,
    val summaryUr: String,
    val summaryPs: String,
    val contentEn: String,
    val contentUr: String,
    val contentPs: String,
    val lessonsEn: String,
    val lessonsUr: String,
    val lessonsPs: String,
    val refSurahNumber: Int,
    val refAyahNumber: Int,
    val refLabel: String,
    val isBookmarked: Boolean = false,
    val isRead: Boolean = false
)

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey val id: Int = 1,
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahEnglishName: String,
    val surahArabicName: String,
    val updatedAt: Long = System.currentTimeMillis()
)
