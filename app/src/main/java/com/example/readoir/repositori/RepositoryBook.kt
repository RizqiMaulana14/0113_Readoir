package com.example.readoir.repositori

import com.example.readoir.apiservice.ServiceApiReadoir
import com.example.readoir.modeldata.BookItem
import com.example.readoir.modeldata.BookRequest
import com.example.readoir.modeldata.GoogleBookItem
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException

interface RepositoryBook {
    suspend fun getBooks(search: String? = null, status: String? = null): Result<List<BookItem>>
    suspend fun getBookById(id: Int): Result<BookItem>
    suspend fun searchGoogleBooks(query: String): Result<List<GoogleBookItem>>
    suspend fun createBook(request: BookRequest): Result<BookItem>
    suspend fun updateBook(id: Int, request: BookRequest): Result<BookItem>
    suspend fun deleteBook(id: Int): Result<String>
}

class JaringanRepositoryBook(
    private val serviceApiReadoir: ServiceApiReadoir,
    private val json: Json
) : RepositoryBook {

    override suspend fun getBooks(search: String?, status: String?): Result<List<BookItem>> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val cleanStatus = status?.takeIf { it.isNotBlank() && it != "Semua" }
            val response = serviceApiReadoir.getBooks(cleanSearch, cleanStatus)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memuat koleksi buku"))
        }
    }

    override suspend fun getBookById(id: Int): Result<BookItem> {
        return try {
            val response = serviceApiReadoir.getBookById(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memuat detail buku"))
        }
    }

    override suspend fun searchGoogleBooks(query: String): Result<List<GoogleBookItem>> {
        return try {
            val response = serviceApiReadoir.searchGoogleBooks(query.trim())
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal mencari di Google Books"))
        }
    }

    override suspend fun createBook(request: BookRequest): Result<BookItem> {
        return try {
            val response = serviceApiReadoir.createBook(request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menambahkan buku"))
        }
    }

    override suspend fun updateBook(id: Int, request: BookRequest): Result<BookItem> {
        return try {
            val response = serviceApiReadoir.updateBook(id, request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memperbarui buku"))
        }
    }

    override suspend fun deleteBook(id: Int): Result<String> {
        return try {
            val response = serviceApiReadoir.deleteBook(id)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                // Bersihkan file lampiran jurnal lokal yang ikut terhapus (cascade)
                body.data?.deleted_file_paths?.forEach { path ->
                    runCatching {
                        val file = File(path)
                        if (file.exists()) file.delete()
                    }
                }
                Result.success(body.message.ifBlank { "Buku berhasil dihapus" })
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menghapus buku"))
        }
    }
}
