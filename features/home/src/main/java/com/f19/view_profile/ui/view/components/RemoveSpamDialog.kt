package com.f19.view_profile.ui.view.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.f19.designsystem.components.textfield.LTextField
import com.f19.general_setting.profile.ui.event.MyProfileEvent
import com.f19.model.enum.NotSpamReason
import fzPoppins

@Composable
fun RemoveSpamDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    val reasons = listOf(
        "Dịch vụ chính thống" to NotSpamReason.LEGIT_SERVICE.value,
        "Số điện thoại đã đổi chủ nhân" to NotSpamReason.CHANGED_OWNER.value,
        "Bị nhầm lẫn" to NotSpamReason.MISUNDERSTANDING.value
    )

    var selectedReason by remember { mutableStateOf(reasons[0].first) }
    var note by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier
                    .wrapContentHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = "Gỡ Spam",
                    style = TextStyle(
                        fontSize = 28.sp,
                        lineHeight = 36.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(600),
                        color = Color(0xFF333333),

                        )
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(
                    color = Color(0x0D000000)
                )
                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Bạn gỡ spam vì lý do:",
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth(),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(600),
                        color = Color(0xFF333333),
                    ),
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(20.dp))

                reasons.forEach { (displayText, _) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = selectedReason == displayText,
                                onClick = { selectedReason = displayText },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 20.dp, horizontal = 20.dp)
                    ) {
                        RadioButton(
                            selected = selectedReason == displayText,
                            onClick = null // handled by parent Row
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = displayText,
                            style = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 22.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF333333),

                                textAlign = TextAlign.Center,
                            )
                        )
                    }
                }
                Text(
                    text = "Ghi chú",
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth(),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF595959),

                        ),
                    textAlign = TextAlign.Start
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box (modifier = Modifier.padding(horizontal = 20.dp)){
                    LTextField(
                        value = note,
                        onValueChange = { note = it },
                        placeholder = "Cung cấp thêm thông tin",
                        keyboardOptions = KeyboardOptions.Default,
                        enabled = true,
                        onTap = {
                            Log.d("MyProfileScreen", "Name field tapped")
                        }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { 
                        val selectedReasonValue = reasons.find { it.first == selectedReason }?.second ?: NotSpamReason.MISUNDERSTANDING.value
                        onSubmit(selectedReasonValue, note) 
                    },
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50),
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "Gửi")
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}
