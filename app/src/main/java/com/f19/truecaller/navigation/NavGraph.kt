package com.f19.truecaller.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.f19.auth.check_phone.navigation.checkPhone
import com.f19.auth.login_screen.check_otp_screen.navigation.otpCheck
import com.f19.auth.login_screen.create_name_screen.navigation.createName
import com.f19.auth.login_screen.send_message_screen.navigation.sendMessage
import com.f19.common.constants.Destination
import com.f19.home.home_screen.navigation.home


@Composable
fun NavGraph(
    navHostController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navHostController,
        startDestination = Destination.CheckPhone.path,
//        startDestination = Destination.SentOtp.path,
        modifier = modifier,
    ) {
        otpCheck(navController = navHostController)
        home(navController = navHostController)
        checkPhone(navController = navHostController)
        sendMessage(navController = navHostController)
        createName(navController = navHostController)
    }
}