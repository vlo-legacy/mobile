package com.f19.call.activity.spam_call_dialog

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import com.f19.call.activity.post_call_dialog.PostCallDialogActivity
import com.f19.call.model.SpamResult
import com.f19.designsystem.databinding.IncomingCallSpamCompleteCardBinding
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.net.toUri
import com.f19.common.constants.Destination

@AndroidEntryPoint
class SpamCallDialogActivity : AppCompatActivity(){
    companion object {
        private val EXTRA_NUMBER :String = "call_number"

        fun getStartIntent(context: Context,callNumber: SpamResult): Intent {
            val openAppIntent = Intent(context, SpamCallDialogActivity::class.java)
            openAppIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            openAppIntent.putExtra(EXTRA_NUMBER, callNumber)
            return openAppIntent
        }
    }

    private lateinit var binding: IncomingCallSpamCompleteCardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = IncomingCallSpamCompleteCardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.apply {
            // nền trong suốt
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            // set chiều rộng = 90% màn hình, chiều cao wrap content
            val w = (resources.displayMetrics.widthPixels * 0.9).toInt()
            setLayout(w, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        val spamResult = intent.getParcelableExtra("call_number") as? SpamResult
        val number = spamResult?.blockContact?.phone.orEmpty()
        binding.tvPhoneNumber.text = "+$number"
        binding.tvCountry.text = spamResult?.blockContact?.countryCode.orEmpty()
        binding.btnClose.setOnClickListener {
            finish()
        }
        val fromDialog=true
        binding.btnViewProfile.setOnClickListener {
            if (number.isNotBlank()) {
                val deepLinkUri = "vlo_app://${Destination.ViewProfile.path}/$number/$fromDialog"
                val intent = Intent(Intent.ACTION_VIEW, deepLinkUri.toUri())
                intent.setPackage(packageName)
                startActivity(intent)
                finish() // Đóng dialog nếu cần
            }
        }
        binding.btnBlock.setOnClickListener {
            // TODO: Xử lý Chặn
        }
    }
}