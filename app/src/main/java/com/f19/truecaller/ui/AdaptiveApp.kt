package com.f19.truecaller.ui

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.rememberNavController
import com.f19.common.navigation.NavControllerHolder
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.truecaller.navigation.NavGraph
import com.f19.truecaller.viewmodel.MainViewModel
@Composable
fun AdaptiveApp(
    viewModel: MainViewModel,
    snackbarViewModel: AppSnackbarViewModel,
) {
    val navController = rememberNavController()
    LaunchedEffect(Unit) {
        Log.d("AdaptiveApp", "NavController set")
        NavControllerHolder.setNavController(navController)
    }
    NavGraph(
        navHostController = navController,
        snackbarViewModel = snackbarViewModel,
        mainViewModel= viewModel
    )
}