package com.tema.store.module_order.data

import android.content.Context
import android.net.Uri
import com.tema.store.core.network.AddressDto
import com.tema.store.core.network.ApiException
import com.tema.store.core.network.ApiService
import com.tema.store.core.network.OrderDto
import com.tema.store.core.network.OrderItemDto
import com.tema.store.core.network.StatusRequest
import com.tema.store.core.network.imagePart
import com.tema.store.core.network.safeApiCall
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Urutan status normal dan transisi yang boleh dilakukan admin (sama dengan Order::TRANSITIONS di server). */
object OrderStatus {
    val FLOW = listOf("PENDING", "PAID", "PROCESSING", "SHIPPED", "DONE")
    val ALL = FLOW + "CANCELLED"
    val TRANSITIONS = mapOf(
        "PENDING" to listOf("PAID", "CANCELLED"),
        "PAID" to listOf("PROCESSING", "CANCELLED"),
        "PROCESSING" to listOf("SHIPPED"),
        "SHIPPED" to listOf("DONE"),
    )

    fun nextFor(status: String): List<String> = TRANSITIONS[status].orEmpty()
}

interface OrderRepository {
    suspend fun getOrders(): Result<List<OrderDto>>
    suspend fun getOrder(id: Long): Result<OrderDto>
    suspend fun cancelOrder(id: Long): Result<OrderDto>
    suspend fun uploadPaymentProof(id: Long, image: Uri): Result<OrderDto>
    suspend fun getAdminOrders(status: String?): Result<List<OrderDto>>
    suspend fun updateStatus(id: Long, status: String): Result<OrderDto>
}

class RemoteOrderRepository @Inject constructor(
    private val api: ApiService,
    @ApplicationContext private val context: Context,
) : OrderRepository {
    override suspend fun getOrders() = safeApiCall { api.getOrders() }
    override suspend fun getOrder(id: Long) = safeApiCall { api.getOrder(id) }
    override suspend fun cancelOrder(id: Long) = safeApiCall { api.cancelOrder(id) }
    override suspend fun uploadPaymentProof(id: Long, image: Uri) =
        safeApiCall { api.uploadPaymentProof(id, context.imagePart(image)) }
    override suspend fun getAdminOrders(status: String?) = safeApiCall { api.getAdminOrders(status) }
    override suspend fun updateStatus(id: Long, status: String) = safeApiCall { api.updateOrderStatus(id, StatusRequest(status)) }
}

/** Implementasi M1: pesanan dummy di memori. */
class FakeOrderRepository @Inject constructor() : OrderRepository {
    private val address = AddressDto(1, "Rico Roastery", "081234567890", "Jl. Kopi Nusantara No. 18", "Kota Bandung", "40115")
    private val orders = mutableListOf(
        OrderDto(3, "TRANSFER", 380000, "PROCESSING", null, null, "2026-11-30T14:45:00Z",
            listOf(OrderItemDto(1, 2, "Arabica Anaerob", 200000, 1), OrderItemDto(2, 1, "Arabica Natural Klasik", 180000, 1)), address),
        OrderDto(2, "COD", 320000, "SHIPPED", null, null, "2026-11-18T07:20:00Z",
            listOf(OrderItemDto(3, 3, "Arabica Fully Washed", 160000, 2)), address),
        OrderDto(1, "TRANSFER", 155000, "DONE", null, null, "2026-11-04T02:12:00Z",
            listOf(OrderItemDto(4, 4, "Arabica Semi Washed", 155000, 1)), address),
    )

    override suspend fun getOrders() = Result.success(orders.toList())
    override suspend fun getOrder(id: Long) = find(id)
    override suspend fun cancelOrder(id: Long) = change(id) { it.copy(status = "CANCELLED") }
    override suspend fun uploadPaymentProof(id: Long, image: Uri) = change(id) { it.copy(paymentProofUrl = image.toString()) }
    override suspend fun getAdminOrders(status: String?) = Result.success(orders.filter { status == null || it.status == status })
    override suspend fun updateStatus(id: Long, status: String) = change(id) { it.copy(status = status) }

    private fun find(id: Long) = orders.firstOrNull { it.id == id }?.let { Result.success(it) }
        ?: Result.failure(ApiException("Data tidak ditemukan", 404))

    private fun change(id: Long, block: (OrderDto) -> OrderDto): Result<OrderDto> = find(id).map { old ->
        block(old).also { new -> orders[orders.indexOf(old)] = new }
    }
}
