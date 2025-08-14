package com.f19.search_hotline_detail.ui.view


import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.navigation.NavController
import com.f19.model.response.HotlineInfo
import com.f19.search_hotline_detail.ui.viewmodel.SearchHotlineDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchHotlineDetailScreen(
    navController: NavController,
    viewModel: SearchHotlineDetailViewModel,
    hotlineInfo:HotlineInfo?
) {

}