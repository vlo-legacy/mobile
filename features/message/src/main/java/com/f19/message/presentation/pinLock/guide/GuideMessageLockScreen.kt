package com.f19.message.presentation.pinLock.guide

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.designsystem.extensions.outsideClickHideKeyboard
import com.f19.l10n.R as stringR
import com.f19.resource.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GuideMessageLockScreen(
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    LocalBottomNavigationVisibility.current.value = false

    MaxSizeColumn(
        modifier = Modifier
            .outsideClickHideKeyboard()
            .background(Color.White)
            .padding(bottom = 16.dp)
            .safeDrawingPadding(),
    ) {
        TopAppBar(
            title = {
                Text(
                    text = stringResource(stringR.string.guideMessagePIN_topBarTitle),
                    color = Color(0xFF131313),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.arrow_back),
                        contentDescription = "Back",
                        tint = Color.Black
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )
        HorizontalDivider(color = Color(0x0A000000))

        Spacer(Modifier.height(47.dp))

        MaxSizeColumn(
            modifier = Modifier.padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.img_lock_message),
                contentDescription = null,
            )

            Spacer(Modifier.height(27.dp))

            Text(
                text = stringResource(stringR.string.guideMessagePIN_title),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF4A4A4A),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            Text(
                text = stringResource(stringR.string.guideMessagePIN_subtitle_1),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Color(0xFF333333),
                modifier = Modifier.padding(horizontal = 30.dp)
            )

            Spacer(Modifier.height(8.dp))


            Text(
                text = stringResource(stringR.string.guideMessagePIN_subtitle_2),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Color(0xFF333333),
                modifier = Modifier.padding(horizontal = 30.dp)
            )

            Spacer(Modifier.height(8.dp))


            Text(
                text = stringResource(stringR.string.guideMessagePIN_subtitle_3),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Color(0xFF333333),
                modifier = Modifier.padding(horizontal = 30.dp)
            )

            Spacer(Modifier.height(8.dp))


            Text(
                text = stringResource(stringR.string.guideMessagePIN_subtitle_4),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Color(0xFF333333),
                modifier = Modifier.padding(horizontal = 30.dp)
            )

            Spacer(Modifier.weight(1f))

            Button(
                onClick = onContinue,
                contentPadding = PaddingValues(vertical = 16.dp, horizontal = 25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF24A85D),
                    contentColor = Color.White,
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(stringR.string.guideMessagePIN_continueButton),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}