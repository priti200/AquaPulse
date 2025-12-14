package com.aquapulse.app.data.repository

import com.aquapulse.app.data.local.UserProfileDao
import com.aquapulse.app.data.model.Badge
import com.aquapulse.app.data.model.BadgeType
import com.aquapulse.app.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userProfileDao: UserProfileDao
) {
    fun getUserProfile(userId: String): Flow<UserProfile?> = 
        userProfileDao.getUserProfile(userId)

    suspend fun createAnonymousUser(): UserProfile {
        val userId = "anon_${UUID.randomUUID()}"
        val profile = UserProfile(
            userId = userId,
            displayName = "Anonymous User",
            isAnonymous = true
        )
        userProfileDao.insertUserProfile(profile)
        return profile
    }

    suspend fun updateUserProfile(profile: UserProfile) =
        userProfileDao.insertUserProfile(profile) // Use insert with REPLACE strategy

    suspend fun addPoints(userId: String, points: Int) {
        // Ensure profile exists before updating
        val profile = userProfileDao.getUserProfile(userId).first()
        if (profile != null) {
            userProfileDao.addPoints(userId, points)
        }
    }

    suspend fun incrementReportsSubmitted(userId: String) {
        // Ensure profile exists before updating
        val profile = userProfileDao.getUserProfile(userId).first()
        if (profile != null) {
            userProfileDao.incrementReportsSubmitted(userId)
        }
    }

    suspend fun awardBadge(userId: String, badgeType: BadgeType) {
        val profile = userProfileDao.getUserProfile(userId)
        // This would need to be collected, but for simplicity:
        // In real implementation, you'd collect the flow and update
    }

    suspend fun checkAndAwardBadges(userId: String, reportCount: Int) {
        // Logic to check milestones and award badges
        val badgesToAward = mutableListOf<Badge>()
        
        when (reportCount) {
            1 -> badgesToAward.add(createBadge(BadgeType.FIRST_REPORT))
            5 -> badgesToAward.add(createBadge(BadgeType.REPORTER_5))
            25 -> badgesToAward.add(createBadge(BadgeType.REPORTER_25))
            100 -> badgesToAward.add(createBadge(BadgeType.REPORTER_100))
        }
        
        // Award badges logic here
    }

    private fun createBadge(type: BadgeType): Badge {
        return when (type) {
            BadgeType.FIRST_REPORT -> Badge(
                id = "first_report",
                name = "First Drop",
                description = "Submitted your first water quality report",
                iconRes = "badge_first_report",
                earnedDate = System.currentTimeMillis()
            )
            BadgeType.REPORTER_5 -> Badge(
                id = "reporter_5",
                name = "Water Watcher",
                description = "Submitted 5 water quality reports",
                iconRes = "badge_reporter_5",
                earnedDate = System.currentTimeMillis()
            )
            BadgeType.REPORTER_25 -> Badge(
                id = "reporter_25",
                name = "Community Guardian",
                description = "Submitted 25 water quality reports",
                iconRes = "badge_reporter_25",
                earnedDate = System.currentTimeMillis()
            )
            BadgeType.REPORTER_100 -> Badge(
                id = "reporter_100",
                name = "Water Champion",
                description = "Submitted 100 water quality reports",
                iconRes = "badge_reporter_100",
                earnedDate = System.currentTimeMillis()
            )
            else -> Badge(
                id = type.name.lowercase(),
                name = type.name,
                description = "Achievement unlocked",
                iconRes = "badge_default",
                earnedDate = System.currentTimeMillis()
            )
        }
    }
}

