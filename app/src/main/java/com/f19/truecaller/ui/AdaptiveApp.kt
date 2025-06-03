package com.f19.truecaller.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowWidthSizeClass
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.truecaller.navigation.NavGraph
import com.f19.truecaller.viewmodel.MainViewModel

@Composable
fun AdaptiveApp(
    viewModel: MainViewModel,
    snackbarViewModel: AppSnackbarViewModel,
) {
    val navController = rememberNavController()

    NavGraph(
        navHostController = navController,
        snackbarViewModel = snackbarViewModel
    )
}