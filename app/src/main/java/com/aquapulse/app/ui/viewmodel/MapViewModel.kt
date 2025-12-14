package com.aquapulse.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aquapulse.app.data.model.WaterQualityAlert
import com.aquapulse.app.data.model.WaterReport
import com.aquapulse.app.data.repository.AlertRepository
import com.aquapulse.app.data.repository.WaterReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val waterReportRepository: WaterReportRepository,
    private val alertRepository: AlertRepository
) : ViewModel() {

    private val _reports = MutableStateFlow<List<WaterReport>>(emptyList())
    val reports: StateFlow<List<WaterReport>> = _reports.asStateFlow()

    private val _alerts = MutableStateFlow<List<WaterQualityAlert>>(emptyList())
    val alerts: StateFlow<List<WaterQualityAlert>> = _alerts.asStateFlow()

    private val _selectedReport = MutableStateFlow<WaterReport?>(null)
    val selectedReport: StateFlow<WaterReport?> = _selectedReport.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadReports()
        loadAlerts()
    }

    private fun loadReports() {
        viewModelScope.launch {
            _isLoading.value = true
            waterReportRepository.getAllReports().collect { reportList ->
                _reports.value = reportList
                _isLoading.value = false
            }
        }
    }

    private fun loadAlerts() {
        viewModelScope.launch {
            alertRepository.getActiveAlerts().collect { alertList ->
                _alerts.value = alertList
            }
        }
    }

    fun loadReportsInBounds(minLat: Double, maxLat: Double, minLng: Double, maxLng: Double) {
        viewModelScope.launch {
            waterReportRepository.getReportsInBounds(minLat, maxLat, minLng, maxLng)
                .collect { reportList ->
                    _reports.value = reportList
                }
        }
    }

    fun selectReport(report: WaterReport?) {
        _selectedReport.value = report
    }

    fun upvoteReport(reportId: Long) {
        viewModelScope.launch {
            waterReportRepository.upvoteReport(reportId)
        }
    }

    fun markReportAsFixed(reportId: Long) {
        viewModelScope.launch {
            waterReportRepository.deleteReport(reportId)
        }
    }
}

