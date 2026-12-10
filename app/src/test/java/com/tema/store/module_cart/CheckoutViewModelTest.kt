package com.tema.store.module_cart

import com.tema.store.MainDispatcherRule
import com.tema.store.core.network.AddressDto
import com.tema.store.core.network.CartDto
import com.tema.store.core.network.CartItemDto
import com.tema.store.core.network.OrderDto
import com.tema.store.core.network.ProductDto
import com.tema.store.core.ui.UiState
import com.tema.store.module_cart.data.CartRepository
import com.tema.store.module_cart.ui.CheckoutViewModel
import com.tema.store.module_cart.ui.validateCart
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CheckoutViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val repository = mockk<CartRepository>()
    private val product = ProductDto(1, 1, "Arabica Natural Klasik", 180000, 5, null, null, null)
    private val address = AddressDto(7, "Rico", "081234567890", "Jl. Kopi 18", "Bandung", "40115")

    private fun cart(qty: Int) = CartDto(listOf(CartItemDto(1, 1, qty, 180000L * qty, product)), qty, 180000L * qty)

    @Test
    fun `validasi keranjang - kosong dan melebihi stok ditolak`() {
        assertEquals("Keranjang masih kosong", validateCart(CartDto(emptyList(), 0, 0)))
        assertEquals("Stok Arabica Natural Klasik tersisa 5 kg", validateCart(cart(6)))
        assertNull(validateCart(cart(2)))
    }

    @Test
    fun `alamat pertama terpilih otomatis dan pesanan dibuat`() {
        coEvery { repository.getCart() } returns Result.success(cart(2))
        coEvery { repository.getAddresses() } returns Result.success(listOf(address))
        val order = OrderDto(10, "COD", 360000, "PENDING", null, null, "2026-12-10T07:00:00Z")
        coEvery { repository.checkout(7, "COD", "") } returns Result.success(order)

        val vm = CheckoutViewModel(repository)
        vm.load()
        assertEquals(7L, vm.selectedAddressId.value)

        vm.selectPayment("COD")
        vm.placeOrder()
        coVerify { repository.checkout(7, "COD", "") }
        assertEquals(UiState.Success(order), vm.submit.value)
    }

    @Test
    fun `checkout tanpa alamat tidak memanggil server`() {
        coEvery { repository.getCart() } returns Result.success(cart(1))
        coEvery { repository.getAddresses() } returns Result.success(emptyList())
        val vm = CheckoutViewModel(repository)
        vm.load()
        vm.placeOrder()

        assertTrue(vm.submit.value is UiState.Error)
        coVerify(exactly = 0) { repository.checkout(any(), any(), any()) }
    }
}
