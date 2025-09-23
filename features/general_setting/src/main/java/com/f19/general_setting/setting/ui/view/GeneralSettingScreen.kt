package com.f19.general_setting.setting.ui.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.f19.common.extensions.getFirstCharacterCapitalized
import com.f19.common.utils.requestDefaultDialer
import com.f19.general_setting.setting.ui.event.GeneralSettingEvent
import com.f19.general_setting.setting.ui.view.widget.FBottomSheetContent
import com.f19.general_setting.setting.ui.view.widget.SettingItem
import com.f19.general_setting.setting.ui.viewmodel.GeneralSettingViewModel
import com.f19.resource.R
import fzPoppins
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import com.f19.local.key.AppKey
import android.content.Context
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.f19.call.extensions.isDefaultDialer
import com.f19.common.utils.PhoneUtil
import kotlinx.coroutines.delay

private enum class SheetType { Logout, Delete }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneralSettingScreen(
    navController: NavController,
    viewModel: GeneralSettingViewModel,
) {
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // 1 sheet cho mọi trường hợp
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeSheet by remember { mutableStateOf<SheetType?>(null) }

    // Launcher cho request default dialer
    val defaultDialerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // Xử lý kết quả sau khi user thực hiện thay đổi default dialer
        // Có thể kiểm tra lại trạng thái default dialer ở đây nếu cần
    }

    // ====== HOST BOTTOM SHEET ======
    if (activeSheet != null) {
        ModalBottomSheet(
            onDismissRequest = { activeSheet = null },
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            dragHandle = { BottomSheetDefaults.DragHandle(color = Color.Transparent) }
        ) {
            when (activeSheet) {
                SheetType.Logout -> FBottomSheetContent(
                    title = stringResource(id = com.f19.l10n.R.string.gs_logout_title),
                    description1 = stringResource(id = com.f19.l10n.R.string.gs_logout_subtitile),
                    buttonText = stringResource(id = com.f19.l10n.R.string.gs_logout),
                    buttonIcon = R.drawable.ic_log_out,
                    buttonColor = Color(0xFFE53935),
                    onConfirm = {
                        scope.launch {
                            viewModel.onEvent(GeneralSettingEvent.LogoutClicked, navController)
                            sheetState.hide()
                            activeSheet = null
                        }
                    },
                    onClose = {
                        scope.launch {
                            sheetState.hide()
                            activeSheet = null
                        }
                    }
                )

                SheetType.Delete -> FBottomSheetContent(
                    title = "Xóa tài khoản này?",
                    description1 = "Các dữ liệu cài đặt, danh sách chặn, lịch sử tìm kiếm của bạn sẽ bị xoá. Tuy nhiên, báo cáo hay hồ sơ của bạn vẫn hiển thị trên ứng dụng.",
                    description2 = "Bạn có chắc muốn xoá tài khoản này?",
                    buttonText = "Xóa tài khoản",
                    buttonIcon = R.drawable.ic_delete_user,
                    buttonColor = Color(0xFFE53935),
                    onConfirm = {
                        scope.launch {
                            viewModel.onEvent(
                                GeneralSettingEvent.DeleteAccountWithUserIdFromRepo,
                                navController
                            )
                            sheetState.hide()
                            activeSheet = null
                        }
                    },
                    onClose = {
                        scope.launch {
                            sheetState.hide()
                            activeSheet = null
                        }
                    }
                )

                null -> Unit
            }
        }
    }

    // ====== NỘI DUNG CHÍNH ======
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .background(Color(0xFFFFFFFF))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFFFFF))
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = com.f19.l10n.R.string.gs_gsetting),
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF333333),
                        letterSpacing = 0.25.sp,
                    )
                )
            }
            HorizontalDivider(
                color = Color(0xfff5f5f5)
            )
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = paddingValues.calculateBottomPadding())
                    .weight(1f),
            ) {
                item {

                    if (!state.isDefaultDialer) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 20.dp)
                                .border(
                                    width = 2.dp,
                                    color = Color(0xFFF68511),
                                    shape = RoundedCornerShape(10.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(
                                    vertical = 20.dp,
                                    horizontal = 20.dp
                                )
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_default_dialer),
                                        contentDescription = "Search",
                                        tint = Color.Unspecified,
                                    )
                                    Spacer(modifier = Modifier.size(10.dp))
                                    Text(
                                        text = "Đặt VLO làm ứng dụng gọi mặc định",
                                        style = TextStyle(
                                            fontSize = 14.sp,
                                            lineHeight = 22.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(600),
                                            color = Color(0xFF000000),

                                            )
                                    )
                                }
                                Spacer(modifier = Modifier.size(10.dp))
                                Text(
                                    text = "Cho phép bạn thực hiện các cuộc gọi ngay trên ứng dụng VLO.",
                                    style = TextStyle(
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xE56B6B6B),

                                        )
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(108.dp)
                                            .height(32.dp)
                                            .clickable {
                                                // Gọi requestDefaultDialer khi bấm vào nút "Cấp quyền"
                                                requestDefaultDialer(
                                                    context = context,
                                                    launcher = defaultDialerLauncher
                                                ) { isGranted ->
                                                    if (isGranted) {
                                                        viewModel.checkIsDefaultDialer()
                                                    } else {
                                                    }
                                                }
                                            }
                                            .background(
                                                color = Color(0xFF24A85D),
                                                shape = RoundedCornerShape(size = 27.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Cấp quyền",
                                            style = TextStyle(
                                                fontSize = 14.sp,
                                                lineHeight = 22.sp,
                                                fontFamily = fzPoppins,
                                                fontWeight = FontWeight(500),
                                                color = Color(0xFFFFFFFF),
                                            )
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.size(16.dp))
                    }

                    Box(
                        modifier = Modifier
                            .clickable {
                                viewModel.onEvent(
                                    GeneralSettingEvent.MyProfileClicked,
                                    navController
                                )
                            }
                            .padding(horizontal = 20.dp)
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
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(17.dp, Alignment.Start),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (state.userProfileResponse?.avatarUrl?.isNotEmpty() == true) {
                                    AsyncImage(
                                        model = "${state.userProfileResponse?.avatarUrl}",
                                        contentDescription = "Avatar",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .border(
                                                width = 2.dp,
                                                color = Color(0xFF24A85D),
                                                shape = CircleShape
                                            )
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                color = Color(0xFF24A85D),
                                                shape = CircleShape
                                            )
                                            .clip(CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = (state.userProfileResponse?.name
                                                ?: "").getFirstCharacterCapitalized(),
                                            style = TextStyle(
                                                fontSize = with(LocalDensity.current) { (90.dp.toPx() / 2.5f).toSp() },
                                                fontFamily = fzPoppins,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                textAlign = TextAlign.Center
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            Column {

                                Text(
                                    text = state.userProfileResponse?.name ?: "",
                                    style = TextStyle(
                                        fontSize = 20.sp,
                                        lineHeight = 26.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(600),
                                        color = Color(0xFF131313),

                                        )
                                )

                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    val prefs = context.getSharedPreferences(
                                        AppKey.Key,
                                        Context.MODE_PRIVATE
                                    )
                                    val countryCode =
                                        prefs.getString(AppKey.COUNTRY_CODE, "VN") ?: "VN"
                                    Text(
                                        text = PhoneUtil.formatPhoneToLocal(
                                            state.userProfileResponse?.phoneNumber ?: "",
                                            countryCode,
                                        )
                                            ?: "Chưa xác định",
                                        style = TextStyle(
                                            fontSize = 14.sp,
                                            lineHeight = 20.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = Color(0xFF595959),
                                        )
                                    )
                                    Image(
                                        modifier = Modifier
                                            .padding(start = 8.dp)
                                            .width(12.dp)
                                            .height(14.dp),
                                        painter = painterResource(id = R.drawable.ic_shield_tick),
                                        contentDescription = "",
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Image(
                                painter = painterResource(id = R.drawable.ic_arrow_right),
                                contentDescription = "",
                                modifier = Modifier
                                    .height(16.dp)
                                    .width(8.dp),
                                colorFilter = ColorFilter.tint(Color(0xff131313))
                            )
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
                item {
                    SettingItem(
                        stringResource(id = com.f19.l10n.R.string.gs_call_blocking),
                        R.drawable.ic_block_call
                    ) { viewModel.onEvent(GeneralSettingEvent.CallClicked, navController) }
                }
//                item { SettingItem(stringResource(id = com.f19.l10n.R.string.gs_message),R.drawable.messages) { viewModel.onEvent(GeneralSettingEvent.MessageClicked, navController) } }
                item {
                    SettingItem(
                        stringResource(id = com.f19.l10n.R.string.gs_notification),
                        R.drawable.ic_bell
                    ) { viewModel.onEvent(GeneralSettingEvent.NotificationClicked, navController) }
                }
                item {
                    SettingItem(
                        stringResource(id = com.f19.l10n.R.string.gs_volume_ringtone),
                        R.drawable.ic_volume
                    ) { viewModel.onEvent(GeneralSettingEvent.VolumeClicked, navController) }
                }
                item {
                    SettingItem(
                        stringResource(id = com.f19.l10n.R.string.gs_who_is_looking),
                        R.drawable.ic_eye
                    ) {
                        viewModel.onEvent(
                            GeneralSettingEvent.SearchRegistrationClicked,
                            navController
                        )
                    }
                }
//                item {
//                    SettingItem(
//                        stringResource(id = com.f19.l10n.R.string.gs_blacklist_management),
//                        R.drawable.ic_card
//                    ) { viewModel.onEvent(GeneralSettingEvent.ManageSTKClicked, navController) }
//                }
//                item {
//                    SettingItem(
//                        stringResource(id = com.f19.l10n.R.string.gs_lang),
//                        R.drawable.ic_language
//                    ) {
//                        viewModel.onEvent(
//                            GeneralSettingEvent.ChangeLanguageClicked,
//                            navController
//                        )
//                    }
//                }
                item {
                    SettingItem(
                        stringResource(id = com.f19.l10n.R.string.gs_app_review),
                        R.drawable.ic_rate_app
                    ) {
                        viewModel.onEvent(GeneralSettingEvent.RateAppClicked, navController)
                    }
                }
                item {
                    SettingItem(
                        stringResource(id = com.f19.l10n.R.string.gs_user_manual),
                        R.drawable.ic_user_manual
                    ) { viewModel.onEvent(GeneralSettingEvent.UserGuide, navController) }
                }
                item {
                    SettingItem(
                        stringResource(id = com.f19.l10n.R.string.gs_contact_support),
                        R.drawable.ic_support
                    ) { viewModel.onEvent(GeneralSettingEvent.SupportClicked, navController) }
                }
                item {
                    SettingItem(
                        stringResource(id = com.f19.l10n.R.string.gs_share_with_friends),
                        R.drawable.ic_share_3
                    ) { viewModel.onEvent(GeneralSettingEvent.ShareClicked, navController) }
                }
                item {
                    SettingItem(
                        stringResource(id = com.f19.l10n.R.string.gs_privac_policy),
                        R.drawable.ic_sercurity
                    ) { viewModel.onEvent(GeneralSettingEvent.PrivacyPolicy, navController) }
                }
                item {
                    SettingItem(
                        stringResource(id = com.f19.l10n.R.string.gs_terms_of_use),
                        R.drawable.ic_book
                    ) { viewModel.onEvent(GeneralSettingEvent.TermsOfService, navController) }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }

                // Mở sheet ĐĂNG XUẤT
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeSheet = SheetType.Logout }
                            .height(56.dp)
                            .padding(horizontal = 20.dp)
                            .background(
                                color = Color(0xFFEFEFEF),
                                shape = RoundedCornerShape(size = 100.dp)
                            )
                            .padding(vertical = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(id = com.f19.l10n.R.string.gs_logout),
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    lineHeight = 24.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(600),
                                    color = Color(0xFF212121),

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
            }
        }
    }
}
