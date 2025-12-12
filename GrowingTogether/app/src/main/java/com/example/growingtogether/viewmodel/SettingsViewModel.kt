package com.example.growingtogether.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.auth.FirebaseAuthManager
import com.example.growingtogether.data.ThemePreferences
import com.example.growingtogether.ui.theme.AppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Settings (viewmodel/controller)
class SettingsViewModel(
    private val authManager: FirebaseAuthManager,
    private val loginViewModel: LoginViewModel
) : ViewModel() {

    private val _currentTheme = MutableStateFlow(AppTheme.LIGHT)
    val currentTheme: StateFlow<AppTheme> get() = _currentTheme

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _logoutMessage = MutableStateFlow<String?>(null)
    val logoutMessage: StateFlow<String?> = _logoutMessage.asStateFlow()

    private val _logoutSuccess = MutableStateFlow(false)
    val logoutSuccess: StateFlow<Boolean> = _logoutSuccess.asStateFlow()

    fun logout() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _logoutMessage.value = null

                // First, clear any cached login state from LoginViewModel
                // This prevents auto-navigation after logout
                loginViewModel.clearAllLoginData()

                val result = authManager.signOut()

                if (result.isSuccess) {
                    // Add a small delay to ensure Firebase auth state is fully cleared
                    kotlinx.coroutines.delay(500)
                    _logoutMessage.value = "Successfully logged out"
                    _logoutSuccess.value = true
                } else {
                    _logoutMessage.value = "Logout failed: ${result.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _logoutMessage.value = "Logout failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearMessage() {
        _logoutMessage.value = null
    }

    fun resetLogoutSuccess() {
        _logoutSuccess.value = false
    }
}