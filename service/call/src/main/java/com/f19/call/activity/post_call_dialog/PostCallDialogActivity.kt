package com.f19.call.activity.post_call_dialog

import android.content.Context
import android.content.Intent
import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import androidx.appcompat.app.AppCompatActivity
import com.f19.designsystem.databinding.IncomingCallCompleteCardBinding
import android.view.Window
import android.graphics.drawable.ColorDrawable
import android.graphics.Color
import android.view.ViewGroup
import androidx.core.net.toUri
import com.f19.common.constants.Destination

@AndroidEntryPoint
class PostCallDialogActivity : AppCompatActivity() {

    companion object {
        private val EXTRA_NUMBER :String = "callee_number"

        fun getStartIntent(context: Context,calleeNumber: String): Intent {
            val openAppIntent = Intent(context, PostCallDialogActivity::class.java)
            openAppIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            openAppIntent.putExtra(EXTRA_NUMBER, calleeNumber)
            return openAppIntent
        }
    }

    private lateinit var binding: IncomingCallCompleteCardBinding

    override fun onCreate(savedInstanceState: Bundle?) {

        supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)

        binding = IncomingCallCompleteCardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.apply {
            // nền trong suốt
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            // set chiều rộng = 90% màn hình, chiều cao wrap content
            val w = (resources.displayMetrics.widthPixels * 0.9).toInt()
            setLayout(w, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        val number = intent.getStringExtra("callee_number").orEmpty()
        binding.tvPhoneNumber.text = number
        binding.tvName.text = "UK"
        binding.tvCountry.text = "UK"
        binding.tvSim.text = "Viettel"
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