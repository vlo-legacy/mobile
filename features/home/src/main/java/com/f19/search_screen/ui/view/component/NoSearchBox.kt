package com.f19.search_screen.ui.view.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.resource.R
import com.f19.l10n.R as stringR
import fzPoppins

@Composable
fun NoSearchBox(
) {
    Column(
        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(
                id = R.drawable.empty_search
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(com.f19.l10n.R.string.noSearchBox_emptyState_title),
            style = TextStyle(
                fontSize = 18.75.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(600),
                color = Color(0xFF4A4A4A),

                textAlign = TextAlign.Center,
            )
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(com.f19.l10n.R.string.noSearchBox_emptyState_subtitle),
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0xFF9E9E9E),

                textAlign = TextAlign.Center,
            )
        )
    }
}

@Composable
internal fun NoSearchResultState(){
    Column(
        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(30.dp))
        Image(
            painter = painterResource(
                id = R.drawable.empty_search
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(stringR.string.search_noResult_title),
            style = TextStyle(
                fontSize = 18.75.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(600),
                color = Color(0xFF4A4A4A),

                textAlign = TextAlign.Center,
            )
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(stringR.string.search_noResult_subtitle),
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0xFF9E9E9E),

                textAlign = TextAlign.Center,
            )
        )
    }
}