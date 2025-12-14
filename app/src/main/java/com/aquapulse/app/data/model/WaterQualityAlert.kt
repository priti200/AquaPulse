package com.aquapulse.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water_alerts")
data class WaterQualityAlert(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val message: String,
    val severity: IssueSeverity,
    val latitude: Double,
    val longitude: Double,
    val radius: Double, // in meters
    val affectedArea: String,
    val issueTypes: List<WaterIssueType>,
    val reportCount: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val expiryDate: Long? = null,
    val isActive: Boolean = true,
    val source: AlertSource = AlertSource.COMMUNITY
)

enum class AlertSource {
    COMMUNITY,      // Generated from multiple reports
    OFFICIAL,       // From government/NGO
    AUTOMATED       // AI-detected pattern
}

