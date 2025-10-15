package com.f19.diler_screen.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.BottomSheetScaffold
import androidx.compose.material.BottomSheetValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.FloatingActionButtonDefaults
import androidx.compose.material.rememberBottomSheetScaffoldState
import androidx.compose.material.rememberBottomSheetState
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.f19.call_ui_handle.view.CallUiHandle
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.diler_screen.ui.view.compose.DialPad
import com.f19.diler_screen.ui.view.compose.DialerContactCard
import com.f19.diler_screen.ui.viewmodel.DialerScreenViewModel
import com.f19.model.ViewProfileArgs
import com.f19.resource.R
import fzPoppins
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun DialerScreen(
    onBackPressed: () -> Unit,
    navigateToAddContact: (String) -> Unit,
    navigateToViewProfile: (ViewProfileArgs) -> Unit,
) {
    LocalBottomNavigationVisibility.current.value = false

    val viewModel = hiltViewModel<DialerScreenViewModel>()
    val scope = rememberCoroutineScope()

    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberBottomSheetState(BottomSheetValue.Expanded)
    )

    var searchPhoneNumber by remember { mutableStateOf("") }
    val state by viewModel.state.collectAsState()

    LaunchedEffect(searchPhoneNumber) {
        viewModel.getMatchingContacts(searchPhoneNumber)
    }

    LaunchedEffect(scaffoldState.bottomSheetState.currentValue, searchPhoneNumber) {
        if (scaffoldState.bottomSheetState.currentValue == BottomSheetValue.Collapsed
            && searchPhoneNumber.isEmpty()
        ) {
            onBackPressed()
        }
    }

    BottomSheetScaffold(
        modifier = Modifier.fillMaxSize(),
        scaffoldState = scaffoldState,
        sheetPeekHeight = 0.dp,
        backgroundColor = Color.Transparent,
        sheetContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                verticalArrangement = Arrangement.Top
            ) {
                DialPad(
                    current = searchPhoneNumber,
                    onKeyPress = { digit ->
                        // Legacy callback - không sử dụng khi có onTextChange
                    },
                    onDelete = {
                        // Legacy callback - không sử dụng khi có onTextChange
                    },
                    onCall = {
                        viewModel.callHandle(searchPhoneNumber)
                    },
                    onAddContact = {
                        navigateToAddContact(searchPhoneNumber)
                    },
                    onTextChange = { newText ->
                        searchPhoneNumber = newText
                    }
                )
            }
        }
    ) {
        if (searchPhoneNumber.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .pointerInput(Unit) {
                        detectTapGestures { {} }
                    }
                    .clickable{
                        onBackPressed()
                    }
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                Column(modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .statusBarsPadding()
                ) {
                    Spacer(modifier = Modifier.size(5.dp))
                    Row(
                        modifier = Modifier.height(42.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBackPressed, modifier = Modifier.size(12.dp)) {
                            Image(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(12.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = stringResource(com.f19.l10n.R.string.dialerScreen_recent),
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = Color(0xFF333333),

                                letterSpacing = 0.25.sp,
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(com.f19.l10n.R.string.dialerScreen_contacts),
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
                                query = searchPhoneNumber,
                                onCall = {
                                    viewModel.callHandle(log.phoneNumbers[0].value)
                                },
                                onSelect = {
                                    navigateToViewProfile(
                                        ViewProfileArgs(
                                            log.phoneNumbers[0].value,
                                            log.contactId.toString(),
                                            false
                                        )

                                    )
                                }
                            )
                        }
                    }
                }
                FloatingActionButton(
                    onClick = {
                        scope.launch { scaffoldState.bottomSheetState.expand() }
                    },
                    shape = CircleShape,
                    backgroundColor = Color(0xff24A85D),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .size(51.dp),
                    elevation = FloatingActionButtonDefaults.elevation()
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_keyboard),
                        contentDescription = null,
                        modifier = Modifier
                            .size(width = 26.dp, height = 22.dp)
                    )
                }
            }
        }
        if (state.showCallUiHandle) {
            CallUiHandle(
                phoneNumber = state.phoneCall,
                onDismiss = { viewModel.onDialogDismiss() }
            )
        }
    }
}