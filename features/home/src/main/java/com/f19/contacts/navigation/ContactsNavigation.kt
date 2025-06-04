package com.f19.contacts.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.contacts(
    navController: NavController
) {
    composable(route = Destination.Contacts.path) {
        ContactsRouter(
            navController = navController,
        )
    }
}