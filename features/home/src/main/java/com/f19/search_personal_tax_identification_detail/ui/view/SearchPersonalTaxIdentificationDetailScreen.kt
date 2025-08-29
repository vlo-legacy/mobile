package com.f19.search_personal_tax_identification_detail.ui.view


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.call.extensions.openOnGoogleSearch
import com.f19.call.extensions.shareNativeModel
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.appbar.TopBarCustom
import com.f19.designsystem.components.card.InfoListCard
import com.f19.designsystem.components.card.InfoListItem
import com.f19.resource.R
import com.f19.search_personal_tax_identification_detail.ui.viewmodel.SearchPersonalTaxIdentificationDetailViewModel
import fzPoppins
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.f19.l10n.R as L10n

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchPersonalTaxIdentificationDetailScreen(
    navController: NavController,
    viewModel: SearchPersonalTaxIdentificationDetailViewModel,
    taxId: String?,
    snackbarViewModel: AppSnackbarViewModel,
) {
    val context = LocalContext.current

    val scrollState = rememberScrollState()
    val uiState by viewModel.state.collectAsState()

    LaunchedEffect(taxId) {
        viewModel.init(taxId)
    }

    val successMessage by remember {
        derivedStateOf {
            uiState.successMessage?.takeIf { it.isNotEmpty() }
        }
    }

    val errorMessage by remember {
        derivedStateOf {
            uiState.errorMessage?.takeIf { it.isNotEmpty() }
        }
    }

    LaunchedEffect(key1 = successMessage) {
        successMessage?.let { success ->
            snackbarViewModel.showSuccess(
                message = success,
            )
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(key1 = errorMessage) {
        errorMessage?.let { errMsg ->
            snackbarViewModel.showError(
                message = errMsg,
            )
            viewModel.clearMessage()
        }
    }

    // Sử dụng dữ liệu từ API nếu có, nếu không thì dùng dữ liệu truyền vào
    val displayTaxInfo = uiState.taxInfo

    Scaffold(
        topBar = {
            TopBarCustom(
                title = "Chi tiết MST cá nhân",
                titleStyle = TextStyle(
                    fontSize = 18.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF333333),
                    letterSpacing = 0.25.sp,
                ),
                iconColor = Color.Black,
                iconPainter = painterResource(id = R.drawable.ic_back),
                iconContentDescription = "Quay lại",
                onIconClick = { navController.navigateUp() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .fillMaxSize()
                .background(Color.White)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.size(18.dp))
            Icon(
                painter = painterResource(id = R.drawable.ic_call_test),
                contentDescription = null,
                modifier = Modifier.size(96.dp),
                tint = Color.Gray,
            )
            Spacer(modifier = Modifier.size(16.dp))

            Text(
                text = displayTaxInfo?.fullName ?: "...",
                style = TextStyle(
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(700),
                    color = Color(0xFF131313),
                    textAlign = TextAlign.Center,
                )
            )

            Spacer(modifier = Modifier.size(24.dp))
            InfoListCard(
                items = listOf(
                    InfoListItem("Mã số thuế", displayTaxInfo?.taxNumber ?: "..."),
                    InfoListItem("Tên người nộp thuế", displayTaxInfo?.fullName ?: "..."),
                    InfoListItem("Cơ quan thuế", displayTaxInfo?.taxOffice ?: "..."),
                    InfoListItem("Số CMT/Thẻ căn cước", displayTaxInfo?.identityNumber ?: "..."),
                    InfoListItem("Ngày sinh", displayTaxInfo?.birthDate?.let { formatDate(it) } ?: "..."),
                    InfoListItem("Giới tính", displayTaxInfo?.gender?.let { formatGender(it) } ?: "..."),
                    InfoListItem("Địa chỉ", displayTaxInfo?.address ?: "..."),
                    InfoListItem("Email liên hệ", displayTaxInfo?.contactEmail ?: "..."),
                    InfoListItem("Số điện thoại", displayTaxInfo?.contactPhone ?: "..."),
                    InfoListItem("Địa chỉ đăng ký", displayTaxInfo?.registeredAddress ?: "..."),
                    InfoListItem("Trạng thái", displayTaxInfo?.status?.let { formatStatus(it) } ?: "..."),
                    InfoListItem("Ngày tạo", displayTaxInfo?.createdAt?.let { formatDateTime(it) } ?: "..."),
                    InfoListItem("Ngày cập nhật", displayTaxInfo?.updatedAt?.let { formatDateTime(it) } ?: "..."),
                ),
                titleTextStyle = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959),
                ),
                valueTextStyle = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF131313),
                )
            )
            Spacer(Modifier.size(8.dp))

            // Card 3: Hành động
            InfoListCard(
                items = listOf(
                    InfoListItem(
                        title = "Tìm kiếm trên web",
                        leadingIcon = painterResource(id = R.drawable.ic_web_search),
                        trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                        onClick = {
                            context.openOnGoogleSearch(
                                queryString = displayTaxInfo?.taxNumber ?: ""
                            )
                        }
                    ),
                    InfoListItem(
                        title = "Chia sẻ mã số thuế",
                        leadingIcon = painterResource(id = R.drawable.ic_share),
                        trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                        onClick = {
                            context.shareNativeModel(
                                body = context.getString(
                                    L10n.string.personalTaxIdentification_shareTaxIdentification_body,
                                    displayTaxInfo?.fullName ?: "",
                                    displayTaxInfo?.taxNumber ?: ""
                                ),
                                title = context.getString(L10n.string.taxIdentification_shareTaxIdentification_title)
                            )
                        }
                    )
                ),
                titleTextStyle = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF131313),
                    textAlign = TextAlign.Center,
                )
            )
            Spacer(Modifier.size(40.dp))
        }
    }
}

private fun formatDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val date = inputFormat.parse(dateString)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        dateString
    }
}

private fun formatDateTime(dateTimeString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val date = inputFormat.parse(dateTimeString)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        dateTimeString
    }
}

private fun formatGender(gender: Int): String {
    return when (gender) {
        1 -> "Nam"
        2 -> "Nữ"
        else -> "Không xác định"
    }
}

private fun formatStatus(status: String): String {
    return when (status.uppercase()) {
        "ACTIVE" -> "Đang hoạt động"
        "INACTIVE" -> "Không hoạt động"
        "SUSPENDED" -> "Tạm ngưng"
        else -> status
    }
}