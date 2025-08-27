package com.f19.filtered_call_list.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.f19.diler_screen.ui.view.compose.DialPad

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialPadSheet(
    searchPhoneNumber: String,
    onDismiss: () -> Unit,
    sheetState: SheetState,
    onKeyPress: (String) -> Unit,
    onDelete: () -> Unit,
    onCall: (String) -> Unit,
    onAddContact: () -> Unit,
    onTextChange: (String) -> Unit
){
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .background(
                        color = Color(0xFFE0E0E0),
                        shape = RoundedCornerShape(2.dp)
                    )
            )
        }
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.Top
        ) {
            DialPad(
                current = searchPhoneNumber,
                onKeyPress = onKeyPress,
                onDelete = onDelete,
                onCall = { onCall(searchPhoneNumber) },
                onAddContact = onAddContact,
                onTextChange = onTextChange
            )
        }
    }
}