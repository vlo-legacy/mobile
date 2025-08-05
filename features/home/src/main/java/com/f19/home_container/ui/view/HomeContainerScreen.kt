import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowWidthSizeClass
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.navigation.compose.NavHost
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.f19.contacts.navigation.contacts
import com.f19.phone.navigation.phone
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.f19.chat.conversation.navigation.conversation
import com.f19.chat.conversation.view.ConversationScreen
import com.f19.chat.conversation.viewmodel.ConversationViewModel
import com.f19.contacts.ui.view.ContactsScreen
import com.f19.contacts.ui.viewmodel.ContactsScreenViewModel
import com.f19.general_setting.setting.navigation.generalSetting
import com.f19.general_setting.setting.ui.view.GeneralSettingScreen
import com.f19.general_setting.setting.ui.viewmodel.GeneralSettingViewModel
import com.f19.phone.ui.view.PhoneScreen
import com.f19.phone.ui.viewmodel.PhoneScreenViewModel
import com.f19.home_container.HomeContainerDestinations
import com.f19.home_container.ui.viewmodel.HomeContainerViewModel
import com.f19.home_container.ui.view.compose.PermissionBottomSheet
import com.f19.home_container.ui.view.compose.PermissionLockScreen
import com.f19.home_container.ui.event.UIEvent
import com.f19.home_container.update.UpdateViewModel
import com.f19.home_container.update.UpdateState
import com.f19.home_container.update.UpdateSnackbar
import fzPoppins
import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import androidx.activity.ComponentActivity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.telecom.TelecomManager
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItemColors
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle

import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.navigation.compose.currentBackStackEntryAsState
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.common.utils.requestDefaultSmsRole
import com.f19.designsystem.components.textfield.AnimatedSearchField
import com.f19.diler_screen.ui.view.DialerScreen
import com.f19.home_container.ui.view.compose.NavigationDefaults
import com.f19.resource.R
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.shouldShowRationale

@RequiresApi(Build.VERSION_CODES.Q)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class, ExperimentalMaterialApi::class)
@Composable
fun HomeContainerScreen(
    viewModel: HomeContainerViewModel,
    navController: NavHostController,
    snackbarViewModel: AppSnackbarViewModel,
    updateViewModel: UpdateViewModel = hiltViewModel()
) {
//    val homeNavController = rememberNavController()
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
    var isDefaultSms by remember { mutableStateOf(false) } // Trạng thái cho SMS mặc định
    var shouldRequestSms by remember { mutableStateOf(false) } // Kiểm soát yêu cầu SMS
    var showKeyBoard by remember { mutableStateOf(false) }
    var showFastCall by remember { mutableStateOf(false) }

    // Trang hiện tại
    var currentTab by rememberSaveable { mutableStateOf(HomeContainerDestinations.PHONE) }
    

    // Cấu hình ứng dụng và trạng thái hiển thị bottom sheet
    val appConfig by viewModel.appConfig.collectAsState()
    val showSheet = appConfig?.isShowPermission ?: false

    // Initialize Update system
    val updateState by updateViewModel.updateState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current


    // Launcher cho app update
    val updateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        when (result.resultCode) {
            Activity.RESULT_OK -> { /* Update completed */ }
            Activity.RESULT_CANCELED -> { /* Update cancelled */ }
            else -> { /* Update failed */ }
        }
    }

    // Initialize UpdateManager
    LaunchedEffect(Unit) {
        updateViewModel.init()
        updateViewModel.setUpdateLauncher(updateLauncher)
        updateViewModel.checkForUpdates()
    }

    // Handle flexible update
    LaunchedEffect(updateState) {
        val currentUpdateState = updateState
        if (currentUpdateState is UpdateState.UpdateAvailable && !currentUpdateState.isImmediate && context is ComponentActivity) {
            // Xử lý flexible update
            updateViewModel.startFlexibleUpdate(context)
        }
    }


    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    updateViewModel.checkDownloadedOnResume()
                }
                Lifecycle.Event.ON_DESTROY -> {
                    updateViewModel.unregisterListener()
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val sheetState = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        skipHalfExpanded = true
    )

    BackHandler(enabled = showKeyBoard) {
        showKeyBoard = false
    }


    BackHandler(enabled = showFastCall) {
        showKeyBoard = false
        showFastCall = false
    }

    // Quyền cần thiết
    val permissionsState = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.READ_SMS,
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.RECEIVE_MMS,
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.SYSTEM_ALERT_WINDOW,
            Manifest.permission.ANSWER_PHONE_CALLS,
            Manifest.permission.SEND_SMS,
            Manifest.permission.FOREGROUND_SERVICE_DATA_SYNC,
            Manifest.permission.READ_PHONE_NUMBERS
        )
    )

    // Launcher cho quyền Dialer
    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            isDefaultDialer = true
            Log.d("HomeContainerScreen", "Quyền Dialer mặc định được cấp")
        } else {
            Log.w("HomeContainerScreen", "Quyền Dialer mặc định không được cấp")
        }
    }

    // Launcher cho quyền SMS
    val smsRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            isDefaultSms = true
            Log.d("HomeContainerScreen", "Quyền SMS mặc định được cấp")
        } else {
            Log.w("HomeContainerScreen", "Quyền SMS mặc định không được cấp")
            // Cho phép tiếp tục ngay cả khi không cấp quyền
        }
    }

    // Danh sách quyền bắt buộc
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

    // Hàm kiểm tra Dialer mặc định
    fun isDefaultDialer(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = context.getSystemService(RoleManager::class.java)!!
            rm.isRoleHeld(RoleManager.ROLE_DIALER)
        } else {
            val tm = context.getSystemService(TelecomManager::class.java)!!
            tm.defaultDialerPackage == context.packageName
        }
    }

    // Yêu cầu quyền Dialer
    LaunchedEffect(allMandatoryGranted) {
        if (allMandatoryGranted) {
            val roleManager = context.getSystemService(RoleManager::class.java)!!
            if (roleManager.isRoleAvailable(RoleManager.ROLE_DIALER) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_DIALER)
            ) {
                val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                roleLauncher.launch(intent)
            }
            if (roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
            ) {
                val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
                roleLauncher.launch(intent)
            }
        }
    }

    // Yêu cầu quyền SMS khi cần (thủ công qua nút)
    LaunchedEffect(shouldRequestSms) {
        if (shouldRequestSms && allMandatoryGranted) {
            requestDefaultSmsRole(context, smsRoleLauncher) { granted ->
                isDefaultSms = granted
                shouldRequestSms = false // Đặt lại sau khi hoàn thành
            }
        }
    }


// Xử lý sự kiện từ ViewModel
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

    // Cập nhật kết quả quyền
    LaunchedEffect(allMandatoryGranted, permanentlyDenied) {
        if (showSheet) {
            viewModel.onPermissionsResult(allMandatoryGranted, permanentlyDenied)
        }
    }

    // Hiển thị/ẩn bottom sheet
    LaunchedEffect(showSheet) {
        if (showSheet) {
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

            val layoutType = NavigationSuiteScaffoldDefaults
                .calculateFromAdaptiveInfo(currentWindowAdaptiveInfo())
            val navigationSuiteItemColors = NavigationSuiteItemColors(
                navigationBarItemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NavigationDefaults.navigationSelectedItemColor(),
                    unselectedIconColor = NavigationDefaults.navigationContentColor(),
                    selectedTextColor = NavigationDefaults.navigationSelectedItemColor(),
                    unselectedTextColor = NavigationDefaults.navigationContentColor(),
                    indicatorColor = NavigationDefaults.navigationIndicatorColor(),
                ),
                navigationRailItemColors = NavigationRailItemDefaults.colors(
                    selectedIconColor = NavigationDefaults.navigationSelectedItemColor(),
                    unselectedIconColor = NavigationDefaults.navigationContentColor(),
                    selectedTextColor = NavigationDefaults.navigationSelectedItemColor(),
                    unselectedTextColor = NavigationDefaults.navigationContentColor(),
                    indicatorColor = NavigationDefaults.navigationIndicatorColor(),
                ),
                navigationDrawerItemColors = NavigationDrawerItemDefaults.colors(
                    selectedIconColor = NavigationDefaults.navigationSelectedItemColor(),
                    unselectedIconColor = NavigationDefaults.navigationContentColor(),
                    selectedTextColor = NavigationDefaults.navigationSelectedItemColor(),
                    unselectedTextColor = NavigationDefaults.navigationContentColor(),
                ),
            )


            NavigationSuiteScaffold(
                navigationSuiteItems = {
                    NiaNavigationSuiteScope(
                        navigationSuiteScope = this,
                        navigationSuiteItemColors = navigationSuiteItemColors,
                    ).run({
                        HomeContainerDestinations.entries.forEach { tab ->
                            val selected = (currentTab == tab)
                            item(
                                selected = selected,
                                onClick = {
                                    currentTab = tab
                                },
                                icon = {
                                    Icon(
                                        painter = painterResource(id = tab.icon),
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                selectedIcon = {
                                    Icon(
                                        painter = painterResource(id = tab.icon),
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = { Text(stringResource(tab.label)) },
                            )
                        }
                    })
                },
                layoutType = layoutType,
                containerColor = Color.Transparent,
                navigationSuiteColors = NavigationSuiteDefaults.colors(
                    navigationBarContainerColor = Color.White,
                ),
                modifier = Modifier,
            ) {
                Column(modifier = Modifier.fillMaxSize().background(color = Color.White)){
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            val direction = if (targetState.ordinal > initialState.ordinal) {
                                // Chuyển sang tab bên phải
                                1
                            } else {
                                // Chuyển sang tab bên trái
                                -1
                            }
                            
                            ContentTransform(
                                targetContentEnter = slideInHorizontally(
                                    animationSpec = tween(300),
                                    initialOffsetX = { fullWidth -> fullWidth * direction }
                                ) + fadeIn(animationSpec = tween(300)),
                                initialContentExit = slideOutHorizontally(
                                    animationSpec = tween(300),
                                    targetOffsetX = { fullWidth -> -fullWidth * direction }
                                ) + fadeOut(animationSpec = tween(300))
                            )
                        }
                    ) { tab ->
                        when (tab) {
                            HomeContainerDestinations.PHONE -> {
                                // Hiển thị PhoneScreen trực tiếp
                                PhoneScreen(
                                    navController = navController,
                                    viewModel = hiltViewModel<PhoneScreenViewModel>(),
                                    snackbarViewModel = snackbarViewModel,
                                    showKeyBoard = { showKeyBoard = !showKeyBoard }
                                )
                            }
                            HomeContainerDestinations.CONVERSATION -> {
                                // Hiển thị ConversationScreen trực tiếp
                                ConversationScreen(
                                    viewModel = hiltViewModel<ConversationViewModel>(),
                                    navController = navController
                                )
                            }
                            HomeContainerDestinations.CONTACTS -> {
                                // Hiển thị ContactsScreen trực tiếp
                                ContactsScreen(
                                    viewModel = hiltViewModel<ContactsScreenViewModel>(),
                                    navController = navController
                                )
                            }
                            HomeContainerDestinations.SETTING -> {
                                // Hiển thị GeneralSettingScreen trực tiếp
                                GeneralSettingScreen(
                                    viewModel = hiltViewModel<GeneralSettingViewModel>(),
                                    navController = navController
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PermissionLockScreen(
                    onContinue = { viewModel.onManageClicked() },
                    privacyPolicyUrl = "",
                    eulaUrl = ""
                )
                Button(
                    onClick = { shouldRequestSms = true },
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text("Đặt làm ứng dụng SMS mặc định")
                }
            }
        }
        if(showKeyBoard){
            DialerScreen(showKeyBoard={showKeyBoard=!showKeyBoard}, showFastCall = {showFastCall=!showFastCall},navController=navController)
        }

        // Update Snackbar
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            UpdateSnackbar(
                updateState = updateState,
                onCompleteUpdate = {
                    updateViewModel.completeUpdate()
                }
            )
        }
    }
}

class NiaNavigationSuiteScope internal constructor(
    private val navigationSuiteScope: NavigationSuiteScope,
    private val navigationSuiteItemColors: NavigationSuiteItemColors,
) {
    fun item(
        selected: Boolean,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        icon: @Composable () -> Unit,
        selectedIcon: @Composable () -> Unit = icon,
        label: @Composable (() -> Unit)? = null,
    ) = navigationSuiteScope.item(
        selected = selected,
        onClick = onClick,
        icon = if (selected) selectedIcon else icon,
        label = label,
        colors = navigationSuiteItemColors,
        modifier = modifier,
    )
}