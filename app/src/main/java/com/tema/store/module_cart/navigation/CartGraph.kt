package com.tema.store.module_cart.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.tema.store.core.navigation.Routes
import com.tema.store.module_cart.ui.CartScreen
import com.tema.store.module_cart.ui.CheckoutScreen
import com.tema.store.module_cart.ui.OrderSuccessScreen

/** Graf navigasi modul Keranjang (PRD Bagian 7.3). */
fun NavGraphBuilder.cartGraph(navController: NavController) {
    composable(Routes.CART) {
        // Tombol kembali hanya tampil jika keranjang dibuka dari layar lain (bukan dari bottom nav).
        val canGoBack = navController.previousBackStackEntry?.destination?.route.let { it != null && it != Routes.CATALOG }
        CartScreen(
            onBack = if (canGoBack) ({ navController.popBackStack() }) else null,
            onCheckout = { navController.navigate(Routes.CHECKOUT) },
            onBrowse = { navController.navigate(Routes.CATALOG) { popUpTo(Routes.CATALOG) { inclusive = true } } },
        )
    }
    composable(Routes.CHECKOUT) {
        CheckoutScreen(
            onBack = { navController.popBackStack() },
            onAddAddress = { navController.navigate(Routes.addressForm()) },
            onOrderPlaced = { orderId ->
                navController.navigate(Routes.orderSuccess(orderId)) { popUpTo(Routes.CART) { inclusive = true } }
            },
        )
    }
    composable(Routes.ORDER_SUCCESS, arguments = listOf(navArgument("orderId") { type = NavType.LongType })) {
        OrderSuccessScreen(
            onSeeOrder = { navController.navigate(Routes.orderDetail(it)) { popUpTo(Routes.CATALOG) } },
            onBackToCatalog = { navController.navigate(Routes.CATALOG) { popUpTo(Routes.CATALOG) { inclusive = true } } },
        )
    }
}
