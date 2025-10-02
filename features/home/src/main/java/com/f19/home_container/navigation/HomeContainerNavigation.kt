package com.f19.home_container.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

@RequiresApi(Build.VERSION_CODES.Q)
fun NavGraphBuilder.homeContainer(
    navController: NavHostController,
    snackbarViewModel: AppSnackbarViewModel,
    pendingContact: String? = null,
) {
    composable(
        route = Destination.HomeContainer.path,
        deepLinks = listOf(
            navDeepLink {
                uriPattern = "vlo_app://${Destination.HomeContainer.path}/{contact}"
            }
        )
    ) { backStackEntry ->
        val contact = backStackEntry.arguments?.getString("contact") 
            ?: pendingContact
            ?: ""
        HomeContainerRouter(
            navController = navController,
            snackbarViewModel = snackbarViewModel,
            contact= contact
        )
    }

}