package com.f19.add_contact.ui.view

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.runtime.collectAsState
import com.f19.add_contact.ui.event.AddContactScreenEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.CameraAlt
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.text.isDigitsOnly
import androidx.navigation.NavController
import com.f19.add_contact.ui.viewmodel.AddContactScreenViewModel
import com.f19.common.constants.Destination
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.core.content.ContextCompat
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Data class cho Country Code
data class CountryCode(
    val name: String,
    val code: String,
    val flag: String = ""
)

// Danh sách các quốc gia phổ biến
val countryCodes = listOf(
    CountryCode("Việt Nam", "+84", "🇻🇳"),
    CountryCode("Hoa Kỳ", "+1", "🇺🇸"),
    CountryCode("Trung Quốc", "+86", "🇨🇳"),
    CountryCode("Nhật Bản", "+81", "🇯🇵"),
    CountryCode("Hàn Quốc", "+82", "🇰🇷"),
    CountryCode("Thái Lan", "+66", "🇹🇭"),
    CountryCode("Singapore", "+65", "🇸🇬"),
    CountryCode("Malaysia", "+60", "🇲🇾"),
    CountryCode("Indonesia", "+62", "🇮🇩"),
    CountryCode("Philippines", "+63", "🇵🇭"),
    CountryCode("Ấn Độ", "+91", "🇮🇳"),
    CountryCode("Anh", "+44", "🇬🇧"),
    CountryCode("Đức", "+49", "🇩🇪"),
    CountryCode("Pháp", "+33", "🇫🇷"),
    CountryCode("Ý", "+39", "🇮🇹"),
    CountryCode("Tây Ban Nha", "+34", "🇪🇸"),
    CountryCode("Canada", "+1", "🇨🇦"),
    CountryCode("Úc", "+61", "🇦🇺"),
    CountryCode("New Zealand", "+64", "🇳🇿"),
    CountryCode("Brazil", "+55", "🇧🇷"),
    CountryCode("Argentina", "+54", "🇦🇷"),
    CountryCode("Mexico", "+52", "🇲🇽"),
    CountryCode("Nga", "+7", "🇷🇺"),
    CountryCode("Ukraine", "+380", "🇺🇦"),
    CountryCode("Ba Lan", "+48", "🇵🇱"),
    CountryCode("Hà Lan", "+31", "🇳🇱"),
    CountryCode("Bỉ", "+32", "🇧🇪"),
    CountryCode("Thụy Điển", "+46", "🇸🇪"),
    CountryCode("Na Uy", "+47", "🇳🇴"),
    CountryCode("Đan Mạch", "+45", "🇩🇰"),
    CountryCode("Phần Lan", "+358", "🇫🇮"),
    CountryCode("Thụy Sĩ", "+41", "🇨🇭"),
    CountryCode("Áo", "+43", "🇦🇹"),
    CountryCode("Bồ Đào Nha", "+351", "🇵🇹"),
    CountryCode("Hy Lạp", "+30", "🇬🇷"),
    CountryCode("Thổ Nhĩ Kỳ", "+90", "🇹🇷"),
    CountryCode("Israel", "+972", "🇮🇱"),
    CountryCode("Ai Cập", "+20", "🇪🇬"),
    CountryCode("Nam Phi", "+27", "🇿🇦"),
    CountryCode("Nigeria", "+234", "🇳🇬"),
    CountryCode("Kenya", "+254", "🇰🇪"),
    CountryCode("Morocco", "+212", "🇲🇦"),
    CountryCode("Algeria", "+213", "🇩🇿"),
    CountryCode("Tunisia", "+216", "🇹🇳"),
    CountryCode("Libya", "+218", "🇱🇾"),
    CountryCode("Sudan", "+249", "🇸🇩"),
    CountryCode("Ethiopia", "+251", "🇪🇹"),
    CountryCode("Uganda", "+256", "🇺🇬"),
    CountryCode("Tanzania", "+255", "🇹🇿"),
    CountryCode("Ghana", "+233", "🇬🇭"),
    CountryCode("Cameroon", "+237", "🇨🇲"),
    CountryCode("Ivory Coast", "+225", "🇨🇮"),
    CountryCode("Senegal", "+221", "🇸🇳"),
    CountryCode("Mali", "+223", "🇲🇱"),
    CountryCode("Burkina Faso", "+226", "🇧🇫"),
    CountryCode("Niger", "+227", "🇳🇪"),
    CountryCode("Chad", "+235", "🇹🇩"),
    CountryCode("Central African Republic", "+236", "🇨🇫"),
    CountryCode("Gabon", "+241", "🇬🇦"),
    CountryCode("Congo", "+242", "🇨🇬"),
    CountryCode("Democratic Republic of the Congo", "+243", "🇨🇩"),
    CountryCode("Angola", "+244", "🇦🇴"),
    CountryCode("Zambia", "+260", "🇿🇲"),
    CountryCode("Zimbabwe", "+263", "🇿🇼"),
    CountryCode("Botswana", "+267", "🇧🇼"),
    CountryCode("Namibia", "+264", "🇳🇦"),
    CountryCode("Lesotho", "+266", "🇱🇸"),
    CountryCode("Eswatini", "+268", "🇸🇿"),
    CountryCode("Madagascar", "+261", "🇲🇬"),
    CountryCode("Mauritius", "+230", "🇲🇺"),
    CountryCode("Seychelles", "+248", "🇸🇨"),
    CountryCode("Comoros", "+269", "🇰🇲"),
    CountryCode("Djibouti", "+253", "🇩🇯"),
    CountryCode("Somalia", "+252", "🇸🇴"),
    CountryCode("Eritrea", "+291", "🇪🇷"),
    CountryCode("South Sudan", "+211", "🇸🇸")
)

@Composable
fun AddContactScreen(
    navController: NavController,
    viewModel: AddContactScreenViewModel,
    snackbarViewModel: AppSnackbarViewModel,
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()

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
        Scaffold(

        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                // Top Bar
                TopBar(
                    onBackClick = {
                        navController.popBackStack()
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
                // Input Fields
                InputFields(
                    firstName = state.firstName,
                    firstNameError = state.firstNameError,
                    onFirstNameChange = { viewModel.handleEvent(AddContactScreenEvent.UpdateFirstName(it)) },
                    lastName = state.lastName,
                    onLastNameChange = { viewModel.handleEvent(AddContactScreenEvent.UpdateLastName(it)) },
                    phoneNumber = state.phoneNumber,
                    phoneNumberError = state.phoneNumberError,
                    onPhoneNumberChange = {
                        viewModel.handleEvent(
                            AddContactScreenEvent.UpdatePhoneNumber(
                                it
                            )
                        )
                    },
                    countryCode = state.countryCode,
                    onCountryCodeChange = {
                        viewModel.handleEvent(
                            AddContactScreenEvent.UpdateCountryCode(
                                it
                            )
                        )
                    }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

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

@Composable
fun TopBar(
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
        Icon(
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
fun InputFields(
    firstName: String,
    firstNameError: String?,
    onFirstNameChange: (String) -> Unit,
    lastName: String,
    onLastNameChange: (String) -> Unit,
    phoneNumber: String,
    phoneNumberError: String?,
    onPhoneNumberChange: (String) -> Unit,
    countryCode: String,
    onCountryCodeChange: (String) -> Unit
) {
    // Focus state cho từng field
    var firstNameFocused by remember { mutableStateOf(false) }
    var lastNameFocused by remember { mutableStateOf(false) }
    var phoneNumberFocused by remember { mutableStateOf(false) }
    
    // Focus requesters
    val firstNameFocusRequester = remember { FocusRequester() }
    val lastNameFocusRequester = remember { FocusRequester() }
    val phoneNumberFocusRequester = remember { FocusRequester() }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // First Name Field
        InputField(
            label = "Tên",
            value = firstName,
            error = firstNameError,
            onValueChange = onFirstNameChange,
            isRequired = true,
//            isFocused = firstNameFocused,
//            focusRequester = firstNameFocusRequester,
//            onFocusChanged = { firstNameFocused = it }
        )

        // Last Name Field
        InputField(
            label = "Họ",
            value = lastName,
            onValueChange = onLastNameChange,
            isRequired = false,
//            isFocused = lastNameFocused,
//            focusRequester = lastNameFocusRequester,
//            onFocusChanged = { lastNameFocused = it }
        )

        // Phone Number Field
        PhoneNumberField(
            label = "Số điện thoại",
            phoneNumber = phoneNumber,
            phoneNumberError = phoneNumberError,
            onPhoneNumberChange = onPhoneNumberChange,
            countryCode = countryCode,
            onCountryCodeChange = onCountryCodeChange,
            isFocused = phoneNumberFocused,
            focusRequester = phoneNumberFocusRequester,
            onFocusChanged = { phoneNumberFocused = it }
        )
    }
}

@Composable
fun InputField(
    label: String,
    value: String,
    error: String? = null,
    onValueChange: (String) -> Unit,
    isRequired: Boolean,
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
            if (isRequired) {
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

@Composable
fun CountryCodeDropdownDialog(
    onDismiss: () -> Unit,
    onCountrySelected: (CountryCode) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 400.dp)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Chọn mã quốc gia",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(600),
                            color = Color.Black
                        )
                    )
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { onDismiss() },
                        tint = Color.Black
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Country list
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    items(countryCodes) { country ->
                        CountryCodeItem(
                            country = country,
                            onClick = {
                                onCountrySelected(country)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CountryCodeItem(
    country: CountryCode,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Flag
        Text(
            text = country.flag,
            fontSize = 24.sp,
            modifier = Modifier.width(40.dp)
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Country name
        Text(
            text = country.name,
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color.Black
            ),
            modifier = Modifier.weight(1f)
        )
        
        // Country code
        Text(
            text = country.code,
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(500),
                color = Color(0xFF24A85D)
            )
        )
    }
}

@Composable
fun PhoneNumberField(
    label: String,
    phoneNumber: String,
    phoneNumberError: String? = null,
    onPhoneNumberChange: (String) -> Unit,
    countryCode: String,
    onCountryCodeChange: (String) -> Unit,
    isFocused: Boolean,
    focusRequester: FocusRequester,
    onFocusChanged: (Boolean) -> Unit
) {
    var showCountryCodeDialog by remember { mutableStateOf(false) }

    Column {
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(100.dp))
                .border(
                    width = if (isFocused || phoneNumberError != null) 2.dp else 1.dp,
                    color = when {
                        phoneNumberError != null -> Color(0xFFE23744)
                        isFocused -> Color(0xFF24A85D)
                        else -> Color(0xFFE0E0E0)
                    },
                    shape = RoundedCornerShape(100.dp)
                )
                .background(Color(0xFFFAFAFA))
                .focusRequester(focusRequester)
                .onFocusChanged { onFocusChanged(it.isFocused) }
        ) {
            // Country code section
            Row(
                modifier = Modifier
                    .weight(0.3f)
                    .fillMaxHeight()
                    .background(Color(0xFFF5F5F5))
                    .clickable { showCountryCodeDialog = true }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = countryCode,
                    fontSize = 16.sp,
                    color = Color.Black
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Select Country Code",
                    modifier = Modifier.size(16.dp),
                    tint = Color.Black
                )
            }

            // Vertical separator
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(Color(0xFFE0E0E0))
            )

            // Phone number input
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = onPhoneNumberChange,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { focusRequester.requestFocus() },
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 16.sp,
                    color = Color.Black
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone
                ),
                shape = RoundedCornerShape(
                    topStart = 0.dp,
                    topEnd = 100.dp,
                    bottomEnd = 100.dp,
                    bottomStart = 0.dp
                ),
//                colors = OutlinedTextFieldDefaults.colors(
//                    focusedBorderColor = Color.Transparent,
//                    unfocusedBorderColor = Color.Transparent,
//                    disabledBorderColor = Color.Transparent,
//                    errorBorderColor = Color.Transparent,
//                    containerColor = Color.Transparent
//                )
            )
        }
        
        // Error message for phone number
        if (phoneNumberError != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = phoneNumberError,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFFE23744)
                )
            )
        }
    }
    
    // Country code dropdown dialog
    if (showCountryCodeDialog) {
        CountryCodeDropdownDialog(
            onDismiss = { showCountryCodeDialog = false },
            onCountrySelected = { country ->
                onCountryCodeChange(country.code)
            }
        )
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