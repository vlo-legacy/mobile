package com.f19.truecaller.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.navigation
import com.f19.account.navigation.account
import com.f19.auth.check_phone.navigation.checkPhone
import com.f19.auth.login_screen.check_otp_screen.navigation.otpCheck
import com.f19.auth.login_screen.create_name_screen.navigation.createName
import com.f19.auth.login_screen.send_message_screen.navigation.sendMessage
import com.f19.common.constants.Destination
import com.f19.common.constants.NavRoute
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.contacts.navigation.contacts
import com.f19.home.home_screen.navigation.home
import com.f19.message.navigation.message
import com.f19.phone.navigation.phone
import com.f19.setting.navigation.setting


@Composable
fun NavGraph(
    navHostController: NavHostController,
    snackbarViewModel: AppSnackbarViewModel,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navHostController,
        startDestination = NavRoute.AuthRoute.route,
        modifier = modifier,
    ) {

        navigation(
            startDestination = Destination.CheckPhone.path,
            route = NavRoute.AuthRoute.route
        ) {
            checkPhone(navController = navHostController,snackbarViewModel=snackbarViewModel)
            otpCheck(navController = navHostController,snackbarViewModel=snackbarViewModel)
            sendMessage(navController = navHostController,snackbarViewModel=snackbarViewModel)
            createName(navController = navHostController,snackbarViewModel=snackbarViewModel)
        }

        navigation(
            startDestination = Destination.Home.path,
            route = NavRoute.HomeRoute.route
        ) {
            home(navController = navHostController)
            phone(navController = navHostController)
            message(navController = navHostController)
            contacts(navController = navHostController)
            account(navController = navHostController)
            setting(navController = navHostController)
        }
    }
}