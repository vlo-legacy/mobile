package com.f19.truecaller

import android.Manifest
import android.animation.ObjectAnimator
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AnticipateInterpolator
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.animation.doOnEnd
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.f19.add_contact.ui.view.AddContactScreen
import com.f19.add_favorite_contact.ui.view.AddFavoriteContactScreen
import com.f19.auth.check_otp_screen.ui.view.OtpCheckScreen
import com.f19.auth.check_phone.ui.view.CheckPhoneScreen
import com.f19.auth.create_name_screen.ui.view.CreateNameScreen
import com.f19.auth.otp_spam_screen.OtpSpamScreen
import com.f19.block_phone_vlo.ui.view.BlockContactListScreen
import com.f19.block_phone_vlo.ui.view.BlockPhoneVloScreen
import com.f19.call.extensions.baseConfig
import com.f19.call_log_all.ui.view.CallLogAllScreen
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.constants.AddBlacklistBankAccountScreen
import com.f19.common.constants.AddContact
import com.f19.common.constants.AddFavoriteContact
import com.f19.common.constants.AdvancedBlocking
import com.f19.common.constants.AuthGraph
import com.f19.common.constants.BlacklistBankAccountDetailScreen
import com.f19.common.constants.BlockManage
import com.f19.common.constants.BlockPhoneVlo
import com.f19.common.constants.BottomNavItem
import com.f19.common.constants.CallGraph
import com.f19.common.constants.CallLogAll
import com.f19.common.constants.ChangeLanguage
import com.f19.common.constants.ChatGraph
import com.f19.common.constants.CheckPhone
import com.f19.common.constants.ContactToFavourite
import com.f19.common.constants.Contacts
import com.f19.common.constants.CreateName
import com.f19.common.constants.DialerScreen
import com.f19.common.constants.EditContact
import com.f19.common.constants.FilteredCallList
import com.f19.common.constants.GeneralSetting
import com.f19.common.constants.HomeScreen
import com.f19.common.constants.ListBlacklistBankAccountScreen
import com.f19.common.constants.ListBlock
import com.f19.common.constants.ListReportOfBankAccountScreen
import com.f19.common.constants.MessageDetail
import com.f19.common.constants.MyProfile
import com.f19.common.constants.OtpCheck
import com.f19.common.constants.OtpSpamScreen
import com.f19.common.constants.PermissionLockScreen
import com.f19.common.constants.PhoneScreen
import com.f19.common.constants.PrivacyPolicy
import com.f19.common.constants.ProfileGraph
import com.f19.common.constants.ReportPhone
import com.f19.common.constants.ReportPhoneLog
import com.f19.common.constants.Search
import com.f19.common.constants.SearchBusinessTaxIdentificationDetail
import com.f19.common.constants.SearchHotlineDetail
import com.f19.common.constants.SearchPersonalTaxIdentificationDetail
import com.f19.common.constants.SettingNotification
import com.f19.common.constants.TermsOfService
import com.f19.common.constants.UserGuide
import com.f19.common.constants.ViewProfile
import com.f19.common.constants.ViewedMe
import com.f19.common.constants.BlockContactListScreen
import com.f19.common.snackbarhost.AppSnackbarMessage
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.common.utils.checkCallScreeningRole
import com.f19.contact_to_favourite.ui.view.ContactToFavouriteScreen
import com.f19.contacts.ui.view.ContactsScreen
import com.f19.delete_contact.ui.view.EditContactScreen
import com.f19.designsystem.components.rememberState
import com.f19.designsystem.constants.AppConstants.FIREBASE_TOKEN
import com.f19.designsystem.theme.TrueCallerAppTheme
import com.f19.diler_screen.ui.view.DialerScreen
import com.f19.filtered_call_list.ui.view.FilteredCallListScreen
import com.f19.general_setting.advanced_blocking.ui.view.AdvancedBlockingScreen
import com.f19.general_setting.block_manage.ui.view.BlockManageScreen
import com.f19.general_setting.block_manage.ui.view.drawWithLayer
import com.f19.general_setting.change_language.ui.view.ChangeLanguageScreen
import com.f19.general_setting.list_block.ui.view.ListBlockScreen
import com.f19.general_setting.privacy_policy.ui.view.PrivacyPolicyScreen
import com.f19.general_setting.profile.ui.view.MyProfileScreen
import com.f19.general_setting.setting.ui.view.GeneralSettingScreen
import com.f19.general_setting.setting_notification.ui.view.SettingNotificationScreen
import com.f19.general_setting.terms_of_service.ui.view.TermsOfServiceScreen
import com.f19.general_setting.user_guide.ui.view.UserGuideScreen
import com.f19.general_setting.viewed_me.ui.view.ViewedMeScreen
import com.f19.home_container.ui.view.compose.HomeScreen
import com.f19.home_container.ui.view.compose.PermissionLockScreen
import com.f19.message.navigation.messageGraph
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.phone.ui.view.PhoneScreen
import com.f19.report_bank_account.detail_blacklisted_bank_account.BankAccountDetailScreen
import com.f19.report_bank_account.list_blacklist_bank_account.ListBlacklistBankAccountScreen
import com.f19.report_bank_account.list_report.ListReportOfBankAccountScreen
import com.f19.report_bank_account.report.ReportBankScreen
import com.f19.report_phone.ui.view.ReportPhoneScreen
import com.f19.report_phone_log.ui.view.ReportPhoneLogScreen
import com.f19.resource.R
import com.f19.search_business_tax_identification_detail.ui.view.SearchBusinessTaxIdentificationDetailScreen
import com.f19.search_hotline_detail.ui.view.SearchHotlineDetailScreen
import com.f19.search_personal_tax_identification_detail.ui.view.SearchPersonalTaxIdentificationDetailScreen
import com.f19.search_screen.ui.view.SearchScreen
import com.f19.truecaller.ui.SessionExpiredHandler
import com.f19.truecaller.viewmodel.MainViewModel
import com.f19.view_profile.ui.view.ViewProfileScreen
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import fzPoppins
import java.util.Locale


@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private var splashScreen: SplashScreen? = null
    private var keepSplashOnScreen = true
    private val delay = 800L // 3 seconds delay
    private val viewModel: MainViewModel by viewModels()

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        enableEdgeToEdge()

        super.onCreate(savedInstanceState)
        // Install splash screen
        splashScreen = installSplashScreen()

        // Keep splash screen on until animation is done
        splashScreen?.setKeepOnScreenCondition { keepSplashOnScreen }

        // Set up exit animation
        setupSplashScreenExitAnimation()


        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    return@addOnCompleteListener
                }
                val token = task.result
                FIREBASE_TOKEN = token
            }
        handleIncomingIntent(intent)

        // Start a timer to dismiss splash screen after delay
        Handler(Looper.getMainLooper()).postDelayed({
            keepSplashOnScreen = false
        }, delay)

        setContent {
            val navController = rememberNavController()
            val layoutDirection = LocalLayoutDirection.current
            val context = LocalContext.current
            val globalSnackbarHostState = remember { SnackbarHostState() }
            val snackbarViewModel: AppSnackbarViewModel = hiltViewModel()
            val lifecycleOwner = LocalLifecycleOwner.current

            val authState = viewModel.authState.collectAsState().value
            val shouldLogout = viewModel.shouldLogout.collectAsState().value

            val bottomNavigationItems = listOf(
                BottomNavItem(
                    screen = CallGraph,
                    iconResId = R.drawable.ic_nav_call,
                    iconResIdSelected = R.drawable.ic_nav_call_selected,
                    label = stringResource(com.f19.l10n.R.string.navgiation_home)
                ),
                BottomNavItem(
                    screen = ChatGraph,
                    iconResId = R.drawable.ic_nav_chat,
                    iconResIdSelected = R.drawable.ic_nav_chat_selected,
                    label = stringResource(com.f19.l10n.R.string.navgiation_message)
                ),
                BottomNavItem(
                    screen = ProfileGraph,
                    iconResId = R.drawable.ic_nav_profile,
                    iconResIdSelected = R.drawable.ic_nav_profile_selected,
                    label = stringResource(com.f19.l10n.R.string.navgiation_profile)
                ),
            )

            LaunchedEffect(shouldLogout) {
                if (shouldLogout) {
                    navController.navigate(AuthGraph) {
                        popUpTo(0) { inclusive = true }
                    }
                    viewModel.onLogoutHandled()
                }
            }

            if (authState == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            val mandatoryPermissions = remember {
                listOf(
                    Manifest.permission.CALL_PHONE,
                    Manifest.permission.READ_CALL_LOG,
                    Manifest.permission.WRITE_CALL_LOG,
                    Manifest.permission.READ_CONTACTS,
                    Manifest.permission.WRITE_CONTACTS,
                    Manifest.permission.READ_PHONE_STATE,
                    Manifest.permission.READ_PHONE_NUMBERS,
                )
            }

            var hasAllPermissions by remember { mutableStateOf(false) }
            var hasCallScreeningRole by remember { mutableStateOf(false) }

            val checkPermissions: () -> Unit = {
                if (authState == MainViewModel.AuthState.AUTHENTICATED) {
                    hasAllPermissions = mandatoryPermissions.all { permission ->
                        ContextCompat.checkSelfPermission(
                            this@MainActivity,
                            permission
                        ) == PackageManager.PERMISSION_GRANTED
                    }
                    hasCallScreeningRole = checkCallScreeningRole(context)
                }
            }

            var currentTabIndex by rememberSaveable { mutableStateOf(0) }
            val navBackStackEntry by navController.currentBackStackEntryAsState()

            LaunchedEffect(navBackStackEntry?.destination) {
                val destination = navBackStackEntry?.destination
                val newIndex = when (destination?.route) {
                    CallGraph::class.qualifiedName -> 0
                    ChatGraph::class.qualifiedName -> 1
                    ProfileGraph::class.qualifiedName -> 2
                    else -> {
                        when (destination?.parent?.route) {
                            CallGraph::class.qualifiedName -> 0
                            ChatGraph::class.qualifiedName -> 1
                            ProfileGraph::class.qualifiedName -> 2
                            else -> currentTabIndex
                        }
                    }
                }
                currentTabIndex = newIndex
            }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        checkPermissions()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)

                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            LaunchedEffect(authState) {
                if (authState == MainViewModel.AuthState.AUTHENTICATED) {
                    checkPermissions()
                }
            }

            val startDestination = when {
                authState == MainViewModel.AuthState.UNAUTHENTICATED -> AuthGraph
                authState == MainViewModel.AuthState.AUTHENTICATED && (!hasAllPermissions || !hasCallScreeningRole) -> PermissionLockScreen
                authState == MainViewModel.AuthState.AUTHENTICATED -> CallGraph
                else -> AuthGraph
            }

            LaunchedEffect(Unit) {
                snackbarViewModel.snackbarFlow.collect { msg ->
                    val actionLabel = when (msg) {
                        is AppSnackbarMessage.Error -> null
                        else -> null
                    }

                    val result = globalSnackbarHostState.showSnackbar(
                        message = msg.message,
                        actionLabel = actionLabel,
                        duration = SnackbarDuration.Short
                    )

                    if (result == SnackbarResult.ActionPerformed) {
                        if (msg is AppSnackbarMessage.Error) {
                            msg.retryAction?.invoke()
                        }
                    }
                }
            }
            TrueCallerAppTheme {
                CompositionLocalProvider(
                    LocalBottomNavigationVisibility provides rememberState { true },
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Scaffold {
                            NavHost(
                                navController = navController,
                                startDestination = startDestination,
                                modifier = Modifier
                                    .padding(
                                        start = it.calculateStartPadding(layoutDirection),
                                        end = it.calculateEndPadding(layoutDirection),
                                    ),
                                enterTransition = {
                                    fadeIn(animationSpec = tween(0))
                                },
                                exitTransition = {
                                    fadeOut(animationSpec = tween(0))
                                },
                                popExitTransition = {
                                    fadeOut(animationSpec = tween(0))
                                },
                                popEnterTransition = {
                                    fadeIn(animationSpec = tween(0))
                                }
                            ) {
                                authGraph(navController)
                                callGraph(navController)
                                messageGraph(navController)
                                profileGraph(navController)

                                composable<TermsOfService> {
                                    TermsOfServiceScreen(navController::navigateUp)
                                }

                                composable<PrivacyPolicy> {
                                    PrivacyPolicyScreen(navController::navigateUp)
                                }
                                composable<PermissionLockScreen> {
                                    PermissionLockScreen(
                                        permissions = mandatoryPermissions,
                                        onPermissionsGranted = {
                                            navController.navigate(CallGraph)
                                        },
                                        privacyPolicyUrl = "",
                                        eulaUrl = "",
                                    )
                                }
                            }
                        }
                        if (LocalBottomNavigationVisibility.current.value) {
                            BottomNavigationBar(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(start = 16.dp, end = 16.dp)
                                    .navigationBarsPadding()
                                    .clip(RoundedCornerShape(size = 100.dp))
                                    .background(Color(0xFFF5F5F5))
                                    .pointerInput(Unit) {
                                        detectTapGestures {  }
                                    },
                                selectedIndex = currentTabIndex,
                                items = bottomNavigationItems,
                                onSelectionChange = { index ->
                                    if (currentTabIndex != index) {
                                        navController.navigate(bottomNavigationItems[index].screen) {
                                            popUpTo(navController.graph.startDestinationId)
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            )
                        }
                    }
                    SessionExpiredHandler(
                        mainViewModel = viewModel
                    )
                }
            }
        }
    }

    fun NavGraphBuilder.authGraph(
        navController: NavController,
    ) {
        navigation<AuthGraph>(
            startDestination = CheckPhone,
        ) {
            composable<CheckPhone> {
                CheckPhoneScreen(
                    navigateToOtpCheck = { otpVerificationArgs ->
                        navController.navigate(
                            OtpCheck(
                                otpVerificationArgs.phoneNumber,
                                otpVerificationArgs.flowId,
                                otpVerificationArgs.authType.name
                            )
                        )
                    },
                    navigateToOtpSpam = { expiredAt ->
                        navController.navigate(OtpSpamScreen(expiredAt))
                    },
                    navigateToTerms = {
                        navController.navigate(TermsOfService)
                    },
                    navigateToPolicy = {
                        navController.navigate(PrivacyPolicy)
                    }
                )
            }

            composable<OtpCheck> { backStackEntry ->
                val otpVerificationArgs = backStackEntry.toRoute<OtpCheck>()

                OtpCheckScreen(
                    phoneNumber = otpVerificationArgs.phoneNumber,
                    flow = otpVerificationArgs.flow,
                    step = otpVerificationArgs.step,
                    navigateRegister = { registerArgs ->
                        navController.navigate(
                            CreateName(
                                registerArgs.phoneNumber,
                                registerArgs.otp,
                                registerArgs.flowId
                            )
                        ) {
                            popUpTo<OtpCheck> { inclusive = true }
                        }
                    },
                    onBackPressed = navController::navigateUp,
                    navigateToHomeScreen = {
                        navController.navigate(CallGraph) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    navigateToOtpSpam = { expiredAt ->
                        navController.navigate(OtpSpamScreen(expiredAt))
                    },
                    navigateToPermission = {
                        navController.navigate(PermissionLockScreen)
                    }
                )
            }

            composable<CreateName> {
                val args = it.toRoute<CreateName>()

                CreateNameScreen(
                    phoneNumber = args.phoneNum,
                    otp = args.otp,
                    flow = args.flow,
                    navigateToHomeScreen = {
                        navController.navigate(CallGraph) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onBackPressed = navController::navigateUp,

                    navigateToPermission = {
                        navController.navigate(PermissionLockScreen)
                    }
                )
            }

            composable<OtpSpamScreen> {
                val args = it.toRoute<OtpSpamScreen>()

                OtpSpamScreen(
                    expiredAt = args.expiredAt,
                    onBackPress = navController::navigateUp
                )
            }
        }
    }

    fun NavGraphBuilder.callGraph(
        navController: NavController,
    ) {
        navigation<CallGraph>(
            startDestination = HomeScreen,
        ) {
            composable<HomeScreen> {
                HomeScreen(
                    navigateToCallLog = {
                        navController.navigate(PhoneScreen)
                    },
                    navigateToContact = {
                        navController.navigate(Contacts)
                    },
                    navigateToSearch = {
                        navController.navigate(Search)
                    },
                    navigateToBlockPhone = {
                        navController.navigate(BlockContactListScreen)
                    },
                    navigateToReportBank = {
                        navController.navigate(ListBlacklistBankAccountScreen)
                    },
                    navigateToViewProfile = { viewProfileArgs ->
                        navController.navigate(
                            ViewProfile(
                                viewProfileArgs.phoneNumber,
                                viewProfileArgs.contactId,
                                viewProfileArgs.fromDialog
                            )
                        )
                    },
                    navigateToAdvancedBlock = {
                        navController.navigate(BlockManage)
                    }
                )
            }
            composable<PhoneScreen> {
                PhoneScreen(
                    onBackPressed = navController::navigateUp,
                    navigateToBlockScreen = { navController.navigate(BlockPhoneVlo) },
                    navigateToAddFavouriteScreen = { navController.navigate(ContactToFavourite) },
                    navigateToFilterCall = { type ->
                        navController.navigate(FilteredCallList(type))
                    },
                    navigateToSearch = { navController.navigate(Search) },
                    navigateToViewProfile = { viewProfileArgs ->
                        navController.navigate(
                            ViewProfile(
                                viewProfileArgs.phoneNumber,
                                viewProfileArgs.contactId,
                                viewProfileArgs.fromDialog
                            )
                        )
                    },
                    navigateToDetailMessage = { threadId, address, name ->
                        navController.navigate(
                            MessageDetail(
                                threadId,
                                name,
                                address
                            )
                        )
                    },
                    navigateToDialer = { navController.navigate(DialerScreen) }
                )
            }

            composable<DialerScreen> {
                DialerScreen(
                    onBackPressed = navController::navigateUp,
                    navigateToAddContact = { phoneNumber ->
                        navController.navigate(AddContact(phoneNumber, false))
                    },
                    navigateToViewProfile = { viewProfileArgs ->
                        navController.navigate(
                            ViewProfile(
                                viewProfileArgs.phoneNumber,
                                viewProfileArgs.contactId,
                                viewProfileArgs.fromDialog
                            )
                        )
                    },
                )
            }

            composable<ViewProfile> {
                val args = it.toRoute<ViewProfile>()
                ViewProfileScreen(
                    args.phoneNumber,
                    args.contactId,
                    args.fromDialog,
                    onBackPressed = navController::navigateUp,
                    navigateToAddContact = { phoneNumber ->
                        navController.navigate(AddContact(phoneNumber, false))
                    },
                    navigateToEditContact = { phoneNumber ->
                        navController.navigate(EditContact(phoneNumber))
                    },
                    navigateToDetailMessage = { threadId, address, name ->
                        navController.navigate(
                            MessageDetail(
                                threadId,
                                name,
                                address
                            )
                        ) {
                            popUpTo<MessageDetail> {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                    navigateToReportPhone = { phoneNumber ->
                        navController.navigate(ReportPhone(phoneNumber))
                    },
                    navigateToReportPhoneLog = { phoneNumber ->
                        navController.navigate(ReportPhoneLog(phoneNumber))

                    },
                    navigateToCallLog = { phoneNumber ->
                        navController.navigate(CallLogAll(phoneNumber))
                    }
                )
            }

            composable<Search> {
                SearchScreen(
                    onBackPress = navController::navigateUp,
                    navigateToBlackListAccount = { bankCode, accountNumber ->
                        navController.navigate(
                            BlacklistBankAccountDetailScreen(
                                bankCode = bankCode,
                                accountNumber = accountNumber
                            )
                        )
                    },
                    navigateToHotline = { hotlineInfo ->
                        navController.navigate(SearchHotlineDetail(
                            name = hotlineInfo.name,
                            number = hotlineInfo.number,
                            classification = hotlineInfo.classification,
                            phoneType = hotlineInfo.phone_type,
                            type = hotlineInfo.type,
                            spamScore = hotlineInfo.spam_score,
                            phoneId = hotlineInfo.phone_id,
                            userId = hotlineInfo.user_id
                        ))
                    },
                    navigateToViewProfile = { viewProfileArgs ->
                        navController.navigate(
                            ViewProfile(
                                viewProfileArgs.phoneNumber,
                                viewProfileArgs.contactId,
                                viewProfileArgs.fromDialog
                            )
                        )
                    },
                    navigateToTaxBusinessHistory = { taxId ->
                        navController.navigate(SearchBusinessTaxIdentificationDetail(taxId))
                    },
                    navigateToTaxPersonalHistory = { taxtId ->
                        navController.navigate(SearchPersonalTaxIdentificationDetail(taxtId))
                    },
                    navigateToDetailMessage = { threadId, address, name ->
                        navController.navigate(
                            MessageDetail(
                                threadId,
                                name,
                                address
                            )
                        )
                    },
                )
            }

            composable<AddFavoriteContact> {
                AddFavoriteContactScreen(
                    onBackPressed = navController::navigateUp,
                )
            }

            composable<BlockContactListScreen> {
                BlockContactListScreen(
                    onBackPress = navController::navigateUp,
                    navigateToViewProfile = { viewProfileArgs ->
                        navController.navigate(ViewProfile(
                            viewProfileArgs.phoneNumber,
                            viewProfileArgs.contactId,
                            viewProfileArgs.fromDialog
                        ))
                    },
                    navigateToAddBlockContact = {
                        navController.navigate(BlockPhoneVlo)
                    }
                )
            }
            composable<BlockPhoneVlo> {
                BlockPhoneVloScreen(
                    onBackPressed = navController::navigateUp,
                )
            }

            composable<CallLogAll> {
                val args = it.toRoute<CallLogAll>()
                CallLogAllScreen(
                    args.phoneNumber,
                    onBackPressed = navController::navigateUp
                )
            }

            composable<ReportPhone> {
                val args = it.toRoute<ReportPhone>()
                ReportPhoneScreen(
                    phoneNumber = args.phoneNumber,
                    onBackPressed = navController::navigateUp,

                    )
            }

            composable<ReportPhoneLog> {
                val args = it.toRoute<ReportPhoneLog>()
                ReportPhoneLogScreen(
                    phoneNumber = args.phoneNumber,
                    onBackPressed = navController::navigateUp
                )
            }

            composable<ContactToFavourite> {
                ContactToFavouriteScreen(
                    onBackPressed = navController::navigateUp
                )
            }

            composable<SearchBusinessTaxIdentificationDetail> {
                val args = it.toRoute<SearchBusinessTaxIdentificationDetail>()

                SearchBusinessTaxIdentificationDetailScreen(
                    taxId = args.taxId,
                    onBackPressed = navController::navigateUp,
                )
            }

            composable<SearchHotlineDetail> {
                val args = it.toRoute<SearchHotlineDetail>()

                val hotlineInfo = SearchHotlineDomainEntity.HotlineInfoDomainEntity(
                    name = args.name,
                    number = args.number,
                    classification = args.classification,
                    phone_type = args.phoneType,
                    type = args.type,
                    spam_score = args.spamScore,
                    phone_id = args.phoneId,
                    user_id = args.userId
                )

                SearchHotlineDetailScreen(
                    hotlineInfo = hotlineInfo,
                    onBackPressed = navController::navigateUp
                )
            }

            composable<SearchPersonalTaxIdentificationDetail> {
                val args = it.toRoute<SearchPersonalTaxIdentificationDetail>()
                SearchPersonalTaxIdentificationDetailScreen(
                    args.taxId,
                    onBackPressed = navController::navigateUp
                )
            }

            composable<FilteredCallList> {
                val args = it.toRoute<FilteredCallList>()
                FilteredCallListScreen(
                    page = args.page,
                    onBackPressed = navController::navigateUp,
                    navigateToViewProfile = { viewProfileArgs ->
                        navController.navigate(
                            ViewProfile(
                                viewProfileArgs.phoneNumber,
                                viewProfileArgs.contactId,
                                viewProfileArgs.fromDialog
                            )
                        )
                    },
                    navigateToAddContact = { phoneNumber ->
                        navController.navigate(AddContact(phoneNumber, false))
                    },
                )
            }
            composable<Contacts> {
                ContactsScreen(
                    onBackPressed = navController::navigateUp,
                    navigateToAddContact = { phoneNumber ->
                        navController.navigate(AddContact(phoneNumber, false))
                    },
                    navigateToBlockPhone = {
                        navController.navigate(BlockPhoneVlo)
                    },
                    navigateToViewProfile = { viewProfileArgs ->
                        navController.navigate(
                            ViewProfile(
                                viewProfileArgs.phoneNumber,
                                viewProfileArgs.contactId,
                                viewProfileArgs.fromDialog
                            )
                        )
                    },
                )
            }

            composable<AddContact> {
                val args = it.toRoute<AddContact>()
                AddContactScreen(
                    fromDialog = args.fromDialog,
                    args.phoneNumber,
                    onBackPressed = navController::navigateUp,
                    navigateToHome = {
                        navController.navigate(CallGraph) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable<EditContact> {
                val args = it.toRoute<EditContact>()
                EditContactScreen(
                    args.phoneNumber,
                    onBackPressed = navController::navigateUp
                )
            }

            composable<BlacklistBankAccountDetailScreen> {
                val args = it.toRoute<BlacklistBankAccountDetailScreen>()

                BankAccountDetailScreen(
                    bankId = args.bankId,
                    bankCode = args.bankCode,
                    accountNumber = args.accountNumber,
                    onClickBack = navController::navigateUp,
                    onClickListReport = { reportedBankAccountDomainEntity ->
                        navController.navigate(
                            ListReportOfBankAccountScreen(
                                bankId = reportedBankAccountDomainEntity.bankId,
                                accountNumber = reportedBankAccountDomainEntity.accountNumber
                            )
                        )
                    },
                    onClickReport = { reportedBankAccountDomainEntity ->
                        navController.navigate(
                            AddBlacklistBankAccountScreen(
                                bankId = reportedBankAccountDomainEntity.bankId,
                                accountNumber = reportedBankAccountDomainEntity.accountNumber,
                                accountName = reportedBankAccountDomainEntity.accountName
                            )
                        )
                    }
                )
            }

            composable<AddBlacklistBankAccountScreen> {
                val args = it.toRoute<AddBlacklistBankAccountScreen>()

                ReportBankScreen(
                    prefillBankId = args.bankId,
                    prefillAccountNumber = args.accountNumber,
                    prefillAccountName = args.accountName,
                    navigateBack = navController::navigateUp
                )
            }

            composable<ListReportOfBankAccountScreen> {
                val args = it.toRoute<ListReportOfBankAccountScreen>()

                ListReportOfBankAccountScreen(
                    bankId = args.bankId,
                    accountNumber = args.accountNumber,
                    onClickBack = navController::navigateUp,
                )
            }
            composable<ListBlacklistBankAccountScreen> {
                ListBlacklistBankAccountScreen(
                    onBackPressed = navController::navigateUp,
                    navigateToBlacklistBankAccountDetail = { bankAccount ->
                        navController.navigate(
                            BlacklistBankAccountDetailScreen(
                                bankId = bankAccount.bankId,
                                accountNumber = bankAccount.accountNumber
                            )
                        )
                    },
                    navigateToCreateReport = {
                        navController.navigate(AddBlacklistBankAccountScreen())
                    }
                )
            }
        }
    }

    fun NavGraphBuilder.profileGraph(
        navController: NavController,
    ) {
        navigation<ProfileGraph>(
            startDestination = GeneralSetting,
        ) {
            composable<GeneralSetting> {
                GeneralSettingScreen(
                    onNavigateToMyProfile = {
                        navController.navigate(MyProfile)
                    },
                    onNavigateToChangeLanguage = {
                        navController.navigate(ChangeLanguage)
                    },
                    onNavigateToUserGuide = {
                        navController.navigate(UserGuide)

                    },
                    onNavigateToViewedMe = { isSearchMe ->
                        navController.navigate(ViewedMe(isSearchMe))

                    },
                    onNavigateToPrivacyPolicy = {
                        navController.navigate(PrivacyPolicy)

                    },
                    onNavigateToTermsOfService = {
                        navController.navigate(TermsOfService)

                    },
                    onNavigateToAuth = {
                        navController.navigate(AuthGraph) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop
                        }
                    },
                )
            }
            composable<BlockManage> {
                BlockManageScreen(
                    onBackPress = navController::navigateUp,
                    navigateBlockCountry = { type ->
                        navController.navigate(
                            AdvancedBlocking(
                                type
                            )
                        )
                    },
                    navigateBlockSerial = { type ->
                        navController.navigate(
                            AdvancedBlocking(
                                type
                            )
                        )
                    },
                    navigateBlockList = {
                        navController.navigate(ListBlock)
                    },
                )
            }

            composable<ListBlock> {
                ListBlockScreen(
                    onBackPress = navController::navigateUp
                )
            }

            composable<MyProfile> {
                MyProfileScreen(
                    onBackPress = navController::navigateUp,
                    onDeleteAccount = {
                        navController.navigate(AuthGraph) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop
                        }
                    },
                )
            }

            composable<ViewedMe> {
                val args = it.toRoute<ViewedMe>()

                ViewedMeScreen(
                    onBackPress = navController::navigateUp,
                    navigateToViewProfile = { viewProfileArgs ->
                        navController.navigate(
                            ViewProfile(
                                viewProfileArgs.phoneNumber,
                                viewProfileArgs.contactId,
                                viewProfileArgs.fromDialog
                            )
                        )
                    },
                    isSearchMe = args.isSearched
                )
            }

            composable<SettingNotification> {
                SettingNotificationScreen(
                    onBackPress = navController::navigateUp
                )
            }

            composable<ChangeLanguage> {
                ChangeLanguageScreen(
                    onBackPress = navController::navigateUp
                )
            }

            composable<UserGuide> {
                UserGuideScreen(
                    onBackPress = navController::navigateUp

                )
            }

            composable<AdvancedBlocking> {
                val args = it.toRoute<AdvancedBlocking>()
                AdvancedBlockingScreen(
                    args.page,
                    onBackPress = navController::navigateUp
                )
            }
        }
    }


    override fun attachBaseContext(newBase: Context) {
        val lang = newBase.baseConfig.userSetLanguage
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(Locale(lang))
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onResume() {
        super.onResume()
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        intent?.let { incomingIntent ->
            when (incomingIntent.action) {
                Intent.ACTION_SENDTO -> {
                    val data = incomingIntent.data
                    data?.let { uri ->
                        val phoneNumber = uri.schemeSpecificPart.split("?")[0]
                        viewModel.setPendingContact(phoneNumber)
                    }
                }

                else -> {}
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        recreate()
    }

    private fun setupSplashScreenExitAnimation() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen?.setOnExitAnimationListener { splashScreenView ->
                val slideOut = ObjectAnimator.ofFloat(
                    splashScreenView.view,
                    View.TRANSLATION_X,
                    0f,
                    splashScreenView.view.width.toFloat()
                )

                slideOut.interpolator = AnticipateInterpolator()
                slideOut.duration = 300L

                slideOut.doOnEnd {
                    splashScreenView.remove()
                }

                slideOut.start()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    @Composable
    private fun BottomNavigationBar(
        modifier: Modifier = Modifier,
        selectedIndex: Int,
        items: List<BottomNavItem>,
        onSelectionChange: (Int) -> Unit
    ) {
        BoxWithConstraints(
            modifier
        ) {
            if (items.isNotEmpty()) {
                val padding = 8.dp
                val maxWidth = this.maxWidth - padding * 2
                val tabWidth = maxWidth / items.size

                val indicatorOffset by animateDpAsState(
                    targetValue = (tabWidth * selectedIndex) + padding,
                    animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                    label = "indicator offset"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawWithContent {

                            drawRoundRect(
                                topLeft = Offset(x = indicatorOffset.toPx(), padding.toPx()),
                                size = Size(
                                    (tabWidth).toPx(),
                                    size.height - padding.toPx() * 2
                                ),
                                color = Color.White,
                                cornerRadius = CornerRadius(100.dp.toPx()),
                            )

                            drawWithLayer {
                                drawContent()

                                drawRoundRect(
                                    topLeft = Offset(x = indicatorOffset.toPx(), padding.toPx()),
                                    size = Size(
                                        (tabWidth).toPx(),
                                        size.height - padding.toPx() * 2
                                    ),
                                    color = Color(0xFF24A85D),
                                    cornerRadius = CornerRadius(100.dp.toPx()),
                                    blendMode = BlendMode.SrcOut
                                )
                            }
                        }
                ) {
                    items.forEachIndexed { index, navItem ->
                        val isSelected = selectedIndex == index

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(padding)
                                .clickable(
                                    interactionSource = remember {
                                        MutableInteractionSource()
                                    },
                                    indication = null,
                                    onClick = {
                                        onSelectionChange(index)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Crossfade(targetState = isSelected) { isSelected ->
                                    if(isSelected) {
                                        Icon(
                                            painter = painterResource(id = navItem.iconResIdSelected),
                                            contentDescription = null,
                                            tint = Color(0xFF595959),
                                        )
                                    } else {
                                        Icon(
                                            painter = painterResource(id = navItem.iconResId),
                                            contentDescription = null,
                                            tint = Color(0xFF595959),
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                Text(
                                    text = navItem.label,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(600),
                                    color = Color(0xFF595959)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

