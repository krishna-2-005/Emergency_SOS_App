package com.example.sos.data.contact

import kotlinx.coroutines.flow.Flow

class EmergencyContactRepository(private val dao: EmergencyContactDao) {
    fun observeContacts(): Flow<List<EmergencyContact>> = dao.observeContacts()

    suspend fun getContactsSnapshot(): List<EmergencyContact> = dao.getContactsSnapshot()

    suspend fun getPrimaryContact(): EmergencyContact? = dao.getPrimaryCallContact()

    suspend fun upsert(contact: EmergencyContact): Long {
        return dao.upsert(contact)
    }

    suspend fun delete(contact: EmergencyContact) {
        dao.delete(contact)
    }

    suspend fun markPrimary(contactId: Int) {
        dao.setPrimaryContact(contactId)
    }
}
