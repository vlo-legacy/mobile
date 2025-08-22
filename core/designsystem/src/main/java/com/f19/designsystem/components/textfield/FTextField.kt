package com.f19.designsystem.components.textfield

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fzPoppins

@Composable
fun FTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String? = null,
    label: String? = null,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        textStyle = TextStyle(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontFamily = fzPoppins,
            color = Color(0xFF333333)
        ),
        placeholder = placeholder?.let {
            {
                Text(
                    text = it,
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = fzPoppins, // Giả định font được định nghĩa
                        fontWeight = FontWeight(400),
                        color = Color(0xFFA1A1A1)
                    )
                )
            }
        },
//        leadingIcon = {
//            Image(
//                painter = painterResource(id = R.drawable.ic_search), // Giả định tài nguyên có sẵn
//                contentDescription = null,
//                modifier = Modifier.size(17.dp)
//            )
//        },
        label =
            if (label != null) {
                {
                    Text(label)
                }
            } else null,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFFF2F3F5),
            unfocusedContainerColor = Color(0xFFF2F3F5),
            focusedBorderColor = Color(0xFF7FB693),
            unfocusedBorderColor = Color.Transparent,
            disabledBorderColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
        ),
        shape = RoundedCornerShape(size = 100.dp), // Thay bằng Variables.RadiusFull nếu có
        singleLine = true
    )
}