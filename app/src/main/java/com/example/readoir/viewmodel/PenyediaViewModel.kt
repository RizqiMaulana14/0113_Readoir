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
    }
}

fun CreationExtras.aplikasiReadoir(): AplikasiReadoir =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiReadoir)
