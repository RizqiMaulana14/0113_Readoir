package com.example.readoir.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readoir.modeldata.CategoryDetailData
import com.example.readoir.modeldata.CategoryItem
import com.example.readoir.repositori.RepositoryCategory
import kotlinx.coroutines.launch

sealed interface CategoryListUiState {
    data object Loading : CategoryListUiState
    data class Success(val categories: List<CategoryItem>) : CategoryListUiState
    data class Error(val message: String) : CategoryListUiState
}

sealed interface CategoryDetailUiState {
    data object Loading : CategoryDetailUiState
    data class Success(val detail: CategoryDetailData) : CategoryDetailUiState
    data class Error(val message: String) : CategoryDetailUiState
}

class CategoryViewModel(
    private val repositoryCategory: RepositoryCategory
) : ViewModel() {

    var listUiState: CategoryListUiState by mutableStateOf(CategoryListUiState.Loading)
        private set

    var detailUiState: CategoryDetailUiState by mutableStateOf(CategoryDetailUiState.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    var feedbackMessage by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun onSearchQueryChange(newQuery: String) {
        searchQuery = newQuery
        loadCategories(newQuery)
    }

    fun loadCategories(search: String = searchQuery) {
        viewModelScope.launch {
            listUiState = CategoryListUiState.Loading
            repositoryCategory.getCategories(search)
                .onSuccess { list ->
                    listUiState = CategoryListUiState.Success(list)
                }
                .onFailure { err ->
                    listUiState = CategoryListUiState.Error(
                        err.message ?: "Gagal memuat kategori"
                    )
                }
        }
    }

    fun loadCategoryDetail(idCategory: Int) {
        viewModelScope.launch {
            detailUiState = CategoryDetailUiState.Loading
            repositoryCategory.getCategoryDetail(idCategory)
                .onSuccess { detail ->
                    detailUiState = CategoryDetailUiState.Success(detail)
                }
                .onFailure { err ->
                    detailUiState = CategoryDetailUiState.Error(
                        err.message ?: "Gagal memuat detail kategori"
                    )
                }
        }
    }

    fun createCategory(namaKategori: String, onDone: () -> Unit = {}) {
        val trimmed = namaKategori.trim()
        val validationError = when {
            trimmed.isBlank() -> "Nama kategori wajib diisi"
            trimmed.length < 2 || !trimmed.any { it.isLetter() } ->
                "Nama kategori minimal 2 karakter dan harus mengandung huruf"
            trimmed.length > 100 -> "Nama kategori maksimal 100 karakter"
            else -> null
        }
        if (validationError != null) {
            errorMessage = validationError
            return
        }

        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null
            repositoryCategory.createCategory(trimmed)
                .onSuccess {
                    isSubmitting = false
                    feedbackMessage = "Kategori berhasil ditambahkan"
                    loadCategories()
                    onDone()
                }
                .onFailure { err ->
                    isSubmitting = false
                    errorMessage = err.message ?: "Gagal menambah kategori"
                }
        }
    }

    fun updateCategory(idCategory: Int, namaKategori: String, onDone: () -> Unit = {}) {
        val trimmed = namaKategori.trim()
        val validationError = when {
            trimmed.isBlank() -> "Nama kategori wajib diisi"
            trimmed.length < 2 || !trimmed.any { it.isLetter() } ->
                "Nama kategori minimal 2 karakter dan harus mengandung huruf"
            trimmed.length > 100 -> "Nama kategori maksimal 100 karakter"
            else -> null
        }
        if (validationError != null) {
            errorMessage = validationError
            return
        }

        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null
            repositoryCategory.updateCategory(idCategory, trimmed)
                .onSuccess {
                    isSubmitting = false
                    feedbackMessage = "Kategori berhasil diperbarui"
                    loadCategories()
                    onDone()
                }
                .onFailure { err ->
                    isSubmitting = false
                    errorMessage = err.message ?: "Gagal memperbarui kategori"
                }
        }
    }

    fun deleteCategory(idCategory: Int) {
        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null
            repositoryCategory.deleteCategory(idCategory)
                .onSuccess { msg ->
                    isSubmitting = false
                    feedbackMessage = msg
                    loadCategories()
                }
                .onFailure { err ->
                    isSubmitting = false
                    errorMessage = err.message ?: "Gagal menghapus kategori"
                }
        }
    }

    fun clearMessages() {
        feedbackMessage = null
        errorMessage = null
    }

    fun resetSessionState() {
        listUiState = CategoryListUiState.Loading
        detailUiState = CategoryDetailUiState.Loading
        searchQuery = ""
        isSubmitting = false
        clearMessages()
    }
}
