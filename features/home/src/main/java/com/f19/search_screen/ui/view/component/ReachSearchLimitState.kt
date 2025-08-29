package com.f19.search_screen.ui.view.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.designsystem.components.MaxWidthColumn
import com.f19.resource.R
import fzPoppins
import com.f19.l10n.R as L10nR

@Composable
fun ReachSearchLimitState(
    modifier: Modifier = Modifier,
) {
    MaxWidthColumn(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(
                id = R.drawable.img_reach_search_limit
            ),
            contentDescription = null,
        )
        Spacer(modifier = Modifier.height(35.dp))
        Text(
            text = stringResource(L10nR.string.search_reachSearchLimit_description),
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = fzPoppins,
                color = Color(0xFF9E9E9E),

                textAlign = TextAlign.Center,
            )
        )
    }
}
