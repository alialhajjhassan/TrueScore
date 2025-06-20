package org.example.truescore.ui.profile.repository

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.example.truescore.ui.profile.data.ProfileImage
import org.example.truescore.ui.profile.data.ProfileImageDao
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



}
