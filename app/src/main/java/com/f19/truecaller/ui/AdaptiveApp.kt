package com.f19.truecaller.ui

import androidx.compose.foundation.Image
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowWidthSizeClass
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.truecaller.constants.AppDestinations
import com.f19.truecaller.navigation.NavGraph
import com.f19.truecaller.viewmodel.MainViewModel
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.f19.resource.R

//@Composable
//fun AdaptiveApp(
//    viewModel: MainViewModel,
//    snackbarViewModel: AppSnackbarViewModel,
//) {
//    val navController = rememberNavController()
//
//    NavGraph(
//        navHostController = navController,
//        snackbarViewModel = snackbarViewModel
//    )
//}
@Composable
fun AdaptiveApp(
    viewModel: MainViewModel,
    snackbarViewModel: AppSnackbarViewModel,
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
                        Image(
                            painter = painterResource(id = it.icon),
                            contentDescription = "Biểu tượng điện thoại",
                            modifier = Modifier
                                .size(24.dp)
//                            .clickable(
//                                onClick = { focusManager.clearFocus() },
//                                indication = null,
//                                interactionSource = remember { MutableInteractionSource() }
//                            )
                        )
//                        Image(
//                            painter = painterResource(id = R.drawable.image_phone),)
//                        Icon(
//                            imageVector = it.icon,
//                            contentDescription = null
//                        )
                    }
                )

            }

        },
        layoutType = customNavSuiteType,
    ) {
        NavGraph(
            navHostController = navController,
            snackbarViewModel = snackbarViewModel
        )
    }
}