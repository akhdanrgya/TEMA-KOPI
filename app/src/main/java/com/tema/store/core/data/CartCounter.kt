package com.tema.store.core.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Jumlah produk di keranjang, untuk badge di bottom navigation. */
@Singleton
class CartCounter @Inject constructor() {
    private val _count = MutableStateFlow(0)
    val count: StateFlow<Int> = _count

    fun set(value: Int) {
        _count.value = value
    }
}
