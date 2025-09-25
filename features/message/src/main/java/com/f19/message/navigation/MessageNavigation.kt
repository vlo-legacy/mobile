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
    }
}