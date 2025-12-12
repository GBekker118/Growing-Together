package com.example.growingtogether.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.model.DailyUpdate
import com.example.growingtogether.model.DailyUpdateResponse
import com.example.growingtogether.model.WeeklyUpdateMom
import com.example.growingtogether.model.WeeksPregnant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WeeklyUpdateMomViewModel: ViewModel() {
    private val _update = MutableStateFlow<WeeklyUpdateMom?>(null)
    val update: StateFlow<WeeklyUpdateMom?> = _update.asStateFlow()

    fun fetchWeeklyUpdate(username: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getWeeklyUpdateMom(username)
                _update.value = response.message
            } catch (e: Exception) {
                e.printStackTrace()
                _update.value = null
            }
        }
    }

    fun fetchWeeklyUpdateNext(week: Int) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getWeeklyUpdateMomNext(week)
                _update.value = response.message
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchWeeklyUpdatePrevious(week: Int) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getWeeklyUpdateMomPrevious(week)
                _update.value = response.message
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private val _updateDaily = MutableStateFlow<DailyUpdate?>(null)
    val updateDaily: StateFlow<DailyUpdate?> = _updateDaily.asStateFlow()

    fun fetchDailyUpdates(username: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getDailyUpdates(username)
                _updateDaily.value = response.message
            } catch (e: Exception) {
                e.printStackTrace()
                _updateDaily.value = null
            }
        }
    }

    private val _weeksPregnant = MutableStateFlow<Int?>(null)
    val weeksPregnant: StateFlow<Int?> = _weeksPregnant.asStateFlow()
    fun getWeeksPregnant(username: String){
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getWeeksPregnant(username)
                _weeksPregnant.value = response.week
            } catch (e: Exception) {
                e.printStackTrace()
                _weeksPregnant.value = null
            }
        }
    }

}
