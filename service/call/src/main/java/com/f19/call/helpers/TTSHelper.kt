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
    private var isVietnameseSupported = false
    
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
        Log.d(TAG, "=== Initializing TTS ===")
        textToSpeech = TextToSpeech(context) { status ->
            Log.d(TAG, "TTS initialization callback with status: $status")
            if (status == TextToSpeech.SUCCESS) {
                // Thử set language tiếng Việt trước
                var result = textToSpeech?.setLanguage(Locale("vi", "VN"))
                
                // Kiểm tra xem tiếng Việt có được hỗ trợ không
                if (result == TextToSpeech.LANG_AVAILABLE || result == TextToSpeech.LANG_COUNTRY_AVAILABLE) {
                    isVietnameseSupported = true
                    Log.d(TAG, "Vietnamese TTS supported")
                } else {
                    // Nếu không hỗ trợ tiếng Việt, dùng tiếng Anh
                    result = textToSpeech?.setLanguage(Locale.US)
                    isVietnameseSupported = false
                    Log.d(TAG, "Vietnamese TTS not supported, using English")
                }
                
                if (result == TextToSpeech.LANG_AVAILABLE || result == TextToSpeech.LANG_COUNTRY_AVAILABLE) {
                    isReady = true
                    Log.d(TAG, "TTS is now ready")
                    onTTSReady?.invoke()
                    onTTSReady = null // Clear callback after execution
                } else {
                    Log.e(TAG, "TTS language setup failed")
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
                
            } else {
                Log.e(TAG, "TTS initialization failed with status: $status")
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

        // Luôn đọc TTS - nếu không có tên thì đọc số điện thoại
        if (!callerName.isNullOrBlank() && callerName != "VLO") {
            // Kiểm tra xem có phải tên thực sự hay số điện thoại
            val isRealName = callerName != phoneNumber && 
                            !callerName.matches(Regex("^[0-9+\\-\\s()]+$"))
            
            Log.d(TAG, "Name validation - isNullOrBlank: ${callerName.isNullOrBlank()}")
            Log.d(TAG, "Name validation - equals phone: ${callerName == phoneNumber}")
            Log.d(TAG, "Name validation - equals VLO: ${callerName == "VLO"}")
            Log.d(TAG, "Name validation - matches number regex: ${callerName.matches(Regex("^[0-9+\\-\\s()]+$"))}")
            Log.d(TAG, "Name validation - isRealName: $isRealName")
            
            val textToSpeak = if (isVietnameseSupported) {
                if (isRealName) {
                    "Cuộc gọi đến từ $callerName"
                } else {
                    // Chuyển số điện thoại thành chuỗi các chữ số riêng biệt
                    val formattedNumber = formatPhoneNumberForTTS(callerName)
                    "Cuộc gọi đến từ số $formattedNumber"
                }
            } else {
                if (isRealName) {
                    "Call from $callerName"
                } else {
                    // Chuyển số điện thoại thành chuỗi các chữ số riêng biệt
                    val formattedNumber = formatPhoneNumberForTTS(callerName)
                    "Call from number $formattedNumber"
                }
            }
            
            Log.d(TAG, "Text to speak: '$textToSpeak'")
            Log.d(TAG, "Vietnamese supported: $isVietnameseSupported")
            Log.d(TAG, "TextToSpeech instance: $textToSpeech")

            val result = textToSpeech?.speak(
                textToSpeak,
                TextToSpeech.QUEUE_FLUSH,
                null,
                UTTERANCE_ID
            )
            
            Log.d(TAG, "TTS speak result: $result")
        } else {
            Log.d(TAG, "CallerName is null/blank or VLO, skipping TTS: '$callerName'")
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
        
        val textToSpeak = if (isVietnameseSupported) {
            when (spamType?.uppercase()) {
                "SPAM" -> "Cảnh báo! Cuộc gọi spam"
                "SCAM" -> "Cảnh báo! Cuộc gọi lừa đảo"
                "FRAUD" -> "Cảnh báo! Cuộc gọi gian lận"
                else -> "Cảnh báo! Cuộc gọi đáng ngờ"
            }
        } else {
            when (spamType?.uppercase()) {
                "SPAM" -> "Warning! Spam call"
                "SCAM" -> "Warning! Scam call"
                "FRAUD" -> "Warning! Fraud call"
                else -> "Warning! Suspicious call"
            }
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
        
        val textToSpeak = if (isVietnameseSupported) {
            "Cuộc gọi đến từ liên hệ $contactName"
        } else {
            "Call from contact $contactName"
        }
        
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
    
    /**
     * Kiểm tra xem tiếng Việt có được hỗ trợ không
     */
    fun isVietnameseSupported(): Boolean = isVietnameseSupported
    
    /**
     * Format số điện thoại để TTS đọc từng chữ số
     */
    private fun formatPhoneNumberForTTS(phoneNumber: String): String {
        return phoneNumber
            .replace("+", "cộng ")
            .replace("-", " gạch ")
            .replace(" ", " ")
            .toCharArray()
            .filter { it.isDigit() || it == '+' }
            .joinToString(" ") { digit ->
                when (digit) {
                    '0' -> "không"
                    '1' -> "một"
                    '2' -> "hai"
                    '3' -> "ba"
                    '4' -> "bốn"
                    '5' -> "năm"
                    '6' -> "sáu"
                    '7' -> "bảy"
                    '8' -> "tám"
                    '9' -> "chín"
                    '+' -> "cộng"
                    else -> digit.toString()
                }
            }
    }
}
