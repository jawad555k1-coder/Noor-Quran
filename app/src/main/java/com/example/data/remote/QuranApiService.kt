package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface AlQuranCloudApi {
    @GET("v1/surah/{surahNumber}/editions/quran-uthmani,ar.alafasy,ur.jalandhry,en.sahih")
    suspend fun getSurahMultiEdition(
        @Path("surahNumber") surahNumber: Int
    ): AlQuranMultiEditionResponse
}

interface QuranEncApi {
    @GET("api/v1/translation/sura/pashto_rwwad/{surahNumber}")
    suspend fun getPashtoSurah(
        @Path("surahNumber") surahNumber: Int
    ): QuranEncResponse
}

interface FawazQuranApi {
    @GET("gh/fawazahmed0/quran-api@1/editions/pus-abdulwalikhan/{surahNumber}.json")
    suspend fun getPashtoSurahFallback(
        @Path("surahNumber") surahNumber: Int
    ): FawazSurahResponse
}

object NetworkModule {
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    val alQuranCloudApi: AlQuranCloudApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlQuranCloudApi::class.java)
    }

    val quranEncApi: QuranEncApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://quranenc.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(QuranEncApi::class.java)
    }

    val fawazQuranApi: FawazQuranApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://cdn.jsdelivr.net/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(FawazQuranApi::class.java)
    }
}
