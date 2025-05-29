package com.f19.auth.check_phone.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.checkPhone(
    navController: NavController
) {
    composable(route = Destination.CheckPhone.path) {
        CheckPhoneRouter(
            navController
        )
    }
}