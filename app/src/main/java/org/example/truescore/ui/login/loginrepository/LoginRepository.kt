package org.example.truescore.ui.login.loginrepository

import org.example.truescore.data.dao.ProfileImageDao
import org.example.truescore.data.entity.UserEntity

/**
 * Repository responsible for handling user login-related data operations.
 *
 * Currently, this repository handles storing user information (email and optional username)
 * into the local database via a [ProfileImageDao].
 *
 * @property userDao The DAO used to interact with the local user database.
 */
class LoginRepository(private val userDao: ProfileImageDao) {

    /**
     * Saves a user to the local database.
     *
     * If the user with the given [email] already exists, it may be overwritten depending
     * on the behavior of the [ProfileImageDao.insertUser] implementation.
     *
     * @param email The email address of the user. This is typically unique.
     * @param username An optional username associated with the user.
     */
    suspend fun saveUser(email: String, username: String?) {
        val user = UserEntity(email = email, username = username)
        userDao.insertUser(user)
    }

}