import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.f19.message.ui.viewmodel.MessageScreenViewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.LaunchedEffect
import androidx.core.content.ContextCompat
import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.ui.platform.LocalContext

@Composable
fun ConversationScreen(
    navController: NavController,
    viewModel: MessageScreenViewModel,
    phoneNumber: String
) {
    val context = LocalContext.current
    var hasSmsPermission by remember { mutableStateOf(
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
    ) }
    var showPermissionDialog by remember { mutableStateOf(!hasSmsPermission) }

    // Launcher để yêu cầu quyền
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasSmsPermission = isGranted
        showPermissionDialog = false
        if (isGranted) {
            // Tải lại danh sách tin nhắn khi quyền được cấp
            viewModel.loadConversations()
        }
    }

    // Tự động kiểm tra và tải tin nhắn nếu đã có quyền
    LaunchedEffect(hasSmsPermission) {
        if (hasSmsPermission) {
            viewModel.loadConversations()
        }
    }

    // Hiển thị dialog yêu cầu quyền nếu chưa có
    if (showPermissionDialog && !hasSmsPermission) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("Yêu cầu quyền truy cập SMS") },
            text = { Text("Ứng dụng cần quyền đọc SMS để hiển thị tin nhắn. Vui lòng cấp quyền để tiếp tục.") },
            confirmButton = {
                Button(
                    onClick = {
                        requestPermissionLauncher.launch(Manifest.permission.READ_SMS)
                    }
                ) {
                    Text("Cấp quyền")
                }
            },
            dismissButton = {
                Button(
                    onClick = { showPermissionDialog = false }
                ) {
                    Text("Hủy")
                }
            }
        )
    }

    val messages = viewModel.currentConversation.value ?: emptyList()
    var messageText by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        if (!hasSmsPermission) {
            Text(
                text = "Vui lòng cấp quyền đọc SMS để xem tin nhắn.",
                modifier = Modifier.padding(16.dp)
            )
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(messages) { message ->
                    Text(
                        text = "${if (message.isSent) "Bạn" else phoneNumber}: ${message.body}",
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
            OutlinedTextField(
                value = messageText,
                onValueChange = { messageText = it },
                label = { Text("Nhập tin nhắn") },
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxSize()
            )
            Button(
                onClick = {
                    if (messageText.isNotEmpty()) {
                        viewModel.sendMessage(phoneNumber, messageText)
                        messageText = ""
                    }
                },
                modifier = Modifier.padding(8.dp)
            ) {
                Text("Gửi")
            }
        }
    }
}