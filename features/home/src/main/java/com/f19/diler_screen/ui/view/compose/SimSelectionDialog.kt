package com.f19.diler_screen.ui.view.compose

import androidx.benchmark.perfetto.ExperimentalPerfettoCaptureApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.AlertDialog
import androidx.compose.material.Checkbox
import androidx.compose.material.RadioButton
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.call.model.SIMAccount
import com.f19.call.model.SIMInfo
import fzPoppins

@OptIn(ExperimentalPerfettoCaptureApi::class)
@Composable
fun SimSelectionDialog(
    simAccounts: List<SIMInfo>,
    phoneNumber: String,
    currentDefaultSim: Int,
    onDismiss: () -> Unit,
    onConfirm: (chosenSim: Int, setDefault: Boolean) -> Unit
) {
    // Local state cho radio và checkbox
    var selectedSim by remember { mutableStateOf(currentDefaultSim) }
    var setDefault by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Gọi \"$phoneNumber\" từ",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF333333),

                    )
            )
        },
        text = {
            Column {
                // Radio options
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable{ selectedSim = 0 }) {
                    RadioButton(
                        selected = selectedSim == 0,
                        onClick = { selectedSim = 0 }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("SIM 1")
                        Text("${simAccounts[0].label} · SIM 1")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable{ selectedSim = 1 }) {
                    RadioButton(
                        selected = selectedSim == 1,
                        onClick = { selectedSim = 1 }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("SIM 2")
                        Text("${simAccounts[1].label} · SIM 2")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Checkbox “Đặt SIM mặc định”
                Row(verticalAlignment = Alignment.CenterVertically,) {
                    Checkbox(
                        checked = setDefault,
                        onCheckedChange = { setDefault = it }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Đặt SIM mặc định")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(selectedSim, setDefault)
                    onDismiss()
                }
            ) {
                Text("Gọi")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
