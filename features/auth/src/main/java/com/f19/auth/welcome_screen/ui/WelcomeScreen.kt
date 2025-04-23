package com.f19.auth.welcome_screen.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.auth.welcome_screen.ui.viewmodel.WelcomeViewModel
import com.f19.common.constants.Destination
import com.f19.designsystem.components.button.GradientButton
import com.f19.model.WelcomePage
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.HorizontalPagerIndicator
import kotlinx.coroutines.launch
import com.f19.resource.R as rResource
import com.google.accompanist.pager.rememberPagerState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeScreen(
    viewModel: WelcomeViewModel,
    navController: NavController
) {
    val pages = listOf(
        WelcomePage(
            imageRes = rResource.drawable.secure,
            title = "Ứng dụng đáng tin cậy và an toàn nhất",
            subtitle = "Dữ liệu người dùng được mã hóa và bảo vệ nghiêm ngặt bằng công nghệ tiên tiến của chúng tôi"
        ),
        WelcomePage(
            imageRes = rResource.drawable.incoming,
            title = "Biết ai đang gọi đến",
            subtitle = "Không còn lo lắng khi có số lạ gọi đến. Ứng dụng giúp bạn nhận diện tên người gọi ngay cả khi họ không có trong danh bạ."
        ),
        WelcomePage(
            imageRes = rResource.drawable.manage,
            title = "Quản lý cuộc gọi & tin nhắn dễ dàng",
            subtitle = "Tất cả trong một: gọi điện, nhắn tin, ghi âm và sao lưu – nhanh chóng, bảo mật và tiện lợi hơn bao giờ hết."
        )
    )

    val pagerState = rememberPagerState()

    Scaffold(
        containerColor = Color.Black
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalPager(
                count = pages.size,
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val p = pages[page]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = p.imageRes),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.height(24.dp))
                    Text(
                        text = p.title,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = p.subtitle,
                        color = Color(0xFFCE93D8),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(24.dp))
                }
            }

            // Indicator
            HorizontalPagerIndicator(
                pagerState = pagerState,
                activeColor = Color(0xFFBA68C8),
                inactiveColor = Color.Gray,
                indicatorWidth = 20.dp,
                indicatorHeight = 8.dp,
                spacing = 8.dp,
                modifier = Modifier.padding(16.dp)
            )

            // Button
            val scope = rememberCoroutineScope()
            GradientButton(
                text = if (pagerState.currentPage < pages.lastIndex) "Tiếp theo →" else "Bắt đầu →",
                gradient = Brush.horizontalGradient(listOf(Color(0xFF8A2BE2), Color(0xFFDA70D6))),
                onClick = {
                    if (pagerState.currentPage < pages.lastIndex) {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    } else {
                        navController.navigate(Destination.LoginOtp.path)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .height(50.dp)
            )
        }
    }
}
