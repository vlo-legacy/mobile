//import android.Manifest
//import android.content.Intent
//import android.content.pm.PackageManager
//import android.net.Uri
//import android.os.Build
//import android.provider.Settings
//import android.util.Log
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.BackHandler
//import androidx.activity.compose.LocalActivity
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.annotation.RequiresApi
//import androidx.compose.animation.AnimatedContent
//import androidx.compose.animation.ContentTransform
//import androidx.compose.animation.core.tween
//import androidx.compose.animation.fadeIn
//import androidx.compose.animation.fadeOut
//import androidx.compose.animation.slideInHorizontally
//import androidx.compose.animation.slideOutHorizontally
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.size
//import androidx.compose.material.ExperimentalMaterialApi
//import androidx.compose.material3.ExperimentalMaterial3Api
//import androidx.compose.material3.Icon
//import androidx.compose.material3.NavigationBarItemDefaults
//import androidx.compose.material3.NavigationDrawerItemDefaults
//import androidx.compose.material3.NavigationRailItemDefaults
//import androidx.compose.material3.Text
//import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
//import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
//import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItemColors
//import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
//import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
//import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScope
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.DisposableEffect
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.collectAsState
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.saveable.rememberSaveable
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.res.stringResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.compose.ui.util.fastAll
//import androidx.compose.ui.util.fastAny
//import androidx.core.content.ContextCompat
//import androidx.hilt.navigation.compose.hiltViewModel
//import androidx.lifecycle.DefaultLifecycleObserver
//import androidx.lifecycle.Lifecycle
//import androidx.lifecycle.LifecycleEventObserver
//import androidx.lifecycle.LifecycleOwner
//import androidx.lifecycle.compose.LocalLifecycleOwner
//import androidx.lifecycle.compose.collectAsStateWithLifecycle
//import androidx.navigation.NavHostController
//import com.f19.call.model.Events
//import com.f19.common.constants.Destination
//import com.f19.common.constants.Destination.MessageDetail
//import com.f19.common.snackbarhost.AppSnackbarViewModel
//import com.f19.common.utils.handleCallScreeningResult
//import com.f19.common.utils.requestDefaultCallScreening
//import com.f19.contacts.ui.view.ContactsScreen
//import com.f19.designsystem.components.rememberSavableState
//import com.f19.diler_screen.ui.view.DialerScreen
//import com.f19.general_setting.setting.ui.view.GeneralSettingScreen
//import com.f19.home_container.HomeContainerDestinations
//import com.f19.home_container.ui.event.UIEvent
//import com.f19.home_container.ui.view.compose.NavigationDefaults
//import com.f19.home_container.ui.view.compose.PermissionLockScreen
//import com.f19.home_container.ui.viewmodel.HomeContainerViewModel
//import com.f19.home_container.update.UpdateState
//import com.f19.home_container.update.UpdateViewModel
//import com.f19.message.presentation.conversationList.MessageListScreenV2
//import com.f19.phone.ui.view.PhoneScreen
//import com.f19.report_bank_account.list_blacklist_bank_account.ListBlacklistBankAccountScreen
//import com.google.android.ump.ConsentDebugSettings
//import com.google.android.ump.ConsentRequestParameters
//import com.google.android.ump.UserMessagingPlatform
//import kotlinx.coroutines.flow.collectLatest
//import org.greenrobot.eventbus.EventBus
//
//@RequiresApi(Build.VERSION_CODES.Q)
//@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
//@Composable
//fun HomeContainerScreen(
//    viewModel: HomeContainerViewModel,
//    navController: NavHostController,
//    snackbarViewModel: AppSnackbarViewModel,
//    updateViewModel: UpdateViewModel = hiltViewModel(),
//) {
//    val context = LocalContext.current
//    val activity = LocalActivity.current
//    var showKeyBoard by remember { mutableStateOf(false) }
//    var showFastCall by remember { mutableStateOf(false) }
//
//    val state by viewModel.state.collectAsState()
//
//    val currentContact by viewModel.contact.collectAsState()
//
//    // Trang hiện tại
//    var currentTab by rememberSaveable {
//        mutableStateOf(
//            if (currentContact.isNotEmpty()) HomeContainerDestinations.CONVERSATION
//            else HomeContainerDestinations.PHONE
//        )
//    }
//    // Initialize Update system
//    val updateState by updateViewModel.updateState.collectAsStateWithLifecycle()
//    val lifecycleOwner = LocalLifecycleOwner.current
//
//    LaunchedEffect(currentTab) {
//        if (currentTab != HomeContainerDestinations.CONVERSATION && currentContact.isNotEmpty()) {
//            viewModel.setContact("")
//        }
//    }
//
//    // Launcher cho app update
//    val updateLauncher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.StartIntentSenderForResult()
//    ) { _ -> }
//
//    val mandatoryPermissions = remember {
//        listOf(
//            Manifest.permission.CALL_PHONE,
//            Manifest.permission.READ_CALL_LOG,
//            Manifest.permission.READ_CONTACTS,
//            Manifest.permission.WRITE_CONTACTS,
//            Manifest.permission.READ_PHONE_STATE,
//            Manifest.permission.READ_PHONE_NUMBERS,
//        )
//    }
//
//    val nonMandatoryPermissions = remember {
//        listOf(
//            Manifest.permission.POST_NOTIFICATIONS,
//            Manifest.permission.SYSTEM_ALERT_WINDOW,
//            Manifest.permission.ANSWER_PHONE_CALLS,
//            Manifest.permission.FOREGROUND_SERVICE_DATA_SYNC,
//            Manifest.permission.FOREGROUND_SERVICE_PHONE_CALL
//        )
//    }
//
//    var allMandatoryGranted by rememberSavableState {
//        mandatoryPermissions.all { permission ->
//            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
//        }
//    }
//
//    // Initialize UpdateManager
//    LaunchedEffect(Unit) {
//        updateViewModel.init()
//        updateViewModel.setUpdateLauncher(updateLauncher)
//        updateViewModel.checkForUpdates()
//
//        activity?.let {
//            val params = ConsentRequestParameters
//                .Builder()
//                .setConsentDebugSettings(
//                    ConsentDebugSettings.Builder(activity)
////                        .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
////                        .addTestDeviceHashedId("1D111B673D53E88CB443993634D2D6EF")
//                        .build()
//                )
//                .build()
//
//            val consentInformation = UserMessagingPlatform.getConsentInformation(activity)
//            consentInformation.requestConsentInfoUpdate(
//                activity,
//                params,
//                {
//                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
//                        viewModel.triggerRequestPermission()
//                    }
//                },
//                {
//                    viewModel.triggerRequestPermission()
//                }
//            )
//        }
//    }
//
//    LaunchedEffect(updateState) {
//        val currentUpdateState = updateState
//        if (currentUpdateState is UpdateState.UpdateAvailable && !currentUpdateState.isImmediate && context is ComponentActivity) {
//            updateViewModel.startFlexibleUpdate(context)
//        }
//    }
//
//    DisposableEffect(lifecycleOwner) {
//        val observer = LifecycleEventObserver { _, event ->
//            when (event) {
//                Lifecycle.Event.ON_RESUME -> {
//                    updateViewModel.checkDownloadedOnResume()
//
//                    allMandatoryGranted = mandatoryPermissions.all { permission ->
//                        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
//                    }
//                }
//
//                Lifecycle.Event.ON_DESTROY -> {
//                    updateViewModel.unregisterListener()
//                }
//
//                else -> {}
//            }
//        }
//        lifecycleOwner.lifecycle.addObserver(observer)
//        onDispose {
//            lifecycleOwner.lifecycle.removeObserver(observer)
//        }
//    }
//
//
//    BackHandler(enabled = showKeyBoard) {
//        showKeyBoard = false
//    }
//
//
//    BackHandler(enabled = showFastCall) {
//        showKeyBoard = false
//        showFastCall = false
//    }
//
//    val mandatoryPermissionLauncher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.RequestMultiplePermissions()
//    ) { results ->
//        allMandatoryGranted = results.all { entry -> entry.value }
//    }
//
//    val nonMandatoryPermissionLauncher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.RequestMultiplePermissions()
//    ) { _ -> }
//
//    val roleLauncher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.StartActivityForResult()
//    ) { result ->
//        // Xử lý kết quả từ Call Screening permission
//        handleCallScreeningResult(context, result.resultCode)
//    }
//
//    LaunchedEffect(allMandatoryGranted) {
//        if (allMandatoryGranted) {
//            viewModel.isDefaultCallScreening()
//        }
//    }
//
//    LaunchedEffect(state.isDefaultCallScreening) {
//        if (state.isDefaultCallScreening) {
//            EventBus.getDefault().post(Events.InitCallLogIfPermissionGranted)
//        }
//    }
//
//    // Theo dõi lifecycle để cập nhật trạng thái khi app resume
//    DisposableEffect(Unit) {
//        val lifecycleObserver = object : DefaultLifecycleObserver {
//            override fun onResume(owner: LifecycleOwner) {
//                viewModel.isDefaultCallScreening()
//            }
//        }
//
//        (context as? LifecycleOwner)?.lifecycle?.addObserver(lifecycleObserver)
//
//        onDispose {
//            (context as? LifecycleOwner)?.lifecycle?.removeObserver(lifecycleObserver)
//        }
//    }
//
//    // Xử lý sự kiện từ ViewModel
//    LaunchedEffect(Unit) {
//        viewModel.uiEvent.collectLatest { evt ->
//            when (evt) {
//                UIEvent.RequestPermissions -> {
//                    if (mandatoryPermissions.fastAll {
//                            activity?.shouldShowRequestPermissionRationale(
//                                it
//                            ) == false
//                        })
//                        mandatoryPermissionLauncher.launch(mandatoryPermissions.toTypedArray())
//                    if (nonMandatoryPermissions.fastAny { activity?.shouldShowRequestPermissionRationale(it) == false })
//                        nonMandatoryPermissionLauncher.launch(nonMandatoryPermissions.toTypedArray())
//                }
//
//                UIEvent.RequestMandatoryPermissions -> {
//                    if (mandatoryPermissions.fastAll {
//                            activity?.shouldShowRequestPermissionRationale(
//                                it
//                            ) == false
//                        })
//                        mandatoryPermissionLauncher.launch(mandatoryPermissions.toTypedArray())
//                }
//
//                UIEvent.OpenSettings -> {
//                    val i = Intent(
//                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
//                        Uri.fromParts("package", context.packageName, null)
//                    )
//                    context.startActivity(i)
//                }
//            }
//        }
//    }
//
//
//    if (allMandatoryGranted && state.isDefaultCallScreening) {
//        val layoutType = NavigationSuiteScaffoldDefaults
//            .calculateFromAdaptiveInfo(currentWindowAdaptiveInfo())
//        val navigationSuiteItemColors = NavigationSuiteItemColors(
//            navigationBarItemColors = NavigationBarItemDefaults.colors(
//                selectedIconColor = NavigationDefaults.navigationSelectedItemColor(),
//                unselectedIconColor = NavigationDefaults.navigationContentColor(),
//                selectedTextColor = NavigationDefaults.navigationSelectedItemTextColor(),
//                unselectedTextColor = NavigationDefaults.navigationContentColor(),
//                indicatorColor = NavigationDefaults.navigationIndicatorColor(),
//            ),
//            navigationRailItemColors = NavigationRailItemDefaults.colors(
//                selectedIconColor = NavigationDefaults.navigationSelectedItemColor(),
//                unselectedIconColor = NavigationDefaults.navigationContentColor(),
//                selectedTextColor = NavigationDefaults.navigationSelectedItemTextColor(),
//                unselectedTextColor = NavigationDefaults.navigationContentColor(),
//                indicatorColor = NavigationDefaults.navigationIndicatorColor(),
//            ),
//            navigationDrawerItemColors = NavigationDrawerItemDefaults.colors(
//                selectedIconColor = NavigationDefaults.navigationSelectedItemColor(),
//                unselectedIconColor = NavigationDefaults.navigationContentColor(),
//                selectedTextColor = NavigationDefaults.navigationSelectedItemTextColor(),
//                unselectedTextColor = NavigationDefaults.navigationContentColor(),
//            ),
//        )
//
//
//        NavigationSuiteScaffold(
//            navigationSuiteItems = {
//                NiaNavigationSuiteScope(
//                    navigationSuiteScope = this,
//                    navigationSuiteItemColors = navigationSuiteItemColors,
//                ).run({
//                    HomeContainerDestinations.entries.forEach { tab ->
//                        val selected = (currentTab == tab)
//                        item(
//                            selected = selected,
//                            onClick = {
//                                currentTab = tab
//                            },
//                            icon = {
//                                Icon(
//                                    painter = painterResource(id = tab.icon),
//                                    contentDescription = null,
//                                    modifier = Modifier.size(24.dp)
//                                )
//                            },
//                            selectedIcon = {
//                                Icon(
//                                    painter = painterResource(id = tab.icon),
//                                    contentDescription = null,
//                                    modifier = Modifier.size(24.dp)
//                                )
//                            },
//                            label = {
//                                Text(
//                                    stringResource(tab.label),
//                                    fontSize = 10.sp,
//                                    lineHeight = 14.sp,
//                                    fontWeight = FontWeight.Medium
//                                )
//                            },
//                        )
//                    }
//                })
//            },
//            layoutType = layoutType,
//            containerColor = Color.Transparent,
//            navigationSuiteColors = NavigationSuiteDefaults.colors(
//                navigationBarContainerColor = Color.White,
//            ),
//            modifier = Modifier,
//        ) {
//            Column(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .background(color = Color.White)
//            ) {
//                AnimatedContent(
//                    targetState = currentTab,
//                    transitionSpec = {
//                        val direction = if (targetState.ordinal > initialState.ordinal) {
//                            // Chuyển sang tab bên phải
//                            1
//                        } else {
//                            // Chuyển sang tab bên trái
//                            -1
//                        }
//
//                        ContentTransform(
//                            targetContentEnter = slideInHorizontally(
//                                animationSpec = tween(300),
//                                initialOffsetX = { fullWidth -> fullWidth * direction }
//                            ) + fadeIn(animationSpec = tween(300)),
//                            initialContentExit = slideOutHorizontally(
//                                animationSpec = tween(300),
//                                targetOffsetX = { fullWidth -> -fullWidth * direction }
//                            ) + fadeOut(animationSpec = tween(300))
//                        )
//                    }
//                ) { tab ->
//                    when (tab) {
//                        HomeContainerDestinations.PHONE -> {
//                            // Hiển thị PhoneScreen trực tiếp
//                            PhoneScreen(
//                                navController = navController,
//                                showKeyBoard = { showKeyBoard = !showKeyBoard }
//                            )
//                        }
//
//                        HomeContainerDestinations.CONVERSATION -> {
//                            MessageListScreenV2(
//                                onNavigateToMessageDetail = { conversation ->
//                                    navController.navigate(
//                                        MessageDetail(
//                                            threadId = conversation.threadId,
//                                            contactName = conversation.contactName,
//                                            contactAddress = conversation.address,
//                                        )
//                                    )
//                                },
//                                onCreateMessage = { navController.navigate(Destination.MessageCreate) },
//                                onClickSearch = {
//                                    navController.navigate(Destination.SearchMessageScreenV2)
//                                },
//                                contact = currentContact,
//                                navigateToSetupMessageLock = {
//                                    navController.navigate(Destination.GuideMessageLockDestination)
//                                },
//                                navigateToSettingMessageLock = {
//                                    navController.navigate(Destination.SettingMessageLockDestination)
//                                },
//                            )
////                            ConversationScreen(
////                                navController = navController,
////                                viewModel = hiltViewModel()
////                            )
//                        }
//
//                        HomeContainerDestinations.CONTACTS -> {
//                            ContactsScreen(
//                                viewModel = hiltViewModel(),
//                                navController = navController,
//                                snackbarViewModel = snackbarViewModel,
//                            )
//                        }
//
//                        HomeContainerDestinations.TOOLS -> {
//                            ListBlacklistBankAccountScreen(
//                                navigateToBlacklistBankAccountDetail = { bankAccount ->
//                                    navController.navigate(
//                                        Destination.BlacklistBankAccountDetailScreen(
//                                            bankId = bankAccount.bankId,
//                                            accountNumber = bankAccount.accountNumber
//                                        )
//                                    )
//                                },
//                                navigateToCreateReport = {
//                                    navController.navigate(Destination.AddBlacklistBankAccountScreen())
//                                }
//                            )
//                        }
//
//                        HomeContainerDestinations.SETTING -> {
//                            GeneralSettingScreen(
//                                viewModel = hiltViewModel(),
//                                navController = navController
//                            )
//                        }
//                    }
//                }
//            }
//        }
//    } else {
//        Column(
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            PermissionLockScreen(
//                onContinue = {
//                    if (mandatoryPermissions.fastAll {
//                            activity?.shouldShowRequestPermissionRationale(
//                                it
//                            ) == false
//                        }) {
//                        viewModel.triggerRequestPermission(mandatoryOnly = true)
//                        // Gọi requestDefaultCallScreening sau khi xin quyền cơ bản
//                        requestDefaultCallScreening(
//                            context = context,
//                            launcher = roleLauncher
//                        ) { isGranted ->
//                            if (isGranted) {
//                                viewModel.isDefaultCallScreening()
//                            }
//                        }
//                    } else {
//                        viewModel.triggerOpenSetting()
//                    }
//                },
//                privacyPolicyUrl = "",
//                eulaUrl = ""
//            )
//        }
//    }
//
//    if (showKeyBoard) {
//        DialerScreen(
//            showKeyBoard = { showKeyBoard = !showKeyBoard },
//            showFastCall = { showFastCall = !showFastCall },
//            navController = navController
//        )
//    }
//
//    // Update Snackbar
////    Box(
////        modifier = Modifier.fillMaxSize(),
////        contentAlignment = Alignment.BottomCenter
////    ) {
////        UpdateSnackbar(
////            updateState = updateState,
////            onCompleteUpdate = {
////                updateViewModel.completeUpdate()
////            }
////        )
////    }
//}
//
//class NiaNavigationSuiteScope internal constructor(
//    private val navigationSuiteScope: NavigationSuiteScope,
//    private val navigationSuiteItemColors: NavigationSuiteItemColors,
//) {
//    fun item(
//        selected: Boolean,
//        onClick: () -> Unit,
//        modifier: Modifier = Modifier,
//        icon: @Composable () -> Unit,
//        selectedIcon: @Composable () -> Unit = icon,
//        label: @Composable (() -> Unit)? = null,
//    ) = navigationSuiteScope.item(
//        selected = selected,
//        onClick = onClick,
//        icon = if (selected) selectedIcon else icon,
//        label = label,
//        colors = navigationSuiteItemColors,
//        modifier = modifier,
//    )
//}