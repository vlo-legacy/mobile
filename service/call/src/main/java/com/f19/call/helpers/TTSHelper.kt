package com.f19.call.helpers

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale

/**
 * Helper class để đọc tên người gọi đến bằng Text-to-Speech
 */
class TTSHelper(private val context: Context) {
    
    private var textToSpeech: TextToSpeech? = null
    private var isReady = false
    private var onTTSReady: (() -> Unit)? = null
    
    companion object {
        private const val TAG = "TTSHelper"
        private const val UTTERANCE_ID = "caller_name_utterance"
    }
    
    init {
        initializeTTS()
    }
    
    /**
     * Khởi tạo Text-to-Speech
     */
    private fun initializeTTS() {
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Thử set language tiếng Việt trước
                var result = textToSpeech?.setLanguage(Locale("vi", "VN"))
                
                // Nếu không hỗ trợ tiếng Việt, dùng tiếng Anh
                if (result == TextToSpeech.LANG_NOT_SUPPORTED || result == TextToSpeech.LANG_MISSING_DATA) {
                    result = textToSpeech?.setLanguage(Locale.US)
                }
                
                if (result == TextToSpeech.LANG_AVAILABLE || result == TextToSpeech.LANG_COUNTRY_AVAILABLE) {
                    isReady = true
                    onTTSReady?.invoke()
                }
                // Set utterance progress listener
                textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        Log.d(TAG, "TTS started: $utteranceId")
                    }
                    
                    override fun onDone(utteranceId: String?) {
                        Log.d(TAG, "TTS completed: $utteranceId")
                    }
                    
                    override fun onError(utteranceId: String?) {
                        Log.e(TAG, "TTS error: $utteranceId")
                    }
                })
                
            }
        }
    }
    
    /**
     * Đọc tên người gọi đến
     * @param callerName Tên người gọi
     * @param phoneNumber Số điện thoại (fallback nếu không có tên)
     */
    fun speakCallerName(callerName: String?, phoneNumber: String) {
        if (!isReady) {
            Log.w(TAG, "TTS not ready yet, queuing request")
            onTTSReady = { speakCallerName(callerName, phoneNumber) }
            return
        }

        // Chỉ đọc khi có tên thực sự (không phải số điện thoại hoặc "VLO")
        if (!callerName.isNullOrBlank() && 
            callerName != phoneNumber && 
            callerName != "VLO" &&
            !callerName.matches(Regex("^[0-9+\\-\\s()]+$"))) {
            val textToSpeak = "Cuộc gọi đến từ $callerName được định danh bởi VLO"
            Log.d(TAG, "Speaking: $textToSpeak")
            
            textToSpeech?.speak(
                textToSpeak,
                TextToSpeech.QUEUE_FLUSH,
                null,
                UTTERANCE_ID
            )
        } else {
            Log.d(TAG, "No real name provided (name: '$callerName'), skipping TTS")
        }
    }
    
    /**
     * Đọc thông báo spam
     * @param spamType Loại spam
     */
    fun speakSpamAlert(spamType: String?) {
        if (!isReady) {
            Log.w(TAG, "TTS not ready yet, queuing request")
            onTTSReady = { speakSpamAlert(spamType) }
            return
        }
        
        val textToSpeak = when (spamType?.uppercase()) {
            "SPAM" -> "Cảnh báo! Cuộc gọi spam"
            "SCAM" -> "Cảnh báo! Cuộc gọi lừa đảo"
            "FRAUD" -> "Cảnh báo! Cuộc gọi gian lận"
            else -> "Cảnh báo! Cuộc gọi đáng ngờ"
        }
        
        Log.d(TAG, "Speaking spam alert: $textToSpeak")
        
        textToSpeech?.speak(
            textToSpeak,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "spam_alert_utterance"
        )
    }
    
    /**
     * Đọc thông báo liên hệ trong danh bạ
     * @param contactName Tên liên hệ
     */
    fun speakContactCall(contactName: String) {
        if (!isReady) {
            Log.w(TAG, "TTS not ready yet, queuing request")
            onTTSReady = { speakContactCall(contactName) }
            return
        }
        
        val textToSpeak = "Cuộc gọi đến từ liên hệ $contactName"
        
        Log.d(TAG, "Speaking contact call: $textToSpeak")
        
        textToSpeech?.speak(
            textToSpeak,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "contact_call_utterance"
        )
    }
    
    /**
     * Dừng TTS
     */
    fun stop() {
        textToSpeech?.stop()
    }
    
    /**
     * Giải phóng tài nguyên
     */
    fun shutdown() {
        textToSpeech?.shutdown()
        textToSpeech = null
        isReady = false
    }
    
    /**
     * Kiểm tra TTS có sẵn sàng không
     */
    fun isTTSReady(): Boolean = isReady
}
