package com.f19.call.activity.spam_call_dialog

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.f19.designsystem.databinding.IncomingCallSpamCompleteCardBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SpamCallDialogActivity : AppCompatActivity(){
    companion object {
        fun getStartIntent(context: Context): Intent {
            val openAppIntent = Intent(context, SpamCallDialogActivity::class.java)
            openAppIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP

            return openAppIntent
        }
    }

    private lateinit var binding: IncomingCallSpamCompleteCardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = IncomingCallSpamCompleteCardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val number = intent.getStringExtra("callee_number").orEmpty()
        binding.tvPhoneNumber.text = number
        binding.tvCountry.text = "Campuchia"
        binding.btnClose.setOnClickListener {
            finish()
        }
        binding.btnViewProfile.setOnClickListener {
            // TODO: Xử lý Xem hồ sơ
        }
        binding.btnBlock.setOnClickListener {
            // TODO: Xử lý Chặn
        }
    }
}