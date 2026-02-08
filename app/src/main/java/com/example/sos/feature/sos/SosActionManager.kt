package com.example.sos.feature.sos

import android.content.Context
import android.location.Location
import android.widget.Toast
import com.example.sos.R
import com.example.sos.SosApplication
import com.example.sos.data.contact.EmergencyContact
import com.example.sos.feature.call.PhoneDialer
import com.example.sos.feature.flashlight.FlashlightBlinker
import com.example.sos.feature.location.LocationProvider
import com.example.sos.feature.notification.SosNotificationManager
import com.example.sos.feature.sms.SmsSender
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SosActionManager {
    suspend fun triggerSos(context: Context) {
        val app = context.applicationContext as SosApplication
        val contacts = app.contactRepository.getContactsSnapshot()
        if (contacts.isEmpty()) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, context.getString(R.string.no_contacts_configured), Toast.LENGTH_SHORT).show()
            }
            return
        }
        val settings = app.settingsRepository.getSettings()
        val profile = app.settingsRepository.getProfile()
        val location = LocationProvider.getCurrentLocation(context)
        val message = composeMessage(
            settings.message,
            profile.fullName,
            location,
            context.getString(R.string.location_unavailable)
        )
        val smsRecipients = contacts
        if (smsRecipients.isNotEmpty()) {
            SmsSender.sendToContacts(context, smsRecipients, message)
        }
        if (settings.autoCall) {
            val primary = findPrimaryContact(contacts)
            withContext(Dispatchers.Main) {
                if (primary != null) {
                    PhoneDialer.call(context, primary.phoneNumber)
                } else {
                    Toast.makeText(context, context.getString(R.string.no_contacts_configured), Toast.LENGTH_SHORT).show()
                }
            }
        }
        if (settings.flashlightEnabled) {
            FlashlightBlinker.start(context)
        }
        val notificationMessage = context.getString(
            R.string.notification_sos_alert,
            smsRecipients.size
        )
        SosNotificationManager.showAlert(
            context,
            context.getString(R.string.sos_alert_title),
            notificationMessage
        )
    }

    private fun findPrimaryContact(contacts: List<EmergencyContact>): EmergencyContact? =
        contacts.firstOrNull { it.primaryCall } ?: contacts.firstOrNull()

    private fun composeMessage(
        baseMessage: String,
        name: String,
        location: Location?,
        locationUnavailableLabel: String
    ): String {
        val builder = StringBuilder()
        if (name.isNotBlank()) {
            builder.append(name).append(':').append(' ')
        }
        builder.append(baseMessage)
        location?.let {
            builder.append('\n').append("Live location: https://maps.google.com/?q=")
                .append(it.latitude).append(',').append(it.longitude)
        } ?: builder.append('\n').append(locationUnavailableLabel)
        return builder.toString()
    }
}
