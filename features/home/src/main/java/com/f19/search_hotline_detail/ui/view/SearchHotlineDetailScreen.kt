package com.f19.search_hotline_detail.ui.view


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.designsystem.components.appbar.TopBarCustom
import com.f19.model.response.HotlineInfo
import com.f19.resource.R
import com.f19.search_hotline_detail.ui.viewmodel.SearchHotlineDetailViewModel
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchHotlineDetailScreen(
    navController: NavController,
    viewModel: SearchHotlineDetailViewModel,
    hotlineInfo:HotlineInfo?
) {
    Scaffold(
        topBar = {
            TopBarCustom(
                title = "Chi tiết Hotline",
                titleStyle = TextStyle(
                    fontSize = 18.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF333333),
                    letterSpacing = 0.25.sp,
                ),
                iconColor = Color.Black,
                iconPainter = painterResource(id = R.drawable.ic_back),
                iconContentDescription = "Quay lại",
                onIconClick = { navController.popBackStack() }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) { }
    }
}