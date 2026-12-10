package com.tema.store.module_auth.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.tema.store.core.navigation.Routes
import com.tema.store.module_auth.ui.AddressFormScreen
import com.tema.store.module_auth.ui.AddressListScreen
import com.tema.store.module_auth.ui.LoginScreen
import com.tema.store.module_auth.ui.ProfileScreen
import com.tema.store.module_auth.ui.RegisterScreen

/** Graf navigasi modul Auth (PRD Bagian 7.3). */
fun NavGraphBuilder.authGraph(navController: NavController) {
    composable(Routes.LOGIN) {
        LoginScreen(onRegisterClick = { navController.navigate(Routes.REGISTER) })
    }
    composable(Routes.REGISTER) {
        RegisterScreen(onBack = { navController.popBackStack() })
    }
    composable(Routes.PROFILE) {
        ProfileScreen(onAddressClick = { navController.navigate(Routes.ADDRESS_LIST) })
    }
    composable(Routes.ADDRESS_LIST) {
        AddressListScreen(
            onBack = { navController.popBackStack() },
            onAdd = { navController.navigate(Routes.addressForm()) },
            onEdit = { navController.navigate(Routes.addressForm(it)) },
        )
    }
    composable(
        Routes.ADDRESS_FORM,
        arguments = listOf(navArgument("addressId") { type = NavType.LongType; defaultValue = -1L }),
    ) {
        AddressFormScreen(onBack = { navController.popBackStack() })
    }
}
