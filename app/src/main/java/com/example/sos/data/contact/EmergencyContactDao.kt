package com.example.sos.data.contact

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface EmergencyContactDao {
    @Query("SELECT * FROM emergency_contacts ORDER BY name")
    fun observeContacts(): Flow<List<EmergencyContact>>

    @Query("SELECT * FROM emergency_contacts ORDER BY name")
    suspend fun getContactsSnapshot(): List<EmergencyContact>

    @Query("SELECT * FROM emergency_contacts WHERE primaryCall = 1 LIMIT 1")
    suspend fun getPrimaryCallContact(): EmergencyContact?

    @Upsert
    suspend fun upsert(contact: EmergencyContact): Long

    @Delete
    suspend fun delete(contact: EmergencyContact)

    @Query("UPDATE emergency_contacts SET primaryCall = CASE WHEN id = :contactId THEN 1 ELSE 0 END")
    suspend fun setPrimaryContact(contactId: Int)
}
