package com.example.growingtogether.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.data.ThemePreferences
import com.example.growingtogether.model.Baby
import com.example.growingtogether.model.Users
import com.example.growingtogether.ui.theme.AppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Settings (viewmodel/controller)
class ThemeViewModel(private val prefs: ThemePreferences) : ViewModel() {

    private val _currentTheme = MutableStateFlow(AppTheme.LIGHT)
    val currentTheme: StateFlow<AppTheme> get() = _currentTheme

    init {
        viewModelScope.launch {
            prefs.themeFlow.collect { themeString ->
                _currentTheme.value = stringToEnum(themeString)
            }
        }
    }

    private fun stringToEnum(theme: String): AppTheme {
        return when (theme.uppercase()) {
            "DARK" -> AppTheme.DARK
            "MINT" -> AppTheme.MINT
            "PINK" -> AppTheme.PINK
            "LAVENDER" -> AppTheme.LAVENDER
            "SUNRISE" -> AppTheme.SUNRISE
            "CORAL" -> AppTheme.CORAL
            else -> AppTheme.LIGHT
        }
    }

    fun setTheme(theme: AppTheme) {
        _currentTheme.value = theme
        viewModelScope.launch {
            prefs.saveTheme(theme.name)
        }
    }
}