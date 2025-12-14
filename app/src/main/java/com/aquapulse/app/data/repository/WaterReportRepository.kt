package com.aquapulse.app.data.repository

import com.aquapulse.app.data.local.WaterReportDao
import com.aquapulse.app.data.model.WaterReport
import com.aquapulse.app.data.remote.FirebaseService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WaterReportRepository @Inject constructor(
    private val waterReportDao: WaterReportDao,
    private val firebaseService: FirebaseService
) {
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        // Start syncing from Firebase when repository is created
        syncFromFirebase()
    }

    /**
     * Sync reports from Firebase to local database
     */
    private fun syncFromFirebase() {
        repositoryScope.launch {
            firebaseService.getReportsFlow().collect { firebaseReports ->
                // Insert/update reports from Firebase into local database
                firebaseReports.forEach { report ->
                    try {
                        waterReportDao.insertReport(report)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    fun getAllReports(): Flow<List<WaterReport>> = waterReportDao.getAllReports()

    fun getUnresolvedReports(): Flow<List<WaterReport>> = waterReportDao.getUnresolvedReports()

    fun getUserReports(userId: String): Flow<List<WaterReport>> = 
        waterReportDao.getUserReports(userId)

    fun getReportsInBounds(
        minLat: Double,
        maxLat: Double,
        minLng: Double,
        maxLng: Double
    ): Flow<List<WaterReport>> = waterReportDao.getReportsInBounds(minLat, maxLat, minLng, maxLng)

    suspend fun getReportById(reportId: Long): WaterReport? = 
        waterReportDao.getReportById(reportId)

    suspend fun insertReport(report: WaterReport): Long = 
        waterReportDao.insertReport(report)

    suspend fun updateReport(report: WaterReport) = 
        waterReportDao.updateReport(report)

    suspend fun deleteReport(report: WaterReport) =
        waterReportDao.deleteReport(report)

    suspend fun deleteReport(reportId: Long) {
        val report = waterReportDao.getReportById(reportId)
        report?.let {
            waterReportDao.deleteReport(it)
            // Also delete from Firebase
            firebaseService.deleteReport(reportId)
        }
    }

    suspend fun getUserReportCount(userId: String): Int =
        waterReportDao.getUserReportCount(userId)

    suspend fun upvoteReport(reportId: Long) {
        val report = waterReportDao.getReportById(reportId)
        report?.let {
            waterReportDao.updateReport(it.copy(upvotes = it.upvotes + 1))
        }
    }

    suspend fun resolveReport(reportId: Long) {
        val report = waterReportDao.getReportById(reportId)
        report?.let {
            waterReportDao.updateReport(
                it.copy(
                    isResolved = true,
                    resolvedDate = System.currentTimeMillis()
                )
            )
        }
    }
}

