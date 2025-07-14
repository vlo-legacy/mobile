package com.f19.auth.check_phone.navigation

import android.util.Log
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.check_phone.ui.view.CheckPhoneScreen // Updated import
import com.f19.auth.check_phone.ui.viewmodel.CheckPhoneViewModel
import com.f19.common.snackbarhost.AppSnackbarViewModel

@Composable
fun CheckPhoneRouter(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
    viewModel: CheckPhoneViewModel = hiltViewModel(),
) {
    Log.d("khoadevtest", "CheckPhoneRouter using ViewModel: ${viewModel.hashCode()}")
    CheckPhoneScreen(
//        onContinue = { fullPhoneNumber ->
//            // Simulate verification logic (e.g., navigate to Home if phone number is valid)
//            navController.navigate(Destination.OtpCheck.path)
//        },
        snackbarViewModel=snackbarViewModel,
        viewModel=viewModel,
        navController = navController
    )
}