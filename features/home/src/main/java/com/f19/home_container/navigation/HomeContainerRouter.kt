package com.f19.home_container.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.home_container.ui.view.HomeContainerScreen
import com.f19.home_container.ui.viewmodel.HomeContainerViewModel
import com.f19.home_container.update.UpdateViewModel

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun HomeContainerRouter(
    navController: NavController,
    viewModel: HomeContainerViewModel = hiltViewModel(),
    snackbarViewModel: AppSnackbarViewModel,
    updateViewModel: UpdateViewModel = hiltViewModel()
) {
    HomeContainerScreen(
        viewModel = viewModel,
        navController = navController,
        snackbarViewModel = snackbarViewModel,
        updateViewModel = updateViewModel
    )
}