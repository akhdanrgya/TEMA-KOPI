package com.tema.store.core.ui

/** State UI standar untuk setiap ViewModel (PRD Bagian 7.5). */
sealed class UiState<out T> {
    /** Belum ada aksi (dipakai untuk tombol submit form). */
    data object Idle : UiState<Nothing>()
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
