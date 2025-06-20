package org.example.truescore.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import org.example.truescore.data.entity.ProfileImage
import org.example.truescore.data.entity.UserEntity

@Dao
interface ProfileImageDao {

    @Query("SELECT * FROM profile_image WHERE id = 0")
    suspend fun getProfileImage(): ProfileImage?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfileImage(profileImage: ProfileImage)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM user WHERE email = :email")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("UPDATE user SET username = :username WHERE email = :email")
    suspend fun updateUsername(email: String, username: String)
}

