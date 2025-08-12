package com.f19.chat.search_message.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.search_message.state.MessageSearchResult
import com.f19.chat.search_message.state.SearchMatchType
import com.f19.chat.search_message.viewmodel.SearchMessageViewModel
import com.f19.resource.R
import fzPoppins
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchMessageScreen(
    navController: NavController,
    viewModel: SearchMessageViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Search field
                        TextField(
                            value = state.searchQuery,
                            onValueChange = viewModel::onSearchQueryChange,
                            placeholder = {
                                Text(
                                    text = "Tìm theo tên, số điện thoại hoặc nội dung...",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    softWrap = false,
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight(400),
                                        color = Color(0x66000000)
                                    )
                                )
                            },
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            viewModel.clearSearch()
                                        }
                                    ) {
                                        Icon(
                                            painter = painterResource(id = com.f19.designsystem.R.drawable.icon_close),
                                            contentDescription = "Clear text",
                                            tint = Color(0xFF666666)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            maxLines = 1,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                                .focusRequester(focusRequester),
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            shape = RoundedCornerShape(4.dp),
                            textStyle = TextStyle(
                                fontSize = 16.sp,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF333333)
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF333333)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
        ) {
            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFF24A85D))
                    }
                }

                state.error != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_search_2),
                                contentDescription = "Error",
                                tint = Color(0xFF666666),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = state.error!!,
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0xFF666666)
                                )
                            )
                        }
                    }
                }

                !state.hasSearched && state.searchQuery.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center // Căn giữa theo chiều dọc
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_search_message),
                                contentDescription = "Search",
                                modifier = Modifier.height(187.dp).width(234.dp)
                            )
                            Text(
                                text = "Nhập nội dung để tìm kiếm tin nhắn",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0xFF666666)
                                )
                            )
                        }
                    }
                }

                state.hasSearched && state.searchResults.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_search_2),
                                contentDescription = "No results",
                                tint = Color(0xFF666666),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Không tìm thấy tin nhắn nào",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0xFF666666)
                                )
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        items(state.searchResults) { result ->
                            MessageSearchResultItem(
                                result = result,
                                searchQuery = state.searchQuery,
                                onItemClick = {
                                    // Navigate to conversation with threadId
                                    navController.navigate("message/${result.threadId}")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MessageSearchResultItem(
    result: MessageSearchResult,
    searchQuery: String,
    onItemClick: () -> Unit
) {
    val avatarColor = getAvatarColor(result.contactName ?: result.phoneNumber)
    val displayName = result.contactName ?: result.phoneNumber
    val formattedDate = formatDateSmart(result.timestamp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(avatarColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = displayName.firstOrNull()?.uppercase() ?: "?",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Thông tin tin nhắn
        Column(
            modifier = Modifier.weight(1f)
        ) {
            // Contact name and date on same row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Highlight tên liên hệ hoặc số điện thoại tùy theo loại tìm kiếm
                when (result.searchMatchType) {
                    SearchMatchType.CONTACT_NAME -> {
                        // Highlight tên liên hệ khi tìm kiếm theo tên
                        Text(
                            text = highlightSearchTerm(displayName, searchQuery),
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f),
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1
                        )
                    }
                    SearchMatchType.PHONE_NUMBER -> {
                        // Highlight số điện thoại khi tìm kiếm theo số
                        Text(
                            text = highlightSearchTerm(result.phoneNumber, searchQuery),
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f),
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1
                        )
                    }
                    else -> {
                        // Hiển thị bình thường cho các trường hợp khác
                        Text(
                            text = displayName,
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            color = Color.Black,
                            modifier = Modifier.weight(1f),
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1
                        )
                    }
                }

                Text(
                    text = formattedDate,
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF999999)
                    )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Message content with highlighted search term - on its own row
            when (result.searchMatchType) {
                SearchMatchType.MESSAGE_CONTENT -> {
                    // Highlight nội dung tin nhắn khi tìm kiếm theo nội dung
                    Text(
                        text = highlightSearchTerm(result.messageBody, searchQuery),
                        fontSize = 14.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                else -> {
                    // Hiển thị bình thường cho các trường hợp khác
                    Text(
                        text = result.messageBody,
                        fontSize = 14.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

fun formatDateSmart(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val messageTime = Date(timestamp)
    val currentDate = Date(now)

    val calendar = Calendar.getInstance()
    calendar.time = messageTime
    val messageDay = calendar.get(Calendar.DAY_OF_YEAR)
    val messageYear = calendar.get(Calendar.YEAR)

    calendar.time = currentDate
    val currentDay = calendar.get(Calendar.DAY_OF_YEAR)
    val currentYear = calendar.get(Calendar.YEAR)

    return when {
        // Cùng ngày - hiển thị giờ phút
        messageDay == currentDay && messageYear == currentYear -> {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(messageTime)
        }
        // Trong tuần (7 ngày gần đây) - hiển thị thứ
        (currentDay - messageDay) in 1..6 && messageYear == currentYear -> {
            SimpleDateFormat("EEE", Locale.getDefault()).format(messageTime)
        }
        // Quá 1 tuần - hiển thị ngày/tháng/năm
        else -> {
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(messageTime)
        }
    }
}

@Composable
fun highlightSearchTerm(text: String, searchQuery: String): androidx.compose.ui.text.AnnotatedString {
    if (searchQuery.isBlank()) {
        return buildAnnotatedString { append(text) }
    }

    val lowerText = text.lowercase()
    val lowerQuery = searchQuery.lowercase()
    val maxLength = 80 // Giảm độ dài tối đa để từ khóa dễ thấy hơn

    // Tìm vị trí đầu tiên của search term
    val firstMatchIndex = lowerText.indexOf(lowerQuery)
    if (firstMatchIndex == -1) {
        return buildAnnotatedString { append(text) }
    }

    // Nếu text ngắn hơn maxLength, hiển thị toàn bộ
    if (text.length <= maxLength) {
        return buildAnnotatedString {
            var lastIndex = 0

            while (true) {
                val index = lowerText.indexOf(lowerQuery, lastIndex)
                if (index == -1) {
                    append(text.substring(lastIndex))
                    break
                }

                append(text.substring(lastIndex, index))

                withStyle(
                    style = SpanStyle(
                        color = Color(0xFF24A85D),
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(text.substring(index, index + searchQuery.length))
                }

                lastIndex = index + searchQuery.length
            }
        }
    }

    // Text quá dài, format: "...[tối đa 4 ký tự trước][từ khóa][phần còn lại]"
    val prefixLength = minOf(4, firstMatchIndex) // Tối đa 4 ký tự trước từ khóa
    val ellipsisLength = if (firstMatchIndex > 4) 3 else 0 // "..." nếu cần thiết

    // Tính toán vị trí bắt đầu
    val startIndex = if (firstMatchIndex > 4) {
        firstMatchIndex - prefixLength
    } else {
        0
    }

    // Tính toán độ dài còn lại có thể hiển thị
    val usedLength = ellipsisLength + prefixLength + searchQuery.length
    val remainingLength = maxLength - usedLength

    // Vị trí kết thúc
    val endIndex = minOf(text.length, firstMatchIndex + searchQuery.length + remainingLength)

    val snippet = text.substring(startIndex, endIndex)
    val adjustedLowerText = snippet.lowercase()

    return buildAnnotatedString {
        // Thêm "..." nếu bắt đầu từ giữa text (sau 4 ký tự đầu)
        if (firstMatchIndex > 4) {
            append("...")
        }

        var lastIndex = 0

        while (true) {
            val index = adjustedLowerText.indexOf(lowerQuery, lastIndex)
            if (index == -1) {
                append(snippet.substring(lastIndex))
                break
            }

            append(snippet.substring(lastIndex, index))

            withStyle(
                style = SpanStyle(
                    color = Color(0xFF24A85D),
                    fontWeight = FontWeight.Bold
                )
            ) {
                append(snippet.substring(index, index + searchQuery.length))
            }

            lastIndex = index + searchQuery.length
        }
    }
}

@Composable
fun getAvatarColor(name: String): Color {
    val colors = listOf(
        Color(0xFF1976D2), // Blue
        Color(0xFF388E3C), // Green
        Color(0xFFE91E63), // Pink
        Color(0xFFFF9800), // Orange
        Color(0xFF9C27B0), // Purple
        Color(0xFF00ACC1), // Cyan
        Color(0xFFFF5722), // Deep Orange
        Color(0xFF795548), // Brown
        Color(0xFF607D8B), // Blue Grey
        Color(0xFF3F51B5)  // Indigo
    )
    return colors[abs(name.hashCode()) % colors.size]
}
