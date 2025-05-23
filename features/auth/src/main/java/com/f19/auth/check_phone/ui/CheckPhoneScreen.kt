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
import androidx.navigation.NavController
import com.f19.auth.components.DeviceUtils
import com.f19.common.constants.Destination
import com.f19.designsystem.components.button.GradientButton
import com.f19.resource.R
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckPhoneScreen(
//    onContinue: (String) -> Unit,
    navController: NavController
) {
    val phoneNumber = remember { mutableStateOf("") }
    val countryCode = remember { mutableStateOf("+84") }
    val imageHeight = DeviceUtils.statusBarHeight() + 264.dp
    val focusManager = LocalFocusManager.current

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
        // Hình nền phía trên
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
                .padding(top = DeviceUtils.statusBarHeight() + 22.dp)
                .clip(RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp))
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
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
                text = "Xin chào,",
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        onClick = { focusManager.clearFocus() },
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ),
                style = PoppinsTextStyles.style28W600.copy(
                    color = Color(0xFF131313),
                    lineHeight = 36.sp,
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
                style = PoppinsTextStyles.style14W400.copy(
                    color = Color(0xFF595959),
                    lineHeight = 20.sp,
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
            PhoneNumberTextField(
                onValueChange = { number ->
                    phoneNumber.value = number
                }
            )
            Spacer(modifier = Modifier.height(32.dp))
            GradientButton(
                text = "Truy cập ngay",
                gradient = Brush.horizontalGradient(
                    listOf(Color(0xFF24A85D), Color(0xFF24A85D))
                ),
                onClick = {
                    focusManager.clearFocus()
                    val fullPhoneNumber = "${countryCode.value}${phoneNumber.value}"
                    if (phoneNumber.value.isNotEmpty()) {
                        navController.navigate(Destination.Home.path)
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
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneNumberTextField(
    onValueChange: (String) -> Unit
) {
    var phoneNumber by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf("Việt Nam (+84)") }
    var selectedCountryCode by remember { mutableStateOf("+84") }
    var selectedCountryFlag by remember { mutableStateOf(R.drawable.vn) }
    var showBottomSheet by remember { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()

    val countryList = listOf(
        CountryData(R.drawable.vn, "Việt Nam (+84)", "+84"),
        CountryData(R.drawable.cn, "Trung Quốc (+86)", "+86"),
        CountryData(R.drawable.jp, "Nhật Bản (+81)", "+81"),
        CountryData(R.drawable.af, "Afghanistan (+93)", "+93"),
        CountryData(R.drawable.al, "Albania (+355)", "+355"),
        CountryData(R.drawable.dz, "Algeria (+213)", "+213"),
        CountryData(R.drawable.ad, "Andorra (+376)", "+376"),
        CountryData(R.drawable.ao, "Angola (+244)", "+244"),
        CountryData(R.drawable.ar, "Argentina (+54)", "+54"),
        CountryData(R.drawable.am, "Armenia (+374)", "+374")
    )

    val filteredCountries = if (searchQuery.isEmpty()) {
        countryList
    } else {
        countryList.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40ADA4A4), RoundedCornerShape(24.dp))
                .border(
                    width = 1.dp,
                    color = if (isFocused) Color(0xFF24A85D) else Color.Transparent,
                    shape = RoundedCornerShape(24.dp)
                )
                .clickable(
                    onClick = { focusRequester.requestFocus() },
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable {
                        focusManager.clearFocus()
                        showBottomSheet = true
                        coroutineScope.launch {
                            sheetState.expand()
                        }
                    }
            ) {
                Image(
                    painter = painterResource(id = selectedCountryFlag),
                    contentDescription = "Cờ quốc gia",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = selectedCountryCode,
                    style = TextStyle(
                        fontSize = 16.sp,
                        color = Color.Black
                    )
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Mở danh sách mã quốc gia",
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            BasicTextField(
                value = phoneNumber,
                onValueChange = {
                    phoneNumber = it
                    onValueChange(it)
                },
                modifier = Modifier
                    .weight(1f)
                    .background(Color.Transparent)
                    .padding(horizontal = 8.dp)
                    .focusRequester(focusRequester)
                    .onFocusChanged { focusState ->
                        isFocused = focusState.isFocused
                    },
                textStyle = TextStyle(
                    fontSize = 16.sp,
                    color = Color.Black
                ),
                decorationBox = { innerTextField ->
                    if (phoneNumber.isEmpty()) {
                        Text(
                            text = "Vd: 0988819305",
                            style = TextStyle(
                                fontSize = 16.sp,
                                color = Color.Gray
                            )
                        )
                    }
                    innerTextField()
                }
            )
        }

        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                containerColor = Color(0xFFF2F3F5),
                shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(500.dp) // Giữ chiều cao cố định cho ModalBottomSheet
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF2F3F5))
                        .padding(horizontal = 16.dp)
                        .padding(top = 32.dp, bottom = 16.dp) // Padding để phần trên không sát đỉnh
                ) {
                    // Ô tìm kiếm với biểu tượng
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Tìm kiếm",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier
                                .weight(1f),
                            textStyle = TextStyle(fontSize = 16.sp, color = Color.Black),
                            decorationBox = { innerTextField ->
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Tìm kiếm mã quốc gia",
                                        style = TextStyle(fontSize = 16.sp, color = Color.Gray)
                                    )
                                }
                                innerTextField()
                            }
                        )
                    }

                    // Nút "Huỷ bỏ"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                showBottomSheet = false
                                coroutineScope.launch { sheetState.hide() }
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = Color.Black
                            )
                        ) {
                            Text("Huỷ bỏ")
                        }
                    }

                    Text(
                        text = "Mã quốc gia được xuất",
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        ),
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )

                    // LazyColumn sẽ chiếm toàn bộ không gian còn lại, đẩy nội dung xuống dưới
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f) // Sử dụng weight để LazyColumn chiếm hết không gian còn lại
                    ) {
                        items(filteredCountries.size) { index ->
                            val country = filteredCountries[index]
                            CountryOption(
                                flagRes = country.flagRes,
                                countryName = country.name,
                                onClick = {
                                    selectedCountry = country.name
                                    selectedCountryCode = country.code
                                    selectedCountryFlag = country.flagRes
                                    showBottomSheet = false
                                    coroutineScope.launch { sheetState.hide() }
                                },
                                isSelected = selectedCountry == country.name
                            )
                        }
                    }
                }
            }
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
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = flagRes),
            contentDescription = "Cờ $countryName",
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = countryName,
            style = TextStyle(
                fontSize = 16.sp,
                color = Color.Black
            ),
            modifier = Modifier.weight(1f)
        )
        if (isSelected) {
            Image(
                painter = painterResource(id = R.drawable.check),
                contentDescription = "Đã chọn",
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

data class CountryData(
    val flagRes: Int,
    val name: String,
    val code: String
)