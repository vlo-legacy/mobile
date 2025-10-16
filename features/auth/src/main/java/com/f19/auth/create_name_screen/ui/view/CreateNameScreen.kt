package com.f19.auth.create_name_screen.ui.view

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.f19.auth.create_name_screen.ui.event.CreateNameScreenEvent
import com.f19.auth.create_name_screen.ui.viewmodel.CreateNameViewModel
import com.f19.auth.utils.ErrorCodeConverter.getErrorMessage
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.utils.checkCallScreeningRole
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.resource.R
import fzPoppins
import com.f19.l10n.R as L10nR

@Composable
fun CreateNameScreen(
    phoneNumber: String,
    otp: String,
    flow: String,
    navigateToHomeScreen: () -> Unit,
    navigateToPermission: () -> Unit,
    onBackPressed: () -> Unit
) {
    LocalBottomNavigationVisibility.current.value = false

    val viewModel = hiltViewModel<CreateNameViewModel>()
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val focusManager = LocalFocusManager.current
    var errorMessage by remember { mutableStateOf("") }

    var hasAllPermissions by remember { mutableStateOf(false) }
    var hasCallScreeningRole by remember { mutableStateOf(false) }

    val mandatoryPermissions = remember {
        listOf(
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.WRITE_CALL_LOG,
//            Manifest.permission.READ_CONTACTS,
//            Manifest.permission.WRITE_CONTACTS,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_PHONE_NUMBERS,
        )
    }
    val checkPermissions: () -> Unit = {
        hasAllPermissions = mandatoryPermissions.all { permission ->
            ContextCompat.checkSelfPermission(
                context,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        }
        hasCallScreeningRole = checkCallScreeningRole(context)
    }

    LaunchedEffect(Unit) {
        checkPermissions()
    }

    LaunchedEffect(state.response) {
        state.response?.let{
            if(state.errorCode!=null){
                errorMessage = context.getString(getErrorMessage(state.errorCode)?: com.f19.l10n.R.string.authScreen_errorMessage_unkownError)
            }
            else{
                if(hasAllPermissions && hasCallScreeningRole){
                    navigateToHomeScreen()
                }else {
                    navigateToPermission()
                }
                viewModel.clearCreateNameData()
            }
        }
    }

    LaunchedEffect(state.name) {
        if (state.name.isNotEmpty() && errorMessage.isNotEmpty()) {
            errorMessage = ""
        }
    }

    LoadingOverlay(isLoading = state.isLoading, title = "Loading ...") {
        Scaffold(
            modifier = Modifier.fillMaxSize()
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFFFFFF))
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp)
                    .padding(top = 8.dp)
                    .clickable(
                        onClick = { focusManager.clearFocus() },
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }),
                horizontalAlignment = Alignment.Start) {
                Box(
                    modifier = Modifier
                        .height(56.dp)
                        .padding(end = 10.dp)
                        .clickable { onBackPressed },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.arrow_back),
                        contentDescription = "",
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    textAlign = TextAlign.Start,
                    text = stringResource(id = L10nR.string.createNameScreen_title),
                    style = TextStyle(
                        fontSize = 28.sp,
                        lineHeight = 36.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(600),
                        color = Color(0xFF333333)
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(id = L10nR.string.createNameScreen_subtitle),
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF595959)
                    )
                )
                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = stringResource(id = L10nR.string.createNameScreen_textFieldTitle),
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF595959)
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                NameTextField(
                    onValueChange = { name ->
                        viewModel.onEvent(CreateNameScreenEvent.NameChanged(name))
                    },
                    errorMessage = errorMessage
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = {
                            viewModel.onEvent(CreateNameScreenEvent.CompleteClicked)
                            viewModel.createName(
                                phoneNumber = phoneNumber ?: "",
                                fullName = state.name,
                                flow=flow?: "",
                                otp=otp?: "",
                            )
                        },
                        enabled = state.name.isNotBlank() && !state.isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.name.isNotBlank()) Color(0xFF24A85D) else Color(
                                0xFFBDE5CE
                            ), disabledContainerColor = Color(0xFFBDE5CE)
                        ),
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Text(
                            text = stringResource(id = L10nR.string.createNameScreen_submitButton),
                            textAlign = TextAlign.Center,
                            style = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(600),
                                color = Color.White
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NameTextField(
    onValueChange: (String) -> Unit,
    errorMessage: String
) {
    var name by remember { mutableStateOf("") }
    var isFocused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val hasError = errorMessage.isNotEmpty()

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40ADA4A4), RoundedCornerShape(24.dp))
                .border(
                    width = 1.dp,
                    color = when {
                        hasError -> Color.Red
                        isFocused -> Color(0xFF24A85D)
                        else -> Color.Transparent
                    },
                    shape = RoundedCornerShape(24.dp)
                )
                .clickable(
                    onClick = { focusRequester.requestFocus() },
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() })
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = name,
                onValueChange = {
                    name = it
                    onValueChange(it)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Transparent)
                    .padding(horizontal = 8.dp)
                    .focusRequester(focusRequester)
                    .onFocusChanged { focusState ->
                        isFocused = focusState.isFocused
                    },
                textStyle = TextStyle(
                    fontFamily = fzPoppins, fontSize = 16.sp, color = Color.Black
                ),
                decorationBox = { innerTextField ->
                    if (name.isEmpty()) {
                        Text(
                            text = stringResource(id = L10nR.string.createNameScreen_textFieldHint),
                            style = TextStyle(
                                fontFamily = fzPoppins,
                                fontSize = 16.sp,
                                color = Color.Gray
                            )
                        )
                    }
                    innerTextField()
                }
            )
        }

        if (hasError) {
            Text(
                text = errorMessage,
                style = TextStyle(
                    fontFamily = fzPoppins,
                    fontSize = 12.sp,
                    color = Color.Red
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}