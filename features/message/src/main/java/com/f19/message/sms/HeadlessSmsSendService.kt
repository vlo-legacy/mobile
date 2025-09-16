package com.f19.message.sms

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.f19.message.domain.repository.MessageRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class HeadlessSmsSendService : Service() {

    @Inject
    lateinit var messageRepository: MessageRepository

    private val job = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + job)

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == Intent.ACTION_SENDTO || intent?.action == "android.intent.action.RESPOND_VIA_MESSAGE") {
            handleSendSms(intent)
        }

        return START_NOT_STICKY
    }

    private fun handleSendSms(intent: Intent) {
        val recipientAddress = intent.data?.schemeSpecificPart
        if (recipientAddress == null) {
            stopSelf()
            return
        }

        val messageBody = intent.getStringExtra(Intent.EXTRA_TEXT)
        if (messageBody == null) {
            stopSelf()
            return
        }

        serviceScope.launch {
            try {
                messageRepository.sendNewSms(recipientAddress, messageBody)
            } finally {
                stopSelf()
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
    }
}