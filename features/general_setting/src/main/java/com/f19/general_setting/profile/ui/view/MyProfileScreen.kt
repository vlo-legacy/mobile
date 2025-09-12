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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.DismissDirection
import androidx.compose.material.DismissValue
import androidx.compose.material.DropdownMenu
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.rememberDismissState
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import com.f19.common.constants.NavRoute
import com.f19.common.extensions.getFirstCharacterCapitalized
import com.f19.common.utils.PhoneUtil
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.components.textfield.LTextField
import com.f19.designsystem.constants.AppConstants.BackEndProfileAvaUrl
import com.f19.designsystem.constants.DeviceUtils
import com.f19.general_setting.block_manage.ui.view.widget.CustomIOSSwitch
import com.f19.general_setting.profile.ui.event.MyProfileEvent
import com.f19.general_setting.profile.ui.viewmodel.MyProfileViewModel
import com.f19.general_setting.setting.ui.view.widget.FBottomSheetContent
import com.f19.local.key.AppKey
import com.f19.model.response.SocialMediaItem
import com.f19.model.response.SocialMediaItemDomainEntity
import com.f19.model.response.SocialNetwork
import com.f19.model.response.SocialNetworkDomainEntity
import com.f19.resource.R
import com.yalantis.ucrop.UCrop
import fzPoppins
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(
    ExperimentalMaterial3Api::class,
    androidx.compose.material.ExperimentalMaterialApi::class,
    ExperimentalFoundationApi::class
)
@Composable
fun MyProfileScreen(
    navController: NavController,
    viewModel: MyProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var showDatePickerDialog by remember { mutableStateOf(false) }
    var selectedSocialMediaList by remember {
        mutableStateOf<List<Pair<SocialMediaItemDomainEntity, String>>>(
            emptyList()
        )
    }
    var currentEditingIndex by remember { mutableStateOf<Int?>(null) }
    var showDeleteAccountSheet by remember { mutableStateOf(false) }
    // TextField Controllers (tương tự Flutter)
    var nameController by remember { mutableStateOf(TextFieldValue("")) }
    var addressController by remember { mutableStateOf(TextFieldValue("")) }
    var descriptionController by remember { mutableStateOf(TextFieldValue("")) }
    var companyNameController by remember { mutableStateOf(TextFieldValue("")) }
    var positionController by remember { mutableStateOf(TextFieldValue("")) }
    var companyAddressController by remember { mutableStateOf(TextFieldValue("")) }
    var companyWebsiteController by remember { mutableStateOf(TextFieldValue("")) }

    // Khởi tạo controllers từ state hiện tại
    LaunchedEffect(state.userProfile) {
        nameController = TextFieldValue(state.userProfile?.name ?: "")
        addressController = TextFieldValue(state.userProfile?.address ?: "")
        descriptionController = TextFieldValue(state.userProfile?.description ?: "")
        companyNameController = TextFieldValue(state.userProfile?.companyName ?: "")
        positionController = TextFieldValue(state.userProfile?.position ?: "")
        companyAddressController = TextFieldValue(state.userProfile?.companyAddress ?: "")
        companyWebsiteController = TextFieldValue(state.userProfile?.companyWebsite ?: "")
    }

    LaunchedEffect(state.userProfile?.socialNetworks, state.socialMediaItems) {
        val existingSocialMedia = state.userProfile?.socialNetworks?.mapNotNull { socialNetwork ->

            val socialMediaItem =
                state.socialMediaItems.find { it.code == socialNetwork.socialMediaLinkCode }

            if (socialMediaItem != null) {
                Pair(socialMediaItem, socialNetwork.link ?: "")
            } else {
                null
            }
        } ?: emptyList()

        if (existingSocialMedia.isNotEmpty() && selectedSocialMediaList.isEmpty()) {
            selectedSocialMediaList = existingSocialMedia
        }
    }
    val scope = rememberCoroutineScope()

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

    val cropImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val resultUri = UCrop.getOutput(result.data!!)
            resultUri?.let { uri ->
                val file = uriToFile(context, uri)
                if (file != null) {
                    viewModel.onEvent(MyProfileEvent.UpdateAvatar(file.absolutePath))
                } else {
                    Toast.makeText(
                        context,
                        "Không thể tải file ảnh đã cắt",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        } else if (result.resultCode == UCrop.RESULT_ERROR) {
            val cropError = UCrop.getError(result.data!!)
            Toast.makeText(
                context,
                "Lỗi khi cắt ảnh: ${cropError?.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Launcher để chọn ảnh từ thiết bị
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val destinationFileName = "cropped_avatar_${System.currentTimeMillis()}.jpg"
            val destinationUri = Uri.fromFile(File(context.cacheDir, destinationFileName))
            val uCrop = UCrop.of(it, destinationUri)
                .withAspectRatio(1f, 1f) // Square aspect ratio for avatar
                .withMaxResultSize(800, 800) // Maximum size for cropped image
                .withOptions(UCrop.Options().apply {
                    setCompressionQuality(80)
                    setHideBottomControls(false)
                    setFreeStyleCropEnabled(true)
                    setShowCropFrame(true)
                    setShowCropGrid(true)
                    setToolbarTitle("")
//                    setStatusBarColor(android.graphics.Color.parseColor("#24A85D"))
                    setToolbarColor("#24A85D".toColorInt())
                    setActiveControlsWidgetColor("#24A85D".toColorInt())
                    setToolbarWidgetColor(android.graphics.Color.WHITE)
                    setRootViewBackgroundColor("#F5F5F5".toColorInt())
                })

            cropImageLauncher.launch(uCrop.getIntent(context))
        }

    }

    // Launcher để yêu cầu quyền READ_EXTERNAL_STORAGE (cho Android API < 29)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            imagePickerLauncher.launch("image/*")
        } else {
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
                calendar.time =
                    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it) ?: Date()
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
                val formattedDate =
                    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(selectedDate)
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


    LoadingOverlay(isLoading = state.isLoading, title = "Loading ...") {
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
                            selectedSocialMediaList =
                                selectedSocialMediaList.toMutableList().apply {
                                    set(currentEditingIndex!!, Pair(selectedItem, ""))
                                }
                            currentEditingIndex = null
                        } else {
                            // Add new social media to the list
                            selectedSocialMediaList =
                                selectedSocialMediaList + Pair(selectedItem, "")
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
                                text = stringResource(id = com.f19.l10n.R.string.mp_title_app),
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
                                        .border(1.dp, Color(0xFFE0E0E0))
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = stringResource(id = com.f19.l10n.R.string.mp_button_delete),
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
                        val prefs = context.getSharedPreferences(AppKey.Key, Context.MODE_PRIVATE)
                        val countryCode = prefs.getString(AppKey.COUNTRY_CODE, "VN") ?: "VN"
                        Spacer(modifier = Modifier.height(16.dp))

                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .align(Alignment.CenterHorizontally),
                            contentAlignment = Alignment.Center
                        ) {
                            if (state.userProfile?.avatarUrl?.isNotEmpty() ?: "".isNotEmpty()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data("${state.userProfile?.avatarUrl ?: ""}")
                                        .crossfade(true)
                                        .build(),
                                    imageLoader = ImageLoader.Builder(LocalContext.current)
                                        .crossfade(true)
                                        .build(), // Loại bỏ SvgDecoder nếu không cần SVG
                                    contentDescription = "Avatar",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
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
                                        text = (state.userProfile?.name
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
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 4.dp, y = 4.dp)
                                    .background(Color(0xFFEAEAEA), shape = CircleShape)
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

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = buildAnnotatedString {
                                append(stringResource(id = com.f19.l10n.R.string.mp_your_name))
                                withStyle(style = SpanStyle(color = Color.Red)) {
                                    append(" *")
                                }
                            },
                            style = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF595959)
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Tên
                        LTextField(
                            value = nameController.text,
                            onValueChange = {
                                nameController = nameController.copy(text = it)
                            },
                            placeholder = stringResource(id = com.f19.l10n.R.string.mp_your_name),
                            keyboardOptions = KeyboardOptions.Default,
                            enabled = true,
                            suffixIcon = {
                                if (nameController.text.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .background(Color(0xFFE0E0E0), shape = CircleShape)
                                            .clickable {
                                                nameController = nameController.copy(text = "")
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
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = buildAnnotatedString {
                                append(stringResource(id = com.f19.l10n.R.string.mp_phone_number))
                                withStyle(style = SpanStyle(color = Color.Red)) {
                                    append(" *")
                                }
                            },
                            style = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF595959)
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Số điện thoại
                        LTextField(
                            value = PhoneUtil.formatPhoneToLocal(
                                state.userProfile?.phoneNumber ?: "",
                                countryCode,
                            )
                                ?: "",
                            onValueChange = { viewModel.onEvent(MyProfileEvent.UpdatePhone(it)) },
                            placeholder = "Vd: +84012345678",
                            keyboardOptions = KeyboardOptions.Default.copy(
                                keyboardType = KeyboardType.Phone
                            ),
                            enabled = false,
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = buildAnnotatedString {
                                append(stringResource(id = com.f19.l10n.R.string.mp_date_of_birth))
                            },
                            style = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF595959)
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Ngày sinh
                        LTextField(
                            value = state.userProfile?.birthDate ?: "",
                            onValueChange = { /* Không cho phép nhập trực tiếp */ },
                            placeholder = stringResource(id = com.f19.l10n.R.string.mp_date_of_birth),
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
                                showDatePickerDialog = true
                            }
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = buildAnnotatedString {
                                append(stringResource(id = com.f19.l10n.R.string.mp_hometowm2))
                            },
                            style = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF595959)
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Quê quán
                        LTextField(
                            value = addressController.text,
                            onValueChange = {
                                addressController = addressController.copy(text = it)
                            },
                            placeholder = stringResource(id = com.f19.l10n.R.string.mp_hometowm2),
                            keyboardOptions = KeyboardOptions.Default,
                            enabled = true,
                            suffixIcon = {
                                if (addressController.text.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .background(Color(0xFFE0E0E0), shape = CircleShape)
                                            .clickable {
                                                addressController =
                                                    addressController.copy(text = "")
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
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = buildAnnotatedString {
                                append(stringResource(id = com.f19.l10n.R.string.mp_introduce))
                            },
                            style = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF595959)
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LTextField(
                            value = descriptionController.text,
                            onValueChange = {
                                descriptionController = descriptionController.copy(text = it)
                            },
                            placeholder = stringResource(id = com.f19.l10n.R.string.mp_introduce),
                            keyboardOptions = KeyboardOptions.Default,
                            enabled = true,
                            suffixIcon = {
                                if (descriptionController.text.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .background(Color(0xFFE0E0E0), shape = CircleShape)
                                            .clickable {
                                                descriptionController =
                                                    descriptionController.copy(text = "")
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
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Công việc
                        Text(
                            text = buildAnnotatedString {
                                append(stringResource(id = com.f19.l10n.R.string.mp_job))
                            },
                            style = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF595959)
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LTextField(
                            value = companyNameController.text,
                            onValueChange = {
                                companyNameController = companyNameController.copy(text = it)
                            },
                            placeholder = stringResource(id = com.f19.l10n.R.string.mp_company_name),
                            keyboardOptions = KeyboardOptions.Default,
                            enabled = true,
                            suffixIcon = {
                                if (companyNameController.text.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .background(Color(0xFFE0E0E0), shape = CircleShape)
                                            .clickable {
                                                companyNameController =
                                                    companyNameController.copy(text = "")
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
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Chức vụ
                        LTextField(
                            value = positionController.text,
                            onValueChange = {
                                positionController = positionController.copy(text = it)
                            },
                            placeholder = stringResource(id = com.f19.l10n.R.string.mp_position),
                            keyboardOptions = KeyboardOptions.Default,
                            enabled = true,
                            suffixIcon = {
                                if (positionController.text.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .background(Color(0xFFE0E0E0), shape = CircleShape)
                                            .clickable {
                                                positionController =
                                                    positionController.copy(text = "")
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
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Địa chỉ công ty
                        LTextField(
                            value = companyAddressController.text,
                            onValueChange = {
                                companyAddressController = companyAddressController.copy(text = it)
                            },
                            placeholder = stringResource(id = com.f19.l10n.R.string.mp_address),
                            keyboardOptions = KeyboardOptions.Default,
                            enabled = true,
                            suffixIcon = {
                                if (companyAddressController.text.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .background(Color(0xFFE0E0E0), shape = CircleShape)
                                            .clickable {
                                                companyAddressController =
                                                    companyAddressController.copy(text = "")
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
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Website công ty
                        LTextField(
                            value = companyWebsiteController.text,
                            onValueChange = {
                                companyWebsiteController = companyWebsiteController.copy(text = it)
                            },
                            placeholder = "Website",
                            keyboardOptions = KeyboardOptions.Default,
                            enabled = true,
                            suffixIcon = {
                                if (companyWebsiteController.text.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .background(Color(0xFFE0E0E0), shape = CircleShape)
                                            .clickable {
                                                companyWebsiteController =
                                                    companyWebsiteController.copy(text = "")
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
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Mạng xã hội
                        Text(
                            text = stringResource(id = com.f19.l10n.R.string.mp_social_network),
                            style = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF595959),

                                )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start,
                            modifier = Modifier.clickable {
                                currentEditingIndex = null
                                scope.launch { sheetState.show() }
                            }) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Thêm mạng xã hội",
                                tint = Color(0xFF131313),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Thêm",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0xFF131313),

                                    )
                            )
                        }

                        // Show input fields for all selected social media
                        if (selectedSocialMediaList.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            // Display all selected social media inputs
                            selectedSocialMediaList.forEachIndexed { index, (socialMedia, url) ->
                                val dismissState = rememberDismissState(
                                    confirmStateChange = { value ->
                                        if (value == DismissValue.DismissedToStart || value == DismissValue.DismissedToEnd) {
                                            selectedSocialMediaList =
                                                selectedSocialMediaList.toMutableList().apply {
                                                    removeAt(index)
                                                }
                                        }
                                        true
                                    }
                                )

                                SwipeToDismiss(
                                    state = dismissState,
                                    directions = setOf(
                                        DismissDirection.StartToEnd,
                                        DismissDirection.EndToStart
                                    ),
                                    background = {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(56.dp)
                                                .background(
                                                    Color(0xFFFFEAEA),
                                                    RoundedCornerShape(12.dp)
                                                )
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
                                                .background(
                                                    Color(0xFFF2F3F5),
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .border(
                                                    1.dp,
                                                    Color(0xFFE0E0E0),
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .combinedClickable(
                                                    onClick = {
                                                        // Store current index for replacement
                                                        currentEditingIndex = index
                                                        scope.launch { sheetState.show() }
                                                    },
                                                    onLongClick = {
                                                        selectedSocialMediaList =
                                                            selectedSocialMediaList.toMutableList()
                                                                .apply {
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
                                                            .data("${socialMedia.iconUrl}")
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
                                                        selectedSocialMediaList =
                                                            selectedSocialMediaList.toMutableList()
                                                                .apply {
                                                                    set(
                                                                        index,
                                                                        Pair(socialMedia, newUrl)
                                                                    )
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

                        Spacer(modifier = Modifier.height(24.dp))

                        // Chế độ ẩn danh
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(id = com.f19.l10n.R.string.mp_incognito_mode),
                                    modifier = Modifier.weight(1f),
                                    style = TextStyle(
                                        fontFamily = fzPoppins,
                                        fontSize = 16.sp,
                                        lineHeight = 24.sp,
                                    )
                                )
                                Text(
                                    text = stringResource(id = com.f19.l10n.R.string.mp_subtitle_incognito_mode),
                                    modifier = Modifier.fillMaxWidth(),
                                    style = TextStyle(
                                        fontFamily = fzPoppins,
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp,
                                        color = Color(0xffA1A1A1),
                                        textAlign = TextAlign.Start
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            CustomIOSSwitch(
                                checked = state.userProfile?.privateView ?: false,
                                onCheckedChange = { enabled ->
                                    viewModel.onEvent(MyProfileEvent.UpdateAnonymous(enabled))
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        GradientButton(
                            text = stringResource(id = com.f19.l10n.R.string.abl_save),
                            gradient = Brush.horizontalGradient(
                                listOf(Color(0xFF24A85D), Color(0xFF24A85D))
                            ),
                            onClick = {
                                // Kiểm tra tên không được trống (sử dụng controller)
                                if (nameController.text.isBlank()) {
                                    Toast.makeText(
                                        context,
                                        context.getString(com.f19.l10n.R.string.mp_enter_full_information),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    // Cập nhật tất cả các giá trị từ controller vào ViewModel
                                    viewModel.onEvent(MyProfileEvent.UpdateName(nameController.text))
                                    viewModel.onEvent(
                                        MyProfileEvent.UpdateHometown(
                                            addressController.text
                                        )
                                    )
                                    viewModel.onEvent(
                                        MyProfileEvent.UpdateDescription(
                                            descriptionController.text
                                        )
                                    )
                                    viewModel.onEvent(
                                        MyProfileEvent.UpdateWork(
                                            companyName = companyNameController.text,
                                            position = positionController.text,
                                            companyAddress = companyAddressController.text,
                                            companyWebsite = companyWebsiteController.text
                                        )
                                    )

                                    // Xóa social media cũ
                                    state.userProfile?.socialNetworks?.forEach { existingSocialMedia ->
                                        viewModel.onEvent(
                                            MyProfileEvent.RemoveSocialMedia(
                                                existingSocialMedia
                                            )
                                        )
                                    }

                                    // Thêm social media mới
                                    selectedSocialMediaList.forEach { (socialMedia, url) ->
                                        if (url.isNotBlank()) {
                                            viewModel.onEvent(
                                                MyProfileEvent.AddSocialMedia(
                                                    SocialNetworkDomainEntity(
                                                        id = UUID.randomUUID().toString(),
                                                        link = url,
                                                        socialMediaLinkCode = socialMedia.code,
                                                        socialMediaLinkName = socialMedia.name
                                                    )
                                                )
                                            )
                                        }
                                    }

                                    // Lưu profile khi đã validate thành công
                                    viewModel.onEvent(MyProfileEvent.SaveProfile)
                                }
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
                                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                            }
                        }
                        state.error?.let {
                            LaunchedEffect(it) {
                                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                            }
                        }
                        state.isLogoutConfirmed.let { isConfirmed ->
                            LaunchedEffect(isConfirmed) {
                                if (isConfirmed) {
                                    navController.navigate(NavRoute.AuthRoute.route) {
                                        popUpTo(NavRoute.HomeRoute.route) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(DeviceUtils.navigationBarHeight() + 20.dp))
                    }
                }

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
            if (showDeleteAccountSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showDeleteAccountSheet = false },
                    containerColor = Color.White,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    dragHandle = { BottomSheetDefaults.DragHandle() }
                ) {
                    FBottomSheetContent(
                        title = stringResource(id = com.f19.l10n.R.string.mp_title_delete_account),
                        description1 = stringResource(id = com.f19.l10n.R.string.mp_subtitle1_delete_account),
                        description2 = stringResource(id = com.f19.l10n.R.string.mp_subtitle2_delete_account),
                        buttonText = stringResource(id = com.f19.l10n.R.string.mp_button_delete),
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
}

@Composable
fun SocialMediaSheetContent(
    socialMediaItems: List<SocialMediaItemDomainEntity>,
    onDismiss: () -> Unit,
    onSocialMediaSelected: (SocialMediaItemDomainEntity) -> Unit,
    sheetHeight: Dp,
    imageLoader: ImageLoader,
    selectedSocialMediaList: List<Pair<SocialMediaItemDomainEntity, String>>,
    currentEditingIndex: Int?
) {
    var searchQuery by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    val availableItems = socialMediaItems.filter { socialMedia ->
        if (currentEditingIndex != null && currentEditingIndex < selectedSocialMediaList.size) {
            !selectedSocialMediaList.withIndex().any { (index, item) ->
                index != currentEditingIndex && item.first.code == socialMedia.code
            }
        } else {
            !selectedSocialMediaList.any { it.first.code == socialMedia.code }
        }
    }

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
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            placeholder = {
                Text(
                    stringResource(id = com.f19.l10n.R.string.mp_search_socail_network),
                    color = Color(0xFF8E8E93)
                )
            },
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
        Text(
            stringResource(id = com.f19.l10n.R.string.mp_list_social_network),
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
        if (filteredItems.isEmpty()) {
            Text(
                text = stringResource(id = com.f19.l10n.R.string.mp_emty_search_social_network),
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
                            imageUrl = "${item.iconUrl}",
                            socialMediaName = item.name,
                            isSelected = false,
                            onClick = {
                                onSocialMediaSelected(item)
                            },
                            imageLoader = imageLoader
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(64.dp))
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
        null
    }
}