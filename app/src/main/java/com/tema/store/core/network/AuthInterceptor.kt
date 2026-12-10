package com.tema.store.core.network

import com.tema.store.core.data.SessionStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Menambahkan header "Authorization: Bearer <token>" ke setiap request.
 * Jika server membalas 401 (token dicabut/kedaluwarsa), sesi dihapus sehingga
 * aplikasi otomatis kembali ke layar login.
 */
@Singleton
class AuthInterceptor @Inject constructor(private val sessionStore: SessionStore) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        // OkHttp berjalan di thread latar, jadi runBlocking di sini aman.
        val token = runBlocking { sessionStore.session.first()?.token }
        val request = chain.request().newBuilder()
            .header("Accept", "application/json")
            .apply { if (token != null) header("Authorization", "Bearer $token") }
            .build()

        val response = chain.proceed(request)
        if (response.code == 401 && token != null) {
            runBlocking { sessionStore.clear() }
        }
        return response
    }
}
