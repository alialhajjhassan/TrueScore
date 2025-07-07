package org.example.truescore.ui.profile


import android.app.Application
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.example.truescore.data.dao.ProfileImageDao
import org.example.truescore.ui.profile.database.AppDatabase
import org.example.truescore.ui.profile.repository.CloudProfileRepository
import org.example.truescore.ui.profile.repository.LocalProfileRepository
import org.example.truescore.ui.profile.repository.ProfileRepository
import javax.inject.Singleton

/**
 * Dagger Hilt module that provides dependencies related to user profiles.
 */
@Module
@InstallIn(SingletonComponent::class)
object ProfileModule {

    /**
     * Provides a singleton instance of [ProfileImageDao] from the app database.
     *
     * @param application The application context used to get the database instance.
     * @return The DAO responsible for profile image database operations.
     */

    @Provides
    @Singleton
    fun provideProfileImageDao(application: Application): ProfileImageDao {
        return AppDatabase.getDatabase(application).profileImageDao()
    }
}