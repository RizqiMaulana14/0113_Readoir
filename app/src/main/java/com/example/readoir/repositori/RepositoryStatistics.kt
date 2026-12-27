package com.example.readoir.repositori

import com.example.readoir.apiservice.ServiceApiReadoir
import com.example.readoir.modeldata.StatisticsData
import kotlinx.serialization.json.Json
import java.io.IOException

interface RepositoryStatistics {
    suspend fun getStatistics(period: String = "all"): Result<StatisticsData>
}

class JaringanRepositoryStatistics(
    private val serviceApiReadoir: ServiceApiReadoir,
    private val json: Json
) : RepositoryStatistics {

    override suspend fun getStatistics(period: String): Result<StatisticsData> {
        return try {
            val response = serviceApiReadoir.getStatistics(period)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseApiError(response, json)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Koneksi internet terputus atau server tidak dapat dijangkau."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memuat data statistik"))
        }
    }
}
