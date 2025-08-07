package com.f19.view_profile.ui.view

import android.util.Log
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.f19.common.constants.Destination
import com.f19.common.constants.NavRoute
import com.f19.diler_screen.ui.view.compose.SimSelectionDialog
import com.f19.resource.R
import com.f19.view_profile.ui.state.typeCode
import com.f19.view_profile.ui.view.components.CallHistorySection
import com.f19.view_profile.ui.view.components.DetailItem
import com.f19.view_profile.ui.view.components.ProfileActionButton
import com.f19.view_profile.ui.view.components.RemoveSpamDialog
import com.f19.view_profile.ui.viewmodel.ViewProfileScreenViewModel
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewProfileScreen(
    navController: NavController,
    viewModel: ViewProfileScreenViewModel,
    phoneNumber: String = "",
    fromDialog: Boolean = false
) {
    // Set phone number if provided
    androidx.compose.runtime.LaunchedEffect(phoneNumber) {
        if (phoneNumber.isNotEmpty()) {
            viewModel.setPhoneNumber(phoneNumber)
        }
    }

    val state by viewModel.state.collectAsState()

    // Không cần SideEffect nữa vì đã điều hướng trực tiếp trong callback

    val type = state.dataViewProfile?.typeCode()

    // State để quản lý việc hiển thị RemoveSpamDialog
    var showRemoveSpamDialog by remember { mutableStateOf(false) }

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
//                    IconButton(onClick = { navController.popBackStack() }) {
//                        Icon(
//                            painter = painterResource(id = R.drawable.ic_back),
//                            contentDescription = "Back",
//                            tint = Color.White
//                        )
//                    }
                    IconButton(onClick = {
                        if (fromDialog) {
                            Log.d("HIASS AEM", fromDialog.toString())
                            navController.navigate(NavRoute.HomeRoute.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        } else {
                            Log.d("HIASS AEM popBackStack", fromDialog.toString())
                            // Nếu không, back bình thường
                            navController.popBackStack()
                        }
                    }) {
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
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    androidx.compose.material.Card(
                        backgroundColor = Color.White,
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        elevation = 4.dp,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 90.dp / 2)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        ) {
                            Spacer(modifier = Modifier.height((90 / 2 + 8).dp))
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = phoneNumber,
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
                                        text = phoneNumber,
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
                                        text = if (state.isInContacts) "Trong danh bạ" else "Không có trong danh bạ",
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
                                Spacer(Modifier.height(20.dp))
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
                                            viewModel.callHandle(phoneNumber)
                                        },
                                        type != null && type > 1
                                    )
                                    ProfileActionButton(
                                        R.drawable.ic_messages,
                                        "Tin Nhắn",
                                        {
                                            val currentPhoneNumber =
                                                state.dataViewProfile?.phoneNumber ?: phoneNumber
                                            // Sử dụng callback pattern để điều hướng
                                            viewModel.navigateToConversationWithCallback(
                                                phoneNumber = currentPhoneNumber,
                                                onSuccess = { threadId ->
                                                    navController.navigate("message/$threadId")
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
                                                            phoneNumber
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
                                    ProfileActionButton(
                                        if (state.isFavourite) R.drawable.ic_profile_block_tym else R.drawable.ic_profile_tym,
                                        if (state.isFavourite) "Bỏ thích" else "Thích",
                                        {
                                            if (state.isFavourite) {
                                                viewModel.removeFavoriteVloContact(phoneNumber)
                                            } else {
                                                viewModel.createFavoriteVloContact(
                                                    phoneNumber,
                                                    state.dataViewProfile?.description ?: "UK"
                                                )

                                            }
                                        },
                                        type != null && type > 1
                                    )
                                    ProfileActionButton(
                                        R.drawable.ic_profile_block,
                                        if (state.isBlock) "Bỏ chặn" else "Chặn",
                                        {
                                            if (state.isBlock) {
                                                viewModel.removeBlockedContact(phoneNumber)
                                            } else {
                                                viewModel.createBlockedVloContact(
                                                    phoneNumber,
                                                    state.dataViewProfile?.description ?: "UK"
                                                )

                                            }
                                        },
                                        type != null && type > 1
                                    )
                                }
                                Spacer(Modifier.height(20.dp))
                                if (state.dataViewProfile != null) Column(
                                    modifier = Modifier.padding(
                                        horizontal = 16.dp
                                    )
                                ) {
                                    DetailItem(
                                        icon = R.drawable.ic_phone_profile,
                                        label = "Số điện thoại",
                                        value = state.dataViewProfile?.phoneNumber ?: phoneNumber,
                                    )
                                    DetailItem(
                                        icon = R.drawable.calendar,
                                        label = "Ngày tháng Năm sinh",
                                        value = state.dataViewProfile?.birthDate ?: "..."
                                    )
                                    DetailItem(
                                        icon = R.drawable.ic_briefcase,
                                        label = "Nghề nghiệp",
                                        value = state.dataViewProfile?.position ?: "..."
                                    )
                                    DetailItem(
                                        icon = R.drawable.ic_building,
                                        label = "Cơ quan",
                                        value = state.dataViewProfile?.companyName ?: "..."
                                    )
//                                DetailItem(
//                                    icon = R.drawable.ic_loaction_profile,
//                                    label = "Nơi sinh",
//                                    value = state.dataViewProfile?.classification ?: "..."
//                                )
                                    DetailItem(
                                        icon = R.drawable.ic_house,
                                        label = "Nơi ở hiện nay",
                                        value = state.dataViewProfile?.address ?: "..."
                                    )
                                    DetailItem(
                                        icon = R.drawable.ic_user_edit,
                                        label = "Giới thiệu bản thân",
                                        value = state.dataViewProfile?.description ?: "..."
                                    )
                                }

//                                Spacer(Modifier.height(24.dp))
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 20.dp)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .border(
                                            width = 1.dp,
                                            color = Color(0x1A000000),
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .background(Color.White)
                                ) {
                                    Column(modifier = Modifier.padding(20.dp)) {
                                        Text(
                                            "Lịch sử cuộc gọi",
                                            style = TextStyle(
                                                fontSize = 14.sp,
                                                lineHeight = 36.sp,
                                                fontFamily = fzPoppins,
                                                fontWeight = FontWeight(400),
                                                color = Color(0x99333333),

                                                textAlign = TextAlign.Center,
                                            )
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        CallHistorySection(
                                            callLogs = state.callHistory,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            text = "Xem toàn bộ",
                                            modifier = Modifier
                                                .align(Alignment.CenterHorizontally)
                                                .clickable {
                                                    navController.navigate(
                                                        Destination.CallLogAll.withArgs(
                                                            phoneNumber,
                                                        )
                                                    )
                                                },
                                            style = TextStyle(
                                                fontSize = 14.sp,
                                                lineHeight = 20.sp,
                                                fontFamily = fzPoppins,
                                                fontWeight = FontWeight(500),
                                                color = Color(0xFF24A85D),

                                                textAlign = TextAlign.Center,
                                            )
                                        )
                                    }
                                }

                                Spacer(Modifier.height(24.dp))
                            }
                        }
                    }

                    // Circular icon overlapping the card
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    ) {
                        Icon(
                            painter = painterResource(avatarRes),
                            contentDescription = null,
                            tint = if (type != null && type > 1) {
                                Color(0xFFE23744)
                            } else {
                                Color.Gray
                            }
                        )
                    }
                }
            }

            if (state.showSelectSim == true) {
                SimSelectionDialog(
                    simAccounts = state.simAccounts,
                    phoneNumber = phoneNumber,
                    currentDefaultSim = 0,
                    onDismiss = { viewModel.onDialogDismiss() },
                    onConfirm = { sim, setDefault ->
                        viewModel.onSimChosen(sim, setDefault, phoneNumber)
                    }
                )
            }

            // Hiển thị RemoveSpamDialog khi showRemoveSpamDialog = true
            if (showRemoveSpamDialog) {
                RemoveSpamDialog(
                    onDismiss = { showRemoveSpamDialog = false },
                    onSubmit = { reason, note ->
                        // TODO: Xử lý submit gỡ spam
                        // viewModel.removeSpam(phoneNumber, reason, note)
                        showRemoveSpamDialog = false
                    }
                )
            }
        }
    }
}