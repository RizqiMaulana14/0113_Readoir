package com.example.readoir.repositori

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import com.example.readoir.apiservice.AuthInterceptor
import com.example.readoir.apiservice.ServiceApiReadoir
import com.example.readoir.apiservice.TokenAuthenticator
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface AppContainer {
    val tokenManager: TokenManager
    val repositoryAuth: RepositoryAuth
    val repositoryCategory: RepositoryCategory
    val repositoryBook: RepositoryBook
    val repositoryTracker: RepositoryTracker
    val repositoryReview: RepositoryReview
    val repositoryJournal: RepositoryJournal
    val repositoryStatistics: RepositoryStatistics
}

class DefaultAppContainer(context: Context) : AppContainer {

    // 10.0.2.2 mengarah ke localhost laptop dari Android Emulator.
    // Jika tes di HP fisik, ganti dengan IP lokal laptop atau URL HTTPS deployment.
    private val baseUrl = "http://RIZQI:3000/api/"

    private val isDebugBuild: Boolean =
        (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    private val json: Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
    }

    override val tokenManager: TokenManager by lazy {
        TokenManager(context)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (isDebugBuild) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(tokenManager))
            .authenticator(TokenAuthenticator(baseUrl, tokenManager, json))
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    private val serviceApiReadoir: ServiceApiReadoir by lazy {
        retrofit.create(ServiceApiReadoir::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(
            serviceApiReadoir = serviceApiReadoir,
            tokenManager = tokenManager,
            json = json
        )
    }

    override val repositoryCategory: RepositoryCategory by lazy {
        JaringanRepositoryCategory(
            serviceApiReadoir = serviceApiReadoir,
            json = json
        )
    }

    override val repositoryBook: RepositoryBook by lazy {
        JaringanRepositoryBook(
            serviceApiReadoir = serviceApiReadoir,
            json = json
        )
    }

    override val repositoryTracker: RepositoryTracker by lazy {
        JaringanRepositoryTracker(
            serviceApiReadoir = serviceApiReadoir,
            json = json
        )
    }

    override val repositoryReview: RepositoryReview by lazy {
        JaringanRepositoryReview(
            serviceApiReadoir = serviceApiReadoir,
            json = json
        )
    }

    override val repositoryJournal: RepositoryJournal by lazy {
        JaringanRepositoryJournal(
            serviceApiReadoir = serviceApiReadoir,
            json = json
        )
    }

    override val repositoryStatistics: RepositoryStatistics by lazy {
        JaringanRepositoryStatistics(
            serviceApiReadoir = serviceApiReadoir,
            json = json
        )
    }
}

class AplikasiReadoir : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
