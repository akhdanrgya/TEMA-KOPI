package com.tema.store.core.network

import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException

private val gson = Gson()

/**
 * Menjalankan panggilan Retrofit dan mengubah hasilnya menjadi [Result]:
 * - sukses -> isi field "data"
 * - gagal HTTP (401/403/404/422/500) -> [ApiException] berisi pesan server dan error per field
 * - tidak ada koneksi -> [ApiException] dengan pesan yang ramah
 */
suspend fun <T> safeApiCall(call: suspend () -> Response<ApiResponse<T>>): Result<T> = try {
    val response = call()
    val body = response.body()
    if (response.isSuccessful && body != null && body.success) {
        @Suppress("UNCHECKED_CAST")
        Result.success(body.data as T)
    } else {
        val error = body ?: response.errorBody()?.string()?.let {
            runCatching { gson.fromJson(it, ApiResponse::class.java) }.getOrNull()
        }
        val fieldErrors = error?.errors.orEmpty().mapValues { it.value.firstOrNull().orEmpty() }
        val message = fieldErrors.values.firstOrNull { it.isNotBlank() }
            ?.takeIf { response.code() == 422 }
            ?: error?.message
            ?: "Terjadi kesalahan (${response.code()})"
        Result.failure(ApiException(message, response.code(), fieldErrors))
    }
} catch (e: IOException) {
    Result.failure(ApiException("Tidak dapat terhubung ke server. Pastikan server lokal menyala."))
}
