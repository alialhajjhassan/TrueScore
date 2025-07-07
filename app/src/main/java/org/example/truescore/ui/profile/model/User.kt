package org.example.truescore.ui.profile.model


/**
 * Represents a user's authentication information.
 *
 * @property email User's email address.
 * @property username Username or display name.
 */
data class UserAuth(
    val email: String,
    val username: String
)
