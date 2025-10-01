package com.f19.general_setting.change_language.ui.view

import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.change_language.ui.event.ChangeLanguageEvent
import com.f19.general_setting.change_language.ui.viewmodel.ChangeLanguageViewModel
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangeLanguageScreen(
    navController: NavController,
    viewModel: ChangeLanguageViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val shouldRecreate by viewModel.shouldRecreateActivity.collectAsState()
    val context = LocalContext.current

    // Handle recreate activity when language changes
    LaunchedEffect(shouldRecreate) {
        if (shouldRecreate) {
            // Recreate activity để áp dụng ngôn ngữ mới
            if (context is ComponentActivity) {
                context.recreate()
            }
            // Reset flag sau khi đã xử lý
            viewModel.onRecreateHandled()
        }
    }

    // Handle messages - auto navigate back on success
    LaunchedEffect(state.successMessage) {
        state.successMessage?.let {
            navController.navigateUp()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.lang_language_title),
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
            Spacer(modifier = Modifier.height(16.dp))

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
                    Text(
                        text = language.name,
                        style = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF131313),

                            textAlign = TextAlign.Center,
                        )
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    RadioButton(
                        selected = state.selectedLanguage == language.code,
                        onClick = {
                            viewModel.onEvent(ChangeLanguageEvent.SelectLanguage(language.code))
                            // Auto save when language is selected
//                            viewModel.onEvent(ChangeLanguageEvent.SaveLanguage)
                        },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = Color(0xFF24A85D), // Green color when selected
                            unselectedColor = Color(0xFF999999) // Gray color when unselected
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