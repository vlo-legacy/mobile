package com.f19.home_container

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.message.ui.viewmodel.MessageScreenViewModel

@Composable
fun HomeContainerRouter(
    navController: NavController,
    viewModel: MessageScreenViewModel = hiltViewModel(),
) {
//    MessageScreen(
//        viewModel = viewModel,
//        navController = navController
//    )
}