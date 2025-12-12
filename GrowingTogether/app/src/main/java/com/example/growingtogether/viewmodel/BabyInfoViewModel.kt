package com.example.growingtogether.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.model.Baby
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Update Baby Info (viewmodel/controller)
class BabyInfoViewModel: ViewModel() {
    private val _updateBabyResult = MutableLiveData<Result<Baby>>()
    val updateBabyResult: LiveData<Result<Baby>> = _updateBabyResult

    private val _errorBabyMessage = MutableLiveData<String>()
    val errorBabyMessage: LiveData<String> = _errorBabyMessage

    fun updateBabyInfo(username: String, updatedBaby: Baby) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.updateBabyInfo(username, updatedBaby)

                if (response.isSuccessful) {
                    // Success: just post the message
                    _updateBabyResult.postValue(Result.success(updatedBaby))
                } else {
                    // Error: get the raw error body
                    val errorText = response.errorBody()?.string() ?: response.message()
                    _errorBabyMessage.postValue("Update failed: $errorText")
                }
            } catch (e: Exception) {
                _errorBabyMessage.postValue("Exception: ${e.message}")
            }
        }
    }



    // Stores the generated random name
    private val _randomName = MutableStateFlow<String?>(null)
    val randomName: StateFlow<String?> = _randomName

    // Loading state for name generation
    private val _isNameLoading = MutableStateFlow(false)
    val isNameLoading: StateFlow<Boolean> = _isNameLoading

    fun generateRandomName(gender: String) {
        viewModelScope.launch {
            _isNameLoading.value = true
            try {
                val response = RetrofitClient.instance.getRandomName(gender)
                _randomName.value = response.name
            } catch (e: IOException) {
                _randomName.value = "Network error"
            } catch (e: HttpException) {
                _randomName.value = "HTTP error"
            } catch (e: Exception) {
                _randomName.value = "Failed to generate name"
            } finally {
                _isNameLoading.value = false
            }
        }
    }
}