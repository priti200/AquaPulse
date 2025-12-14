package com.aquapulse.app.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.aquapulse.app.data.local.WaterReportDao
import com.aquapulse.app.data.model.ReportStatus
import com.aquapulse.app.data.remote.FirebaseService
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Background worker for syncing local data with Firebase
 * Runs periodically to upload pending reports and download updates
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val waterReportDao: WaterReportDao,
    private val firebaseService: FirebaseService
) : CoroutineWorker(context, workerParams) {

    companion object {
        const val WORK_NAME = "aquapulse_sync"
        
        /**
         * Schedule periodic sync
         */
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()

            val syncRequest = PeriodicWorkRequestBuilder<SyncWorker>(
                repeatInterval = 15,
                repeatIntervalTimeUnit = TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    WorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS
                )
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                syncRequest
            )
        }

        /**
         * Trigger immediate sync
         */
        fun syncNow(context: Context) {
            val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()

            WorkManager.getInstance(context).enqueue(syncRequest)
        }
    }

    override suspend fun doWork(): Result {
        return try {
            // Sync pending reports to cloud
            syncPendingReports()

            // Download updates from cloud
            downloadUpdates()

            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }

    /**
     * Upload pending reports to Firebase
     */
    private suspend fun syncPendingReports() {
        val pendingReports = waterReportDao.getAllReports().first()
            .filter { it.status == ReportStatus.PENDING }

        pendingReports.forEach { report ->
            val result = firebaseService.syncReport(report)
            
            if (result.isSuccess) {
                // Update status to verified
                waterReportDao.updateReport(
                    report.copy(status = ReportStatus.VERIFIED)
                )
            }
        }
    }

    /**
     * Download updates from Firebase
     */
    private suspend fun downloadUpdates() {
        // This would fetch updates from Firebase
        // For now, it's a placeholder
    }
}

