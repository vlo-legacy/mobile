package com.f19.auth.sign_up_screen.sign_up.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.f19.resource.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.f19.auth.components.AuthTextField
import com.f19.auth.components.GradientButton
import com.f19.auth.sign_up_screen.sign_up.ui.viewmodel.SignUpViewModel
import com.f19.auth.sign_up_screen.terms.ui.TermsBottomSheet
import com.f19.common.constants.Destination


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    viewModel: SignUpViewModel,
    navController: NavController
) {

    val context = LocalContext.current

    val configuration = LocalConfiguration.current
    val sheetHeight = (configuration.screenHeightDp.dp*2) / 3

    val state by viewModel.state.collectAsState()
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()


    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_sign_up),
            contentDescription = "Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Spacer(modifier = Modifier.height(233.dp + statusBarHeight))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp))
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
                    )
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Tạo tài khoản",
                        style = MaterialTheme.typography.headlineSmall.copy(color = Color.White),
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Text(
                        text = "Tạo tài khoản mới để sử dụng",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray),
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(Modifier.height(16.dp))

                    AuthTextField(
                        value = state.phoneNumber,
                        onValueChange = viewModel::onPhoneChange,
                        hint = "Số điện thoại",
                        icon = R.drawable.ic_phone,
                        keyboard = KeyboardType.Phone
                    )
                    Spacer(Modifier.height(12.dp))
                    AuthTextField(
                        value = state.password,
                        onValueChange = viewModel::onPasswordChange,
                        hint = "Mật khẩu",
                        icon = R.drawable.ic_lock,
                        masked = true,
                        keyboard = KeyboardType.Password
                    )
                    Spacer(Modifier.height(12.dp))
                    AuthTextField(
                        value = state.rePassword,
                        onValueChange = viewModel::onRePasswordChange,
                        hint = "Nhập lại mật khẩu",
                        icon = R.drawable.ic_lock,
                        masked = true,
                        keyboard = KeyboardType.Password
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.align(Alignment.Start).clickable { viewModel.onToggleTerms(true) }) {
                        Checkbox(
                            checked = state.agreed,
                            onCheckedChange = { viewModel.onToggleAgree() },
                            colors = CheckboxDefaults.colors(checkedColor = Color.Magenta)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            buildAnnotatedString {
                                append("Tôi đồng ý với ")
                                withStyle(SpanStyle(color = Color.Magenta, fontWeight = FontWeight.Bold)) { append("Điều khoản sử dụng") }
                            },
                            color = Color.White,
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                    GradientButton(
                        text = "Đăng ký",
                        enabled = !state.isLoading,
                        onClick = {
                            //viewModel.submit { navController.navigate("verify/${state.phoneNumber}") }
                            navController.navigate(Destination.SignUpOtp.withArgs(state.phoneNumber))
                        }
                    )
                }

                if (state.showTerms) {
                    ModalBottomSheet(
                        onDismissRequest = { viewModel.onToggleTerms(false) },
                        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomEnd)
                            .height(sheetHeight)
                    ) {
                        TermsBottomSheet(
                            onAgree = { viewModel.onToggleTerms(false) },
                            onDecline = { viewModel.onToggleTerms(false) }
                        )
                    }
                }
            }
        }
    }
}
