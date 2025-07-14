package com.f19.general_setting.black_list_account_number.ui.view

import android.annotation.SuppressLint
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.components.textfield.FTextField
import com.f19.designsystem.constants.DeviceUtils
import com.f19.general_setting.add_black_list_account_number.ui.event.AddBlackListEvent
import com.f19.general_setting.add_black_list_account_number.ui.viewmodel.AddBlackListViewModel
import com.f19.general_setting.detail_black_list_account_number.ui.viewmodel.DetailBlackListViewModel
import com.f19.model.response.BankInfo
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun DetailBlackListScreen(
    navController: NavController,
    viewModel: DetailBlackListViewModel = hiltViewModel()
) {}