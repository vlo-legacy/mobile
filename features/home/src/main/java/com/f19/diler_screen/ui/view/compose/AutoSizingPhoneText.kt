package com.f19.diler_screen.ui.view.compose

import androidx.compose.runtime.Composable

//@Composable
//fun AutoSizingPhoneText(
//    current: String,
//    modifier: Modifier = Modifier
//) {
//    Box(modifier = modifier) {
//        BasicText(
//            text     = current,
//            maxLines = 1,
//            overflow = TextOverflow.Ellipsis,  // nếu vẫn muốn hiển thị ellipsis khi đạt minFontSize
//            autoSize = TextAutoSize.StepBased(
//                minFontSize = 12.sp,    // kích thước nhỏ nhất
//                maxFontSize = 34.09.sp, // kích thước ban đầu
//                stepSize    = 1.sp      // mức tăng/giảm mỗi bước
//            ),
//            style = TextStyle(
//                fontSize      = 34.09.sp, // sẽ được override bởi autoSize nếu quá rộng
//                fontWeight    = FontWeight.W500,
//                letterSpacing = 2.05.sp,
//                color         = Color.White
//            )
//        )
//    }
//}