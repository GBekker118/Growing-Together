package com.example.growingtogether.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.model.WeeklyUpdatePartner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WeeklyUpdatePartnerViewModel : ViewModel() {
    private val _update = MutableStateFlow<WeeklyUpdatePartner?>(null)
    val update: StateFlow<WeeklyUpdatePartner?> = _update.asStateFlow()

    fun fetchWeeklyUpdatePartner(username: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getWeeklyUpdatePartner(username)
                _update.value = response.message
            } catch (e: Exception) {
                e.printStackTrace()
                _update.value = null
            }
        }
    }

    fun fetchWeeklyUpdatePartnerNext(username: Int) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getWeeklyUpdatePartnerNext(username)
                _update.value = response.message
            } catch (e: Exception) {
                e.printStackTrace()
                _update.value = null
            }
        }
    }

    fun fetchWeeklyUpdatePartnerPrevious(username: Int) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getWeeklyUpdatePartnerPrevious(username)
                _update.value = response.message
            } catch (e: Exception) {
                e.printStackTrace()
                _update.value = null
            }
        }
    }
}