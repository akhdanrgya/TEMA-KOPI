package com.tema.store.module_auth.data

import com.tema.store.core.data.SessionStore
import com.tema.store.core.network.AddressDto
import com.tema.store.core.network.AddressRequest
import com.tema.store.core.network.ApiService
import com.tema.store.core.network.LoginRequest
import com.tema.store.core.network.ProfileRequest
import com.tema.store.core.network.RegisterRequest
import com.tema.store.core.network.UserDto
import com.tema.store.core.network.safeApiCall
import javax.inject.Inject

interface AuthRepository {
    suspend fun login(emailOrPhone: String, password: String): Result<UserDto>
    suspend fun register(request: RegisterRequest): Result<UserDto>
    suspend fun logout(): Result<Unit>
    suspend fun getProfile(): Result<UserDto>
    suspend fun updateProfile(request: ProfileRequest): Result<UserDto>
}

interface AddressRepository {
    suspend fun getAddresses(): Result<List<AddressDto>>
    suspend fun addAddress(request: AddressRequest): Result<AddressDto>
    suspend fun updateAddress(id: Long, request: AddressRequest): Result<AddressDto>
    suspend fun deleteAddress(id: Long): Result<Unit>
}

/** Implementasi M2: memanggil web service lewat Retrofit, lalu menyimpan token ke DataStore. */
class RemoteAuthRepository @Inject constructor(
    private val api: ApiService,
    private val sessionStore: SessionStore,
) : AuthRepository {

    override suspend fun login(emailOrPhone: String, password: String): Result<UserDto> =
        safeApiCall { api.login(LoginRequest(emailOrPhone.trim(), password)) }.onSuccess {
            sessionStore.save(it.token, it.user.name, it.user.role)
        }.map { it.user }

    override suspend fun register(request: RegisterRequest): Result<UserDto> =
        safeApiCall { api.register(request) }.onSuccess {
            sessionStore.save(it.token, it.user.name, it.user.role)
        }.map { it.user }

    override suspend fun logout(): Result<Unit> {
        // Sesi lokal tetap dihapus walaupun server tidak terjangkau.
        val result = safeApiCall { api.logout() }
        sessionStore.clear()
        return result.map { }
    }

    override suspend fun getProfile(): Result<UserDto> = safeApiCall { api.getProfile() }

    override suspend fun updateProfile(request: ProfileRequest): Result<UserDto> =
        safeApiCall { api.updateProfile(request) }.onSuccess { sessionStore.updateName(it.name) }
}

class RemoteAddressRepository @Inject constructor(private val api: ApiService) : AddressRepository {
    override suspend fun getAddresses() = safeApiCall { api.getAddresses() }
    override suspend fun addAddress(request: AddressRequest) = safeApiCall { api.addAddress(request) }
    override suspend fun updateAddress(id: Long, request: AddressRequest) = safeApiCall { api.updateAddress(id, request) }
    override suspend fun deleteAddress(id: Long) = safeApiCall { api.deleteAddress(id) }.map { }
}
