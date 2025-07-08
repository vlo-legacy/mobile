package com.f19.truecaller.navigation

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.navigation
import com.f19.auth.check_otp_screen.navigation.otpCheck
import com.f19.auth.check_phone.navigation.checkPhone
import com.f19.auth.create_name_screen.navigation.createName
import com.f19.auth.send_message_screen.navigation.sendMessage
import com.f19.chat.conversation.enter_password_mesage.navigation.enterPasswordMessage
import com.f19.chat.create_message.navigation.createMessage
import com.f19.chat.create_password_mesage.navigation.createPasswordMessage
import com.f19.chat.message.navigation.message
import com.f19.chat.message_archive.navigation.messageArchive
import com.f19.chat.message_delete.navigation.messageDelete
import com.f19.chat.message_lock.navigation.messageLock
import com.f19.chat.message_setting.navigation.messageSetting
import com.f19.chat.message_star.navigation.messageStar
import com.f19.common.constants.Destination
import com.f19.common.constants.NavRoute
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.general_setting.block_manage.navigation.blockManage
import com.f19.general_setting.list_block.navigation.listBlock
import com.f19.general_setting.profile.navigation.myProfile
import com.f19.general_setting.setting.navigation.generalSetting
import com.f19.general_setting.viewed_me.navigation.viewedMe
import com.f19.home_container.navigation.homeContainer
import com.f19.view_profile.navigation.viewProfile
import com.f19.truecaller.viewmodel.MainViewModel


@Composable
fun NavGraph(
    navHostController: NavHostController,
    snackbarViewModel: AppSnackbarViewModel,
    modifier: Modifier = Modifier,
    mainViewModel: MainViewModel
) {

    val hasToken = mainViewModel.hasToken.collectAsState().value
    val startDestination = if (hasToken) {
        NavRoute.HomeRoute.route
    } else {
        NavRoute.AuthRoute.route
    }
    NavHost(
        navController = navHostController,
        startDestination = startDestination,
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
            startDestination = Destination.HomeContainer.path,
            route = NavRoute.HomeRoute.route
        ) {
            homeContainer(navController = navHostController)
            viewProfile(navController = navHostController)
        }
        navigation(
            startDestination = Destination.GeneralSetting.path,
            route = NavRoute.GeneralSetting.route
        ) {
            generalSetting(navController = navHostController)
            blockManage(navController = navHostController)
            listBlock(navController = navHostController)
            myProfile(navController = navHostController)
            viewedMe(navController = navHostController)
        }
        navigation(
            startDestination = Destination.Message.path,
            route = NavRoute.Message.route
        ) {
            message(navController = navHostController)
            messageSetting(navController = navHostController)
            messageArchive(navController = navHostController)
            messageStar(navController = navHostController)
            messageDelete(navController = navHostController)
            messageLock(navController = navHostController)
            createPasswordMessage(navController = navHostController)
            createMessage(navController = navHostController)
            enterPasswordMessage(navController = navHostController)
        }
    }
}