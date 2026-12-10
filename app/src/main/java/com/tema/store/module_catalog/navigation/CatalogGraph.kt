package com.tema.store.module_catalog.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.tema.store.core.navigation.Routes
import com.tema.store.module_catalog.ui.AdminProductFormScreen
import com.tema.store.module_catalog.ui.AdminProductListScreen
import com.tema.store.module_catalog.ui.CatalogScreen
import com.tema.store.module_catalog.ui.ProductDetailScreen

/** Graf navigasi modul Katalog (PRD Bagian 7.3). */
fun NavGraphBuilder.catalogGraph(navController: NavController) {
    composable(Routes.CATALOG) {
        CatalogScreen(
            onProductClick = { navController.navigate(Routes.productDetail(it)) },
            onCartClick = { navController.navigate(Routes.CART) { launchSingleTop = true } },
        )
    }
    composable(Routes.PRODUCT_DETAIL, arguments = listOf(navArgument("productId") { type = NavType.LongType })) {
        ProductDetailScreen(
            onBack = { navController.popBackStack() },
            onGoToCart = { navController.navigate(Routes.CART) { launchSingleTop = true } },
        )
    }
    composable(Routes.ADMIN_PRODUCT_LIST) {
        AdminProductListScreen(
            onAdd = { navController.navigate(Routes.adminProductForm()) },
            onEdit = { navController.navigate(Routes.adminProductForm(it)) },
        )
    }
    composable(
        Routes.ADMIN_PRODUCT_FORM,
        arguments = listOf(navArgument("productId") { type = NavType.LongType; defaultValue = -1L }),
    ) {
        AdminProductFormScreen(onBack = { navController.popBackStack() })
    }
}
