package com.f19.home_container

import androidx.compose.material3.SegmentedButtonDefaults.Icon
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
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowWidthSizeClass
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.navigation.compose.NavHost
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.f19.account.navigation.account
import com.f19.chat.conversation.navigation.conversation
import com.f19.contacts.navigation.contacts
import com.f19.phone.navigation.phone
import com.f19.setting.navigation.setting

// file: HomeContainer.kt

@Composable
fun HomeContainerScreen(
    navController: NavController        // chính là navHostController truyền từ NavGraph
) {
    // 1. Tạo một NavController riêng cho bottom-tabs
    val homeNavController = rememberNavController()

    // 2. Lấy thông tin adaptive window nếu cần (giống code của bạn)
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val customNavSuiteType = with(adaptiveInfo) {
        if (windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.EXPANDED) {
            NavigationSuiteType.NavigationDrawer
        } else {
            NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)
        }
    }

    // 3. State để lưu tab hiện tại (mặc định vào PHONE)
    var currentDestination by rememberSaveable { mutableStateOf(HomeContainerDestinations.PHONE) }

    // 4. Tạo NavigationSuiteScaffold (bottom tabs / drawer)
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
    ) {
        // 5. Bên trong scaffold, thêm một NavHost cho các tab
        NavHost(
            navController = homeNavController,
            startDestination = HomeContainerDestinations.PHONE.route
        ) {
                phone(navController = homeNavController)
                conversation(navController = homeNavController)
                contacts(navController = homeNavController)
                account(navController = homeNavController)
                setting(navController = homeNavController)
        }
    }
}
