package com.f19.view_profile.ui.view

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.ReportOff
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.f19.account.ui.viewmodel.AccountScreenViewModel
import com.f19.resource.R
import com.f19.view_profile.ui.state.ProfileType
import com.f19.view_profile.ui.state.typeCode
import com.f19.view_profile.ui.view.components.DetailItem
import com.f19.view_profile.ui.view.components.ProfileActionButton
import com.f19.view_profile.ui.viewmodel.ViewProfileScreenViewModel
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewProfileScreen(
    navController: NavController,
    viewModel: ViewProfileScreenViewModel
) {
    val state by viewModel.state.collectAsState()
    val type = state.dataViewProfile?.typeCode()

    @DrawableRes val bgRes = when (type) {
        0, 1 -> R.drawable.bg_strange_profile
        2, 3, 4 -> R.drawable.bg_profile_spam
        else -> R.drawable.bg_strange_profile
    }

    @DrawableRes val avatarRes = when (type) {
        0, 1 -> R.drawable.ic_call_test
        2, 3, 4 -> R.drawable.view_profile_spam
        else -> R.drawable.ic_call_test
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->

        Box(
            modifier = Modifier.padding(innerPadding)
        ) {
            Image(
                painter = painterResource(
                    id = bgRes
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )

            Column(modifier = Modifier.fillMaxSize()) {
                Spacer(modifier = Modifier.height(32.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {}) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_back),
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = "VLO ĐÃ KIỂM CHỨNG",
                        modifier = Modifier
                            .weight(1f),
                        style = TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 24.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(500),
                            color = Color(0xB2FFFFFF),
                            textAlign = TextAlign.Center,
                        )
                    )
                    IconButton(onClick = { /* more */ }) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "More",
                            tint = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.height(52.dp))
                Box(modifier = Modifier.fillMaxSize()){
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 24.dp,
                            topEnd = 24.dp,
                            bottomStart = 0.dp,
                            bottomEnd = 0.dp
                        ),
                        color = Color.White,
                        tonalElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    ) {

                    }
                    Column (
                        horizontalAlignment = Alignment.CenterHorizontally
                    ){
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(90.dp)
//                                .align(Alignment.TopCenter)
                                .offset(y = -(90.dp / 2))
                                .background(Color.White, CircleShape)
                        ) {
                            Icon(
                                painter = painterResource(avatarRes),
                                contentDescription = null,
                                tint =if(type!=null &&type>1){
                                    Color(0xFFE23744)
                                }else{
                                    Color.Gray
                                }
                            )
                        }
                        Column(modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Spam",
                                        style = TextStyle(
                                            fontSize = 24.sp,
                                            lineHeight = 36.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(600),
                                            color = Color(0xFF000000),

                                            textAlign = TextAlign.Center,
                                        )
                                    )
                                    IconButton(onClick = {}) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_edit),
                                            contentDescription = "Edit",
                                            tint = Color(0xff4253F0)
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "0911 331 192",
                                        style = TextStyle(
                                            fontSize = 14.sp,
                                            lineHeight = 36.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = Color(0x99333333),

                                            textAlign = TextAlign.Center,
                                        )
                                    )
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_dot),
                                        contentDescription = null,
                                        modifier = Modifier.size(width = 16.dp, height = 16.dp),
                                    )
                                    Text(
                                        text = "Không có trong danh bạ",
                                        style = TextStyle(
                                            fontSize = 14.sp,
                                            lineHeight = 36.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = Color(0x99333333),
                                            textAlign = TextAlign.Center,
                                        )
                                    )
                                }
                            }

                            Spacer(Modifier.height(20.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                ProfileActionButton(R.drawable.ic_call_calling_profile, "Gọi", {},type!=null &&type>1)
                                ProfileActionButton(R.drawable.ic_messages, "Tin Nhắn", {},type!=null &&type>1)
                                ProfileActionButton(R.drawable.ic_flag, "Báo Cáo", {},type!=null &&type>1)
                                ProfileActionButton(R.drawable.ic_profile_tym, "Bỏ thích", {},type!=null &&type>1)
                                ProfileActionButton(R.drawable.ic_profile_block, "Chặn", {},type!=null &&type>1)
                            }
                            Spacer(Modifier.height(20.dp))
                            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                DetailItem(
                                    icon = R.drawable.ic_phone_profile,
                                    label = "Số điện thoại",
                                    value = "0988819305"
                                )
                                DetailItem(
                                    icon = R.drawable.calendar,
                                    label = "Ngày tháng Năm sinh",
                                    value = "02/09/1982"
                                )
                                DetailItem(
                                    icon = R.drawable.ic_briefcase,
                                    label = "Nghề nghiệp",
                                    value = "Nhân viên phân tích nghiệp vụ"
                                )
                                DetailItem(
                                    icon = R.drawable.ic_building,
                                    label = "Cơ quan",
                                    value = "Công ty CP giải pháp và dịch vụ ICTVINA "
                                )
                                DetailItem(
                                    icon = R.drawable.ic_loaction_profile,
                                    label = "Nơi sinh",
                                    value = "Hiệp Hòa/ Bắc Giang"
                                )
                                DetailItem(
                                    icon = R.drawable.ic_house,
                                    label = "Nơi ở hiện nay",
                                    value = "Văn Quán/ Hà Đông/ Hà Nội"
                                )
                                DetailItem(
                                    icon = R.drawable.ic_user_edit,
                                    label = "Giới thiệu bản thân",
                                    value = "Đang trong mối quan hệ mở"
                                )
                            }

                            Spacer(Modifier.height(24.dp))
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                shape = RoundedCornerShape(12.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        "Lịch sử cuộc gọi",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(Modifier.height(8.dp))
//                            profile.callHistory.take(4).forEach { record ->
//                                CallHistoryRow(record)
//                                Divider(modifier = Modifier.padding(vertical = 8.dp))
//                            }
//                            TextButton(
//                                onClick = onViewAllCalls,
//                                modifier = Modifier.align(Alignment.CenterHorizontally)
//                            ) {
//                                Text("Xem toàn bộ")
//                            }
                                }
                            }
//                            Spacer(Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }
}
