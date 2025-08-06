package com.f19.service.message.util

import com.f19.message.msg.util.Address
import com.f19.service.message.model.NotificationInd


class PduParser(private val data: ByteArray, private val parseHeader: Boolean) {
    fun parse(): Any? {
        // Kiểm tra dữ liệu hợp lệ
        if (data.isEmpty()) return null

        // Giả định: byte đầu tiên xác định loại PDU (0x06 là NotificationInd)
        if (data[0] != 0x06.toByte()) return null

        // Trích xuất thông tin (giả lập, thực tế cần phân tích PDU theo chuẩn MMS)
        val fromAddress = extractAddress(data)
        val transactionId = extractTransactionId(data)

        return NotificationInd(fromAddress, transactionId)
    }

    private fun extractAddress(data: ByteArray): Address {
        // Giả lập: trích xuất số điện thoại từ PDU
        // Thực tế: phân tích trường From trong PDU MMS
        val phoneNumber = String(data.copyOfRange(10, 20)).trim { it <= ' ' } // Ví dụ
        return Address(phoneNumber)
    }

    private fun extractTransactionId(data: ByteArray): ByteArray {
        // Giả lập: trích xuất transactionId
        // Thực tế: lấy trường Transaction-Id từ PDU
        return String(data.copyOfRange(20, 30)).toByteArray() // Ví dụ
    }
}