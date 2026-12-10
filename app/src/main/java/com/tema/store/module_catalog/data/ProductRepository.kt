package com.tema.store.module_catalog.data

import android.content.Context
import android.net.Uri
import com.tema.store.core.data.CartCounter
import com.tema.store.core.network.AddToCartRequest
import com.tema.store.core.network.ApiService
import com.tema.store.core.network.CategoryDto
import com.tema.store.core.network.ProductDto
import com.tema.store.core.network.imagePart
import com.tema.store.core.network.safeApiCall
import com.tema.store.core.network.toTextPart
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Data form admin produk. */
data class ProductInput(
    val categoryId: Long,
    val name: String,
    val pricePerKg: Long,
    val stockKg: Int,
    val description: String,
)

interface ProductRepository {
    suspend fun getCategories(): Result<List<CategoryDto>>
    /** [sort]: null, "price_asc", atau "price_desc" (CAT-07). */
    suspend fun getProducts(search: String?, categoryId: Long?, sort: String?): Result<List<ProductDto>>
    suspend fun getProduct(id: Long): Result<ProductDto>
    suspend fun addToCart(productId: Long, quantityKg: Int): Result<Unit>
    suspend fun createProduct(input: ProductInput, image: Uri?): Result<ProductDto>
    suspend fun updateProduct(id: Long, input: ProductInput, image: Uri?): Result<ProductDto>
    suspend fun deleteProduct(id: Long): Result<Unit>
}

class RemoteProductRepository @Inject constructor(
    private val api: ApiService,
    private val cartCounter: CartCounter,
    @ApplicationContext private val context: Context,
) : ProductRepository {

    override suspend fun getCategories() = safeApiCall { api.getCategories() }

    override suspend fun getProducts(search: String?, categoryId: Long?, sort: String?) =
        safeApiCall { api.getProducts(search?.takeIf { it.isNotBlank() }, categoryId, sort) }

    override suspend fun getProduct(id: Long) = safeApiCall { api.getProduct(id) }

    override suspend fun addToCart(productId: Long, quantityKg: Int): Result<Unit> =
        safeApiCall { api.addToCart(AddToCartRequest(productId, quantityKg)) }
            .onSuccess { cartCounter.set(it.items.size) }
            .map { }

    override suspend fun createProduct(input: ProductInput, image: Uri?) =
        safeApiCall { api.createProduct(input.toParts(), image?.let { context.imagePart(it) }) }

    override suspend fun updateProduct(id: Long, input: ProductInput, image: Uri?) =
        safeApiCall { api.updateProduct(id, input.toParts() + ("_method" to "PUT".toTextPart()), image?.let { context.imagePart(it) }) }

    override suspend fun deleteProduct(id: Long) = safeApiCall { api.deleteProduct(id) }.map { }

    private fun ProductInput.toParts() = mapOf(
        "category_id" to categoryId.toString().toTextPart(),
        "name" to name.toTextPart(),
        "price_per_kg" to pricePerKg.toString().toTextPart(),
        "stock_kg" to stockKg.toString().toTextPart(),
        "description" to description.toTextPart(),
    )
}

/** Implementasi M1: 4 produk TEMA di memori. */
class FakeProductRepository @Inject constructor() : ProductRepository {
    private val categories = listOf(
        CategoryDto(1, "Natural"), CategoryDto(2, "Anaerob"), CategoryDto(3, "Fully Washed"), CategoryDto(4, "Semi Washed"),
    )
    private val products = mutableListOf(
        ProductDto(1, 1, "Arabica Natural Klasik", 180000, 50, "Berry dan cacao.", null, categories[0]),
        ProductDto(2, 2, "Arabica Anaerob", 200000, 42, "Fermentasi 72 jam, winey.", null, categories[1]),
        ProductDto(3, 3, "Arabica Fully Washed", 160000, 60, "Citrus dan floral.", null, categories[2]),
        ProductDto(4, 4, "Arabica Semi Washed", 155000, 55, "Herbal dan rempah.", null, categories[3]),
    )

    override suspend fun getCategories() = Result.success(categories)

    override suspend fun getProducts(search: String?, categoryId: Long?, sort: String?): Result<List<ProductDto>> {
        var list = products.filter {
            (search.isNullOrBlank() || it.name.contains(search, ignoreCase = true)) &&
                (categoryId == null || it.categoryId == categoryId)
        }
        list = when (sort) {
            "price_asc" -> list.sortedBy { it.pricePerKg }
            "price_desc" -> list.sortedByDescending { it.pricePerKg }
            else -> list
        }
        return Result.success(list)
    }

    override suspend fun getProduct(id: Long) =
        products.firstOrNull { it.id == id }?.let { Result.success(it) }
            ?: Result.failure(com.tema.store.core.network.ApiException("Data tidak ditemukan", 404))

    override suspend fun addToCart(productId: Long, quantityKg: Int) = Result.success(Unit)

    override suspend fun createProduct(input: ProductInput, image: Uri?): Result<ProductDto> {
        val p = input.toDto((products.maxOf { it.id }) + 1)
        products += p
        return Result.success(p)
    }

    override suspend fun updateProduct(id: Long, input: ProductInput, image: Uri?): Result<ProductDto> {
        val p = input.toDto(id)
        products.replaceAll { if (it.id == id) p else it }
        return Result.success(p)
    }

    override suspend fun deleteProduct(id: Long): Result<Unit> {
        products.removeAll { it.id == id }
        return Result.success(Unit)
    }

    private fun ProductInput.toDto(id: Long) =
        ProductDto(id, categoryId, name, pricePerKg, stockKg, description, null, categories.firstOrNull { it.id == categoryId })
}
