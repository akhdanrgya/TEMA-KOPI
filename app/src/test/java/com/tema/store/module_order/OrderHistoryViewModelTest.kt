package com.tema.store.module_order

import com.tema.store.MainDispatcherRule
import com.tema.store.core.network.OrderDto
import com.tema.store.core.ui.UiState
import com.tema.store.module_order.data.OrderRepository
import com.tema.store.module_order.data.OrderStatus
import com.tema.store.module_order.ui.AdminOrderListViewModel
import com.tema.store.module_order.ui.HistoryTab
import com.tema.store.module_order.ui.OrderHistoryViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class OrderHistoryViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val repository = mockk<OrderRepository>()
    private fun order(id: Long, status: String) = OrderDto(id, "TRANSFER", 100000, status, null, null, "2026-11-30T14:45:00Z")
    private val orders = listOf(order(1, "PENDING"), order(2, "SHIPPED"), order(3, "DONE"), order(4, "PROCESSING"))

    @Test
    fun `riwayat dimuat dan tab memfilter status`() {
        coEvery { repository.getOrders() } returns Result.success(orders)
        val vm = OrderHistoryViewModel(repository)
        vm.load()

        val data = (vm.orders.value as UiState.Success).data
        assertEquals(listOf(1L, 4L), vm.filter(data, HistoryTab.ACTIVE).map { it.id })
        assertEquals(listOf(2L), vm.filter(data, HistoryTab.SHIPPED).map { it.id })
        assertEquals(4, vm.filter(data, HistoryTab.ALL).size)
    }

    @Test
    fun `error server ditampilkan sebagai UiState Error`() {
        coEvery { repository.getOrders() } returns Result.failure(RuntimeException("Tidak dapat terhubung ke server"))
        val vm = OrderHistoryViewModel(repository)
        vm.load()
        assertEquals(UiState.Error("Tidak dapat terhubung ke server"), vm.orders.value)
    }

    @Test
    fun `admin filter status mengirim query ke server`() {
        coEvery { repository.getAdminOrders(any()) } returns Result.success(emptyList())
        val vm = AdminOrderListViewModel(repository)
        vm.selectStatus("PAID")
        coVerify { repository.getAdminOrders("PAID") }
    }

    @Test
    fun `transisi status sesuai aturan server`() {
        assertEquals(listOf("PAID", "CANCELLED"), OrderStatus.nextFor("PENDING"))
        assertEquals(listOf("SHIPPED"), OrderStatus.nextFor("PROCESSING"))
        assertEquals(emptyList<String>(), OrderStatus.nextFor("DONE"))
    }
}
