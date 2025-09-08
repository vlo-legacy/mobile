package com.f19.call.model

import android.os.Parcelable
import com.f19.model.BlockContact
import kotlinx.parcelize.Parcelize
/**
 * Data class để trả về kết quả cuối cùng
 */
@Parcelize
data class SpamResult(
    val isBlocked: Boolean,
    val isSpam: Boolean,
    val reason: String,
    val incomingCallSIM: String?=null,
    val blockContact: BlockContact?
) : Parcelable