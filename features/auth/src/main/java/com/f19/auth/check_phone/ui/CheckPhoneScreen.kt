package com.f19.auth.check_phone.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.auth.components.DeviceUtils
import com.f19.designsystem.components.button.GradientButton
import com.f19.resource.R

@Composable
fun CheckPhoneScreen(
    onContinue: (String) -> Unit
) {
    val phoneNumber = remember { mutableStateOf(TextFieldValue()) }
    val countryCode = "+84"
    val imageHeight = DeviceUtils.statusBarHeight() + 264.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White) // Toàn bộ nền trắng
    ) {
        // Dè ảnh lên đầu (foreground)
        Image(
            painter = painterResource(id = R.drawable.bg_checkphone),
            contentDescription = "Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(imageHeight)
                .align(Alignment.TopCenter)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = DeviceUtils.statusBarHeight() + 22.dp) // đẩy nội dung xuống sau ảnh
                .clip(RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp))
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // First element: Phone icon
                Image(
                    painter = painterResource(id = R.drawable.image_phone), // Replace with your phone icon resource
                    contentDescription = "Phone Icon",
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.weight(1f)) // Push the text to the right
                Box(
                    modifier = Modifier
                        .background(
                            color = Color(0x336D6D6D), // rgba(116, 116, 116, 0.20)
                            shape = RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.04f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(vertical = 4.dp, horizontal = 10.dp) // padding bên trong
                ) {
                    Text(
                        text = "ENG >",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }
            Box(Modifier.height(24.dp))
            Text(
                text = "Xin chào,",
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth(), // quan trọng để TextAlign hoạt động
                color = Color(0xFF131313), // var(--Colors-Light-Text-Title, #131313)
                fontSize = 28.sp,
                fontWeight = FontWeight.W700,
                lineHeight = 36.sp,
                fontStyle = FontStyle.Normal,
            )
            Box(Modifier.height(8.dp))
            Text(
                text = "Rất vui được gặp bạn, VLO có mặt để giúp bạn có những trải nghiệm gọi an toàn!",
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth(), // quan trọng để TextAlign hoạt động
                color = Color(0xFF595959), // var(--Colors-Light-Text-Title, #131313)
                fontSize = 14.sp,
                fontWeight = FontWeight.W400,
                lineHeight = 20.sp,
                fontStyle = FontStyle.Normal,
            )
            Box(Modifier.height(64.dp))
            Text(
                text = "Số điện thoại",
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth(), // quan trọng để TextAlign hoạt động
                color = Color(0xFF595959),)

                Spacer(modifier = Modifier.height(12.dp))

                        // Phone Number TextField
                        PhoneNumberTextField(
                        onValueChange = { number ->
                            phoneNumber.value = TextFieldValue(number)
                        }
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        GradientButton(
                        text = "Truy cập ngay",
                    gradient = Brush.horizontalGradient(
                        listOf(Color(0xFF00C853), Color(0xFF00E676))
                    ),
                    onClick = {
                        val fullPhoneNumber = "$countryCode${phoneNumber.value.text}"
                        if (phoneNumber.value.text.isNotEmpty()) {
                            onContinue(fullPhoneNumber)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                )
        }
    }
}

@Composable
fun PhoneNumberTextField(
    onValueChange: (String) -> Unit
) {
    var phoneNumber by remember { mutableStateOf("") }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF000080), RoundedCornerShape(16.dp)) // Blue border
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Country code with flag
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.image_phone), // Replace with your Vietnam flag resource
                    contentDescription = "Vietnam Flag",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "+84",
                    style = TextStyle(
                        fontSize = 16.sp,
                        color = Color.Black
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            // Phone number input
            BasicTextField(
                value = phoneNumber,
                onValueChange = {
                    phoneNumber = it
                    onValueChange(it)
                },
                modifier = Modifier
                    .weight(1f)
                    .background(Color.Transparent),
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

            // Button placeholder
            Text(
                text = "Button",
                style = TextStyle(
                    fontSize = 14.sp,
                    color = Color(0xFF800080), // Purple color for the button
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier
                    .clickable { /* Handle button click */ }
                    .padding(start = 8.dp)
            )
        }
    }
}