package com.tema.store.core.network

import com.google.gson.annotations.SerializedName

// ---- Data dari server (nama field mengikuti kolom tabel di PRD Bagian 7.1) ----

data class UserDto(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String,
    val role: String,
)

data class AuthDataDto(val token: String, val user: UserDto)

data class AddressDto(
    val id: Long,
    val recipient: String,
    val phone: String,
    @SerializedName("full_address") val fullAddress: String,
    val city: String,
    @SerializedName("postal_code") val postalCode: String,
)

data class CategoryDto(val id: Long, val name: String)

data class ProductDto(
    val id: Long,
    @SerializedName("category_id") val categoryId: Long,
    val name: String,
    @SerializedName("price_per_kg") val pricePerKg: Long,
    @SerializedName("stock_kg") val stockKg: Int,
    val description: String?,
    @SerializedName("image_url") val imageUrl: String?,
    val category: CategoryDto?,
)

data class CartItemDto(
    val id: Long,
    @SerializedName("product_id") val productId: Long,
    @SerializedName("quantity_kg") val quantityKg: Int,
    val subtotal: Long,
    val product: ProductDto,
)

data class CartDto(
    val items: List<CartItemDto>,
    @SerializedName("total_kg") val totalKg: Int,
    @SerializedName("total_price") val totalPrice: Long,
)

data class OrderItemDto(
    val id: Long,
    @SerializedName("product_id") val productId: Long?,
    @SerializedName("product_name") val productName: String,
    @SerializedName("price_per_kg") val pricePerKg: Long,
    @SerializedName("quantity_kg") val quantityKg: Int,
)

data class OrderUserDto(val id: Long, val name: String, val phone: String?)

data class OrderDto(
    val id: Long,
    @SerializedName("payment_method") val paymentMethod: String,
    @SerializedName("total_price") val totalPrice: Long,
    val status: String,
    val notes: String?,
    @SerializedName("payment_proof_url") val paymentProofUrl: String?,
    @SerializedName("created_at") val createdAt: String,
    val items: List<OrderItemDto> = emptyList(),
    val address: AddressDto? = null,
    val user: OrderUserDto? = null,
)

// ---- Body request ----

data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(val name: String, val email: String, val phone: String, val password: String)

data class ProfileRequest(
    val name: String,
    val email: String,
    val phone: String,
    @SerializedName("current_password") val currentPassword: String? = null,
    val password: String? = null,
)

data class AddressRequest(
    val recipient: String,
    val phone: String,
    @SerializedName("full_address") val fullAddress: String,
    val city: String,
    @SerializedName("postal_code") val postalCode: String,
)

data class AddToCartRequest(
    @SerializedName("product_id") val productId: Long,
    @SerializedName("quantity_kg") val quantityKg: Int,
)

data class QuantityRequest(@SerializedName("quantity_kg") val quantityKg: Int)

data class CheckoutRequest(
    @SerializedName("address_id") val addressId: Long,
    @SerializedName("payment_method") val paymentMethod: String,
    val notes: String?,
)

data class StatusRequest(val status: String)
