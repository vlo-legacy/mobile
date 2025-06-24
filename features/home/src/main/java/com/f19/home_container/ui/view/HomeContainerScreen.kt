package com.f19.home_container.ui.view

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.provider.Telephony
import android.telecom.TelecomManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat.getSystemService
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowWidthSizeClass
import com.f19.account.navigation.account
import com.f19.chat.conversation.navigation.conversation
import com.f19.contacts.navigation.contacts
import com.f19.general_setting.setting.navigation.generalSetting
import com.f19.home_container.HomeContainerDestinations
import com.f19.home_container.ui.event.UIEvent
import com.f19.home_container.ui.view.compose.PermissionBottomSheet
import com.f19.home_container.ui.view.compose.PermissionLockScreen
import com.f19.phone.navigation.phone
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.shouldShowRationale
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material3.ExperimentalMaterial3Api
import com.f19.home_container.ui.viewmodel.HomeContainerViewModel
import fzPoppins

@RequiresApi(Build.VERSION_CODES.Q)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class, ExperimentalMaterialApi::class)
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
    var isDefaultDialer by remember { mutableStateOf(false) }
    var isDefaultSms by remember { mutableStateOf(false) }
    var currentDestination by rememberSaveable { mutableStateOf(HomeContainerDestinations.PHONE) }

    // Kiểm tra trạng thái Default SMS
    fun isDefaultSms(context: Context): Boolean {
        val isDefault = Telephony.Sms.getDefaultSmsPackage(context) == context.packageName
        Log.d("HomeContainerScreen", "Is Default SMS: $isDefault")
        return isDefault
    }

    // Launcher để xử lý kết quả yêu cầu vai trò SMS
    val smsRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val granted = isDefaultSms(context)
        isDefaultSms = granted
        Log.d("HomeContainerScreen", "Default SMS role granted: $granted")
        if (!granted) {
            Log.w("HomeContainerScreen", "Failed to set as Default SMS App")
        }
    }

    val permissionsState = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.READ_SMS,
            Manifest.permission.SEND_SMS,
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.RECEIVE_MMS,
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.SYSTEM_ALERT_WINDOW,
            Manifest.permission.ANSWER_PHONE_CALLS,
        )
    )

    val mandatoryPermissions = listOf(
        Manifest.permission.CALL_PHONE,
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.READ_SMS,
        Manifest.permission.SEND_SMS,
        Manifest.permission.RECEIVE_SMS
    ).map { perm ->
        permissionsState.permissions.first { it.permission == perm }
    }
    val allMandatoryGranted = mandatoryPermissions.all { it.status.isGranted }
    val permanentlyDenied = mandatoryPermissions.any {
        !it.status.isGranted && !it.status.shouldShowRationale
    }

    // Debug quyền
    LaunchedEffect(permissionsState) {
        Log.d("HomeContainerScreen", "Permissions state: $permissionsState")
        mandatoryPermissions.forEach { perm ->
            Log.d("HomeContainerScreen", "${perm.permission} granted: ${perm.status.isGranted}, rationale: ${perm.status.shouldShowRationale}")
        }
        Log.d("HomeContainerScreen", "All mandatory granted: $allMandatoryGranted")
    }

    // Kiểm tra và yêu cầu vai trò SMS mặc định
    LaunchedEffect(allMandatoryGranted) {
        if (allMandatoryGranted) {
            isDefaultSms = isDefaultSms(context)
            if (!isDefaultSms) {
                Log.d("HomeContainerScreen", "Requesting Default SMS role")
                requestDefaultSmsRole(context, smsRoleLauncher)
            }
        } else {
            Log.d("HomeContainerScreen", "Requesting permissions")
            permissionsState.launchMultiplePermissionRequest()
        }
    }

    // Xử lý trường hợp quyền bị từ chối vĩnh viễn
    LaunchedEffect(permanentlyDenied) {
        if (permanentlyDenied) {
            Log.d("HomeContainerScreen", "Some permissions permanently denied, opening settings")
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
            context.startActivity(intent)
        }
    }

    val appConfig by viewModel.appConfig.collectAsState()
    val showSheet = (appConfig?.isShowPermission)
    val sheetState = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        skipHalfExpanded = true
    )

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            isDefaultDialer = true
            Log.d("HomeContainerScreen", "Default Dialer role granted")
        } else {
            Log.w("HomeContainerScreen", "Default Dialer role not granted")
        }
    }

    fun isDefaultDialer(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = context.getSystemService(android.app.role.RoleManager::class.java)!!
            rm.isRoleHeld(android.app.role.RoleManager.ROLE_DIALER)
        } else {
            val tm = context.getSystemService(TelecomManager::class.java)!!
            tm.defaultDialerPackage == context.packageName
        }
    }

    val roleLauncher2 = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val granted = isDefaultDialer(context)
        Log.d("DefaultDialerStatus", "Is default now? $granted")
    }

    LaunchedEffect(allMandatoryGranted) {
        if (allMandatoryGranted) {
            val roleManager = context.getSystemService(android.app.role.RoleManager::class.java)!!
            if (roleManager.isRoleAvailable(android.app.role.RoleManager.ROLE_DIALER)
                && !roleManager.isRoleHeld(android.app.role.RoleManager.ROLE_DIALER)
            ) {
                val intent = roleManager.createRequestRoleIntent(android.app.role.RoleManager.ROLE_DIALER)
                roleLauncher2.launch(intent)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { evt ->
            when (evt) {
                UIEvent.RequestPermissions -> {
                    permissionsState.launchMultiplePermissionRequest()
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
                onAccept = { viewModel.onAcceptClicked() },
                onManage = { viewModel.onManageClicked() },
                onDismiss = {}
            )
        }
    ) {
        if (allMandatoryGranted) {
            NavigationSuiteScaffold(
                containerColor = Color.Black,
                contentColor = Color.Black,
                navigationSuiteItems = {
                    HomeContainerDestinations.entries.forEach { tab ->
                        val selected = (currentDestination == tab)
                        item(
                            label = {
                                Text(
                                    text = stringResource(tab.label),
                                    style = TextStyle(
                                        fontSize = 10.sp,
                                        lineHeight = 14.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(500),
                                        color = if (selected) Color(0xFF24A85D) else Color(0xFF8E8E93),
                                    )
                                )
                            },
                            selected = selected,
                            onClick = {
                                if (currentDestination == tab) {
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
                                        contentDescription = "Biểu tượng ${tab.label}",
                                        modifier = Modifier.size(24.dp),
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
                onContinue = { viewModel.onManageClicked() },
                privacyPolicyUrl = "",
                eulaUrl = ""
            )
        }
    }
}

fun requestDefaultSmsRole(context: Context, launcher: ActivityResultLauncher<Intent>) {
    val intent = Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT).apply {
        putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, context.packageName)
    }
    try {
        Log.d("HomeContainerScreen", "Launching Default SMS role request with package: ${context.packageName}")
        launcher.launch(intent)
    } catch (e: ActivityNotFoundException) {
        Log.e("HomeContainerScreen", "Không thể mở cài đặt SMS mặc định: ${e.message}")
        val settingsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        try {
            context.startActivity(settingsIntent)
            Log.d("HomeContainerScreen", "Opened app settings as fallback")
        } catch (e: ActivityNotFoundException) {
            Log.e("HomeContainerScreen", "Không thể mở cài đặt ứng dụng: ${e.message}")
        }
    }
}