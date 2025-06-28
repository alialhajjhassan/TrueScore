package org.example.truescore.ui.profile.repository

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.firebase.firestore.auth.User
import org.example.truescore.data.entity.ProfileImage
import org.example.truescore.data.dao.ProfileImageDao
import org.example.truescore.data.entity.UserEntity
import java.io.ByteArrayOutputStream

class LocalProfileRepository(private val dao: ProfileImageDao) {

    suspend fun getProfileImage(): Bitmap? {
        return dao.getProfileImage()?.imageBytes?.let {
            BitmapFactory.decodeByteArray(it, 0, it.size)
        }
    }

    suspend fun saveProfileImage(bitmap: Bitmap) {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        dao.insertProfileImage(ProfileImage(imageBytes = stream.toByteArray()))
    }

    suspend fun updateUsername(email: String, username: String) {
        dao.updateUsername(email, username)
    }

    suspend fun getUserFromRoom(email: String): UserEntity? {
        return dao.getUserByEmail(email)
    }


    suspend fun getUser(email: String): UserEntity? {
        return dao.getUserByEmail(email)
    }


}
