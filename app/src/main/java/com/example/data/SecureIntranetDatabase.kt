package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PrivateMessage::class, SecureFile::class, IntranetLog::class],
    version = 1,
    exportSchema = false
)
abstract class SecureIntranetDatabase : RoomDatabase() {
    abstract fun privateMessageDao(): PrivateMessageDao
    abstract fun secureFileDao(): SecureFileDao
    abstract fun intranetLogDao(): IntranetLogDao

    companion object {
        @Volatile
        private var INSTANCE: SecureIntranetDatabase? = null

        fun getDatabase(context: Context): SecureIntranetDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SecureIntranetDatabase::class.java,
                    "secure_intranet_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
