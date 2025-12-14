package com.aquapulse.app.data.local

import androidx.room.*
import com.aquapulse.app.data.model.WaterReport
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterReportDao {
    @Query("SELECT * FROM water_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<WaterReport>>

    @Query("SELECT * FROM water_reports WHERE id = :reportId")
    suspend fun getReportById(reportId: Long): WaterReport?

    @Query("SELECT * FROM water_reports WHERE isResolved = 0 ORDER BY timestamp DESC")
    fun getUnresolvedReports(): Flow<List<WaterReport>>

    @Query("SELECT * FROM water_reports WHERE userId = :userId ORDER BY timestamp DESC")
    fun getUserReports(userId: String): Flow<List<WaterReport>>

    @Query("""
        SELECT * FROM water_reports 
        WHERE latitude BETWEEN :minLat AND :maxLat 
        AND longitude BETWEEN :minLng AND :maxLng
        ORDER BY timestamp DESC
    """)
    fun getReportsInBounds(
        minLat: Double,
        maxLat: Double,
        minLng: Double,
        maxLng: Double
    ): Flow<List<WaterReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: WaterReport): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReports(reports: List<WaterReport>)

    @Update
    suspend fun updateReport(report: WaterReport)

    @Delete
    suspend fun deleteReport(report: WaterReport)

    @Query("DELETE FROM water_reports")
    suspend fun deleteAllReports()

    @Query("SELECT COUNT(*) FROM water_reports WHERE userId = :userId")
    suspend fun getUserReportCount(userId: String): Int
}

