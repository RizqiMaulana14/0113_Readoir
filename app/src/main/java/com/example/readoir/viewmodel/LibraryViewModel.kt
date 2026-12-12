package com.example.readoir.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readoir.modeldata.BookItem
import com.example.readoir.modeldata.BookRequest
import com.example.readoir.modeldata.CategoryItem
import com.example.readoir.modeldata.GoogleBookItem
import com.example.readoir.repositori.RepositoryBook
import com.example.readoir.repositori.RepositoryCategory
import kotlinx.coroutines.launch

sealed interface BookListUiState {
    data object Loading : BookListUiState
    data class Success(val books: List<BookItem>) : BookListUiState
    data class Error(val message: String) : BookListUiState
}

sealed interface BookDetailUiState {
    data object Loading : BookDetailUiState
    data class Success(val book: BookItem) : BookDetailUiState
    data class Error(val message: String) : BookDetailUiState
}

class LibraryViewModel(
    private val repositoryBook: RepositoryBook,
    private val repositoryCategory: RepositoryCategory
) : ViewModel() {

    companion object {
        val BOOK_STATUS_FILTERS = listOf(
            "Semua",
            "Want to Read",
            "Currently Reading",
            "Completed",
            "DNF"
        )
        val BOOK_STATUS_OPTIONS = listOf(
            "Want to Read",
            "Currently Reading",
            "Completed",
            "DNF"
        )
    }

    var listUiState: BookListUiState by mutableStateOf(BookListUiState.Loading)
        private set

    var detailUiState: BookDetailUiState by mutableStateOf(BookDetailUiState.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedStatus by mutableStateOf("Semua")
        private set

    var availableCategories by mutableStateOf<List<CategoryItem>>(emptyList())
        private set

    var googleSearchResults by mutableStateOf<List<GoogleBookItem>>(emptyList())
        private set

    var isSearchingGoogle by mutableStateOf(false)
        private set

    var googleSearchError by mutableStateOf<String?>(null)
        private set

    var hasSearchedGoogle by mutableStateOf(false)
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    var feedbackMessage by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        loadBooks(search = query, status = selectedStatus)
    }

    fun onStatusFilterChange(status: String) {
        selectedStatus = status
        loadBooks(search = searchQuery, status = status)
    }

    fun loadBooks(search: String = searchQuery, status: String = selectedStatus) {
        viewModelScope.launch {
            listUiState = BookListUiState.Loading
            repositoryBook.getBooks(search = search, status = status)
                .onSuccess { books ->
                    listUiState = BookListUiState.Success(books)
                }
                .onFailure { err ->
                    listUiState = BookListUiState.Error(
                        err.message ?: "Gagal memuat koleksi buku"
                    )
                }
        }
    }

    fun loadBookDetail(idBook: Int) {
        viewModelScope.launch {
            detailUiState = BookDetailUiState.Loading
            repositoryBook.getBookById(idBook)
                .onSuccess { book ->
                    detailUiState = BookDetailUiState.Success(book)
                }
                .onFailure { err ->
                    detailUiState = BookDetailUiState.Error(
                        err.message ?: "Gagal memuat detail buku"
                    )
                }
        }
    }

    fun loadCategoriesForForm() {
        viewModelScope.launch {
            repositoryCategory.getCategories()
                .onSuccess { list ->
                    availableCategories = list
                }
        }
    }

    fun searchGoogleBooks(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) {
            googleSearchError = "Masukkan kata kunci judul atau penulis buku"
            return
        }

        viewModelScope.launch {
            isSearchingGoogle = true
            googleSearchError = null
            hasSearchedGoogle = true
            repositoryBook.searchGoogleBooks(trimmed)
                .onSuccess { results ->
                    isSearchingGoogle = false
                    googleSearchResults = results
                }
                .onFailure { err ->
                    isSearchingGoogle = false
                    googleSearchResults = emptyList()
                    googleSearchError = err.message ?: "Gagal mencari di Google Books"
                }
        }
    }

    fun resetGoogleSearch() {
        googleSearchResults = emptyList()
        googleSearchError = null
        hasSearchedGoogle = false
        isSearchingGoogle = false
    }

    fun saveBook(
        bookId: Int?,
        judul: String,
        penulis: String,
        penerbit: String,
        tahunTerbitText: String,
        jumlahHalamanText: String,
        bahasa: String,
        statusBaca: String,
        coverUrl: String,
        halamanTerakhirText: String,
        selectedCategoryIds: List<Int>,
        onSuccess: () -> Unit
    ) {
        val trimmedJudul = judul.trim()
        val trimmedPenulis = penulis.trim()
        val parsedPages = jumlahHalamanText.trim().toIntOrNull()
        val parsedYear = tahunTerbitText.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
        val parsedLastPage =
            if (halamanTerakhirText.trim().isEmpty()) 0 else halamanTerakhirText.trim().toIntOrNull()

        val validationError = when {
            trimmedJudul.isBlank() -> "Judul buku wajib diisi"
            trimmedPenulis.isBlank() -> "Nama penulis wajib diisi"
            parsedPages == null || parsedPages <= 0 -> "Jumlah halaman wajib diisi dan harus lebih dari 0"
            tahunTerbitText.trim().isNotEmpty() && (parsedYear == null || parsedYear !in 1000..9999) ->
                "Tahun terbit harus berupa 4 digit angka yang valid"
            parsedLastPage == null || parsedLastPage < 0 ->
                "Halaman terakhir harus berupa angka >= 0"
            parsedLastPage > parsedPages ->
                "Halaman terakhir tidak boleh melebihi jumlah halaman ($parsedPages)"
            else -> null
        }

        if (validationError != null) {
            errorMessage = validationError
            return
        }

        val request = BookRequest(
            judul = trimmedJudul,
            penulis = trimmedPenulis,
            penerbit = penerbit.trim().takeIf { it.isNotEmpty() },
            tahun_terbit = parsedYear,
            jumlah_halaman = parsedPages!!,
            bahasa = bahasa.trim().takeIf { it.isNotEmpty() },
            status_baca = statusBaca,
            cover_url = coverUrl.trim().takeIf { it.isNotEmpty() },
            halaman_terakhir = parsedLastPage ?: 0,
            category_ids = selectedCategoryIds
        )

        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null
            val result = if (bookId == null) {
                repositoryBook.createBook(request)
            } else {
                repositoryBook.updateBook(bookId, request)
            }

            result
                .onSuccess {
                    isSubmitting = false
                    feedbackMessage = if (bookId == null) {
                        "Buku berhasil ditambahkan"
                    } else {
                        "Data buku berhasil diperbarui"
                    }
                    loadBooks()
                    if (bookId != null) {
                        loadBookDetail(bookId)
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    isSubmitting = false
                    errorMessage = err.message ?: "Gagal menyimpan data buku"
                }
        }
    }

    fun deleteBook(idBook: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null
            repositoryBook.deleteBook(idBook)
                .onSuccess { msg ->
                    isSubmitting = false
                    feedbackMessage = msg
                    loadBooks()
                    onSuccess()
                }
                .onFailure { err ->
                    isSubmitting = false
                    errorMessage = err.message ?: "Gagal menghapus buku"
                }
        }
    }

    fun clearMessages() {
        feedbackMessage = null
        errorMessage = null
    }
}
