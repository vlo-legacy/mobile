package com.f19.search_screen.ui.view.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.model.response.PhoneNumberInfo
import com.f19.resource.R
import com.f19.search_screen.ui.state.SearchScreenState
import com.f19.search_screen.ui.view.component.ContactCard
import fzPoppins


@Composable
fun SearchPhoneScreen(
    state: SearchScreenState
) {

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            state.searchQuery.isEmpty() -> {
                Text(
                    text = "Nhập số điện thoại để tìm kiếm",
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            else -> {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "VLO",
                        style = TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 24.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFFA1A1A1),
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Search Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color(0xFFD0FECF))
                            .clickable {
                                // Handle search on VLO action
                            }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_search_vlo),
                                contentDescription = "Search",
                                tint = Color.Unspecified,
                            )
                            
                            Spacer(modifier = Modifier.width(18.dp))
                            
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(style = SpanStyle(fontWeight = FontWeight(400))) {
                                        append("Tìm kiếm ")
                                    }
                                    withStyle(style = SpanStyle(fontWeight = FontWeight(500))) {
                                        append("\"${state.searchQuery}\"")
                                    }
                                    withStyle(style = SpanStyle(fontWeight = FontWeight(400))) {
                                        append(" trên VLO")
                                    }
                                },
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = fzPoppins,
                                    color = Color(0xFF15603E),
                                )
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    if(state.matchingContacts.isNotEmpty()){
                        Text(
                            text = "Danh bạ",
                            style = TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 24.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFFA1A1A1),
                            )
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize(),
//                        .padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(state.matchingContacts) { contact ->
                                ContactCard(contact = contact)
                            }
                        }
                    }
                }
            }
        }
    }
}