# Hướng dẫn Setup Hệ thống Import Spam

## Tổng quan

Hệ thống này đã được cấu hình để tự động import 10 triệu số spam từ API vào local database ngay cả khi app đóng. Sử dụng WorkManager để đảm bảo task chạy background và tự động retry khi fail.

## Các thành phần đã được cấu hình

### 1. TrueCallerApplication
- Khởi động import khi app startup
- Khởi động import khi app terminate
- Cấu hình WorkManager với SpamImportWorkerFactory

### 2. MainActivity
- Log khi app pause/destroy để đảm bảo import tiếp tục
- WorkManager tự động chạy background task

### 3. HomeContainerViewModel
- Khởi động import khi vào màn home
- Observe progress real-time
- Cleanup khi ViewModel destroy

### 4. SpamImportManager
- API chính để tương tác với hệ thống
- Start, stop, reset import
- Immediate import khi app đóng

### 5. SpamSyncScheduler
- Quản lý việc schedule task với constraints
- Network, battery, device idle constraints
- Backoff policy cho retry
- Immediate import khi app đóng

## Cách hoạt động

### 1. Khi app khởi động
```kotlin
// TrueCallerApplication.onCreate()
spamImportManager.startImport()
```

### 2. Khi app đóng
```kotlin
// TrueCallerApplication.onTerminate()
spamImportManager.startImmediateImport()
```

### 3. Khi vào màn home
```kotlin
// HomeContainerViewModel.init()
startBackgroundSpamImport()
```

### 4. Background task
- WorkManager tự động chạy SpamImportWorker
- Import 10 triệu records với batch processing
- Rate limiting để tránh overwhelm server
- Progress tracking real-time

## Constraints

### 1. Network
- Yêu cầu có kết nối internet
- Tự động retry khi mất network

### 2. Battery
- Cho phép chạy ngay cả khi pin yếu
- Không yêu cầu sạc pin

### 3. Device Idle
- Cho phép chạy ngay cả khi device đang sử dụng
- Không yêu cầu device idle

## Retry Policy

### 1. Backoff
- Exponential backoff
- Initial delay: 5-10 minutes
- Max retries: Không giới hạn

### 2. Constraints
- Network connected
- Battery not low (optional)
- Device not idle (optional)

## Progress Tracking

### 1. Real-time Progress
```kotlin
spamImportManager.getProgressStateFlow().collect { progress ->
    Log.d("Progress", "Pages: ${progress.currentPage}/${progress.totalPages}")
    Log.d("Progress", "Records: ${progress.importedRecords}/${progress.totalRecords}")
    Log.d("Progress", "Percentage: ${progress.progressPercentage}%")
}
```

### 2. Status Check
```kotlin
val status = spamImportManager.getImportStatus()
Log.d("Status", "Importing: ${status.isImporting}")
Log.d("Status", "Progress: ${status.formattedProgress}")
Log.d("Status", "Time remaining: ${status.formattedTimeRemaining}")
```

## Logs

Hệ thống log chi tiết để debug:

```
TrueCallerApplication: Starting background spam import on app startup...
SpamImportManager: Starting spam import...
SpamSyncScheduler: Scheduled initial spam import with constraints
SpamImportWorker: Starting spam list import for 10M records...
SpamListImporter: Start fetching 10M spam records: total=10000000, pages=1000
SpamListImporter: Processing 1000 pages in 10 batches
SpamListImporter: Processing batch 1/10 (pages 0-99)
SpamListImporter: Successfully processed page 0, imported 10000 records
SpamImportProgress: Progress: 1 pages, 10000 records
...
```

## Troubleshooting

### 1. Task không chạy
- Kiểm tra network connection
- Kiểm tra WorkManager constraints
- Xem logs để debug

### 2. Import bị dừng giữa chừng
- Kiểm tra battery optimization settings
- Kiểm tra background app restrictions
- Xem logs để debug

### 3. Memory issues
- Hệ thống sử dụng batch processing
- Rate limiting để tránh overwhelm
- Progress persistence để survive restart

## Testing

### 1. Force start import
```kotlin
spamImportManager.forceStartImport()
```

### 2. Stop import
```kotlin
spamImportManager.stopImport()
```

### 3. Reset import flag
```kotlin
spamImportManager.resetImportFlag()
```

### 4. Check status
```kotlin
val isImporting = spamImportManager.isCurrentlyImporting()
val progress = spamImportManager.getCurrentProgress()
```

## Lưu ý quan trọng

1. **Memory Management**: Sử dụng batch processing để tránh memory overflow
2. **Rate Limiting**: Delay giữa các request để không overwhelm server
3. **Progress Persistence**: Progress được lưu vào SharedPreferences để survive app restart
4. **Background Execution**: Task chạy ngầm ngay cả khi app đóng
5. **Automatic Retry**: Tự động retry khi fail với exponential backoff
6. **Index Optimization**: Đã thêm index cho trường phone trong BlockContactEntity

## Kết quả mong đợi

Sau khi setup, khi đóng app:
1. WorkManager sẽ tự động chạy SpamImportWorker
2. Import 10 triệu số spam vào local database
3. Dung lượng app sẽ tăng do có thêm data
4. Progress được track real-time
5. Task chạy ngầm ngay cả khi app đóng 