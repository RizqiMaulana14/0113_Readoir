package com.example.readoir.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class CategoryItem(
    val id_category: Int,
    val nama_kategori: String,
    val id_user: Int = 0,
    val jumlah_buku: Int = 0
)

@Serializable
data class CategoryDetailData(
    val id_category: Int,
    val nama_kategori: String,
    val id_user: Int = 0,
    val books: List<BookItem> = emptyList()
)

@Serializable
data class CategoryRequest(
    val nama_kategori: String
)

@Serializable
data class CategoryListResponse(
    val success: Boolean,
    val data: List<CategoryItem> = emptyList(),
    val message: String? = null
)

@Serializable
data class CategoryDetailResponse(
    val success: Boolean,
    val data: CategoryDetailData? = null,
    val message: String? = null
)

@Serializable
data class CategoryMutationResponse(
    val success: Boolean,
    val message: String = "",
    val data: CategoryItem? = null
)
