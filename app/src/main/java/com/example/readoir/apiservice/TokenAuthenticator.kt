package com.example.readoir.apiservice

import com.example.readoir.modeldata.RefreshRequest
import com.example.readoir.modeldata.RefreshResponse
import com.example.readoir.repositori.TokenManager
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import java.util.concurrent.TimeUnit

class TokenAuthenticator(
    private val baseUrl: String,
    private val tokenManager: TokenManager,
    private val json: Json
) : Authenticator {

    private val refreshClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")
        ) {
            return null
        }

        // Cegah loop tak terbatas jika refresh masih ditolak server
        if (responseCount(response) >= 2) {
            tokenManager.clearSession()
            return null
        }

        synchronized(this) {
            val currentAccessToken = tokenManager.getAccessToken()
            val requestAccessToken = response.request.header("Authorization")
                ?.removePrefix("Bearer ")
                ?.trim()

            // Jika token sudah diperbarui oleh request lain yang berjalan paralel
            if (!currentAccessToken.isNullOrBlank() && currentAccessToken != requestAccessToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccessToken")
                    .build()
            }

            val refreshToken = tokenManager.getRefreshToken()
            if (refreshToken.isNullOrBlank()) {
                tokenManager.clearSession()
                return null
            }

            val requestBody = json.encodeToString(RefreshRequest(refreshToken))
                .toRequestBody("application/json".toMediaType())

            val refreshRequest = Request.Builder()
                .url("${baseUrl}auth/refresh")
                .post(requestBody)
                .build()

            return try {
                refreshClient.newCall(refreshRequest).execute().use { refreshResponse ->
                    if (!refreshResponse.isSuccessful) {
                        tokenManager.clearSession()
                        return null
                    }
                    val rawBody = refreshResponse.body?.string().orEmpty()
                    val parsed = json.decodeFromString<RefreshResponse>(rawBody)
                    val newTokens = parsed.data
                    if (newTokens == null) {
                        tokenManager.clearSession()
                        return null
                    }

                    tokenManager.updateTokens(
                        accessToken = newTokens.accessToken,
                        refreshToken = newTokens.refreshToken
                    )

                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${newTokens.accessToken}")
                        .build()
                }
            } catch (_: Exception) {
                tokenManager.clearSession()
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
