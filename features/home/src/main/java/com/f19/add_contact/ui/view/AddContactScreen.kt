package com.f19.add_contact.ui.view

import androidx.compose.runtime.collectAsState
import com.f19.add_contact.ui.event.AddContactScreenEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.add_contact.ui.viewmodel.AddContactScreenViewModel
import com.f19.resource.R
import fzPoppins
import androidx.compose.material3.Icon
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.core.content.ContextCompat
import coil3.ImageLoader
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.svg.SvgDecoder
import com.f19.block_phone_vlo.ui.event.BlockPhoneVloEvent
import com.f19.block_phone_vlo.ui.state.CountryData
import com.f19.block_phone_vlo.ui.view.CountryOption
import com.f19.common.constants.NavRoute
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.components.sheet.CountrySheetContent
import com.f19.designsystem.components.sheet.SectionInfo
import com.f19.designsystem.constants.AppConstants.BackEndProfileAvaUrl
import com.f19.designsystem.extensions.outsideClickHideKeyboard
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AddContactScreen(
    navController: NavController,
    viewModel: AddContactScreenViewModel,
    snackbarViewModel: AppSnackbarViewModel,
    fromDialog: Boolean = false,
    phoneNumber:String,
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()

    var skipHalfExpanded by remember { mutableStateOf(true) }
    val sheetState = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        skipHalfExpanded = skipHalfExpanded
    )
    val configuration = LocalConfiguration.current
    val screenHeightDp = configuration.screenHeightDp

    val twoThirdsHeight = with(LocalDensity.current) {
        (screenHeightDp.dp * 5f / 6f)
    }

    val scope = rememberCoroutineScope()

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

    var showError by remember { mutableStateOf(false) }

    LaunchedEffect(phoneNumber) {
        if (phoneNumber.isNotEmpty()) {
            viewModel.setPhoneNumber(phoneNumber)
        }
    }

    LaunchedEffect(key1 = successMessage) {
        successMessage?.let { success ->
            snackbarViewModel.showSuccess(
                message = success,
            )
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(key1 = errorMessage) {
        errorMessage?.let { errMsg ->
            snackbarViewModel.showError(
                message = errMsg,
            )
            viewModel.clearMessage()
        }
    }

    val loader = ImageLoader.Builder(LocalContext.current)
        .components {
            add(SvgDecoder.Factory())
        }
        .build()
    
    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val writeContactsGranted = permissions[Manifest.permission.WRITE_CONTACTS] == true
        if (writeContactsGranted) {
            // Permission granted, proceed with saving
            viewModel.handleEvent(AddContactScreenEvent.SaveContact)
        } else {
            // Permission denied
            viewModel.handleEvent(AddContactScreenEvent.ShowPermissionDeniedDialog)
        }
    }
    
    // Camera launcher
    var currentPhotoUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentPhotoUri != null) {
            viewModel.handleEvent(AddContactScreenEvent.UpdateProfileImage(currentPhotoUri.toString()))
            viewModel.handleEvent(AddContactScreenEvent.HideImagePickerBottomSheet)
        }
    }
    
    // Gallery launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            viewModel.handleEvent(AddContactScreenEvent.UpdateProfileImage(it.toString()))
            viewModel.handleEvent(AddContactScreenEvent.HideImagePickerBottomSheet)
        }
    }
    
    // Create temporary file for camera
    fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = context.getExternalFilesDir("Images")
        return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
    }

    LoadingOverlay(isLoading = state.isLoading, title = "Loading ..."){

        ModalBottomSheetLayout(
            sheetState = sheetState,
            sheetBackgroundColor = Color(0xffF2F3F5),
            sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            sheetContent = {
                CountrySheetContent<CountryData>(
                    selectedItem = state.selectedCountryData,
                    searchQuery = state.countrySearchQuery,
                    onSearchQueryChanged = { query ->
                        viewModel.handleEvent(
                            AddContactScreenEvent.CountrySearchQueryChanged(
                                query
                            )
                        )
                    },
                    searchResults = state.filteredCountries,
                    suggestions = state.suggestedCountries,
                    allItems = state.allCountries,
                    sheetHeight = twoThirdsHeight,
                    closeIcon = R.drawable.ic_close,
                    placeholder = "Tìm kiếm mã quốc gia",
                    sections = listOf(
                        SectionInfo(title = "Kết quả tìm kiếm") { state.filteredCountries },
                        SectionInfo(title = "Gợi ý") { state.suggestedCountries },
                        SectionInfo(title = "Tất cả quốc gia") { state.allCountries }
                    ),
                    itemContent = { country, isSelected, onClick ->
                        CountryOption(
                            imageUrl = "${BackEndProfileAvaUrl}${country.imageUrl}",
                            countryName = "${country.name} (${country.code})",
                            isSelected = isSelected,
                            onClick = {
                                viewModel.handleEvent(AddContactScreenEvent.CountrySelected(country))
                                scope.launch { sheetState.hide() }
                            },
                            imageLoader = loader
                        )
                    },
                    onItemSelected = { country ->
                        viewModel.handleEvent(AddContactScreenEvent.CountrySelected(country))
                        scope.launch { sheetState.hide() }
                    },
                    onClose = {
                        scope.launch { sheetState.hide() }
                    }
                )
            }
        ){
            Scaffold(

            ) { padding ->
                LazyColumn(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize().outsideClickHideKeyboard().imePadding()
                        .background(Color.White),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ){
                    item {
                        TopBar(
                            showSave = state.phoneNumber.isNotEmpty()&&state.firstName.isNotEmpty()&&state.lastName.isNotEmpty(),
                            onBackClick = {
                                if (fromDialog) {
                                    navController.navigate(NavRoute.HomeRoute.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                } else {
                                    navController.navigateUp()
                                }
                            },
                            onSaveClick = {
                                // Check permission before saving
                                when (PackageManager.PERMISSION_GRANTED) {
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CONTACTS) -> {
                                        viewModel.handleEvent(AddContactScreenEvent.SaveContact)
                                    }
                                    else -> {
                                        permissionLauncher.launch(arrayOf(Manifest.permission.WRITE_CONTACTS))
                                    }
                                }
                            }
                        )

                        // Profile Picture Section
                        ProfilePictureSection(
                            profileImageUri = state.profileImageUri,
                            onImagePickerClick = {
                                viewModel.handleEvent(AddContactScreenEvent.ShowImagePickerBottomSheet)
                            }
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            // First Name Field
                            InputField(
                                label = "Tên",
                                value = state.firstName,
                                error = state.firstNameError,
                                onValueChange = { viewModel.handleEvent(AddContactScreenEvent.UpdateFirstName(it)) },
                                isRequired = true,
                                placeholderText = "Nhập tên"
                            )

                            // Last Name Field
                            InputField(
                                label = "Họ",
                                value = state.lastName,
                                onValueChange = { viewModel.handleEvent(AddContactScreenEvent.UpdateLastName(it)) },
                                isRequired = false,
                                placeholderText = "Nhập họ"
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Số điện thoại",
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        lineHeight = 24.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xFF595959),
                                    )
                                )
                                Text(
                                    text = " *",
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        lineHeight = 24.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xFFE23744),
                                    )
                                )
                            }

                            // TextField phone với country picker
                            PhoneNumberTextField(
                                phoneNumber = state.phoneNumber,
                                countryCode = state.selectedCountryData.code,
                                countryFlagRes = state.selectedCountryData.imageUrl,
                                onEvent = viewModel::handleEvent,
                                showError = showError,
                                onShowSheet = {
                                    scope.launch { sheetState.show() }
                                }
                            )
                        }
                    }
                }
//                Column(
//                    modifier = Modifier
//                        .padding(padding)
//                        .fillMaxSize().outsideClickHideKeyboard()
//                        .background(Color.White)
//                ) {
//                    // Top Bar
//                    TopBar(
//                        showSave = state.phoneNumber.isNotEmpty()&&state.firstName.isNotEmpty()&&state.lastName.isNotEmpty(),
//                        onBackClick = {
//                            navController.navigateUp()
//                        },
//                        onSaveClick = {
//                            // Check permission before saving
//                            when (PackageManager.PERMISSION_GRANTED) {
//                                ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CONTACTS) -> {
//                                    viewModel.handleEvent(AddContactScreenEvent.SaveContact)
//                                }
//                                else -> {
//                                    permissionLauncher.launch(arrayOf(Manifest.permission.WRITE_CONTACTS))
//                                }
//                            }
//                        }
//                    )
//
//                    // Profile Picture Section
//                    ProfilePictureSection(
//                        profileImageUri = state.profileImageUri,
//                        onImagePickerClick = {
//                            viewModel.handleEvent(AddContactScreenEvent.ShowImagePickerBottomSheet)
//                        }
//                    )
//                    Column(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(horizontal = 20.dp),
//                        verticalArrangement = Arrangement.spacedBy(24.dp)
//                    ) {
//                        // First Name Field
//                        InputField(
//                            label = "Tên",
//                            value = state.firstName,
//                            error = state.firstNameError,
//                            onValueChange = { viewModel.handleEvent(AddContactScreenEvent.UpdateFirstName(it)) },
//                            isRequired = true,
//                            placeholderText = "Nhập tên"
//                        )
//
//                        // Last Name Field
//                        InputField(
//                            label = "Họ",
//                            value = state.lastName,
//                            onValueChange = { viewModel.handleEvent(AddContactScreenEvent.UpdateLastName(it)) },
//                            isRequired = false,
//                            placeholderText = "Nhập họ"
//                        )
//
//                        Row(
//                            verticalAlignment = Alignment.CenterVertically
//                        ) {
//                            Text(
//                                text = "Số điện thoại",
//                                style = TextStyle(
//                                    fontSize = 16.sp,
//                                    lineHeight = 24.sp,
//                                    fontFamily = fzPoppins,
//                                    fontWeight = FontWeight(400),
//                                    color = Color(0xFF595959),
//                                )
//                            )
//                            Text(
//                                text = " *",
//                                style = TextStyle(
//                                    fontSize = 16.sp,
//                                    lineHeight = 24.sp,
//                                    fontFamily = fzPoppins,
//                                    fontWeight = FontWeight(400),
//                                    color = Color(0xFFE23744),
//                                )
//                            )
//                        }
//
//                        // TextField phone với country picker
//                        PhoneNumberTextField(
//                            phoneNumber = state.phoneNumber,
//                            countryCode = state.selectedCountryData.code,
//                            countryFlagRes = state.selectedCountryData.imageUrl,
//                            onEvent = viewModel::handleEvent,
//                            showError = showError,
//                            onShowSheet = {
//                                scope.launch { sheetState.show() }
//                            }
//                        )
//                    }
//                    Spacer(modifier = Modifier.height(24.dp))
//                }

                // Image Picker Bottom Sheet
                if (state.showImagePickerBottomSheet) {
                    ImagePickerBottomSheet(
                        onDismiss = {
                            viewModel.handleEvent(AddContactScreenEvent.HideImagePickerBottomSheet)
                        },
                        onTakePhoto = {
                            try {
                                val imageFile = createImageFile()
                                val photoUri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    imageFile
                                )
                                currentPhotoUri = photoUri
                                cameraLauncher.launch(photoUri)
                            } catch (e: Exception) {
                                // Handle error
                            }
                        },
                        onChooseFromGallery = {
                            galleryLauncher.launch("image/*")
                        },
                        onDeletePhoto = {
                            viewModel.handleEvent(AddContactScreenEvent.DeleteCurrentPhoto)
                        },
                        hasCurrentPhoto = state.profileImageUri != null
                    )
                }

                // Permission Denied Dialog
                if (state.showPermissionDeniedDialog) {
                    AlertDialog(
                        onDismissRequest = {
                            viewModel.handleEvent(AddContactScreenEvent.HidePermissionDeniedDialog)
                        },
                        title = {
                            Text(
                                text = "Quyền truy cập bị từ chối",
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(600),
                                    color = Color.Black
                                )
                            )
                        },
                        text = {
                            Text(
                                text = "Ứng dụng cần quyền truy cập danh bạ để lưu liên hệ mới. Vui lòng cấp quyền trong Cài đặt.",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0xFF595959)
                                )
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    viewModel.handleEvent(AddContactScreenEvent.HidePermissionDeniedDialog)
                                }
                            ) {
                                Text(
                                    text = "Đóng",
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(500),
                                        color = Color(0xFF24A85D)
                                    )
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TopBar(
    showSave: Boolean,
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back button
        Icon(
            painter = painterResource(id = R.drawable.ic_close),
            contentDescription = "Back",
            modifier = Modifier
                .size(12.dp)
                .clickable { onBackClick() },
            tint = Color.Black
        )
        Spacer(modifier = Modifier.width(16.dp))
        // Title
        Text(
            text = "Người liên hệ mới",
            style = TextStyle(
                fontSize = 18.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(500),
                color = Color(0xFF333333),

                letterSpacing = 0.25.sp,
            ),
            modifier = Modifier.weight(1f),
        )

        // Save button
        if(showSave)Icon(
            painter = painterResource(id = R.drawable.check),
            contentDescription = "Save",
            modifier = Modifier
                .size(24.dp)
                .clickable { onSaveClick() },
            tint = Color(0xFF24A85D) // Green color
        )
    }
}

@Composable
fun ProfilePictureSection(
    profileImageUri: String? = null,
    onImagePickerClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        // Container = đúng kích thước avatar
        Box(modifier = Modifier.size(80.dp)) {

            // Avatar
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(CircleShape)
                    .background(Color(0xFFF5F5F5))
                    .border(2.dp, Color.Transparent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (profileImageUri != null) {
                    AsyncImage(
                        model = profileImageUri,
                        contentDescription = "Profile Picture",
                        modifier = Modifier
                            .matchParentSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(60.dp),
                        tint = Color(0xFF9E9E9E)
                    )
                }
            }

            // Camera badge (bám góc dưới-phải của avatar)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .align(Alignment.BottomEnd)
                    .offset(2.dp, 2.dp)      // đẩy nhẹ ra ngoài mép nếu muốn
                    .clip(CircleShape)
                    .background(Color.White), // viền trắng ngoài
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)        // tạo vòng trắng
                        .clip(CircleShape)
                        .background(Color(0xFFEFEFEF))
                        .clickable { onImagePickerClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt, // hoặc Icons.Default.PhotoCamera
                        contentDescription = "Add Photo",
                        modifier = Modifier.size(12.dp),
                        tint = Color(0xFF24A85D)
                    )
                }
            }
        }
    }
}

@Composable
fun InputField(
    label: String,
    value: String,
    error: String? = null,
    onValueChange: (String) -> Unit,
    isRequired: Boolean,
    placeholderText:String
) {
    Column (
        modifier = Modifier.fillMaxWidth()
    ){
        // Label
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959),
                )
            )
            Text(
                text = " *",
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFFE23744),
                )
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Input field
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth(),
            textStyle = TextStyle(
                fontSize = 16.sp,
                color = Color.Black,
            ),
            placeholder = { Text(placeholderText) },
            singleLine = true,
            shape = RoundedCornerShape(100.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (error != null) Color(0xFFE23744) else Color(0xFF24A85D),
                unfocusedBorderColor = if (error != null) Color(0xFFE23744) else Color(0x0A000000),
            )
        )
        
        // Error message
        if (error != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = error,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFFE23744)
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImagePickerBottomSheet(
    onDismiss: () -> Unit,
    onTakePhoto: () -> Unit,
    onChooseFromGallery: () -> Unit,
    onDeletePhoto: () -> Unit,
    hasCurrentPhoto: Boolean
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(),
        containerColor = Color.White,
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .background(
                            color = Color(0xFFE0E0E0),
                            shape = RoundedCornerShape(2.dp)
                        )
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            // Header
            Text(
                text = "Thêm ảnh đại diện",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF333333),

                    textAlign = TextAlign.Center,
                    letterSpacing = 0.25.sp,
                ),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp).fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            
            // Options
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Take Photo Option
                ImagePickerOption(
                    icon = R.drawable.ic_camera,
                    text = "Chụp ảnh",
                    onClick = onTakePhoto
                )
                
                Divider(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    color = Color(0xFFF0F0F0),
                    thickness = 1.dp
                )
                
                // Choose from Gallery Option
                ImagePickerOption(
                    icon = R.drawable.ic_image, // TODO: Replace with proper gallery icon
                    text = "Chọn ảnh từ thư viện",
                    onClick = onChooseFromGallery
                )
                
                // Delete Photo Option (only show if has current photo)
                if (hasCurrentPhoto) {
                    Divider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = Color(0xFFF0F0F0),
                        thickness = 1.dp
                    )
                    
                    ImagePickerOption(
                        icon = R.drawable.ic_remove_2, // TODO: Replace with proper delete icon
                        text = "Xóa ảnh hiện tại",
                        onClick = onDeletePhoto,
                    )
                }
            }
        }
    }
}

@Composable
fun ImagePickerOption(
    icon: Int,
    text: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Text(
            text = text,
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0xFF333333),

                textAlign = TextAlign.Center,
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneNumberTextField(
    phoneNumber: String,
    countryCode: String,
    countryFlagRes: String,
    onEvent: (AddContactScreenEvent) -> Unit,
    showError: Boolean,
    onShowSheet: () -> Unit
) {

    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = when {      // lỗi -> đỏ
            isFocused -> Color(0xFF24A85D)        // đang focus -> xanh
            else -> Color(0x0A000000)            // bình thường -> trong suốt (hoặc màu xám nhạt nếu muốn)
        },
        label = "borderColor"
    )

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(24.dp))
                .border(
                    width = 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.clickable {
                    onShowSheet()
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                coil3.compose.AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data("${BackEndProfileAvaUrl}${countryFlagRes}") // Hoặc .png
                        .crossfade(true)
                        .build(),
                    contentDescription = "Cờ quốc gia",
                    modifier = Modifier
                        .size(width = 22.dp, height = 16.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(Modifier.width(10.dp))
                Text(
                    countryCode,
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF333333),

                        )
                )
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = Color(0xff333333)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Divider(
                    modifier = Modifier
                        .padding(0.dp)
                        .width(1.dp)
                        .height(24.dp)
                        .background(color = Color(0x33333333))
                )
            }

            Spacer(Modifier.width(10.dp))

            BasicTextField(
                value = phoneNumber,
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Phone
                ),
                textStyle = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight.W400,
                    color = Color(0xFF333333),
                ),
                onValueChange = { newValue ->
                    if (newValue.length <= 10) {
                        onEvent(AddContactScreenEvent.UpdatePhoneNumber(newValue))
                    }
                },

                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    Box {
                        if (phoneNumber.isEmpty()) {
                            Text(
                                text = "Vd:012345678",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    lineHeight = 24.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight.W400,
                                    color = Color(0xFFA1A1A1),
                                ),
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }

        if (showError) {
            Spacer(Modifier.height(12.dp))
            Text(
                "Không để trống số điện thoại, vui lòng nhập",
                style = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight.W400,
                    color = Color(0xFFE82B2E),

                    ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CountryOption(
    imageUrl: String,
    countryName: String,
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
            coil3.compose.AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                imageLoader = imageLoader,
                contentDescription = "Cờ của $countryName",
                modifier = Modifier
                    .size(width = 28.dp, height = 20.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(12.dp))

            Text(
                text = countryName,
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