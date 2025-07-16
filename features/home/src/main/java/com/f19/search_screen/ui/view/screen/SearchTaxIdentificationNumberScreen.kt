package com.f19.search_screen.ui.view.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.f19.search_screen.ui.state.SearchScreenState
import com.f19.search_screen.ui.view.component.NoSearchBox

@Composable
fun SearchTaxIdentificationNumberScreen(
    state: SearchScreenState,
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            state.searchQuery.isEmpty() -> {
                if(state.businessTaxHistories.isNotEmpty()){

                }
                else{
                    Spacer(modifier = Modifier.height(30.dp))
                    NoSearchBox()
                }
            }
            else -> {

            }
        }
    }
}