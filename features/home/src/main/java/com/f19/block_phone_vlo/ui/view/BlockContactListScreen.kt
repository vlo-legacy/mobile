package com.f19.block_phone_vlo.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.f19.block_phone_vlo.ui.viewmodel.BlockContactListViewModel
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.designsystem.components.MaxWidthRow
import com.f19.model.ViewProfileArgs
import com.f19.phone.ui.view.component.blocked_contacts.BlockContactCard
import com.f19.resource.R
import fzPoppins

@Composable
fun BlockContactListScreen(
    onBackPress: () -> Unit,
    navigateToViewProfile: (ViewProfileArgs) -> Unit,
    navigateToAddBlockContact: () -> Unit,
) {
    val viewModel = hiltViewModel<BlockContactListViewModel>()
    val blockContacts by viewModel.blockContacts.collectAsState()

    LocalBottomNavigationVisibility.current.value = false

    MaxSizeColumn(
        modifier = Modifier
            .background(Color.White)
            .statusBarsPadding()
    ) {
        MaxWidthRow(
            modifier = Modifier
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackPress,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = "",
                    tint = Color(0xFF595959)
                )
            }
            if (blockContacts.isNotEmpty()){
                IconButton(
                    onClick = navigateToAddBlockContact,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_add),
                        contentDescription = "Add",
                        tint = Color.Unspecified
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (blockContacts.isEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(78.dp))

                Image(
                    painter = painterResource(id = R.drawable.empty_bloc_call_list),
                    contentDescription = null,
                )
                Spacer(modifier = Modifier.height(40.dp))
                Text(
                    text = stringResource(com.f19.l10n.R.string.phoneScreen_emptyState_noBlocked_title),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    style = TextStyle(
                        fontSize = 18.75.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(600),
                        color = Color(0xFF4A4A4A),
                        textAlign = TextAlign.Center,
                    )
                )
                Text(
                    text = stringResource(com.f19.l10n.R.string.phoneScreen_emptyState_noBlocked_subtitle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF9E9E9E),
                        textAlign = TextAlign.Center,
                    )
                )

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = navigateToAddBlockContact,
                    contentPadding = PaddingValues(vertical = 16.dp, horizontal = 25.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF24A85D),
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_add2),
                        contentDescription = "",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = stringResource(com.f19.l10n.R.string.phoneScreen_emptyState_noBlocked_addButton),
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        } else {
            Text(
                text = stringResource(com.f19.l10n.R.string.blockPhoneScreen_TopAppbarTitle),
                fontSize = 28.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 20.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn {
                items(blockContacts, key = { it.primaryPhone }) { log ->
                    BlockContactCard(
                        blockedNumber = log,
                        actionClick = {
                            navigateToViewProfile(
                                ViewProfileArgs(
                                    log.primaryPhone,
                                    contactId = "",
                                    false
                                )
                            )
                        }
                    )
                }
            }
        }
    }
}