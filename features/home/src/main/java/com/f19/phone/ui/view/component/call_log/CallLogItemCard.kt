package com.f19.phone.ui.view.component.call_log


import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.f19.call.model.RecentCall
import fzPoppins
import com.f19.resource.R


@OptIn(ExperimentalFoundationApi::class)
@Composable
    fun CallLogItemCard(
        entry: RecentCall, 
        actionLongClick: () -> Unit, 
        onSelect: () -> Unit, 
        isSelected: Boolean, 
        selectionMode: Boolean,
        isLoading: Boolean,
        onItemVisible: (String) -> Unit = {}
    ) {
    
    // Trigger callback khi item được hiển thị
    LaunchedEffect(entry.phoneNumber) {
        onItemVisible(entry.phoneNumber)
    }
    
    Row(
        Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onSelect,
                onLongClick = actionLongClick
            )
            .background(
                if (isSelected) Color(0xFFecffec)
                else Color.Transparent
            )
            .padding(
                start = 20.dp,
                top = 12.dp,
                end = 20.dp,
                bottom = 0.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {

        if (entry.photoUri.isNotEmpty()) {
            LoadingRingAnimation(
                isLoading = isLoading
            ){
                AsyncImage(
                    model = entry.photoUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                )
            }
        } else {
            LoadingRingAnimation(
                isLoading = isLoading
            ){
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                    modifier = Modifier
                        .size(48.dp)
//                        .align(Alignment.Top),
                ) {
                    Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                        Text(entry.name.firstOrNull()?.toString() ?: "?")
                    }
                }
            }

//            if (entry.isFraud) {
//                Image(
//                    painter = painterResource(id = R.drawable.ic_scam_alert),
//                    contentDescription = null,
//                    modifier = Modifier.size(48.dp),
//                )
//            } else {
//                Surface(
//                    shape = CircleShape,
//                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
//                    modifier = Modifier
//                        .size(48.dp)
//                        .align(Alignment.Top),
//                ) {
//                    Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
//                        Text(entry.name.firstOrNull()?.toString() ?: "?")
//                    }
//                }
//            }
//
        }

        Spacer(Modifier.width(16.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
//                        Text(
//                            entry.name, style = TextStyle(
//                                fontSize = 16.sp,
//                                lineHeight = 24.sp,
//                                fontFamily = fzPoppins,
//                                fontWeight = FontWeight(500),
//                                color = if (!entry.isFraud) Color(0xFF131313) else Color(0xFFE23744),
//
//                                )
//                        )
                        Text(
                            "${entry.name} ${if(entry.groupedCalls!=null)"(${entry.groupedCalls?.size})" else ""}", style = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = if (entry.verified == true) Color(0xFF24A85D) else Color(0xFF131313),
                                )
                        )
//                        Spacer(Modifier.width(8.dp))
//                        Badge(
//                            containerColor = Color(0x1FE82B2E),
//                            contentColor = Color.White
//                        ) {
//                            Text(
//                                "Lừa đảo",
//                                modifier = Modifier.padding(horizontal = 7.dp),
//                                style = TextStyle(
//                                    fontSize = 12.sp,
//                                    lineHeight = 16.sp,
//                                    fontFamily = fzPoppins,
//                                    fontWeight = FontWeight(400),
//                                    color = Color(0xFFE23744),
//
//                                    )
//                            )
//                        }
//                        if (entry.isFraud) {
//                            Spacer(Modifier.width(8.dp))
//                            Badge(
//                                containerColor = Color(0x1FE82B2E),
//                                contentColor = Color.White
//                            ) {
//                                Text(
//                                    "Lừa đảo",
//                                    modifier = Modifier.padding(horizontal = 7.dp),
//                                    style = TextStyle(
//                                        fontSize = 12.sp,
//                                        lineHeight = 16.sp,
//                                        fontFamily = fzPoppins,
//                                        fontWeight = FontWeight(400),
//                                        color = Color(0xFFE23744),
//
//                                        )
//                                )
//                            }
//                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(), verticalAlignment = Alignment.CenterVertically
                    ) {
//                        val icon = when (entry.specificType) {
////                            CallType.INCOMING -> R.drawable.ic_incoming_call
////                            CallType.OUTGOING -> R.drawable.ic_outgoing_call
////                            CallType.MISSED -> R.drawable.ic_missed_call
////                            CallType.BLOCKED -> R.drawable.ic_number_has_been_blocked
//                            entry.specificType -> R.drawable.ic_number_has_been_blocked
//                            else -> {R.drawable.ic_number_has_been_blocked}
//                        }
//                        Image(
//                            painter = painterResource(id = icon),
//                            contentDescription = null,
//                            modifier = Modifier.size(16.dp),
//                        )
//                        Spacer(Modifier.width(7.dp))
//                        if (entry.isVloAcc) {
//                            Text(
//                                "Voice call", style = TextStyle(
//                                    fontSize = 12.sp,
//                                    lineHeight = 16.sp,
//                                    fontFamily = fzPoppins,
//                                    fontWeight = FontWeight(400),
//                                    color = Color(0xFF595959),
//
//                                    )
//                            )
//                        } else {
//                            Image(
//                                painter = painterResource(id = R.drawable.ic_sim1),
//                                contentDescription = null,
//                                modifier = Modifier.size(width = 14.dp, height = 18.dp),
//                            )
//                            Spacer(Modifier.width(4.dp))
//                            Text(
//                                entry.number, style = TextStyle(
//                                    fontSize = 12.sp,
//                                    lineHeight = 16.sp,
//                                    fontFamily = fzPoppins,
//                                    fontWeight = FontWeight(400),
//                                    color = Color(0xFF595959),
//
//                                    )
//                            )
//                        }
                        Image(
                            painter = painterResource(id = R.drawable.ic_sim1),
                            contentDescription = null,
                            modifier = Modifier.size(width = 14.dp, height = 18.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            entry.phoneNumber, style = TextStyle(
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF595959),

                                )
                        )
                        Spacer(Modifier.width(7.dp))
//                        Image(
//                            painter = painterResource(id = R.drawable.ic_dot),
//                            contentDescription = null,
//                            modifier = Modifier.size(width = 4.dp, height = 4.dp),
//                        )
//                        Spacer(Modifier.width(3.dp))
//                        Text(
//                            entry.startTS.toString(), style = TextStyle(
//                                fontSize = 12.sp,
//                                lineHeight = 16.sp,
//                                fontFamily = fzPoppins,
//                                fontWeight = FontWeight(400),
//                                color = Color(0xFF595959),
//
//                                )
//                        )
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                if(selectionMode){
                    Image(
                        painter = painterResource(id = if(isSelected) R.drawable.ic_select else R.drawable.ic_deselect),
                        contentDescription = null,
                        modifier = Modifier.size(17.dp).clickable { onSelect() },
                    )
                }else{
                    Image(
//                        painter = painterResource(id = if (entry.isVloAcc) R.drawable.ic_vlo_call else R.drawable.ic_normal_call),
                        painter = painterResource(id = if (true) R.drawable.ic_vlo_call else R.drawable.ic_normal_call),
                        contentDescription = null,
                        modifier = Modifier.size(35.dp),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(
                color = Color(0xfff5f5f5)
            )
        }
    }
}
