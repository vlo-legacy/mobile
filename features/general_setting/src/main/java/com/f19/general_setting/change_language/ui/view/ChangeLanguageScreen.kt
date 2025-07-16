package com.f19.general_setting.change_language.ui.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.change_language.ui.event.ChangeLanguageEvent
import com.f19.general_setting.change_language.ui.viewmodel.ChangeLanguageViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangeLanguageScreen(
    navController: NavController,
    viewModel: ChangeLanguageViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    // Handle messages - auto navigate back on success
    LaunchedEffect(state.successMessage) {
        state.successMessage?.let {
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Thay đổi ngôn ngữ",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333),
                            letterSpacing = 0.25.sp,
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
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
            // Section header
            Text(
                text = "CHỌN NGÔN NGỮ",
                style = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight(600),
                    color = Color(0xFF606060)
                )
            )

            Spacer(modifier = Modifier.height(5.dp))

            // Language options
            state.availableLanguages.forEach { language ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.onEvent(ChangeLanguageEvent.SelectLanguage(language.code))
                            // Auto save when language is selected
                            viewModel.onEvent(ChangeLanguageEvent.SaveLanguage)
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = state.selectedLanguage == language.code,
                        onClick = {
                            viewModel.onEvent(ChangeLanguageEvent.SelectLanguage(language.code))
                            // Auto save when language is selected
                            viewModel.onEvent(ChangeLanguageEvent.SaveLanguage)
                        },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = Color(0xFF24A85D), // Green color when selected
                            unselectedColor = Color(0xFF999999) // Gray color when unselected
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = language.name,
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            color = if (state.selectedLanguage == language.code)
                                Color(0xFF24A85D) else Color(0xFF999999)
                        )
                    )
                }
            }

            // Loading indicator if needed
            if (state.isLoading) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color(0xFF24A85D)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Đang lưu...",
                        style = TextStyle(
                            fontSize = 12.sp,
                            color = Color(0xFF999999)
                        )
                    )
                }
            }
        }
    }

    // Error handling
    state.error?.let { error ->
        LaunchedEffect(error) {
            // Show error and clear message after showing
            viewModel.onEvent(ChangeLanguageEvent.ClearMessage)
        }
    }
}