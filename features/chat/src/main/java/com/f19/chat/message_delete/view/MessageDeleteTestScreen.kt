package com.f19.chat.message_delete.view

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.chat.message_delete.util.MessageDeleteUtil
import com.f19.chat.message_delete.viewmodel.MessageDeleteViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageDeleteTestScreen(
    navController: NavController,
    viewModel: MessageDeleteViewModel
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    
    // Danh sách tin nhắn test
    var testMessages by remember { mutableStateOf(listOf<TestMessage>()) }
    
    // Tạo tin nhắn test mới
    fun createTestMessage(type: String) {
        val messageId = "test_${System.currentTimeMillis()}"
        val message = TestMessage(
            id = messageId,
            content = "Tin nhắn $type test - ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())}",
            type = type,
            createdAt = Date()
        )
        
        testMessages = testMessages + message
        
        // Lên lịch xóa tin nhắn
        val deleteOption = if (type == "OTP") state.otpDeleteOption else state.spamDeleteOption
        MessageDeleteUtil.scheduleMessageDelete(context, messageId, type, deleteOption)
        
        Log.d("TestScreen", "Created $type message: $messageId, will delete in: $deleteOption")
    }
    
    // Xóa tin nhắn khỏi danh sách (được gọi khi auto delete)
    fun removeMessage(messageId: String) {
        testMessages = testMessages.filter { it.id != messageId }
        Log.d("TestScreen", "Removed message: $messageId")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Test Auto Delete",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333)
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Settings section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Cài đặt xóa tự động:",
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF333333)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("OTP: ${state.otpDeleteOption}")
                    Text("Spam: ${state.spamDeleteOption}")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Test buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { createTestMessage("OTP") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF24A85D))
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tạo OTP")
                }
                
                Button(
                    onClick = { createTestMessage("SPAM") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B6B))
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tạo Spam")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Messages list
            Text(
                text = "Tin nhắn hiện tại (${testMessages.size}):",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333)
                )
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyColumn {
                items(testMessages) { message ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (message.type == "OTP") 
                                Color(0xFFE8F5E8) else Color(0xFFFFF0F0)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = message.type,
                                    style = TextStyle(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (message.type == "OTP") 
                                            Color(0xFF24A85D) else Color(0xFFFF6B6B)
                                    )
                                )
                                Text(
                                    text = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                                        .format(message.createdAt),
                                    style = TextStyle(
                                        fontSize = 12.sp,
                                        color = Color(0xFF666666)
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = message.content,
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    color = Color(0xFF333333)
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "ID: ${message.id}",
                                style = TextStyle(
                                    fontSize = 10.sp,
                                    color = Color(0xFF999999)
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

// Data class cho tin nhắn test
data class TestMessage(
    val id: String,
    val content: String,
    val type: String, // "OTP" hoặc "SPAM"
    val createdAt: Date
) 