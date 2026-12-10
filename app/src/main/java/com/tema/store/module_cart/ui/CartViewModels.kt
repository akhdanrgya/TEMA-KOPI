package com.tema.store.module_cart.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tema.store.core.network.AddressDto
import com.tema.store.core.network.CartDto
import com.tema.store.core.network.OrderDto
import com.tema.store.core.ui.UiState
import com.tema.store.module_cart.data.CartRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

private fun Throwable.userMessage() = message ?: "Terjadi kesalahan"

const val MIN_ORDER_KG = 1

/**
 * Validasi sebelum checkout (CRT-05): keranjang tidak kosong, jumlah minimal 1 kg,
 * dan tidak melebihi stok. Mengembalikan pesan error atau null jika valid.
 */
fun validateCart(cart: CartDto): String? {
    if (cart.items.isEmpty()) return "Keranjang masih kosong"
    cart.items.forEach {
        if (it.quantityKg < MIN_ORDER_KG) return "Jumlah ${it.product.name} minimal $MIN_ORDER_KG kg"
        if (it.quantityKg > it.product.stockKg) return "Stok ${it.product.name} tersisa ${it.product.stockKg} kg"
    }
    return null
}

// ---------------- Keranjang (CRT-01, CRT-02, CRT-03) ----------------

@HiltViewModel
class CartViewModel @Inject constructor(private val repository: CartRepository) : ViewModel() {
    private val _cart = MutableStateFlow<UiState<CartDto>>(UiState.Loading)
    val cart: StateFlow<UiState<CartDto>> = _cart.asStateFlow()

    /** Produk yang sedang diperbarui, supaya stepper-nya dinonaktifkan sementara. */
    private val _busyProductId = MutableStateFlow<Long?>(null)
    val busyProductId: StateFlow<Long?> = _busyProductId.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun load() {
        if (_cart.value !is UiState.Success) _cart.value = UiState.Loading
        viewModelScope.launch {
            repository.getCart()
                .onSuccess { _cart.value = UiState.Success(it) }
                .onFailure { _cart.value = UiState.Error(it.userMessage()) }
        }
    }

    fun changeQuantity(productId: Long, newQuantity: Int) {
        val item = (_cart.value as? UiState.Success)?.data?.items?.firstOrNull { it.productId == productId } ?: return
        when {
            newQuantity < MIN_ORDER_KG -> return
            newQuantity > item.product.stockKg -> {
                _message.value = "Stok ${item.product.name} tersisa ${item.product.stockKg} kg"
                return
            }
        }
        update(productId) { repository.updateQuantity(productId, newQuantity) }
    }

    fun remove(productId: Long) = update(productId) { repository.removeItem(productId) }

    private fun update(productId: Long, call: suspend () -> Result<CartDto>) {
        _busyProductId.value = productId
        viewModelScope.launch {
            call()
                .onSuccess { _cart.value = UiState.Success(it) }
                .onFailure { _message.value = it.userMessage() }
            _busyProductId.value = null
        }
    }

    /** Dipanggil sebelum pindah ke layar checkout. */
    fun validateForCheckout(): Boolean {
        val cart = (_cart.value as? UiState.Success)?.data ?: return false
        val error = validateCart(cart)
        _message.value = error
        return error == null
    }

    fun consumeMessage() {
        _message.value = null
    }
}

// ---------------- Checkout (CRT-04, CRT-05, CRT-07) ----------------

data class CheckoutData(val cart: CartDto, val addresses: List<AddressDto>)

@HiltViewModel
class CheckoutViewModel @Inject constructor(private val repository: CartRepository) : ViewModel() {
    private val _data = MutableStateFlow<UiState<CheckoutData>>(UiState.Loading)
    val data: StateFlow<UiState<CheckoutData>> = _data.asStateFlow()

    private val _selectedAddressId = MutableStateFlow<Long?>(null)
    val selectedAddressId: StateFlow<Long?> = _selectedAddressId.asStateFlow()

    private val _paymentMethod = MutableStateFlow("TRANSFER")
    val paymentMethod: StateFlow<String> = _paymentMethod.asStateFlow()

    private val _notes = MutableStateFlow("")
    val notes: StateFlow<String> = _notes.asStateFlow()

    private val _submit = MutableStateFlow<UiState<OrderDto>>(UiState.Idle)
    val submit: StateFlow<UiState<OrderDto>> = _submit.asStateFlow()

    /** Dipanggil saat layar tampil, termasuk setelah kembali dari form alamat. */
    fun load() {
        if (_data.value !is UiState.Success) _data.value = UiState.Loading
        viewModelScope.launch {
            val cart = repository.getCart()
            val addresses = repository.getAddresses()
            val error = cart.exceptionOrNull() ?: addresses.exceptionOrNull()
            if (error != null) {
                _data.value = UiState.Error(error.userMessage())
                return@launch
            }
            val list = addresses.getOrThrow()
            if (list.none { it.id == _selectedAddressId.value }) _selectedAddressId.value = list.firstOrNull()?.id
            _data.value = UiState.Success(CheckoutData(cart.getOrThrow(), list))
        }
    }

    fun selectAddress(id: Long) {
        _selectedAddressId.value = id
    }

    fun selectPayment(method: String) {
        _paymentMethod.value = method
    }

    fun onNotesChange(value: String) {
        _notes.value = value.take(500)
    }

    fun placeOrder() {
        val d = (_data.value as? UiState.Success)?.data ?: return
        val addressId = _selectedAddressId.value
        val error = validateCart(d.cart) ?: if (addressId == null) "Pilih alamat pengiriman dulu" else null
        if (error != null) {
            _submit.value = UiState.Error(error)
            return
        }
        _submit.value = UiState.Loading
        viewModelScope.launch {
            repository.checkout(addressId!!, _paymentMethod.value, _notes.value)
                .onSuccess { _submit.value = UiState.Success(it) }
                .onFailure { _submit.value = UiState.Error(it.userMessage()) }
        }
    }

    fun dismissError() {
        if (_submit.value is UiState.Error) _submit.value = UiState.Idle
    }
}

// ---------------- Pesanan berhasil (CRT-06) ----------------

@HiltViewModel
class OrderSuccessViewModel @Inject constructor(
    private val repository: CartRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    val orderId: Long = checkNotNull(savedStateHandle["orderId"])

    private val _order = MutableStateFlow<UiState<OrderDto>>(UiState.Loading)
    val order: StateFlow<UiState<OrderDto>> = _order.asStateFlow()

    init {
        load()
    }

    fun load() {
        _order.value = UiState.Loading
        viewModelScope.launch {
            repository.getOrder(orderId)
                .onSuccess { _order.value = UiState.Success(it) }
                .onFailure { _order.value = UiState.Error(it.userMessage()) }
        }
    }
}
