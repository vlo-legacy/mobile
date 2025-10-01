package com.f19.message.presentation.pinLock.confirm

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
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
import com.f19.designsystem.components.MaxWidthColumn
import com.f19.designsystem.components.sheet.CustomBottomSheet
import com.f19.resource.R
import com.f19.l10n.R as stringR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EnableBiometricBottomSheet(
    modalSheetState: SheetState,
    isShowBottomSheet: Boolean,
    onClickEnableBiometric: () -> Unit,
    onDismiss: () -> Unit,
) {
    CustomBottomSheet(
        modalSheetState = modalSheetState,
        isShowBottomSheet = isShowBottomSheet,
        onDismiss = onDismiss,
    ) {
        MaxWidthColumn(
            modifier = Modifier.padding(vertical = 30.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.ic_tick_password),
                contentDescription = null,
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(stringR.string.confirmMessagePIN_enableBiometricBottomSheet_title),
                fontSize = 16.sp,
                color = Color(0xFF333333)
            )

            HorizontalDivider(color = Color(0x1A000000), modifier = Modifier.padding(vertical = 20.dp))

            Text(
                text = stringResource(stringR.string.confirmMessagePIN_enableBiometricBottomSheet_subtitle),
                fontSize = 12.sp,
                color = Color(0xFF333333),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))


            Button(
                onClick = onClickEnableBiometric,
                contentPadding = PaddingValues(vertical = 16.dp, horizontal = 25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF24A85D),
                    contentColor = Color.White,
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(stringR.string.confirmMessagePIN_enableBiometricBottomSheet_positiveButton),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onDismiss,
                contentPadding = PaddingValues(vertical = 16.dp, horizontal = 25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFEFEFEF),
                    contentColor = Color(0xFF595959),
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(stringR.string.confirmMessagePIN_enableBiometricBottomSheet_negativeButton),
                    fontSize = 16.sp,
                )
            }
        }
    }
}
