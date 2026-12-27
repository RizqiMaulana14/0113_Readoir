package com.example.readoir.repositori

import com.example.readoir.apiservice.ServiceApiReadoir
import com.example.readoir.modeldata.CategoryDetailData
import com.example.readoir.modeldata.CategoryItem
import com.example.readoir.modeldata.CategoryRequest
import kotlinx.serialization.json.Json
import java.io.IOException

interface RepositoryCategory {
    suspend fun getCategories(search: String? = null): Result<List<CategoryItem>>
    suspend fun getCategoryDetail(id: Int): Result<CategoryDetailData>
    suspend fun createCategory(namaKategori: String): Result<CategoryItem>
    suspend fun updateCategory(id: Int, namaKategori: String): Result<CategoryItem>
    suspend fun deleteCategory(id: Int): Result<String>
}

class JaringanRepositoryCategory(
    private val serviceApiReadoir: ServiceApiReadoir,
    private val json: Json
) : RepositoryCategory {

    override suspend fun getCategories(search: String?): Result<List<CategoryItem>> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val response = serviceApiReadoir.getCategories(cleanSearch)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memuat kategori"))
        }
    }

    override suspend fun getCategoryDetail(id: Int): Result<CategoryDetailData> {
        return try {
            val response = serviceApiReadoir.getCategoryById(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memuat detail kategori"))
        }
    }

    override suspend fun createCategory(namaKategori: String): Result<CategoryItem> {
        return try {
            val response = serviceApiReadoir.createCategory(
                CategoryRequest(nama_kategori = namaKategori.trim())
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menambah kategori"))
        }
    }

    override suspend fun updateCategory(id: Int, namaKategori: String): Result<CategoryItem> {
        return try {
            val response = serviceApiReadoir.updateCategory(
                id = id,
                request = CategoryRequest(nama_kategori = namaKategori.trim())
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memperbarui kategori"))
        }
    }

    override suspend fun deleteCategory(id: Int): Result<String> {
        return try {
            val response = serviceApiReadoir.deleteCategory(id)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.message.ifBlank { "Kategori berhasil dihapus" })
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menghapus kategori"))
        }
    }
}
