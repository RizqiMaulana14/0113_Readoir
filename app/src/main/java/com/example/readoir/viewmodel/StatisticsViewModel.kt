package com.example.readoir.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readoir.modeldata.BookItem
import com.example.readoir.modeldata.StatisticsData
import com.example.readoir.repositori.RepositoryBook
import com.example.readoir.repositori.RepositoryStatistics
import kotlinx.coroutines.launch

sealed interface StatisticsUiState {
    data object Loading : StatisticsUiState
    data class Success(val data: StatisticsData) : StatisticsUiState
    data class Error(val message: String) : StatisticsUiState
}

data class PeriodFilterOption(
    val code: String,
    val label: String
)

class StatisticsViewModel(
    private val repositoryStatistics: RepositoryStatistics,
    private val repositoryBook: RepositoryBook
) : ViewModel() {

    companion object {
        val PERIOD_OPTIONS = listOf(
            PeriodFilterOption("week", "Minggu Ini"),
            PeriodFilterOption("month", "Bulan Ini"),
            PeriodFilterOption("year", "Tahun Ini"),
            PeriodFilterOption("all", "Semua Waktu")
        )
    }

    var uiState: StatisticsUiState by mutableStateOf(StatisticsUiState.Loading)
        private set

    var selectedPeriod by mutableStateOf("all")
        private set

    var homeSummary by mutableStateOf<StatisticsData?>(null)
        private set

    var currentlyReadingBooks by mutableStateOf<List<BookItem>>(emptyList())
        private set

    fun onPeriodSelected(periodCode: String) {
        selectedPeriod = periodCode
        loadStatistics(periodCode)
    }

    fun loadStatistics(periodCode: String = selectedPeriod) {
        viewModelScope.launch {
            uiState = StatisticsUiState.Loading
            repositoryStatistics.getStatistics(periodCode)
                .onSuccess { data ->
                    uiState = StatisticsUiState.Success(data)
                }
                .onFailure { err ->
                    uiState = StatisticsUiState.Error(
                        err.message ?: "Gagal memuat data statistik"
                    )
                }
        }
    }

    fun loadHomeDashboard() {
        viewModelScope.launch {
            repositoryStatistics.getStatistics("all")
                .onSuccess { data ->
                    homeSummary = data
                }
            repositoryBook.getBooks(status = "Currently Reading")
                .onSuccess { list ->
                    currentlyReadingBooks = list
                }
        }
    }

    fun resetSessionState() {
        uiState = StatisticsUiState.Loading
        selectedPeriod = "all"
        homeSummary = null
        currentlyReadingBooks = emptyList()
    }
}
