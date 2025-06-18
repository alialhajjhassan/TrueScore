package org.example.truescore.ui.profile.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import org.example.truescore.ui.profile.data.ProfileImage
import org.example.truescore.ui.profile.data.ProfileImageDao

@Database(entities = [ProfileImage::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileImageDao(): ProfileImageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "profile_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
