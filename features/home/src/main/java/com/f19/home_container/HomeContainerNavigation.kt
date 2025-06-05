package com.f19.home_container

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowWidthSizeClass
import com.f19.common.constants.NavRoute
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.navigation.compose.NavHost
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.f19.account.navigation.account
import com.f19.contacts.navigation.contacts
import com.f19.message.navigation.message
import com.f19.phone.navigation.phone
import com.f19.setting.navigation.setting

fun NavGraphBuilder.homeContainer(
    navController: NavController
) {

//    composable(route = Destination.HomeContainer.path) {
//        HomeContainerRouter(
//            navController = navController,
//        )
//    }
    composable(route = NavRoute.HomeRoute.route) {
        var currentDestination by rememberSaveable { mutableStateOf(HomeContainerDestinations.PHONE) }
        val homeNavController = rememberNavController()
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
                HomeContainerDestinations.entries.forEach { tab ->
                    item(
                        label = { Text(text = stringResource(tab.label)) },
                        selected = (currentDestination == tab),
                        onClick = {
                            if (currentDestination == tab) {
                                // Nếu bấm lại tab đang chọn, pop về root của tab đó
                                homeNavController.navigate(tab.route) {
                                    popUpTo(homeNavController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            } else {
                                currentDestination = tab
                                homeNavController.navigate(tab.route) {
                                    popUpTo(homeNavController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Image(
                                painter = painterResource(id = tab.icon),
                                contentDescription = "Biểu tượng điện thoại",
                                modifier = Modifier
                                    .size(24.dp)
                            )
                        },
                    )
                }
            },
            layoutType = customNavSuiteType
        ){
            NavHost(
                navController = homeNavController,
                startDestination = HomeContainerDestinations.PHONE.route,
            ) {
                phone(navController = homeNavController)
                message(navController = homeNavController)
                contacts(navController = homeNavController)
                account(navController = homeNavController)
                setting(navController = homeNavController)
            }
        }

    }

}