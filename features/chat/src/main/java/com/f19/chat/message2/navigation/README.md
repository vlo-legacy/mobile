# Message2RouteHelper

Helper class để tạo route cho Message2Screen với đầy đủ tham số, tương thích với cách sử dụng của project cũ.

## Cách sử dụng

### 1. **Tạo route đơn giản (chỉ với threadId)**

```kotlin
// Từ String
val route = Message2RouteHelper.createSimpleRoute("123")
// Kết quả: "message2/123"

// Từ Long
val route = Message2RouteHelper.createSimpleRoute(123L)
// Kết quả: "message2/123"
```

### 2. **Tạo route với đầy đủ tham số**

```kotlin
val route = Message2RouteHelper.createRoute(
    threadId = "123",
    threadTitle = "Tên liên hệ",
    threadText = "Tin nhắn sẵn có",
    threadNumber = "+84123456789",
    searchedMessageId = 456L,
    isRecycleBin = false,
    isLaunchedFromShortcut = false
)
// Kết quả: "message2/123?threadTitle=Tên liên hệ&threadText=Tin nhắn sẵn có&threadNumber=+84123456789&searchedMessageId=456"
```

### 3. **Tạo route từ conversation object (tương tự project cũ)**

```kotlin
val route = Message2RouteHelper.createRouteFromConversation(
    threadId = conversation.threadId,
    title = conversation.title,
    isRecycleBin = false
)
// Kết quả: "message2/123?threadTitle=Tên liên hệ"
```

### 4. **Tạo route cho cuộc hội thoại mới**

```kotlin
val route = Message2RouteHelper.createRouteForNewConversation(
    phoneNumber = "+84123456789",
    name = "Tên liên hệ",
    initialText = "Tin nhắn ban đầu"
)
// Kết quả: "message2/+84123456789?threadTitle=Tên liên hệ&threadText=Tin nhắn ban đầu&threadNumber=+84123456789"
```

### 5. **Tạo route từ threadId (tương thích với cách cũ)**

```kotlin
val route = Message2RouteHelper.createRouteFromThreadId(123L)
// Kết quả: "message2/123"
```

## Ví dụ thực tế

### **Từ ConversationScreen (đã cập nhật)**

```kotlin
ConversationItem(
    conversation = conversation,
    onClick = {
        if (!state.selectionMode) {
            // Sử dụng Message2RouteHelper để tạo route với đầy đủ tham số
            val route = Message2RouteHelper.createRoute(
                threadId = conversation.threadId.toString(),
                threadTitle = conversation.contactName ?: conversation.phoneNumber
            )
            navController.navigate(route)
        } else {
            viewModel.onEvent(ConversationEvent.SelectItem(conversation.threadId))
        }
    }
)
```

### **Từ CreateMessageScreen**

```kotlin
// Khi tạo cuộc hội thoại mới
val route = Message2RouteHelper.createRouteForNewConversation(
    phoneNumber = phoneNumber,
    name = contactName,
    initialText = initialMessage
)
navController.navigate(route)
```

### **Từ SearchMessageScreen**

```kotlin
// Khi click vào kết quả tìm kiếm
val route = Message2RouteHelper.createRoute(
    threadId = result.threadId.toString(),
    searchedMessageId = result.messageId
)
navController.navigate(route)
```

## So sánh với Project Cũ

### **Trước (Intent-based)**:
```kotlin
Intent(this, ThreadActivity::class.java).apply {
    putExtra(THREAD_ID, conversation.threadId)
    putExtra(THREAD_TITLE, conversation.title)
    startActivity(this)
}
```

### **Sau (Compose Navigation)**:
```kotlin
val route = Message2RouteHelper.createRouteFromConversation(
    threadId = conversation.threadId,
    title = conversation.title
)
navController.navigate(route)
```

## Lưu ý

1. **ThreadId**: Phải là String trong route, nhưng helper functions hỗ trợ cả String và Long
2. **URL Encoding**: Các ký tự đặc biệt trong tham số sẽ được encode tự động
3. **Null Safety**: Các tham số null sẽ không được thêm vào route
4. **Tương thích**: Route được tạo tương thích với Destination.Message2 đã định nghĩa

## Testing

File test `Message2RouteHelperTest.kt` chứa các test case để đảm bảo helper functions hoạt động đúng:

```bash
./gradlew test --tests "com.f19.chat.message2.navigation.Message2RouteHelperTest"
```
