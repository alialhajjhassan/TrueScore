package org.example.truescore.ui.login.loginrepository

import org.example.truescore.data.dao.ProfileImageDao
import org.example.truescore.data.entity.UserEntity


class LoginRepository(private val userDao: ProfileImageDao) {

    suspend fun saveUser(email: String, username: String?) {
        val user = UserEntity(email = email, username = username)
        userDao.insertUser(user)
    }

}