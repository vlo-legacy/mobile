package com.f19.general_setting.setting.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.f19.common.constants.NavRoute
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.constants.DeviceUtils
import com.f19.general_setting.setting.ui.event.GeneralSettingEvent
import com.f19.general_setting.setting.ui.view.widget.FBottomSheetContent
import com.f19.general_setting.setting.ui.view.widget.SettingItem
import com.f19.general_setting.setting.ui.view.widget.AdMobBannerWithFallback
import com.f19.general_setting.setting.ui.view.widget.SettingItemContactRequest
import com.f19.general_setting.setting.ui.viewmodel.GeneralSettingViewModel
import com.f19.resource.R
import fzPoppins
import kotlinx.coroutines.launch

@Composable
fun GeneralSettingScreen(
    navController: NavController,
    viewModel: GeneralSettingViewModel,
//    snackbarViewModel: AppSnackbarViewModel
) {
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()

    // State và sheetState cho bottom sheet đăng xuất
    val logoutSheetState = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        skipHalfExpanded = true
    )

    // State và sheetState cho bottom sheet xóa tài khoản
    val deleteAccountSheetState = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        skipHalfExpanded = true
    )

    LoadingOverlay(isLoading = state.isLoading, title = "Loading ...") {
        ModalBottomSheetLayout(
            sheetState = logoutSheetState,
            sheetBackgroundColor = Color.White,
            sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            sheetContent = {
                FBottomSheetContent(
                    title = "Đăng xuất khỏi tài khoản này?",
                    description1 = "Bạn có chắc muốn đăng xuất khỏi tài khoản này?",
                    buttonText = "Đăng xuất",
                    buttonIcon = R.drawable.ic_log_out,
                    buttonColor = Color(0xFFE53935),
                    onConfirm = {
                        scope.launch {
                            viewModel.onEvent(GeneralSettingEvent.LogoutClicked, navController)
                            logoutSheetState.hide()
                        }
                    },
                    onClose = { scope.launch { logoutSheetState.hide() } }
                )
            }
        ) {
            ModalBottomSheetLayout(
                sheetState = deleteAccountSheetState,
                sheetBackgroundColor = Color.White,
                sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                sheetContent = {
                    FBottomSheetContent(
                        title = "Xóa tài khoản này?",
                        description1 = "Các dữ liệu cài đặt, danh sách chặn, lịch sử tìm kiếm của bạn sẽ bị xoá. Tuy nhiên, báo cáo hay hồ sơ của bạn vẫn hiển thị trên ứng dụng.",
                        description2 = "Bạn có chắc muốn xoá tài khoản này?",
                        buttonText = "Xóa tài khoản",
                        buttonIcon = R.drawable.ic_delete_user,
                        buttonColor = Color(0xFFE53935),
                        onConfirm = {
                            scope.launch {
                                viewModel.onEvent(GeneralSettingEvent.DeleteAccountWithUserIdFromRepo,navController)
                            }
                        },
                        onClose = { scope.launch { deleteAccountSheetState.hide() } }
                    )
                }
            ) {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { paddingValues ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFFFFFFF))
                    ) {
                        Spacer(modifier = Modifier.height(DeviceUtils.statusBarHeight() + 11.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFFFFFF))
                                .padding(horizontal = 16.dp)
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = "Cài đặt chung",
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight(500),
                                    color = Color(0xFF333333),
                                    letterSpacing = 0.25.sp,
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(19.dp))
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = paddingValues.calculateBottomPadding())
                                .weight(1f),
                        ) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .clickable(onClick = {
                                            viewModel.onEvent(GeneralSettingEvent.MyProfileClicked, navController)
                                        })
                                        .padding(horizontal = 24.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .border(
                                                width = 1.dp,
                                                color = Color(0x1A000000),
                                                shape = RoundedCornerShape(size = 15.dp)
                                            )
                                            .fillMaxWidth()
                                            .height(88.dp)
                                            .padding(
                                                start = 16.dp,
                                                top = 16.dp,
                                                end = 16.dp,
                                                bottom = 16.dp
                                            ),
                                        horizontalArrangement = Arrangement.spacedBy(
                                            17.dp,
                                            Alignment.Start
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .border(
                                                    width = 1.dp,
                                                    color = Color(0xFF24A85D),
                                                    shape = CircleShape
                                                )
                                                .size(56.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AsyncImage(
                                                model = "https://api6-vlo.osdev.cloud${state.userProfileResponse?.data?.avatarUrl}" ?:"https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR7HqkBtEEV0ExLYXW8GwIk-mtp1AmPWvwO0w&s",
                                                contentDescription = "Avatar",
                                                contentScale = ContentScale.Fit,
                                                placeholder = painterResource(R.drawable.user_default),
                                                error = painterResource(R.drawable.user_default),
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = state.userProfileResponse?.data?.name ?: "Chưa xác định",
                                                style = TextStyle(
                                                    fontSize = 20.sp,
                                                    lineHeight = 26.sp,
                                                    fontFamily = fzPoppins,
                                                    fontWeight = FontWeight(600),
                                                    color = Color(0xFF131313)
                                                )
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row {
                                                Text(
                                                    text = state.userProfileResponse?.data?.phoneNumber ?: "Chưa xác định",
                                                    style = TextStyle(
                                                        fontSize = 14.sp,
                                                        lineHeight = 20.sp,
                                                        fontFamily = fzPoppins,
                                                        fontWeight = FontWeight(400),
                                                        color = Color(0xFF595959)
                                                    )
                                                )
                                                Image(
                                                    modifier = Modifier
                                                        .padding(start = 8.dp)
                                                        .size(16.dp),
                                                    painter = painterResource(id = R.drawable.ic_select),
                                                    contentDescription = "",
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_arrow_right),
                                            contentDescription = "",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            // AdMob Banner with fallback
//                            item {
//                                AdMobBannerWithFallback(
//                                    modifier = Modifier.padding(horizontal = 24.dp),
//                                    showAd = true
//                                )
//                            }
                            item {
                                SettingItemContactRequest("Yêu cầu liên lạc", R.drawable.ic_contact_request,state.contactRequestResponse) {
                                    viewModel.onEvent(GeneralSettingEvent.ContactRequest, navController)
                                }
                            }
                            item {
                                SettingItem("Cuộc gọi", R.drawable.ic_call) {
                                    viewModel.onEvent(GeneralSettingEvent.CallClicked, navController)
                                }
                            }
                            item {
                                SettingItem("Tin nhắn", R.drawable.messages) {
                                    viewModel.onEvent(GeneralSettingEvent.MessageClicked, navController)
                                }
                            }
                            item {
                                SettingItem("Chặn", R.drawable.ic_block) {
                                    viewModel.onEvent(GeneralSettingEvent.CallClicked, navController)
                                }
                            }
                            item {
                                SettingItem("Ngôn ngữ", R.drawable.ic_language) {
                                    viewModel.onEvent(GeneralSettingEvent.ChangeLanguageClicked, navController)
                                }
                            }
                            item {
                                SettingItem("Âm lượng", R.drawable.ic_volume,) {
                                    viewModel.onEvent(GeneralSettingEvent.VolumeClicked, navController)
                                }
                            }
                            item {
                                SettingItem("Nhạc chuông", R.drawable.ic_ring_tone) {
                                    viewModel.onEvent(GeneralSettingEvent.RingtoneClicked, navController)
                                }
                            }
                            item {
                                SettingItem("Thông báo", R.drawable.ic_bell) {
                                    viewModel.onEvent(GeneralSettingEvent.NotificationClicked, navController)
                                }
                            }
                            item {
                                SettingItem("Liên hệ hỗ trợ", R.drawable.ic_support) {
                                    viewModel.onEvent(GeneralSettingEvent.SupportClicked, navController)
                                }
                            }
                            item {
                                SettingItem("Chia sẻ với bạn bè", R.drawable.ic_share) {
                                    viewModel.onEvent(GeneralSettingEvent.ShareClicked, navController)
                                }
                            }
                            item {
                                SettingItem("Ai đang tìm kiếm tôi", R.drawable.ic_eye) {
                                    viewModel.onEvent(GeneralSettingEvent.SearchRegistrationClicked, navController)
                                }
                            }
                            item {
                                SettingItem("Quản lý danh sách đen STK", R.drawable.ic_card) {
                                    viewModel.onEvent(GeneralSettingEvent.ManageSTKClicked, navController)
                                }
                            }
                            item {
                                SettingItem("Chính sách bảo mật", R.drawable.ic_sercurity) {
                                    viewModel.onEvent(GeneralSettingEvent.PrivacyPolicy, navController)
                                }
                            }
                            item {
                                SettingItem("Điều khoản sử dụng", R.drawable.ic_book) {
                                    viewModel.onEvent(GeneralSettingEvent.TermsOfService, navController)
                                }
                            }
                            item {
                                SettingItem("Hướng dẫn sử dụng VLO", R.drawable.ic_user_manual) {
                                    viewModel.onEvent(GeneralSettingEvent.UserGuide, navController)
                                }
                            }


                            item {
                                SettingItem("Xóa tài khoản", R.drawable.ic_delete_user) {
                                    scope.launch { deleteAccountSheetState.show() }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(24.dp)) }
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { scope.launch { logoutSheetState.show() } }
                                        .height(56.dp)
                                        .padding(horizontal = 24.dp)
                                        .background(
                                            color = Color(0xFFEFEFEF),
                                            shape = RoundedCornerShape(size = 100.dp)
                                        )
                                        .padding(start = 0.dp, top = 16.dp, end = 0.dp, bottom = 16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Đăng xuất",
                                            style = TextStyle(
                                                fontSize = 16.sp,
                                                lineHeight = 24.sp,
                                                fontFamily = fzPoppins,
                                                fontWeight = FontWeight(600),
                                                color = Color(0xFF212121)
                                            )
                                        )
                                        Image(
                                            modifier = Modifier
                                                .padding(start = 8.dp)
                                                .size(16.dp),
                                            painter = painterResource(id = R.drawable.ic_log_out),
                                            contentDescription = "",
                                        )
                                    }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(40.dp)) }
                            item {
                                LaunchedEffect(state.error) {
                                    state.error?.let { errMsg ->
//                                        snackbarViewModel.showError(message = errMsg)
                                        viewModel.clearMessage()
                                    }
                                }
                                LaunchedEffect(state.successMessage) {
                                    state.successMessage?.let { msg ->
//                                        snackbarViewModel.showSuccess(message = msg)
                                        viewModel.clearMessage()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

