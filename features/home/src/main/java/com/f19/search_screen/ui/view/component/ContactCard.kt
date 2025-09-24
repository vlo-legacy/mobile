package com.f19.search_screen.ui.view.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.call.model.contacts.Contact
import com.f19.diler_screen.ui.view.compose.HighlightedPhoneNumber
import com.f19.resource.R
import fzPoppins
import kotlin.Unit

@Composable
fun ContactCard(
    contact: Contact, 
    onDetailToViewProfile: (String, String) -> Unit,
    query: String,
    onCall:(String)-> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .clickable { 
                onDetailToViewProfile(contact.phoneNumbers.firstOrNull()?.value ?: "", contact.contactId.toString())
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0x1F31E82B)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if(contact.name.isNotEmpty()) contact.name[0].toString() else "#",
                    style = TextStyle(
                        fontSize = 22.sp,
                        lineHeight = 16.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF529858),

                        )
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Name and Phone
            Column(
                modifier = Modifier.weight(1f)
            ) {
                HighlightedPhoneNumber(
                    fullNumber = contact.name, query = query, defaultStyle = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF131313),

                        )
                )
                Spacer(modifier = Modifier.height(4.dp))
                HighlightedPhoneNumber(
                    fullNumber = contact.phoneNumbers[0].value,
                    query = query,
                    defaultStyle = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF595959),

                        )
                )
            }

            // Call Icon
            IconButton(
                onClick = {
                    onCall(contact.phoneNumbers.firstOrNull()?.value ?: "")
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.icon_call_search_phone),
                    contentDescription = "Call",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}