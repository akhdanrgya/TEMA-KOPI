package com.tema.store.core.network

/** Bentuk respons seragam dari web service (PRD Bagian 7.4). */
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T?,
    val errors: Map<String, List<String>>?,
)

/**
 * Error dari API yang sudah dirapikan untuk ViewModel.
 * [fieldErrors] berisi pesan validasi 422 per field, misalnya "email" -> "Email sudah terdaftar".
 */
class ApiException(
    override val message: String,
    val code: Int = 0,
    val fieldErrors: Map<String, String> = emptyMap(),
) : Exception(message)
