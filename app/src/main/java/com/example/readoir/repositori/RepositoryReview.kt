package com.example.readoir.repositori

import com.example.readoir.apiservice.ServiceApiReadoir
import com.example.readoir.modeldata.ReviewBookSummary
import com.example.readoir.modeldata.ReviewCreateRequest
import com.example.readoir.modeldata.ReviewItem
import com.example.readoir.modeldata.ReviewUpdateRequest
import kotlinx.serialization.json.Json
import java.io.IOException

interface RepositoryReview {
    suspend fun getUnreviewedBooks(): Result<List<ReviewBookSummary>>
    suspend fun getReviews(search: String? = null): Result<List<ReviewItem>>
    suspend fun getReviewById(id: Int): Result<ReviewItem>
    suspend fun createReview(request: ReviewCreateRequest): Result<ReviewItem>
    suspend fun updateReview(id: Int, request: ReviewUpdateRequest): Result<ReviewItem>
    suspend fun deleteReview(id: Int): Result<String>
}

class JaringanRepositoryReview(
    private val serviceApiReadoir: ServiceApiReadoir,
    private val json: Json
) : RepositoryReview {

    override suspend fun getUnreviewedBooks(): Result<List<ReviewBookSummary>> {
        return try {
            val response = serviceApiReadoir.getUnreviewedBooks()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memuat daftar buku yang belum diulas"))
        }
    }

    override suspend fun getReviews(search: String?): Result<List<ReviewItem>> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val response = serviceApiReadoir.getReviews(cleanSearch)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memuat rating dan ulasan"))
        }
    }

    override suspend fun getReviewById(id: Int): Result<ReviewItem> {
        return try {
            val response = serviceApiReadoir.getReviewById(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memuat detail ulasan"))
        }
    }

    override suspend fun createReview(request: ReviewCreateRequest): Result<ReviewItem> {
        return try {
            val response = serviceApiReadoir.createReview(request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menyimpan rating dan ulasan"))
        }
    }

    override suspend fun updateReview(id: Int, request: ReviewUpdateRequest): Result<ReviewItem> {
        return try {
            val response = serviceApiReadoir.updateReview(id, request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memperbarui ulasan"))
        }
    }

    override suspend fun deleteReview(id: Int): Result<String> {
        return try {
            val response = serviceApiReadoir.deleteReview(id)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.message.ifBlank { "Ulasan berhasil dihapus" })
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menghapus ulasan"))
        }
    }
}
