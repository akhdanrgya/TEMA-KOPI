package com.tema.store.core.network

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Query

/** Kontrak REST API (PRD Bagian 7.2). Nomor di komentar = nomor endpoint di PRD. */
interface ApiService {

    // ---- Modul Auth (Adan) ----
    @POST("register") suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<AuthDataDto>> // 1
    @POST("login") suspend fun login(@Body body: LoginRequest): Response<ApiResponse<AuthDataDto>> // 2
    @POST("logout") suspend fun logout(): Response<ApiResponse<Any>> // 3
    @GET("profile") suspend fun getProfile(): Response<ApiResponse<UserDto>> // 4
    @PUT("profile") suspend fun updateProfile(@Body body: ProfileRequest): Response<ApiResponse<UserDto>> // 5
    @GET("addresses") suspend fun getAddresses(): Response<ApiResponse<List<AddressDto>>> // 6
    @POST("addresses") suspend fun addAddress(@Body body: AddressRequest): Response<ApiResponse<AddressDto>> // 7
    @PUT("addresses/{id}") suspend fun updateAddress(@Path("id") id: Long, @Body body: AddressRequest): Response<ApiResponse<AddressDto>> // 8
    @DELETE("addresses/{id}") suspend fun deleteAddress(@Path("id") id: Long): Response<ApiResponse<Any>> // 9

    // ---- Modul Katalog (Rico) ----
    @GET("categories") suspend fun getCategories(): Response<ApiResponse<List<CategoryDto>>> // 10
    @GET("products") suspend fun getProducts(
        @Query("search") search: String?,
        @Query("category_id") categoryId: Long?,
        @Query("sort") sort: String?,
    ): Response<ApiResponse<List<ProductDto>>> // 11
    @GET("products/{id}") suspend fun getProduct(@Path("id") id: Long): Response<ApiResponse<ProductDto>> // 12

    @Multipart @POST("products")
    suspend fun createProduct(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part image: MultipartBody.Part?,
    ): Response<ApiResponse<ProductDto>> // 13

    /** Endpoint 14 (PUT). Dikirim sebagai POST + _method=PUT karena PHP tidak membaca multipart pada PUT. */
    @Multipart @POST("products/{id}")
    suspend fun updateProduct(
        @Path("id") id: Long,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part image: MultipartBody.Part?,
    ): Response<ApiResponse<ProductDto>> // 14

    @DELETE("products/{id}") suspend fun deleteProduct(@Path("id") id: Long): Response<ApiResponse<Any>> // 15

    // ---- Modul Keranjang (Rey) ----
    @GET("cart") suspend fun getCart(): Response<ApiResponse<CartDto>> // 16
    @POST("cart") suspend fun addToCart(@Body body: AddToCartRequest): Response<ApiResponse<CartDto>> // 17
    @PUT("cart/{productId}") suspend fun updateCartItem(@Path("productId") productId: Long, @Body body: QuantityRequest): Response<ApiResponse<CartDto>> // 18
    @DELETE("cart/{productId}") suspend fun deleteCartItem(@Path("productId") productId: Long): Response<ApiResponse<CartDto>> // 19
    @POST("checkout") suspend fun checkout(@Body body: CheckoutRequest): Response<ApiResponse<OrderDto>> // 20

    // ---- Modul Pesanan (Faiz) ----
    @GET("orders") suspend fun getOrders(): Response<ApiResponse<List<OrderDto>>> // 21
    @GET("orders/{id}") suspend fun getOrder(@Path("id") id: Long): Response<ApiResponse<OrderDto>> // 22
    @PUT("orders/{id}/cancel") suspend fun cancelOrder(@Path("id") id: Long): Response<ApiResponse<OrderDto>> // 23
    @Multipart @POST("orders/{id}/payment-proof")
    suspend fun uploadPaymentProof(@Path("id") id: Long, @Part image: MultipartBody.Part): Response<ApiResponse<OrderDto>> // 24
    @GET("admin/orders") suspend fun getAdminOrders(@Query("status") status: String?): Response<ApiResponse<List<OrderDto>>> // 25
    @PUT("admin/orders/{id}/status") suspend fun updateOrderStatus(@Path("id") id: Long, @Body body: StatusRequest): Response<ApiResponse<OrderDto>> // 26
}
