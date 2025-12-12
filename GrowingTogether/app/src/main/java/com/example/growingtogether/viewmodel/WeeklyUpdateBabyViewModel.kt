package com.example.growingtogether.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.model.BabyWeeklyUpdate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WeeklyUpdateBabyViewModel : ViewModel() {
    private val _update = MutableStateFlow<BabyWeeklyUpdate?>(null)
    val update: StateFlow<BabyWeeklyUpdate?> = _update.asStateFlow()

    fun fetchWeeklyUpdate(username: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getWeeklyUpdateBaby(username)
                _update.value = response.message
            } catch (e: Exception) {
                e.printStackTrace()
                _update.value = null
            }
        }
    }

    fun fetchWeeklyUpdateNext(username: Int) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getWeeklyUpdateBabyNext(username)
                _update.value = response.message
            } catch (e: Exception) {
                e.printStackTrace()
                _update.value = null
            }
        }
    }

    fun fetchWeeklyUpdatePrevious(username: Int) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getWeeklyUpdateBabyPrevious(username)
                _update.value = response.message
            } catch (e: Exception) {
                e.printStackTrace()
                _update.value = null
            }
        }
    }
}