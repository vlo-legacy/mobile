package com.f19.auth.login_screen.create_name_screen.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
//import com.f19.auth.login_screen.check_otp_screen.navigation.OtpCheckRouter
import com.f19.common.constants.Destination

fun NavGraphBuilder.createName(
    navController: NavController
) {
//    composable(route = Destination.OtpCheck.path) {
//        OtpCheckRouter( // Sửa từ CreateRouter thành OtpCheckRouter (giả định lỗi đánh máy)
//            navController = navController
//        )
//    }
    composable(route = Destination.CreateName.path) {
        CreateNameRouter(
            navController = navController
        )
    }
}