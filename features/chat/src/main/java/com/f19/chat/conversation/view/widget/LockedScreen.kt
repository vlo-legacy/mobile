package com.f19.chat.conversation.view.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.chat.conversation.event.ConversationEvent
import com.f19.chat.conversation.view.UIConstants
import com.f19.chat.conversation.viewmodel.ConversationViewModel
import fzPoppins

@Composable
 fun LockedScreen(viewModel: ConversationViewModel, navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UIConstants.BackgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Màn hình đã bị khóa",
                color = Color.Black,
                fontSize = 20.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    android.util.Log.d("ConversationScreen", "Nút mở khóa được nhấn, điều hướng đến màn hình EnterPassword")
                    viewModel.onEvent(ConversationEvent.EnterPassword(navController))
                },
                modifier = Modifier
                    .padding(UIConstants.TextPadding)
                    .fillMaxWidth(0.6f)
            ) {
                Text(
                    text = "Mở khóa",
                    color = Color.White,
                    fontFamily = fzPoppins,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}