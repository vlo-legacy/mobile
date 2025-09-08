import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItemColors
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastAll
import androidx.compose.ui.util.fastAny
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.f19.chat.conversation.view.ConversationScreen
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.common.utils.requestDefaultSmsRole
import com.f19.contacts.ui.view.ContactsScreen
import com.f19.designsystem.components.rememberSavableState
import com.f19.diler_screen.ui.view.DialerScreen
import com.f19.general_setting.setting.ui.view.GeneralSettingScreen
import com.f19.home_container.HomeContainerDestinations
import com.f19.home_container.ui.event.UIEvent
import com.f19.home_container.ui.view.compose.NavigationDefaults
import com.f19.home_container.ui.view.compose.PermissionLockScreen
import com.f19.home_container.ui.viewmodel.HomeContainerViewModel
import com.f19.home_container.update.UpdateSnackbar
import com.f19.home_container.update.UpdateState
import com.f19.home_container.update.UpdateViewModel
import com.f19.phone.ui.view.PhoneScreen
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.collectLatest
import org.greenrobot.eventbus.EventBus
import com.f19.call.model.Events

@RequiresApi(Build.VERSION_CODES.Q)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun HomeContainerScreen(
    viewModel: HomeContainerViewModel,
    navController: NavHostController,
    snackbarViewModel: AppSnackbarViewModel,
    updateViewModel: UpdateViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var shouldRequestSms by remember { mutableStateOf(false) } // Kiểm soát yêu cầu SMS
    var showKeyBoard by remember { mutableStateOf(false) }
    var showFastCall by remember { mutableStateOf(false) }

    // Trang hiện tại
    var currentTab by rememberSaveable { mutableStateOf(HomeContainerDestinations.PHONE) }

    // Initialize Update system
    val updateState by updateViewModel.updateState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current


    // Launcher cho app update
    val updateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { _ -> }

    val mandatoryPermissions = remember {
        listOf(
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_PHONE_NUMBERS
        )
    }

    val nonMandatoryPermissions = remember {
        listOf(
            Manifest.permission.READ_SMS,
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.RECEIVE_MMS,
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.SYSTEM_ALERT_WINDOW,
            Manifest.permission.ANSWER_PHONE_CALLS,
            Manifest.permission.SEND_SMS,
            Manifest.permission.FOREGROUND_SERVICE_DATA_SYNC,
            Manifest.permission.FOREGROUND_SERVICE_PHONE_CALL
        )
    }

    var allMandatoryGranted by rememberSavableState {
        mandatoryPermissions.all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    // Initialize UpdateManager
    LaunchedEffect(Unit) {
        updateViewModel.init()
        updateViewModel.setUpdateLauncher(updateLauncher)
        updateViewModel.checkForUpdates()

        activity?.let {
            val params = ConsentRequestParameters
                .Builder()
                .setConsentDebugSettings(
                    ConsentDebugSettings.Builder(activity)
//                        .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
//                        .addTestDeviceHashedId("1D111B673D53E88CB443993634D2D6EF")
                        .build()
                )
                .build()

            val consentInformation = UserMessagingPlatform.getConsentInformation(activity)
            consentInformation.requestConsentInfoUpdate(
                activity,
                params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                        viewModel.triggerRequestPermission()
                    }
                },
                {
                    viewModel.triggerRequestPermission()
                }
            )
        }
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

                    allMandatoryGranted = mandatoryPermissions.all { permission ->
                        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
                    }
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


    BackHandler(enabled = showKeyBoard) {
        showKeyBoard = false
    }


    BackHandler(enabled = showFastCall) {
        showKeyBoard = false
        showFastCall = false
    }

    val mandatoryPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        allMandatoryGranted = results.all { entry -> entry.value }
    }

    val nonMandatoryPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ -> }

    val smsRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ -> }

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

            EventBus.getDefault().post(Events.InitCallLogIfPermissionGranted)
        }
    }

    LaunchedEffect(shouldRequestSms) {
        if (shouldRequestSms && allMandatoryGranted) {
            requestDefaultSmsRole(context, smsRoleLauncher) { granted ->
                shouldRequestSms = false
            }
        }
    }


    // Xử lý sự kiện từ ViewModel
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { evt ->
            when (evt) {
                UIEvent.RequestPermissions -> {
                    if (mandatoryPermissions.fastAll { activity?.shouldShowRequestPermissionRationale(it) == false })
                        mandatoryPermissionLauncher.launch(mandatoryPermissions.toTypedArray())
                    if (nonMandatoryPermissions.fastAny { activity?.shouldShowRequestPermissionRationale(it) == false })
                        nonMandatoryPermissionLauncher.launch(nonMandatoryPermissions.toTypedArray())
                }

                UIEvent.RequestMandatoryPermissions -> {
                    if (mandatoryPermissions.fastAll { activity?.shouldShowRequestPermissionRationale(it) == false })
                        mandatoryPermissionLauncher.launch(mandatoryPermissions.toTypedArray())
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = Color.White)
            ) {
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
                                viewModel = hiltViewModel(),
                                snackbarViewModel = snackbarViewModel,
                                showKeyBoard = { showKeyBoard = !showKeyBoard }
                            )
                        }

                        HomeContainerDestinations.CONVERSATION -> {
                            // Hiển thị ConversationScreen trực tiếp
                            ConversationScreen(
                                viewModel = hiltViewModel(),
                                navController = navController
                            )
                        }

                        HomeContainerDestinations.CONTACTS -> {
                            // Hiển thị ContactsScreen trực tiếp
                            ContactsScreen(
                                viewModel = hiltViewModel(),
                                navController = navController,
                                snackbarViewModel = snackbarViewModel,
                            )
                        }

                        HomeContainerDestinations.SETTING -> {
                            // Hiển thị GeneralSettingScreen trực tiếp
                            GeneralSettingScreen(
                                viewModel = hiltViewModel(),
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
                onContinue = {
                    if (mandatoryPermissions.fastAll { activity?.shouldShowRequestPermissionRationale(it) == false }) {
                        viewModel.triggerRequestPermission(mandatoryOnly = true)
                    } else {
                        viewModel.triggerOpenSetting()
                    }
                },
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
    if (showKeyBoard) {
        DialerScreen(showKeyBoard = { showKeyBoard = !showKeyBoard }, showFastCall = { showFastCall = !showFastCall }, navController = navController)
    }

    // Update Snackbar
//    Box(
//        modifier = Modifier.fillMaxSize(),
//        contentAlignment = Alignment.BottomCenter
//    ) {
//        UpdateSnackbar(
//            updateState = updateState,
//            onCompleteUpdate = {
//                updateViewModel.completeUpdate()
//            }
//        )
//    }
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