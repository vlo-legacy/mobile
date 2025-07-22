package com.f19.block_phone_vlo.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.block_phone_vlo.ui.view.BlockPhoneVloScreen
import com.f19.block_phone_vlo.ui.viewmodel.BlockPhoneVloViewModel

@Composable
fun BlockPhoneVloRouter(
    navController: NavController,
    viewModel: BlockPhoneVloViewModel = hiltViewModel(),
) {
    BlockPhoneVloScreen(
        viewModel = viewModel,
        navController = navController
    )
}