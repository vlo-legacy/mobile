package com.f19.general_setting.profile.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.f19.resource.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteAccountDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
){
    BasicAlertDialog(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false
        )
    ){
        Card(

            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
        )  {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ){
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = Color(0x1FE82B2E),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_delete_account),
                            contentDescription = null,
                            tint = Color(0xFFE82B2E)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    stringResource(id = com.f19.l10n.R.string.mp_title_delete_account),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    color = Color(0xFF131313)
                )

                Spacer(modifier = Modifier.height(8.dp))


                Text(
                    stringResource(id = com.f19.l10n.R.string.mp_subtitle1_delete_account),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = Color(0xFF595959)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    stringResource(id = com.f19.l10n.R.string.mp_subtitle2_delete_account),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = Color(0xFF595959)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF2F3F5)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            stringResource(id = com.f19.l10n.R.string.mp_cancel),
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF131313),
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE82B2E)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            stringResource(id = com.f19.l10n.R.string.mp_confirm),
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogoutDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
){
    BasicAlertDialog(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false
        )
    ){
        Card(

            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
        )  {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ){
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = Color(0x1FE82B2E),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_logout),
                            contentDescription = null,
                            tint = Color(0xFFE82B2E)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    stringResource(id = com.f19.l10n.R.string.gs_logout),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    color = Color(0xFF131313)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    stringResource(id = com.f19.l10n.R.string.gs_logout_subtitile),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = Color(0xFF595959)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF2F3F5)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            stringResource(id = com.f19.l10n.R.string.mp_cancel),
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF131313),
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE82B2E)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            stringResource(id = com.f19.l10n.R.string.gs_logout),
                            color = Color.White,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}