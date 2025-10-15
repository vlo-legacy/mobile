package com.f19.report_phone_log.ui.view


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import com.f19.report_phone_log.ui.viewmodel.ReportPhoneLogScreenViewModel
import com.f19.resource.R
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import fzPoppins
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.designsystem.components.badge.NumberBadge
import com.f19.report_phone_log.ui.state.Seg
import com.f19.model.enum.AnnoyanceCode
import com.f19.model.enum.ReportType
import com.f19.model.response.PhoneReportItem
import com.f19.model.response.PhoneReportItemDomainEntity
import com.f19.report_phone.ui.event.ReportPhoneEvent
import java.text.SimpleDateFormat
import java.util.*

// Extension functions để convert string sang enum
fun String.toAnnoyanceCode(): AnnoyanceCode {
    return when (this) {
        "not_desired" -> AnnoyanceCode.NOT_DESIRED
        "tired" -> AnnoyanceCode.TIRED
        "annoying" -> AnnoyanceCode.ANNOYING
        "extremely_upset" -> AnnoyanceCode.EXTREMELY_UPSET
        else -> AnnoyanceCode.NOT_DESIRED
    }
}

fun String.toReportType(): ReportType {
    return when (this) {
        "advertising" -> ReportType.ADVERTISING
        "scam" -> ReportType.SCAM
        "spam" -> ReportType.SPAM
        else -> ReportType.SCAM
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportPhoneLogScreen(
    phoneNumber: String,
    onBackPressed: () -> Unit,

) {
    LocalBottomNavigationVisibility.current.value = false

    val viewModel = hiltViewModel<ReportPhoneLogScreenViewModel>()
    val state by viewModel.state.collectAsState()
    val selectedSeg = state.segFilter

    val emotions = listOf(
        "Không mong muốn" to R.drawable.ic_spam_lv1,
        "Mệt mỏi" to R.drawable.ic_spam_lv2,
        "Phiền phức" to R.drawable.ic_spam_lv3,
        "Khó chịu vô cùng" to R.drawable.ic_spam_lv4
    )

    val disturbanceTypes = listOf(
        "Quảng Cáo" to R.drawable.ic_lightning,
        "Lừa đảo" to R.drawable.ic_forbidden,
        "Nháy máy" to R.drawable.ic_phone_call
    )

    LaunchedEffect(phoneNumber) {
        if (phoneNumber.isNotEmpty()) {
            viewModel.setPhone(phoneNumber)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_back),
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)){
            Column (){
                Text(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    text = "Danh sách báo cáo",
                    style = TextStyle(
                        fontSize = 28.sp,
                        lineHeight = 36.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(700),
                        color = Color(0xFF131313),

                        )
                )
                Spacer(modifier = Modifier.height(7.dp))
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Seg.ALL_REPORT to Pair(state.reports.size, "Tất cả báo cáo"),
                        Seg.MY_REPORT to Pair(if(state.myReport!=null) 1 else 0, "Báo cáo của tôi"),
                    ).forEach { (seg, pair) ->
                        val (number, label) = pair
                        val isSelected = seg == selectedSeg

                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.onSegmentChange(seg) },
                            label = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        label,
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = if(isSelected)Color(0xFFFFFFFF)else Color.Black,

                                            )
                                    )
                                    NumberBadge(
                                        number = number,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight(500),
                                        contentColor = Color(0xFFFFFFFF),
                                        backgroundColor = if(isSelected)Color(0xFF6BC090)else Color(0xFFE23744),
                                    )
                                }
                            },
                            shape = RoundedCornerShape(100.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) Color(0xFF24A85D) else Color.Transparent
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF24A85D),
                                containerColor = Color(0xFFEFEFEF),
                                disabledContainerColor = Color.Transparent,
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (selectedSeg) {
                    Seg.ALL_REPORT -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(state.reports) { report ->
                                ReportItemRow(
                                    report = report,
                                    emotions = emotions,
                                    disturbanceTypes = disturbanceTypes
                                )
                            }
                        }
                    }
                    Seg.MY_REPORT -> {
                        state.myReport?.let { report ->
                            ReportItemRow(
                                report = report,
                                emotions = emotions,
                                disturbanceTypes = disturbanceTypes
                            )
                        }
                    }
                }
            }
        }
    }

}

@Composable
fun ReportItemRow(
    report: PhoneReportItemDomainEntity,
    emotions: List<Pair<String, Int>>,
    disturbanceTypes: List<Pair<String, Int>>
) {
    val emotionIcon = when (report.annoyanceCode.toAnnoyanceCode()) {
        AnnoyanceCode.NOT_DESIRED -> R.drawable.ic_spam_lv1
        AnnoyanceCode.TIRED -> R.drawable.ic_spam_lv2
        AnnoyanceCode.ANNOYING -> R.drawable.ic_spam_lv3
        AnnoyanceCode.EXTREMELY_UPSET -> R.drawable.ic_spam_lv4
        null -> emotions[0].second
    }


    val disturbanceText = when (report.reportType?.toReportType()) {
        ReportType.ADVERTISING -> "Quảng Cáo"
        ReportType.SCAM -> "Lừa đảo"
        ReportType.SPAM -> "Nháy máy"
        null ->  "Quảng Cáo"
    }

    val emotionText = when (report.annoyanceCode?.toAnnoyanceCode()) {
        AnnoyanceCode.NOT_DESIRED -> "Không mong muốn"
        AnnoyanceCode.TIRED -> "Mệt mỏi"
        AnnoyanceCode.ANNOYING -> "Phiền phức"
        AnnoyanceCode.EXTREMELY_UPSET -> "Khó chịu vô cùng"
        null -> "Không mong muốn"
    }

    val timeAgo = getTimeAgo(report.createdAt.toString())

    Row(
        modifier = Modifier.padding(vertical = 16.dp, horizontal = 20.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Avatar với emoji overlay
        Box {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0E0E0)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_person),
                    contentDescription = null,
                    contentScale = ContentScale.Fit
                )
            }
            Image(
                painter = painterResource(id = emotionIcon),
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp).align(Alignment.BottomCenter).offset(y = 10.dp),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Content
        Column(
            modifier = Modifier.weight(1f)
        ) {
            // User name
            Text(
                text = report.suggestName ?: "Người dùng",
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF131313),

                    )
            )
            Spacer(modifier = Modifier.height(4.dp))
            // Description
            Text(
                text = "$disturbanceText • $emotionText",
                style = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959),

                    )
            )
            Spacer(modifier = Modifier.width(8.dp))
            // Additional content if available
            report.description?.let { desc ->
                if (desc.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = desc,
                        style = TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF131313),

                            )
                    )
                }
            }
        }

        // Timestamp
        Text(
            text = timeAgo,
            style = TextStyle(
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = if (timeAgo == "Vừa xong") Color(0xFF24A85D) else Color(0xFF969696)
            )
        )
    }
}

fun getTimeAgo(createdAt: String): String {
    return try {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault())
        dateFormat.timeZone = TimeZone.getTimeZone("UTC")
        val createdDate = dateFormat.parse(createdAt)
        val now = Date()
        
        val diffInMillis = now.time - createdDate.time
        val diffInMinutes = diffInMillis / (1000 * 60)
        val diffInHours = diffInMinutes / 60
        val diffInDays = diffInHours / 24

        when {
            diffInMinutes < 1 -> "Vừa xong"
            diffInMinutes < 60 -> "${diffInMinutes} phút trước"
            diffInHours < 24 -> "${diffInHours} giờ trước"
            diffInDays < 7 -> "${diffInDays} ngày trước"
            else -> {
                val displayFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                displayFormat.format(createdDate)
            }
        }
    } catch (e: Exception) {
        "Vừa xong"
    }
}