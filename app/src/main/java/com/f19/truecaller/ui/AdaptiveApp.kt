package com.f19.truecaller.ui

import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.f19.common.navigation.NavControllerHolder
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.truecaller.navigation.NavGraph
import com.f19.truecaller.viewmodel.MainViewModel
@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun AdaptiveApp(
    viewModel: MainViewModel,
    snackbarViewModel: AppSnackbarViewModel,
//    navController:NavHostController
) {
    val navController = rememberNavController()

    SessionExpiredHandler(
        navHostController = navController,
        mainViewModel = viewModel
    )
    val activity = LocalActivity.current

    LaunchedEffect(activity?.intent) {
        activity?.intent
            ?.takeIf { it.action == Intent.ACTION_VIEW }
            ?.also { navController.handleDeepLink(it) }
    }

    NavGraph(
        navHostController = navController,
        snackbarViewModel = snackbarViewModel,
        mainViewModel= viewModel
    )
}