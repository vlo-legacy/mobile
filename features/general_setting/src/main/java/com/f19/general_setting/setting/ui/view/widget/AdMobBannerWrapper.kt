package com.f19.general_setting.setting.ui.view.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.general_setting.setting.ui.constants.AdMobConstants

@Composable
fun AdMobBannerWrapper(
    modifier: Modifier = Modifier,
    showAd: Boolean = true
) {
    if (!showAd) {
        return
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            AdMobBanner(
                modifier = Modifier.fillMaxSize(),
                bannerId = AdMobConstants.getBannerId()
            )
        }
    }
}

@Composable
fun AdMobBannerWithFallback(
    modifier: Modifier = Modifier,
    showAd: Boolean = true
) {
    var adLoaded by remember { mutableStateOf(false) }
    var adError by remember { mutableStateOf(false) }

    if (!showAd) {
        return
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when {
                adError -> {
                    // Fallback content when ad fails to load
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Advertisement",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                    }
                }
                !adLoaded -> {
                    // Loading indicator
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.Gray
                    )
                }
                else -> {
                    // Ad content
                    AdMobBanner(
                        modifier = Modifier.fillMaxSize(),
                        bannerId = AdMobConstants.getBannerId()
                    )
                }
            }
        }
    }
} 