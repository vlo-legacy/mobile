package com.f19.general_setting.profile.ui.screen

import android.Manifest
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.f19.designsystem.constants.DeviceUtils
import com.f19.general_setting.profile.ui.event.MyProfileEvent
import com.f19.general_setting.profile.ui.viewmodel.MyProfileViewModel
import com.f19.resource.R
import fzPoppins
import java.text.SimpleDateFormat
import java.util.*


@Composable
fun MyProfileScreen(
    navController: NavController,
    viewModel: MyProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var showDatePickerDialog by remember { mutableStateOf(false) }

    // Launcher để chọn ảnh từ thiết bị
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        viewModel.onEvent(MyProfileEvent.UpdateAvatar(uri?.toString()))
        Log.d("MyProfileScreen", "Selected image URI: $uri")
    }

    // Launcher để yêu cầu quyền READ_EXTERNAL_STORAGE (cho Android API < 29)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            imagePickerLauncher.launch("image/*")
        } else {
            Log.d("MyProfileScreen", "Permission denied for READ_EXTERNAL_STORAGE")
            android.widget.Toast.makeText(
                context,
                "Cần quyền truy cập bộ nhớ để chọn ảnh",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Xử lý DatePickerDialog
    if (showDatePickerDialog) {
        val calendar = Calendar.getInstance()
        state.birthDate.takeIf { it.isNotEmpty() }?.let {
            try {
                calendar.time = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it) ?: Date()
            } catch (e: Exception) {
                Log.e("MyProfileScreen", "Error parsing birthDate: ${e.message}")
            }
        }

        android.app.DatePickerDialog(
            context,
            { _, year, month, day ->
                val selectedDate = Calendar.getInstance().apply {
                    set(year, month, day)
                }.time
                val formattedDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(selectedDate)
                viewModel.onEvent(MyProfileEvent.UpdateBirthDate(formattedDate))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.maxDate = Date().time // Giới hạn ngày tối đa là ngày hiện tại
            show()
            setOnDismissListener { showDatePickerDialog = false }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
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
                    text = "Hồ sơ của tôi",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF333333),
                        letterSpacing = 0.25.sp,
                    )
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Avatar
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                Image(
                    painter = state.avatarUrl?.let { rememberAsyncImagePainter(it) }
                        ?: painterResource(R.drawable.ic_security),
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Gray, CircleShape)
                        .clip(CircleShape)
                )

                // Nút thay đổi hình đại diện
                IconButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                            permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                        } else {
                            imagePickerLauncher.launch("image/*")
                        }
                    },
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 4.dp, y = 4.dp)
                        .background(Color.White, shape = CircleShape)
                        .border(1.dp, Color.White, shape = CircleShape)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_card),
                        contentDescription = "Thay đổi hình đại diện",
                        tint = Color(0xFF24A85D),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = buildAnnotatedString {
                    append("Tên của bạn")
                    withStyle(style = SpanStyle(color = Color.Red)) {
                        append(" *")
                    }
                },
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959)
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Tên
            LTextField(
                value = state.name,
                onValueChange = { viewModel.onEvent(MyProfileEvent.UpdateName(it)) },
                placeholder = "Nhập tên",
                keyboardOptions = KeyboardOptions.Default,
                enabled = true,
                suffixIcon = {
                    if (state.name.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.onEvent(MyProfileEvent.UpdateName(""))
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Xóa tên",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(Color(0xFFE0E0E0), shape = CircleShape)
                                    .padding(2.dp)
                            )
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = buildAnnotatedString {
                    append("Số điện thoại")
                    withStyle(style = SpanStyle(color = Color.Red)) {
                        append(" *")
                    }
                },
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959)
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Số điện thoại
            LTextField(
                value = state.phone,
                onValueChange = { viewModel.onEvent(MyProfileEvent.UpdatePhone(it)) },
                placeholder = "Nhập số điện thoại",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                enabled = true,
                suffixIcon = {
                    if (state.phone.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.onEvent(MyProfileEvent.UpdatePhone(""))
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Xóa số điện thoại",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(Color(0xFFE0E0E0), shape = CircleShape)
                                    .padding(2.dp)
                            )
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = buildAnnotatedString {
                    append("Ngày sinh")
                    withStyle(style = SpanStyle(color = Color.Red)) {
                        append(" *")
                    }
                },
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959)
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Ngày sinh
            LTextField(
                value = state.birthDate,
                onValueChange = { /* Không cho phép nhập trực tiếp */ },
                placeholder = "Nhập ngày sinh",
                keyboardOptions = KeyboardOptions.Default,
                enabled = false, // Vô hiệu hóa nhập liệu trực tiếp
                prefixIcon = {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = "Chọn ngày sinh",
                        tint = Color(0xFF595959),
                        modifier = Modifier.size(24.dp)
                    )
                },

                suffixIcon = {
                    if (state.birthDate.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.onEvent(MyProfileEvent.UpdateBirthDate(""))
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Xóa ngày sinh",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(Color(0xFFE0E0E0), shape = CircleShape)
                                    .padding(2.dp)
                            )
                        }
                    }
                },
                onClick = { showDatePickerDialog = true }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = buildAnnotatedString {
                    append("Quê quán")
                },
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959)
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Quê quán
            LTextField(
                value = state.hometown,
                onValueChange = { viewModel.onEvent(MyProfileEvent.UpdateHometown(it)) },
                placeholder = "Nhập quê quán",
                keyboardOptions = KeyboardOptions.Default,
                enabled = true,
                suffixIcon = {
                    if (state.hometown.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.onEvent(MyProfileEvent.UpdateHometown(""))
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Xóa quê quán",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(Color(0xFFE0E0E0), shape = CircleShape)
                                    .padding(2.dp)
                            )
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = buildAnnotatedString {
                    append("Giới thiệu")
                },
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959)
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Giới thiệu
            LTextField(
                value = state.description,
                onValueChange = { viewModel.onEvent(MyProfileEvent.UpdateDescription(it)) },
                placeholder = "Nhập giới thiệu",
                keyboardOptions = KeyboardOptions.Default,
                enabled = true,
                suffixIcon = {
                    if (state.description.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.onEvent(MyProfileEvent.UpdateDescription(""))
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Xóa giới thiệu",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(Color(0xFFE0E0E0), shape = CircleShape)
                                    .padding(2.dp)
                            )
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Người thân
            Text(
                text = "Người thân",
                fontWeight = FontWeight.Bold,
                style = TextStyle(fontFamily = fzPoppins, fontSize = 16.sp)
            )
            state.relatives.forEach { relative ->
                Text(
                    text = "- ${relative.relation}: ${relative.phone}",
                    fontSize = 14.sp,
                    style = TextStyle(fontFamily = fzPoppins)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Công việc
            Text(
                text = "Công việc",
                fontWeight = FontWeight.Bold,
                style = TextStyle(fontFamily = fzPoppins, fontSize = 16.sp)
            )
            LTextField(
                value = state.workInfo.company,
                onValueChange = {
                    viewModel.onEvent(
                        MyProfileEvent.UpdateWorkInfo(state.workInfo.copy(company = it))
                    )
                },
                placeholder = "Nhập tên công ty",
                keyboardOptions = KeyboardOptions.Default,
                enabled = true,
                suffixIcon = {
                    if (state.workInfo.company.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.onEvent(
                                MyProfileEvent.UpdateWorkInfo(state.workInfo.copy(company = ""))
                            )
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Xóa tên công ty",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(Color(0xFFE0E0E0), shape = CircleShape)
                                    .padding(2.dp)
                            )
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            LTextField(
                value = state.workInfo.position,
                onValueChange = {
                    viewModel.onEvent(
                        MyProfileEvent.UpdateWorkInfo(state.workInfo.copy(position = it))
                    )
                },
                placeholder = "Nhập chức vụ",
                keyboardOptions = KeyboardOptions.Default,
                enabled = true,
                suffixIcon = {
                    if (state.workInfo.position.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.onEvent(
                                MyProfileEvent.UpdateWorkInfo(state.workInfo.copy(position = ""))
                            )
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Xóa chức vụ",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(Color(0xFFE0E0E0), shape = CircleShape)
                                    .padding(2.dp)
                            )
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            LTextField(
                value = state.workInfo.address,
                onValueChange = {
                    viewModel.onEvent(
                        MyProfileEvent.UpdateWorkInfo(state.workInfo.copy(address = it))
                    )
                },
                placeholder = "Nhập địa chỉ",
                keyboardOptions = KeyboardOptions.Default,
                enabled = true,
                suffixIcon = {
                    if (state.workInfo.address.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.onEvent(
                                MyProfileEvent.UpdateWorkInfo(state.workInfo.copy(address = ""))
                            )
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Xóa địa chỉ",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(Color(0xFFE0E0E0), shape = CircleShape)
                                    .padding(2.dp)
                            )
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            LTextField(
                value = state.workInfo.url,
                onValueChange = {
                    viewModel.onEvent(
                        MyProfileEvent.UpdateWorkInfo(state.workInfo.copy(url = it))
                    )
                },
                placeholder = "Nhập website",
                keyboardOptions = KeyboardOptions.Default,
                enabled = true,
                suffixIcon = {
                    if (state.workInfo.url.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.onEvent(
                                MyProfileEvent.UpdateWorkInfo(state.workInfo.copy(url = ""))
                            )
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Xóa website",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(Color(0xFFE0E0E0), shape = CircleShape)
                                    .padding(2.dp)
                            )
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Mạng xã hội
            Text(
                text = "Mạng xã hội",
                fontWeight = FontWeight.Bold,
                style = TextStyle(fontFamily = fzPoppins, fontSize = 16.sp)
            )
            state.socialMedia.forEach { sm ->
                Text(
                    text = "- ${sm.platform}: ${sm.link}",
                    fontSize = 14.sp,
                    style = TextStyle(fontFamily = fzPoppins)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Chế độ ẩn danh
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Chế độ ẩn danh",
                    modifier = Modifier.weight(1f),
                    style = TextStyle(fontFamily = fzPoppins, fontSize = 16.sp)
                )
                Switch(
                    checked = state.isAnonymous,
                    onCheckedChange = {
                        viewModel.onEvent(MyProfileEvent.UpdateAnonymous(it))
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            state.successMessage?.let {
                LaunchedEffect(it) {
                    Log.d("MyProfileScreen", "Success: $it")
                    android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

@Composable
fun LTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardOptions: KeyboardOptions,
    height: Dp = 48.dp, // Chiều cao mặc định 48dp
    hintStyle: TextStyle = TextStyle(
        fontFamily = fzPoppins,
        fontSize = 16.sp,
        color = Color.Gray
    ), // Kiểu chữ placeholder mặc định
    textStyle: TextStyle = TextStyle(
        fontFamily = fzPoppins,
        fontSize = 16.sp,
        color = Color.Black
    ), // Kiểu chữ văn bản nhập mặc định
    enabled: Boolean = true, // Bật/tắt nhập liệu
    prefixIcon: (@Composable () -> Unit)? = null, // Biểu tượng bên trái
    suffixIcon: (@Composable () -> Unit)? = null, // Biểu tượng bên phải
    onClick: (() -> Unit)? = null,
    maxLines: Int = 1 // Số dòng tối đa mặc định là 1
) {
    var isFocused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height) // Sử dụng chiều cao truyền vào
            .background(Color(0xFFF2F3F5), RoundedCornerShape(24.dp))
            .border(
                width = 1.dp,
                color = if (isFocused) Color(0xFF24A85D) else Color.Transparent,
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(
                enabled = onClick != null && enabled,
                onClick = { onClick?.invoke() },
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        prefixIcon?.invoke()
        if (prefixIcon != null) Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged { focusState ->
                        isFocused = focusState.isFocused
                    },
                textStyle = textStyle, // Sử dụng kiểu chữ truyền vào
                keyboardOptions = keyboardOptions,
                readOnly = !enabled, // readOnly dựa trên enabled
                singleLine = maxLines == 1,
                maxLines = maxLines,
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = hintStyle // Sử dụng kiểu chữ placeholder truyền vào
                        )
                    }
                    innerTextField()
                }
            )
        }
        suffixIcon?.invoke()
    }
}