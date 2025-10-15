package com.f19.phone.ui.view.component.favorite_contacts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.f19.model.ViewProfileArgs
import com.f19.phone.ui.viewmodel.PhoneScreenViewModel

@Composable
fun FavoriteContacts(
    vm: PhoneScreenViewModel,
    navigateToDetailMessage: (Long, String, String) -> Unit,
    navigateToViewProfile: (ViewProfileArgs) -> Unit,
) {
    var originalOrder by remember { mutableStateOf<List<String>>(emptyList()) }

    val lazyGridState = rememberLazyGridState()

    LaunchedEffect(vm.dragFavoriteList) {
        if (originalOrder.isEmpty() && vm.dragFavoriteList.isNotEmpty()) {
            originalOrder = vm.dragFavoriteList.map { it.key }
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize(),
        state = lazyGridState,

        ) {
        items(vm.dragFavoriteList, key = { it.key }) {
            DraggableContactItem(
                item = it,
                modifier = Modifier,
                onClick = {
                    vm.callHandle(it.phoneNum)
                },
                onLongClick = {
                    // Long click sẽ hiển thị context menu
                },
                onMessage = {
                    val currentPhoneNumber =
                        it.phoneNum
                    // Sử dụng callback pattern để điều hướng
                    vm.navigateToConversationWithCallback(
                        phoneNumber = currentPhoneNumber,
                        onSuccess = { threadId ->
                            navigateToDetailMessage(
                                threadId,
                                currentPhoneNumber,
                                ""
                            )
                        },
                        onError = { errorMessage ->
                            // TODO: Hiển thị toast hoặc snackbar với error message
                            android.util.Log.e(
                                "ViewProfileScreen",
                                "Navigation error: $errorMessage"
                            )
                        }
                    )
                },
                onViewProfile = {
                    navigateToViewProfile(
                        ViewProfileArgs(
                            it.phoneNum,
                            it.contactId,
                            false
                        )
                    )
                },
                onCall = {
                    vm.callHandle(it.phoneNum)
                },
                onRemove = {
                    vm.removeFromFavorites(it.phoneNum)
                }
            )
        }
    }
}
