package com.example.sos.data.contact

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [EmergencyContact::class],
    version = 1,
    exportSchema = false
)
abstract class SosDatabase : RoomDatabase() {
    abstract fun emergencyContactDao(): EmergencyContactDao

    companion object {
        fun build(context: Context): SosDatabase = Room.databaseBuilder(
            context.applicationContext,
            SosDatabase::class.java,
            "sos.db"
        ).fallbackToDestructiveMigration().build()
    }
}
