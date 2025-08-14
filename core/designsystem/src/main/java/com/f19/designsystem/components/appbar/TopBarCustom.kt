package com.f19.designsystem.components.appbar

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.painter.Painter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarCustom(
    title: String,
    titleStyle: TextStyle = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Medium,
        color = Color(0xFF212121)
    ),
    iconColor: Color,
    iconVector: ImageVector? = null,
    iconPainter: Painter? = null,
    iconContentDescription: String? = null,
    onIconClick: (() -> Unit)? = null,
    backgroundColor: Color = Color.White
) {
    Column {
        TopAppBar(
            title = {
                Text(
                    text = title,
                    style = titleStyle
                )
            },
            navigationIcon = {
                if (iconVector != null) {
                    IconButton(onClick = { onIconClick?.invoke() }) {
                        Icon(
                            modifier = Modifier.size(12.dp),
                            imageVector = iconVector,
                            contentDescription = iconContentDescription,
                            tint = titleStyle.color
                        )
                    }
                } else if (iconPainter != null) {
                    IconButton(onClick = { onIconClick?.invoke() }) {
                        Image(
                            painter = iconPainter,
                            contentDescription = iconContentDescription,
                            colorFilter = ColorFilter.tint(iconColor)
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = backgroundColor
            )
        )
        Divider(color = Color(0xfff5f5f5), thickness = 1.dp)
    }
}
