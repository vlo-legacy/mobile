package com.f19.call.csv

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.f19.call.extensions.blockContactBasicDB
import com.f19.call.extensions.blockContactMaxDB
import com.f19.call.extensions.blockContactOffDB
import com.f19.local.model.BlockContactEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Data class để track progress của từng file
 */
data class CSVImportProgress(
    val fileName: String,
    val databaseType: DatabaseType,
    val totalLines: Long = 0,
    val importedLines: Long = 0,
    val lastBatchIndex: Int = 0,
    val isCompleted: Boolean = false,
    val lastError: String? = null
)

/**
 * Enum cho các loại database
 */
enum class DatabaseType(val fileName: String) {
    BASIC("csv_data/phones_BASIC_1.1.csv"),
    MAX("csv_data/phones_MAX_1.1.csv"),
    OFF("csv_data/phones_OFF_1.1.csv")
}

@Singleton
class CSVImportManager @Inject constructor() {

    companion object {
        private const val TAG = "CSVImportManager"
        private const val BATCH_SIZE = 3000 // Tối ưu cho 40MB data
        private const val PROGRESS_PREFS = "csv_import_progress"
        private const val CHECKPOINT_INTERVAL = 5000 // Save progress mỗi 5000 records
        
        // Mapping file CSV với database type
        private val DATABASE_MAPPINGS = listOf(
            DatabaseType.BASIC,
            DatabaseType.MAX,
            DatabaseType.OFF
        )
    }

    /**
     * Import tất cả CSV files vào Room database với resume capability
     */
    suspend fun importAllCSVFiles(context: Context) = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Starting CSV import for ${DATABASE_MAPPINGS.size} files...")

            val startTime = System.currentTimeMillis()
            var totalImported = 0

            // Lấy progress hiện tại
            val currentProgress = loadImportProgress(context)
            Log.d(TAG, "Loaded progress: ${currentProgress.size} files tracked")

            DATABASE_MAPPINGS.forEach { dbType ->
                val progress = currentProgress[dbType.fileName] ?: CSVImportProgress(
                    fileName = dbType.fileName,
                    databaseType = dbType
                )

                if (!progress.isCompleted) {
                    Log.d(TAG, "Importing ${dbType.name}: ${dbType.fileName}")
                    Log.d(TAG, "Resume from batch ${progress.lastBatchIndex}, imported ${progress.importedLines} lines")

                    val fileStartTime = System.currentTimeMillis()
                    val imported = importSingleCSVFileWithResume(context, dbType, progress)
                    val fileTime = System.currentTimeMillis() - fileStartTime

                    totalImported += imported

                    Log.d(TAG, "File ${dbType.fileName}: imported $imported records in ${fileTime}ms")

                    // Mark as completed
                    saveFileProgress(context, progress.copy(
                        isCompleted = true,
                        lastError = null
                    ))

                    // Small delay để tránh overload
                    delay(100)
                } else {
                    Log.d(TAG, "File ${dbType.fileName} already completed, skipping...")
                }
            }

            val totalTime = System.currentTimeMillis() - startTime
            Log.d(TAG, "CSV import completed! Total: $totalImported records in ${totalTime}ms")

            // Lưu flag đã import tất cả
            saveImportFlag(context, true)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to import CSV files", e)
            // Lưu error vào progress để debug
            saveErrorToProgress(context, e.message)
            throw e
        }
    }

    /**
     * Import một file CSV với resume capability
     */
    private suspend fun importSingleCSVFileWithResume(
        context: Context, 
        dbType: DatabaseType, 
        initialProgress: CSVImportProgress
    ): Int {
        return try {
            // Clear database chỉ khi bắt đầu import file mới (chưa có progress)
            if (initialProgress.importedLines == 0L) {
                clearDatabaseByType(context, dbType)
                Log.d(TAG, "Cleared ${dbType.name} database")
            }

            context.assets.open(dbType.fileName).use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    
                    // Skip header line
                    reader.readLine()
                    
                    val batch = mutableListOf<BlockContactEntity>()
                    var totalImported = 0
                    var currentLineIndex = 0
                    var currentBatchIndex = 0
                    var skippedLines = 0
                    
                    // Skip lines đã import trước đó
                    repeat(initialProgress.importedLines.toInt()) {
                        reader.readLine()?.let { skippedLines++ }
                    }
                    
                    currentBatchIndex = initialProgress.lastBatchIndex
                    Log.d(TAG, "Skipped $skippedLines lines, starting from batch $currentBatchIndex")

                    // Đọc từng dòng và xử lý trong coroutine context
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        line?.let { currentLine ->
                            if (currentLine.isNotBlank()) {
                                parseCsvLine(currentLine)?.let { entity ->
                                    batch.add(entity)
                                    currentLineIndex++

                                    if (batch.size >= BATCH_SIZE) {
                                        // Insert batch vào database tương ứng
                                        insertBatchToDatabase(context, dbType, batch)
                                        totalImported += batch.size
                                        currentBatchIndex++
                                        batch.clear()

                                        // Save checkpoint progress
                                        if (totalImported % CHECKPOINT_INTERVAL == 0) {
                                            val progress = initialProgress.copy(
                                                importedLines = initialProgress.importedLines + currentLineIndex,
                                                lastBatchIndex = currentBatchIndex
                                            )
                                            saveFileProgress(context, progress)
                                            Log.d(TAG, "${dbType.fileName}: checkpoint saved at $totalImported records")
                                        }

                                        // Log progress
                                        if (totalImported % 10000 == 0) {
                                            Log.d(TAG, "${dbType.fileName}: imported $totalImported records...")
                                        }

                                        // Small delay để tránh ANR
                                        delay(5)
                                    }
                                }
                            }
                        }
                    }

                    // Insert remaining records
                    if (batch.isNotEmpty()) {
                        insertBatchToDatabase(context, dbType, batch)
                        totalImported += batch.size
                    }

                    Log.d(TAG, "${dbType.fileName}: processed $currentLineIndex new lines, imported $totalImported records")
                    totalImported
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to import file: ${dbType.fileName}", e)
            // Save error to progress
            saveFileProgress(context, initialProgress.copy(
                lastError = e.message
            ))
            throw e
        }
    }
    
    /**
     * Insert batch vào database tương ứng sử dụng Context extensions
     */
    private suspend fun insertBatchToDatabase(context: Context, dbType: DatabaseType, batch: List<BlockContactEntity>) {
        when (dbType) {
            DatabaseType.BASIC -> context.blockContactBasicDB.insertAll(batch)
            DatabaseType.MAX -> context.blockContactMaxDB.insertAll(batch) 
            DatabaseType.OFF -> context.blockContactOffDB.insertAll(batch)
        }
    }
    
    /**
     * Clear database theo type sử dụng Context extensions
     */
    private suspend fun clearDatabaseByType(context: Context, dbType: DatabaseType) {
        when (dbType) {
            DatabaseType.BASIC -> context.blockContactBasicDB.clearAll()
            DatabaseType.MAX -> context.blockContactMaxDB.clearAll()
            DatabaseType.OFF -> context.blockContactOffDB.clearAll()
        }
    }

    /**
     * Parse CSV line thành BlockContactEntity
     * Format: phone,name,spamType,type,countryCode,score
     */
    private fun parseCsvLine(line: String): BlockContactEntity? {
        return try {
            val parts = line.split(",")
            if (parts.size >= 6) {
                BlockContactEntity(
                    phone = parts[0].trim(),
                    name = parts[1].trim(),
                    spamType = parts[2].trim(),
                    type = parts[3].trim(),
                    countryCode = parts[4].trim(),
                    score = parts[5].trim().toDoubleOrNull() ?: 0.0
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to parse line: $line", e)
            null
        }
    }

    /**
     * Load import progress cho tất cả files
     */
    private fun loadImportProgress(context: Context): Map<String, CSVImportProgress> {
        val prefs = getProgressPrefs(context)
        val progressMap = mutableMapOf<String, CSVImportProgress>()
        
        DATABASE_MAPPINGS.forEach { dbType ->
            val fileName = dbType.fileName
            val importedLines = prefs.getLong("${fileName}_imported_lines", 0)
            val lastBatchIndex = prefs.getInt("${fileName}_last_batch", 0)
            val isCompleted = prefs.getBoolean("${fileName}_completed", false)
            val lastError = prefs.getString("${fileName}_error", null)
            
            progressMap[fileName] = CSVImportProgress(
                fileName = fileName,
                databaseType = dbType,
                importedLines = importedLines,
                lastBatchIndex = lastBatchIndex,
                isCompleted = isCompleted,
                lastError = lastError
            )
        }
        
        return progressMap
    }
    
    /**
     * Save progress cho một file
     */
    private fun saveFileProgress(context: Context, progress: CSVImportProgress) {
        val prefs = getProgressPrefs(context)
        val fileName = progress.fileName
        
        prefs.edit()
            .putLong("${fileName}_imported_lines", progress.importedLines)
            .putInt("${fileName}_last_batch", progress.lastBatchIndex)
            .putBoolean("${fileName}_completed", progress.isCompleted)
            .putString("${fileName}_error", progress.lastError)
            .apply()
            
        Log.d(TAG, "Saved progress for $fileName: ${progress.importedLines} lines, batch ${progress.lastBatchIndex}")
    }
    
    /**
     * Save error message to progress
     */
    private fun saveErrorToProgress(context: Context, errorMessage: String?) {
        val prefs = getProgressPrefs(context)
        prefs.edit().putString("last_global_error", errorMessage).apply()
    }
    
    /**
     * Get progress SharedPreferences
     */
    private fun getProgressPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PROGRESS_PREFS, Context.MODE_PRIVATE)
    }

    /**
     * Kiểm tra đã import CSV chưa
     */
    fun isCSVImported(context: Context): Boolean {
        val prefs = context.getSharedPreferences("csv_import_prefs", Context.MODE_PRIVATE)
        return prefs.getBoolean("csv_imported", false)
    }

    /**
     * Lưu flag đã import
     */
    private fun saveImportFlag(context: Context, imported: Boolean) {
        val prefs = context.getSharedPreferences("csv_import_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("csv_imported", imported).apply()
    }

    /**
     * Reset import flag và progress (để import lại từ đầu)
     */
    fun resetImportFlag(context: Context) {
        saveImportFlag(context, false)
        
        // Clear tất cả progress
        val progressPrefs = getProgressPrefs(context)
        progressPrefs.edit().clear().apply()
        
        Log.d(TAG, "Reset import flags and progress")
    }
    
    /**
     * Get import progress summary
     */
    fun getImportProgressSummary(context: Context): String {
        val progressMap = loadImportProgress(context)
        val summary = StringBuilder("CSV Import Progress:\n")
        
        DATABASE_MAPPINGS.forEach { dbType ->
            val progress = progressMap[dbType.fileName]
            if (progress != null) {
                summary.append("${dbType.name}: ${progress.importedLines} lines")
                if (progress.isCompleted) {
                    summary.append(" (COMPLETED)")
                } else if (progress.lastError != null) {
                    summary.append(" (ERROR: ${progress.lastError})")
                }
                summary.append("\n")
            }
        }
        
        return summary.toString()
    }
}