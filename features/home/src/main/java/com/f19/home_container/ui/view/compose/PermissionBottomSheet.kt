package com.f19.home_container.ui.view.compose

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import com.f19.resource.R
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.ModalBottomSheetState
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.designsystem.components.button.OutlinedCommonButton
import com.f19.designsystem.components.scrollable_text.ScrollableTextWithNativeScrollbar
import fzPoppins

@Composable
fun PermissionBottomSheet(
    onAccept: () -> Unit,
    onManage: () -> Unit,
    onDismiss: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // --- Header: icon điện thoại + nút đóng ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color = Color(0xFF00C853), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_phone),
                    contentDescription = null,
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onDismiss) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_delete),
                    contentDescription = "Đóng"
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Quyền truy cập",
            style = TextStyle(
                fontSize = 28.sp,
                lineHeight = 36.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(600),
                color = Color(0xFF333333)
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Để tiếp tục, VLO cần bạn đồng ý cấp quyền để sử dụng dữ liệu cho ứng dụng này!",
            style = TextStyle(
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0xFF595959),

                )
        )

        Spacer(modifier = Modifier.height(24.dp))

        // --- Khung scroll nội dung privacy ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(357.dp)
                .background(
                    color = Color(0xFFF2F3F5),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.verticalScroll(scrollState)
            ) {
                Text(
                    text = """
                                Your personal data will be processed and information from your device (cookies, unique identifiers, and other device data) may be stored by, accessed by and shared with 136 TCF vendor(s) and 62 ad partner(s), or used specifically by this site or app.

                                Some vendors may process your personal data on the basis of legitimate interest, which you can object to by managing your options below. Look for a link at the bottom of this page to manage or withdraw consent in privacy and cookie settings.

                                Some vendors may process your personal…
                                
                                Your personal data will be processed and information from your device (cookies, unique identifiers, and other device data) may be stored by, accessed by and shared with 136 TCF vendor(s) and 62 ad partner(s), or used specifically by this site or app.

                                Some vendors may process your personal data on the basis of legitimate interest, which you can object to by managing your options below. Look for a link at the bottom of this page to manage or withdraw consent in privacy and cookie settings.

                                Some vendors may process your personal…
                                
                                Your personal data will be processed and information from your device (cookies, unique identifiers, and other device data) may be stored by, accessed by and shared with 136 TCF vendor(s) and 62 ad partner(s), or used specifically by this site or app.

                                Some vendors may process your personal data on the basis of legitimate interest, which you can object to by managing your options below. Look for a link at the bottom of this page to manage or withdraw consent in privacy and cookie settings.

                                Some vendors may process your personal…
                            """.trimIndent(),
//                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedCommonButton(
            onClick = onAccept,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            borderColor = Color.Transparent,
            text = "Chấp nhận",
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

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedCommonButton(
            onClick = onManage,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            borderColor = Color.Transparent,
            text = "Quản lí cấp quyền",
            enabled = true,
            height = 48.dp,
            buttonColor = Color(0xFFF2F3F5),
            contentStyle = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(600),
                color = Color(0xFF131313),
                )
        )

        Spacer(Modifier.height(48.dp))
    }
}
