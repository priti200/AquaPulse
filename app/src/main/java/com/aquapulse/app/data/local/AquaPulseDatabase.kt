package com.aquapulse.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.aquapulse.app.data.model.UserProfile
import com.aquapulse.app.data.model.WaterQualityAlert
import com.aquapulse.app.data.model.WaterReport

@Database(
    entities = [
        WaterReport::class,
        UserProfile::class,
        WaterQualityAlert::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AquaPulseDatabase : RoomDatabase() {
    abstract fun waterReportDao(): WaterReportDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun waterAlertDao(): WaterAlertDao
}

