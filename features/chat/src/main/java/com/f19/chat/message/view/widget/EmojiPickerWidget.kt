package com.f19.chat.message.view.widget

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fzPoppins
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// Emoji categories and data
data class EmojiCategory(
    val icon: ImageVector,
    val emojis: List<String>
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EmojiPicker(
    onEmojiSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    scope: CoroutineScope = rememberCoroutineScope()
) {
    val categories = listOf(
        EmojiCategory(Icons.Default.Mood, generateSmileEmojis()),
        EmojiCategory(Icons.Default.Favorite, generateHeartEmojis()),
        EmojiCategory(Icons.Default.Pets, generateAnimalEmojis()),
        EmojiCategory(Icons.Default.Restaurant, generateFoodEmojis()),
        EmojiCategory(Icons.Default.SportsHandball, generateActivityEmojis()),
        EmojiCategory(Icons.Default.DirectionsCar, generateTravelEmojis())
    )

    val pagerState = rememberPagerState(pageCount = { categories.size })

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .background(Color.White)
    ) {
        // Category tabs
        TabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = Color.White,
            contentColor = Color(0xFF24A85D)
        ) {
            categories.forEachIndexed { index, category ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = category.icon as ImageVector,
                            contentDescription = "Emoji category",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                )
            }
        }

        // Emoji grid pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { pageIndex ->
            LazyVerticalGrid(
                columns = GridCells.Fixed(8),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories[pageIndex].emojis) { emoji ->
                    Text(
                        text = emoji,
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontFamily = fzPoppins
                        ),
                        modifier = Modifier
                            .clickable { 
                                onEmojiSelected(emoji)
                                onDismiss()
                            }
                            .padding(4.dp)
                    )
                }
            }
        }
    }
}

// Emoji generation functions
private fun generateSmileEmojis() = listOf(
    "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂", 
    "🙂", "🙃", "😉", "😊", "😇", "🥰", "😍", "🤩", 
    "😘", "😗", "😚", "😙", "😋", "😛", "😜", "🤪", 
    "😝", "🤑", "🤗", "🤭", "🤫", "🤔", "🤐", "🤨"
)

private fun generateHeartEmojis() = listOf(
    "❤️", "🧡", "💛", "💚", "💙", "💜", "🤎", "🖤", 
    "🤍", "💕", "💞", "💓", "💗", "💖", "💘", "💝"
)

private fun generateAnimalEmojis() = listOf(
    "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼", 
    "🐨", "🐯", "🦁", "🐮", "🐷", "🐽", "🐸", "🐒"
)

private fun generateFoodEmojis() = listOf(
    "🍎", "🍐", "🍊", "🍋", "🍌", "🍉", "🍇", "🍓", 
    "🍒", "🍍", "🥝", "🍅", "🥑", "🥦", "🥒", "🌽"
)

private fun generateActivityEmojis() = listOf(
    "👍", "👎", "👏", "🙌", "🤝", "🤲", "👋", "🤙", 
    "💪", "🦵", "🦶", "👂", "👃", "🧠", "🦷", "🦴"
)

private fun generateTravelEmojis() = listOf(
    "🚗", "🚕", "🚙", "🚌", "🚎", "🏎️", "🚓", "🚑", 
    "🚒", "🚐", "🛻", "🚚", "🚛", "🚜", "🛵", "🏍️"
) 