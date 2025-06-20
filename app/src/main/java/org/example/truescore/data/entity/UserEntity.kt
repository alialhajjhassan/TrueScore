package org.example.truescore.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profile_image")
data class ProfileImage(
    @PrimaryKey val id: Int = 0, // 0: solo un profilo
    val imageBytes: ByteArray
)

@Entity(tableName = "user")
data class UserEntity(
    @PrimaryKey val email: String, // email come ID unico
    val username: String? = null   // può essere null all'inizio
)