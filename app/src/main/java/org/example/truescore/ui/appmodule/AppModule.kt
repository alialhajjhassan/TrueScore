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
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }


    @Provides
    @Singleton
    @Named(USER_EMAIL)
    fun provideUserEmail(): String {
        val user = FirebaseAuth.getInstance().currentUser
        return user?.email ?: ""
    }

    @Provides
    @Singleton
    @Named(USER_DISPLAY_NAME)
    fun provideUserDisplayName(): String {
        val user = FirebaseAuth.getInstance().currentUser
        return user?.displayName ?: ""
    }
}