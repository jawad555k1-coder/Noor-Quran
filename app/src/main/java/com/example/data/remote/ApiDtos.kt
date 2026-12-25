package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AlQuranMultiEditionResponse(
    @Json(name = "code") val code: Int = 0,
    @Json(name = "status") val status: String = "",
    @Json(name = "data") val data: List<AlQuranSurahDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AlQuranSurahDto(
    @Json(name = "number") val number: Int = 0,
    @Json(name = "name") val name: String = "",
    @Json(name = "englishName") val englishName: String = "",
    @Json(name = "englishNameTranslation") val englishNameTranslation: String = "",
    @Json(name = "revelationType") val revelationType: String = "",
    @Json(name = "numberOfAyahs") val numberOfAyahs: Int = 0,
    @Json(name = "edition") val edition: AlQuranEditionDto? = null,
    @Json(name = "ayahs") val ayahs: List<AlQuranAyahDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AlQuranEditionDto(
    @Json(name = "identifier") val identifier: String = "",
    @Json(name = "language") val language: String = "",
    @Json(name = "format") val format: String = ""
)

@JsonClass(generateAdapter = true)
data class AlQuranAyahDto(
    @Json(name = "number") val number: Int = 0,
    @Json(name = "text") val text: String = "",
    @Json(name = "audio") val audio: String? = null,
    @Json(name = "numberInSurah") val numberInSurah: Int = 0
)

@JsonClass(generateAdapter = true)
data class QuranEncResponse(
    @Json(name = "result") val result: List<QuranEncAyahDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class QuranEncAyahDto(
    @Json(name = "aya") val aya: String = "0",
    @Json(name = "translation") val translation: String = ""
)

@JsonClass(generateAdapter = true)
data class FawazSurahResponse(
    @Json(name = "chapter") val chapter: List<FawazAyahDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class FawazAyahDto(
    @Json(name = "chapter") val chapter: Int = 0,
    @Json(name = "verse") val verse: Int = 0,
    @Json(name = "text") val text: String = ""
)
