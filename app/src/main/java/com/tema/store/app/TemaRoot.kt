package com.tema.store.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tema.store.core.navigation.Routes
import com.tema.store.core.ui.components.LoadingContent
import com.tema.store.module_auth.navigation.authGraph
import com.tema.store.module_cart.navigation.cartGraph
import com.tema.store.module_catalog.navigation.catalogGraph
import com.tema.store.module_order.navigation.orderGraph

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val buyerTabs = listOf(
    Tab(Routes.CATALOG, "Katalog", Icons.Outlined.Storefront),
    Tab(Routes.CART, "Keranjang", Icons.Outlined.ShoppingCart),
    Tab(Routes.ORDER_HISTORY, "Riwayat", Icons.AutoMirrored.Outlined.ReceiptLong),
    Tab(Routes.PROFILE, "Profil", Icons.Outlined.Person),
)

private val adminTabs = listOf(
    Tab(Routes.ADMIN_PRODUCT_LIST, "Produk", Icons.Outlined.Inventory2),
    Tab(Routes.ADMIN_ORDER_LIST, "Pesanan", Icons.AutoMirrored.Outlined.ReceiptLong),
    Tab(Routes.PROFILE, "Profil", Icons.Outlined.Person),
)

private val adminOnlyRoutes = setOf(Routes.ADMIN_PRODUCT_LIST, Routes.ADMIN_PRODUCT_FORM, Routes.ADMIN_ORDER_LIST)
private val buyerOnlyRoutes = setOf(Routes.CART, Routes.CHECKOUT, Routes.ORDER_HISTORY)

/**
 * Penggabungan akhir NavHost (M3): memanggil keempat fungsi xxxGraph().
 * NavHost dibuat ulang setiap kali role berubah (login/logout), sehingga layar awal
 * otomatis: belum login -> login, BUYER -> katalog, ADMIN -> kelola produk.
 */
@Composable
fun TemaRoot(viewModel: MainViewModel = hiltViewModel()) {
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val cartCount by viewModel.cartCount.collectAsStateWithLifecycle()

    val role = when (val s = sessionState) {
        SessionState.Checking -> {
            Box(Modifier.fillMaxSize()) { LoadingContent() }
            return
        }
        SessionState.LoggedOut -> null
        is SessionState.LoggedIn -> s.session.role
    }

    key(role) {
        val navController = rememberNavController()
        val backStack by navController.currentBackStackEntryAsState()
        val currentRoute = backStack?.destination?.route
        val isAdmin = role == "ADMIN"
        val tabs = if (isAdmin) adminTabs else buyerTabs
        val start = when (role) {
            null -> Routes.LOGIN
            "ADMIN" -> Routes.ADMIN_PRODUCT_LIST
            else -> Routes.CATALOG
        }

        // Proteksi navigasi berdasarkan role (M3 Adan).
        LaunchedEffect(currentRoute) {
            val blocked = (!isAdmin && currentRoute in adminOnlyRoutes) || (isAdmin && currentRoute in buyerOnlyRoutes)
            if (role != null && blocked) navController.navigate(start) { popUpTo(0) }
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
            bottomBar = {
                if (role != null && tabs.any { it.route == currentRoute }) {
                    BottomBar(navController, tabs, currentRoute, cartCount)
                }
            },
        ) { padding ->
            NavHost(navController, startDestination = start, modifier = Modifier.padding(padding)) {
                authGraph(navController)
                catalogGraph(navController)
                cartGraph(navController)
                orderGraph(navController)
            }
        }
    }
}

/** BottomNavBar di Figma: latar Oat, indikator pill Latte, badge jumlah keranjang. */
@Composable
private fun BottomBar(navController: NavController, tabs: List<Tab>, currentRoute: String?, cartCount: Int) {
    androidx.compose.foundation.layout.Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
            tabs.forEach { tab ->
                val selected = tab.route == currentRoute
                NavigationBarItem(
                    selected = selected,
                    onClick = {
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        if (tab.route == Routes.CART && cartCount > 0) {
                            BadgedBox(badge = {
                                Badge(containerColor = MaterialTheme.colorScheme.primary) { Text("$cartCount") }
                            }) { Icon(tab.icon, tab.label) }
                        } else {
                            Icon(tab.icon, tab.label)
                        }
                    },
                    label = {
                        Text(tab.label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium))
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}
