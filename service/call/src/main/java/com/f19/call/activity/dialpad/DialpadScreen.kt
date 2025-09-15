package com.f19.call.activity.dialpad

import androidx.compose.foundation.background
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.res.stringResource
import com.f19.call.activity.dialpad.widget.DialPad
import com.f19.call.activity.dialpad.widget.DialerContactCard
import com.f19.designsystem.components.dialog.SimSelectionDialog
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialpadScreen(
    viewModel: DialpadScreenViewModel,
    onBackToHome: () -> Unit = {},
    onViewProfile: (phoneNumber: String, contactId: String) -> Unit = { _, _ -> },
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Bàn phím quay số",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333),
                            letterSpacing = 0.25.sp,
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onBackToHome() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)
            ) {
                if(state.matchingContacts.isNotEmpty())Text(
                    text = "DANH BẠ",
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(600),
                        color = Color(0xFF606060),

                        )
                )

                Spacer(modifier = Modifier.height(17.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(17.dp),
                ) {
                    items(state.matchingContacts, key = { it.id }) { log ->
                        DialerContactCard(
                            log,
                            query = state.searchPhoneNumber,
                            onCall = {
                                viewModel.callHandle(log.phoneNumbers[0].value)
                            },
                            onSelect = {
                                onViewProfile(log.phoneNumbers[0].value, log.contactId.toString())
                            }
                        )
                    }
                }
            }

            Surface(
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(color = Color.White)
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                DialPad(
                    current = state.searchPhoneNumber,
                    onKeyPress = { digit ->
                        // Legacy callback - không sử dụng khi có onTextChange
                    },
                    onDelete = {
                        // Legacy callback - không sử dụng khi có onTextChange
                    },
                    onCall = {
                        viewModel.callHandle(state.searchPhoneNumber)
                    },
                    onAddContact = {

                    },
                    onTextChange = { newText ->
                        viewModel.updateSearchPhoneNumber(newText)
                    }
                )
            }
        }

        if (state.showSelectSim == true) {
            SimSelectionDialog(
                simAccounts = state.simAccounts,
                phoneNumber = state.phoneCall,
                currentDefaultSim = 0,
                onDismiss = { viewModel.onDialogDismiss() },
                onConfirm = { sim, setDefault ->
                    viewModel.onSimChosen(sim, setDefault, state.phoneCall)
                }
            )
        }
    }
}