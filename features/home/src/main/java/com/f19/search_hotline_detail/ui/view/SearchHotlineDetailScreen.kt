package com.f19.search_hotline_detail.ui.view


import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.navigation.NavController
import com.f19.call.extensions.openOnGoogleSearch
import com.f19.call.extensions.shareNativeModel
import com.f19.call_ui_handle.view.CallUiHandle
import com.f19.designsystem.components.appbar.TopBarCustom
import com.f19.designsystem.components.card.InfoListCard
import com.f19.designsystem.components.card.InfoListItem
import com.f19.model.response.HotlineInfo
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.resource.R
import com.f19.search_hotline_detail.ui.viewmodel.SearchHotlineDetailViewModel
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchHotlineDetailScreen(
    navController: NavController,
    viewModel: SearchHotlineDetailViewModel,
    hotlineInfo: SearchHotlineDomainEntity.HotlineInfoDomainEntity?
) {
    val context = LocalContext.current

    LaunchedEffect(hotlineInfo) {
        viewModel.init(hotlineInfo)
    }

    val uiState by viewModel.state.collectAsState()

    if (uiState.showCallUiHandle) {
        CallUiHandle(
            phoneNumber = hotlineInfo?.number ?: "",
            onDismiss = { viewModel.onCallUiHandleDismiss() },
        )
    }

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
                onIconClick = { navController.navigateUp() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color.White)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.size(18.dp))
            Icon(
                painter = painterResource(id = R.drawable.ic_call_test),
                contentDescription = null,
                modifier = Modifier.size(96.dp),
                tint = Color.Gray,
            )
            Spacer(modifier = Modifier.size(16.dp))
            Text(
                text = hotlineInfo?.name ?: "...",
                style = TextStyle(
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(700),
                    color = Color(0xFF131313),
                    textAlign = TextAlign.Center,
                )
            )
            Spacer(modifier = Modifier.size(24.dp))
            InfoListCard(
                items = listOf(
                    InfoListItem("Số hotline", hotlineInfo?.number ?: "..."),
                    InfoListItem("Tên hotline", hotlineInfo?.name ?: "..."),
                    InfoListItem("Phân loại", hotlineInfo?.classification ?: "..."),
                    InfoListItem("Loại điện thoại", hotlineInfo?.phone_type ?: "..."),
                    InfoListItem("Loại", hotlineInfo?.type ?: "..."),
                    InfoListItem("Điểm spam", hotlineInfo?.spam_score?.toString() ?: "...")
                ),
                titleTextStyle = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959),
                ),
                valueTextStyle = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF131313),
                )
            )
            Spacer(Modifier.size(8.dp))

            // Card 2: Báo cáo
            InfoListCard(
                items = listOf(
                    InfoListItem(
                        title = "Báo cáo",
                        value = "0 lượt báo cáo",
                        trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                        onClick = { /* xử lý click */ }
                    )
                ),
                titleTextStyle = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959),
                ),
                valueTextStyle = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF131313),
                )
            )

            Spacer(Modifier.size(8.dp))

            // Card 3: Hành động
            InfoListCard(
                items = listOf(
                    InfoListItem(
                        title = "Gọi hotline",
                        leadingIcon = painterResource(id = R.drawable.ic_call),
                        trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                        onClick = viewModel::callHandle
                    ),
                    InfoListItem(
                        title = "Tìm kiếm trên web",
                        leadingIcon = painterResource(id = R.drawable.ic_web_search),
                        trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                        onClick = {
                            context.openOnGoogleSearch(hotlineInfo?.number ?: "")
                        }
                    ),
                    InfoListItem(
                        title = "Chia sẻ số hotline",
                        leadingIcon = painterResource(id = R.drawable.ic_share),
                        trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                        onClick = {
                            context.shareNativeModel(
                                body = "Số hotline: ${hotlineInfo?.number} - tên: ${hotlineInfo?.name}",
                                title = "Chia sẻ số hotline"
                            )
                        }
                    )
                ),
                titleTextStyle = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF131313),
                    textAlign = TextAlign.Center,
                )
            )
            Spacer(Modifier.size(40.dp))
        }
    }
}