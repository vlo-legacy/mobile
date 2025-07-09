package com.f19.call.helpers

import android.content.Context
import com.f19.call.extensions.blockContactDB
import android.os.Handler
import android.os.Looper

class SpamHelper(val context: Context) {
    fun checkSpam(
        spamPhone: String,
        callback: (Boolean) -> Unit
    ) {
        ensureBackgroundThread {
            val status = checkSpamPhone(spamPhone)
            Handler(Looper.getMainLooper()).post {
                callback(status)
            }
        }
    }

    private fun checkSpamPhone(spamPhone: String): Boolean {
        return context.blockContactDB.isPhoneBlocked(spamPhone)
    }
}