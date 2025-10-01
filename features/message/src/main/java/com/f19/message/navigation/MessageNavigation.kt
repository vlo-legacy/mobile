package com.f19.message.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.f19.common.constants.Destination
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
    navigation<Destination.MessageScreen>(
        startDestination = Destination.MessageCollection,
    ) {
        composable<Destination.MessageCollection>(
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "vlo_app://message_collection/{contact}"
                }
            ),
        ) { backStackEntry ->
            val contact = backStackEntry.arguments?.getString("contact") ?: ""
            MessageListScreenV2(
                onNavigateToMessageDetail = { conversation ->
                    navController.navigate(
                        Destination.MessageDetail(
                            threadId = conversation.threadId,
                            contactName = conversation.contactName,
                            contactAddress = conversation.address,
                        )
                    )
                },
                onCreateMessage = { navController.navigate(Destination.MessageCreate) },
                onClickSearch = {
                    navController.navigate(Destination.SearchMessageScreenV2)
                },
                navigateToSetupMessageLock = {
                    navController.navigate(Destination.SetupMessageLockDestination)
                },
                navigateToSettingMessageLock = {
                    navController.navigate(Destination.SettingMessageLockDestination)
                },
                contact = contact
            )
        }

        composable<Destination.SearchMessageScreenV2> {
            SearchConversationScreen(
                onBack = navController::navigateUp,
                navigateToChatScreen = { conversation ->
                    navController.navigate(
                        Destination.MessageDetail(
                            threadId = conversation.threadId,
                            contactName = conversation.contactName,
                            contactAddress = conversation.address,
                        )
                    )
                }
            )
        }

        composable<Destination.MessageDetail> { backStackEntry ->
            val messageDetail = backStackEntry.toRoute<Destination.MessageDetail>()

            MessageDetailScreen(
                threadId = messageDetail.threadId,
                contactName = messageDetail.contactName,
                contactAddress = messageDetail.contactAddress,
                onBackPressed = navController::navigateUp,
                onViewProfileClick = { phoneNumber, contactId ->
                    navController.navigate(
                        Destination.ViewProfile.withArgs(
                            phoneNumber,
                            contactId,
                            "false"
                        )
                    ) {
                        popUpTo(
                            Destination.ViewProfile.withArgs(
                                phoneNumber,
                                contactId,
                                "false"
                            )
                        ) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onAddContactClick = {
                    navController.navigate(Destination.AddContact.withArgs(messageDetail.contactAddress,"false"))
                }
            )
        }
        composable<Destination.MessageCreate> {
            CreateNewConversationScreen(
                onBackPressed = navController::navigateUp,
                onContactClicked = { contact ->
                    navController.navigate(
                        Destination.MessageDetail(
                            threadId = contact.threadId,
                            contactName = contact.name,
                            contactAddress = contact.address,
                        )
                    ) {
                        popUpTo<Destination.MessageCreate> {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable<Destination.GuideMessageLockDestination> {
            GuideMessageLockScreen(
                onBack = navController::navigateUp,
                onContinue = {
                    navController.navigate(Destination.SetupMessageLockDestination) {
                        popUpTo<Destination.GuideMessageLockDestination> {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable<Destination.SetupMessageLockDestination> {
            SetupMessagePinScreen(
                navigateToConfirmPin = { pin ->
                    navController.navigate(Destination.ConfirmMessageLockDestination(pin))
                },
                onBack = navController::navigateUp,
            )
        }

        composable<Destination.ConfirmMessageLockDestination> {
            val args = it.toRoute<Destination.ConfirmMessageLockDestination>()
            ConfirmMessagePinScreen(
                pin = args.setupPin,
                onBack = navController::navigateUp,
                onConfirmedPin = {
                    navController.popBackStack(Destination.SetupMessageLockDestination::class, inclusive = true)
                }
            )
        }

        composable<Destination.SettingMessageLockDestination> {
            SettingMessageLockScreen(
                onBack = navController::navigateUp,
                navigateToSetupPIN = {
                    navController.navigate(Destination.SetupMessageLockDestination)
                }
            )
        }
    }
}