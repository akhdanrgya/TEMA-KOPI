package com.tema.store.module_order.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.tema.store.core.navigation.Routes
import com.tema.store.module_order.ui.AdminOrderListScreen
import com.tema.store.module_order.ui.OrderDetailScreen
import com.tema.store.module_order.ui.OrderHistoryScreen

/** Graf navigasi modul Pesanan (PRD Bagian 7.3). */
fun NavGraphBuilder.orderGraph(navController: NavController) {
    composable(Routes.ORDER_HISTORY) {
        OrderHistoryScreen(
            onOrderClick = { navController.navigate(Routes.orderDetail(it)) },
            onOrderAgain = { navController.navigate(Routes.CATALOG) { popUpTo(Routes.CATALOG) { inclusive = true } } },
        )
    }
    composable(Routes.ORDER_DETAIL, arguments = listOf(navArgument("orderId") { type = NavType.LongType })) {
        OrderDetailScreen(onBack = { navController.popBackStack() })
    }
    composable(Routes.ADMIN_ORDER_LIST) {
        AdminOrderListScreen(onOrderClick = { navController.navigate(Routes.orderDetail(it)) })
    }
}
