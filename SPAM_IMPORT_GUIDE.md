# Hướng dẫn sử dụng hệ thống Import 10 triệu số Spam

## Tổng quan

Hệ thống này cho phép chạy ngầm call API để lưu 10 triệu số spam vào database ngay cả khi app đóng. Sử dụng WorkManager để đảm bảo task chạy background và tự động retry khi fail.

## Các thành phần chính

### 1. SpamImportWorker
- Worker chính để chạy background task
- Tích hợp với SpamListImporter để xử lý 10 triệu records
- Tự động retry khi fail

### 2. SpamListImporter
- Xử lý logic import với batch processing
- Rate limiting để tránh overwhelm server
- Progress tracking

### 3. SpamSyncScheduler
- Quản lý việc schedule task với constraints
- Network, battery, device idle constraints
- Backoff policy cho retry

### 4. SpamImportProgressTracker
- Theo dõi tiến độ import real-time
- Lưu trữ progress vào SharedPreferences
- StateFlow để observe progress

### 5. SpamImportManager
- API chính để tương tác với hệ thống
- Start, stop, reset import
- Lấy trạng thái và progress

## Cách sử dụng

### 1. Khởi động import

```kotlin
@Inject
lateinit var spamImportManager: SpamImportManager

// Bắt đầu import
spamImportManager.startImport()

// Force import (bỏ qua cache)
spamImportManager.forceStartImport()
```

### 2. Theo dõi progress

```kotlin
// Observe progress real-time
spamImportManager.getProgressStateFlow().collect { progress ->
    Log.d("Progress", "Pages: ${progress.currentPage}/${progress.totalPages}")
    Log.d("Progress", "Records: ${progress.importedRecords}/${progress.totalRecords}")
    Log.d("Progress", "Percentage: ${progress.progressPercentage}%")
}

// Lấy trạng thái hiện tại
val status = spamImportManager.getImportStatus()
Log.d("Status", "Importing: ${status.isImporting}")
Log.d("Status", "Progress: ${status.formattedProgress}")
Log.d("Status", "Time remaining: ${status.formattedTimeRemaining}")
```

### 3. Dừng import

```kotlin
// Dừng tất cả task đang chạy
spamImportManager.stopImport()

// Reset để có thể import lại
spamImportManager.resetImportFlag()
```

### 4. Kiểm tra trạng thái

```kotlin
// Kiểm tra có đang import không
val isImporting = spamImportManager.isCurrentlyImporting()

// Lấy progress hiện tại
val progress = spamImportManager.getCurrentProgress()
```

## Cấu hình

### 1. Constraints
- **Network**: Yêu cầu có kết nối internet
- **Battery**: Cho phép chạy ngay cả khi pin yếu
- **Device Idle**: Cho phép chạy ngay cả khi device đang sử dụng

### 2. Batch Processing
- **Batch Size**: 100 pages mỗi batch
- **Delay between pages**: 50ms
- **Delay between batches**: 1000ms

### 3. Retry Policy
- **Backoff**: Exponential
- **Initial delay**: 10 minutes
- **Max retries**: Không giới hạn

## Logs

Hệ thống log chi tiết để debug:

```
SpamImportWorker: Starting spam list import for 10M records...
SpamListImporter: Start fetching 10M spam records: total=10000000, pages=1000
SpamListImporter: Processing 1000 pages in 10 batches
SpamListImporter: Processing batch 1/10 (pages 0-99)
SpamListImporter: Successfully processed page 0, imported 10000 records
SpamImportProgress: Progress: 1 pages, 10000 records
...
```

## Lưu ý quan trọng

1. **Memory Management**: Sử dụng batch processing để tránh memory overflow
2. **Rate Limiting**: Delay giữa các request để không overwhelm server
3. **Progress Persistence**: Progress được lưu vào SharedPreferences để survive app restart
4. **Background Execution**: Task chạy ngầm ngay cả khi app đóng
5. **Automatic Retry**: Tự động retry khi fail với exponential backoff

## Troubleshooting

### Task không chạy
- Kiểm tra network connection
- Kiểm tra WorkManager constraints
- Xem logs để debug

### Import bị dừng giữa chừng
- Kiểm tra battery optimization settings
- Kiểm tra app background restrictions
- Sử dụng `forceStartImport()` để restart

### Performance issues
- Giảm batch size nếu cần
- Tăng delay giữa các request
- Kiểm tra database performance

## API Endpoints

Hệ thống sử dụng các API sau:
- `GET /spam-list` - Lấy danh sách spam với pagination
- Parameters: `version`, `appVersion`, `page`, `size`
- Response: Encrypted data cần decrypt với AES key 