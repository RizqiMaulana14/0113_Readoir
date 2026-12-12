package com.example.readoir.repositori

import com.example.readoir.apiservice.ServiceApiReadoir
import com.example.readoir.modeldata.ApiErrorResponse
import com.example.readoir.modeldata.LoginRequest
import com.example.readoir.modeldata.LoginResponse
import com.example.readoir.modeldata.RegisterRequest
import com.example.readoir.modeldata.RegisterResponse
import com.example.readoir.modeldata.UserData
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException

interface RepositoryAuth {
    val accessTokenFlow: StateFlow<String?>
    val userNamaFlow: StateFlow<String?>
    val userEmailFlow: StateFlow<String?>
    suspend fun register(nama: String, email: String, password: String): Result<RegisterResponse>
    suspend fun login(email: String, password: String): Result<LoginResponse>
    suspend fun getProfile(): Result<UserData>
    suspend fun logout()
}

class JaringanRepositoryAuth(
    private val serviceApiReadoir: ServiceApiReadoir,
    private val tokenManager: TokenManager,
    private val json: Json
) : RepositoryAuth {

    override val accessTokenFlow: StateFlow<String?> = tokenManager.accessTokenFlow
    override val userNamaFlow: StateFlow<String?> = tokenManager.userNamaFlow
    override val userEmailFlow: StateFlow<String?> = tokenManager.userEmailFlow

    override suspend fun register(
        nama: String,
        email: String,
        password: String
    ): Result<RegisterResponse> {
        return try {
            val response = serviceApiReadoir.register(
                RegisterRequest(
                    nama = nama.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet atau server."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat registrasi"))
        }
    }

    override suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = serviceApiReadoir.login(
                LoginRequest(
                    email = email.trim(),
                    password = password
                )
            )
            val body = response.body()
            val loginData = body?.data
            if (response.isSuccessful && body != null && loginData != null) {
                tokenManager.saveSession(
                    accessToken = loginData.accessToken,
                    refreshToken = loginData.refreshToken,
                    userId = loginData.user.id_user,
                    nama = loginData.user.nama,
                    email = loginData.user.email
                )
                Result.success(body)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet atau server."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat login"))
        }
    }

    override suspend fun getProfile(): Result<UserData> {
        return try {
            val response = serviceApiReadoir.getProfile()
            val user = response.body()?.data
            if (response.isSuccessful && user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi terputus saat mengambil profil"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memuat profil"))
        }
    }

    override suspend fun logout() {
        try {
            serviceApiReadoir.logout()
        } catch (_: Exception) {
            // Tetap bersihkan sesi lokal meskipun server sedang tidak terjangkau
        } finally {
            tokenManager.clearSession()
        }
    }
}

internal fun <T> parseApiError(response: Response<T>, json: Json): String {
    val rawError = response.errorBody()?.string()
    if (!rawError.isNullOrBlank()) {
        try {
            val errorObj = json.decodeFromString<ApiErrorResponse>(rawError)
            if (errorObj.message.isNotBlank()) {
                return errorObj.message
            }
        } catch (_: Exception) {
            // Abaikan jika format errorBody tidak sesuai JSON standar
        }
    }
    return "Permintaan gagal (kode ${response.code()})"
}
