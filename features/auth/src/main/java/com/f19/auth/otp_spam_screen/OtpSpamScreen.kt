package com.f19.auth.otp_spam_screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.utils.formatTimestamp
import com.f19.designsystem.components.MaxSizeBox
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.resource.R
import kotlinx.coroutines.delay
import java.time.Instant
import com.f19.l10n.R as L10nR

@Composable
fun OtpSpamScreen(
    expiredAt: String,
    onBackPress: () -> Unit
) {
    LocalBottomNavigationVisibility.current.value = false

    var timeLeft by remember { mutableLongStateOf(0L) }

    LaunchedEffect(expiredAt) {
        try {
            val targetTime = Instant.parse(expiredAt)

            while (true) {
                val currentTime = Instant.now()
                val timeDifferenceMs = targetTime.toEpochMilli() - currentTime.toEpochMilli()

                if (timeDifferenceMs <= 0) {
                    timeLeft = 0L
                    break
                } else {
                    timeLeft = timeDifferenceMs
                }

                delay(1000L)
            }
        } catch (e: Exception) {
            timeLeft = 0L
        }
    }
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ){
        MaxSizeBox(
            modifier = Modifier
                .background(Color.White)
                .padding(it)
        ) {
            IconButton(
                onClick = onBackPress,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "",
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
            }

            MaxSizeColumn(
                modifier = Modifier
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_spam_otp),
                    contentDescription = "",
                    modifier = Modifier
                        .height(136.dp)
                        .width(216.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = stringResource(id = L10nR.string.otpSpamScreen_title),
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight(600),
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(id = L10nR.string.otpSpamScreen_subtitle),
                    fontSize = 14.sp,
                    fontWeight = FontWeight(400),
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onBackPress,
                    enabled = timeLeft <= 0,
                    modifier = Modifier
                        .wrapContentWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF24A85D),
                        disabledContainerColor = Color(0xFFBDE5CE)
                    ),
                    shape = RoundedCornerShape(50.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
                ) {
                        Text(
                            text = if (timeLeft > 0)  stringResource(id = L10nR.string.otpSpamScreen_retryButton_disable, formatTimestamp(timeLeft)) else stringResource(id = L10nR.string.otpSpamScreen_retryButton_enable),
                            color = Color.White,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight(600)
                        )
                }
            }
        }
    }
}