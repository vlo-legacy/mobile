package com.f19.search_phone_detail.ui.view


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.designsystem.components.appbar.TopBarCustom
import com.f19.designsystem.components.card.InfoListCard
import com.f19.designsystem.components.card.InfoListItem
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.model.response.PhoneNumberInfo
import com.f19.search_phone_detail.ui.viewmodel.SearchPhoneDetailViewModel
import com.f19.resource.R
import com.f19.search_phone_detail.ui.components.RequestContactCard
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchPhoneDetailScreen(
    navController: NavController,
    viewModel: SearchPhoneDetailViewModel,
    phoneInfo: PhoneNumberInfo? = null
) {

    LaunchedEffect(phoneInfo) {
        viewModel.init(phoneInfo)
    }

    val uiState by viewModel.state.collectAsState()
    val scrollState = rememberScrollState()
    LoadingOverlay(isLoading = uiState.isLoading, title = "Loading ...") {
        Scaffold(
            topBar = {
                TopBarCustom(
                    title = "Chi tiết số điện thoại",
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
            if (phoneInfo?.number != null) {
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .verticalScroll(scrollState)
                        .fillMaxSize()
                        .background(Color.White)
                        .padding(20.dp),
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
                        text = phoneInfo?.name ?: "...",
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
                            InfoListItem("Số điện thoại", phoneInfo?.number ?: "..."),
                            InfoListItem("Tên riêng", phoneInfo?.name ?: "..."),
                            InfoListItem("Tên đăng ký", phoneInfo?.name_id ?: "..."),
                            InfoListItem("Phân Loại", phoneInfo?.classification ?: "..."),
                            InfoListItem("Loại điện thoại", phoneInfo?.phone_type ?: "..."),
                            InfoListItem("Loại spam", phoneInfo?.spam_type ?: "...")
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
                                title = "Lưu vào danh bạ",
                                leadingIcon = painterResource(id = R.drawable.ic_add_contact),
                                trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                                onClick = { /* xử lý */ }
                            ),
                            InfoListItem(
                                title = "Tìm kiếm trên web",
                                leadingIcon = painterResource(id = R.drawable.ic_web_search),
                                trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                                onClick = { /* xử lý */ }
                            ),
                            InfoListItem(
                                title = "Chia sẻ số tài khoản",
                                leadingIcon = painterResource(id = R.drawable.ic_share),
                                trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                                onClick = { /* xử lý */ }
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
            } else {
                Column(modifier = Modifier.padding(innerPadding)) {
                    when (uiState.ukPhoneInfo?.requestStatus) {
                        "PENDING" -> {
                            RequestContactCard(
                                message = "Các thông tin cá nhân đang bị ẩn. Bạn cần gửi yêu cầu liên lạc để xem thông tin.",
                                onRequestClick = { /* Không làm gì vì đang pending */ },
                                onCancelClick = {
                                    viewModel.cancelContactRequest(
                                        uiState.ukPhoneInfo?.userId ?: ""
                                    )
                                },
                                isButtonEnabled = false,
                                isOutlinedButton = true,
                                buttonText = "Đã gửi yêu cầu liên lạc",
                                modifier = Modifier
                            )
                        }

                        "ACCEPTED" -> {
                            Column(
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .verticalScroll(scrollState)
                                    .fillMaxSize()
                                    .background(Color.White)
                                    .padding(20.dp),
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
                                    text = uiState.ukPhoneInfo?.name ?: "...",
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
                                        InfoListItem(
                                            "Số điện thoại",
                                            uiState.ukPhoneInfo?.phoneNumber ?: "..."
                                        ),
                                        InfoListItem(
                                            "Tên riêng",
                                            uiState.ukPhoneInfo?.name ?: "..."
                                        ),
                                        InfoListItem(
                                            "Tên đăng ký",
                                            uiState.ukPhoneInfo?.name ?: "..."
                                        ),
                                        InfoListItem(
                                            "Phân Loại",
                                            uiState.ukPhoneInfo?.classification ?: "..."
                                        ),
                                        InfoListItem(
                                            "Loại điện thoại",
                                            uiState.ukPhoneInfo?.name ?: "..."
                                        ),
                                        InfoListItem(
                                            "Loại spam",
                                            uiState.ukPhoneInfo?.name ?: "..."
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
                                            title = "Lưu vào danh bạ",
                                            leadingIcon = painterResource(id = R.drawable.ic_add_contact),
                                            trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                                            onClick = { /* xử lý */ }
                                        ),
                                        InfoListItem(
                                            title = "Tìm kiếm trên web",
                                            leadingIcon = painterResource(id = R.drawable.ic_web_search),
                                            trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                                            onClick = { /* xử lý */ }
                                        ),
                                        InfoListItem(
                                            title = "Chia sẻ số tài khoản",
                                            leadingIcon = painterResource(id = R.drawable.ic_share),
                                            trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                                            onClick = { /* xử lý */ }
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

                        "REJECTED" -> {
                            RequestContactCard(
                                buttonText = "Yêu cầu liên lạc",
                                message = "Yêu cầu liên lạc của bạn đã bị từ chối. Bạn có muốn yêu cầu lại không?",
                                onRequestClick = {
                                    viewModel.sendContactRequest(uiState.ukPhoneInfo?.userId ?: "")
                                },
                                onCancelClick = { /* Không làm gì vì đã bị từ chối */ },
                                modifier = Modifier
                            )
                        }

                        "DELETED" -> {
                            RequestContactCard(
                                message = "Tài khoản này đã bị xóa. Bạn có muốn yêu cầu liên lạc không?",
                                onRequestClick = {
                                    viewModel.sendContactRequest(uiState.ukPhoneInfo?.userId ?: "")
                                },
                                onCancelClick = { /* Không làm gì vì tài khoản đã bị xóa */ },
                                modifier = Modifier
                            )
                        }

                        "CANCELED" -> {
                            RequestContactCard(
                                message = "Yêu cầu liên lạc đã bị hủy. Bạn có muốn yêu cầu lại không?",
                                onRequestClick = {
                                    viewModel.sendContactRequest(uiState.ukPhoneInfo?.userId ?: "")
                                },
                                onCancelClick = { /* Không làm gì vì đã bị hủy */ },
                                modifier = Modifier
                            )
                        }

                        null -> {
                            RequestContactCard(
                                message = "Các thông tin cá nhân đang bị ẩn. Bạn cần gửi yêu cầu liên lạc để xem thông tin.",
                                onRequestClick = {
                                    viewModel.sendContactRequest(uiState.ukPhoneInfo?.userId ?: "")
                                },
                                onCancelClick = { /* Không làm gì vì chưa có yêu cầu */ },
                                modifier = Modifier
                            )
                        }
                    }
                }

            }
        }
    }
}