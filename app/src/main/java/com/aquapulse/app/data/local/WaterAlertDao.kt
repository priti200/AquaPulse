package com.aquapulse.app.data.local

import androidx.room.*
import com.aquapulse.app.data.model.WaterQualityAlert
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterAlertDao {
    @Query("SELECT * FROM water_alerts WHERE isActive = 1 ORDER BY timestamp DESC")
    fun getActiveAlerts(): Flow<List<WaterQualityAlert>>

    @Query("SELECT * FROM water_alerts WHERE id = :alertId")
    suspend fun getAlertById(alertId: Long): WaterQualityAlert?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: WaterQualityAlert): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlerts(alerts: List<WaterQualityAlert>)

    @Update
    suspend fun updateAlert(alert: WaterQualityAlert)

    @Delete
    suspend fun deleteAlert(alert: WaterQualityAlert)

    @Query("UPDATE water_alerts SET isActive = 0 WHERE id = :alertId")
    suspend fun deactivateAlert(alertId: Long)
}

