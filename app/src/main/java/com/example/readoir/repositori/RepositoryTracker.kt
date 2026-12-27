package com.example.readoir.repositori

import com.example.readoir.apiservice.ServiceApiReadoir
import com.example.readoir.modeldata.ReadingSessionItem
import com.example.readoir.modeldata.ReadingSessionRequest
import kotlinx.serialization.json.Json
import java.io.IOException

interface RepositoryTracker {
    suspend fun getSessions(search: String? = null, idBook: Int? = null): Result<List<ReadingSessionItem>>
    suspend fun getSessionById(id: Int): Result<ReadingSessionItem>
    suspend fun createSession(request: ReadingSessionRequest): Result<ReadingSessionItem>
    suspend fun updateSession(id: Int, request: ReadingSessionRequest): Result<ReadingSessionItem>
    suspend fun deleteSession(id: Int): Result<String>
}

class JaringanRepositoryTracker(
    private val serviceApiReadoir: ServiceApiReadoir,
    private val json: Json
) : RepositoryTracker {

    override suspend fun getSessions(search: String?, idBook: Int?): Result<List<ReadingSessionItem>> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val response = serviceApiReadoir.getReadingSessions(cleanSearch, idBook)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memuat riwayat aktivitas membaca"))
        }
    }

    override suspend fun getSessionById(id: Int): Result<ReadingSessionItem> {
        return try {
            val response = serviceApiReadoir.getReadingSessionById(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memuat detail aktivitas membaca"))
        }
    }

    override suspend fun createSession(request: ReadingSessionRequest): Result<ReadingSessionItem> {
        return try {
            val response = serviceApiReadoir.createReadingSession(request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menyimpan aktivitas membaca"))
        }
    }

    override suspend fun updateSession(id: Int, request: ReadingSessionRequest): Result<ReadingSessionItem> {
        return try {
            val response = serviceApiReadoir.updateReadingSession(id, request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memperbarui aktivitas membaca"))
        }
    }

    override suspend fun deleteSession(id: Int): Result<String> {
        return try {
            val response = serviceApiReadoir.deleteReadingSession(id)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.message.ifBlank { "Aktivitas membaca berhasil dihapus" })
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menghapus aktivitas membaca"))
        }
    }
}
