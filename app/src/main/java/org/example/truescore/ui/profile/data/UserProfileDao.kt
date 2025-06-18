package org.example.truescore.ui.profile.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ProfileImageDao {

    @Query("SELECT * FROM profile_image WHERE id = 0")
    suspend fun getProfileImage(): ProfileImage?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfileImage(profileImage: ProfileImage)
}
