package com.tema.store.module_auth.data

/**
 * Validasi input di sisi Android (AUTH-03). Mengembalikan pesan error, atau null jika valid.
 * Aturannya sama dengan validasi server di AuthController/AddressController.
 */
object AuthValidator {
    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val PHONE = Regex("^(\\+62|62|0)8[0-9]{7,12}$")

    fun required(value: String, label: String): String? =
        if (value.isBlank()) "$label wajib diisi" else null

    fun email(value: String): String? = when {
        value.isBlank() -> "Email wajib diisi"
        !EMAIL.matches(value.trim()) -> "Format email tidak valid"
        else -> null
    }

    fun phone(value: String): String? = when {
        value.isBlank() -> "Nomor HP wajib diisi"
        !PHONE.matches(value.trim()) -> "Format nomor HP tidak valid (contoh 081234567890)"
        else -> null
    }

    fun password(value: String): String? = when {
        value.isBlank() -> "Kata sandi wajib diisi"
        value.length < 8 -> "Kata sandi minimal 8 karakter"
        else -> null
    }

    fun postalCode(value: String): String? = when {
        value.isBlank() -> "Kode pos wajib diisi"
        !Regex("^[0-9]{5}$").matches(value.trim()) -> "Kode pos harus 5 digit"
        else -> null
    }
}
