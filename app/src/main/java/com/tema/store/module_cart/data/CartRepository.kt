package com.tema.store.module_cart.data

import com.tema.store.core.data.CartCounter
import com.tema.store.core.network.AddressDto
import com.tema.store.core.network.ApiException
import com.tema.store.core.network.ApiService
import com.tema.store.core.network.CartDto
import com.tema.store.core.network.CartItemDto
import com.tema.store.core.network.CategoryDto
import com.tema.store.core.network.CheckoutRequest
import com.tema.store.core.network.OrderDto
import com.tema.store.core.network.OrderItemDto
import com.tema.store.core.network.ProductDto
import com.tema.store.core.network.QuantityRequest
import com.tema.store.core.network.safeApiCall
import javax.inject.Inject

interface CartRepository {
    suspend fun getCart(): Result<CartDto>
    suspend fun updateQuantity(productId: Long, quantityKg: Int): Result<CartDto>
    suspend fun removeItem(productId: Long): Result<CartDto>
    suspend fun getAddresses(): Result<List<AddressDto>>
    /** [paymentMethod]: "TRANSFER" atau "COD". */
    suspend fun checkout(addressId: Long, paymentMethod: String, notes: String?): Result<OrderDto>
    suspend fun getOrder(orderId: Long): Result<OrderDto>
}

class RemoteCartRepository @Inject constructor(
    private val api: ApiService,
    private val cartCounter: CartCounter,
) : CartRepository {

    private fun Result<CartDto>.track() = onSuccess { cartCounter.set(it.items.size) }

    override suspend fun getCart() = safeApiCall { api.getCart() }.track()
    override suspend fun updateQuantity(productId: Long, quantityKg: Int) =
        safeApiCall { api.updateCartItem(productId, QuantityRequest(quantityKg)) }.track()
    override suspend fun removeItem(productId: Long) = safeApiCall { api.deleteCartItem(productId) }.track()
    override suspend fun getAddresses() = safeApiCall { api.getAddresses() }

    override suspend fun checkout(addressId: Long, paymentMethod: String, notes: String?) =
        safeApiCall { api.checkout(CheckoutRequest(addressId, paymentMethod, notes?.takeIf { it.isNotBlank() })) }
            .onSuccess { cartCounter.set(0) }

    override suspend fun getOrder(orderId: Long) = safeApiCall { api.getOrder(orderId) }
}

/** Implementasi M1: keranjang di memori dengan data produk dan alamat palsu. */
class FakeCartRepository @Inject constructor() : CartRepository {
    private val anaerob = ProductDto(2, 2, "Arabica Anaerob", 200000, 42, null, null, CategoryDto(2, "Anaerob"))
    private val natural = ProductDto(1, 1, "Arabica Natural Klasik", 180000, 50, null, null, CategoryDto(1, "Natural"))
    private val items = mutableListOf(anaerob to 1, natural to 1)
    private val orders = mutableListOf<OrderDto>()
    private val address = AddressDto(1, "Rico Roastery", "081234567890", "Jl. Kopi Nusantara No. 18", "Kota Bandung", "40115")

    private fun summary() = CartDto(
        items.mapIndexed { i, (p, q) -> CartItemDto(i + 1L, p.id, q, p.pricePerKg * q, p) },
        items.sumOf { it.second },
        items.sumOf { it.first.pricePerKg * it.second },
    )

    override suspend fun getCart() = Result.success(summary())

    override suspend fun updateQuantity(productId: Long, quantityKg: Int): Result<CartDto> {
        items.replaceAll { if (it.first.id == productId) it.first to quantityKg else it }
        return Result.success(summary())
    }

    override suspend fun removeItem(productId: Long): Result<CartDto> {
        items.removeAll { it.first.id == productId }
        return Result.success(summary())
    }

    override suspend fun getAddresses() = Result.success(listOf(address))

    override suspend fun checkout(addressId: Long, paymentMethod: String, notes: String?): Result<OrderDto> {
        if (items.isEmpty()) return Result.failure(ApiException("Keranjang masih kosong", 422))
        val order = OrderDto(
            orders.size + 1L, paymentMethod, summary().totalPrice, "PENDING", notes, null, "2026-12-01T10:00:00Z",
            items.mapIndexed { i, (p, q) -> OrderItemDto(i + 1L, p.id, p.name, p.pricePerKg, q) }, address,
        )
        orders += order
        items.clear()
        return Result.success(order)
    }

    override suspend fun getOrder(orderId: Long) =
        orders.firstOrNull { it.id == orderId }?.let { Result.success(it) }
            ?: Result.failure(ApiException("Data tidak ditemukan", 404))
}
