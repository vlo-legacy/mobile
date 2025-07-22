package com.f19.block_phone_vlo.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.f19.block_phone_vlo.ui.viewmodel.BlockPhoneVloViewModel
import com.f19.designsystem.constants.AppConstants.BackEndUrl
import com.f19.resource.R
import fzPoppins
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockPhoneVloScreen(
    navController: NavController,
    viewModel: BlockPhoneVloViewModel
) {
//    val state by viewModel.state.collectAsState()

//    Scaffold(
//        topBar = {
//            CenterAlignedTopAppBar(
//                title = {
//                    Text(
//                        text = "Chặn số điện thoại",
//                        style = TextStyle(
//                            fontSize = 18.sp,
//                            lineHeight = 24.sp,
//                            fontFamily = fzPoppins,
//                            fontWeight = FontWeight.W500,
//                            color = Color(0xFF000000)
//                        )
//                    )
//                },
//                navigationIcon = {
//                    IconButton(onClick = { navController.popBackStack() }) {
//                        Icon(
//                            painter = painterResource(R.drawable.ic_close),
//                            contentDescription = "Back",
//                            tint = Color(0xFF333333),
//                            modifier = Modifier.size(12.dp)
//                        )
//                    }
//                },
//                colors = TopAppBarDefaults.topAppBarColors(
//                    containerColor = Color.White
//                )
//            )
//        },
//        containerColor = Color.White
//    ) { innerPadding ->
//        Box(modifier = Modifier.padding(innerPadding)) {
//            Column(modifier = Modifier.fillMaxSize()) {
//                Text(
//                    text = "Số điện thoại",
//                    textAlign = TextAlign.Start,
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .clickable(
//                            onClick = {
////                                focusManager.clearFocus()
//                            },
//                            indication = null,
//                            interactionSource = remember { MutableInteractionSource() }
//                        ),
//                    color = Color(0xFF595959)
//                )
//                Spacer(modifier = Modifier.height(12.dp))
//
//                // TextField phone với country picker
//                PhoneNumberTextField(
//                    phoneNumber = state.phoneNumber,
//                    countryCode = state.selectedCountryData.code,
//                    countryFlagRes = state.selectedCountryData.imageUrl,
//                    onEvent = viewModel::onEvent,
//                    showError = showError,
//                    onShowSheet = {
////                        skipHalfExpanded = !skipHalfExpanded
//                        scope.launch { sheetState.show() }
//                    }
//                )
//            }
//        }
//    }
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
//    onEvent: (CheckPhoneScreenEvent) -> Unit,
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
                    fontWeight = FontWeight(400),
                    color = Color(0xFF333333),
                ),
                onValueChange = { newValue ->
                    if (newValue.length <= 9) {
//                        onEvent(CheckPhoneScreenEvent.PhoneNumberChanged(newValue))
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
                                    fontWeight = FontWeight(400),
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
                    fontWeight = FontWeight(400),
                    color = Color(0xFFE82B2E),

                    ),
                textAlign = TextAlign.Center
            )
        }
    }
}