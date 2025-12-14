package com.aquapulse.app.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aquapulse.app.data.model.IssueSeverity
import com.aquapulse.app.data.model.WaterIssueType
import com.aquapulse.app.data.model.WaterReport
import com.aquapulse.app.data.model.WaterSourceType
import com.aquapulse.app.data.remote.FirebaseService
import com.aquapulse.app.data.repository.UserRepository
import com.aquapulse.app.data.repository.WaterReportRepository
import com.aquapulse.app.ml.WaterQualityAnalyzer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val waterReportRepository: WaterReportRepository,
    private val userRepository: UserRepository,
    private val waterQualityAnalyzer: WaterQualityAnalyzer,
    private val firebaseService: FirebaseService
) : ViewModel() {

    private val _reportState = MutableStateFlow(ReportState())
    val reportState: StateFlow<ReportState> = _reportState.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _submitSuccess = MutableStateFlow(false)
    val submitSuccess: StateFlow<Boolean> = _submitSuccess.asStateFlow()

    fun updateLocation(latitude: Double, longitude: Double, address: String) {
        _reportState.value = _reportState.value.copy(
            latitude = latitude,
            longitude = longitude,
            address = address
        )
    }

    fun updateSourceType(sourceType: WaterSourceType) {
        _reportState.value = _reportState.value.copy(sourceType = sourceType)
    }

    fun toggleIssueType(issueType: WaterIssueType) {
        val currentIssues = _reportState.value.issueTypes.toMutableList()
        if (currentIssues.contains(issueType)) {
            currentIssues.remove(issueType)
        } else {
            currentIssues.add(issueType)
        }
        _reportState.value = _reportState.value.copy(issueTypes = currentIssues)
    }

    fun updateSeverity(severity: IssueSeverity) {
        _reportState.value = _reportState.value.copy(severity = severity)
    }

    fun updateDescription(description: String) {
        _reportState.value = _reportState.value.copy(description = description)
    }

    fun addPhoto(uri: Uri) {
        val currentPhotos = _reportState.value.photoUris.toMutableList()
        currentPhotos.add(uri.toString())
        _reportState.value = _reportState.value.copy(photoUris = currentPhotos)

        // Analyze photo with AI
        analyzePhoto(uri)
    }

    /**
     * Analyze photo using AI to detect water quality issues
     */
    private fun analyzePhoto(uri: Uri) {
        viewModelScope.launch {
            try {
                val result = waterQualityAnalyzer.analyzeWaterQuality(uri)
                result.onSuccess { analysis ->
                    // Auto-suggest issues based on AI analysis
                    val suggestedIssues = analysis.detectedIssues
                    val currentIssues = _reportState.value.issueTypes.toMutableList()

                    suggestedIssues.forEach { issue ->
                        if (!currentIssues.contains(issue)) {
                            currentIssues.add(issue)
                        }
                    }

                    // Update state with AI suggestions
                    _reportState.value = _reportState.value.copy(
                        issueTypes = currentIssues,
                        severity = analysis.suggestedSeverity,
                        aiAnalysis = analysis
                    )
                }
            } catch (e: Exception) {
                // Silently fail - AI is optional
                e.printStackTrace()
            }
        }
    }

    fun removePhoto(uri: String) {
        val currentPhotos = _reportState.value.photoUris.toMutableList()
        currentPhotos.remove(uri)
        _reportState.value = _reportState.value.copy(photoUris = currentPhotos)
    }

    fun submitReport(userId: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            try {
                val state = _reportState.value
                val report = WaterReport(
                    latitude = state.latitude,
                    longitude = state.longitude,
                    address = state.address,
                    sourceType = state.sourceType,
                    issueType = state.issueTypes,
                    severity = state.severity,
                    description = state.description,
                    photoUris = state.photoUris,
                    userId = userId
                )

                // Save to local database FIRST to get auto-generated ID
                val reportId = waterReportRepository.insertReport(report)

                // Create report with the real ID from database
                val reportWithId = report.copy(id = reportId)

                // Sync to Firebase in background with the real ID
                firebaseService.syncReport(reportWithId)

                // Calculate points based on severity
                val points = when (state.severity) {
                    IssueSeverity.LOW -> 5
                    IssueSeverity.MEDIUM -> 10
                    IssueSeverity.HIGH -> 20
                    IssueSeverity.CRITICAL -> 30
                }

                // Update user stats
                userRepository.incrementReportsSubmitted(userId)
                userRepository.addPoints(userId, points)

                val reportCount = waterReportRepository.getUserReportCount(userId)
                userRepository.checkAndAwardBadges(userId, reportCount)

                // Set success flag (don't reset form yet - let UI handle it after navigation)
                _submitSuccess.value = true
            } catch (e: Exception) {
                // Handle error
                e.printStackTrace()
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun resetForm() {
        _reportState.value = ReportState()
        _submitSuccess.value = false
    }
}

data class ReportState(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val sourceType: WaterSourceType = WaterSourceType.TAP_WATER,
    val issueTypes: List<WaterIssueType> = emptyList(),
    val severity: IssueSeverity = IssueSeverity.MEDIUM,
    val description: String = "",
    val photoUris: List<String> = emptyList(),
    val aiAnalysis: WaterQualityAnalyzer.AnalysisResult? = null
)

