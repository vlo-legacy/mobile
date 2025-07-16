package com.f19.diler_screen.ui.view.compose

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import fzPoppins

@Composable
fun HighlightedPhoneNumber(
    fullNumber: String,
    query: String,
    highlightColor: Color = Color(0xFF24A85D),
    defaultStyle: TextStyle = TextStyle(
        fontSize   = 12.sp,
        lineHeight = 16.sp,
        fontFamily = fzPoppins,
        fontWeight = FontWeight(400),
        color      = Color(0xFF595959)
    )
) {
    val annotated = buildAnnotatedString {
        if (query.isNotEmpty()) {
            val start = fullNumber.indexOf(query, ignoreCase = true)
            if (start >= 0) {
                // before match
                append(fullNumber.substring(0, start))
                // the matched digits
                withStyle(SpanStyle(color = highlightColor)) {
                    append(fullNumber.substring(start, start + query.length))
                }
                // after match
                append(fullNumber.substring(start + query.length))
            } else {
                // no match at all
                append(fullNumber)
            }
        } else {
            // empty query -> no highlighting
            append(fullNumber)
        }
    }

    Text(
        text  = annotated,
        style = defaultStyle
    )
}
