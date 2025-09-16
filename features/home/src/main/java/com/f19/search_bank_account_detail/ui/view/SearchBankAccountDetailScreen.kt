package com.f19.search_bank_account_detail.ui.view


import android.content.Intent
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.navigation.NavController
import coil3.Uri
import com.f19.call.extensions.openOnGoogleSearch
import com.f19.call.extensions.shareNativeModel
import com.f19.designsystem.components.appbar.TopBarCustom
import com.f19.designsystem.components.card.InfoListCard
import com.f19.designsystem.components.card.InfoListItem
import com.f19.model.response.BankAccountInfo
import com.f19.model.response.SearchBankAccountDomainEntity
import com.f19.resource.R
import com.f19.search_bank_account_detail.ui.viewmodel.SearchBankAccountDetailScreenViewModel
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBankAccountDetailScreen(
    navController: NavController,
    viewModel: SearchBankAccountDetailScreenViewModel,
    bankAccountInfo: SearchBankAccountDomainEntity.BankAccountInfoDomainEntity?
) {
    val context = LocalContext.current

    LaunchedEffect(bankAccountInfo) {
        viewModel.init(bankAccountInfo)
    }

    val uiState by viewModel.state.collectAsState()
    val scrollState = rememberScrollState()
    Scaffold(
        topBar = {
            TopBarCustom(
                title = "Chi tiết tài khoản ngân hàng",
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
                text = bankAccountInfo?.name ?: "...",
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
                    InfoListItem("Chủ tài khoản", bankAccountInfo?.name ?: "..."),
                    InfoListItem("Ngân hàng", bankAccountInfo?.bank_name ?: "..."),
                    InfoListItem("Mã ngân hàng", bankAccountInfo?.bank_code ?: "..."),
                    InfoListItem("Số Tài khoản", bankAccountInfo?.number ?: "..."),
                    InfoListItem("Swift Code", bankAccountInfo?.bank_swift_code ?: "..."),
                    InfoListItem("Loại tài khoản", bankAccountInfo?.type?.toString() ?: "...")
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

            // Card 2: Báo cáo
            InfoListCard(
                items = listOf(
                    InfoListItem(
                        title = "Báo cáo",
                        value = "0 lượt báo cáo",
                        trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                        onClick = { /* xử lý click */ }
                    )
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
                    fontWeight = FontWeight(500),
                    color = Color(0xFF131313),

                    )
            )

            Spacer(Modifier.size(8.dp))

            // Card 3: Hành động
            InfoListCard(
                items = listOf(
                    InfoListItem(
                        title = stringResource(id = com.f19.l10n.R.string.dbl_search_in_web),
                        leadingIcon = painterResource(id = R.drawable.ic_web_search),
                        trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                        onClick = {
                            context.openOnGoogleSearch(bankAccountInfo?.number ?: "")
                        }
                    ),
                    InfoListItem(
                        title = stringResource(id = com.f19.l10n.R.string.dbl_share_number_bank),
                        leadingIcon = painterResource(id = R.drawable.ic_share),
                        trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                        onClick = {
                            context.shareNativeModel(
                                title = "Chia sẻ số tài khoản ngân hàng",
                                body = "Số tài khoản: ${bankAccountInfo?.number} - chủ tài khoản: ${bankAccountInfo?.name}"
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