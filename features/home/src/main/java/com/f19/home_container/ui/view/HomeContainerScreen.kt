package com.f19.home_container.ui.view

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.navigation.compose.NavHost
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.f19.account.navigation.account
import com.f19.contacts.navigation.contacts
import com.f19.phone.navigation.phone
import com.f19.setting.navigation.setting
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import com.f19.home_container.HomeContainerDestinations
import com.f19.home_container.ui.viewmodel.HomeContainerViewModel
import com.f19.home_container.ui.view.compose.PermissionBottomSheet
import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import com.f19.home_container.ui.event.UIEvent
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.shouldShowRationale
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.LocalRippleConfiguration
import androidx.compose.material.MaterialTheme
import androidx.compose.material.RippleConfiguration
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.NavigationDrawerItemColors
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItemColors
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.f19.chat.conversation.navigation.conversation
import com.f19.general_setting.setting.navigation.generalSetting
import com.f19.home_container.ui.view.compose.PermissionLockScreen
import fzPoppins


@RequiresApi(Build.VERSION_CODES.Q)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class,
    ExperimentalMaterialApi::class
)
@Composable
fun HomeContainerScreen(
    viewModel: HomeContainerViewModel,
    navController: NavController,
) {
    val homeNavController = rememberNavController()

    val adaptiveInfo = currentWindowAdaptiveInfo()
    val customNavSuiteType = with(adaptiveInfo) {
        if (windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.EXPANDED) {
            NavigationSuiteType.NavigationDrawer
        } else {
            NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)
        }
    }

    val context = LocalContext.current

    //page
    var currentDestination by rememberSaveable { mutableStateOf(HomeContainerDestinations.PHONE) }

    //
    val appConfig by viewModel.appConfig.collectAsState()
    val showSheet = (appConfig?.isShowPermission)

    val sheetState = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        skipHalfExpanded = true
    )

    val permissionsState = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.READ_SMS,
            Manifest.permission.RECEIVE_SMS, // Added from original code
            Manifest.permission.RECEIVE_MMS,
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.SYSTEM_ALERT_WINDOW,
            Manifest.permission.ANSWER_PHONE_CALLS,

        )
    )

    val roleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // App đã được cấp quyền Call Screening
        }
    }

    val mandatory = listOf(
        Manifest.permission.CALL_PHONE,
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.READ_CONTACTS
    ).map { perm ->
        permissionsState.permissions.first { it.permission == perm }
    }
    val allMandatoryGranted = mandatory.all { it.status.isGranted }
    val permanentlyDenied = mandatory.any {
        !it.status.isGranted && !it.status.shouldShowRationale
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { evt ->
            when (evt) {
                UIEvent.RequestPermissions ->{
                    permissionsState.launchMultiplePermissionRequest()
                    val roleManager = context.getSystemService(RoleManager::class.java)
                    if (!roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
                        val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
                        roleLauncher.launch(intent)
                    }
                }


                UIEvent.OpenSettings -> {
                    val i = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null)
                    )
                    context.startActivity(i)
                }
            }
        }
    }

    LaunchedEffect(allMandatoryGranted, permanentlyDenied) {
        if (showSheet == true) {
            viewModel.onPermissionsResult(allMandatoryGranted, permanentlyDenied)
        }
    }


    LaunchedEffect(showSheet) {
        if (showSheet == true) {
            sheetState.show()
        } else {
            sheetState.hide()
        }
    }

    ModalBottomSheetLayout(
        sheetState = sheetState,
        sheetBackgroundColor = Color(0xFFFFFFFF),
        sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        sheetContent = {
            PermissionBottomSheet(
                onAccept = {
                    viewModel.onAcceptClicked()
                },
                onManage = {
                    viewModel.onManageClicked()
                },
                onDismiss = {
                }
            )
        }
    ) {
        if (allMandatoryGranted) {
            NavigationSuiteScaffold(

                navigationSuiteColors = NavigationSuiteDefaults.colors(
                    navigationBarContainerColor = Color.White,

                    ),
                containerColor = Color.Black,
                contentColor = Color.Black,
                navigationSuiteItems = {
                    HomeContainerDestinations.entries.forEach { tab ->
                        val selected = (currentDestination == tab)
                        item(
                            label = {
                                Text(
                                    text = stringResource(tab.label), style = TextStyle(
                                        fontSize = 10.sp,
                                        lineHeight = 14.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(500),
                                        color = if (selected) Color(0xFF24A85D) else Color(
                                            0xFF8E8E93
                                        ),

                                        )
                                )
                            },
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
                                Box(
                                    modifier = Modifier
                                        .width(40.dp)
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(color = if (selected) Color(0xffD0FECF) else Color.Transparent)
                                        .border(
                                            width = 1.dp,
                                            color = Color.Transparent,
                                            shape = RoundedCornerShape(16.dp)

                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = tab.icon),
                                        contentDescription = "Biểu tượng điện thoại",
                                        modifier = Modifier
                                            .size(24.dp),
                                        colorFilter = ColorFilter.tint(
                                            if (selected) Color(0xFF15603E) else Color(0xFF8E8E93)
                                        )

                                    )
                                }
                            },
                        )
                    }
                },
                layoutType = customNavSuiteType
            ) {
                NavHost(
                    navController = homeNavController,
                    startDestination = HomeContainerDestinations.PHONE.route
                ) {
                    phone(navController = navController)
                    conversation(navController = navController)
                    contacts(navController = navController)
                    account(navController = navController)
                    generalSetting(navController = navController)
                }
            }
        } else {
            PermissionLockScreen(
                onContinue = {
                    viewModel.onManageClicked()
                },
                privacyPolicyUrl = "",
                eulaUrl = ""
            )
        }
    }


}

//private object NoRippleTheme :RippleTheme{
//    @Composable
//    override fun defaultColor()=Color.Unspecified
//
//    @Composable
//    override fun rippleAlpha(): RippleAlpha {
//        return  RippleAlpha(0.0f,0.0f,0.0f,0.0f)
//    }
//
//}