package com.f19.message.sms

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.helpers.SpamHelperProvider
import com.f19.common.BlockedNumbersManager
import com.f19.common.SpamMemoryManager
import com.f19.common.utils.SmsUtils.isDefaultSmsApp
import com.f19.message.domain.repository.MessageRepository
import com.f19.message.notification.SmsNotificationService
import com.f19.message.presentation.ConversationEvent
import com.f19.message.presentation.ConversationEventBus
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SmsReceiver : BroadcastReceiver() {

    @Inject
    lateinit var repository: MessageRepository

    @Inject
    lateinit var notificationService: SmsNotificationService

    override fun onReceive(context: Context, intent: Intent) {
        if (!isDefaultSmsApp(context)) {
            return
        }
        when (intent.action) {
            Telephony.Sms.Intents.SMS_DELIVER_ACTION -> {
                handleSmsDeliver(context, intent)
            }
        }
    }
    companion object{
        const val KEY_SUBSCRIPTION = "subscription"
    }

    private fun handleSmsDeliver(context: Context, intent: Intent) {
        if (resultCode != Activity.RESULT_OK) {
            return
        }

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val incomingMessage = repository.registerIncomingMessage(intent)
                
                if (incomingMessage != null) {

                    val contactName = repository.getContactNameByAddress(incomingMessage.address)

                    ConversationEventBus.postEvent(ConversationEvent.ConversationReload)

                    val isSpam = SpamHelperProvider.createWithApi(context)
                        .checkSpamSync(incomingMessage.address.toStandardPhoneNumber(), incomingMessage.address).isBlocked

                    val isBlocked = BlockedNumbersManager.isNumberBlocked(context, incomingMessage.address)


                    if (isSpam) {
                        SpamMemoryManager.addSpamNumber(context, incomingMessage.address)
                    } else {
                        SpamMemoryManager.removeSpamNumber(context, incomingMessage.address)
                    }

                    if (!isBlocked && !isSpam) {
                        notificationService.showNotification(
                            context = context,
                            threadId = incomingMessage.threadId,
                            address = incomingMessage.address,
                            body = incomingMessage.body,
                            contactName = contactName,
                            subscriptionId = incomingMessage.subscriptionId
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}