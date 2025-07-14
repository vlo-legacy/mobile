package com.f19.phone.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
fun NavGraphBuilder.phone(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
    showKeyBoard: () -> Unit,
) {
    composable(route = Destination.Phone.path) {
        PhoneRouter(
            navController = navController,
            snackbarViewModel = snackbarViewModel,
            showKeyBoard = showKeyBoard
        )
    }
}