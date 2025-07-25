package com.f19.general_setting.privacy_policy.ui.view

import android.text.Html
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.privacy_policy.ui.event.PrivacyPolicyEvent
import com.f19.general_setting.privacy_policy.ui.viewmodel.PrivacyPolicyViewModel
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    navController: NavController,
    viewModel: PrivacyPolicyViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Chính sách bảo mật",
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (state.isLoading) {
                // Loading indicator
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(40.dp),
                        color = Color(0xFF24A85D)
                    )
                }
            } else {
                // Content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Privacy policy content - HTML rendering
                    if (state.privacyPolicyContent.isNotEmpty()) {
                        AndroidView(
                            factory = { context ->
                                WebView(context).apply {
                                    webViewClient = WebViewClient()
                                    settings.apply {
                                        javaScriptEnabled = false
                                        domStorageEnabled = false
                                        loadWithOverviewMode = true
                                        useWideViewPort = true
                                    }
                                }
                            },
                            update = { webView ->
                                val htmlContent = """
                                    <!DOCTYPE html>
                                    <html>
                                    <head>
                                        <meta name="viewport" content="width=device-width, initial-scale=1.0">
                                        <style>
                                            body {
                                                font-family: 'Poppins', sans-serif;
                                                font-size: 14px;
                                                line-height: 1.6;
                                                color: #333333;
                                                margin: 0;
                                                padding: 0;
                                            }
                                            h1, h2, h3, h4, h5, h6 {
                                                color: #333333;
                                                margin-top: 20px;
                                                margin-bottom: 10px;
                                            }
                                            p {
                                                margin-bottom: 12px;
                                            }
                                            ul, ol {
                                                margin-bottom: 12px;
                                                padding-left: 20px;
                                            }
                                            li {
                                                margin-bottom: 6px;
                                            }
                                            strong, b {
                                                font-weight: 600;
                                            }
                                            em, i {
                                                font-style: italic;
                                            }
                                        </style>
                                    </head>
                                    <body>
                                        ${state.privacyPolicyContent}
                                    </body>
                                    </html>
                                """.trimIndent()
                                webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 200.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }

    // Error handling
    state.error?.let { error ->
        LaunchedEffect(error) {
            // Show error and clear message after showing
            viewModel.onEvent(PrivacyPolicyEvent.ClearError)
        }
    }
} 