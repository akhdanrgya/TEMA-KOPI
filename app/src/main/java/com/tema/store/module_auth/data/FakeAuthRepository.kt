package com.tema.store.module_auth.data

import com.tema.store.core.data.SessionStore
import com.tema.store.core.network.AddressDto
import com.tema.store.core.network.AddressRequest
import com.tema.store.core.network.ApiException
import com.tema.store.core.network.ProfileRequest
import com.tema.store.core.network.RegisterRequest
import com.tema.store.core.network.UserDto
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * Implementasi M1 (tanpa server): data disimpan di memori.
 * Untuk memakainya, ganti binding di AuthModule dari Remote ke Fake.
 */
class FakeAuthRepository @Inject constructor(private val sessionStore: SessionStore) : AuthRepository {
    private val users = mutableListOf(
        UserDto(1, "Admin TEMA", "admin@tema.id", "087779339021", "ADMIN") to "admin12345",
        UserDto(2, "Rico Roastery", "roastery@tema.id", "081234567890", "BUYER") to "password123",
    )
    private var current: UserDto? = null

    override suspend fun login(emailOrPhone: String, password: String): Result<UserDto> {
        delay(400)
        val match = users.firstOrNull { (u, p) -> (u.email == emailOrPhone || u.phone == emailOrPhone) && p == password }
            ?: return Result.failure(ApiException("Email/nomor HP atau kata sandi salah", 401))
        current = match.first
        sessionStore.save("fake-token-${match.first.id}", match.first.name, match.first.role)
        return Result.success(match.first)
    }

    override suspend fun register(request: RegisterRequest): Result<UserDto> {
        delay(400)
        if (users.any { it.first.email == request.email }) {
            return Result.failure(ApiException("Email sudah terdaftar", 422, mapOf("email" to "Email sudah terdaftar")))
        }
        val user = UserDto(users.size + 1L, request.name, request.email, request.phone, "BUYER")
        users += user to request.password
        current = user
        sessionStore.save("fake-token-${user.id}", user.name, user.role)
        return Result.success(user)
    }

    override suspend fun logout(): Result<Unit> {
        current = null
        sessionStore.clear()
        return Result.success(Unit)
    }

    override suspend fun getProfile(): Result<UserDto> =
        current?.let { Result.success(it) } ?: Result.failure(ApiException("Belum login", 401))

    override suspend fun updateProfile(request: ProfileRequest): Result<UserDto> {
        val user = current ?: return Result.failure(ApiException("Belum login", 401))
        current = user.copy(name = request.name, email = request.email, phone = request.phone)
        return Result.success(current!!)
    }
}

class FakeAddressRepository @Inject constructor() : AddressRepository {
    private val addresses = mutableListOf(
        AddressDto(1, "Rico Roastery", "081234567890", "Jl. Kopi Nusantara No. 18, Coblong", "Kota Bandung", "40115"),
    )

    override suspend fun getAddresses() = Result.success(addresses.toList())

    override suspend fun addAddress(request: AddressRequest): Result<AddressDto> {
        val address = request.toDto((addresses.maxOfOrNull { it.id } ?: 0) + 1)
        addresses += address
        return Result.success(address)
    }

    override suspend fun updateAddress(id: Long, request: AddressRequest): Result<AddressDto> {
        val index = addresses.indexOfFirst { it.id == id }
        if (index < 0) return Result.failure(ApiException("Data tidak ditemukan", 404))
        addresses[index] = request.toDto(id)
        return Result.success(addresses[index])
    }

    override suspend fun deleteAddress(id: Long): Result<Unit> {
        addresses.removeAll { it.id == id }
        return Result.success(Unit)
    }

    private fun AddressRequest.toDto(id: Long) = AddressDto(id, recipient, phone, fullAddress, city, postalCode)
}
