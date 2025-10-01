package com.f19.diler_screen.ui.view.compose

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.call.model.contacts.Contact
import com.f19.common.constants.Destination
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DialerContactCard(contact: Contact, query: String, onCall: () -> Unit, onSelect: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable {
                onSelect()
            },
    ) {
        Icon(
            painter = painterResource(id = R.drawable.avatar_placeholder),
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = Color.Unspecified
        )

        Spacer(Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                contact.name, style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF131313),

                    )
            )
            HighlightedPhoneNumber(fullNumber = contact.phoneNumbers[0].value, query = query)
        }
        Image(
            modifier = Modifier
                .size(20.dp)
                .clickable { onCall() },
            painter = painterResource(id = R.drawable.ic_call_calling_call_log),
            contentDescription = null,
            contentScale = ContentScale.Crop
        )
    }
}