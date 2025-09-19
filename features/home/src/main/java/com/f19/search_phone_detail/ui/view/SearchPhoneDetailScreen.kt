package com.f19.search_phone_detail.ui.view


import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.f19.call_ui_handle.view.widget.SimSelectionDialog
import com.f19.common.constants.Destination
import com.f19.designsystem.components.appbar.TopBarCustom
import com.f19.designsystem.components.card.InfoListCard
import com.f19.designsystem.components.card.InfoListItem
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.model.response.SearchPhoneNumberDomainEntity
import com.f19.resource.R
import com.f19.search_phone_detail.ui.components.RequestContactCard
import com.f19.search_phone_detail.ui.viewmodel.SearchPhoneDetailViewModel
import com.f19.view_profile.ui.state.typeCode
import com.f19.view_profile.ui.view.components.ProfileActionButton
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchPhoneDetailScreen(
    navController: NavController,
    viewModel: SearchPhoneDetailViewModel,
    phoneInfo: SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity?,
) {

    LaunchedEffect(phoneInfo) {
        viewModel.init(phoneInfo)
    }

    val uiState by viewModel.state.collectAsState()
    val scrollState = rememberScrollState()
    val type = uiState.dataViewProfile?.typeCode()

    // State để quản lý việc hiển thị RemoveSpamDialog
    var showRemoveSpamDialog by remember { mutableStateOf(false) }

    @DrawableRes val avatarRes = when (type) {
        0, 1 -> R.drawable.ic_call_test
        2, 3, 4 -> R.drawable.view_profile_spam
        else -> R.drawable.ic_call_test
    }

    val label = when (type) {
        0, 1 -> "Normal"
        2, 3, 4 -> "Spam"
        else -> "Normal"
    }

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
                    onIconClick = { navController.navigateUp() }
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
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.dataViewProfile?.avatarUrl?.isNotEmpty() == true) {
                            AsyncImage(
                                model = uiState.dataViewProfile?.avatarUrl,
                                contentDescription = "Avatar",
                                contentScale = ContentScale.Fit,
                                placeholder = painterResource(R.drawable.user_default),
                                error = painterResource(R.drawable.user_default),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        } else {
                            Icon(
                                painter = painterResource(avatarRes),
                                contentDescription = null,
                                tint = if (type != null && type > 1) {
                                    Color(0xFFE23744)
                                } else {
                                    Color.Gray
                                },
                                modifier = Modifier.size(90.dp)
                            )
                        }
                    }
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
                    Spacer(modifier = Modifier.size(16.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        ProfileActionButton(
                            R.drawable.ic_call_calling_profile,
                            "Gọi",
                            {
                                viewModel.callHandle(uiState.dataViewProfile?.phoneNumber.toString())
                            },
                            type != null && type > 1
                        )
                        ProfileActionButton(
                            R.drawable.ic_messages,
                            "Tin Nhắn",
                            {
                                val currentPhoneNumber =
                                    uiState.dataViewProfile?.phoneNumber ?: "..."
                                val contactName = uiState.dataViewProfile?.name
                                // Sử dụng callback pattern để điều hướng
                                viewModel.navigateToConversationWithCallback(
                                    phoneNumber = currentPhoneNumber,
                                    onSuccess = { threadId ->
                                        navController.navigate(Destination.MessageDetail(
                                            threadId = threadId,
                                            contactName = contactName,
                                            contactAddress = currentPhoneNumber
                                        ))
                                    },
                                    onError = { errorMessage ->
                                        // TODO: Hiển thị toast hoặc snackbar với error message
                                        android.util.Log.e(
                                            "ViewProfileScreen",
                                            "Navigation error: $errorMessage"
                                        )
                                    }
                                )
                            },
                            type != null && type > 1
                        )
                        ProfileActionButton(
                            R.drawable.ic_flag,
                            when (type) {
                                0, 1 -> "Báo Cáo"
                                2, 3, 4 -> "Gỡ spam"
                                else -> "Báo Cáo"
                            },
                            {
                                when (type) {
                                    0, 1 -> {
                                        navController.navigate(
                                            Destination.ReportPhone.withArgs(
                                                uiState.dataViewProfile?.phoneNumber.toString()
                                            )
                                        )
                                    }

                                    2, 3, 4 -> {
                                        showRemoveSpamDialog = true
                                    }
                                }
                            },
                            type != null && type > 1
                        )
//                        ProfileActionButton(
//                            if (uiState.isFavourite) R.drawable.ic_profile_block_tym else R.drawable.ic_profile_tym,
//                            if (uiState.isFavourite) "Bỏ thích" else "Thích",
//                            {
//                                if (uiState.isFavourite) {
//                                    viewModel.removeFavoriteVloContact(uiState.dataViewProfile?.phoneNumber)
//                                } else {
//                                    viewModel.createFavoriteVloContact(
//                                        uiState.dataViewProfile?.phoneNumber,
//                                        uiState.dataViewProfile?.description ?: "UK"
//                                    )
//
//                                }
//                            },
//                            type != null && type > 1
//                        )
                        ProfileActionButton(
                            R.drawable.ic_profile_block,
                            if (uiState.isBlock) "Bỏ chặn" else "Chặn",
                            {
                                if (uiState.isBlock) {
                                    viewModel.removeBlockedContact(uiState.dataViewProfile?.phoneNumber.toString())
                                } else {
                                    viewModel.createBlockedVloContact(
                                        phone = uiState.dataViewProfile?.phoneNumber,
                                        name = uiState.dataViewProfile?.description ?: "UK"
                                    )

                                }
                            },
                            type != null && type > 1
                        )
                    }

                    Spacer(modifier = Modifier.size(20.dp))
                    InfoListCard(
                        items = listOf(
                            InfoListItem("Số điện thoại", uiState.dataViewProfile?.phoneNumber ?: "..."),
                            InfoListItem("Tên riêng", uiState.dataViewProfile?.name ?: "..."),
                            InfoListItem("Tên đăng ký", uiState.dataViewProfile?.phoneNumber ?: "..."),
                            InfoListItem("Phân Loại", uiState.dataViewProfile?.classification ?: "..."),
                            InfoListItem("Loại điện thoại", phoneInfo.phone_type),
                            InfoListItem("Loại spam", label)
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
                                value = "${uiState.reportCount} lượt báo cáo",
                                trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                                onClick = {
                                    navController.navigate(
                                        Destination.ReportPhoneLog.withArgs(
                                            uiState.dataViewProfile?.phoneNumber.toString(),
                                        )
                                    )
                                }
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
                                onClick = {
                                    navController.navigate(Destination.AddContact.withArgs(phoneInfo.number,"false"))
                                }
                            ),
                            InfoListItem(
                                title = "Tìm kiếm trên web",
                                leadingIcon = painterResource(id = R.drawable.ic_web_search),
                                trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                                onClick = {
                                    viewModel.searchPhoneOnWeb()
                                }
                            ),
                            InfoListItem(
                                title = "Chia sẻ số điện thoại",
                                leadingIcon = painterResource(id = R.drawable.ic_share),
                                trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                                onClick = {
                                    viewModel.sharePhoneNumber()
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
            if (uiState.showSelectSim == true) {
                SimSelectionDialog(
                    simAccounts = uiState.simAccounts,
                    phoneNumber = uiState.dataViewProfile?.phoneNumber.toString(),
                    currentDefaultSim = 0,
                    onDismiss = { viewModel.onDialogDismiss() },
                    onConfirm = { sim, setDefault ->
                        viewModel.onSimChosen(sim, setDefault, uiState.dataViewProfile?.phoneNumber.toString())
                    }
                )
            }
        }
    }
}