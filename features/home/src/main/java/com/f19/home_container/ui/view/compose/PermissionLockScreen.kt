package com.f19.home_container.ui.view.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.Text
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.designsystem.components.button.OutlinedCommonButton
import com.f19.resource.R
import fzPoppins

@Composable
fun PermissionLockScreen(
    modifier: Modifier = Modifier,
    onContinue: () -> Unit,
    privacyPolicyUrl: String,
    eulaUrl: String
) {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = Color.White),
    ) {
        Column (
            modifier = modifier.padding(horizontal = 24.dp),
        ){
            Spacer(modifier = Modifier.height(72.dp))
            Image(
                painter = painterResource(id = R.drawable.ic_lock),
                contentDescription = null,
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Cho phép truy cập",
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
                text = "VLO cần quyền truy cập vào điện thoại, lịch sử cuộc gọi và danh bạ để cung cấp tính năng gọi điện, hiển thị số gọi đến, quản lý nhật ký cuộc gọi và cải thiện trải nghiệm của bạn. Danh bạ của bạn sẽ được giữ an toàn và không công khai.",
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF333333),

                    )
            )
            Spacer(modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
            )
            OutlinedCommonButton(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                borderColor = Color.Transparent,
                text = "Tiếp tục",
                enabled = true,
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
            Spacer(modifier = Modifier.height(24.dp))

            // Dòng cuối với clickable spans
            val annotated = remember {
                buildAnnotatedString {
                    withStyle(style = SpanStyle(color = Color(0xff9A9A9A), fontWeight = FontWeight(400), fontSize = 14.sp, fontFamily = fzPoppins)) {
                        append("Bằng cách nhấn “Tiếp tục”, bạn đồng ý với ")
                    }
                    pushStringAnnotation("privacy", privacyPolicyUrl)
                    withStyle(style = SpanStyle(color = Color(0xff595959), fontWeight = FontWeight(400), fontSize = 14.sp, fontFamily = fzPoppins)) {
                        append("Chính sách quyền riêng tư")
                    }
                    pop()
                    withStyle(style = SpanStyle(color = Color(0xff595959), fontWeight = FontWeight(400), fontSize = 14.sp, fontFamily = fzPoppins)) {
                        append(" và ")
                    }
                    pushStringAnnotation("eula", eulaUrl)
                    withStyle(style = SpanStyle(color = Color(0xff595959), fontWeight = FontWeight(400), fontSize = 14.sp, fontFamily = fzPoppins)) {
                        append("Thỏa thuận cấp phép người dùng cuối.")
                    }
                    pop()
                }
            }
            ClickableText(
                text = annotated,
                modifier = modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, textAlign = TextAlign.Center),
                onClick = { offset ->
                    annotated
                        .getStringAnnotations(start = offset, end = offset)
                        .firstOrNull()
                        ?.let { span ->
                            {
                                uriHandler.openUri("url")
                            }
                        }
                }
            )

            Spacer(Modifier.height(48.dp))
        }
    }
}