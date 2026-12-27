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
import java.net.URI
import java.util.Calendar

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
        val trimmedPenerbit = penerbit.trim()
        val trimmedBahasa = bahasa.trim()
        val trimmedCover = coverUrl.trim()
        val parsedPages = jumlahHalamanText.trim().toIntOrNull()
        val parsedYear = tahunTerbitText.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
        val parsedLastPage =
            if (halamanTerakhirText.trim().isEmpty()) 0 else halamanTerakhirText.trim().toIntOrNull()
        val maxAllowedYear = Calendar.getInstance().get(Calendar.YEAR) + 1

        val validationError = when {
            trimmedJudul.isBlank() -> "Judul buku wajib diisi"
            !trimmedJudul.any { it.isLetterOrDigit() } -> "Judul buku harus mengandung huruf atau angka"
            trimmedJudul.length > 255 -> "Judul buku maksimal 255 karakter"
            trimmedPenulis.isBlank() -> "Nama penulis wajib diisi"
            trimmedPenulis.length < 2 || !trimmedPenulis.any { it.isLetter() } ->
                "Nama penulis minimal 2 karakter dan harus mengandung huruf"
            trimmedPenulis.length > 150 -> "Nama penulis maksimal 150 karakter"
            trimmedPenerbit.isNotEmpty() && (trimmedPenerbit.length < 2 || !trimmedPenerbit.any { it.isLetter() }) ->
                "Nama penerbit minimal 2 karakter dan harus mengandung huruf"
            trimmedPenerbit.length > 100 -> "Nama penerbit maksimal 100 karakter"
            trimmedBahasa.isNotEmpty() && (trimmedBahasa.length < 2 || !trimmedBahasa.any { it.isLetter() }) ->
                "Bahasa minimal 2 karakter dan harus mengandung huruf"
            trimmedBahasa.length > 50 -> "Bahasa maksimal 50 karakter"
            parsedPages == null || parsedPages !in 1..50000 ->
                "Jumlah halaman wajib diisi (1 hingga 50.000 halaman)"
            tahunTerbitText.trim().isNotEmpty() && (parsedYear == null || parsedYear !in 1000..maxAllowedYear) ->
                "Tahun terbit harus berada di antara 1000 hingga $maxAllowedYear"
            parsedLastPage == null || parsedLastPage < 0 ->
                "Halaman terakhir harus berupa angka >= 0"
            parsedLastPage > parsedPages ->
                "Halaman terakhir tidak boleh melebihi jumlah halaman ($parsedPages)"
            trimmedCover.isNotEmpty() && !isValidHttpUrl(trimmedCover) ->
                "URL sampul harus berupa tautan http:// atau https:// yang valid"
            else -> null
        }

        if (validationError != null) {
            errorMessage = validationError
            return
        }

        val finalLastPage = parsedLastPage ?: 0
        val effectiveStatus = if (statusBaca != "DNF") {
            when {
                finalLastPage == parsedPages -> "Completed"
                finalLastPage > 0 && statusBaca == "Want to Read" -> "Currently Reading"
                else -> statusBaca
            }
        } else {
            statusBaca
        }

        val request = BookRequest(
            judul = trimmedJudul,
            penulis = trimmedPenulis,
            penerbit = trimmedPenerbit.takeIf { it.isNotEmpty() },
            tahun_terbit = parsedYear,
            jumlah_halaman = parsedPages!!,
            bahasa = trimmedBahasa.takeIf { it.isNotEmpty() },
            status_baca = effectiveStatus,
            cover_url = trimmedCover.takeIf { it.isNotEmpty() },
            halaman_terakhir = finalLastPage,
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

    fun resetSessionState() {
        listUiState = BookListUiState.Loading
        detailUiState = BookDetailUiState.Loading
        searchQuery = ""
        selectedStatus = "Semua"
        availableCategories = emptyList()
        resetGoogleSearch()
        isSubmitting = false
        clearMessages()
    }

    private fun isValidHttpUrl(raw: String): Boolean {
        return runCatching {
            val uri = URI(raw)
            val scheme = uri.scheme?.lowercase()
            (scheme == "http" || scheme == "https") && !uri.host.isNullOrBlank()
        }.getOrDefault(false)
    }
}
