 package com.f19.block_phone_vlo.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.ui.Alignment
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
import androidx.navigation.NavController
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.f19.block_phone_vlo.ui.viewmodel.BlockPhoneVloViewModel
import com.f19.block_phone_vlo.ui.event.BlockPhoneVloEvent
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.components.sheet.CountrySheetContent
import com.f19.designsystem.components.sheet.SectionInfo
import com.f19.block_phone_vlo.ui.state.CountryData
import com.f19.designsystem.constants.AppConstants.BackEndUrl
import com.f19.designsystem.constants.DeviceUtils
import com.f19.resource.R
import fzPoppins
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import coil3.svg.SvgDecoder
import com.f19.block_phone_vlo.ui.view.components.BlockedNumbersCard
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.button.OutlinedCommonButton
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import kotlin.collections.forEach

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockPhoneVloScreen(
    navController: NavController,
    viewModel: BlockPhoneVloViewModel,
    snackbarViewModel: AppSnackbarViewModel,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val state by viewModel.state.collectAsState()

    var showError by remember { mutableStateOf(false) }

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

    val loader = ImageLoader.Builder(LocalContext.current)
        .components {
            add(SvgDecoder.Factory())
        }
        .build()

    LaunchedEffect(state.error, state.success) {
        state.error?.let { errMsg ->
            // push vào global snackbar kèm callback retry
            snackbarViewModel.showError(
                message = errMsg,
                retryAction = {
                }
            )
            viewModel.clearMessage()
        }
        state.success?.let { successMsg ->
            // push vào global snackbar kèm callback retry
            snackbarViewModel.showError(
                message = successMsg,
                retryAction = {
                }
            )
            viewModel.clearMessage()
        }
    }

    // Xử lý success message và ẩn keyboard
    LaunchedEffect(state.success) {
        state.success?.let { successMsg ->
            // Ẩn keyboard khi API thành công
            focusManager.clearFocus()
            // Hiển thị success message (có thể dùng snackbar)
            // TODO: Hiển thị snackbar với success message
            // Sau 3 giây tự động clear success message
            kotlinx.coroutines.delay(3000)
            viewModel.clearMessage()
        }
    }

    LoadingOverlay(isLoading = state.isLoading, title = "Loading ...") {
        ModalBottomSheetLayout(
            sheetState = sheetState,
            sheetBackgroundColor = Color(0xffF2F3F5),
            sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            sheetContent = {
                CountrySheetContent<CountryData>(
                    selectedItem = state.selectedCountryData,
                    searchQuery = state.countrySearchQuery,
                    onSearchQueryChanged = { query ->
                        viewModel.onEvent(
                            BlockPhoneVloEvent.CountrySearchQueryChanged(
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
                            imageUrl = "${BackEndUrl}${country.imageUrl}",
                            countryName = "${country.name} (${country.code})",
                            isSelected = isSelected,
                            onClick = {
                                viewModel.onEvent(BlockPhoneVloEvent.CountrySelected(country))
                                scope.launch { sheetState.hide() }
                            },
                            imageLoader = loader
                        )
                    },
                    onItemSelected = { country ->
                        viewModel.onEvent(BlockPhoneVloEvent.CountrySelected(country))
                        scope.launch { sheetState.hide() }
                    },
                    onClose = {
                        scope.launch { sheetState.hide() }
                    }
                )
            }
) {
    Scaffold(
        topBar = {
                    CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Chặn số điện thoại",
                        style = TextStyle(
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                            fontFamily = fzPoppins,
                                    fontWeight = FontWeight.W500,
                                    color = Color(0xFF000000)
                                )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = "Back",
                            tint = Color(0xFF333333),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
                Box(modifier = Modifier
                    .padding(innerPadding)
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        })
                    }) {
                    Column(modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp)) {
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
                                scope.launch { sheetState.show() }
                            }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Tên",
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

                        // TextField cho tên
                        OutlinedTextField(
                            value = state.contactName,
                            onValueChange = { newValue ->
                                viewModel.onEvent(BlockPhoneVloEvent.ContactNameChanged(newValue))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            placeholder = {
                                Text(
                                    "Vd: Trần Văn A",
                                    color = Color(0xFFA1A1A1),
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        lineHeight = 24.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight.W400
                                    )
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0x40ADA4A4),
                                unfocusedContainerColor = Color(0x40ADA4A4),
                                cursorColor = Color.Black,
                                focusedTextColor = Color(0xFF333333),
                                unfocusedTextColor = Color(0xFF333333),
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            textStyle = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight.W400,
                                color = Color(0xFF333333)
                            )
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        OutlinedCommonButton(
                            onClick = {
                                viewModel.onEvent(BlockPhoneVloEvent.BlockPhoneClicked)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(24.dp),
                            borderColor = Color.Transparent,
                            text = "Chấp nhận",
                            enabled = state.phoneNumber.isNotEmpty(),
                            height = 48.dp,
                            buttonColor = Color(0xFF24A85D),
                            contentStyle = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(600),
                                color = Color(0xFFFFFFFF),
                            )
                        )
                        if (state.blockContactsVlo.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(20.dp))
                            BlockedNumbersCard(
                                blockedNumbers = state.blockContactsVlo,
                                onUnblockClick = { phone ->
                                    viewModel.onEvent(BlockPhoneVloEvent.UnblockContact(phone))
                                },
                            )
                        }
                    }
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
    onEvent: (BlockPhoneVloEvent) -> Unit,
    showError: Boolean,
    onShowSheet: () -> Unit
) {

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40ADA4A4), RoundedCornerShape(24.dp))
                .border(
                    1.dp,
                    if (showError) Color(0xFFE82B2E) else Color.Transparent,
                    RoundedCornerShape(24.dp)
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Picker country
            Row(
                modifier = Modifier.clickable {
//                    onEvent(CheckPhoneScreenEvent.ToggleCountrySheet)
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
                    fontWeight = FontWeight.W400,
                    color = Color(0xFF333333),
                ),
                onValueChange = { newValue ->
                    if (newValue.length <= 10) {
                        onEvent(BlockPhoneVloEvent.PhoneNumberChanged(newValue))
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