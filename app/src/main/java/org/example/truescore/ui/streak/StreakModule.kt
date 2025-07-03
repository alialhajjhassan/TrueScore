package org.example.truescore.ui.streak


import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StreakModule {
    @Provides
    @Singleton
    fun provideStreakRepository(firestore: FirebaseFirestore): StreakRepository {
        return StreakRepository(firestore)
    }

}