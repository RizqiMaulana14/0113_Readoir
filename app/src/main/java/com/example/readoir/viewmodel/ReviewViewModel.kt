package com.example.readoir.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readoir.modeldata.ReviewBookSummary
import com.example.readoir.modeldata.ReviewCreateRequest
import com.example.readoir.modeldata.ReviewItem
import com.example.readoir.modeldata.ReviewUpdateRequest
import com.example.readoir.repositori.RepositoryReview
import kotlinx.coroutines.launch

sealed interface ReviewListUiState {
    data object Loading : ReviewListUiState
    data class Success(val reviews: List<ReviewItem>) : ReviewListUiState
    data class Error(val message: String) : ReviewListUiState
}

sealed interface ReviewDetailUiState {
    data object Loading : ReviewDetailUiState
    data class Success(val review: ReviewItem) : ReviewDetailUiState
    data class Error(val message: String) : ReviewDetailUiState
}

class ReviewViewModel(
    private val repositoryReview: RepositoryReview
) : ViewModel() {

    var listUiState: ReviewListUiState by mutableStateOf(ReviewListUiState.Loading)
        private set

    var detailUiState: ReviewDetailUiState by mutableStateOf(ReviewDetailUiState.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var unreviewedBooks by mutableStateOf<List<ReviewBookSummary>>(emptyList())
        private set

    var isLoadingUnreviewed by mutableStateOf(false)
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    var feedbackMessage by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        loadReviews(query)
    }

    fun loadReviews(search: String = searchQuery) {
        viewModelScope.launch {
            listUiState = ReviewListUiState.Loading
            repositoryReview.getReviews(search)
                .onSuccess { list ->
                    listUiState = ReviewListUiState.Success(list)
                }
                .onFailure { err ->
                    listUiState = ReviewListUiState.Error(
                        err.message ?: "Gagal memuat rating dan ulasan"
                    )
                }
        }
    }

    fun loadReviewDetail(idReview: Int) {
        viewModelScope.launch {
            detailUiState = ReviewDetailUiState.Loading
            repositoryReview.getReviewById(idReview)
                .onSuccess { item ->
                    detailUiState = ReviewDetailUiState.Success(item)
                }
                .onFailure { err ->
                    detailUiState = ReviewDetailUiState.Error(
                        err.message ?: "Gagal memuat detail ulasan"
                    )
                }
        }
    }

    fun loadUnreviewedBooks() {
        viewModelScope.launch {
            isLoadingUnreviewed = true
            repositoryReview.getUnreviewedBooks()
                .onSuccess { list ->
                    isLoadingUnreviewed = false
                    unreviewedBooks = list
                }
                .onFailure {
                    isLoadingUnreviewed = false
                    unreviewedBooks = emptyList()
                }
        }
    }

    fun saveReview(
        reviewId: Int?,
        selectedBookId: Int?,
        rating: Int,
        ulasanText: String,
        onSuccess: () -> Unit
    ) {
        if (reviewId == null && (selectedBookId == null || selectedBookId <= 0)) {
            errorMessage = "Buku wajib dipilih"
            return
        }
        if (rating !in 1..10) {
            errorMessage = "Skor rating wajib berada dalam rentang 1 hingga 10"
            return
        }

        val cleanUlasan = ulasanText.trim().takeIf { it.isNotEmpty() }
        if (cleanUlasan != null && cleanUlasan.length > 5000) {
            errorMessage = "Teks ulasan maksimal 5.000 karakter"
            return
        }

        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null
            val result = if (reviewId == null) {
                repositoryReview.createReview(
                    ReviewCreateRequest(
                        id_book = selectedBookId!!,
                        rating = rating,
                        ulasan = cleanUlasan
                    )
                )
            } else {
                repositoryReview.updateReview(
                    id = reviewId,
                    request = ReviewUpdateRequest(
                        rating = rating,
                        ulasan = cleanUlasan
                    )
                )
            }

            result
                .onSuccess {
                    isSubmitting = false
                    feedbackMessage = if (reviewId == null) {
                        "Rating dan ulasan berhasil disimpan"
                    } else {
                        "Ulasan berhasil diperbarui"
                    }
                    loadReviews()
                    if (reviewId != null) {
                        loadReviewDetail(reviewId)
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    isSubmitting = false
                    errorMessage = err.message ?: "Gagal menyimpan ulasan"
                }
        }
    }

    fun deleteReview(idReview: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null
            repositoryReview.deleteReview(idReview)
                .onSuccess { msg ->
                    isSubmitting = false
                    feedbackMessage = msg
                    loadReviews()
                    onSuccess()
                }
                .onFailure { err ->
                    isSubmitting = false
                    errorMessage = err.message ?: "Gagal menghapus ulasan"
                }
        }
    }

    fun clearMessages() {
        feedbackMessage = null
        errorMessage = null
    }

    fun resetSessionState() {
        listUiState = ReviewListUiState.Loading
        detailUiState = ReviewDetailUiState.Loading
        searchQuery = ""
        unreviewedBooks = emptyList()
        isLoadingUnreviewed = false
        isSubmitting = false
        clearMessages()
    }
}
