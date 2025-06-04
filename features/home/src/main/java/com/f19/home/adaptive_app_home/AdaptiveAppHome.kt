package com.f19.home.adaptive_app_home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import com.f19.home.view_model.HomeViewModel
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowWidthSizeClass
import com.f19.home.constants.AppDestinations

@Composable
fun AdaptiveAppHome(
    viewModel: HomeViewModel,
) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.PHONE) }
    val navController = rememberNavController()
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val customNavSuiteType = with(adaptiveInfo) {
        if (windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.EXPANDED) {
            NavigationSuiteType.NavigationDrawer
        } else {
            NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)
        }
    }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    label = { Text(text = stringResource(it.label)) },
                    selected = currentDestination == it,
                    onClick = {
                        if (currentDestination == it) {
                            navController.navigate(it.route)
                        } else {
                            currentDestination = it
                            navController.navigate(it.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = it.icon,
                            contentDescription = null
                        )
                    }
                )

            }

        },
        layoutType = customNavSuiteType,
    ) {
        NavGraph(
            navHostController = navController,
        )
    }
}