package com.example.sos.feature.sms

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.telephony.SmsManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.sos.R
import com.example.sos.data.contact.EmergencyContact

object SmsSender {
    fun sendToContacts(context: Context, contacts: List<EmergencyContact>, message: String) {
        if (contacts.isEmpty()) return
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(context, "SMS permission required", Toast.LENGTH_SHORT).show()
            }
            return
        }
        val validContacts = contacts.filter { it.phoneNumber.trim().isNotEmpty() }
        if (validContacts.isEmpty()) {
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(context, context.getString(R.string.invalid_phone_number), Toast.LENGTH_SHORT).show()
            }
            return
        }
        val smsManager = SmsManager.getDefault()
        validContacts.forEach { contact ->
            smsManager.sendTextMessage(contact.phoneNumber.trim(), null, message, null, null)
        }
    }
}
