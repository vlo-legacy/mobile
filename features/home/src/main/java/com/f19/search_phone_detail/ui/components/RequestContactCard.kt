package com.f19.search_phone_detail.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fzPoppins

@Composable
fun RequestContactCard(
    message: String,
    onRequestClick: () -> Unit,
    onCancelClick: () -> Unit,
    isButtonEnabled: Boolean = true,
    isOutlinedButton: Boolean = false,
    buttonText: String = "Yêu cầu liên lạc",
    modifier: Modifier = Modifier
) {

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .border(width = 1.dp, color = Color(0x0A000000), shape = RoundedCornerShape(16.dp))
    ){
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = message,
                style = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959),

                    )
            )
            Spacer(modifier = Modifier.size(16.dp))
            // Nút chính
            Button(
                onClick = onRequestClick,
                enabled = isButtonEnabled,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isButtonEnabled) Color(0x1F24A85D) else Color(0xFFF2F3F5),
                    contentColor = if (isButtonEnabled) Color(0x1F24A85D) else Color(0xFFF2F3F5)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = buttonText,
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(600),
                        color = if (isButtonEnabled)Color(0xFF24A85D) else Color.Black ,

                        )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Nút hủy
            if(isOutlinedButton){
                OutlinedButton(
                    onClick = onCancelClick,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Hủy",
                        color = Color.Red
                    )
                }
            }
        }
    }

}
