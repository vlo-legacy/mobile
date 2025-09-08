package com.f19.general_setting.detail_black_list_account_number.ui.view

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.f19.designsystem.components.encode.decodeUrl
import com.f19.designsystem.components.rememberState
import com.f19.designsystem.constants.AppConstants.BackEndProfileAvaUrl
import com.f19.general_setting.black_list_account_number.ui.view.ConfirmDeleteBlacklistBankDialog
import com.f19.general_setting.detail_black_list_account_number.ui.event.DetailBlackListEvent
import com.f19.general_setting.detail_black_list_account_number.ui.viewmodel.DetailBlackListViewModel
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailBlackListScreen(
    navController: NavController,
    viewModel: DetailBlackListViewModel = hiltViewModel(),
    id: String,
    bankName: String,
    countryName: String,
    accountName: String,
    accountNumber: String,
    bankCode: String,
    bankImageUrl: String,
) {
    val context = LocalContext.current
    val (isShowConfirmDeleteDialog, setShowConfirmDeleteDialog) = rememberState { false }


    if (isShowConfirmDeleteDialog)
        ConfirmDeleteBlacklistBankDialog(
            onDismiss = { setShowConfirmDeleteDialog(false) },
            onConfirm = {
                viewModel.onEvent(DetailBlackListEvent.OnDeleteClick(id, navController))
                setShowConfirmDeleteDialog(false)
            }
        )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.dbl_title_app),
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333)
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF333333)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Avatar + Name
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar placeholder
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFE0F2F1),
                    modifier = Modifier
                        .size(96.dp)
                        .border(
                            width = 1.dp,
                            color = Color(0x1A000000),
                            shape = RoundedCornerShape(size = 1000.dp)
                        )
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data("$BackEndProfileAvaUrl${decodeUrl(bankImageUrl)}")
                            .crossfade(true)
                            .build(),
                        contentDescription = "Ngân hàng",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = accountName,
                    style = TextStyle(
                        fontSize = 20.sp,
                        lineHeight = 26.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(700),
                        color = Color(0xFF131313),
                        textAlign = TextAlign.Center,
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ActionItem(
                    icon = R.drawable.ic_edit_2,
                    label = stringResource(id = com.f19.l10n.R.string.dbl_edit),
                    color = Color.Black,
                ) {
                    viewModel.onEvent(
                        DetailBlackListEvent.OnEditClick(
                            id,
                            bankCode,
                            accountName,
                            accountNumber,
                            navController
                        )
                    )
                }

                ActionItem(
                    icon = R.drawable.ic_remove,
                    label = stringResource(id = com.f19.l10n.R.string.dbl_remove),
                    color = Color.Red
                ) {
                    setShowConfirmDeleteDialog(true)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Info box
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
                elevation = CardDefaults.cardElevation(0.dp),
                modifier = Modifier
                    .border(
                        width = 1.dp,
                        color = Color(0x1A000000),
                        shape = RoundedCornerShape(size = 20.dp)
                    )
                    .fillMaxWidth()
                    .background(
                        color = Color(0xFFFFFFFF),
                        shape = RoundedCornerShape(size = 20.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    InfoRow(
                        stringResource(id = com.f19.l10n.R.string.dbl_account_holder),
                        accountName
                    )
                    InfoRow(stringResource(id = com.f19.l10n.R.string.dbl_bank), bankName)
                    InfoRow(
                        stringResource(id = com.f19.l10n.R.string.dbl_bank_number),
                        accountNumber
                    )
                    InfoRow(stringResource(id = com.f19.l10n.R.string.dbl_nation), countryName)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
                elevation = CardDefaults.cardElevation(0.dp),
                modifier = Modifier
                    .border(
                        width = 1.dp,
                        color = Color(0x1A000000),
                        shape = RoundedCornerShape(size = 20.dp)
                    )
                    .fillMaxWidth()
                    .background(
                        color = Color(0xFFFFFFFF),
                        shape = RoundedCornerShape(size = 20.dp)
                    )
                    .padding(start = 0.dp, top = 0.dp, end = 0.dp, bottom = 0.dp)
            ) {
                Column {
                    // Tìm kiếm trên web
                    SettingItem(
                        iconLeft = R.drawable.ic_search_2,
                        iconRight = R.drawable.ic_arrow_right,
                        onClick = {
                            viewModel.onEvent(DetailBlackListEvent.OnWebSearchClick)
                            val searchQuery = "https://www.google.com/search?q=${accountNumber}"
                            val intent = Intent(Intent.ACTION_VIEW, searchQuery.toUri())
                            context.startActivity(intent)
                        },
                        title = stringResource(id = com.f19.l10n.R.string.dbl_search_in_web)
                    )
                    // Chia sẻ
                    SettingItem(
                        iconLeft = R.drawable.ic_share_2,
                        iconRight = R.drawable.ic_arrow_right,
                        onClick = {
                            viewModel.onEvent(DetailBlackListEvent.OnShareClick)
                            val shareIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Số tài khoản: $accountNumber - chủ tài khoản: $accountName"
                                )
                                type = "text/plain"
                            }
                            context.startActivity(
                                Intent.createChooser(
                                    shareIntent,
                                    "Chia sẻ số tài khoản"
                                )
                            )
                        },
                        title = stringResource(id = com.f19.l10n.R.string.dbl_share_number_bank)
                    )
                }
            }
        }
    }
}

@Composable
fun ActionItem(
    icon: Int,
    label: String,
    color: Color,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = Color(0x1A000000),
                    shape = RoundedCornerShape(size = 1000.dp)
                )
                .padding(0.5.dp)
                .width(56.dp)
                .height(56.dp)
                .background(
                    color = Color(0xFFFFFFFF),
                    shape = RoundedCornerShape(size = 1000.dp)
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = label,
                modifier = Modifier.size(24.dp),
                tint = color
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = label,
            style = TextStyle(
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF595959),
                textAlign = TextAlign.Center
            )
        )
    }
}

@Composable
fun InfoRow(title: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 16.dp)) {
        Text(
            text = title,
            style = TextStyle(
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0xFF595959),
            )
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0xFF131313),
            )
        )
    }
}

@Composable
fun SettingItem(
    title: String,
    iconLeft: Int,
    iconRight: Int,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(all = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = iconLeft),
            contentDescription = "Icon",
            modifier = Modifier.size(20.dp),
            tint = Color.Black
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight.W400,
                color = Color(0xFF131313)
            )
        )

        Icon(
            painter = painterResource(id = iconRight),
            contentDescription = "Icon",
            modifier = Modifier.size(14.dp),
            tint = Color.Black
        )
    }
}