package com.f19.search_profile_detail.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.phone.ui.view.PhoneScreen
import com.f19.phone.ui.viewmodel.PhoneScreenViewModel

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun PhoneRouter(
    navController: NavController,
    viewModel: PhoneScreenViewModel = hiltViewModel(),
    snackbarViewModel: AppSnackbarViewModel,
) {

    PhoneScreen(
        viewModel = viewModel,
        navController = navController,
        snackbarViewModel = snackbarViewModel
    )
}