package com.f19.auth.check_phone.ui

import android.widget.ImageButton
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.f19.auth.check_phone.ui.viewmodel.CheckPhoneViewModel
import com.f19.auth.components.DeviceUtils
import com.f19.auth.login_screen.check_otp_screen.ui.viewmodel.OtpCheckViewModel
import com.f19.common.constants.Destination
import com.f19.designsystem.components.button.GradientButton
import com.f19.resource.R
import fzPoppins
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.input.TextObfuscationMode.Companion.Hidden
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ListItem
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.semantics.Role


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckPhoneScreen(
//    onContinue: (String) -> Unit,
    navController: NavController,
    viewModel: CheckPhoneViewModel = viewModel()
) {

    val state by viewModel.state.collectAsState()
    val configuration = LocalConfiguration.current
    val screenHeightDp = configuration.screenHeightDp

    val twoThirdsHeight = with(LocalDensity.current) {
        (screenHeightDp.dp * 5f / 6f)
    }
    var skipHalfExpanded by remember { mutableStateOf(true) }
    val sheetState = androidx.compose.material.rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        skipHalfExpanded = skipHalfExpanded
    )
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()

    val suggested = viewModel.getSuggestedCountries()
    val filtered  = viewModel.getFilteredCountries()
    val imageHeight = DeviceUtils.statusBarHeight() + 264.dp
    val focusManager = LocalFocusManager.current
    ModalBottomSheetLayout(
        sheetState = sheetState,
        sheetBackgroundColor = Color(0xffF2F3F5),
        sheetShape        = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        sheetContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(twoThirdsHeight)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(24.dp))

                Image(
                    painter       = painterResource(R.drawable.ic_delete),
                    contentDescription = null,
                    colorFilter   = ColorFilter.tint(Color.Black),
                    modifier      = Modifier
                        .size(12.dp)
                        .align(Alignment.End)
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = {
                                scope.launch { sheetState.hide() }
                            })
                        }
                )

                Spacer(Modifier.height(24.dp))

                // Search field
                OutlinedTextField(
                    value         = state.countrySearchQuery,
                    onValueChange = { viewModel.onEvent(CheckPhoneScreenEvent.CountrySearchChanged(it)) },
                    modifier      = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    placeholder   = { Text("Tìm kiếm mã quốc gia", color = Color(0xFF8E8E93)) },
                    leadingIcon   = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF595959))
                    },
                    singleLine    = true,
                    shape         = RoundedCornerShape(100.dp),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor   = Color.White,
                        unfocusedContainerColor = Color.White,
                        cursorColor             = Color.Black,
                        focusedTextColor= Color.Black,
                        focusedBorderColor      = Color.Transparent,
                        unfocusedBorderColor    = Color.Transparent
                    )
                )

                Spacer(Modifier.height(24.dp))

                Column (modifier = Modifier.verticalScroll(scroll)){
                    if (suggested.isNotEmpty()) {
                        Text(
                            "Mã quốc gia đề xuất",
                            style = TextStyle(
                                fontSize   = 14.sp,
                                lineHeight = 20.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight.Normal,
                                color      = Color(0xFF595959),
                                textAlign  = TextAlign.Start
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
                                        flagRes     = c.flagRes,
                                        countryName = "${c.name} (${c.code})",
                                        isSelected  = c.code == state.countryCode,
                                        onClick     = {
                                            viewModel.onEvent(
                                                CheckPhoneScreenEvent.CountrySelected(c.code, c.flagRes)
                                            )
                                            scope.launch { sheetState.hide() }
                                        },
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }

                    // === Tất cả quốc gia ===
                    Text(
                        "Tất cả quốc gia",
                        style = TextStyle(
                            fontSize   = 14.sp,
                            lineHeight = 20.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight.Normal,
                            color      = Color(0xFF595959),
                            textAlign  = TextAlign.Start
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
                                    flagRes     = c.flagRes,
                                    countryName = "${c.name} (${c.code})",
                                    isSelected  = c.code == state.countryCode,
                                    onClick     = {
                                        viewModel.onEvent(
                                            CheckPhoneScreenEvent.CountrySelected(c.code, c.flagRes)
                                        )
                                        scope.launch { sheetState.hide() }
                                    },
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(48.dp))
                }
            }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .clickable(
                    onClick = { /* clear focus nếu cần */ },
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
                    .clickable(
                        onClick = { focusManager.clearFocus() },
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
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
                            .clickable(
                                onClick = { focusManager.clearFocus() },
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            )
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
                                onClick = { focusManager.clearFocus() },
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
                            onClick = { focusManager.clearFocus() },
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
                            onClick = { focusManager.clearFocus() },
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ),
                    color = Color(0xFF595959)
                )
                Spacer(modifier = Modifier.height(12.dp))

                // TextField phone với country picker
                PhoneNumberTextField(
                    phoneNumber    = state.phoneNumber,
                    countryCode    = state.countryCode,
                    countryFlagRes = state.countryFlagRes,
                    isFocused      = false,
                    onEvent        = viewModel::onEvent,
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
                        val phoneNumber = "0386113222" // Thay bằng giá trị thực tế
                        val step = "REGISTER" // Thay bằng giá trị thực tế
                        val transactionId = "transaction123" // Thay bằng giá trị thực tế
                        val route = Destination.OtpCheck.withArgs(phoneNumber, step, transactionId)
                        navController.navigate(route)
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


//            GradientButton(
//                text     = "Truy cập ngay",
//                enabled  = state.isContinueEnabled,
//                onClick  = {
//                    viewModel.onEvent(CheckPhoneScreenEvent.ContinueClicked)
//                    navController.navigate(Destination.OtpCheck.path)
//                },
//                modifier = Modifier.fillMaxWidth().height(50.dp)
//            )
            }
        }
    }

//    BottomSheetScaffold(
//        sheetContainerColor=Color(0xffF2F3F5),
//        scaffoldState = scaffoldState,
//        sheetDragHandle     = null,
//        sheetShadowElevation      = 0.dp,
//        sheetPeekHeight = 0.dp,
////        scrimColor          = Color.Black.copy(alpha = 0.5f),
//        sheetContent = {
////            val scrollState = rememberScrollState()
//
//            Column(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(twoThirdsHeight)
//                    .padding(horizontal = 20.dp)
//            ) {
//                Spacer(Modifier.height(24.dp))
//
//                Image(
//                    painter       = painterResource(R.drawable.ic_delete),
//                    contentDescription = null,
//                    colorFilter   = ColorFilter.tint(Color.Black),
//                    modifier      = Modifier
//                        .size(12.dp)
//                        .align(Alignment.End)
//                        .pointerInput(Unit) {
//                            detectTapGestures(onTap = {scope.launch { scaffoldState.bottomSheetState.hide() }})
//                        }
//                )
//
//                Spacer(Modifier.height(24.dp))
//
//                // Search field
//                OutlinedTextField(
//                    value         = state.countrySearchQuery,
//                    onValueChange = { viewModel.onEvent(CheckPhoneScreenEvent.CountrySearchChanged(it)) },
//                    modifier      = Modifier
//                        .fillMaxWidth()
//                        .height(56.dp),
//                    placeholder   = { Text("Tìm kiếm mã quốc gia", color = Color(0xFF8E8E93)) },
//                    leadingIcon   = {
//                        Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF595959))
//                    },
//                    singleLine    = true,
//                    shape         = RoundedCornerShape(100.dp),
//                    colors        = OutlinedTextFieldDefaults.colors(
//                        focusedContainerColor   = Color.White,
//                        unfocusedContainerColor = Color.White,
//                        cursorColor             = Color.Black,
//                        focusedTextColor= Color.Black,
//                        focusedBorderColor      = Color.Transparent,
//                        unfocusedBorderColor    = Color.Transparent
//                    )
//                )
//
//                Spacer(Modifier.height(24.dp))
//
//                Column (modifier = Modifier.verticalScroll(scroll)){
//                    if (suggested.isNotEmpty()) {
//                        Text(
//                            "Mã quốc gia đề xuất",
//                            style = TextStyle(
//                                fontSize   = 14.sp,
//                                lineHeight = 20.sp,
//                                fontFamily = fzPoppins,
//                                fontWeight = FontWeight.Normal,
//                                color      = Color(0xFF595959),
//                                textAlign  = TextAlign.Start
//                            ),
//                            modifier = Modifier.fillMaxWidth()
//                        )
//                        Spacer(Modifier.height(8.dp))
//
//                        Box(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .clip(RoundedCornerShape(20.dp))
//                                .background(Color.White)
//                        ) {
//                            Column {
//                                suggested.forEach { c ->
//                                    CountryOption(
//                                        flagRes     = c.flagRes,
//                                        countryName = "${c.name} (${c.code})",
//                                        isSelected  = c.code == state.countryCode,
//                                        onClick     = {
//                                            viewModel.onEvent(
//                                                CheckPhoneScreenEvent.CountrySelected(c.code, c.flagRes)
//                                            )
//                                            scope.launch { scaffoldState.bottomSheetState.hide() }
//                                        },
//                                    )
//                                }
//                            }
//                        }
//                        Spacer(Modifier.height(24.dp))
//                    }
//
//                    // === Tất cả quốc gia ===
//                    Text(
//                        "Tất cả quốc gia",
//                        style = TextStyle(
//                            fontSize   = 14.sp,
//                            lineHeight = 20.sp,
//                            fontFamily = fzPoppins,
//                            fontWeight = FontWeight.Normal,
//                            color      = Color(0xFF595959),
//                            textAlign  = TextAlign.Start
//                        ),
//                        modifier = Modifier.fillMaxWidth()
//                    )
//                    Spacer(Modifier.height(8.dp))
//
//                    Box(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .clip(RoundedCornerShape(20.dp))
//                            .background(Color.White)
//                    ) {
//                        Column {
//                            filtered.forEach { c ->
//                                CountryOption(
//                                    flagRes     = c.flagRes,
//                                    countryName = "${c.name} (${c.code})",
//                                    isSelected  = c.code == state.countryCode,
//                                    onClick     = {
//                                        viewModel.onEvent(
//                                            CheckPhoneScreenEvent.CountrySelected(c.code, c.flagRes)
//                                        )
//                                        scope.launch { scaffoldState.bottomSheetState.hide() }
//                                    },
////                                modifier    = Modifier
////                                    .fillMaxWidth()
////                                    .padding(horizontal = 16.dp, vertical = 8.dp)
//                                )
//                            }
//                        }
//                    }
//
//                    Spacer(Modifier.height(48.dp))
//                }
//            }
//
//        },
//    ) {
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .background(Color.White)
//                .clickable(
//                    onClick = { /* clear focus nếu cần */ },
//                    indication = null,
//                    interactionSource = remember { MutableInteractionSource() }
//                )
//        ) {
//            Image(
//                painter = painterResource(id = R.drawable.bg_checkphone),
//                contentDescription = "Hình nền",
//                contentScale = ContentScale.Crop,
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(imageHeight)
//                    .align(Alignment.TopCenter)
//                    .clickable(
//                        onClick = { focusManager.clearFocus() },
//                        indication = null,
//                        interactionSource = remember { MutableInteractionSource() }
//                    )
//            )
//
//            Column(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .padding(horizontal = 24.dp, vertical = 16.dp)
//            ) {
//                Row(
//                    modifier = Modifier
//                        .fillMaxWidth(),
//                    verticalAlignment = Alignment.Top
//                ) {
//                    Image(
//                        painter = painterResource(id = R.drawable.image_phone),
//                        contentDescription = "Biểu tượng điện thoại",
//                        modifier = Modifier
//                            .size(46.dp)
//                            .clip(RoundedCornerShape(4.dp))
//                            .clickable(
//                                onClick = { focusManager.clearFocus() },
//                                indication = null,
//                                interactionSource = remember { MutableInteractionSource() }
//                            )
//                    )
//                    Spacer(modifier = Modifier.weight(1f))
//                    Box(
//                        modifier = Modifier
//                            .background(
//                                color = Color(0x336D6D6D),
//                                shape = RoundedCornerShape(8.dp)
//                            )
//                            .border(
//                                width = 1.dp,
//                                color = Color.White.copy(alpha = 0.04f),
//                                shape = RoundedCornerShape(8.dp)
//                            )
//                            .padding(vertical = 4.dp, horizontal = 10.dp)
//                            .clickable(
//                                onClick = { focusManager.clearFocus() },
//                                indication = null,
//                                interactionSource = remember { MutableInteractionSource() }
//                            )
//                    ) {
//                        Text(
//                            text = "ENG >",
//                            color = Color.White,
//                            fontSize = 14.sp
//                        )
//                    }
//                }
//                Spacer(modifier = Modifier.height(24.dp))
//                Text(
//                    text = "Xin chào!",
//                    textAlign = TextAlign.Start,
//                    style = TextStyle(
//                        fontSize = 28.sp,
//                        lineHeight = 36.sp,
//                        fontFamily = fzPoppins,
//                        fontWeight = FontWeight(600),
//                        color = Color(0xFF333333),
//
//                        )
//                )
//                Spacer(modifier = Modifier.height(8.dp))
//                Text(
//                    text = "Rất vui được gặp bạn, VLO có mặt để giúp bạn có những trải nghiệm gọi an toàn!",
//                    textAlign = TextAlign.Start,
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .clickable(
//                            onClick = { focusManager.clearFocus() },
//                            indication = null,
//                            interactionSource = remember { MutableInteractionSource() }
//                        ),
//                    style = TextStyle(
//                        fontSize = 14.sp,
//                        lineHeight = 20.sp,
//                        fontFamily = fzPoppins,
//                        fontWeight = FontWeight(400),
//                        color = Color(0xFF595959),
//
//                        )
//                )
//                Spacer(modifier = Modifier.height(64.dp))
//                Text(
//                    text = "Số điện thoại",
//                    textAlign = TextAlign.Start,
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .clickable(
//                            onClick = { focusManager.clearFocus() },
//                            indication = null,
//                            interactionSource = remember { MutableInteractionSource() }
//                        ),
//                    color = Color(0xFF595959)
//                )
//                Spacer(modifier = Modifier.height(12.dp))
//
//                // TextField phone với country picker
//                PhoneNumberTextField(
//                    phoneNumber    = state.phoneNumber,
//                    countryCode    = state.countryCode,
//                    countryFlagRes = state.countryFlagRes,
//                    isFocused      = false,
//                    onEvent        = viewModel::onEvent,
//                    onShowSheet = {
//                        scope.launch {
//                            scaffoldState.bottomSheetState.expand()
//                        }
//                    }
//                )
//
//                Spacer(Modifier.height(32.dp))
//                GradientButton(
//                    text = "Truy cập ngay",
//                    gradient = Brush.horizontalGradient(
//                        listOf(Color(0xFF24A85D), Color(0xFF24A85D))
//                    ),
//                    onClick = {
////                    focusManager.clearFocus()
////                    val fullPhoneNumber = "${countryCode.value}${phoneNumber.value}"
////                    if (phoneNumber.value.isNotEmpty()) {
////                        navController.navigate(Destination.OtpCheck.path)
////                    }
//                    },
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .height(50.dp),
//                    textStyle = TextStyle(
//                        color = Color.White,
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        lineHeight = 24.sp
//                    )
//                )
//
//
////            GradientButton(
////                text     = "Truy cập ngay",
////                enabled  = state.isContinueEnabled,
////                onClick  = {
////                    viewModel.onEvent(CheckPhoneScreenEvent.ContinueClicked)
////                    navController.navigate(Destination.OtpCheck.path)
////                },
////                modifier = Modifier.fillMaxWidth().height(50.dp)
////            )
//            }
//        }
//    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneNumberTextField(
    phoneNumber: String,
    countryCode: String,
    countryFlagRes: Int,
    isFocused: Boolean,
//    showSheet: Boolean,
//    searchQuery: String,
//    filteredCountries: List<CountryData>,
    onEvent: (CheckPhoneScreenEvent) -> Unit,
    onShowSheet:()-> Unit
) {
//    val coroutineScope = rememberCoroutineScope()

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40ADA4A4), RoundedCornerShape(24.dp))
                .border(1.dp, if (isFocused) Color(0xFF24A85D) else Color.Transparent, RoundedCornerShape(24.dp))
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
                Image(painterResource(countryFlagRes), contentDescription = null, modifier = Modifier
                    .padding(1.dp)
                    .width(22.dp)
                    .height(16.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    countryCode,
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF333333),

                        )                )
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color(0xff333333))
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
                onValueChange = { onEvent(CheckPhoneScreenEvent.PhoneNumberChanged(it)) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}


@Composable
fun CountryOption(
    flagRes: Int,
    countryName: String,
    onClick: () -> Unit,
    isSelected: Boolean
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 16.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = flagRes),
                contentDescription = "Cờ của $countryName",
                modifier = Modifier.size(24.dp)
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

data class CountryData(
    val flagRes: Int,
    val name: String,
    val code: String
)