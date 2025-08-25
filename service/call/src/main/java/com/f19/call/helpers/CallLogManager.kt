package com.f19.call.helpers

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.config
import com.f19.call.model.RecentCall
import com.f19.local.repository.CallLogLocalRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CallLogManager (
    private val context: Context,
    private val callLogLocalRepository: CallLogLocalRepository,
){


}