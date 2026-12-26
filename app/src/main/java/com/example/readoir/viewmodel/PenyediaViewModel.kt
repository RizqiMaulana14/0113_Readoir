package com.example.readoir.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.readoir.repositori.AplikasiReadoir

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(
                aplikasiReadoir().container.repositoryAuth
            )
        }
        initializer {
            CategoryViewModel(
                aplikasiReadoir().container.repositoryCategory
            )
        }
        initializer {
            LibraryViewModel(
                aplikasiReadoir().container.repositoryBook,
                aplikasiReadoir().container.repositoryCategory
            )
        }
        initializer {
            TrackerViewModel(
                aplikasiReadoir().container.repositoryTracker,
                aplikasiReadoir().container.repositoryBook
            )
        }
        initializer {
            ReviewViewModel(
                aplikasiReadoir().container.repositoryReview
            )
        }
        initializer {
            JournalViewModel(
                aplikasiReadoir().container.repositoryJournal,
                aplikasiReadoir().container.repositoryBook
            )
        }
        initializer {
            StatisticsViewModel(
                aplikasiReadoir().container.repositoryStatistics,
                aplikasiReadoir().container.repositoryBook
            )
        }
    }
}

fun CreationExtras.aplikasiReadoir(): AplikasiReadoir =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiReadoir)
