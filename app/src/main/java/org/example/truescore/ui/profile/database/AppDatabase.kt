package org.example.truescore.ui.profile.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import org.example.truescore.data.entity.ProfileImage
import org.example.truescore.data.dao.ProfileImageDao
import org.example.truescore.data.entity.UserEntity

@Database(entities = [ProfileImage::class,UserEntity::class], version = 2
,exportSchema = false)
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
                )
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
        }
    }
}
