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

@Module
@InstallIn(SingletonComponent::class)
object ProfileModule {

    @Provides
    @Singleton
    fun provideProfileImageDao(application: Application): ProfileImageDao {
        return AppDatabase.getDatabase(application).profileImageDao()
    }

    @Provides
    @Singleton
    fun provideLocalProfileRepository(dao: ProfileImageDao): LocalProfileRepository {
        return LocalProfileRepository(dao)
    }

    @Provides
    @Singleton
    fun provideCloudProfileRepository(firestore: FirebaseFirestore): CloudProfileRepository {
        return CloudProfileRepository(firestore)
    }

    @Provides
    @Singleton
    fun provideProfileRepository(
        localRepo: LocalProfileRepository,
        cloudRepo: CloudProfileRepository
    ): ProfileRepository {
        return ProfileRepository(localRepo, cloudRepo)
    }

}