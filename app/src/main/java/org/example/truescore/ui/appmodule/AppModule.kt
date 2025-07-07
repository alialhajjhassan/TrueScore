package org.example.truescore.ui.appmodule

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

const val USER_EMAIL = "UserEmail"
const val USER_DISPLAY_NAME = "UserDisplayName"

/**
 * Dagger-Hilt module that provides app-wide dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /**
     * Provides a singleton instance of [FirebaseFirestore].
     *
     * @return An instance of [FirebaseFirestore].
     */
    @Provides
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }


    /**
     * Provides the current authenticated user's email.
     *
     * This is injected using the [Named] annotation with the key [USER_EMAIL].
     * If the user is not logged in, returns an empty string.
     *
     * @return The user's email, or an empty string if unauthenticated.
     */
    @Provides
    @Named(USER_EMAIL)
    fun provideUserEmail(): String {
        val user = FirebaseAuth.getInstance().currentUser
        return user?.email ?: ""
    }

    /**
     * Provides the current authenticated user's display name.
     *
     * This is injected using the [Named] annotation with the key [USER_DISPLAY_NAME].
     * If the user is not logged in, returns an empty string.
     *
     * @return The user's display name, or an empty string if unauthenticated.
     */
    @Provides
    @Named(USER_DISPLAY_NAME)
    fun provideUserDisplayName(): String {
        val user = FirebaseAuth.getInstance().currentUser
        return user?.displayName ?: ""
    }
}