package org.example.truescore.ui.profile.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profile_image")
data class ProfileImage(
    @PrimaryKey val id: Int = 0, // 0: solo un profilo
    val imageBytes: ByteArray
)
