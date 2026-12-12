package com.example.readoir.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class BookCategoryRef(
    val id_category: Int,
    val nama_kategori: String
)

@Serializable
data class BookReviewRef(
    val id_review: Int,
    val rating: Int,
    val ulasan: String? = null,
    val tanggal_ulasan: String,
    val id_book: Int
)

@Serializable
data class BookItem(
    val id_book: Int,
    val judul: String,
    val penulis: String,
    val penerbit: String? = null,
    val tahun_terbit: Int? = null,
    val jumlah_halaman: Int,
    val bahasa: String? = null,
    val status_baca: String,
    val cover_url: String? = null,
    val tanggal_selesai: String? = null,
    val halaman_terakhir: Int = 0,
    val id_user: Int = 0,
    val persentase_progres: Int = 0,
    val categories: List<BookCategoryRef> = emptyList(),
    val review: BookReviewRef? = null
)

@Serializable
data class GoogleBookItem(
    val google_book_id: String? = null,
    val judul: String = "",
    val penulis: String = "",
    val penerbit: String? = null,
    val tahun_terbit: Int? = null,
    val jumlah_halaman: Int? = null,
    val bahasa: String? = null,
    val cover_url: String? = null
)

@Serializable
data class BookRequest(
    val judul: String,
    val penulis: String,
    val penerbit: String? = null,
    val tahun_terbit: Int? = null,
    val jumlah_halaman: Int,
    val bahasa: String? = null,
    val status_baca: String,
    val cover_url: String? = null,
    val halaman_terakhir: Int = 0,
    val category_ids: List<Int> = emptyList()
)

@Serializable
data class BookListResponse(
    val success: Boolean,
    val data: List<BookItem> = emptyList(),
    val message: String? = null
)

@Serializable
data class BookDetailResponse(
    val success: Boolean,
    val data: BookItem? = null,
    val message: String? = null
)

@Serializable
data class BookMutationResponse(
    val success: Boolean,
    val message: String = "",
    val data: BookItem? = null
)

@Serializable
data class GoogleBooksResponse(
    val success: Boolean,
    val data: List<GoogleBookItem> = emptyList(),
    val message: String? = null
)

@Serializable
data class BookDeleteData(
    val id_book: Int,
    val judul: String = "",
    val deleted_file_paths: List<String> = emptyList()
)

@Serializable
data class BookDeleteResponse(
    val success: Boolean,
    val message: String = "",
    val data: BookDeleteData? = null
)
