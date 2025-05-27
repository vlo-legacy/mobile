package com.f19.auth.check_phone.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.saveable.rememberSaveable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckPhoneScreen(
//    onContinue: (String) -> Unit,
    navController: NavController,
    viewModel: CheckPhoneViewModel = viewModel()
) {

    val state by viewModel.state.collectAsState()
    val focusManager = LocalFocusManager.current
    val imageHeight = DeviceUtils.statusBarHeight() + 264.dp
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.showCountrySheet) {
        if (state.showCountrySheet) sheetState.show() else sheetState.hide()
    }

    val suggested = viewModel.getSuggestedCountries()
    val filtered  = viewModel.getFilteredCountries()

    var bottomSheetIsOpen by rememberSaveable { mutableStateOf(false) }

//    val sheetState = rememberModalBottomSheetState()
    var isSheetOpen by rememberSaveable {
        mutableStateOf(false)
    }
    val scaffoldState = rememberBottomSheetScaffoldState()
//    val scope = rememberCoroutineScope()


    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetContent = {
//            Box(modifier = Modifier.height(500.dp)){
//                Image(
//                    painter = painterResource(id = R.drawable.ad),
//                    contentDescription = null
//                )
//            }
            Column(modifier = Modifier.height(500.dp).fillMaxWidth()) {
                // === Header: Search + "Huỷ bỏ" ===
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedTextField(
                        value = state.countrySearchQuery,
                        onValueChange = { viewModel.onEvent(CheckPhoneScreenEvent.CountrySearchChanged(it)) },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .border(
                                width = 1.dp,
                                color = Color(0xFF34C759), // màu xanh lá giống design
                                shape = RoundedCornerShape(12.dp)
                            ),
                        placeholder = { Text("Tìm kiếm mã quốc gia", color = Color(0xFF8E8E93)) },
                        trailingIcon = {
                            if (state.countrySearchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onEvent(CheckPhoneScreenEvent.CountrySearchChanged("")) }) {
                                    Icon(Icons.Default.Close, contentDescription = "Xóa")
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF59ACCD),
                            unfocusedBorderColor = Color.Gray,
                            cursorColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(Modifier.width(12.dp))

                    Text("Huỷ bỏ", modifier = Modifier.clickable {
                        viewModel.onEvent(CheckPhoneScreenEvent.DismissCountrySheet)
                    })
                }

                // === Danh sách ===
                if (suggested.isNotEmpty()) {
                    Text("Đề xuất")
                    LazyColumn {
                        items(suggested, key = { it.code }) { c ->
                            CountryOption(
                                flagRes     = c.flagRes,
                                countryName = "${c.name} (${c.code})",
                                isSelected  = c.code == state.countryCode,
                                onClick     = {
                                    viewModel.onEvent(CheckPhoneScreenEvent.CountrySelected(c.code, c.flagRes))
                                }
                            )
                        }
                        item { Divider(thickness = 8.dp) }
                    }
                }
                Text("Tất cả quốc gia")
                LazyColumn(Modifier.weight(1f)) {
                    items(filtered, key = { it.code }) { c ->
                        CountryOption(
                            flagRes     = c.flagRes,
                            countryName = "${c.name} (${c.code})",
                            isSelected  = c.code == state.countryCode,
                            onClick     = {
                                viewModel.onEvent(CheckPhoneScreenEvent.CountrySelected(c.code, c.flagRes))
                            }
                        )
                    }
                }
            }
        },
        sheetPeekHeight = 0.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Button(onClick = {
                scope.launch {
                    scaffoldState.bottomSheetState.expand()
                }
            }) {
                Text(text = "Open sheet")
            }
        }
    }

//                    if(isSheetOpen) {
//                        ModalBottomSheet(
//                            sheetState = sheetState,
//                            onDismissRequest = {
//                                isSheetOpen = false
//                            },
//                        ) {
//                            Image(
//                                painter = painterResource(id = R.drawable.kermit),
//                                contentDescription = null
//                            )
//                        }
//                    }


//    if (bottomSheetIsOpen) {
//        BottomSheet(
//            closeBottomSheet = {
//                bottomSheetIsOpen = false
//            }
//        )
//    }

//    Box(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(Color.White)
//            .clickable(
//                onClick = { /* clear focus nếu cần */ },
//                indication = null,
//                interactionSource = remember { MutableInteractionSource() }
//            )
//    ) {
//        Image(
//            painter = painterResource(id = R.drawable.bg_checkphone),
//            contentDescription = "Hình nền",
//            contentScale = ContentScale.Crop,
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(imageHeight)
//                .align(Alignment.TopCenter)
//                .clickable(
//                    onClick = { focusManager.clearFocus() },
//                    indication = null,
//                    interactionSource = remember { MutableInteractionSource() }
//                )
//        )
//
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(horizontal = 24.dp, vertical = 16.dp)
//        ) {
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth(),
//                verticalAlignment = Alignment.Top
//            ) {
//                Image(
//                    painter = painterResource(id = R.drawable.image_phone),
//                    contentDescription = "Biểu tượng điện thoại",
//                    modifier = Modifier
//                        .size(46.dp)
//                        .clip(RoundedCornerShape(4.dp))
//                        .clickable(
//                            onClick = { focusManager.clearFocus() },
//                            indication = null,
//                            interactionSource = remember { MutableInteractionSource() }
//                        )
//                )
//                Spacer(modifier = Modifier.weight(1f))
//                Box(
//                    modifier = Modifier
//                        .background(
//                            color = Color(0x336D6D6D),
//                            shape = RoundedCornerShape(8.dp)
//                        )
//                        .border(
//                            width = 1.dp,
//                            color = Color.White.copy(alpha = 0.04f),
//                            shape = RoundedCornerShape(8.dp)
//                        )
//                        .padding(vertical = 4.dp, horizontal = 10.dp)
//                        .clickable(
//                            onClick = { focusManager.clearFocus() },
//                            indication = null,
//                            interactionSource = remember { MutableInteractionSource() }
//                        )
//                ) {
//                    Text(
//                        text = "ENG >",
//                        color = Color.White,
//                        fontSize = 14.sp
//                    )
//                }
//            }
//            Spacer(modifier = Modifier.height(24.dp))
//            Text(
//                text = "Xin chào!",
//                textAlign = TextAlign.Start,
//                style = TextStyle(
//                    fontSize = 28.sp,
//                    lineHeight = 36.sp,
//                    fontFamily = fzPoppins,
//                    fontWeight = FontWeight(600),
//                    color = Color(0xFF333333),
//
//                    )
//            )
//            Spacer(modifier = Modifier.height(8.dp))
//            Text(
//                text = "Rất vui được gặp bạn, VLO có mặt để giúp bạn có những trải nghiệm gọi an toàn!",
//                textAlign = TextAlign.Start,
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .clickable(
//                        onClick = { focusManager.clearFocus() },
//                        indication = null,
//                        interactionSource = remember { MutableInteractionSource() }
//                    ),
//                style = TextStyle(
//                    fontSize = 14.sp,
//                    lineHeight = 20.sp,
//                    fontFamily = fzPoppins,
//                    fontWeight = FontWeight(400),
//                    color = Color(0xFF595959),
//
//                    )
//            )
//            Spacer(modifier = Modifier.height(64.dp))
//            Text(
//                text = "Số điện thoại",
//                textAlign = TextAlign.Start,
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .clickable(
//                        onClick = { focusManager.clearFocus() },
//                        indication = null,
//                        interactionSource = remember { MutableInteractionSource() }
//                    ),
//                color = Color(0xFF595959)
//            )
//            Spacer(modifier = Modifier.height(12.dp))
//
//            // TextField phone với country picker
//            PhoneNumberTextField(
//                phoneNumber    = state.phoneNumber,
//                countryCode    = state.countryCode,
//                countryFlagRes = state.countryFlagRes,
//                isFocused      = false,
////                showSheet      = state.showCountrySheet,
////                searchQuery    = state.countrySearchQuery,
//                onEvent        = viewModel::onEvent,
////                filteredCountries = viewModel.getFilteredCountries()
//            )
//
//            Spacer(Modifier.height(32.dp))
//            GradientButton(
//                text = "Truy cập ngay",
//                gradient = Brush.horizontalGradient(
//                    listOf(Color(0xFF24A85D), Color(0xFF24A85D))
//                ),
//                onClick = {
////                    focusManager.clearFocus()
////                    val fullPhoneNumber = "${countryCode.value}${phoneNumber.value}"
////                    if (phoneNumber.value.isNotEmpty()) {
////                        navController.navigate(Destination.OtpCheck.path)
////                    }
//                },
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(50.dp),
//                textStyle = TextStyle(
//                    color = Color.White,
//                    fontSize = 16.sp,
//                    fontWeight = FontWeight.SemiBold,
//                    lineHeight = 24.sp
//                )
//            )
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
//        }
//    }

//    if (bottomSheetIsOpen) {
//        ModalBottomSheet(
//            onDismissRequest = { viewModel.onEvent(CheckPhoneScreenEvent.DismissCountrySheet) },
//            sheetState       = sheetState,
//            containerColor   = Color(0xFFF2F3F5),
//            shape            = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
//            modifier         = Modifier
//                .fillMaxWidth()
////                .height(500.dp)
//                .wrapContentHeight(align = Alignment.Bottom).height(500.dp)
//        ) {
//            Column(modifier = Modifier.fillMaxWidth()) {
//                // === Header: Search + "Huỷ bỏ" ===
//                Row(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(horizontal = 16.dp, vertical = 12.dp),
//                    verticalAlignment = Alignment.CenterVertically,
//                    horizontalArrangement = Arrangement.SpaceBetween
//                ) {
//                    OutlinedTextField(
//                        value = state.countrySearchQuery,
//                        onValueChange = { viewModel.onEvent(CheckPhoneScreenEvent.CountrySearchChanged(it)) },
//                        modifier = Modifier
//                            .weight(1f)
//                            .height(56.dp)
//                            .border(
//                                width = 1.dp,
//                                color = Color(0xFF34C759), // màu xanh lá giống design
//                                shape = RoundedCornerShape(12.dp)
//                            ),
//                        placeholder = { Text("Tìm kiếm mã quốc gia", color = Color(0xFF8E8E93)) },
//                        trailingIcon = {
//                            if (state.countrySearchQuery.isNotEmpty()) {
//                                IconButton(onClick = { viewModel.onEvent(CheckPhoneScreenEvent.CountrySearchChanged("")) }) {
//                                    Icon(Icons.Default.Close, contentDescription = "Xóa")
//                                }
//                            }
//                        },
//                        singleLine = true,
//                        colors = OutlinedTextFieldDefaults.colors(
//                            focusedBorderColor = Color(0xFF59ACCD),
//                            unfocusedBorderColor = Color.Gray,
//                            cursorColor = MaterialTheme.colorScheme.primary
//                        ),
//                        shape = RoundedCornerShape(12.dp)
//                    )
//
//                    Spacer(Modifier.width(12.dp))
//
//                    Text("Huỷ bỏ", modifier = Modifier.clickable {
//                        viewModel.onEvent(CheckPhoneScreenEvent.DismissCountrySheet)
//                    })
//                }
//
//                // === Danh sách ===
//                if (suggested.isNotEmpty()) {
//                    Text("Đề xuất")
//                    LazyColumn {
//                        items(suggested, key = { it.code }) { c ->
//                            CountryOption(
//                                flagRes     = c.flagRes,
//                                countryName = "${c.name} (${c.code})",
//                                isSelected  = c.code == state.countryCode,
//                                onClick     = {
//                                    viewModel.onEvent(CheckPhoneScreenEvent.CountrySelected(c.code, c.flagRes))
//                                }
//                            )
//                        }
//                        item { Divider(thickness = 8.dp) }
//                    }
//                }
//                Text("Tất cả quốc gia")
//                LazyColumn(Modifier.weight(1f)) {
//                    items(filtered, key = { it.code }) { c ->
//                        CountryOption(
//                            flagRes     = c.flagRes,
//                            countryName = "${c.name} (${c.code})",
//                            isSelected  = c.code == state.countryCode,
//                            onClick     = {
//                                viewModel.onEvent(CheckPhoneScreenEvent.CountrySelected(c.code, c.flagRes))
//                            }
//                        )
//                    }
//                }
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
//                    coroutineScope.launch { sheetState.expand() }
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(painterResource(countryFlagRes), contentDescription = null, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(4.dp))
                Text(countryCode)
                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
            }

            Spacer(Modifier.width(12.dp))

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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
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
            style = TextStyle(fontSize = 16.sp, color = Color.Black),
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

data class CountryData(
    val flagRes: Int,
    val name: String,
    val code: String
)