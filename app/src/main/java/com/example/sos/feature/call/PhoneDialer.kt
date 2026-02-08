package com.example.sos.feature.call

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.sos.R

object PhoneDialer {
    fun call(context: Context, phoneNumber: String) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(context, "Call permission required", Toast.LENGTH_SHORT).show()
            return
        }
        val number = phoneNumber.trim()
        if (number.isBlank()) {
            Toast.makeText(context, context.getString(R.string.invalid_phone_number), Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_CALL).apply {
            data = Uri.fromParts("tel", number, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
