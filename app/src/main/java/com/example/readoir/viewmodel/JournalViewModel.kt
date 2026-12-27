package com.example.readoir.viewmodel

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readoir.modeldata.BookItem
import com.example.readoir.modeldata.JournalItem
import com.example.readoir.modeldata.JournalRequest
import com.example.readoir.repositori.LocalFileHelper
import com.example.readoir.repositori.RepositoryBook
import com.example.readoir.repositori.RepositoryJournal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface JournalListUiState {
    data object Loading : JournalListUiState
    data class Success(val journals: List<JournalItem>) : JournalListUiState
    data class Error(val message: String) : JournalListUiState
}

sealed interface JournalDetailUiState {
    data object Loading : JournalDetailUiState
    data class Success(val journal: JournalItem) : JournalDetailUiState
    data class Error(val message: String) : JournalDetailUiState
}

class JournalViewModel(
    private val repositoryJournal: RepositoryJournal,
    private val repositoryBook: RepositoryBook
) : ViewModel() {

    var listUiState: JournalListUiState by mutableStateOf(JournalListUiState.Loading)
        private set

    var detailUiState: JournalDetailUiState by mutableStateOf(JournalDetailUiState.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var availableBooks by mutableStateOf<List<BookItem>>(emptyList())
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    var feedbackMessage by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        loadJournals(query)
    }

    fun loadJournals(search: String = searchQuery) {
        viewModelScope.launch {
            listUiState = JournalListUiState.Loading
            repositoryJournal.getJournals(search = search)
                .onSuccess { list ->
                    listUiState = JournalListUiState.Success(list)
                }
                .onFailure { err ->
                    listUiState = JournalListUiState.Error(
                        err.message ?: "Gagal memuat daftar jurnal"
                    )
                }
        }
    }

    fun loadJournalDetail(idJournal: Int) {
        viewModelScope.launch {
            detailUiState = JournalDetailUiState.Loading
            repositoryJournal.getJournalById(idJournal)
                .onSuccess { item ->
                    detailUiState = JournalDetailUiState.Success(item)
                }
                .onFailure { err ->
                    detailUiState = JournalDetailUiState.Error(
                        err.message ?: "Gagal memuat detail jurnal"
                    )
                }
        }
    }

    fun loadBooksForForm() {
        viewModelScope.launch {
            repositoryBook.getBooks()
                .onSuccess { list ->
                    availableBooks = list
                }
        }
    }

    fun saveJournal(
        context: Context,
        journalId: Int?,
        selectedBookId: Int?,
        totalBookPages: Int?,
        judulJurnal: String,
        isiCatatan: String,
        kutipan: String,
        halamanKutipanText: String,
        existingFilePath: String?,
        pickedFileUri: Uri?,
        onSuccess: () -> Unit
    ) {
        val trimmedTitle = judulJurnal.trim()
        val trimmedNotes = isiCatatan.trim()
        val trimmedQuote = kutipan.trim().takeIf { it.isNotEmpty() }
        val quotePage = if (halamanKutipanText.trim().isEmpty()) {
            null
        } else {
            halamanKutipanText.trim().toIntOrNull()
        }

        val validationError = when {
            selectedBookId == null || selectedBookId <= 0 -> "Buku terkait wajib dipilih"
            trimmedTitle.isBlank() -> "Judul jurnal wajib diisi"
            trimmedTitle.length < 2 || !trimmedTitle.any { it.isLetterOrDigit() } ->
                "Judul jurnal minimal 2 karakter dan mengandung huruf atau angka"
            trimmedTitle.length > 200 -> "Judul jurnal maksimal 200 karakter"
            trimmedNotes.isBlank() -> "Isi catatan jurnal wajib diisi"
            trimmedNotes.length < 2 -> "Isi catatan jurnal minimal 2 karakter"
            trimmedNotes.length > 10000 -> "Isi catatan jurnal maksimal 10.000 karakter"
            halamanKutipanText.trim().isNotEmpty() && trimmedQuote == null ->
                "Isi teks kutipan terlebih dahulu jika ingin menyertakan nomor halaman kutipan"
            halamanKutipanText.trim().isNotEmpty() && (quotePage == null || quotePage <= 0) ->
                "Nomor halaman kutipan harus berupa angka positif (> 0)"
            quotePage != null && totalBookPages != null && totalBookPages > 0 && quotePage > totalBookPages ->
                "Nomor halaman kutipan tidak boleh melebihi total halaman buku ($totalBookPages)"
            else -> null
        }

        if (validationError != null) {
            errorMessage = validationError
            return
        }

        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null

            var newlySavedFilePath: String? = null
            if (pickedFileUri != null) {
                val copyResult = withContext(Dispatchers.IO) {
                    LocalFileHelper.copyUriToInternalStorage(context, pickedFileUri)
                }
                if (copyResult.isFailure) {
                    isSubmitting = false
                    errorMessage = copyResult.exceptionOrNull()?.message
                        ?: "Gagal menyalin file ke penyimpanan lokal"
                    return@launch
                }
                newlySavedFilePath = copyResult.getOrNull()
            }

            val finalFilePath = newlySavedFilePath ?: existingFilePath

            val request = JournalRequest(
                id_book = selectedBookId!!,
                judul_jurnal = trimmedTitle,
                isi_catatan = trimmedNotes,
                kutipan = trimmedQuote,
                halaman_kutipan = quotePage,
                file_path = finalFilePath
            )

            val result = if (journalId == null) {
                repositoryJournal.createJournal(request)
            } else {
                repositoryJournal.updateJournal(journalId, request)
            }

            result
                .onSuccess {
                    isSubmitting = false
                    feedbackMessage = if (journalId == null) {
                        "Jurnal berhasil disimpan"
                    } else {
                        "Jurnal berhasil diperbarui"
                    }
                    loadJournals()
                    if (journalId != null) {
                        loadJournalDetail(journalId)
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    // Bersihkan file baru di Local Storage apabila penyimpanan ke database gagal
                    if (newlySavedFilePath != null) {
                        withContext(Dispatchers.IO) {
                            LocalFileHelper.deleteLocalFile(newlySavedFilePath)
                        }
                    }
                    isSubmitting = false
                    errorMessage = err.message ?: "Gagal menyimpan jurnal"
                }
        }
    }

    fun deleteJournal(idJournal: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null
            repositoryJournal.deleteJournal(idJournal)
                .onSuccess { msg ->
                    isSubmitting = false
                    feedbackMessage = msg
                    loadJournals()
                    onSuccess()
                }
                .onFailure { err ->
                    isSubmitting = false
                    errorMessage = err.message ?: "Gagal menghapus jurnal"
                }
        }
    }

    fun clearMessages() {
        feedbackMessage = null
        errorMessage = null
    }

    fun resetSessionState() {
        listUiState = JournalListUiState.Loading
        detailUiState = JournalDetailUiState.Loading
        searchQuery = ""
        availableBooks = emptyList()
        isSubmitting = false
        clearMessages()
    }
}
