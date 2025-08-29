package com.f19.diler_screen.ui.view.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.resource.R

@Composable
fun SimSelector(
    onSim1Click: () -> Unit,
    onSim2Click: () -> Unit
) {
    Row(
        modifier = Modifier
            .height(70.dp)
            .width(200.dp)
            .clip(RoundedCornerShape(50.dp))
            .background(Color(0xFF24A85D)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // SIM 1
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            color = Color.Transparent,
            onClick = { onSim1Click() }
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_button_call_sim1), // icon số 2
                    contentDescription = null,
                    tint = Color.Unspecified
                )
            }
        }

        // Dải phân cách ở giữa
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(Color(0xFF50b97d)) // màu tối hơn 1 chút hoặc trắng 20%
        )

        // SIM 2
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            color = Color.Transparent,
            onClick = { onSim2Click() }
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_button_call_sim2), // icon số 2
                    contentDescription = null,
                    tint = Color.Unspecified
                )
            }
        }
    }
}
