package com.f19.call.activity.dialpad

import android.os.Bundle
import android.os.PersistableBundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.f19.designsystem.theme.TrueCallerAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class DialpadActivity : ComponentActivity() {

    private val dialpadScreenViewModel: DialpadScreenViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TrueCallerAppTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    DialpadScreen(
                        viewModel = dialpadScreenViewModel,
                    )
                }
            }
        }
    }

}