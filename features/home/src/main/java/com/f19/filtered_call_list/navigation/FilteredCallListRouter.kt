package com.f19.filtered_call_list.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.filtered_call_list.ui.view.FilteredCallListScreen
import com.f19.filtered_call_list.ui.viewmodel.FilteredCallListViewModel

@Composable
fun FilteredCallListRouter(
    navController: NavController,
    page: String,
    viewModel: FilteredCallListViewModel = hiltViewModel(),
    snackbarViewModel: AppSnackbarViewModel,
) {
    FilteredCallListScreen(
        navController = navController,
        page = page,
        viewModel = viewModel,
        snackbarViewModel=snackbarViewModel
    )
} 