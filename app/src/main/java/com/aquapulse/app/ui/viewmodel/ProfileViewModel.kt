package com.aquapulse.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aquapulse.app.data.model.UserProfile
import com.aquapulse.app.data.model.WaterReport
import com.aquapulse.app.data.repository.UserRepository
import com.aquapulse.app.data.repository.WaterReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val waterReportRepository: WaterReportRepository
) : ViewModel() {

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _userReports = MutableStateFlow<List<WaterReport>>(emptyList())
    val userReports: StateFlow<List<WaterReport>> = _userReports.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadUserProfile(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            userRepository.getUserProfile(userId).collect { profile ->
                _userProfile.value = profile
                _isLoading.value = false
            }
        }
    }

    fun loadUserReports(userId: String) {
        viewModelScope.launch {
            waterReportRepository.getUserReports(userId).collect { reports ->
                _userReports.value = reports
            }
        }
    }

    fun createAnonymousUser() {
        viewModelScope.launch {
            val profile = userRepository.createAnonymousUser()
            _userProfile.value = profile
        }
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            userRepository.updateUserProfile(profile)
        }
    }
}

