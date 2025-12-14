package com.aquapulse.app.data.repository

import com.aquapulse.app.data.local.WaterAlertDao
import com.aquapulse.app.data.model.WaterQualityAlert
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlertRepository @Inject constructor(
    private val waterAlertDao: WaterAlertDao
) {
    fun getActiveAlerts(): Flow<List<WaterQualityAlert>> = 
        waterAlertDao.getActiveAlerts()

    suspend fun getAlertById(alertId: Long): WaterQualityAlert? = 
        waterAlertDao.getAlertById(alertId)

    suspend fun insertAlert(alert: WaterQualityAlert): Long = 
        waterAlertDao.insertAlert(alert)

    suspend fun updateAlert(alert: WaterQualityAlert) = 
        waterAlertDao.updateAlert(alert)

    suspend fun deactivateAlert(alertId: Long) = 
        waterAlertDao.deactivateAlert(alertId)
}

