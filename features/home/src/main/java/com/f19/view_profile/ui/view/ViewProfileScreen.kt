package com.f19.view_profile.ui.view

import android.util.Log
import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material.TextField
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.f19.common.constants.Destination
import com.f19.common.constants.NavRoute
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.call_ui_handle.view.CallUiHandle
import com.f19.designsystem.components.textfield.SearchMenuItem
import com.f19.resource.R
import com.f19.view_profile.ui.state.typeCode
import com.f19.view_profile.ui.view.components.CallHistorySection
import com.f19.view_profile.ui.view.components.DetailItem
import com.f19.view_profile.ui.view.components.ProfileActionButton
import com.f19.view_profile.ui.view.components.RemoveSpamDialog
import com.f19.view_profile.ui.viewmodel.ViewProfileScreenViewModel
import com.f19.call.extensions.orDots
import com.f19.message.presentation.chat.MessageDetailScreen
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewProfileScreen(
    navController: NavController,
    viewModel: ViewProfileScreenViewModel,
    phoneNumber: String = "",
    contactId: String = "",
    fromDialog: Boolean = false,
    isInActivity: Boolean = false,
) {

    LaunchedEffect(phoneNumber) {
        if (phoneNumber.isNotEmpty()) {
            viewModel.setPhoneNumber(phoneNumber)
        }
    }

    // Refresh trạng thái gỡ spam mỗi khi màn hình được hiển thị lại
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                if (phoneNumber.isNotEmpty()) {
                    viewModel.refreshUserHaveReportedStatus(phoneNumber)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val state by viewModel.state.collectAsState()

    val context = LocalContext.current

    // Xử lý back navigation cho nút back của hệ thống
    BackHandler {
        if (isInActivity) {
            // Nếu đang chạy trong ViewProfileActivity, finish activity một cách an toàn
            val activity = context as? android.app.Activity
            try {
                if (activity != null && !activity.isFinishing && !activity.isDestroyed) {
                    activity.finish()
                }
            } catch (e: Exception) {
                Log.e("ViewProfileScreen", "Error finishing activity in BackHandler: ${e.message}")
            }
        } else {
            // Nếu đang chạy trong navigation graph, sử dụng navigation
            if (fromDialog) {
                navController.navigate(NavRoute.HomeRoute.route) {
                    popUpTo(0) { inclusive = true }
                }
            } else {
                navController.navigateUp()
            }
        }
    }

    // Sử dụng derivedStateOf để chỉ trigger khi message thực sự thay đổi
    val successMessage by remember {
        derivedStateOf {
            state.success?.takeIf { it.isNotEmpty() }
        }
    }

    val errorMessage by remember {
        derivedStateOf {
            state.error?.takeIf { it.isNotEmpty() }
        }
    }

    LaunchedEffect(key1 = successMessage) {
        successMessage?.let { success ->
//            snackbarViewModel.showSuccess(
//                message = success,
//            )
            Toast.makeText(context, success, Toast.LENGTH_SHORT).show()

            viewModel.clearMessage()
        }
    }

    LaunchedEffect(key1 = errorMessage) {
        errorMessage?.let { errMsg ->
//            snackbarViewModel.showError(
//                message = errMsg,
//            )
            Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    // Không cần SideEffect nữa vì đã điều hướng trực tiếp trong callback

    val type = state.dataViewProfile?.typeCode()

    // State để quản lý việc hiển thị RemoveSpamDialog
    var showRemoveSpamDialog by remember { mutableStateOf(false) }

    // State để quản lý việc hiển thị SetPrivateNameSheet
    var showSetPrivateNameSheet by remember { mutableStateOf(false) }
    var privateName by remember { mutableStateOf("Trần Quang Nam") }
    val sheetState = rememberModalBottomSheetState()
    var menuExpanded by remember { mutableStateOf(false) }

    // State để quản lý dialog xác nhận xóa liên hệ
    var showDeleteContactConfirmDialog by remember { mutableStateOf(false) }

    @DrawableRes val bgRes = when (type) {
        0, 1 -> R.drawable.bg_strange_profile
        2, 3, 4, 5 -> R.drawable.bg_profile_spam
        else -> R.drawable.bg_strange_profile
    }

    @DrawableRes val avatarRes = when (type) {
        0, 1 -> R.drawable.ic_call_test
        2, 3, 4, 5 -> R.drawable.view_profile_spam
        else -> R.drawable.ic_call_test
    }
    LoadingOverlay(isLoading = state.isLoading, title = stringResource(com.f19.l10n.R.string.viewProfileScreen_loading)) {
        // Dialog xác nhận xóa liên hệ
        if (showDeleteContactConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteContactConfirmDialog = false },
                shape = RoundedCornerShape(16.dp),
                containerColor = Color.White,
                tonalElevation = 8.dp,
                title = {
                    Text(
                        text = stringResource(com.f19.l10n.R.string.viewProfileScreen_deleteContact_title),
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(500),
                            color = Color(0xFF333333)
                        )
                    )
                },
                text = {
                    Text(
                        text = stringResource(com.f19.l10n.R.string.viewProfileScreen_deleteContact_message),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xB2000000)
                        )
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteContactFromPhoneBook()
                            showDeleteContactConfirmDialog = false
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = Color(0xFFE23744),
                            containerColor = Color(0x33E23744)
                        ),
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Text(stringResource(com.f19.l10n.R.string.viewProfileScreen_deleteContact_confirm))
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showDeleteContactConfirmDialog = false },
                        shape = RoundedCornerShape(100.dp),
                        border = BorderStroke(1.dp, Color(0xB2333333)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xB2333333),
                            containerColor = Color(0xFFFFFFFF)
                        )
                    ) {
                        Text(stringResource(com.f19.l10n.R.string.viewProfileScreen_deleteContact_cancel))
                    }
                }
            )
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
//                    IconButton(onClick = { navController.navigateUp() }) {
//                        Icon(
//                            painter = painterResource(id = R.drawable.ic_back),
//                            contentDescription = "Back",
//                            tint = Color.White
//                        )
//                    }
                        IconButton(onClick = {
                            if (isInActivity) {
                                // Nếu đang chạy trong ViewProfileActivity, finish activity một cách an toàn
                                val activity = context as? android.app.Activity
                                try {
                                    if (activity != null && !activity.isFinishing && !activity.isDestroyed) {
                                        activity.finish()
                                    }
                                } catch (e: Exception) {
                                    Log.e(
                                        "ViewProfileScreen",
                                        "Error finishing activity: ${e.message}"
                                    )
                                }
                            } else {
                                // Nếu đang chạy trong navigation graph, sử dụng navigation
                                if (fromDialog) {
                                    navController.navigate(NavRoute.HomeRoute.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                } else {
                                    navController.navigateUp()
                                }
                            }
                        }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_back),
                                contentDescription = stringResource(com.f19.l10n.R.string.viewProfileScreen_back),
                                tint = Color.White
                            )
                        }
                        Text(
                            text = stringResource(com.f19.l10n.R.string.viewProfileScreen_vloVerified),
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
                        Box {
                            var anchorHeightPx by remember { mutableStateOf(0) }
                            val density = LocalDensity.current

                            IconButton(
                                modifier = Modifier
                                    .onGloballyPositioned { anchorHeightPx = it.size.height },
                                onClick = { menuExpanded = true }
                            ) {
                                Icon(
                                    Icons.Default.MoreVert,
                                    contentDescription = stringResource(com.f19.l10n.R.string.viewProfileScreen_more),
                                    tint = Color.White
                                )
                            }

                            DropdownMenu(
                                containerColor = Color.White,
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                // đè lên IconButton: đẩy menu lên bằng chính chiều cao của nút
                                offset = DpOffset(
                                    x = 0.dp,
                                    y = with(density) { -anchorHeightPx.toDp() }
                                ),
                                properties = PopupProperties(clippingEnabled = false)
                            ) {
                                SearchMenuItem(
                                    R.drawable.ic_share_3,
                                    stringResource(com.f19.l10n.R.string.viewProfileScreen_share),
                                    iconColor = Color.Black
                                ) {
                                    viewModel.sharePhoneNumber()
                                    menuExpanded = false
                                }
                                if (state.isInContacts) SearchMenuItem(
                                    R.drawable.ic_edit_2,
                                    stringResource(com.f19.l10n.R.string.viewProfileScreen_edit),
                                    iconColor = Color.Black
                                ) {
                                    menuExpanded = false
                                    navController.navigate(
                                        Destination.EditContact.withArgs(
                                            state.dataInContact?.phoneNumber ?: "",
                                            state.dataInContact?.name ?: "",
                                            ""
                                        )
                                    )
                                }
                                SearchMenuItem(
                                    R.drawable.ic_copy_message,
                                    stringResource(com.f19.l10n.R.string.viewProfileScreen_copyName),
                                    iconColor = Color.Black
                                ) {
                                    viewModel.copyContactName()
                                    menuExpanded = false
                                }
                                SearchMenuItem(
                                    R.drawable.ic_web_search,
                                    stringResource(com.f19.l10n.R.string.viewProfileScreen_searchOnWeb),
                                    iconColor = Color.Black
                                ) {
                                    viewModel.searchPhoneOnWeb()
                                    menuExpanded = false
                                }
                                SearchMenuItem(
                                    R.drawable.ic_copy_message,
                                    stringResource(com.f19.l10n.R.string.viewProfileScreen_copyPhoneNumber),
                                    iconColor = Color.Black
                                ) {
                                    viewModel.copyPhoneNumber()
                                    menuExpanded = false
                                }
                                SearchMenuItem(
                                    R.drawable.ic_copy_message,
                                    stringResource(com.f19.l10n.R.string.viewProfileScreen_copyContact),
                                    iconColor = Color.Black
                                ) {
                                    viewModel.copyContactInfo()
                                    menuExpanded = false
                                }
                                // Chỉ hiển thị nút "Xóa bỏ liên hệ" khi số có trong danh bạ
                                if (state.isInContacts) {
                                    SearchMenuItem(
                                        R.drawable.ic_delete_user,
                                        stringResource(com.f19.l10n.R.string.viewProfileScreen_removeContact),
                                        iconColor = Color.Black
                                    ) {
                                        showDeleteContactConfirmDialog = true
                                        menuExpanded = false
                                    }
                                }
                            }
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
                                        val inlineContentEditIconId = remember {"editIcon"}

                                        Text(
                                            text = buildAnnotatedString {
                                                val displayText = if (state.isInContacts) {
                                                    state.dataInContact?.name ?: phoneNumber
                                                } else {
                                                    (if (state.dataViewProfile?.givenName?.isNotEmpty()
                                                            ==true
                                                    ) {
                                                        state.dataViewProfile?.givenName
                                                    }else if(state.dataViewProfile?.name?.isNotEmpty()
                                                        ==true){
                                                        state.dataViewProfile?.name
                                                    } else {
                                                        phoneNumber
                                                    }).toString()
                                                }
                                                append(displayText)
                                                append(" ")
                                                appendInlineContent(inlineContentEditIconId, "[edit]")
                                            },
                                            inlineContent = mapOf(
                                                inlineContentEditIconId to InlineTextContent(
                                                    placeholder = Placeholder(
                                                        width = 24.sp,
                                                        height = 24.sp,
                                                        placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                                                    ),
                                                    children = {
                                                        IconButton(
                                                            onClick = { showSetPrivateNameSheet = true },
                                                            modifier = Modifier.size(24.dp)
                                                        ) {
                                                            Icon(
                                                                painter = painterResource(id = R.drawable.ic_edit),
                                                                contentDescription = stringResource(com.f19.l10n.R.string.viewProfileScreen_editIcon),
                                                                tint = Color(0xff4253F0),
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                )
                                            ),
                                            style = TextStyle(
                                                fontSize = 24.sp,
                                                lineHeight = 36.sp,
                                                fontFamily = fzPoppins,
                                                fontWeight = FontWeight(600),
                                                color = Color(0xFF000000),
                                                textAlign = TextAlign.Center,
                                            )
                                        )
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
                                            text = if (state.isInContacts) stringResource(com.f19.l10n.R.string.viewProfileScreen_inContacts) else stringResource(com.f19.l10n.R.string.viewProfileScreen_notInContacts),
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
                                            stringResource(com.f19.l10n.R.string.viewProfileScreen_call),
                                            {
                                                viewModel.callHandle(phoneNumber)
                                            },
                                            type != null && type > 1
                                        )
                                        ProfileActionButton(
                                            R.drawable.ic_messages,
                                            stringResource(com.f19.l10n.R.string.viewProfileScreen_message),
                                            {
                                                val currentPhoneNumber =
                                                    state.dataViewProfile?.phoneNumber
                                                        ?: phoneNumber
                                                val contactName =
                                                    state.dataViewProfile?.name
                                                // Sử dụng callback pattern để điều hướng
                                                viewModel.navigateToConversationWithCallback(
                                                    phoneNumber = phoneNumber,
                                                    onSuccess = { threadId ->
                                                        navController.navigate(
                                                            Destination.MessageDetail(
                                                                threadId = threadId,
                                                                contactAddress = phoneNumber,
                                                                contactName = contactName
                                                            )
                                                        ) {
                                                            popUpTo<Destination.MessageDetail> {
                                                                inclusive = true
                                                            }
                                                            launchSingleTop = true
                                                        }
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
                                        // Chỉ hiển thị button nếu user chưa gỡ spam
                                        if (!state.hasRemovedSpam) {
                                            ProfileActionButton(
                                                R.drawable.ic_flag,
                                                when (state.userHaveReported) {
                                                    false -> stringResource(com.f19.l10n.R.string.viewProfileScreen_report)
                                                    true -> stringResource(com.f19.l10n.R.string.viewProfileScreen_removeSpam)
                                                    else -> stringResource(com.f19.l10n.R.string.viewProfileScreen_report)
                                                },
                                                {
                                                    when (state.userHaveReported) {
                                                        false -> {
                                                            navController.navigate(
                                                                Destination.ReportPhone.withArgs(
                                                                    phoneNumber
                                                                )
                                                            )
                                                        }

                                                        true -> {
                                                            showRemoveSpamDialog = true
                                                        }

                                                        else -> {

                                                        }
                                                    }
                                                },
                                                type != null && type > 1
                                            )
                                        }
                                        if (state.isInContacts) ProfileActionButton(
                                            if (state.isFavourite) R.drawable.ic_profile_block_tym else R.drawable.ic_profile_tym,
                                            if (state.isFavourite) stringResource(com.f19.l10n.R.string.viewProfileScreen_unlike) else stringResource(com.f19.l10n.R.string.viewProfileScreen_like),
                                            {
                                                if (state.isFavourite) {
                                                    viewModel.removeFavoriteVloContact(phoneNumber)
                                                } else {
                                                    viewModel.createFavoriteVloContact(
                                                        state.dataInContact?.id,
                                                    )

                                                }
                                            },
                                            type != null && type > 1
                                        )
                                        ProfileActionButton(
                                            R.drawable.ic_profile_block,
                                            if (state.isBlock) stringResource(com.f19.l10n.R.string.viewProfileScreen_unblock) else stringResource(com.f19.l10n.R.string.viewProfileScreen_block),
                                            {
                                                if (state.isBlock) {
                                                    viewModel.removeBlockedContact(phoneNumber)
                                                } else {
                                                    viewModel.createBlockedVloContact(
                                                        phone = phoneNumber,
                                                        name = state.dataInContact?.name
                                                            ?: state.dataViewProfile?.name ?: "UK"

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
                                            label = stringResource(com.f19.l10n.R.string.viewProfileScreen_phoneNumber),
                                            value = phoneNumber,
                                        )
                                        DetailItem(
                                            icon = R.drawable.calendar,
                                            label = stringResource(com.f19.l10n.R.string.viewProfileScreen_birthDate),
                                            value = state.dataViewProfile?.birthDate.orDots()
                                        )
                                        DetailItem(
                                            icon = R.drawable.ic_briefcase,
                                            label = stringResource(com.f19.l10n.R.string.viewProfileScreen_occupation),
                                            value = state.dataViewProfile?.position.orDots()
                                        )
                                        DetailItem(
                                            icon = R.drawable.ic_building,
                                            label = stringResource(com.f19.l10n.R.string.viewProfileScreen_company),
                                            value = state.dataViewProfile?.companyName.orDots()
                                        )
                                        DetailItem(
                                            icon = R.drawable.ic_house,
                                            label = stringResource(com.f19.l10n.R.string.viewProfileScreen_address),
                                            value = state.dataViewProfile?.address.orDots()
                                        )
                                        DetailItem(
                                            icon = R.drawable.ic_user_edit,
                                            label = stringResource(com.f19.l10n.R.string.viewProfileScreen_description),
                                            value = state.dataViewProfile?.description.orDots()
                                        )
                                        HorizontalDivider(
                                            modifier = Modifier
                                                .padding(horizontal = 20.dp),
                                            color = Color(0x0D000000)
                                        )
                                        Spacer(Modifier.height(20.dp))
                                        Row(
                                            modifier = Modifier
                                                .padding(horizontal = 20.dp)
                                                .clickable {
                                                    navController.navigate(
                                                        Destination.ReportPhoneLog.withArgs(
                                                            phoneNumber,
                                                        )
                                                    )
                                                }
                                                .fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    stringResource(com.f19.l10n.R.string.viewProfileScreen_report), style = TextStyle(
                                                        fontSize = 16.sp,
                                                        fontFamily = fzPoppins,
                                                        fontWeight = FontWeight(500),
                                                        color = Color(0xFF333333),

                                                        )
                                                )
                                                Spacer(Modifier.height(8.dp))
                                                Text(
                                                    stringResource(com.f19.l10n.R.string.viewProfileScreen_reportCount, state.reportCount),
                                                    style = TextStyle(
                                                        fontSize = 14.sp,
                                                        lineHeight = 24.sp,
                                                        fontFamily = fzPoppins,
                                                        fontWeight = FontWeight(400),
                                                        color = Color(0xFF595959),

                                                        )
                                                )
                                            }
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_arrow_left),
                                                contentDescription = null,
                                                tint = Color.Black,
                                            )
                                        }
                                        Spacer(Modifier.height(20.dp))
                                        HorizontalDivider(
                                            modifier = Modifier
                                                .padding(horizontal = 20.dp),
                                            color = Color(0x0D000000)
                                        )
                                        Spacer(Modifier.height(20.dp))
                                        if(!state.isInContacts)Row(
                                            modifier = Modifier
                                                .padding(horizontal = 20.dp)
                                                .fillMaxWidth()
                                                .clickable {
                                                    navController.navigate(
                                                        Destination.AddContact.withArgs(
                                                            phoneNumber, "false"
                                                        )
                                                    )
                                                },
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                stringResource(com.f19.l10n.R.string.viewProfileScreen_saveToContacts), style = TextStyle(
                                                    fontSize = 16.sp,
                                                    fontFamily = fzPoppins,
                                                    fontWeight = FontWeight(500),
                                                    color = Color(0xFF333333),

                                                    )
                                            )
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_arrow_left),
                                                contentDescription = null,
                                                tint = Color.Black,
                                            )
                                        }
                                        Spacer(Modifier.height(20.dp))
                                        Row(
                                            modifier = Modifier
                                                .padding(horizontal = 20.dp)
                                                .fillMaxWidth()
                                                .clickable {
                                                    viewModel.searchPhoneOnWeb()
                                                },
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                stringResource(com.f19.l10n.R.string.viewProfileScreen_searchOnWeb), style = TextStyle(
                                                    fontSize = 16.sp,
                                                    fontFamily = fzPoppins,
                                                    fontWeight = FontWeight(500),
                                                    color = Color(0xFF333333),

                                                    )
                                            )
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_arrow_left),
                                                contentDescription = null,
                                                tint = Color.Black,
                                            )
                                        }
                                        Spacer(Modifier.height(20.dp))
                                        Row(
                                            modifier = Modifier
                                                .padding(horizontal = 20.dp)
                                                .fillMaxWidth()
                                                .clickable {
                                                    viewModel.sharePhoneNumber()
                                                },
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                stringResource(com.f19.l10n.R.string.viewProfileScreen_sharePhoneNumber), style = TextStyle(
                                                    fontSize = 16.sp,
                                                    fontFamily = fzPoppins,
                                                    fontWeight = FontWeight(500),
                                                    color = Color(0xFF333333),

                                                    )
                                            )
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_arrow_left),
                                                contentDescription = null,
                                                tint = Color.Black,
                                            )
                                        }
                                        Spacer(Modifier.height(20.dp))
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
                                                stringResource(com.f19.l10n.R.string.viewProfileScreen_callHistory),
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
                                                text = stringResource(com.f19.l10n.R.string.viewProfileScreen_viewAll),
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
                            if (state.isInContacts) {
                                AsyncImage(
                                    model = state.dataInContact?.photoUri,
                                    contentDescription = stringResource(com.f19.l10n.R.string.viewProfileScreen_avatar),
                                    contentScale = ContentScale.Fit,
                                    placeholder = painterResource(R.drawable.user_default),
                                    error = painterResource(R.drawable.user_default),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            } else {
                                if (state.dataViewProfile?.avatarUrl?.isNotEmpty()
                                        ?: "".isNotEmpty()
                                ) {
                                    AsyncImage(
                                        model = "${state.dataViewProfile?.avatarUrl}"
                                            ?: "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR7HqkBtEEV0ExLYXW8GwIk-mtp1AmPWvwO0w&s",
                                        contentDescription = stringResource(com.f19.l10n.R.string.viewProfileScreen_avatar),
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
                                        }
                                    )
                                }
                            }
                            if (state.isFavourite) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_tym_view_profile), // ảnh bạn up lên
                                    contentDescription = stringResource(com.f19.l10n.R.string.viewProfileScreen_avatar),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .align(Alignment.BottomEnd)
                                        .offset(y = -10.dp, x = -5.dp)
                                )
                            }
                        }
                    }
                }

                // Hiển thị CallUiHandle khi showCallUiHandle = true
                if (state.showCallUiHandle) {
                    CallUiHandle(
                        phoneNumber = phoneNumber,
                        onDismiss = { viewModel.onCallUiHandleDismiss() },
                    )
                }

                // Hiển thị RemoveSpamDialog khi showRemoveSpamDialog = true
                if (showRemoveSpamDialog) {
                    RemoveSpamDialog(
                        onDismiss = { showRemoveSpamDialog = false },
                        onSubmit = { reason, note ->
                            // Gọi API gỡ spam
                            viewModel.createNotSpamFeedback(phoneNumber, reason, note)
                            showRemoveSpamDialog = false
                        }
                    )
                }

                // Hiển thị SetPrivateNameSheet khi showSetPrivateNameSheet = true
                if (showSetPrivateNameSheet) {
                    SetPrivateNameSheet(
                        privateName = privateName,
                        onPrivateNameChange = { privateName = it },
                        onDismiss = { showSetPrivateNameSheet = false },
                        onSave = {
                            viewModel.setGivenName(phoneNumber, privateName)
                            showSetPrivateNameSheet = false
                        },
                        sheetState = sheetState
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetPrivateNameSheet(
    privateName: String,
    onPrivateNameChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    sheetState: androidx.compose.material3.SheetState
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .background(
                        color = Color(0xFFE0E0E0),
                        shape = RoundedCornerShape(2.dp)
                    )
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(com.f19.l10n.R.string.viewProfileScreen_privateNameSheet_title),
                    style = TextStyle(
                        fontSize = 24.sp,
                        lineHeight = 32.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(700),
                        color = Color(0xFF131313),

                        )
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_close),
                        contentDescription = stringResource(com.f19.l10n.R.string.viewProfileScreen_privateNameSheet_close),
                        tint = Color(0xFF666666)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Input field
            TextField(
                value = privateName,
                onValueChange = onPrivateNameChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color(0x0A000000),
                        shape = RoundedCornerShape(24.dp)
                    ),
                placeholder = {
                    Text(
                        text = stringResource(com.f19.l10n.R.string.viewProfileScreen_privateNameSheet_placeholder),
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF999999)
                        )
                    )
                },
                trailingIcon = {
                    Text(
                        text = "${privateName.length}/50",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color.Gray
                        )
                    )
                },
                colors = androidx.compose.material.TextFieldDefaults.textFieldColors(
                    backgroundColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    cursorColor = Color.Black,
                    placeholderColor = Color(0xFF9E9E9E)
                ),
                shape = RoundedCornerShape(8.dp),
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF131313)
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Spacer(modifier = Modifier.height(24.dp))

            // Save button
            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
                enabled = privateName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (privateName.isNotBlank()) Color(0xFF24A85D) else Color(
                        0xFFE0E0E0
                    ),
                    disabledContainerColor = Color(0xFFE0E0E0)
                ),
                shape = RoundedCornerShape(100.dp)
            ) {
                Text(
                    text = stringResource(com.f19.l10n.R.string.viewProfileScreen_privateNameSheet_save),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = if (privateName.isNotBlank()) Color.White else Color(0xFF999999)
                    ),
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}