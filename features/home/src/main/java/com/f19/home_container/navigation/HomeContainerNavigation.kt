package com.f19.home_container.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

@RequiresApi(Build.VERSION_CODES.Q)
fun NavGraphBuilder.homeContainer(
    navController: NavHostController,
    snackbarViewModel: AppSnackbarViewModel,
) {

    composable(route = Destination.HomeContainer.path) {
        HomeContainerRouter(
            navController = navController,
            snackbarViewModel=snackbarViewModel,
        )
    }

}