package com.tema.store.core.navigation

/** Rute navigasi bersama (PRD Bagian 7.3). */
object Routes {
    // Modul Auth (Adan)
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PROFILE = "profile"
    const val ADDRESS_LIST = "address_list"
    const val ADDRESS_FORM = "address_form?addressId={addressId}"
    fun addressForm(addressId: Long? = null) = "address_form?addressId=${addressId ?: -1}"

    // Modul Katalog (Rico)
    const val CATALOG = "catalog"
    const val PRODUCT_DETAIL = "product_detail/{productId}"
    fun productDetail(productId: Long) = "product_detail/$productId"
    const val ADMIN_PRODUCT_LIST = "admin_product_list"
    const val ADMIN_PRODUCT_FORM = "admin_product_form?productId={productId}"
    fun adminProductForm(productId: Long? = null) = "admin_product_form?productId=${productId ?: -1}"

    // Modul Keranjang (Rey)
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val ORDER_SUCCESS = "order_success/{orderId}"
    fun orderSuccess(orderId: Long) = "order_success/$orderId"

    // Modul Pesanan (Faiz)
    const val ORDER_HISTORY = "order_history"
    const val ORDER_DETAIL = "order_detail/{orderId}"
    fun orderDetail(orderId: Long) = "order_detail/$orderId"
    const val ADMIN_ORDER_LIST = "admin_order_list"
}
