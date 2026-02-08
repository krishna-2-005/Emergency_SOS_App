package com.example.sos.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val DATA_STORE_NAME = "sos_settings"
private val Context.dataStore by preferencesDataStore(name = DATA_STORE_NAME)

private val KEY_MESSAGE = stringPreferencesKey("message")
private val KEY_SHAKE_ENABLED = booleanPreferencesKey("shake_enabled")
private val KEY_AUTO_CALL = booleanPreferencesKey("auto_call")
private val KEY_FLASHLIGHT = booleanPreferencesKey("flashlight")
private val KEY_SHARE_LOCATION = booleanPreferencesKey("share_location")

private val KEY_PROFILE_NAME = stringPreferencesKey("profile_name")
private val KEY_PROFILE_BLOOD_GROUP = stringPreferencesKey("profile_blood_group")
private val KEY_PROFILE_ALLERGIES = stringPreferencesKey("profile_allergies")
private val KEY_PROFILE_NOTES = stringPreferencesKey("profile_notes")

data class EmergencySettings(
    val message: String = DEFAULT_MESSAGE,
    val shakeEnabled: Boolean = false,
    val autoCall: Boolean = true,
    val flashlightEnabled: Boolean = true,
    val shareLocation: Boolean = true
)

data class EmergencyProfile(
    val fullName: String = "",
    val bloodGroup: String = "",
    val allergies: String = "",
    val additionalNotes: String = ""
)

private const val DEFAULT_MESSAGE = "SOS! I need immediate help."

class EmergencySettingsRepository(private val context: Context) {
    val settingsFlow: Flow<EmergencySettings> = context.dataStore.data.map { preferences ->
        EmergencySettings(
            message = preferences[KEY_MESSAGE] ?: DEFAULT_MESSAGE,
            shakeEnabled = preferences[KEY_SHAKE_ENABLED] ?: false,
            autoCall = preferences[KEY_AUTO_CALL] ?: true,
            flashlightEnabled = preferences[KEY_FLASHLIGHT] ?: true,
            shareLocation = preferences[KEY_SHARE_LOCATION] ?: true
        )
    }

    val profileFlow: Flow<EmergencyProfile> = context.dataStore.data.map { preferences ->
        EmergencyProfile(
            fullName = preferences[KEY_PROFILE_NAME] ?: "",
            bloodGroup = preferences[KEY_PROFILE_BLOOD_GROUP] ?: "",
            allergies = preferences[KEY_PROFILE_ALLERGIES] ?: "",
            additionalNotes = preferences[KEY_PROFILE_NOTES] ?: ""
        )
    }

    suspend fun updateSettings(transform: (EmergencySettings) -> EmergencySettings) {
        context.dataStore.edit { preferences ->
            val updated = transform(
                EmergencySettings(
                    message = preferences[KEY_MESSAGE] ?: DEFAULT_MESSAGE,
                    shakeEnabled = preferences[KEY_SHAKE_ENABLED] ?: false,
                    autoCall = preferences[KEY_AUTO_CALL] ?: true,
                    flashlightEnabled = preferences[KEY_FLASHLIGHT] ?: true,
                    shareLocation = preferences[KEY_SHARE_LOCATION] ?: true
                )
            )
            preferences[KEY_MESSAGE] = updated.message
            preferences[KEY_SHAKE_ENABLED] = updated.shakeEnabled
            preferences[KEY_AUTO_CALL] = updated.autoCall
            preferences[KEY_FLASHLIGHT] = updated.flashlightEnabled
            preferences[KEY_SHARE_LOCATION] = updated.shareLocation
        }
    }

    suspend fun updateProfile(profile: EmergencyProfile) {
        context.dataStore.edit { preferences ->
            preferences[KEY_PROFILE_NAME] = profile.fullName
            preferences[KEY_PROFILE_BLOOD_GROUP] = profile.bloodGroup
            preferences[KEY_PROFILE_ALLERGIES] = profile.allergies
            preferences[KEY_PROFILE_NOTES] = profile.additionalNotes
        }
    }

    suspend fun getSettings(): EmergencySettings = settingsFlow.first()

    suspend fun getProfile(): EmergencyProfile = profileFlow.first()
}
