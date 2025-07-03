package com.f19.general_setting.viewed_me.ui.view

import android.util.Log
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.f19.general_setting.viewed_me.ui.event.ViewedMeEvent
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
        // Top Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 12.dp)
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    painter = painterResource(id = R.drawable.arrow_back),
                    contentDescription = "Back",
                    tint = Color.Black
                )
            }
            Text(
                text = "Ai đang theo dõi tôi",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
            )
        }

        // Tab Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
        ) {
            Text(
                text = "Đã xem tôi",
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp)
                    .background(Color(0xFFF5F5F5), RoundedCornerShape(topStart = 8.dp))
                    .padding(vertical = 8.dp, horizontal = 16.dp),
                color = Color(0xFF3CAC24),
                fontWeight = FontWeight.Medium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Text(
                text = "Đã tìm kiếm tôi",
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp)
                    .padding(vertical = 8.dp, horizontal = 16.dp),
                color = Color.Gray,
                fontWeight = FontWeight.Medium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        Divider(color = Color.LightGray, thickness = 1.dp)

        // Danh sách người đã xem
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(state.value.users) { user ->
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
    }
}

@Composable
fun ViewedUserItem(
    user: Viewer,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(user.userId)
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
                text = user.name?:"UK",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF131313)
            )
            Text(
                text = user.viewedAt,
                fontSize = 12.sp,
                color = Color(0xFF999999)
            )
        }
    }
}