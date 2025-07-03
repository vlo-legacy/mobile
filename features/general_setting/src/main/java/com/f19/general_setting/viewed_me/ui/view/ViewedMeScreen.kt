package com.f19.general_setting.viewed_me.ui.view

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.f19.designsystem.constants.DeviceUtils
import com.f19.general_setting.viewed_me.ui.event.ViewedMeEvent
import com.f19.general_setting.viewed_me.ui.state.ViewedMeTab
import com.f19.general_setting.viewed_me.ui.viewmodel.ViewedMeViewModel
import com.f19.model.response.Viewer
import com.f19.resource.R

@Composable
fun ViewedMeScreen(
    navController: NavController,
    viewModel: ViewedMeViewModel = hiltViewModel()
) {
    val state = viewModel.state.collectAsState()

    // Gọi sự kiện làm mới khi vào màn hình
    LaunchedEffect(Unit) {
        viewModel.onEvent(ViewedMeEvent.RefreshViewedUsers)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Spacer(modifier = Modifier.height(DeviceUtils.statusBarHeight() + 11.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFFFFFF))
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFFFFF))
                    .padding(horizontal = 8.dp)
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { navController.popBackStack() },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.arrow_back),
                        contentDescription = "Back",
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Ai đang theo dõi tôi",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF333333),
                        letterSpacing = 0.25.sp
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height( 11.dp))
        // Tab Row
        // Trong ViewedMeScreen.kt, thay thế phần Row của tab
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp)
        ) {
            // Tab "Đã xem tôi"
            Column(
                modifier = Modifier
                    .width(99.dp)
                    .height(36.dp)
                    .padding(bottom = 4.dp) // Padding dưới để tạo khoảng cách cho Divider
            ) {
                Text(
                    text = "Đã xem tôi",
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight(500),
                        color = if (state.value.selectedTab == ViewedMeTab.VIEWED) Color(0xFF24A85D) else Color(0xFF595959)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp, top = 8.dp, end = 12.dp, bottom = 8.dp)
                        .background(
                            color = if (state.value.selectedTab == ViewedMeTab.VIEWED) Color(0xFFF5F5F5) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            viewModel.onEvent(ViewedMeEvent.ChangeTab(ViewedMeTab.VIEWED))
                            Log.d("ViewedMeScreen", "Clicked 'Đã xem tôi', selectedTab: ${state.value.selectedTab}, color applied: ${if (state.value.selectedTab == ViewedMeTab.VIEWED) "0xFF24A85D" else "0xFF030303"}")
                        },
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                // Divider dưới tab "Đã xem tôi" khi được chọn
                if (state.value.selectedTab == ViewedMeTab.VIEWED) {
                    Divider(
                        modifier = Modifier
                            .width(99.dp),
                        color = Color(0xFF24A85D),
                        thickness = 2.dp
                    )
                }
            }


            // Tab "Đã tìm kiếm tôi"
            Column(
                modifier = Modifier
                    .width(131.dp)
                    .height(36.dp)
                    .padding(bottom = 4.dp) // Padding dưới để tạo khoảng cách cho Divider
            ) {
                Text(
                    text = "Đã tìm kiếm tôi",
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight(500),
                        color = if (state.value.selectedTab == ViewedMeTab.SEARCHED) Color(0xFF24A85D) else Color(0xFF595959)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp, top = 8.dp, end = 12.dp, bottom = 8.dp)
                        .clickable {
                            viewModel.onEvent(ViewedMeEvent.ChangeTab(ViewedMeTab.SEARCHED))
                            Log.d("ViewedMeScreen", "Clicked 'Đã tìm kiếm tôi', selectedTab: ${state.value.selectedTab}, color applied: ${if (state.value.selectedTab == ViewedMeTab.SEARCHED) "0xFF24A85D" else "0xFF030303"}")
                        },
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                // Divider dưới tab "Đã tìm kiếm tôi" khi được chọn
                if (state.value.selectedTab == ViewedMeTab.SEARCHED) {
                    Divider(
                        modifier = Modifier
                            .width(131.dp),
                        color = Color(0xFF24A85D),
                        thickness = 2.dp
                    )
                }
            }
        }


        Divider(color = Color(0xFFF5F4F4), thickness = 0.4.dp)

        // Danh sách người đã xem dựa trên tab được chọn
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            val contentToDisplay = when (state.value.selectedTab) {
                ViewedMeTab.VIEWED -> state.value.viewer?.data?.content ?: emptyList()
                ViewedMeTab.SEARCHED -> state.value.search?.data?.content ?: emptyList()
            }
            items(contentToDisplay) { user ->
                ViewedUserItem(
                    user = user,
                    onClick = { Log.d("ViewedMeScreen", "Clicked on ${user.name}") }
                )
                Divider(modifier = Modifier.padding(start = 68.dp), color = Color.LightGray)
            }
        }

        // Hiển thị loading hoặc error nếu có
        if (state.value.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.Green)
            }
        }
        state.value.error?.let { error ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = error, color = Color.Red)
            }
        }

        // Thêm log để debug
        LaunchedEffect(state.value.viewer, state.value.search, state.value.selectedTab) {
            Log.d("ViewedMeScreen", "Viewer state: ${state.value.viewer}")
            Log.d("ViewedMeScreen", "Search state: ${state.value.search}")
            Log.d("ViewedMeScreen", "Selected tab: ${state.value.selectedTab}")
            Log.d("ViewedMeScreen", "Viewer data content: ${state.value.viewer?.data?.content}")
            Log.d("ViewedMeScreen", "Search data content: ${state.value.search?.data?.content}")
        }
    }
}

@Composable
fun ViewedUserItem(
    user: Viewer,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(user.userId) // Sử dụng userId tạm thời
                .crossfade(true)
                .build(),
            contentDescription = user.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .border(1.dp, Color.LightGray, CircleShape)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = user.name ?: "UK",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF131313)
            )
            Text(
                text = user.viewedAt ?:user.timestamp, // Hiển thị ngày/thời gian xem
                fontSize = 12.sp,
                color = Color(0xFF999959) // Sửa lỗi typo từ 0xFF999999
            )
        }
    }
}