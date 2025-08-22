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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.DismissDirection
import androidx.compose.material.DismissValue
import androidx.compose.material.rememberDismissState
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.runtime.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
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
import com.f19.designsystem.constants.AppConstants.BackEndUrl
import fzPoppins
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.UUID
import com.f19.general_setting.setting.ui.view.widget.FBottomSheetContent

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.material.ExperimentalMaterialApi::class, ExperimentalFoundationApi::class)
@Composable
fun MyProfileScreen(
    navController: NavController,
    viewModel: MyProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var showDatePickerDialog by remember { mutableStateOf(false) }
    var selectedSocialMediaList by remember { mutableStateOf<List<Pair<SocialMediaItem, String>>>(emptyList()) }
    var currentEditingIndex by remember { mutableStateOf<Int?>(null) }
    
    // Delete account bottom sheet state
    var showDeleteAccountSheet by remember { mutableStateOf(false) }
    
    // Initialize selectedSocialMediaList from API data when state changes
    LaunchedEffect(state.userProfile?.socialNetworks, state.socialMediaItems) {
        Log.d("MyProfileScreen", "LaunchedEffect triggered - socialNetworks: ${state.userProfile?.socialNetworks?.size}, socialMediaItems: ${state.socialMediaItems.size}")
        
        val existingSocialMedia = state.userProfile?.socialNetworks?.mapNotNull { socialNetwork ->
            Log.d("MyProfileScreen", "Processing socialNetwork: ${socialNetwork.socialMediaLinkCode} - ${socialNetwork.socialMediaLinkName}")
            
            // Find the corresponding SocialMediaItem from state.socialMediaItems
            val socialMediaItem = state.socialMediaItems.find { it.code == socialNetwork.socialMediaLinkCode }
            
            if (socialMediaItem != null) {
                Log.d("MyProfileScreen", "Found matching socialMediaItem: ${socialMediaItem.name}")
                // Handle null link by providing empty string
                Pair(socialMediaItem, socialNetwork.link ?: "")
            } else {
                Log.d("MyProfileScreen", "No matching socialMediaItem found for code: ${socialNetwork.socialMediaLinkCode}")
                null
            }
        } ?: emptyList()
        
        Log.d("MyProfileScreen", "existingSocialMedia size: ${existingSocialMedia.size}")
        
        if (existingSocialMedia.isNotEmpty() && selectedSocialMediaList.isEmpty()) {
            selectedSocialMediaList = existingSocialMedia
            Log.d("MyProfileScreen", "Updated selectedSocialMediaList with ${existingSocialMedia.size} items")
        }
    }
    val scope = rememberCoroutineScope()
    
    // ModalBottomSheet setup
    val configuration = LocalConfiguration.current
    val screenHeightDp = configuration.screenHeightDp
    val twoThirdsHeight = with(LocalDensity.current) {
        (screenHeightDp.dp * 5f / 6f)
    }
    var skipHalfExpanded by remember { mutableStateOf(true) }
    val sheetState = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        skipHalfExpanded = skipHalfExpanded
    )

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

    // ImageLoader for social media icons
    val imageLoader = ImageLoader.Builder(LocalContext.current)
        .components { add(SvgDecoder.Factory()) }
        .crossfade(true)
        .build()

    ModalBottomSheetLayout(
        sheetState = sheetState,
        sheetBackgroundColor = Color(0xffF2F3F5),
        sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        sheetContent = {
                    SocialMediaSheetContent(
            socialMediaItems = state.socialMediaItems,
            onDismiss = { scope.launch { sheetState.hide() } },
            onSocialMediaSelected = { selectedItem ->
                if (currentEditingIndex != null) {
                    // Replace existing social media at currentEditingIndex
                    selectedSocialMediaList = selectedSocialMediaList.toMutableList().apply {
                        set(currentEditingIndex!!, Pair(selectedItem, ""))
                    }
                    currentEditingIndex = null
                } else {
                    // Add new social media to the list
                    selectedSocialMediaList = selectedSocialMediaList + Pair(selectedItem, "")
                }
                scope.launch { sheetState.hide() }
            },
            sheetHeight = twoThirdsHeight,
            imageLoader = imageLoader,
            selectedSocialMediaList = selectedSocialMediaList,
            currentEditingIndex = currentEditingIndex
        )
        }
    ) {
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
                            onClick = { navController.navigateUp() }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF333333)
                            )
                        }
                    },
                    actions = {
                        var expanded by remember { mutableStateOf(false) }
                        
                        Box {
                            IconButton(
                                onClick = { expanded = true }
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_delete_user_2),
                                    contentDescription = "Xoá tài khoản",
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier
                                    .background(Color.White)
                                    .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Xóa tài khoản",
                                            style = TextStyle(
                                                fontSize = 14.sp,
                                                fontFamily = fzPoppins,
                                                fontWeight = FontWeight(400),
                                                color = Color(0xFFE82B2E)
                                            )
                                        )
                                    },
                                    onClick = {
                                        expanded = false
                                        showDeleteAccountSheet = true
                                    },
                                    modifier = Modifier.background(Color.White)
                                )
                            }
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    focusManager.clearFocus()
                }
        ) {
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
                        .border(
                            width = 1.dp,
                            color = Color(0xFF24A85D),
                            shape = CircleShape
                        )
                        .size(80.dp)
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center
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
                        placeholder = painterResource(R.drawable.user_default),
                        error = painterResource(R.drawable.user_default),
                        modifier = Modifier
                            .fillMaxSize()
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
                        currentEditingIndex = null // Reset editing index when adding new
                        scope.launch { sheetState.show() }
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

                // Show input fields for all selected social media
                if (selectedSocialMediaList.isNotEmpty()) {
                    
                    // Display all selected social media inputs
                    selectedSocialMediaList.forEachIndexed { index, (socialMedia, url) ->
                        val dismissState = rememberDismissState(
                            confirmStateChange = { value ->
                                if (value == DismissValue.DismissedToStart || value == DismissValue.DismissedToEnd) {
                                    selectedSocialMediaList = selectedSocialMediaList.toMutableList().apply {
                                        removeAt(index)
                                    }
                                }
                                true
                            }
                        )

                        SwipeToDismiss(
                            state = dismissState,
                            directions = setOf(DismissDirection.StartToEnd, DismissDirection.EndToStart),
                            background = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .background(Color(0xFFFFEAEA), RoundedCornerShape(12.dp))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Xóa",
                                            tint = Color(0xFFE82B2E)
                                        )
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Xóa",
                                            tint = Color(0xFFE82B2E)
                                        )
                                    }
                                }
                            },
                            dismissContent = {
                                // Combined social media selector and URL input
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .background(Color(0xFFF2F3F5), RoundedCornerShape(12.dp))
                                        .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp))
                                        .combinedClickable(
                                            onClick = {
                                                // Store current index for replacement
                                                currentEditingIndex = index
                                                scope.launch { sheetState.show() }
                                                Log.d("MyProfileScreen", "Social media selector clicked for index: $index")
                                            },
                                            onLongClick = {
                                                selectedSocialMediaList = selectedSocialMediaList.toMutableList().apply {
                                                    removeAt(index)
                                                }
                                            }
                                        )
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Left section - Social media selector
                                        Row(
                                            modifier = Modifier
                                                .padding(start = 12.dp, end = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            AsyncImage(
                                                model = ImageRequest.Builder(context)
                                                    .data("${BackEndUrl}${socialMedia.iconUrl}")
                                                    .crossfade(true)
                                                    .build(),
                                                imageLoader = imageLoader,
                                                contentDescription = "Icon mạng xã hội",
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(RoundedCornerShape(4.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.Default.ArrowDropDown,
                                                contentDescription = "Dropdown",
                                                tint = Color(0xFF595959),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        // Divider
                                        Box(
                                            modifier = Modifier
                                                .width(1.dp)
                                                .height(32.dp)
                                                .background(Color(0xFFE0E0E0))
                                        )

                                        // Right section - URL input
                                        OutlinedTextField(
                                            value = url,
                                            onValueChange = { newUrl ->
                                                selectedSocialMediaList = selectedSocialMediaList.toMutableList().apply {
                                                    set(index, Pair(socialMedia, newUrl))
                                                }
                                            },
                                            placeholder = { Text("URL") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(horizontal = 8.dp),
                                            textStyle = TextStyle(
                                                fontSize = 16.sp,
                                                fontFamily = fzPoppins,
                                                fontWeight = FontWeight(400),
                                                color = Color(0xFF333333)
                                            ),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedContainerColor = Color.Transparent,
                                                unfocusedContainerColor = Color.Transparent,
                                                focusedBorderColor = Color.Transparent,
                                                unfocusedBorderColor = Color.Transparent,
                                                cursorColor = Color(0xFF333333),
                                                focusedTextColor = Color(0xFF333333),
                                                unfocusedTextColor = Color(0xFF333333)
                                            )
                                        )
                                    }
                                }
                            }
                        )
                        
                        if (index < selectedSocialMediaList.size - 1) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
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
                    onClick = { 
                        // First, remove all existing social media
                        state.userProfile?.socialNetworks?.forEach { existingSocialMedia ->
                            viewModel.onEvent(MyProfileEvent.RemoveSocialMedia(existingSocialMedia))
                        }
                        
                        // Then add all selected social media from the UI
                        selectedSocialMediaList.forEach { (socialMedia, url) ->
                            if (url.isNotBlank()) {
                                viewModel.onEvent(
                                    MyProfileEvent.AddSocialMedia(
                                        SocialNetwork(
                                            id = UUID.randomUUID().toString(),
                                            link = url,
                                            socialMediaLinkCode = socialMedia.code,
                                            socialMediaLinkName = socialMedia.name
                                        )
                                    )
                                )
                            }
                        }
                        // Save the profile
                        viewModel.onEvent(MyProfileEvent.SaveProfile) 
                    },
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
                
                // Handle successful account deletion
                state.isLogoutConfirmed?.let { isConfirmed ->
                    LaunchedEffect(isConfirmed) {
                        if (isConfirmed) {
                            Log.d("MyProfileScreen", "Account deleted successfully, navigating to auth")
                            navController.navigate("auth_route") {
                                popUpTo("home_route") { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(DeviceUtils.navigationBarHeight() + 20.dp))
            }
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
        
        // Delete Account Bottom Sheet
        if (showDeleteAccountSheet) {
            ModalBottomSheet(
                onDismissRequest = { showDeleteAccountSheet = false },
                containerColor = Color.White,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                dragHandle = { BottomSheetDefaults.DragHandle() }
            ) {
                FBottomSheetContent(
                    title = "Xóa tài khoản này?",
                    description1 = "Các dữ liệu cài đặt, danh sách chặn, lịch sử tìm kiếm của bạn sẽ bị xoá. Tuy nhiên, báo cáo hay hồ sơ của bạn vẫn hiển thị trên ứng dụng.",
                    description2 = "Bạn có chắc muốn xoá tài khoản này?",
                    buttonText = "Xóa tài khoản",
                    buttonIcon = R.drawable.ic_delete_user,
                    buttonColor = Color(0xFFE53935),
                    onConfirm = {
                        // Call the actual delete account logic from ViewModel
                        viewModel.onEvent(MyProfileEvent.DeleteAccount)
                        showDeleteAccountSheet = false
                    },
                    onClose = {
                        showDeleteAccountSheet = false
                    }
                )
            }
        }
    }
}

@Composable
fun SocialMediaSheetContent(
    socialMediaItems: List<SocialMediaItem>,
    onDismiss: () -> Unit,
    onSocialMediaSelected: (SocialMediaItem) -> Unit,
    sheetHeight: Dp,
    imageLoader: ImageLoader,
    selectedSocialMediaList: List<Pair<SocialMediaItem, String>>,
    currentEditingIndex: Int?
) {
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Filter out already selected social media, but include the one being edited
    val availableItems = socialMediaItems.filter { socialMedia ->
        if (currentEditingIndex != null && currentEditingIndex < selectedSocialMediaList.size) {
            // When editing, show all items except the ones not being edited
            !selectedSocialMediaList.withIndex().any { (index, item) ->
                index != currentEditingIndex && item.first.code == socialMedia.code
            }
        } else {
            // When adding new, filter out all selected
            !selectedSocialMediaList.any { it.first.code == socialMedia.code }
        }
    }

    // Filter social media items based on search query
    val filteredItems = if (searchQuery.isEmpty()) {
        availableItems
    } else {
        availableItems.filter { 
            it.name.contains(searchQuery, ignoreCase = true) 
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(sheetHeight)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(24.dp))

        // Nút đóng
        Image(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = "Đóng",
            modifier = Modifier
                .size(12.dp)
                .align(Alignment.End)
                .clickable { onDismiss() }
        )

        Spacer(Modifier.height(24.dp))

        // Search field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            placeholder = { Text("Tìm kiếm mạng xã hội", color = Color(0xFF8E8E93)) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Xóa")
                    }
                }
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF595959))
            },
            singleLine = true,
            shape = RoundedCornerShape(100.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                cursorColor = Color.Black,
                focusedTextColor = Color.Black,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            )
        )

        Spacer(Modifier.height(24.dp))

        // Section header
        Text(
            "Danh sách mạng xã hội",
            style = TextStyle(
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF595959)
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        // Social media list
        if (filteredItems.isEmpty()) {
            Text(
                text = "Không tìm thấy mạng xã hội nào",
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = fzPoppins,
                    color = Color.Red
                ),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
            ) {
                Column {
                    filteredItems.forEach { item ->
                        SocialMediaOption(
                            imageUrl = "${BackEndUrl}${item.iconUrl}",
                            socialMediaName = item.name,
                            isSelected = false,
                            onClick = {
                                onSocialMediaSelected(item)
                                Log.d("SocialMediaSheetContent", "Selected platform: ${item.name}, code: ${item.code}")
                            },
                            imageLoader = imageLoader
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))



        Spacer(Modifier.height(48.dp))
    }
}

@Composable
fun SocialMediaOption(
    imageUrl: String,
    socialMediaName: String,
    onClick: () -> Unit,
    isSelected: Boolean,
    imageLoader: ImageLoader
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 16.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                imageLoader = imageLoader,
                contentDescription = "Icon của $socialMediaName",
                modifier = Modifier
                    .size(width = 28.dp, height = 28.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(12.dp))

            Text(
                text = socialMediaName,
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF131313),
                    textAlign = TextAlign.Start,
                ),
                modifier = Modifier.weight(1f)
            )

            if (isSelected) {
                Icon(
                    painter = painterResource(id = R.drawable.check),
                    contentDescription = "Đã chọn",
                    modifier = Modifier.size(20.dp),
                    tint = Color(0xFF24A85D)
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