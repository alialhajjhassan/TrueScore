package org.example.truescore.ui.profile.repository

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.firebase.firestore.auth.User
import org.example.truescore.data.entity.ProfileImage
import org.example.truescore.data.dao.ProfileImageDao
import org.example.truescore.data.entity.UserEntity
import java.io.ByteArrayOutputStream
import javax.inject.Inject

class LocalProfileRepository @Inject constructor(private val dao: ProfileImageDao) {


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
