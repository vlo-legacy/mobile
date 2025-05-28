package com.f19.truecaller.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.f19.auth.check_phone.navigation.checkPhone
import com.f19.auth.login_screen.log_in_otp_screen.navigation.loginOtp
import com.f19.auth.login_screen.log_in_otp_screen.navigation.loginPassword
import com.f19.auth.login_screen.create_name_screen.navigation.otpCheck
import com.f19.auth.sign_up_screen.complete_profile.navigation.completeProfileScreen
import com.f19.auth.sign_up_screen.sign_up.navigation.signUpScreen
import com.f19.auth.sign_up_screen.sign_up_otp.navigation.signUpOtpScreen
import com.f19.auth.welcome_screen.navigation.welcomeScreen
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
        modifier = modifier,
    ) {
        welcomeScreen(navController = navHostController)
        loginOtp(navController = navHostController)
        loginPassword(navController = navHostController)
        otpCheck(navController = navHostController)
        home(navController = navHostController)
        signUpScreen(navController = navHostController)
        signUpOtpScreen(navController = navHostController)
        completeProfileScreen(navController = navHostController)
        checkPhone(navController = navHostController)
    }
}