package com.f19.truecaller.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.f19.add_contact.navigation.addContact
import com.f19.add_favorite_contact.navigation.addFavoriteContact
import com.f19.auth.check_otp_screen.navigation.otpCheck
import com.f19.auth.check_phone.navigation.checkPhone
import com.f19.auth.create_name_screen.navigation.createName
import com.f19.auth.send_message_screen.navigation.sendMessage
import com.f19.block_phone_vlo.navigation.blockPhoneVlo
import com.f19.call_log_all.navigation.callLogAll
import com.f19.chat.change_password_mesage.navigation.changePasswordMessage
import com.f19.chat.create_message.navigation.createMessage
import com.f19.chat.create_password_mesage.navigation.createPasswordMessage
import com.f19.chat.enter_password_mesage.navigation.enterPasswordMessage
import com.f19.chat.list_message_spam.navigation.listMessageSpam
import com.f19.chat.message.navigation.message
import com.f19.chat.message_archive.navigation.messageArchive
import com.f19.chat.message_delete.navigation.messageDelete
import com.f19.chat.message_lock.navigation.messageLock
import com.f19.chat.message_setting.navigation.messageSetting
import com.f19.chat.message_star.navigation.messageStar
import com.f19.chat.search_message.navigation.searchMessage
import com.f19.chat.setting_password_mesage.navigation.settingPasswordMessage
import com.f19.common.constants.Destination
import com.f19.common.constants.NavRoute
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.contact_to_favourite.navigation.contactToFavourite
import com.f19.delete_contact.navigation.editContact
import com.f19.filtered_call_list.navigation.filteredCallList
import com.f19.general_setting.add_black_list_account_number.navigation.addBlackListAccountNumber
import com.f19.general_setting.advanced_blocking.navigation.advancedBlocking
import com.f19.general_setting.black_list_account_number.navigation.blackListAccountNumber
import com.f19.general_setting.block_manage.navigation.blockManage
import com.f19.general_setting.change_language.navigation.changeLanguage
import com.f19.general_setting.contact_request_detail.navigation.contactRequestDetail
import com.f19.general_setting.detail_black_list_account_number.navigation.detailBlackListAccountNumber
import com.f19.general_setting.edit_black_list_account_number.navigation.editBlackListAccountNumber
import com.f19.general_setting.list_block.navigation.listBlock
import com.f19.general_setting.privacy_policy.navigation.privacyPolicy
import com.f19.general_setting.profile.navigation.myProfile
import com.f19.general_setting.setting.navigation.generalSetting
import com.f19.general_setting.setting_notification.navigation.settingNotification
import com.f19.general_setting.terms_of_service.navigation.termsOfService
import com.f19.general_setting.user_guide.navigation.userGuide
import com.f19.general_setting.viewed_me.navigation.viewedMe
import com.f19.home_container.navigation.homeContainer
import com.f19.message.navigation.messageGraph
import com.f19.report_bank_account.detail_blacklisted_bank_account.BankAccountDetailScreen
import com.f19.report_bank_account.list_report.ListReportOfBankAccountScreen
import com.f19.report_bank_account.report.ReportBankScreen
import com.f19.report_phone.navigation.reportPhone
import com.f19.report_phone_log.navigation.reportPhoneLog
import com.f19.search_business_tax_identification_detail.navigation.searchBusinessTaxIdentificationDetail
import com.f19.search_hotline_detail.navigation.searchHotlineDetail
import com.f19.search_personal_tax_identification_detail.navigation.searchPersonalTaxIdentificationDetail
import com.f19.search_phone_detail.navigation.searchPhoneDetail
import com.f19.search_screen.navigation.search
import com.f19.truecaller.viewmodel.MainViewModel
import com.f19.view_profile.navigation.viewProfile


@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun NavGraph(
    navHostController: NavHostController,
    snackbarViewModel: AppSnackbarViewModel,
    modifier: Modifier = Modifier,
    mainViewModel: MainViewModel,
) {

    val authState = mainViewModel.authState.collectAsState().value
    val shouldLogout = mainViewModel.shouldLogout.collectAsState().value
    val numberFromOtherApp = mainViewModel.contactFromOtherApp.collectAsState().value

    LaunchedEffect(shouldLogout) {
        if (shouldLogout) {
            navHostController.navigate(NavRoute.AuthRoute.route) {
                popUpTo(0) { inclusive = true }
            }
            mainViewModel.onLogoutHandled()
        }
    }

    if (authState == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val startDestination = when (authState) {
        MainViewModel.AuthState.AUTHENTICATED -> NavRoute.HomeRoute.route
        MainViewModel.AuthState.UNAUTHENTICATED -> NavRoute.AuthRoute.route
    }
    NavHost(
        navController = navHostController,
        startDestination = startDestination,
        modifier = modifier,
    ) {

        navigation(
            startDestination = Destination.CheckPhone.path,
            route = NavRoute.AuthRoute.route
        ) {
            checkPhone(navController = navHostController, snackbarViewModel = snackbarViewModel)
            otpCheck(navController = navHostController, snackbarViewModel = snackbarViewModel)
            sendMessage(navController = navHostController, snackbarViewModel = snackbarViewModel)
            createName(navController = navHostController, snackbarViewModel = snackbarViewModel)
        }

        navigation(
            startDestination = Destination.HomeContainer.path,
            route = NavRoute.HomeRoute.route
        ) {
            homeContainer(navController = navHostController, snackbarViewModel = snackbarViewModel, contact = numberFromOtherApp)
            viewProfile(navController = navHostController, snackbarViewModel = snackbarViewModel)
            search(navController = navHostController, snackbarViewModel = snackbarViewModel)
            addFavoriteContact(navController = navHostController, snackbarViewModel = snackbarViewModel)
            blockPhoneVlo(navController = navHostController, snackbarViewModel = snackbarViewModel)
            callLogAll(navController = navHostController)
            reportPhone(navController = navHostController)
            addContact(navController = navHostController)
            reportPhoneLog(navController = navHostController)
            contactToFavourite(navController = navHostController, snackbarViewModel = snackbarViewModel)
//            searchBankAccountDetail(navController = navHostController, snackbarViewModel = snackbarViewModel)
            searchBusinessTaxIdentificationDetail(navController = navHostController, snackbarViewModel = snackbarViewModel)
            searchHotlineDetail(navController = navHostController, snackbarViewModel = snackbarViewModel)
            searchPersonalTaxIdentificationDetail(navController = navHostController, snackbarViewModel = snackbarViewModel)
            searchPhoneDetail(navController = navHostController, snackbarViewModel = snackbarViewModel)
            filteredCallList(navController = navHostController, snackbarViewModel = snackbarViewModel)
            editContact(navController = navHostController)
        }
        navigation(
            startDestination = Destination.GeneralSetting.path,
            route = NavRoute.GeneralSetting.route
        ) {
            generalSetting(navController = navHostController)
            blockManage(navController = navHostController, snackbarViewModel)
            listBlock(navController = navHostController, snackbarViewModel)
            myProfile(navController = navHostController)
            viewedMe(navController = navHostController)
            settingNotification(navController = navHostController)
            blackListAccountNumber(navController = navHostController)
            addBlackListAccountNumber(navController = navHostController)
            detailBlackListAccountNumber(navController = navHostController)
            editBlackListAccountNumber(navController = navHostController)
            changeLanguage(navController = navHostController)
            privacyPolicy(navController = navHostController)
            termsOfService(navController = navHostController)
            userGuide(navController = navHostController)
            advancedBlocking(navController = navHostController, snackbarViewModel)
            contactRequestDetail(navController = navHostController)
        }
        navigation(
            startDestination = Destination.Message.path,
            route = NavRoute.Message.route
        ) {
            messageGraph(navController = navHostController)
            message(navController = navHostController)
            messageSetting(navController = navHostController)
            messageArchive(navController = navHostController)
            messageStar(navController = navHostController)
            messageDelete(navController = navHostController)
            messageLock(navController = navHostController)
            createPasswordMessage(navController = navHostController)
            changePasswordMessage(navController = navHostController)
            createMessage(navController = navHostController)
            enterPasswordMessage(navController = navHostController)
            settingPasswordMessage(navController = navHostController)
            searchMessage(navController = navHostController)
            listMessageSpam(navController = navHostController)
        }

        composable<Destination.BlacklistBankAccountDetailScreen> {
            val args = it.toRoute<Destination.BlacklistBankAccountDetailScreen>()

            BankAccountDetailScreen(
                bankId = args.bankId,
                bankCode = args.bankCode,
                accountNumber = args.accountNumber,
                onClickBack = navHostController::navigateUp,
                onClickListReport = { reportedBankAccountDomainEntity ->
                    navHostController.navigate(
                        Destination.ListReportOfBankAccountScreen(
                            bankId = reportedBankAccountDomainEntity.bankId,
                            accountNumber = reportedBankAccountDomainEntity.accountNumber
                        )
                    )
                },
                onClickReport = { reportedBankAccountDomainEntity ->
                    navHostController.navigate(Destination.AddBlacklistBankAccountScreen(
                        bankId = reportedBankAccountDomainEntity.bankId,
                        accountNumber = reportedBankAccountDomainEntity.accountNumber,
                        accountName = reportedBankAccountDomainEntity.accountName
                    ))
                }
            )
        }

        composable<Destination.AddBlacklistBankAccountScreen> {
            val args = it.toRoute<Destination.AddBlacklistBankAccountScreen>()

            ReportBankScreen(
                prefillBankId = args.bankId,
                prefillAccountNumber = args.accountNumber,
                prefillAccountName = args.accountName,
                navigateBack = navHostController::navigateUp
            )
        }

        composable<Destination.ListReportOfBankAccountScreen> {
            val args = it.toRoute<Destination.ListReportOfBankAccountScreen>()

            ListReportOfBankAccountScreen(
                bankId = args.bankId,
                accountNumber = args.accountNumber,
                onClickBack = navHostController::navigateUp,
            )
        }
    }
}