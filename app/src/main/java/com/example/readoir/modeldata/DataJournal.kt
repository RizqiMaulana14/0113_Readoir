package com.example.readoir.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class JournalBookSummary(
    val id_book: Int,
    val judul: String,
    val penulis: String = "",
    val jumlah_halaman: Int = 0,
    val cover_url: String? = null,
    val status_baca: String = ""
)

@Serializable
data class JournalItem(
    val id_journal: Int,
    val judul_jurnal: String,
    val isi_catatan: String,
    val kutipan: String? = null,
    val halaman_kutipan: Int? = null,
    val file_path: String? = null,
    val tanggal_dibuat: String,
    val id_book: Int,
    val book: JournalBookSummary? = null
)

@Serializable
data class JournalRequest(
    val id_book: Int,
    val judul_jurnal: String,
    val isi_catatan: String,
    val kutipan: String? = null,
    val halaman_kutipan: Int? = null,
    val file_path: String? = null
)

@Serializable
data class JournalListResponse(
    val success: Boolean,
    val data: List<JournalItem> = emptyList(),
    val message: String? = null
)

@Serializable
data class JournalDetailResponse(
    val success: Boolean,
    val data: JournalItem? = null,
    val message: String? = null
)

@Serializable
data class JournalMutationResponse(
    val success: Boolean,
    val message: String = "",
    val data: JournalItem? = null,
    val replaced_file_path: String? = null
)

@Serializable
data class JournalDeleteData(
    val id_journal: Int,
    val deleted_file_path: String? = null
)

@Serializable
data class JournalDeleteResponse(
    val success: Boolean,
    val message: String = "",
    val data: JournalDeleteData? = null
)
