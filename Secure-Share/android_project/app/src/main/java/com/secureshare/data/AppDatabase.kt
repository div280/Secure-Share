package com.secureshare.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SecureFile::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun secureFileDao(): SecureFileDao
}
