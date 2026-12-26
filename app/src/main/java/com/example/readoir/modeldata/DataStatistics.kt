package com.example.readoir.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class StatisticsSummary(
    val total_books: Int = 0,
    val completed_books: Int = 0,
    val currently_reading_books: Int = 0,
    val total_pages_read: Int = 0,
    val total_duration_minutes: Int = 0,
    val total_sessions: Int = 0,
    val avg_pages_per_day: Double = 0.0
)

@Serializable
data class MonthlyTrendItem(
    val month: String,
    val label: String,
    val total_pages: Int,
    val session_count: Int = 0
)

@Serializable
data class CategoryDistributionItem(
    val id_category: Int,
    val nama_kategori: String,
    val jumlah_buku: Int,
    val persentase: Int
)

@Serializable
data class TopRatedBookItem(
    val id_review: Int,
    val id_book: Int,
    val judul: String,
    val penulis: String = "",
    val cover_url: String? = null,
    val status_baca: String = "",
    val rating: Int,
    val ulasan: String? = null,
    val tanggal_ulasan: String = ""
)

@Serializable
data class StatisticsData(
    val period: String = "all",
    val has_activity: Boolean = false,
    val summary: StatisticsSummary = StatisticsSummary(),
    val monthly_trend: List<MonthlyTrendItem> = emptyList(),
    val category_distribution: List<CategoryDistributionItem> = emptyList(),
    val top_rated_books: List<TopRatedBookItem> = emptyList()
)

@Serializable
data class StatisticsResponse(
    val success: Boolean,
    val data: StatisticsData? = null,
    val message: String? = null
)
