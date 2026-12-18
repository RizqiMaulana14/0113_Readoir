package com.example.readoir.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class SessionBookSummary(
    val id_book: Int,
    val judul: String,
    val penulis: String = "",
    val jumlah_halaman: Int = 0,
    val cover_url: String? = null,
    val status_baca: String = "",
    val halaman_terakhir: Int = 0,
    val tanggal_selesai: String? = null
)

@Serializable
data class ReadingSessionItem(
    val id_session: Int,
    val tanggal_membaca: String,
    val halaman_awal: Int,
    val halaman_akhir: Int,
    val jumlah_halaman_dibaca: Int,
    val durasi_menit: Int? = null,
    val id_book: Int,
    val book: SessionBookSummary? = null
)

@Serializable
data class ReadingSessionRequest(
    val id_book: Int,
    val tanggal_membaca: String,
    val halaman_awal: Int,
    val halaman_akhir: Int,
    val durasi_menit: Int? = null
)

@Serializable
data class ReadingSessionListResponse(
    val success: Boolean,
    val data: List<ReadingSessionItem> = emptyList(),
    val message: String? = null
)

@Serializable
data class ReadingSessionDetailResponse(
    val success: Boolean,
    val data: ReadingSessionItem? = null,
    val message: String? = null
)

@Serializable
data class ReadingSessionMutationResponse(
    val success: Boolean,
    val message: String = "",
    val data: ReadingSessionItem? = null
)

@Serializable
data class ReadingSessionDeleteData(
    val id_session: Int,
    val id_book: Int = 0
)

@Serializable
data class ReadingSessionDeleteResponse(
    val success: Boolean,
    val message: String = "",
    val data: ReadingSessionDeleteData? = null
)
