package com.tema.store.module_catalog

import androidx.lifecycle.SavedStateHandle
import com.tema.store.MainDispatcherRule
import com.tema.store.core.network.CategoryDto
import com.tema.store.core.network.ProductDto
import com.tema.store.core.ui.UiState
import com.tema.store.module_catalog.data.ProductRepository
import com.tema.store.module_catalog.ui.ProductDetailViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProductDetailViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val repository = mockk<ProductRepository>()
    private val anaerob = ProductDto(2, 2, "Arabica Anaerob", 200000, 3, null, null, CategoryDto(2, "Anaerob"))

    private fun viewModel() = ProductDetailViewModel(repository, SavedStateHandle(mapOf("productId" to 2L)))

    @Test
    fun `memuat detail produk`() {
        coEvery { repository.getProduct(2) } returns Result.success(anaerob)
        assertEquals(UiState.Success(anaerob), viewModel().product.value)
    }

    @Test
    fun `jumlah tidak bisa kurang dari 1 kg atau melebihi stok`() {
        coEvery { repository.getProduct(2) } returns Result.success(anaerob)
        val vm = viewModel()

        vm.decrement()
        assertEquals(1, vm.quantity.value)
        repeat(10) { vm.increment() }
        assertEquals(3, vm.quantity.value) // stok 3 kg
    }

    @Test
    fun `tambah ke keranjang mengirim jumlah yang dipilih`() {
        coEvery { repository.getProduct(2) } returns Result.success(anaerob)
        coEvery { repository.addToCart(2, 2) } returns Result.success(Unit)
        val vm = viewModel()
        vm.setQuantity(2)
        vm.addToCart()

        coVerify { repository.addToCart(2, 2) }
        assertTrue(vm.addState.value is UiState.Success)
    }
}
