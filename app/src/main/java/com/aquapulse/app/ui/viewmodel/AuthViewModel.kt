package com.aquapulse.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aquapulse.app.data.model.UserProfile
import com.aquapulse.app.data.remote.AuthService
import com.aquapulse.app.data.repository.UserRepository
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authService: AuthService,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState
    
    private val _currentUser = MutableStateFlow<FirebaseUser?>(authService.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser
    
    val isUserLoggedIn: Boolean
        get() = authService.isUserLoggedIn
    
    init {
        checkAuthState()
    }
    
    private fun checkAuthState() {
        _currentUser.value = authService.currentUser
        _authState.value = if (authService.isUserLoggedIn) {
            AuthState.Authenticated
        } else {
            AuthState.Unauthenticated
        }
    }
    
    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = authService.signInWithEmail(email, password)
            result.fold(
                onSuccess = { user ->
                    // Check if user profile exists, create only if it doesn't
                    val existingProfile = userRepository.getUserProfile(user.uid).first()
                    if (existingProfile == null) {
                        val userProfile = UserProfile(
                            userId = user.uid,
                            displayName = user.displayName ?: email.substringBefore("@"),
                            email = user.email ?: email,
                            isAnonymous = false,
                            points = 0,
                            reportsSubmitted = 0,
                            reportsVerified = 0
                        )
                        userRepository.updateUserProfile(userProfile)
                    }

                    _currentUser.value = user
                    _authState.value = AuthState.Authenticated
                },
                onFailure = { error ->
                    _authState.value = AuthState.Error(error.message ?: "Sign in failed")
                }
            )
        }
    }
    
    fun signUpWithEmail(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = authService.signUpWithEmail(email, password)
            result.fold(
                onSuccess = { user ->
                    // Update Firebase Auth display name
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(displayName)
                        .build()

                    try {
                        user.updateProfile(profileUpdates).await()

                        // Create user profile in local database
                        val userProfile = UserProfile(
                            userId = user.uid,
                            displayName = displayName,
                            email = email,
                            isAnonymous = false,
                            points = 0,
                            reportsSubmitted = 0,
                            reportsVerified = 0
                        )
                        userRepository.updateUserProfile(userProfile)

                        _currentUser.value = authService.currentUser // Refresh to get updated display name
                        _authState.value = AuthState.Authenticated
                    } catch (e: Exception) {
                        _authState.value = AuthState.Error("Failed to update profile: ${e.message}")
                    }
                },
                onFailure = { error ->
                    _authState.value = AuthState.Error(error.message ?: "Sign up failed")
                }
            )
        }
    }
    
    fun signInWithGoogle(account: GoogleSignInAccount) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = authService.signInWithGoogle(account)
            result.fold(
                onSuccess = { user ->
                    // Check if user profile exists, create only if it doesn't
                    val existingProfile = userRepository.getUserProfile(user.uid).first()
                    if (existingProfile == null) {
                        val userProfile = UserProfile(
                            userId = user.uid,
                            displayName = user.displayName ?: account.displayName ?: "User",
                            email = user.email ?: account.email ?: "",
                            isAnonymous = false,
                            points = 0,
                            reportsSubmitted = 0,
                            reportsVerified = 0
                        )
                        userRepository.updateUserProfile(userProfile)
                    }

                    _currentUser.value = user
                    _authState.value = AuthState.Authenticated
                },
                onFailure = { error ->
                    _authState.value = AuthState.Error(error.message ?: "Google sign in failed")
                }
            )
        }
    }
    
    fun signOut() {
        authService.signOut()
        _currentUser.value = null
        _authState.value = AuthState.Unauthenticated
    }
    
    fun sendPasswordResetEmail(email: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = authService.sendPasswordResetEmail(email)
            result.fold(
                onSuccess = {
                    _authState.value = AuthState.PasswordResetSent
                },
                onFailure = { error ->
                    _authState.value = AuthState.Error(error.message ?: "Failed to send reset email")
                }
            )
        }
    }
    
    fun resetAuthState() {
        _authState.value = AuthState.Idle
    }
    
    fun getGoogleSignInClient() = authService.getGoogleSignInClient()
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Authenticated : AuthState()
    object Unauthenticated : AuthState()
    object PasswordResetSent : AuthState()
    data class Error(val message: String) : AuthState()
}

