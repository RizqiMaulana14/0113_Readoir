package com.example.readoir.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class ReviewBookSummary(
    val id_book: Int,
    val judul: String,
    val penulis: String = "",
    val cover_url: String? = null,
    val status_baca: String = "",
    val jumlah_halaman: Int = 0,
    val halaman_terakhir: Int = 0
)

@Serializable
data class ReviewItem(
    val id_review: Int,
    val rating: Int,
    val ulasan: String? = null,
    val tanggal_ulasan: String,
    val id_book: Int,
    val book: ReviewBookSummary? = null
)

@Serializable
data class ReviewCreateRequest(
    val id_book: Int,
    val rating: Int,
    val ulasan: String? = null
)

@Serializable
data class ReviewUpdateRequest(
    val rating: Int,
    val ulasan: String? = null
)

@Serializable
data class ReviewListResponse(
    val success: Boolean,
    val data: List<ReviewItem> = emptyList(),
    val message: String? = null
)

@Serializable
data class ReviewDetailResponse(
    val success: Boolean,
    val data: ReviewItem? = null,
    val message: String? = null
)

@Serializable
data class ReviewMutationResponse(
    val success: Boolean,
    val message: String = "",
    val data: ReviewItem? = null
)

@Serializable
data class UnreviewedBooksResponse(
    val success: Boolean,
    val data: List<ReviewBookSummary> = emptyList(),
    val message: String? = null
)

@Serializable
data class ReviewDeleteData(
    val id_review: Int,
    val id_book: Int = 0
)

@Serializable
data class ReviewDeleteResponse(
    val success: Boolean,
    val message: String = "",
    val data: ReviewDeleteData? = null
)
