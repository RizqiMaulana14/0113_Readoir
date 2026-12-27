package com.example.readoir.repositori

import com.example.readoir.apiservice.ServiceApiReadoir
import com.example.readoir.modeldata.JournalItem
import com.example.readoir.modeldata.JournalRequest
import kotlinx.serialization.json.Json
import java.io.IOException

interface RepositoryJournal {
    suspend fun getJournals(search: String? = null, idBook: Int? = null): Result<List<JournalItem>>
    suspend fun getJournalById(id: Int): Result<JournalItem>
    suspend fun createJournal(request: JournalRequest): Result<JournalItem>
    suspend fun updateJournal(id: Int, request: JournalRequest): Result<JournalItem>
    suspend fun deleteJournal(id: Int): Result<String>
}

class JaringanRepositoryJournal(
    private val serviceApiReadoir: ServiceApiReadoir,
    private val json: Json
) : RepositoryJournal {

    override suspend fun getJournals(search: String?, idBook: Int?): Result<List<JournalItem>> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val response = serviceApiReadoir.getJournals(cleanSearch, idBook)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memuat daftar jurnal"))
        }
    }

    override suspend fun getJournalById(id: Int): Result<JournalItem> {
        return try {
            val response = serviceApiReadoir.getJournalById(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memuat detail jurnal"))
        }
    }

    override suspend fun createJournal(request: JournalRequest): Result<JournalItem> {
        return try {
            val response = serviceApiReadoir.createJournal(request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menyimpan jurnal"))
        }
    }

    override suspend fun updateJournal(id: Int, request: JournalRequest): Result<JournalItem> {
        return try {
            val response = serviceApiReadoir.updateJournal(id, request)
            val body = response.body()
            val data = body?.data
            if (response.isSuccessful && body != null && data != null) {
                // Hapus file lampiran lokal lama jika diganti atau dikosongkan
                LocalFileHelper.deleteLocalFile(body.replaced_file_path)
                Result.success(data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memperbarui jurnal"))
        }
    }

    override suspend fun deleteJournal(id: Int): Result<String> {
        return try {
            val response = serviceApiReadoir.deleteJournal(id)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                LocalFileHelper.deleteLocalFile(body.data?.deleted_file_path)
                Result.success(body.message.ifBlank { "Jurnal berhasil dihapus" })
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menghapus jurnal"))
        }
    }
}
