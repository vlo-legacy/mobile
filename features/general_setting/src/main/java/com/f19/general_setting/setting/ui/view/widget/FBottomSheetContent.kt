package com.f19.general_setting.setting.ui.view.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.designsystem.constants.DeviceUtils
import com.f19.resource.R
import fzPoppins

@Composable
fun FBottomSheetContent(
    title: String,
    description1: String,
    description2: String = "",
    buttonText: String,
    buttonIcon: Int,
    buttonColor: Color,
    onConfirm: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 24.dp)
            .background(Color.White, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fzPoppins,
                    color = Color.Black
                )
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_delete),
                contentDescription = "Đóng",
                tint = Color.Black,
                modifier = Modifier
                    .size(12.dp)
                    .clickable { onClose() }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description1,
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = fzPoppins,
                color = Color(0xFF595959),
                lineHeight = 20.sp
            )
        )
        if (description2.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = description2,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = fzPoppins,
                    color = Color(0xFF595959),
                    lineHeight = 20.sp
                )
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onConfirm,
            colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
            shape = RoundedCornerShape(100.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Icon(
                painter = painterResource(id = buttonIcon),
                contentDescription = buttonText,
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = buttonText,
                style = TextStyle(
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    fontFamily = fzPoppins
                )
            )
        }
        Spacer(modifier = Modifier.height(DeviceUtils.navigationBarHeight() + 8.dp))
    }
}