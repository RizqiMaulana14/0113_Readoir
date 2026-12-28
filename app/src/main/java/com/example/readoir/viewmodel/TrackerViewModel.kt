package com.example.readoir.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readoir.modeldata.BookItem
import com.example.readoir.modeldata.ReadingSessionItem
import com.example.readoir.modeldata.ReadingSessionRequest
import com.example.readoir.repositori.RepositoryBook
import com.example.readoir.repositori.RepositoryTracker
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface SessionListUiState {
    data object Loading : SessionListUiState
    data class Success(val sessions: List<ReadingSessionItem>) : SessionListUiState
    data class Error(val message: String) : SessionListUiState
}

sealed interface SessionDetailUiState {
    data object Loading : SessionDetailUiState
    data class Success(val session: ReadingSessionItem) : SessionDetailUiState
    data class Error(val message: String) : SessionDetailUiState
}

class TrackerViewModel(
    private val repositoryTracker: RepositoryTracker,
    private val repositoryBook: RepositoryBook
) : ViewModel() {

    var listUiState: SessionListUiState by mutableStateOf(SessionListUiState.Loading)
        private set

    var detailUiState: SessionDetailUiState by mutableStateOf(SessionDetailUiState.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var availableBooks by mutableStateOf<List<BookItem>>(emptyList())
        private set

    var selectedBookSessions by mutableStateOf<List<ReadingSessionItem>>(emptyList())
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    var feedbackMessage by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun todayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        loadSessions(query)
    }

    fun loadSessions(search: String = searchQuery) {
        viewModelScope.launch {
            listUiState = SessionListUiState.Loading
            repositoryTracker.getSessions(search = search)
                .onSuccess { list ->
                    listUiState = SessionListUiState.Success(list)
                }
                .onFailure { err ->
                    listUiState = SessionListUiState.Error(
                        err.message ?: "Gagal memuat riwayat aktivitas membaca"
                    )
                }
        }
    }

    fun loadSessionDetail(idSession: Int) {
        viewModelScope.launch {
            detailUiState = SessionDetailUiState.Loading
            repositoryTracker.getSessionById(idSession)
                .onSuccess { session ->
                    detailUiState = SessionDetailUiState.Success(session)
                }
                .onFailure { err ->
                    detailUiState = SessionDetailUiState.Error(
                        err.message ?: "Gagal memuat detail aktivitas membaca"
                    )
                }
        }
    }

    fun loadBooksForForm() {
        viewModelScope.launch {
            repositoryBook.getBooks()
                .onSuccess { books ->
                    availableBooks = books
                }
        }
    }

    fun loadSessionsForBook(idBook: Int?) {
        if (idBook == null || idBook <= 0) {
            selectedBookSessions = emptyList()
            return
        }
        viewModelScope.launch {
            repositoryTracker.getSessions(idBook = idBook)
                .onSuccess { list ->
                    selectedBookSessions = list
                }
        }
    }

    fun saveSession(
        sessionId: Int?,
        selectedBookId: Int?,
        totalBookPages: Int?,
        tanggalMembaca: String,
        halamanAwalText: String,
        halamanAkhirText: String,
        durasiMenitText: String,
        onSuccess: () -> Unit
    ) {
        val trimmedDate = tanggalMembaca.trim()
        val startPage = halamanAwalText.trim().toIntOrNull()
        val endPage = halamanAkhirText.trim().toIntOrNull()
        val duration = if (durasiMenitText.trim().isEmpty()) {
            null
        } else {
            durasiMenitText.trim().toIntOrNull()
        }
        val dateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")
        val today = todayDateString()

        val validationError = when {
            selectedBookId == null || selectedBookId <= 0 -> "Buku wajib dipilih"
            !dateRegex.matches(trimmedDate) || !isValidCalendarDate(trimmedDate) ->
                "Tanggal membaca harus berupa tanggal valid (YYYY-MM-DD)"
            trimmedDate > today -> "Tanggal membaca tidak boleh melebihi hari ini"
            startPage == null || startPage < 0 -> "Halaman awal wajib diisi (angka >= 0)"
            endPage == null || endPage < 0 -> "Halaman akhir wajib diisi (angka >= 0)"
            endPage < startPage -> "Halaman akhir tidak boleh lebih kecil dari halaman awal"
            totalBookPages != null && totalBookPages > 0 && endPage > totalBookPages ->
                "Halaman akhir tidak boleh melebihi total halaman buku ($totalBookPages)"
            durasiMenitText.trim().isNotEmpty() && (duration == null || duration !in 1..1440) ->
                "Durasi membaca harus antara 1 hingga 1440 menit (maksimal 24 jam)"
            else -> validateChronology(
                bookId = selectedBookId,
                excludeSessionId = sessionId,
                tanggalMembaca = trimmedDate,
                halamanAwal = startPage,
                halamanAkhir = endPage
            )
        }

        if (validationError != null) {
            errorMessage = validationError
            return
        }

        val request = ReadingSessionRequest(
            id_book = selectedBookId!!,
            tanggal_membaca = trimmedDate,
            halaman_awal = startPage!!,
            halaman_akhir = endPage!!,
            durasi_menit = duration
        )

        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null
            val result = if (sessionId == null) {
                repositoryTracker.createSession(request)
            } else {
                repositoryTracker.updateSession(sessionId, request)
            }

            result
                .onSuccess {
                    isSubmitting = false
                    feedbackMessage = if (sessionId == null) {
                        "Aktivitas membaca berhasil disimpan"
                    } else {
                        "Aktivitas membaca berhasil diperbarui"
                    }
                    loadSessions()
                    if (sessionId != null) {
                        loadSessionDetail(sessionId)
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    isSubmitting = false
                    errorMessage = err.message ?: "Gagal menyimpan aktivitas membaca"
                }
        }
    }

    fun deleteSession(idSession: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null
            repositoryTracker.deleteSession(idSession)
                .onSuccess { msg ->
                    isSubmitting = false
                    feedbackMessage = msg
                    loadSessions()
                    onSuccess()
                }
                .onFailure { err ->
                    isSubmitting = false
                    errorMessage = err.message ?: "Gagal menghapus aktivitas membaca"
                }
        }
    }

    fun clearMessages() {
        feedbackMessage = null
        errorMessage = null
    }

    fun resetSessionState() {
        listUiState = SessionListUiState.Loading
        detailUiState = SessionDetailUiState.Loading
        searchQuery = ""
        availableBooks = emptyList()
        selectedBookSessions = emptyList()
        isSubmitting = false
        clearMessages()
    }

    private fun validateChronology(
        bookId: Int,
        excludeSessionId: Int?,
        tanggalMembaca: String,
        halamanAwal: Int,
        halamanAkhir: Int
    ): String? {
        val otherSessions = selectedBookSessions.filter {
            it.id_book == bookId && it.id_session != excludeSessionId
        }
        for (other in otherSessions) {
            val isLaterInBook =
                (halamanAkhir > other.halaman_akhir && halamanAwal >= other.halaman_awal) ||
                    (halamanAwal >= other.halaman_akhir && halamanAkhir > other.halaman_awal)

            if (isLaterInBook && tanggalMembaca < other.tanggal_membaca) {
                return "Tanggal membaca tidak boleh lebih awal dari sesi halaman sebelumnya (${other.halaman_awal}–${other.halaman_akhir} pada ${other.tanggal_membaca})"
            }

            val isEarlierInBook =
                (halamanAkhir < other.halaman_akhir && halamanAwal <= other.halaman_awal) ||
                    (halamanAkhir <= other.halaman_awal && halamanAwal < other.halaman_akhir)

            if (isEarlierInBook && tanggalMembaca > other.tanggal_membaca) {
                return "Tanggal membaca tidak boleh lebih baru dari sesi halaman selanjutnya (${other.halaman_awal}–${other.halaman_akhir} pada ${other.tanggal_membaca})"
            }
        }
        return null
    }

    private fun isValidCalendarDate(dateStr: String): Boolean {
        return runCatching {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
            }
            val parsed = sdf.parse(dateStr) ?: return false
            sdf.format(parsed) == dateStr
        }.getOrDefault(false)
    }
}
