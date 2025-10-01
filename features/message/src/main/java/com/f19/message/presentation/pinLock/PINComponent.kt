package com.f19.message.presentation.pinLock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.designsystem.components.MaxSizeBox
import com.f19.designsystem.components.MaxWidthColumn
import com.f19.designsystem.components.MaxWidthRow
import com.f19.resource.R

@Composable
internal fun PINDigits(pinEntered: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..PINConstants.PIN_LENGTH) {
            Spacer(
                modifier = Modifier
                    .size(18.dp)
                    .drawWithCache {
                        onDrawBehind {
                            drawCircle(
                                color = if (i <= pinEntered.length) Color(0xFF24A85D) else Color(0xFFAEAEB2),
                                style = if (i <= pinEntered.length) Fill
                                else Stroke(width = 1.dp.toPx())
                            )
                        }
                    }
            )
        }
    }
}

@Composable
internal fun KeyPad(enableBiometric: Boolean, onDigitPressed: (String) -> Unit, onDeletePress: () -> Unit, onBiometricPress: () -> Unit) {
    MaxWidthColumn(
        modifier = Modifier
            .padding(horizontal = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        // Row 1: 1, 2, 3
        MaxWidthRow(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NumberButton(number = "1", onClick = { onDigitPressed("1") })
            NumberButton(number = "2", onClick = { onDigitPressed("2") })
            NumberButton(number = "3", onClick = { onDigitPressed("3") })
        }

        // Row 2: 4, 5, 6
        MaxWidthRow(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NumberButton(number = "4", onClick = { onDigitPressed("4") })
            NumberButton(number = "5", onClick = { onDigitPressed("5") })
            NumberButton(number = "6", onClick = { onDigitPressed("6") })
        }

        // Row 3: 7, 8, 9
        MaxWidthRow(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NumberButton(number = "7", onClick = { onDigitPressed("7") })
            NumberButton(number = "8", onClick = { onDigitPressed("8") })
            NumberButton(number = "9", onClick = { onDigitPressed("9") })
        }

        // Row 4: Biometric/Empty, 0, Delete
        MaxWidthRow(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (enableBiometric) {
                Card(
                    modifier = Modifier
                        .size(64.dp),
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    onClick = onBiometricPress,
                ) {
                    MaxSizeBox(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_fingerprint),
                            contentDescription = null,
                            tint = Color(0xFF313131),
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Color.Transparent, CircleShape)
                )
            }

            NumberButton(number = "0", onClick = { onDigitPressed("0") })

            DeleteButton(onClick = onDeletePress)
        }
    }
}

@Composable
internal fun NumberButton(
    number: String,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .size(64.dp),
        shape = CircleShape,
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        onClick = onClick
    ) {
        MaxSizeBox(contentAlignment = Alignment.Center) {
            Text(
                text = number,
                color = Color(0xFF313131),
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 32.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun DeleteButton(
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .size(64.dp),
        shape = CircleShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp),
        onClick = onClick,
    ) {
        MaxSizeBox(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_keypad_delete),
                contentDescription = "Delete",
                tint = Color(0xFF313131),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}