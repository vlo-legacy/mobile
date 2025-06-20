package com.f19.general_setting.list_block.ui.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.TabRowDefaults.Divider
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.designsystem.constants.DeviceUtils
import com.f19.general_setting.block_manage.ui.view.widget.CustomIOSSwitch
import com.f19.general_setting.block_manage.ui.viewmodel.BlockManageViewModel
import com.f19.resource.R

@Composable
fun ListBlockScreen(
    navController: NavController,
    viewModel: BlockManageViewModel
) {
    val state by viewModel.state.collectAsState()
    var blockUnknown by remember { mutableStateOf(false) }
    var blockForeign by remember { mutableStateOf(false) }

    // Danh sách dữ liệu mẫu dựa trên hình ảnh
    val blockedNumbers = listOf(
        BlockedNumber("0226681293", "01/05/2025", isBlocked = true),
        BlockedNumber("0226681292", "01/05/2025", isBlocked = true),
        BlockedNumber("0226681291", "01/05/2025", isBlocked = true),
        BlockedNumber("092216309", "01/05/2025", isBlocked = true, label = "CSKH Viettel"),
        BlockedNumber("092216309 (2)", "01/05/2025", isBlocked = true, label = "CSKH Viettel"),
        BlockedNumber("092216309", "01/05/2025", isBlocked = true, label = "Spa Liên Hương"),
        BlockedNumber("+8426681291", "01/05/2025", isBlocked = true)
    )

    val serialNumbers = listOf(
        BlockedNumber("0226681293", "01/05/2025", isSerial = true),
        BlockedNumber("092216309", "01/05/2025", isSerial = true, label = "CSKH Viettel")
    )

    val countryCodes = listOf(
        BlockedNumber("+84", "01/05/2025", isCountryCode = true),
        BlockedNumber("+8426681291", "01/05/2025", isCountryCode = true)
    )

    // State cho tab được chọn
    var selectedTab by remember { mutableStateOf("Các số bị chặn") }
    val tabs = listOf("Các số bị chặn", "Các số seri bị chặn", "Các mã quốc gia")

    // Lọc danh sách dựa trên tab được chọn
    val currentList = when (selectedTab) {
        "Các số bị chặn" -> blockedNumbers
        "Các số serin bị chặn" -> serialNumbers
        "Các mã quốc gia" -> countryCodes
        else -> blockedNumbers
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFFFF))
    ) {
        Spacer(modifier = Modifier.height(DeviceUtils.statusBarHeight() + 11.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFFFFFF))
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFFFFF))
                    .padding(horizontal = 8.dp)
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { navController.popBackStack() },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.arrow_back),
                        contentDescription = "Back",
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Quản lý danh sách chặn",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF333333),
                        letterSpacing = 0.25.sp,
                    )
                )
            }
        }

        // Tab bar (FilterChip)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            tabs.forEach { tab ->
                val isSelected = selectedTab == tab
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedTab = tab },
                    label = {
                        Text(
                            text = tab,
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight(400),
                                color = if (isSelected) Color.White else Color.Black ,
                                letterSpacing = 0.25.sp,
                            )
                        )
                    },
                    shape = RoundedCornerShape(100.dp),
                    border = BorderStroke(
                        1.dp,
                        Color.Transparent
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF24A85D),
                        containerColor = Color(0xFFE0E0E0),
                        disabledContainerColor = Color.Transparent,
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Danh sách số bị chặn
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            items(currentList) { number ->
                BlockedNumberItem(
                    number = number,
                    onClick = { /* Xử lý khi click vào số */ }
                )
                if (number != currentList.last()) {
                    Divider(
                        color = Color(0xFFF5F5F5),
                        thickness = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// Dữ liệu mẫu cho số bị chặn
data class BlockedNumber(
    val number: String,
    val date: String,
    val isBlocked: Boolean = false,
    val isSerial: Boolean = false,
    val isCountryCode: Boolean = false,
    val label: String? = null
)

@Composable
fun BlockedNumberItem(
    number: BlockedNumber,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
            ) {
                Text(
                    text = number.label ?: number.number,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight(500),
                        color = if (number.isBlocked) Color(0xFFE23744) else Color.Black
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row {
                    Text(
                        text = number.number,
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight(400),
                            color = Color(0x66000000)
                        )
                    )
                    Text(
                        text = "・ ",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight(400),
                            color = Color(0x66000000)
                        )
                    )
                    Text(
                        text = number.date,
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight(400),
                            color = Color(0x66000000)
                        )
                    )
                }
            }
            Row(
                modifier = Modifier
                    .clickable { onClick() }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_unblock), // Giả sử icon chặn
                    contentDescription = "Blocked",
                    modifier = Modifier.size(10.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Bỏ chặn",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF595959)
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Divider(
            color = Color(0xFFF5F5F5),
            thickness = 1.dp,
            modifier = Modifier
                .fillMaxWidth()
        )
    }
}