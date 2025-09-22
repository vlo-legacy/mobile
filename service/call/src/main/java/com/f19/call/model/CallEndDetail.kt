package com.f19.call.model

import android.os.Parcelable

import kotlinx.parcelize.Parcelize;

@Parcelize
data class CallEndDetail(
    val isVloAccount: Boolean?=null,
    val incomingCallSIM: String?=null,
    val phoneNumber: String?=null,
    val callName: String?=null,
    val avatar: String?=null,
) : Parcelable
