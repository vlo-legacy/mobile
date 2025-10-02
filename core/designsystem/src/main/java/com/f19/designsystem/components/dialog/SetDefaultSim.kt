package com.f19.designsystem.components.dialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.f19.common.utils.formatPhoneToE164
import com.f19.designsystem.extensions.noRippleClickable
import com.f19.model.SIMInfo
import com.f19.resource.R

@Composable
fun SetDefaultSim(
    simAccounts: List<SIMInfo>,
    phoneNumber: String,
    currentDefaultSim: Int = 0,
    onDismiss: () -> Unit,
    onSetDefaultOnly: ((simIndex: Int) -> Unit),
    fromCall: Boolean = false,
    onConfirm: ((chosenSim: Int, setDefault: Boolean) -> Unit)? = null,
) {
    var selectedSimIndex by remember { mutableStateOf(currentDefaultSim) }
    var setAsDefault by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 24.dp,
                    shape = RoundedCornerShape(24.dp),
                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                ),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (fromCall) stringResource(com.f19.l10n.R.string.setDefaultSimDialog_title_call, phoneNumber) else stringResource(com.f19.l10n.R.string.setDefaultSimDialog_title_default),
                    style = TextStyle(
                        fontSize = 28.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight(600)
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    simAccounts.forEachIndexed { index, simInfo ->
                        SimRadioOptionItem(
                            simInfo = simInfo,
                            isSelected = selectedSimIndex == index,
                            onClick = { selectedSimIndex = index },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (!fromCall) {
                        NoSimOptionItem(
                            isSelected = selectedSimIndex == -1,
                            onClick = { selectedSimIndex = -1 },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .noRippleClickable { setAsDefault = !setAsDefault },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = setAsDefault,
                                    onCheckedChange = { setAsDefault = it },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = Color(0xFF24A85D),
                                        uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(com.f19.l10n.R.string.setDefaultSimDialog_setAsDefault),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = stringResource(com.f19.l10n.R.string.setDefaultSimDialog_setAsDefaultDescription),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if(fromCall){
                            Button(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(50.dp),
                                border = BorderStroke(1.dp, Color.Gray),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White
                                ),
                                modifier = Modifier
                            ) {
                                Text(
                                    text = stringResource(com.f19.l10n.R.string.setDefaultSimDialog_cancel),
                                    color = Color.Black
                                )
                            }

                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Button(
                            onClick = {
                                if (fromCall && onConfirm != null) {
                                    onConfirm(selectedSimIndex, setAsDefault)
                                }
                                else onSetDefaultOnly(selectedSimIndex)
                            },
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, Color.Gray),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (fromCall) Color(0xFF24A85D) else Color.White
                            ),
                            modifier = Modifier
                        ) {
                            Text(
                                text = if (fromCall) stringResource(com.f19.l10n.R.string.setDefaultSimDialog_call) else stringResource(com.f19.l10n.R.string.setDefaultSimDialog_choose),
                                color =if (fromCall) Color.White else Color.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SimRadioOptionItem(
    simInfo: SIMInfo,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .noRippleClickable { onClick() }
    ) {
        Row(
            Modifier.padding(start = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = if (simInfo.id + 1 == 1) painterResource(id = com.f19.designsystem.R.drawable.ic_set_sim1)
                else painterResource(id = com.f19.designsystem.R.drawable.ic_set_sim2),
                contentDescription = "",
                modifier = Modifier.size(24.dp),
                tint = Color.Unspecified
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = stringResource(com.f19.l10n.R.string.setDefaultSimDialog_sim, simInfo.id + 1),
                style = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight(600)
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = Color(0xFF24A85D),
                    unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            )
            Text(
                text = if (simInfo.phoneNumber.isNotBlank()) {
                    context.formatPhoneToE164(simInfo.phoneNumber)
                } else {
                    stringResource(com.f19.l10n.R.string.setDefaultSimDialog_unknown)
                },
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight(500)
                ),
                color = if (simInfo.phoneNumber.isNotBlank()) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                },
                modifier = Modifier.weight(1f)
            )
            Text(
                text = simInfo.label,
                style = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight(400)
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )

        }
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    }
}

@Composable
internal fun NoSimOptionItem(
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .noRippleClickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = Color(0xFF24A85D),
                unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = stringResource(com.f19.l10n.R.string.setDefaultSimDialog_noSimSelected),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight(500)
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )


    }
}