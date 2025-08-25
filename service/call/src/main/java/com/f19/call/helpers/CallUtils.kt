package com.f19.call.helpers

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import com.f19.call.extensions.areMultipleSIMsAvailable
import com.f19.call.extensions.getAvailableSIMCardLabels
import com.f19.call.extensions.getSimInfo
import com.f19.call.extensions.isDefaultDialer
//import com.f19.call.model.SIMInfo
import com.f19.model.SIMInfo
import kotlin.collections.sortedBy

/**
 * Tiện ích chung cho việc xử lý cuộc gọi với nhiều SIM
 */
object CallUtils {

    /**
     * Xử lý cuộc gọi với logic chọn SIM tự động
     * @param context Context của ứng dụng
     * @param number Số điện thoại cần gọi
     * @param onShowSimSelection Callback khi cần hiển thị dialog chọn SIM
     * @param defaultSimIndex Index của SIM mặc định (0: SIM1, 1: SIM2)
     */
    fun handleCall(
        context: Context,
        number: String,
        onShowSimSelection: (simAccounts: List<SIMInfo>, phoneNumber: String) -> Unit,
        defaultSimIndex: String? = null
    ) {
        if (number.isBlank()) return

        // Kiểm tra xem app có phải là app gọi điện mặc định không
        if (!context.isDefaultDialer()) {
            // Nếu không phải app mặc định, chuyển sang app gọi điện mặc định của hệ thống
            launchDefaultDialerCall(context, number)
            return
        }

        // Nếu là app mặc định, tiếp tục luồng như cũ
        if (context.areMultipleSIMsAvailable()) {
            // Nếu đã có SIM default lưu trong prefs
            defaultSimIndex?.let { simString ->
                val simIndex = simString.toIntOrNull() ?: 0
                // simIndex == 0 -> gọi SIM1; ==1 -> gọi SIM2
                callContactWithSim(context, number, simIndex == 0)
                return
            }

            // Hiển thị dialog chọn SIM
            val simAccounts = context.getSimInfo().sortedBy { it.id }
            onShowSimSelection(simAccounts, number)
        } else {
            // Chỉ 1 SIM: gọi ngay SIM mặc định (giả sử là SIM1)
            callContactWithSim(context, number, true)
        }
    }

    /**
     * Xử lý cuộc gọi với SIM được chọn cụ thể
     * @param context Context của ứng dụng
     * @param number Số điện thoại cần gọi
     * @param selectedSim Thông tin SIM được chọn
     */
    fun handleCallWithSim(
        context: Context,
        number: String,
        selectedSim: SimCardInfo
    ) {
        if (number.isBlank()) return

        // Kiểm tra xem app có phải là app gọi điện mặc định không
        if (!context.isDefaultDialer()) {
            // Nếu không phải app mặc định, chuyển sang app gọi điện mặc định của hệ thống
            // với thông tin SIM được chọn
            launchDefaultDialerCallWithSim(context, number, selectedSim)
            return
        }

        // Nếu là app mặc định, thực hiện cuộc gọi với SIM được chọn
        callContactWithSelectedSim(context, number, selectedSim)
    }

    /**
     * Thực hiện cuộc gọi với SIM được chỉ định
     * @param context Context của ứng dụng
     * @param number Số điện thoại cần gọi
     * @param useMainSIM true: sử dụng SIM1, false: sử dụng SIM2
     */
    fun callContactWithSim(context: Context, number: String, useMainSIM: Boolean) {
        val wantedSimIndex = if (useMainSIM) 0 else 1
        val handle = context.getAvailableSIMCardLabels()
            .sortedBy { it.id }
            .getOrNull(wantedSimIndex)?.handle
        launchCallIntent(context, number, handle)
    }

    /**
     * Thực hiện cuộc gọi với SIM được chọn cụ thể
     * @param context Context của ứng dụng
     * @param number Số điện thoại cần gọi
     * @param selectedSim Thông tin SIM được chọn
     */
    fun callContactWithSelectedSim(context: Context, number: String, selectedSim: SimCardInfo) {
        // Tìm PhoneAccountHandle tương ứng với SIM được chọn
        val simAccounts = context.getAvailableSIMCardLabels().sortedBy { it.id }
        val handle = simAccounts.getOrNull(selectedSim.slotIndex)?.handle
        
        launchCallIntent(context, number, handle)
    }

    /**
     * Chuyển sang app gọi điện mặc định của hệ thống
     * @param context Context của ứng dụng
     * @param number Số điện thoại cần gọi
     */
    fun launchDefaultDialerCall(context: Context, number: String) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.fromParts("tel", number, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    /**
     * Chuyển sang app gọi điện mặc định của hệ thống với thông tin SIM
     * @param context Context của ứng dụng
     * @param number Số điện thoại cần gọi
     * @param selectedSim Thông tin SIM được chọn
     */
    fun launchDefaultDialerCallWithSim(context: Context, number: String, selectedSim: SimCardInfo) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.fromParts("tel", number, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            
            // Thêm thông tin SIM vào intent (nếu có thể)
            // Lưu ý: Không phải tất cả app gọi điện mặc định đều hỗ trợ thông tin SIM
            putExtra("sim_slot", selectedSim.slotIndex)
            putExtra("sim_carrier", selectedSim.carrierName)
        }
        context.startActivity(intent)
    }

    /**
     * Thực hiện cuộc gọi với handle cụ thể
     * @param context Context của ứng dụng
     * @param number Số điện thoại cần gọi
     * @param handle PhoneAccountHandle của SIM (có thể null)
     */
    fun launchCallIntent(context: Context, number: String, handle: PhoneAccountHandle? = null) {
        val action = Intent.ACTION_CALL
        val intent = Intent(action).apply {
            data = Uri.fromParts("tel", number, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            if (handle != null) {
                putExtra(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, handle)
            }

            if (context.isDefaultDialer()) {
                val packageName = "mobi.vlo.callerid"
                val className = "com.f19.call.activity.dialer.DialerActivity"
                setClassName(packageName, className)
            }
        }
        context.startActivity(intent)
    }

    /**
     * Xử lý khi người dùng chọn SIM từ dialog
     * @param context Context của ứng dụng
     * @param simIndex Index của SIM được chọn (0: SIM1, 1: SIM2)
     * @param setDefault Có đặt làm mặc định không
     * @param pendingNumber Số điện thoại cần gọi
     * @param onSaveDefault Callback để lưu SIM mặc định
     * @param onDismiss Callback để ẩn dialog
     */
    fun onSimChosen(
        context: Context,
        simIndex: Int,
        setDefault: Boolean,
        pendingNumber: String,
        onSaveDefault: (String) -> Unit,
        onDismiss: () -> Unit
    ) {
        // 1. Thực hiện cuộc gọi
        callContactWithSim(context, pendingNumber, simIndex == 0)

        // 2. Nếu chọn đặt làm default, lưu prefs
        if (setDefault) {
            onSaveDefault(simIndex.toString())
        }

        // 3. Ẩn dialog
        onDismiss()
    }
}