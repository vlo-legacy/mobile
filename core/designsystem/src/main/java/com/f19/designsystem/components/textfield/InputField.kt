package com.f19.designsystem.components.textfield

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import fzPoppins

@Composable
fun InputField(
    visualTransformation: VisualTransformation = VisualTransformation.None,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    clearIcon: @Composable (() -> Unit)? = null,
    textStyle: TextStyle = LocalTextStyle.current,
    textAlign: TextAlign = TextAlign.Start,
    shape: Shape = RoundedCornerShape(12.dp),
    singleLine: Boolean = true,
    hint: String = "",
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    onClearClick: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    validator: (String) -> String? = { null },
    showValidationError: Boolean = false
) {
    // Kiểm tra lỗi bằng hàm validate
    val validationError = if (showValidationError) validator(value) else null
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    OutlinedTextField(
        interactionSource = interactionSource,
        visualTransformation = visualTransformation,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        textStyle = textStyle.copy(textAlign = textAlign),
        shape = shape,
        singleLine = singleLine,
        isError = validationError != null, // Hiển thị lỗi nếu có
        placeholder = {
            Text(
                hint,
                style = textStyle.copy(color = Color.Gray)
            )
        },
        leadingIcon = leadingIcon,
        trailingIcon = {
            Row {
                if (onClearClick != null && value.isNotEmpty() && isFocused) {
                    IconButton(onClick = onClearClick) {
                        if (clearIcon != null) {
                            clearIcon() // sử dụng icon truyền vào nếu có
                        } else {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear"
                            )
                        }
                    }
                }
                if (trailingIcon != null) {
                    IconButton(onClick = { /* Nếu không có action, để rỗng */ }) {
                        trailingIcon()
                    }
                }
            }
        }
        ,
        keyboardOptions = KeyboardOptions.Default.copy(
            keyboardType = keyboardType
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = if (validationError != null) Color.Red else Color(0xFF59ACCD),
            unfocusedBorderColor = if (validationError != null) Color.Red else Color.Gray,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )

    // Hiển thị thông báo lỗi nếu có
    if (validationError != null) {
        Text(
            text = validationError,
            color = Color.Red,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier
                .fillMaxWidth() // chiếm toàn bộ chiều ngang
                .padding(start = 16.dp, top = 8.dp),
            textAlign = TextAlign.Start // căn trái
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneNumberTextField(
    phoneNumber: String,
    countryCode: String,
    countryFlagRes: String,
    showError: Boolean,
    onShowSheet: () -> Unit,
    onValueChanged: (String) -> Unit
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
            Row(
                modifier = Modifier.clickable {
                    onShowSheet()
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(countryFlagRes)
                        .crossfade(true)
                        .build(),
                    contentDescription = "",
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
                    fontWeight = FontWeight.W400,
                    color = Color(0xFF333333),
                ),
                onValueChange = { newValue ->
                    onValueChanged(newValue)
                },

                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    Box {
                        if (phoneNumber.isEmpty()) {
                            Text(
                                text = stringResource(id = com.f19.l10n.R.string.all_phoneNumberInputHint),
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    lineHeight = 24.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight.W400,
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
                stringResource(com.f19.l10n.R.string.all_errorMessage_invalidPhoneNumber),
                style = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight.W400,
                    color = Color(0xFFE82B2E),

                    ),
                textAlign = TextAlign.Center
            )
        }
    }
}
