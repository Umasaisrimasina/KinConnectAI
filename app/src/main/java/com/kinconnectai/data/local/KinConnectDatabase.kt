package com.kinconnectai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [MedicationEntity::class, CognitiveDailyEntity::class],
    version = 2,
    exportSchema = false
)
abstract class KinConnectDatabase : RoomDatabase() {

    abstract fun medicationDao(): MedicationDao
    abstract fun cognitiveDailyDao(): CognitiveDailyDao

    companion object {
        @Volatile private var instance: KinConnectDatabase? = null

        fun getInstance(context: Context): KinConnectDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    KinConnectDatabase::class.java,
                    "kinconnect.db"
                )
                    // Pre-release schema is still evolving; there's no real
                    // user data to preserve across the version bump yet.
                    .fallbackToDestructiveMigration(true)
                    .build().also { instance = it }
            }
        }
    }
}
