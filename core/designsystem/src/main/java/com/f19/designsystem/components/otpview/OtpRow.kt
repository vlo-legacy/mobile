package com.f19.designsystem.components.otpview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.magnifier
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import fzPoppins

//@Composable
//fun OtpRow(
////    code: List<Int?>,
////    focusRequesters: List<FocusRequester>,
////    onFocusChanged: (Int, Boolean) -> Unit,
////    onNumberChanged: (Int, Int?) -> Unit,
////    onKeyboardBack: () -> Unit,
////    boxSpacing: Dp = 8.dp,
////    defaultBoxWidth: Dp = 48.dp,
////    boxHeight: Dp = 56.dp,
////    fontFamily: FontFamily = fzPoppins
//    code: List<Int?>,
//    focusRequesters: List<FocusRequester>,
//    boxWidth: Dp,
//    boxHeight: Dp,
//    fontSizeSp: TextUnit,
//    onFocusChanged: (Int, Boolean) -> Unit,
//    onNumberChanged: (Int, Int?) -> Unit,
//    onKeyboardBack: () -> Unit,
//    boxSpacing: Dp = 8.dp,
//    fontFamily: FontFamily = fzPoppins,
//    modifier: Modifier = Modifier
//) {
//
//    Row(
//        horizontalArrangement = Arrangement.spacedBy(boxSpacing, Alignment.CenterHorizontally),
//        modifier = Modifier.fillMaxWidth()
//    ) {
//        code.forEachIndexed { idx, number ->
//            key(idx){
//                OtpInputField(
//                    number = number,
//                    boxWidth = boxWidth,
//                    boxHeight = boxHeight,
//                    fontSizeSp = fontSizeSp,
//                    focusRequester = focusRequesters[idx],
//                    onFocusChanged = { onFocusChanged(idx, it) },
//                    onNumberChanged = { onNumberChanged(idx, it) },
//                    onKeyboardBack = onKeyboardBack,
//                    fontFamily = fontFamily,
//                    modifier = Modifier
//                        .weight(1f)
//                        .aspectRatio(1f)
//                )
//            }
//        }
//    }
//
////    BoxWithConstraints(Modifier.fillMaxWidth()) {
////        val maxWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
////        val spacingPx = with(LocalDensity.current) { boxSpacing.toPx() }
////        val defaultBoxWidthPx = with(LocalDensity.current) { defaultBoxWidth.toPx() }
////        val totalBoxDefaultWidth = defaultBoxWidthPx * otpLength + spacingPx * (otpLength - 1)
////        val boxWidth =
////            if (maxWidthPx >= totalBoxDefaultWidth) defaultBoxWidth
////            else ((maxWidth - boxSpacing * (otpLength - 1)) / otpLength)
////        val fontSizeSp = with(LocalDensity.current) { (boxWidth * 0.5f).toSp() }
////
////        Row(
////            horizontalArrangement = Arrangement.spacedBy(boxSpacing, Alignment.CenterHorizontally),
////            modifier = Modifier.fillMaxWidth()
////        ) {
////            code.forEachIndexed { idx, number ->
////                key(idx){
////                    OtpInputField(
////                        number = number,
////                        boxWidth = boxWidth,
////                        boxHeight = boxHeight,
////                        fontSizeSp = fontSizeSp,
////                        focusRequester = focusRequesters[idx],
////                        onFocusChanged = { onFocusChanged(idx, it) },
////                        onNumberChanged = { onNumberChanged(idx, it) },
////                        onKeyboardBack = onKeyboardBack,
////                        fontFamily = fontFamily
////                    )
////                }
////            }
////        }
////    }
//}
