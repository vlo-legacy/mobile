package com.f19.auth.check_phone.ui.view

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.auth.check_phone.ui.viewmodel.CheckPhoneViewModel
import com.f19.designsystem.constants.DeviceUtils
import com.f19.common.constants.Destination
import com.f19.resource.R
import fzPoppins
import kotlinx.coroutines.launch
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.text.ClickableText
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.f19.auth.check_phone.ui.event.CheckPhoneScreenEvent
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import coil3.svg.SvgDecoder
import com.f19.designsystem.constants.AppConstants.BackEndUrl
import androidx.compose.ui.focus.onFocusChanged

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckPhoneScreen(
    navController: NavController,
    viewModel: CheckPhoneViewModel,
    snackbarViewModel: AppSnackbarViewModel,
) {

    val state by viewModel.state.collectAsState()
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
    val scope = rememberCoroutineScope()
//    val scroll = rememberScrollState()

    val suggested = viewModel.getSuggestedCountries()
    val filtered = state.countries
    val imageHeight = DeviceUtils.statusBarHeight() + 264.dp
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    // Get app version
    val appVersion = remember {
        try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            packageInfo.versionName ?: "Unknown"
        } catch (e: Exception) {
            "Unknown"
        }
    }
    LaunchedEffect(sheetState.isVisible) {
        focusManager.clearFocus()
    }

    LaunchedEffect(state.sendOtpRegister) {
        state.sendOtpRegister?.let { response ->
            if (response.id == 1040005.0) {
                state.updateRegistrationFlowRequest?.let { request ->
                    navController.navigate(
                        Destination.OtpCheck.withArgs(
                            request.phoneNumber,
                            request.flow,
                            "REGISTER"
                        )
                    )
                }
                viewModel.clearOtpData()
                viewModel.clearCheckPhoneData() // Xóa dữ liệu để tránh lặp
            }
        }
    }
    LaunchedEffect(state.sendOtpLogin) {
        state.sendOtpLogin?.let { response ->
            if (response.id == 1010014.0) {
                state.updateLoginFlowRequest?.let { request ->
                    navController.navigate(
                        Destination.OtpCheck.withArgs(
                            request.identifier,
                            request.flow,
                            "LOGIN"
                        )
                    )
                }
                viewModel.clearOtpData()
                viewModel.clearCheckPhoneData() // Xóa dữ liệu để tránh lặp
            }
        }
    }

    LaunchedEffect(state.error) {
        state.error?.let { errMsg ->
            // push vào global snackbar kèm callback retry
            snackbarViewModel.showError(
                message = errMsg,
                retryAction = {
                }
            )
            viewModel.clearMessage()
        }
    }

    var showError by remember { mutableStateOf(false) }

    val loader = ImageLoader.Builder(LocalContext.current)
        .components {
            add(SvgDecoder.Factory())
        }
        .build()

    LoadingOverlay(isLoading = state.isLoading, title = "Loading ...") {
        ModalBottomSheetLayout(
            sheetState = sheetState,
            sheetBackgroundColor = Color(0xffF2F3F5),
            sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            sheetContent = {
                CountrySheetContent(
                    countrySearchQuery = state.countrySearchQuery,
                    onSearchQueryChanged = viewModel::onEvent,
                    suggested = suggested,
                    filtered = filtered,
                    countrySearch = state.countriesSearch,
//                selectedCode           = state.countryCode,
                    selectedCountry = state.selectedCountryData,
                    onCountrySelected = { data ->
                        viewModel.onEvent(CheckPhoneScreenEvent.CountrySelected(data))
                        scope.launch { sheetState.hide() }
                        viewModel.onEvent(CheckPhoneScreenEvent.GetAllCountry)
                    },
                    onEvent = viewModel::onEvent,
                    onClose = { scope.launch { sheetState.hide() } },
                    sheetHeight = twoThirdsHeight,
                    imageLoader = loader
                )
            }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .clickable(
                        onClick = { focusManager.clearFocus() },
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bg_checkphone),
                    contentDescription = "Hình nền",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(imageHeight)
                        .align(Alignment.TopCenter)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.image_phone),
                            contentDescription = "Biểu tượng điện thoại",
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .background(
                                    color = Color(0x336D6D6D),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.04f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(vertical = 4.dp, horizontal = 10.dp)
                                .clickable(
                                    onClick = {
//                                    focusManager.clearFocus()
                                    },
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                )
                        ) {
                            Text(
                                text = "ENG >",
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Xin chào!",
                        textAlign = TextAlign.Start,
                        style = TextStyle(
                            fontSize = 28.sp,
                            lineHeight = 36.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(600),
                            color = Color(0xFF333333),

                            )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Rất vui được gặp bạn, VLO có mặt để giúp bạn có những trải nghiệm gọi an toàn!",
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                onClick = {
                                    focusManager.clearFocus()
                                },
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ),
                        style = TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF595959),

                            )
                    )
                    Spacer(modifier = Modifier.height(64.dp))
                    Text(
                        text = "Số điện thoại",
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                onClick = {
//                                focusManager.clearFocus()
                                },
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ),
                        color = Color(0xFF595959)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // TextField phone với country picker
                    PhoneNumberTextField(
                        phoneNumber = state.phoneNumber,
                        countryCode = state.selectedCountryData.code,
                        countryFlagRes = state.selectedCountryData.imageUrl,
                        onEvent = viewModel::onEvent,
                        showError = showError,
                        onShowSheet = {
//                        skipHalfExpanded = !skipHalfExpanded
                            scope.launch { sheetState.show() }
                        }
                    )

                    Spacer(Modifier.height(32.dp))
                    GradientButton(
                        text = "Truy cập ngay",
                        gradient = Brush.horizontalGradient(
                            listOf(Color(0xFF24A85D), Color(0xFF24A85D))
                        ),
                        onClick = {
                            if (state.phoneNumber.isBlank()) {
                                showError = true
                                focusManager.clearFocus()
                            } else {
                                showError = false
                                showDialog = true
//                            focusManager.clearFocus()
//                            navController.navigate(Destination.OtpCheck.path)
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
                    Spacer(modifier = Modifier.weight(1f))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Phiên bản ${appVersion}",
                            style = TextStyle(
                                fontSize = 12.sp,
                                lineHeight = 19.2.sp,
                                fontWeight = FontWeight.W500,
                                color = Color(0xFF595959),
                                textAlign = TextAlign.Center,
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        ClickableText(
                            text = AnnotatedString.Builder().apply {
                                append("Sử dụng VLO đồng nghĩa bạn đã đồng ý với ")
                                pushStringAnnotation(
                                    tag = "URL",
                                    annotation = "terms"
                                )
                                withStyle(
                                    style = SpanStyle(
                                        color = Color(0xFF24A85D),
                                        fontWeight = FontWeight.W500
                                    )
                                ) {
                                    append("Điều khoản dịch vụ và Chính sách bảo mật")
                                }
                                pop()
                                append(" của chúng tôi. \nXin hãy liên lạc ")
                                pushStringAnnotation(
                                    tag = "URL",
                                    annotation = "email"
                                )
                                withStyle(
                                    style = SpanStyle(
                                        color = Color(0xFF24A85D),
                                        fontWeight = FontWeight.W500
                                    )
                                ) {
                                    append("support@vlocorp.com")
                                }
                                pop()
                            }.toAnnotatedString(),
                            style = TextStyle(
                                fontSize = 10.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.W400,
                                color = Color(0xFF969696),
                                textAlign = TextAlign.Center,
                            ),
                            onClick = { offset ->
                                val annotatedString = AnnotatedString.Builder().apply {
                                    append("Sử dụng VLO đồng nghĩa bạn đã đồng ý với ")
                                    pushStringAnnotation(
                                        tag = "URL",
                                        annotation = "terms"
                                    )
                                    withStyle(
                                        style = SpanStyle(
                                            color = Color(0xFF24A85D),
                                            fontWeight = FontWeight.W500
                                        )
                                    ) {
                                        append("Điều khoản dịch vụ")
                                    }
                                    pop()
                                    append(" và ")
                                    pushStringAnnotation(
                                        tag = "URL",
                                        annotation = "privacy"
                                    )
                                    withStyle(
                                        style = SpanStyle(
                                            color = Color(0xFF24A85D),
                                            fontWeight = FontWeight.W500
                                        )
                                    ) {
                                        append("Chính sách bảo mật")
                                    }
                                    pop()
                                    append(" của chúng tôi. \nXin hãy liên lạc ")
                                    pushStringAnnotation(
                                        tag = "URL",
                                        annotation = "email"
                                    )
                                    withStyle(
                                        style = SpanStyle(
                                            color = Color(0xFF24A85D),
                                            fontWeight = FontWeight.W500
                                        )
                                    ) {
                                        append("support@vlocorp.com")
                                    }
                                    pop()
                                }.toAnnotatedString()
                                
                                annotatedString.getStringAnnotations(tag = "URL", start = offset, end = offset)
                                    .firstOrNull()?.let { annotation ->
                                        when (annotation.item) {
                                            "terms" -> {
                                                // Navigate to Terms of Service
                                                navController.navigate(Destination.TermsOfService.path)
                                            }
                                            "privacy" -> {
                                                // Navigate to Privacy Policy
                                                navController.navigate(Destination.PrivacyPolicy.path)
                                            }
                                            "email" -> {
                                                // Open email app
                                                val intent = android.content.Intent(android.content.Intent.ACTION_SENDTO).apply {
                                                    data = android.net.Uri.parse("mailto:support@vlocorp.com")
                                                }
                                                context.startActivity(intent)
                                            }
                                        }
                                    }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(DeviceUtils.navigationBarHeight()))
                    if (showDialog) {
                        ConfirmPhoneDialog(
                            currentNumber = state.phoneNumber,
                            countryCode = state.selectedCountryData.code,
                            onSelectNumber = { numberOrNull ->
                                // numberOrNull == null → "Nhập số khác"
                                // numberOrNull == số cũ → chọn lại
                            },
                            onConfirm = { selectedNumber ->
                                showDialog = false
                                focusManager.clearFocus()
                                
                                if (selectedNumber == null) {
                                    // Nếu chọn "Nhập số khác", chỉ đóng dialog và quay lại nhập số
                                    // Không làm gì cả, user sẽ nhập số mới
                                } else {
                                    // Nếu chọn số hiện tại, tiếp tục với flow
                                    viewModel.onEvent(CheckPhoneScreenEvent.ContinueClicked)
                                }
                            },
                            onDismiss = {
                                showDialog = false
                            }
                        )
                    }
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
                        color = Color.Green,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneNumberTextField(
    phoneNumber: String,
    countryCode: String,
    countryFlagRes: String,
    showError: Boolean,
//    showSheet: Boolean,
//    searchQuery: String,
//    filteredCountries: List<CountryData>,
    onEvent: (CheckPhoneScreenEvent) -> Unit,
    onShowSheet: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor = when {
        showError -> Color(0xFFE82B2E)
        isFocused -> Color(0xFF24A85D)
        else -> Color(0x0D000000)
    }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40ADA4A4), RoundedCornerShape(24.dp))
                .border(
                    1.dp,
                    borderColor,
                    RoundedCornerShape(24.dp)
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Picker country
            Row(
                modifier = Modifier.clickable {
                    onEvent(CheckPhoneScreenEvent.ToggleCountrySheet)
                    onShowSheet()
//                    coroutineScope.launch { sheetState.expand() }
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data("${BackEndUrl}${countryFlagRes}") // Hoặc .png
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
                    fontWeight = FontWeight(400),
                    color = Color(0xFF333333),
                ),
                onValueChange = { newValue ->
                    if (newValue.length <= 14) {
                        onEvent(CheckPhoneScreenEvent.PhoneNumberChanged(newValue))
                    }
                },

                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { focusState -> isFocused = focusState.isFocused },
                decorationBox = { innerTextField ->
                    Box {
                        if (phoneNumber.isEmpty()) {
                            Text(
                                text = "Vd:038999999",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    lineHeight = 24.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0xFFA1A1A1),
                                ),
                            )
                        }
                        innerTextField()
                        
                        // Nút clear khi có text
                        if (phoneNumber.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .size(20.dp)
                                    .background(Color(0xFFE0E0E0), shape = CircleShape)
                                    .clickable(
                                        onClick = {
                                            onEvent(CheckPhoneScreenEvent.PhoneNumberChanged(""))
                                        },
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Xóa",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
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
                    fontWeight = FontWeight(400),
                    color = Color(0xFFE82B2E),

                    ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountrySheetContent(
    selectedCountry: CountryData,
    countrySearchQuery: String,
//    onSearchQueryChanged: (String) -> Unit,
    onSearchQueryChanged: (CheckPhoneScreenEvent) -> Unit,
    countrySearch: List<CountryData>,
    suggested: List<CountryData>,
    filtered: List<CountryData>,
    onEvent: (CheckPhoneScreenEvent) -> Unit,
    onCountrySelected: (CountryData) -> Unit,
    onClose: () -> Unit,
    sheetHeight: Dp,
    modifier: Modifier = Modifier,
    imageLoader: ImageLoader
) {
    // Scroll state cho phần nội dung bên trong
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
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
            colorFilter = ColorFilter.tint(Color.Black),
            modifier = Modifier
                .size(12.dp)
                .align(Alignment.End)
                .clickable { onClose() }
        )

        Spacer(Modifier.height(24.dp))

        // Search field
        OutlinedTextField(
            value = countrySearchQuery,
            onValueChange = {
                onSearchQueryChanged(CheckPhoneScreenEvent.CountrySearchChanged(it))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            placeholder = { Text("Tìm kiếm mã quốc gia", color = Color(0xFF8E8E93)) },
            trailingIcon = {
                if (countrySearchQuery.isNotEmpty()) {
                    IconButton(onClick = { onEvent(CheckPhoneScreenEvent.CountrySearchChanged("")) }) {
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
        if (countrySearch.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
            ) {
                Column {
                    countrySearch.forEach { c ->
                        CountryOption(
                            imageUrl = "${BackEndUrl}${c.imageUrl}",
                            countryName = "${c.name} (${c.code})",
                            isSelected = c.code == selectedCountry.code,
                            onClick = {
                                onCountrySelected(c)
                            },
                            imageLoader = imageLoader
                        )
                    }
                }
            }
        } else {
            // Phần "Đề xuất"
            if (suggested.isNotEmpty()) {
                Text(
                    "Mã quốc gia đề xuất",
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

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                ) {
                    Column {
                        suggested.forEach { c ->
                            CountryOption(
                                imageUrl = "${BackEndUrl}${c.imageUrl}",
                                countryName = "${c.name} (${c.code})",
                                isSelected = c.code == selectedCountry.code,
                                onClick = {
                                    onCountrySelected(c)
                                },
                                imageLoader = imageLoader
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
            // Phần "Tất cả quốc gia"
            Text(
                "Tất cả quốc gia",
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

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
            ) {
                Column {
                    filtered.forEach { c ->
                        CountryOption(
                            imageUrl = "${BackEndUrl}${c.imageUrl}",
                            countryName = "${c.name} (${c.code})",
                            isSelected = c.code == selectedCountry.code,
                            onClick = {
                                onCountrySelected(c)
                            },
                            imageLoader = imageLoader
                        )
                    }
                }
            }

            Spacer(Modifier.height(48.dp))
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
            AsyncImage(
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

@Composable
fun ConfirmPhoneDialog(
    currentNumber: String?,
    countryCode: String = "+84", // Thêm countryCode parameter
    onSelectNumber: (String?) -> Unit,
    onConfirm: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember { mutableStateOf(if (currentNumber != null) currentNumber else "other") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            tonalElevation = 8.dp,
            modifier = Modifier
                .padding()
                .height(340.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 20.dp),
//                horizontalAlignment = Alignment.CenterHorizontally
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Tiêu đề
                Text(
                    text = "Tiếp tục với",
                    style = TextStyle(
                        fontSize = 28.sp,
                        lineHeight = 36.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(600),
                        color = Color(0xFF333333),

                        ),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(Modifier.height(19.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(), // Full chiều ngang
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    currentNumber?.let { number ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start,
                            modifier = Modifier
                                .width(200.dp)
                                .clickable {
                                    selected = number
                                    onSelectNumber(number)
                                }
                        ) {
                            RadioButton(
                                selected = selected == number,
                                onClick = {
                                    selected = number
                                    onSelectNumber(number)
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = Color(0xFF24A85D),
                                    unselectedColor = Color.Gray
                                )
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "$countryCode $number",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = if (selected == number) Color.Black else Color(0xFFA1A1A1),
                                    textAlign = TextAlign.Start
                                )
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier
                            .width(200.dp)
                            .clickable {
                                selected = "other"
                                onSelectNumber(null)
                            }
                    ) {
                        RadioButton(
                            selected = selected == "other",
                            onClick = {
                                selected = "other"
                                onSelectNumber(null)
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = Color(0xFF24A85D),
                                unselectedColor = Color.Gray
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Nhập số khác",
                            style = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 22.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = if (selected == "other") Color.Black else Color(0xFFA1A1A1),
                                textAlign = TextAlign.Start
                            )
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Nút Tiếp tục
                Button(
                    onClick = {
                        val selectedNumber = if (selected == "other") null else selected
                        onConfirm(selectedNumber)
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
                    Text(text = "Tiếp tục", style = MaterialTheme.typography.titleMedium)
                }

                Spacer(Modifier.height(16.dp))

                // Text Hủy
                Text(
                    text = "Hủy",
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(600),
                        color = Color.Black,

                        ),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clickable(onClick = onDismiss)
                        .padding(8.dp)
                )
            }
        }
    }
}


data class CountryData(
    val imageUrl: String,
    val name: String,
    val code: String
)