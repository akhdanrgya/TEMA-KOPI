package com.tema.store.module_order.ui

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tema.store.core.data.SessionStore
import com.tema.store.core.network.OrderDto
import com.tema.store.core.ui.UiState
import com.tema.store.module_order.data.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

private fun Throwable.userMessage() = message ?: "Terjadi kesalahan"

/** Tab di layar Riwayat Pesanan dan status yang termasuk di dalamnya. */
enum class HistoryTab(val label: String, val statuses: Set<String>?) {
    ALL("Semua", null),
    ACTIVE("Diproses", setOf("PENDING", "PAID", "PROCESSING")),
    SHIPPED("Dikirim", setOf("SHIPPED")),
    DONE("Selesai", setOf("DONE")),
    CANCELLED("Dibatalkan", setOf("CANCELLED")),
}

// ---------------- Riwayat pesanan (ORD-01) ----------------

@HiltViewModel
class OrderHistoryViewModel @Inject constructor(private val repository: OrderRepository) : ViewModel() {
    private val _orders = MutableStateFlow<UiState<List<OrderDto>>>(UiState.Loading)
    val orders: StateFlow<UiState<List<OrderDto>>> = _orders.asStateFlow()

    private val _tab = MutableStateFlow(HistoryTab.ALL)
    val tab: StateFlow<HistoryTab> = _tab.asStateFlow()

    fun load() {
        if (_orders.value !is UiState.Success) _orders.value = UiState.Loading
        viewModelScope.launch {
            repository.getOrders()
                .onSuccess { _orders.value = UiState.Success(it) }
                .onFailure { _orders.value = UiState.Error(it.userMessage()) }
        }
    }

    fun selectTab(tab: HistoryTab) {
        _tab.value = tab
    }

    /** Filter tab dilakukan di sisi aplikasi karena endpoint /orders mengembalikan semua pesanan pengguna. */
    fun filter(orders: List<OrderDto>, tab: HistoryTab) =
        tab.statuses?.let { s -> orders.filter { it.status in s } } ?: orders
}

// ---------------- Detail pesanan (ORD-02, ORD-04, ORD-06, aksi admin) ----------------

@HiltViewModel
class OrderDetailViewModel @Inject constructor(
    private val repository: OrderRepository,
    sessionStore: SessionStore,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val orderId: Long = checkNotNull(savedStateHandle["orderId"])

    val isAdmin: StateFlow<Boolean> = sessionStore.session.map { it?.isAdmin == true }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _order = MutableStateFlow<UiState<OrderDto>>(UiState.Loading)
    val order: StateFlow<UiState<OrderDto>> = _order.asStateFlow()

    private val _action = MutableStateFlow<UiState<String>>(UiState.Idle)
    val action: StateFlow<UiState<String>> = _action.asStateFlow()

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

    fun cancel() = run("Pesanan dibatalkan") { repository.cancelOrder(orderId) }

    fun uploadProof(uri: Uri?) {
        if (uri == null) return
        run("Bukti pembayaran terunggah, menunggu verifikasi admin") { repository.uploadPaymentProof(orderId, uri) }
    }

    fun updateStatus(status: String) = run("Status pesanan diperbarui") { repository.updateStatus(orderId, status) }

    private fun run(successMessage: String, call: suspend () -> Result<OrderDto>) {
        if (_action.value is UiState.Loading) return
        _action.value = UiState.Loading
        viewModelScope.launch {
            call()
                .onSuccess {
                    _order.value = UiState.Success(it)
                    _action.value = UiState.Success(successMessage)
                }
                .onFailure { _action.value = UiState.Error(it.userMessage()) }
        }
    }

    fun consumeAction() {
        _action.value = UiState.Idle
    }
}

// ---------------- Admin: semua pesanan (ORD-03) ----------------

@HiltViewModel
class AdminOrderListViewModel @Inject constructor(private val repository: OrderRepository) : ViewModel() {
    private val _orders = MutableStateFlow<UiState<List<OrderDto>>>(UiState.Loading)
    val orders: StateFlow<UiState<List<OrderDto>>> = _orders.asStateFlow()

    /** null = semua status. */
    private val _status = MutableStateFlow<String?>(null)
    val status: StateFlow<String?> = _status.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun load() {
        if (_orders.value !is UiState.Success) _orders.value = UiState.Loading
        viewModelScope.launch {
            repository.getAdminOrders(_status.value)
                .onSuccess { _orders.value = UiState.Success(it) }
                .onFailure { _orders.value = UiState.Error(it.userMessage()) }
        }
    }

    fun selectStatus(status: String?) {
        _status.value = status
        _orders.value = UiState.Loading
        load()
    }

    fun updateStatus(order: OrderDto, status: String) = viewModelScope.launch {
        repository.updateStatus(order.id, status)
            .onSuccess {
                _message.value = "Status pesanan diperbarui"
                load()
            }
            .onFailure { _message.value = it.userMessage() }
    }

    fun consumeMessage() {
        _message.value = null
    }
}
