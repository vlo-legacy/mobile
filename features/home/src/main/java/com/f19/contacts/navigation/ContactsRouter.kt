package com.f19.contacts.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.contacts.ui.view.ContactsScreen
import com.f19.contacts.ui.viewmodel.ContactsScreenViewModel

@Composable
fun ContactsRouter(
    navController: NavController,
    viewModel: ContactsScreenViewModel = hiltViewModel(),
) {
    ContactsScreen(
        viewModel = viewModel,
        navController = navController
    )
}