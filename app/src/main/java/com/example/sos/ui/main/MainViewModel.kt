package com.example.sos.ui.main

import android.app.Application
import android.content.Context
import android.content.Intent
import android.location.Location
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sos.R
import com.example.sos.SosApplication
import com.example.sos.data.contact.EmergencyContact
import com.example.sos.data.contact.EmergencyContactRepository
import com.example.sos.data.settings.EmergencyProfile
import com.example.sos.data.settings.EmergencySettings
import com.example.sos.data.settings.EmergencySettingsRepository
import com.example.sos.feature.call.PhoneDialer
import com.example.sos.feature.flashlight.FlashlightBlinker
import com.example.sos.feature.location.LocationProvider
import com.example.sos.feature.shake.ShakeServiceController
import com.example.sos.feature.sos.SosActionManager
import com.example.sos.feature.sms.SmsSender
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(
    application: Application,
    private val contactRepository: EmergencyContactRepository,
    private val settingsRepository: EmergencySettingsRepository
) : AndroidViewModel(application) {

    private val contactsFlow = contactRepository.observeContacts()
    private val profileFlow = settingsRepository.profileFlow
    private val settingsFlow = settingsRepository.settingsFlow

    val uiState = combine(
        contactsFlow,
        profileFlow,
        settingsFlow,
        FlashlightBlinker.isBlinking
    ) { contacts, profile, settings, isBlinking ->
        MainUiState(
            contacts = contacts,
            profile = profile,
            settings = settings,
            isFlashlightBlinking = isBlinking
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainUiState())

    init {
        viewModelScope.launch {
            settingsFlow
                .map { it.shakeEnabled }
                .distinctUntilChanged()
                .collect { enabled ->
                    ShakeServiceController.update(getApplication(), enabled)
                }
        }
    }

    fun triggerSos() {
        viewModelScope.launch(Dispatchers.IO) {
            SosActionManager.triggerSos(getApplication())
        }
    }

    fun shareLocation(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val location = LocationProvider.getCurrentLocation(context)
            val settings = settingsRepository.getSettings()
            val profile = settingsRepository.getProfile()
            val message = buildShareMessage(
                settings.message,
                profile.fullName,
                location,
                context.getString(R.string.location_unavailable)
            )
            withContext(Dispatchers.Main) {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val chooser = Intent.createChooser(
                    shareIntent,
                    context.getString(R.string.share_location_chooser_title)
                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                context.startActivity(chooser)
            }
        }
    }

    fun toggleFlashlight(context: Context) {
        if (FlashlightBlinker.isBlinking.value) {
            FlashlightBlinker.stop(context)
        } else {
            FlashlightBlinker.start(context)
        }
    }

    fun stopAlerts(context: Context) {
        FlashlightBlinker.stop(context)
    }

    fun sendEmergencySms() {
        viewModelScope.launch(Dispatchers.IO) {
            val appContext = getApplication<Application>()
            val contacts = contactRepository.getContactsSnapshot()
            if (contacts.isEmpty()) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(appContext, appContext.getString(R.string.no_contacts_configured), Toast.LENGTH_SHORT).show()
                }
                return@launch
            }
            val settings = settingsRepository.getSettings()
            val profile = settingsRepository.getProfile()
            val location = LocationProvider.getCurrentLocation(appContext)
            val message = buildShareMessage(
                settings.message,
                profile.fullName,
                location,
                appContext.getString(R.string.location_unavailable)
            )
            SmsSender.sendToContacts(appContext, contacts, message)
        }
    }

    fun callPrimaryContact() {
        viewModelScope.launch(Dispatchers.Main) {
            val appContext = getApplication<Application>()
            val primary = contactRepository.getPrimaryContact()
                ?: contactRepository.getContactsSnapshot().firstOrNull()
            if (primary == null) {
                Toast.makeText(appContext, appContext.getString(R.string.no_contacts_configured), Toast.LENGTH_SHORT).show()
            } else {
                PhoneDialer.call(appContext, primary.phoneNumber)
            }
        }
    }

    fun saveContact(contact: EmergencyContact) {
        viewModelScope.launch(Dispatchers.IO) {
            val rowId = contactRepository.upsert(contact)
            if (contact.primaryCall) {
                val contactId = if (contact.id != 0) contact.id else rowId.toInt()
                if (contactId > 0) {
                    contactRepository.markPrimary(contactId)
                }
            }
        }
    }

    fun deleteContact(contact: EmergencyContact) {
        viewModelScope.launch(Dispatchers.IO) {
            contactRepository.delete(contact)
        }
    }

    fun markPrimary(contact: EmergencyContact) {
        viewModelScope.launch(Dispatchers.IO) {
            contact.id.takeIf { it != 0 }?.let { contactRepository.markPrimary(it) }
        }
    }

    fun updateSettings(settings: EmergencySettings) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsRepository.updateSettings { settings }
        }
    }

    fun updateProfile(profile: EmergencyProfile) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsRepository.updateProfile(profile)
        }
    }

    private fun buildShareMessage(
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

    companion object {
        fun provideFactory(application: Application): Factory = Factory(application)
    }

    class Factory(private val application: Application) : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
            val app = application as SosApplication
            return MainViewModel(application, app.contactRepository, app.settingsRepository) as T
        }
    }
}
