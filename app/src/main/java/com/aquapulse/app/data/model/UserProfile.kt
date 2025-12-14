package com.aquapulse.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val userId: String,
    val displayName: String? = null,
    val email: String? = null,
    val isAnonymous: Boolean = true,
    val points: Int = 0,
    val badges: List<Badge> = emptyList(),
    val reportsSubmitted: Int = 0,
    val reportsVerified: Int = 0,
    val joinedDate: Long = System.currentTimeMillis(),
    val notificationsEnabled: Boolean = true,
    val locationSharingEnabled: Boolean = true
)

data class Badge(
    val id: String,
    val name: String,
    val description: String,
    val iconRes: String,
    val earnedDate: Long
)

enum class BadgeType {
    FIRST_REPORT,           // Submit first report
    REPORTER_5,             // 5 reports
    REPORTER_25,            // 25 reports
    REPORTER_100,           // 100 reports
    COMMUNITY_HERO,         // 50 verified reports
    WATER_GUARDIAN,         // Active for 30 days
    EARLY_ADOPTER,          // One of first 1000 users
    PROBLEM_SOLVER,         // 10 resolved issues
    PHOTO_JOURNALIST,       // 20 reports with photos
    TREND_SPOTTER           // First to report in new area
}

