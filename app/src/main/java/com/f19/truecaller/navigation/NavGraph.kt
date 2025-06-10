package com.f19.truecaller.navigation

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.f19.auth.check_phone.navigation.checkPhone
import com.f19.auth.check_otp_screen.navigation.otpCheck
import com.f19.auth.create_name_screen.navigation.createName
import com.f19.auth.send_message_screen.navigation.sendMessage
import com.f19.chat.conversation.navigation.conversation
import com.f19.chat.message.navigation.message
import com.f19.common.constants.Destination
import com.f19.common.constants.NavRoute
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.home_container.HomeContainerRouter
import com.f19.local.repository.UserSettingLocalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NavGraphViewModel @Inject constructor(
    private val userSettingRepository: UserSettingLocalRepository
) : ViewModel() {
    val startDestination: StateFlow<String> = run {
        val initialDestination = viewModelScope.run {
            kotlinx.coroutines.runBlocking {
                val userSetting = userSettingRepository.getUserSetting().firstOrNull()
                val sessionToken = userSetting?.sessionToken
                if (sessionToken.isNullOrEmpty()) {
                    NavRoute.AuthRoute.route
                } else {
                    NavRoute.HomeRoute.route
                }
            }
        }
        kotlinx.coroutines.flow.flowOf(initialDestination)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = initialDestination
            )
    }
}

@SuppressLint("StateFlowValueCalledInComposition")
@Composable
fun NavGraph(
    navHostController: NavHostController,
    snackbarViewModel: AppSnackbarViewModel,
    modifier: Modifier = Modifier,
    viewModel: NavGraphViewModel = hiltViewModel()
) {
    val startDestination = viewModel.startDestination.value
    Log.d("NavGraph", "Start destination: $startDestination")
    androidx.navigation.compose.NavHost(
        navController = navHostController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        navigation(
            startDestination = Destination.CheckPhone.path,
            route = NavRoute.AuthRoute.route
        ) {
            checkPhone(navController = navHostController, snackbarViewModel = snackbarViewModel)
            otpCheck(navController = navHostController, snackbarViewModel = snackbarViewModel)
            sendMessage(navController = navHostController, snackbarViewModel = snackbarViewModel)
            createName(navController = navHostController, snackbarViewModel = snackbarViewModel)
        }

        navigation(
            startDestination = Destination.HomeContainer.path,
            route = NavRoute.HomeRoute.route
        ) {
            composable(Destination.HomeContainer.path) {
                HomeContainerRouter(navController = navHostController)
            }
            conversation(navController = navHostController)
        }

        message(navController = navHostController)
    }
}