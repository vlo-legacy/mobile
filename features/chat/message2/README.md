# Message2 Module

Module này cung cấp màn hình nhắn tin mới sử dụng Jetpack Compose, được thiết kế dựa trên logic và UI của project Messages cũ.

## Tính năng

- **Hiển thị tin nhắn**: Load và hiển thị tin nhắn từ database SMS/MMS
- **Gửi tin nhắn**: Gửi tin nhắn SMS mới
- **Đính kèm file**: Hỗ trợ đính kèm ảnh, file, liên hệ
- **Lên lịch gửi**: Lên lịch gửi tin nhắn
- **Quản lý cuộc trò chuyện**: Đổi tên, xóa, lưu trữ cuộc trò chuyện
- **Chặn số**: Chặn số điện thoại không mong muốn

## Cấu trúc

```
message2/
├── model/           # Data classes cho Message, Conversation, Participant
├── state/           # State management cho UI
├── event/           # Events từ UI đến ViewModel
├── viewmodel/       # Business logic và data management
├── view/            # Compose UI components
└── navigation/      # Navigation setup
```

## Cách sử dụng

### 1. Navigation

```kotlin
// Trong NavGraph
composable("message2/{threadId}") { backStackEntry ->
    val threadId = backStackEntry.arguments?.getString("threadId") ?: ""
    Message2Router(navController = navController, threadId = threadId)
}

// Navigate to message screen
navController.navigate("message2/$threadId")
```

### 2. ViewModel

```kotlin
@HiltViewModel
class Message2ViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel()

// Sử dụng trong Compose
val viewModel: Message2ViewModel = hiltViewModel()
val state by viewModel.state.collectAsState()

// Gửi event
viewModel.onEvent(Message2Event.SendMessage("Hello"))
```

### 3. State Management

```kotlin
data class Message2State(
    val messages: List<Message> = emptyList(),
    val conversationTitle: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    // ... other properties
)
```

## Permissions

Module này yêu cầu các quyền sau:

```xml
<uses-permission android:name="android.permission.READ_SMS" />
<uses-permission android:name="android.permission.RECEIVE_SMS" />
<uses-permission android:name="android.permission.SEND_SMS" />
<uses-permission android:name="android.permission.READ_CONTACTS" />
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
```

## Dependencies

Module này phụ thuộc vào:

- `:core:common` - Common utilities
- `:core:designsystem` - Design system components
- `:core:domain` - Domain layer
- `:core:local` - Local database
- `:core:network` - Network layer
- `:core:notification` - Notification handling
- `:core:remote` - Remote data sources
- `:core:resource` - Resource management
- `:core:model` - Data models
- `:core:l10n` - Localization

## Logic Load Tin Nhắn

Module sử dụng logic tương tự project Messages cũ:

1. **Load Conversation Info**: Lấy thông tin cuộc trò chuyện từ `content://mms-sms/conversations/{threadId}`
2. **Load Participants**: Lấy danh sách người tham gia từ `content://mms-sms/canonical-addresses/{recipientId}`
3. **Load SMS Messages**: Lấy tin nhắn SMS từ `content://sms` với filter theo `THREAD_ID`
4. **Load MMS Messages**: Lấy tin nhắn MMS từ `content://mms` với filter theo `THREAD_ID`
5. **Mark as Read**: Đánh dấu tin nhắn đã đọc khi hiển thị

## UI Components

- `Message2Screen`: Màn hình chính
- `MessageItem`: Component hiển thị từng tin nhắn
- `MessageInputArea`: Khu vực nhập tin nhắn
- `AttachmentPicker`: Chọn loại đính kèm
- `AttachmentButton`: Nút đính kèm

## Tương lai

- [ ] Implement pagination cho tin nhắn cũ
- [ ] Support cho MMS attachments
- [ ] Voice messages
- [ ] Message encryption
- [ ] Backup/restore messages
- [ ] Message search
- [ ] Message reactions
