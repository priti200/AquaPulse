package com.aquapulse.app.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.aquapulse.app.data.model.WaterQualityAlert
import com.aquapulse.app.data.model.WaterReport
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
// Firebase Storage removed - requires billing
// import com.google.firebase.storage.FirebaseStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Firebase service for real-time data synchronization
 * Handles Firestore database operations
 * Photos stored as Base64 strings (no Firebase Storage billing required)
 */
@Singleton
class FirebaseService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firestore: FirebaseFirestore
    // Firebase Storage removed - requires billing account
    // private val storage: FirebaseStorage
) {

    companion object {
        private const val REPORTS_COLLECTION = "water_reports"
        private const val ALERTS_COLLECTION = "water_alerts"
        private const val PHOTOS_FOLDER = "report_photos"
    }

    /**
     * Upload a water quality report to Firestore
     */
    suspend fun uploadReport(report: WaterReport): Result<String> {
        return try {
            val reportMap = mapOf(
                "id" to report.id,
                "latitude" to report.latitude,
                "longitude" to report.longitude,
                "address" to report.address,
                "sourceType" to report.sourceType.name,
                "issueType" to report.issueType.map { it.name },
                "severity" to report.severity.name,
                "description" to report.description,
                "photoUris" to report.photoUris,
                "timestamp" to report.timestamp,
                "userId" to report.userId,
                "status" to report.status.name,
                "upvotes" to report.upvotes,
                "isResolved" to report.isResolved,
                "resolvedDate" to report.resolvedDate
            )

            firestore.collection(REPORTS_COLLECTION)
                .document(report.id.toString())
                .set(reportMap)
                .await()

            Result.success(report.id.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get real-time updates for water reports
     */
    fun getReportsFlow(): Flow<List<WaterReport>> = callbackFlow {
        val listener = firestore.collection(REPORTS_COLLECTION)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val reports = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        // Convert Firestore document to WaterReport
                        WaterReport(
                            id = (doc.getLong("id") ?: 0L),
                            latitude = doc.getDouble("latitude") ?: 0.0,
                            longitude = doc.getDouble("longitude") ?: 0.0,
                            address = doc.getString("address") ?: "",
                            sourceType = com.aquapulse.app.data.model.WaterSourceType.valueOf(
                                doc.getString("sourceType") ?: "WELL"
                            ),
                            issueType = (doc.get("issueType") as? List<*>)?.mapNotNull {
                                try {
                                    com.aquapulse.app.data.model.WaterIssueType.valueOf(it.toString())
                                } catch (e: Exception) { null }
                            } ?: emptyList(),
                            severity = com.aquapulse.app.data.model.IssueSeverity.valueOf(
                                doc.getString("severity") ?: "LOW"
                            ),
                            description = doc.getString("description") ?: "",
                            photoUris = (doc.get("photoUris") as? List<*>)?.mapNotNull { it.toString() } ?: emptyList(),
                            timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                            userId = doc.getString("userId"),
                            status = com.aquapulse.app.data.model.ReportStatus.valueOf(
                                doc.getString("status") ?: "PENDING"
                            ),
                            upvotes = (doc.getLong("upvotes") ?: 0).toInt(),
                            isResolved = doc.getBoolean("isResolved") ?: false,
                            resolvedDate = doc.getLong("resolvedDate")
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
                } ?: emptyList()

                trySend(reports)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Convert photo to Base64 string for Firestore storage
     * Compresses image to max 500 KB to fit in Firestore document (1 MB limit)
     */
    private suspend fun uriToBase64(uri: Uri): Result<String> {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            // Compress bitmap to JPEG with quality adjustment
            val outputStream = ByteArrayOutputStream()
            var quality = 80 // Start with 80% quality

            do {
                outputStream.reset()
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
                quality -= 10
            } while (outputStream.size() > 500_000 && quality > 10) // Max 500 KB

            val byteArray = outputStream.toByteArray()
            val base64String = Base64.encodeToString(byteArray, Base64.DEFAULT)

            bitmap.recycle()
            outputStream.close()

            Result.success(base64String)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Upload photo as Base64 string (no Firebase Storage billing required)
     */
    suspend fun uploadPhoto(uri: Uri, reportId: String): Result<String> {
        return uriToBase64(uri)
    }

    /**
     * Upload multiple photos as Base64 strings
     */
    suspend fun uploadPhotos(uris: List<String>, reportId: String): Result<List<String>> {
        return try {
            val base64Photos = mutableListOf<String>()

            uris.forEach { uriString ->
                val uri = Uri.parse(uriString)
                val result = uploadPhoto(uri, reportId)
                result.getOrNull()?.let { base64Photos.add(it) }
            }

            Result.success(base64Photos)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get alerts for a specific location
     */
    suspend fun getAlertsNearLocation(
        latitude: Double,
        longitude: Double,
        radiusKm: Double = 10.0
    ): Result<List<WaterQualityAlert>> {
        return try {
            // Firestore doesn't support geoqueries natively
            // You'd need to use GeoFirestore or implement bounding box queries
            val alerts = firestore.collection(ALERTS_COLLECTION)
                .whereEqualTo("isActive", true)
                .get()
                .await()
                .documents
                .mapNotNull { /* Convert to WaterQualityAlert */ null }

            Result.success(alerts)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sync local report to cloud
     */
    suspend fun syncReport(report: WaterReport): Result<Unit> {
        return try {
            // Upload photos first
            val photoUrls = if (report.photoUris.isNotEmpty()) {
                uploadPhotos(report.photoUris, report.id.toString()).getOrNull() ?: emptyList()
            } else {
                emptyList()
            }

            // Update report with cloud photo URLs
            val updatedReport = report.copy(photoUris = photoUrls)

            // Upload report
            uploadReport(updatedReport)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete a report from Firestore
     */
    suspend fun deleteReport(reportId: Long): Result<Unit> {
        return try {
            firestore.collection(REPORTS_COLLECTION)
                .document(reportId.toString())
                .delete()
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

