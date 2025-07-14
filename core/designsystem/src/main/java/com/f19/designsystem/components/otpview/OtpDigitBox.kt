package com.f19.designsystem.components.otpview
//
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.foundation.text.BasicTextField
//import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.material3.Text
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.alpha
//import androidx.compose.ui.focus.FocusRequester
//import androidx.compose.ui.focus.focusRequester
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalDensity
//import androidx.compose.ui.text.TextStyle
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.input.KeyboardType
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//
//@Composable
//fun OtpInputRowBox(
//    otpLength: Int = 6,
//    otpValue: String,
//    onOtpChange: (String) -> Unit,
//) {
//    val defaultBoxWidth = 47.83.dp
//    val boxHeight = 56.dp
//    val boxSpacing = 12.dp
//
//    val focusRequester = remember { FocusRequester() }
////    val boxWidth = with(LocalDensity.current) {
////        // (Bạn có thể add responsive width như hướng dẫn trên)
////        defaultBoxWidth
////    }
//
//    // Khi click vào dãy box thì focus vào textfield ẩn
//    BoxWithConstraints(Modifier.fillMaxWidth()) {
//        val maxWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
//        val spacingPx = with(LocalDensity.current) { boxSpacing.toPx() }
//        val defaultBoxWidthPx = with(LocalDensity.current) { defaultBoxWidth.toPx() }
//        val totalBoxDefaultWidth = defaultBoxWidthPx * otpLength + spacingPx * (otpLength - 1)
//        val boxWidth =
//            if (maxWidthPx >= totalBoxDefaultWidth) defaultBoxWidth
//            else ((maxWidth - boxSpacing * (otpLength - 1)) / otpLength)
//        val fontSizeSp = with(LocalDensity.current) { (boxWidth * 0.4f).toSp() }
//        Box(
//            modifier = Modifier
//                .fillMaxWidth()
//                .clickable { focusRequester.requestFocus() } // tap anywhere to focus!
//        ) {
//            Row(
//                horizontalArrangement = Arrangement.spacedBy(boxSpacing),
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                repeat(otpLength) { idx ->
//                    OtpDigitBox(
//                        digit = otpValue.getOrNull(idx)?.toString() ?: "",
//                        fontSize = fontSizeSp,
//                        modifier = Modifier
//                            .width(boxWidth)
//                            .height(boxHeight)
//                    )
//                }
//            }
//            // TextField ẩn để nhập OTP
//            BasicTextField(
//                value = otpValue,
//                onValueChange = { input ->
//                    // Chỉ nhận số, cắt tối đa otpLength ký tự
//                    val digits = input.filter { it.isDigit() }.take(otpLength)
//                    onOtpChange(digits)
//                },
//                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//                singleLine = true,
//                modifier = Modifier
//                    .matchParentSize()
//                    .focusRequester(focusRequester)
//                    .background(Color.Transparent)
//                    .alpha(0f) // ẩn hoàn toàn
//            )
//        }
//    }
//}
//
//@Composable
//fun OtpDigitBox(
//    digit: String,
//    modifier: Modifier = Modifier,
//    fontSize: androidx.compose.ui.unit.TextUnit = 20.sp
//) {
//    Box(
//        modifier = modifier
//            .background(Color(0xFFF3F4F6), RoundedCornerShape(12.dp)),
//        contentAlignment = Alignment.Center
//    ) {
//        Text(
//            text = if (digit.isNotEmpty()) digit else "-",
//            fontSize = fontSize,
//            fontWeight = FontWeight.Medium,
//            color = if (digit.isNotEmpty()) Color.Black else Color.Gray
//        )
//    }
//}

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

//@Composable
//fun OtpInputRowBox(
//    otpLength: Int = 6,
//    otpValue: String,
//    onOtpChange: (String) -> Unit,
//    isFocused: Boolean,
//    focusRequester: FocusRequester,
//    onFocusChanged: (FocusState) -> Unit,
//    onOtpAreaClick: () -> Unit
//) {
//    val defaultBoxWidth = 47.83.dp
//    val boxHeight = 56.dp
//    val boxSpacing = 12.dp
//
////    val focusRequester = remember { FocusRequester() }
////    val focusManager = LocalFocusManager.current
////
////    var isFocused by remember { mutableStateOf(false) }
//
//    BoxWithConstraints(modifier = Modifier.fillMaxWidth().clickable{onOtpAreaClick()}) {
//        val maxWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
//        val spacingPx = with(LocalDensity.current) { boxSpacing.toPx() }
//        val defaultBoxWidthPx = with(LocalDensity.current) { defaultBoxWidth.toPx() }
//        val totalBoxDefaultWidth = defaultBoxWidthPx * otpLength + spacingPx * (otpLength - 1)
//        val boxWidth =
//            if (maxWidthPx >= totalBoxDefaultWidth) defaultBoxWidth
//            else ((maxWidth - boxSpacing * (otpLength - 1)) / otpLength)
//        val fontSizeSp = with(LocalDensity.current) { (boxWidth * 0.4f).toSp() }
//        Row(
//            horizontalArrangement = Arrangement.spacedBy(boxSpacing),
//            modifier = Modifier.fillMaxWidth()
//        ) {
//            repeat(otpLength) { idx ->
//                OtpDigitBox(
//                    digit = otpValue.getOrNull(idx)?.toString() ?: "",
//                    fontSize = fontSizeSp,
//                    modifier = Modifier
//                        .width(boxWidth)
//                        .height(boxHeight)
//                )
//            }
//        }
//        // TextField ẩn để nhập OTP
//        BasicTextField(
//            value = otpValue,
//            onValueChange = { input ->
//                val digits = input.filter { it.isDigit() }.take(otpLength)
//                onOtpChange(digits)
//            },
//            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//            singleLine = true,
//            modifier = Modifier
//                .matchParentSize()
//                .focusRequester(focusRequester)
//                .onFocusChanged { onFocusChanged(it) }
//                .alpha(0f)
//        )
//    }
//}
//
//@Composable
//fun OtpDigitBox(
//    digit: String,
//    modifier: Modifier = Modifier,
//    fontSize: androidx.compose.ui.unit.TextUnit = 20.sp
//) {
//    Box(
//        modifier = modifier
//            .background(Color(0xFFF3F4F6), RoundedCornerShape(12.dp)),
//        contentAlignment = Alignment.Center
//    ) {
//        Text(
//            text = if (digit.isNotEmpty()) digit else "-",
//            fontSize = fontSize,
//            fontWeight = FontWeight.Medium,
//            color = if (digit.isNotEmpty()) Color.Black else Color.Gray
//        )
//    }
//}



