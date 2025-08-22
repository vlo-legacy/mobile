package com.f19.general_setting.contact_request_detail.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.designsystem.components.loadingcard.LoadingCard
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.general_setting.contact_request_detail.ui.event.ContactRequestDetailEvent
import com.f19.general_setting.contact_request_detail.ui.view.widget.InfoHintCard
import com.f19.general_setting.contact_request_detail.ui.view.widget.RequestItem
import com.f19.general_setting.contact_request_detail.ui.viewmodel.ContactRequestDetailViewModel
import fzPoppins
import com.f19.resource.R
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactRequestDetailScreen(
    navController: NavController,
    viewModel: ContactRequestDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LoadingOverlay(isLoading = state.isLoading, title = "Loading ...") {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Yêu cầu liên lạc",
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF333333),
                                letterSpacing = 0.25.sp,
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
            },
            containerColor = Color.White
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.size(8.dp))
                InfoHintCard(
                    iconRes = R.drawable.ic_help_circle,
                    text = "Danh sách những người yêu cầu trao đổi thông tin liên hệ với bạn."
                )
                if(state.contactRequestResponse!=null){
                    Spacer(modifier = Modifier.height(24.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(state.contactRequestResponse!!.content) { contactRequest ->
                            RequestItem(
                                contactRequest = contactRequest,
                                onAccept = {
                                    viewModel.onEvent(ContactRequestDetailEvent.AcceptContactRequest(contactRequest.id))
                                },
                                onDecline = {
                                    viewModel.onEvent(ContactRequestDetailEvent.RejectContactRequest(contactRequest.id))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}