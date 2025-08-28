package com.f19.notification

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class DialogActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val message = intent.getStringExtra("fcm_message") ?: "Thông báo mới"

        AlertDialog.Builder(this)
            .setTitle("Thông báo")
            .setMessage(message)
//            .setPositiveButton("Gửi SMS") { dialog, _ ->
//                val smsIntent = Intent(Intent.ACTION_VIEW).apply {
//                    data = Uri.parse("sms:$0389356271")
//                    putExtra("sms_body", message)
//                }
//                startActivity(smsIntent)
//                dialog.dismiss()
//                finish()
//            }
            .setNegativeButton("Đóng") { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            .setOnDismissListener {
                finish()
            }
            .show()
    }
}

