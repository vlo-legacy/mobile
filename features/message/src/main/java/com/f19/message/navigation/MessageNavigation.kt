package com.f19.message.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.f19.common.constants.AddContact
import com.f19.common.constants.ChatGraph
import com.f19.common.constants.ConfirmMessageLockDestination
import com.f19.common.constants.GuideMessageLockDestination
import com.f19.common.constants.MessageCollection
import com.f19.common.constants.MessageCreate
import com.f19.common.constants.MessageDetail
import com.f19.common.constants.SearchMessageScreenV2
import com.f19.common.constants.SettingMessageLockDestination
import com.f19.common.constants.SetupMessageLockDestination
import com.f19.common.constants.ViewProfile
import com.f19.message.presentation.chat.MessageDetailScreen
import com.f19.message.presentation.conversationList.MessageListScreenV2
import com.f19.message.presentation.createConversation.CreateNewConversationScreen
import com.f19.message.presentation.pinLock.confirm.ConfirmMessagePinScreen
import com.f19.message.presentation.pinLock.guide.GuideMessageLockScreen
import com.f19.message.presentation.pinLock.setting.SettingMessageLockScreen
import com.f19.message.presentation.pinLock.setup.SetupMessagePinScreen
import com.f19.message.presentation.search.SearchConversationScreen

fun NavGraphBuilder.messageGraph(
    navController: NavController,
) {
    navigation<ChatGraph>(
        startDestination = MessageCollection(),
    ) {
        composable<MessageCollection>(
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "vlo_app://view_chat/{phoneNumber}"
                }
            )
        ) { backStackEntry ->
            val args = backStackEntry.toRoute<MessageCollection>()
            MessageListScreenV2(
                onNavigateToMessageDetail = { conversation ->
                    navController.navigate(
                        MessageDetail(
                            threadId = conversation.threadId,
                            contactName = conversation.contactName,
                            contactAddress = conversation.address,
                        )
                    )
                },
                onCreateMessage = { navController.navigate(MessageCreate) },
                onClickSearch = {
                    navController.navigate(SearchMessageScreenV2)
                },
                navigateToSetupMessageLock = {
                    navController.navigate(SetupMessageLockDestination)
                },
                navigateToSettingMessageLock = {
                    navController.navigate(SettingMessageLockDestination)
                },
                contact = args.phoneNumber
            )
        }

        composable<SearchMessageScreenV2> {
            SearchConversationScreen(
                onBack = navController::navigateUp,
                navigateToChatScreen = { conversation ->
                    navController.navigate(
                        MessageDetail(
                            threadId = conversation.threadId,
                            contactName = conversation.contactName,
                            contactAddress = conversation.address,
                        )
                    )
                }
            )
        }

        composable<MessageDetail> { backStackEntry ->
            val messageDetail = backStackEntry.toRoute<MessageDetail>()

            MessageDetailScreen(
                threadId = messageDetail.threadId,
                contactName = messageDetail.contactName,
                contactAddress = messageDetail.contactAddress,
                onBackPressed = navController::navigateUp,
                onViewProfileClick = { phoneNumber, contactId ->
                    navController.navigate(
                        ViewProfile(
                            phoneNumber,
                            contactId,
                            false
                        )
                    ) {
                        popUpTo(
                            ViewProfile(
                                phoneNumber,
                                contactId,
                                false
                            )
                        ) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onAddContactClick = {
                    navController.navigate(
                        AddContact(
                            messageDetail.contactAddress,
                            false
                        )
                    )
                }
            )
        }
        composable<MessageCreate> {
            CreateNewConversationScreen(
                onBackPressed = navController::navigateUp,
                onContactClicked = { contact ->
                    navController.navigate(
                        MessageDetail(
                            threadId = contact.threadId,
                            contactName = contact.name,
                            contactAddress = contact.address,
                        )
                    ) {
                        popUpTo<MessageCreate> {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable<GuideMessageLockDestination> {
            GuideMessageLockScreen(
                onBack = navController::navigateUp,
                onContinue = {
                    navController.navigate(SetupMessageLockDestination) {
                        popUpTo<GuideMessageLockDestination> {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable<SetupMessageLockDestination> {
            SetupMessagePinScreen(
                navigateToConfirmPin = { pin ->
                    navController.navigate(ConfirmMessageLockDestination(pin))
                },
                onBack = navController::navigateUp,
            )
        }

        composable<ConfirmMessageLockDestination> {
            val args = it.toRoute<ConfirmMessageLockDestination>()
            ConfirmMessagePinScreen(
                pin = args.setupPin,
                onBack = navController::navigateUp,
                onConfirmedPin = {
                    navController.popBackStack(SetupMessageLockDestination::class, inclusive = true)
                }
            )
        }

        composable<SettingMessageLockDestination> {
            SettingMessageLockScreen(
                onBack = navController::navigateUp,
                navigateToSetupPIN = {
                    navController.navigate(SetupMessageLockDestination)
                }
            )
        }
    }
}