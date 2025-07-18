package com.f19.general_setting.profile.ui.view

import android.Manifest
import android.app.DatePickerDialog
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.components.textfield.LTextField
import com.f19.designsystem.constants.DeviceUtils
import com.f19.general_setting.block_manage.ui.view.widget.CustomIOSSwitch
import com.f19.general_setting.profile.ui.event.MyProfileEvent
import com.f19.general_setting.profile.ui.viewmodel.MyProfileViewModel
import com.f19.model.response.SocialMediaItem
import com.f19.model.response.SocialNetwork
import com.f19.resource.R
import fzPoppins
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyProfileScreen(
    navController: NavController,
    viewModel: MyProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var showDatePickerDialog by remember { mutableStateOf(false) }
    var showSocialMediaDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Launcher để chọn ảnh từ thiết bị
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val file = uriToFile(context, it)
            if (file != null) {
                viewModel.onEvent(MyProfileEvent.UpdateAvatar(file.absolutePath))
            } else {
                Log.e("MyProfileScreen", "Failed to convert URI to File")
                Toast.makeText(
                    context,
                    "Không thể tải file ảnh",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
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
            Toast.makeText(
                context,
                "Cần quyền truy cập bộ nhớ để chọn ảnh",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Xử lý DatePickerDialog
    if (showDatePickerDialog) {
        val calendar = Calendar.getInstance()
        state.userProfile?.birthDate?.takeIf { it.isNotEmpty() }?.let {
            try {
                calendar.time = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it) ?: Date()
            } catch (e: Exception) {
                Log.e("MyProfileScreen", "Error parsing birthDate: ${e.message}")
            }
        }

        DatePickerDialog(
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
            datePicker.maxDate = Date().time
            show()
            setOnDismissListener { showDatePickerDialog = false }
        }
    }

    // Dialog để thêm mạng xã hội
    if (showSocialMediaDialog) {
        SocialMediaDialog(
            socialMediaItems = state.socialMediaItems,
            onDismiss = { showSocialMediaDialog = false },
            onConfirm = { selectedItem, link ->
                viewModel.onEvent(
                    MyProfileEvent.AddSocialMedia(
                        SocialNetwork(
                            id = UUID.randomUUID().toString(),
                            link = link,
                            socialMediaLinkCode = selectedItem.code,
                            socialMediaLinkName = selectedItem.name
                        )
                    )
                )
                showSocialMediaDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Hồ sơ của tôi",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(500),
                            color = Color(0xFF333333),
                            letterSpacing = 0.25.sp
                        )
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF333333)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color(0xFF333333)
                )
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                    Spacer(modifier = Modifier.height(16.dp))

                    // Avatar
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .align(Alignment.CenterHorizontally)
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data("https://api6-vlo.osdev.cloud${state.userProfile?.avatarUrl ?: ""}")
                                .crossfade(true)
                                .build(),
                            imageLoader = ImageLoader.Builder(LocalContext.current)
                                .crossfade(true)
                                .build(), // Loại bỏ SvgDecoder nếu không cần SVG
                            contentDescription = "Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(80.dp) // Đặt kích thước cố định thay vì fillMaxSize
                                .background(Color.Gray, CircleShape)
                                .clip(CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .align(Alignment.BottomEnd)
                                .offset(x = 4.dp, y = 4.dp)
                                .background( Color(0xFFEAEAEA), shape = CircleShape)
                                .border(2.dp, Color.White, shape = CircleShape)
                                .clickable {
                                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                                        permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                                    } else {
                                        imagePickerLauncher.launch("image/*")
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.camera),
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
                        value = state.userProfile?.name ?: "",
                        onValueChange = { viewModel.onEvent(MyProfileEvent.UpdateName(it)) },
                        placeholder = "Nhập tên",
                        keyboardOptions = KeyboardOptions.Default,
                        enabled = true,
                        suffixIcon = {
                            if (state.userProfile?.name?.isNotEmpty() == true) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(Color(0xFFE0E0E0), shape = CircleShape)
                                        .clickable {
                                            viewModel.onEvent(MyProfileEvent.UpdateName(""))
                                            Log.d("MyProfileScreen", "Clear name")
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Xóa tên",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        onTap = {
                            Log.d("MyProfileScreen", "Name field tapped")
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
                        value = state.userProfile?.phoneNumber ?: "",
                        onValueChange = { viewModel.onEvent(MyProfileEvent.UpdatePhone(it)) },
                        placeholder = "Vd: +84012345678",
                        keyboardOptions = KeyboardOptions.Default.copy(
                            keyboardType = KeyboardType.Phone
                        ),
                        enabled = false,
                        onTap = {
                            Log.d("MyProfileScreen", "Phone field tapped")
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = buildAnnotatedString {
                            append("Ngày sinh")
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
                        value = state.userProfile?.birthDate ?: "",
                        onValueChange = { /* Không cho phép nhập trực tiếp */ },
                        placeholder = "Nhập ngày sinh",
                        keyboardOptions = KeyboardOptions.Default,
                        enabled = false,
                        suffixIcon = {
                            Box(
                                modifier = Modifier
                                    .clickable { showDatePickerDialog = true }
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.calendar),
                                    contentDescription = "Chọn ngày sinh",
                                    tint = Color(0xFF595959),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        onTap = {
                            Log.d("MyProfileScreen", "Birth date field tapped")
                            showDatePickerDialog = true
                        }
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
                        value = state.userProfile?.address ?: "",
                        onValueChange = { viewModel.onEvent(MyProfileEvent.UpdateHometown(it)) },
                        placeholder = "Nhập quê quán",
                        keyboardOptions = KeyboardOptions.Default,
                        enabled = true,
                        suffixIcon = {
                            if (state.userProfile?.address?.isNotEmpty() == true) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(Color(0xFFE0E0E0), shape = CircleShape)
                                        .clickable {
                                            viewModel.onEvent(MyProfileEvent.UpdateHometown(""))
                                            Log.d("MyProfileScreen", "Clear hometown")
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Xóa quê quán",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        onTap = {
                            Log.d("MyProfileScreen", "Hometown field tapped")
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
                        value = state.userProfile?.description ?: "",
                        onValueChange = { viewModel.onEvent(MyProfileEvent.UpdateDescription(it)) },
                        placeholder = "Nhập giới thiệu",
                        keyboardOptions = KeyboardOptions.Default,
                        enabled = true,
                        suffixIcon = {
                            if (state.userProfile?.description?.isNotEmpty() == true) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(Color(0xFFE0E0E0), shape = CircleShape)
                                        .clickable {
                                            viewModel.onEvent(MyProfileEvent.UpdateDescription(""))
                                            Log.d("MyProfileScreen", "Clear description")
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Xóa giới thiệu",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        onTap = {
                            Log.d("MyProfileScreen", "Description field tapped")
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Công việc
                    Text(
                        text = buildAnnotatedString {
                            append("Công việc")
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

                    // Tên công ty
                    LTextField(
                        value = state.userProfile?.companyName ?: "",
                        onValueChange = {
                            viewModel.onEvent(
                                MyProfileEvent.UpdateWork(
                                    companyName = it,
                                    position = state.userProfile?.position ?: "",
                                    companyAddress = state.userProfile?.companyAddress ?: "",
                                    companyWebsite = state.userProfile?.companyWebsite ?: ""
                                )
                            )
                        },
                        placeholder = "Nhập tên công ty",
                        keyboardOptions = KeyboardOptions.Default,
                        enabled = true,
                        suffixIcon = {
                            if (state.userProfile?.companyName?.isNotEmpty() == true) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(Color(0xFFE0E0E0), shape = CircleShape)
                                        .clickable {
                                            viewModel.onEvent(
                                                MyProfileEvent.UpdateWork(
                                                    companyName = "",
                                                    position = state.userProfile?.position ?: "",
                                                    companyAddress = state.userProfile?.companyAddress ?: "",
                                                    companyWebsite = state.userProfile?.companyWebsite ?: ""
                                                )
                                            )
                                            Log.d("MyProfileScreen", "Clear company")
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Xóa tên công ty",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        onTap = {
                            Log.d("MyProfileScreen", "Company field tapped")
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Chức vụ
                    LTextField(
                        value = state.userProfile?.position ?: "",
                        onValueChange = {
                            viewModel.onEvent(
                                MyProfileEvent.UpdateWork(
                                    companyName = state.userProfile?.companyName ?: "",
                                    position = it,
                                    companyAddress = state.userProfile?.companyAddress ?: "",
                                    companyWebsite = state.userProfile?.companyWebsite ?: ""
                                )
                            )
                        },
                        placeholder = "Nhập chức vụ",
                        keyboardOptions = KeyboardOptions.Default,
                        enabled = true,
                        suffixIcon = {
                            if (state.userProfile?.position?.isNotEmpty() == true) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(Color(0xFFE0E0E0), shape = CircleShape)
                                        .clickable {
                                            viewModel.onEvent(
                                                MyProfileEvent.UpdateWork(
                                                    companyName = state.userProfile?.companyName ?: "",
                                                    position = "",
                                                    companyAddress = state.userProfile?.companyAddress ?: "",
                                                    companyWebsite = state.userProfile?.companyWebsite ?: ""
                                                )
                                            )
                                            Log.d("MyProfileScreen", "Clear position")
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Xóa chức vụ",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        onTap = {
                            Log.d("MyProfileScreen", "Position field tapped")
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Địa chỉ công ty
                    LTextField(
                        value = state.userProfile?.companyAddress ?: "",
                        onValueChange = {
                            viewModel.onEvent(
                                MyProfileEvent.UpdateWork(
                                    companyName = state.userProfile?.companyName ?: "",
                                    position = state.userProfile?.position ?: "",
                                    companyAddress = it,
                                    companyWebsite = state.userProfile?.companyWebsite ?: ""
                                )
                            )
                        },
                        placeholder = "Nhập địa chỉ",
                        keyboardOptions = KeyboardOptions.Default,
                        enabled = true,
                        suffixIcon = {
                            if (state.userProfile?.companyAddress?.isNotEmpty() == true) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(Color(0xFFE0E0E0), shape = CircleShape)
                                        .clickable {
                                            viewModel.onEvent(
                                                MyProfileEvent.UpdateWork(
                                                    companyName = state.userProfile?.companyName ?: "",
                                                    position = state.userProfile?.position ?: "",
                                                    companyAddress = "",
                                                    companyWebsite = state.userProfile?.companyWebsite ?: ""
                                                )
                                            )
                                            Log.d("MyProfileScreen", "Clear address")
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Xóa địa chỉ",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        onTap = {
                            Log.d("MyProfileScreen", "Address field tapped")
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Website công ty
                    LTextField(
                        value = state.userProfile?.companyWebsite ?: "",
                        onValueChange = {
                            viewModel.onEvent(
                                MyProfileEvent.UpdateWork(
                                    companyName = state.userProfile?.companyName ?: "",
                                    position = state.userProfile?.position ?: "",
                                    companyAddress = state.userProfile?.companyAddress ?: "",
                                    companyWebsite = it
                                )
                            )
                        },
                        placeholder = "Nhập website",
                        keyboardOptions = KeyboardOptions.Default,
                        enabled = true,
                        suffixIcon = {
                            if (state.userProfile?.companyWebsite?.isNotEmpty() == true) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(Color(0xFFE0E0E0), shape = CircleShape)
                                        .clickable {
                                            viewModel.onEvent(
                                                MyProfileEvent.UpdateWork(
                                                    companyName = state.userProfile?.companyName ?: "",
                                                    position = state.userProfile?.position ?: "",
                                                    companyAddress = state.userProfile?.companyAddress ?: "",
                                                    companyWebsite = ""
                                                )
                                            )
                                            Log.d("MyProfileScreen", "Clear url")
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Xóa website",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        onTap = {
                            Log.d("MyProfileScreen", "URL field tapped")
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mạng xã hội
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mạng xã hội",
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(fontFamily = fzPoppins, fontSize = 16.sp)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = {
                                showSocialMediaDialog = true
                                Log.d("MyProfileScreen", "Add social media clicked")
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Thêm mạng xã hội",
                                tint = Color(0xFF24A85D),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    state.userProfile?.socialNetworks?.forEach { sm ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Hình ảnh mạng xã hội và biểu tượng xóa
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                            ) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(sm.link) // Giả sử có trường iconUrl trong SocialNetwork
                                        .crossfade(true)
                                        .build(),
                                    imageLoader = ImageLoader.Builder(context)
                                        .components { add(SvgDecoder.Factory()) }
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = sm.socialMediaLinkName,
                                    contentScale = ContentScale.Fit,
                                    placeholder = painterResource(R.drawable.ic_security),
                                    error = painterResource(R.drawable.ic_security),
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .border(width = 1.dp, color = Color(0xFF24A85D), shape = CircleShape)
                                        .background(Color(0xFFF2F3F5))
                                )
                                // Biểu tượng xóa
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .align(Alignment.TopEnd)
                                        .offset(x = 2.dp, y = (-2).dp)
                                        .background(Color(0xFFE0E0E0), shape = CircleShape)
                                        .clickable {
                                            viewModel.onEvent(MyProfileEvent.RemoveSocialMedia(sm))
                                            Log.d("MyProfileScreen", "Remove social media: ${sm.socialMediaLinkName}")
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Xóa mạng xã hội",
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            // Liên kết mạng xã hội
                            Text(
                                text = "${sm.socialMediaLinkName}: ${sm.link}",
                                fontSize = 14.sp,
                                style = TextStyle(fontFamily = fzPoppins),
                                color = Color(0xFF333333),
                                modifier = Modifier.weight(1f)
                            )
                        }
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
                        CustomIOSSwitch(
                            checked = state.userProfile?.private ?: false,
                            onCheckedChange = { enabled ->
                                viewModel.onEvent(MyProfileEvent.UpdateAnonymous(enabled))
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Bạn có thể tìm kiếm và xem hồ sơ người khác mà không để lộ danh tính",
                        modifier = Modifier.weight(1f),
                        style = TextStyle(fontFamily = fzPoppins, fontSize = 16.sp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    GradientButton(
                        text = "Lưu",
                        gradient = Brush.horizontalGradient(
                            listOf(Color(0xFF24A85D), Color(0xFF24A85D))
                        ),
                        onClick = { viewModel.onEvent(MyProfileEvent.SaveProfile) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 24.sp
                        )
                    )
                    state.successMessage?.let {
                        LaunchedEffect(it) {
                            Log.d("MyProfileScreen", "Success: $it")
                            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                        }
                    }
                    state.error?.let {
                        LaunchedEffect(it) {
                            Log.d("MyProfileScreen", "Error: $it")
                            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                        }
                    }
                Spacer(modifier = Modifier.height(DeviceUtils.navigationBarHeight() + 20.dp))
            }

            // Hiển thị loading nếu đang gửi file
            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF24A85D),
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SocialMediaDialog(
    socialMediaItems: List<SocialMediaItem>,
    onDismiss: () -> Unit,
    onConfirm: (SocialMediaItem, String) -> Unit
) {
    var selectedPlatform by remember { mutableStateOf(socialMediaItems.firstOrNull()) }
    var link by remember { mutableStateOf("") }
    val context = LocalContext.current
    val imageLoader = ImageLoader.Builder(context)
        .components { add(SvgDecoder.Factory()) }
        .crossfade(true)
        .build()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            tonalElevation = 8.dp,
            modifier = Modifier
                .padding()
                .height(300.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Thêm mạng xã hội",
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(600),
                        color = Color(0xFF333333)
                    )
                )
                Spacer(Modifier.height(16.dp))

                if (socialMediaItems.isEmpty()) {
                    Text(
                        text = "Không có mạng xã hội nào để hiển thị",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            color = Color.Red
                        )
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        socialMediaItems.forEach { item ->
                            IconButton(
                                onClick = {
                                    selectedPlatform = item
                                    Log.d("SocialMediaDialog", "Selected platform: ${item.name}, code: ${item.code}")
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        color = if (selectedPlatform?.id == item.id) Color(0xFFE0E0E0) else Color.Transparent,
                                        shape = CircleShape
                                    )
                            ) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(item.iconUrl)
                                        .crossfade(true)
                                        .build(),
                                    imageLoader = imageLoader,
                                    contentDescription = item.name,
                                    modifier = Modifier.size(32.dp),
                                    contentScale = ContentScale.Fit,
                                    placeholder = painterResource(R.drawable.ic_security),
                                    error = painterResource(R.drawable.ic_security)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                TextField(
                    value = link,
                    onValueChange = { link = it },
                    placeholder = { Text("Nhập link ${selectedPlatform?.name ?: "mạng xã hội"}") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF2F3F5),
                        unfocusedContainerColor = Color(0xFFF2F3F5)
                    )
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (link.isNotBlank() && selectedPlatform != null) {
                            onConfirm(selectedPlatform!!, link)
                            Log.d("SocialMediaDialog", "Confirmed: ${selectedPlatform!!.name}, code: ${selectedPlatform!!.code}, link: $link")
                        }
                    },
                    shape = RoundedCornerShape(100),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF24A85D),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .width(145.dp)
                        .height(56.dp)
                ) {
                    Text(text = "Xác nhận", style = MaterialTheme.typography.titleMedium)
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Hủy",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(600),
                        color = Color.Black
                    ),
                    modifier = Modifier
                        .clickable {
                            onDismiss()
                            Log.d("SocialMediaDialog", "Dialog dismissed")
                        }
                        .padding(8.dp)
                )
            }
        }
    }
}

fun uriToFile(context: Context, uri: Uri): File? {
    return try {
        val fileName = context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            cursor.moveToFirst()
            cursor.getString(nameIndex)
        } ?: "temp_image.jpg"

        val inputStream = context.contentResolver.openInputStream(uri)
        val file = File(context.cacheDir, fileName)
        inputStream?.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        file
    } catch (e: Exception) {
        Log.e("MyProfileScreen", "Error converting URI to File: ${e.message}")
        null
    }
}