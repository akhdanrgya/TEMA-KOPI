package com.tema.store.module_catalog.ui

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tema.store.core.network.ApiException
import com.tema.store.core.network.CategoryDto
import com.tema.store.core.network.ProductDto
import com.tema.store.core.ui.UiState
import com.tema.store.module_catalog.data.ProductInput
import com.tema.store.module_catalog.data.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private fun Throwable.userMessage() = message ?: "Terjadi kesalahan"

// ---------------- Katalog (CAT-01, CAT-02, CAT-03, CAT-07) ----------------

data class CatalogFilter(val search: String = "", val categoryId: Long? = null, val sort: String? = null)

@OptIn(FlowPreview::class)
@HiltViewModel
class CatalogViewModel @Inject constructor(private val repository: ProductRepository) : ViewModel() {
    private val _categories = MutableStateFlow<List<CategoryDto>>(emptyList())
    val categories: StateFlow<List<CategoryDto>> = _categories.asStateFlow()

    private val _filter = MutableStateFlow(CatalogFilter())
    val filter: StateFlow<CatalogFilter> = _filter.asStateFlow()

    private val _products = MutableStateFlow<UiState<List<ProductDto>>>(UiState.Loading)
    val products: StateFlow<UiState<List<ProductDto>>> = _products.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val reload = MutableStateFlow(0)

    init {
        loadCategories()
        viewModelScope.launch {
            // debounce: pencarian baru dikirim 400 ms setelah pengguna berhenti mengetik.
            combine(_filter.debounce(400), reload) { f, _ -> f }.collectLatest { f ->
                if (_products.value !is UiState.Success) _products.value = UiState.Loading
                repository.getProducts(f.search, f.categoryId, f.sort)
                    .onSuccess { _products.value = UiState.Success(it) }
                    .onFailure { _products.value = UiState.Error(it.userMessage()) }
            }
        }
    }

    private fun loadCategories() = viewModelScope.launch {
        repository.getCategories().onSuccess { _categories.value = it }
    }

    fun onSearchChange(value: String) = _filter.update { it.copy(search = value) }
    fun onCategorySelect(id: Long?) = _filter.update { it.copy(categoryId = id) }
    fun onSortChange(sort: String?) = _filter.update { it.copy(sort = sort) }

    fun retry() {
        _products.value = UiState.Loading
        if (_categories.value.isEmpty()) loadCategories()
        reload.value++
    }

    /** Dipanggil saat layar katalog tampil lagi, supaya stok ikut terbaru setelah checkout. */
    fun refresh() {
        if (_products.value is UiState.Success) reload.value++
    }

    /** Tombol "+" di kartu produk: tambah 1 kg ke keranjang. */
    fun quickAdd(product: ProductDto) = viewModelScope.launch {
        repository.addToCart(product.id, 1)
            .onSuccess { _message.value = "${product.name} (1 kg) masuk keranjang" }
            .onFailure { _message.value = it.userMessage() }
    }

    fun consumeMessage() {
        _message.value = null
    }
}

// ---------------- Detail produk (CAT-04) ----------------

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val repository: ProductRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val productId: Long = checkNotNull(savedStateHandle["productId"])

    private val _product = MutableStateFlow<UiState<ProductDto>>(UiState.Loading)
    val product: StateFlow<UiState<ProductDto>> = _product.asStateFlow()

    private val _quantity = MutableStateFlow(1)
    val quantity: StateFlow<Int> = _quantity.asStateFlow()

    private val _addState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val addState: StateFlow<UiState<String>> = _addState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _product.value = UiState.Loading
        viewModelScope.launch {
            repository.getProduct(productId)
                .onSuccess { _product.value = UiState.Success(it) }
                .onFailure { _product.value = UiState.Error(it.userMessage()) }
        }
    }

    private val stock get() = (_product.value as? UiState.Success)?.data?.stockKg ?: Int.MAX_VALUE

    /** Jumlah minimal 1 kg dan tidak boleh melebihi stok. */
    fun setQuantity(value: Int) {
        _quantity.value = value.coerceIn(1, maxOf(1, stock))
    }

    fun increment() = setQuantity(_quantity.value + 1)
    fun decrement() = setQuantity(_quantity.value - 1)

    fun addToCart() {
        val product = (_product.value as? UiState.Success)?.data ?: return
        if (product.stockKg < 1) {
            _addState.value = UiState.Error("Stok habis")
            return
        }
        _addState.value = UiState.Loading
        viewModelScope.launch {
            repository.addToCart(product.id, _quantity.value)
                .onSuccess { _addState.value = UiState.Success("${product.name} (${_quantity.value} kg) masuk keranjang") }
                .onFailure { _addState.value = UiState.Error(it.userMessage()) }
        }
    }

    fun consumeAddState() {
        _addState.value = UiState.Idle
    }
}

// ---------------- Admin: daftar produk (CAT-05) ----------------

@HiltViewModel
class AdminProductListViewModel @Inject constructor(private val repository: ProductRepository) : ViewModel() {
    private val _products = MutableStateFlow<UiState<List<ProductDto>>>(UiState.Loading)
    val products: StateFlow<UiState<List<ProductDto>>> = _products.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun load() {
        if (_products.value !is UiState.Success) _products.value = UiState.Loading
        viewModelScope.launch {
            repository.getProducts(null, null, null)
                .onSuccess { _products.value = UiState.Success(it) }
                .onFailure { _products.value = UiState.Error(it.userMessage()) }
        }
    }

    fun delete(product: ProductDto) = viewModelScope.launch {
        repository.deleteProduct(product.id)
            .onSuccess {
                _message.value = "${product.name} dihapus"
                load()
            }
            .onFailure { _message.value = it.userMessage() }
    }

    fun consumeMessage() {
        _message.value = null
    }
}

// ---------------- Admin: form produk (CAT-05) ----------------

data class ProductForm(
    val categoryId: Long? = null,
    val name: String = "",
    val price: String = "",
    val stock: String = "",
    val description: String = "",
    val imageUri: Uri? = null,
    val existingImageUrl: String? = null,
    val errors: Map<String, String> = emptyMap(),
)

@HiltViewModel
class AdminProductFormViewModel @Inject constructor(
    private val repository: ProductRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    val productId: Long = savedStateHandle.get<Long>("productId") ?: -1L
    val isEdit get() = productId > 0

    private val _categories = MutableStateFlow<List<CategoryDto>>(emptyList())
    val categories: StateFlow<List<CategoryDto>> = _categories.asStateFlow()

    private val _form = MutableStateFlow(ProductForm())
    val form: StateFlow<ProductForm> = _form.asStateFlow()

    private val _state = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val state: StateFlow<UiState<Unit>> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getCategories().onSuccess { _categories.value = it }
            if (isEdit) {
                repository.getProduct(productId).onSuccess { p ->
                    _form.value = ProductForm(p.categoryId, p.name, p.pricePerKg.toString(), p.stockKg.toString(), p.description.orEmpty(), existingImageUrl = p.imageUrl)
                }
            }
        }
    }

    fun onChange(field: String, value: String) = _form.update {
        when (field) {
            "name" -> it.copy(name = value)
            "price_per_kg" -> it.copy(price = value.filter(Char::isDigit).take(9))
            "stock_kg" -> it.copy(stock = value.filter(Char::isDigit).take(6))
            else -> it.copy(description = value)
        }.copy(errors = it.errors - field)
    }

    fun onCategoryChange(id: Long) = _form.update { it.copy(categoryId = id, errors = it.errors - "category_id") }
    fun onImagePicked(uri: Uri?) = _form.update { it.copy(imageUri = uri ?: it.imageUri, errors = it.errors - "image") }

    fun save() {
        val f = _form.value
        val price = f.price.toLongOrNull()
        val stock = f.stock.toIntOrNull()
        val errors = buildMap {
            if (f.categoryId == null) put("category_id", "Pilih jenis proses")
            if (f.name.isBlank()) put("name", "Nama produk wajib diisi")
            if (price == null || price < 1000) put("price_per_kg", "Harga minimal Rp1.000")
            if (stock == null) put("stock_kg", "Stok wajib diisi")
        }
        if (errors.isNotEmpty()) {
            _form.update { it.copy(errors = errors) }
            return
        }
        val input = ProductInput(f.categoryId!!, f.name.trim(), price!!, stock!!, f.description.trim())
        _state.value = UiState.Loading
        viewModelScope.launch {
            val result = if (isEdit) repository.updateProduct(productId, input, f.imageUri)
            else repository.createProduct(input, f.imageUri)
            result
                .onSuccess { _state.value = UiState.Success(Unit) }
                .onFailure { e ->
                    _form.update { it.copy(errors = (e as? ApiException)?.fieldErrors.orEmpty()) }
                    _state.value = UiState.Error(e.userMessage())
                }
        }
    }

    fun dismissError() {
        if (_state.value is UiState.Error) _state.value = UiState.Idle
    }
}
