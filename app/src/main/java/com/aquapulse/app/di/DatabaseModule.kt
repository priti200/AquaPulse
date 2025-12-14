package com.aquapulse.app.di

import android.content.Context
import androidx.room.Room
import com.aquapulse.app.data.local.AquaPulseDatabase
import com.aquapulse.app.data.local.UserProfileDao
import com.aquapulse.app.data.local.WaterAlertDao
import com.aquapulse.app.data.local.WaterReportDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAquaPulseDatabase(
        @ApplicationContext context: Context
    ): AquaPulseDatabase {
        return Room.databaseBuilder(
            context,
            AquaPulseDatabase::class.java,
            "aquapulse_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideWaterReportDao(database: AquaPulseDatabase): WaterReportDao {
        return database.waterReportDao()
    }

    @Provides
    fun provideUserProfileDao(database: AquaPulseDatabase): UserProfileDao {
        return database.userProfileDao()
    }

    @Provides
    fun provideWaterAlertDao(database: AquaPulseDatabase): WaterAlertDao {
        return database.waterAlertDao()
    }
}

