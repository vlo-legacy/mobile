package com.f19.search_screen.ui.view.component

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
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.f19.call.model.contacts.Contact
import com.f19.designsystem.components.encode.decodeUrl
import com.f19.designsystem.constants.AppConstants.BackEndProfileAvaUrl
import com.f19.model.response.SearchBankAccountDomainEntity
import fzPoppins

@Composable
fun StkCard(onDetail: (String) -> Unit, bankAccount: SearchBankAccountDomainEntity.BankAccountInfoDomainEntity) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp).clickable{onDetail(bankAccount.number)},
    ){
        Column {
            Row(){
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(bankAccount.bank_image_url)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Ngân hàng",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column() {
                    Text(
                        text = bankAccount.name.toString(),
                        style = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(500),
                            color = Color(0xFF131313),

                            )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${bankAccount.bank_code} • ${bankAccount.number}",
                        style = TextStyle(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF595959),

                            )
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Divider(
                color = Color(0xFFF6F5F5),
                thickness = 1.dp,
            )
        }
    }
}