package com.f19.call.activity.dialer

import android.annotation.SuppressLint
import android.app.Activity
import android.telecom.PhoneAccountHandle
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.appcompat.app.AlertDialog
import com.f19.call.extensions.config
import com.f19.call.extensions.getAlertDialogBuilder
import com.f19.call.extensions.getAvailableSIMCardLabels
import com.f19.designsystem.databinding.DialogSelectSimBinding
import com.f19.designsystem.R

@SuppressLint("MissingPermission")
class SelectSIMDialog(
    val activity: Activity,
    val phoneNumber: String,
    onDismiss: () -> Unit = {},
    val callback: (handle: PhoneAccountHandle?) -> Unit
) {
    private var dialog: AlertDialog? = null
    private lateinit var binding: DialogSelectSimBinding

    init {
        binding = DialogSelectSimBinding.inflate(activity.layoutInflater)
        
        binding.selectSimRememberHolder.setOnClickListener {
            binding.selectSimRemember.toggle()
        }

        activity.getAvailableSIMCardLabels().forEachIndexed { index, SIMAccount ->
            val radioButton = (activity.layoutInflater.inflate(R.layout.radio_button, null) as RadioButton).apply {
                text = "${index + 1} - ${SIMAccount.label}"
                id = index
                setOnClickListener { selectedSIM(SIMAccount.handle) }
            }
            binding.selectSimRadioGroup.addView(radioButton, RadioGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }

        dialog = activity.getAlertDialogBuilder()
            .setView(binding.root)
            .setCancelable(true)
            .create()

        dialog?.setOnDismissListener {
            onDismiss()
        }
        
        dialog?.show()
    }

    private fun selectedSIM(handle: PhoneAccountHandle) {
        if (binding.selectSimRemember.isChecked) {
            activity.config.saveCustomSIM(phoneNumber, handle)
        }

        callback(handle)
        dialog?.dismiss()
    }
}