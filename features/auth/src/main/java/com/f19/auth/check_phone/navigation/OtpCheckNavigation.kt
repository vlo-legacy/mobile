package com.f19.auth.check_phone.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.auth.check_phone.ui.CheckPhoneScreen // Updated import
import com.f19.common.constants.Destination

fun NavGraphBuilder.checkPhone(
    navController: NavController
) {
    composable(route = Destination.CheckPhone.path) {
        CheckPhoneScreen(
//            onContinue = { fullPhoneNumber ->
//                // Navigate to OTP check or Home screen after phone number submission
//                navController.navigate(Destination.Home.path)
//            }
            navController
        )
    }
}