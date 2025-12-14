package com.aquapulse.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "water_reports")
data class WaterReport(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val sourceType: WaterSourceType,
    val issueType: List<WaterIssueType>,
    val severity: IssueSeverity,
    val description: String,
    val photoUris: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis(),
    val userId: String? = null, // Anonymous by default
    val status: ReportStatus = ReportStatus.PENDING,
    val upvotes: Int = 0,
    val isResolved: Boolean = false,
    val resolvedDate: Long? = null
)

enum class WaterSourceType {
    TAP_WATER,
    WELL,
    PUBLIC_FOUNTAIN,
    RIVER,
    LAKE,
    POND,
    BOREHOLE,
    OTHER
}

enum class WaterIssueType {
    DISCOLORATION,
    BAD_SMELL,
    BAD_TASTE,
    VISIBLE_POLLUTION,
    ALGAE_GROWTH,
    DEBRIS,
    LOW_PRESSURE,
    NO_WATER,
    CHEMICAL_SMELL,
    OIL_SLICK,
    DEAD_ANIMALS,
    FOAM,
    OTHER
}

enum class IssueSeverity {
    LOW,      // Minor aesthetic issues
    MEDIUM,   // Noticeable problems
    HIGH,     // Serious concerns
    CRITICAL  // Immediate health risk
}

enum class ReportStatus {
    PENDING,
    VERIFIED,
    INVESTIGATING,
    RESOLVED,
    DISMISSED
}

