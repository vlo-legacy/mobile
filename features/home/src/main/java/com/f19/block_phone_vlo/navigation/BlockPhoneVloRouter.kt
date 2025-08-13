package com.f19.block_phone_vlo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.block_phone_vlo.ui.event.BlockPhoneVloEvent
import com.f19.block_phone_vlo.ui.view.BlockPhoneVloScreen
import com.f19.block_phone_vlo.ui.viewmodel.BlockPhoneVloViewModel
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.model.response.BlockedContactToDB

@Composable
fun BlockPhoneVloRouter(
    navController: NavController,
    viewModel: BlockPhoneVloViewModel = hiltViewModel(),
    snackbarViewModel: AppSnackbarViewModel,
) {
    // Lấy blockContactsVlo từ savedStateHandle
    val blockContactsVlo = navController.previousBackStackEntry?.savedStateHandle?.get<List<BlockedContactToDB>>("blockContactsVlo")
    
    // Cập nhật blockContactsVlo vào ViewModel
    LaunchedEffect(blockContactsVlo) {
        blockContactsVlo?.let { contacts ->
            if (contacts.isNotEmpty()) {
                viewModel.onEvent(BlockPhoneVloEvent.UpdateBlockContactsVlo(contacts))
            }
        }
    }
    
    BlockPhoneVloScreen(
        viewModel = viewModel,
        navController = navController,
        snackbarViewModel= snackbarViewModel,
    )
}