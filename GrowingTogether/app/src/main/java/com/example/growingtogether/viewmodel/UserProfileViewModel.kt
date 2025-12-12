package com.example.growingtogether.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.model.Baby
import com.example.growingtogether.model.BabyWeightEntries
import com.example.growingtogether.model.MomWeightEntries
import com.example.growingtogether.model.Users
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

// User Profile (viewmodel/controller)
class UserProfileViewModel: ViewModel() {

    private val _updateResult = MutableLiveData<Result<Users>>()
    val updateResult: LiveData<Result<Users>> = _updateResult

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun updateUserProfile(username: String, updatedUser: Users) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.updateUserProfile(username, updatedUser)
                if (response.isSuccessful) {
                    // Update the local user state
                    _user.value = updatedUser
                    _updateResult.postValue(Result.success(updatedUser))
                } else {
                    _errorMessage.postValue("Update failed: ${response.code()} ${response.message()}")
                }
            } catch (e: Exception) {
                _errorMessage.postValue("Exception: ${e.message}")
            }
        }
    }

    private val _updatePasswordResult = MutableLiveData<Result<Users>>()
    val updatePasswordResult: LiveData<Result<Users>> = _updatePasswordResult

    private val _errorPasswordMessage = MutableLiveData<String>()
    val errorPasswordMessage: LiveData<String> = _errorPasswordMessage

    fun updateUserPassword(username: String, newPassword: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.updateUserPassword(username, newPassword)

            } catch (e: Exception) {
                _errorPasswordMessage.postValue("Exception: ${e.message}")
            }
        }
    }

    // --- New: Single user state ---
    private val _user = MutableStateFlow<Users?>(null)
    val user: StateFlow<Users?> = _user

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // Function to get user profile
    fun getUser(username: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = RetrofitClient.instance.getUserProfile(username)
                _user.value = result
            } catch (e: IOException) {
                e.printStackTrace()
                _errorMessage.postValue("Network error: ${e.message}")
            } catch (e: HttpException) {
                e.printStackTrace()
                _errorMessage.postValue("HTTP error: ${e.message}")
            } catch (e: Exception) {
                e.printStackTrace()
                _errorMessage.postValue("Unexpected error: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Find User Profile
    private val _foundUser = MutableStateFlow<Users?>(null)
    val foundUser: StateFlow<Users?> = _foundUser

    private val _userErrorMessage = MutableStateFlow<String?>(null)
    val userErrorMessage: StateFlow<String?> = _userErrorMessage

    // Function to check if user exists
    fun checkUserExists(identifier: String) {
        viewModelScope.launch {
            try {
                val users = RetrofitClient.instance.getUsers()

                val match = users.find { user ->
                    user.username.equals(identifier, ignoreCase = true) ||
                            user.email.equals(identifier, ignoreCase = true)
                }

                if (match != null) {
                    _foundUser.value = match
                    _userErrorMessage.value = null
                } else {
                    _foundUser.value = null
                    _userErrorMessage.value = "User not found."
                }
            } catch (e: Exception) {
                _userErrorMessage.value = "Error fetching users: ${e.message}"
            }
        }
    }

    // Stores list of mom weight entries
    private val _momWeight = MutableStateFlow<List<MomWeightEntries>>(emptyList())
    val momWeightEntries: StateFlow<List<MomWeightEntries>> = _momWeight

    // Function to get mom weight entries
    fun getMomWeightEntries(username: String) {
        viewModelScope.launch {
            _isLoading.value = true  // start loading
            try {
                // Call the API to get mom weight entries
                val response = RetrofitClient.instance.getMomWeights(username)
                _momWeight.value = response
            } catch (e: IOException) {
                e.printStackTrace()
            } catch (e: HttpException) {
                e.printStackTrace()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false  // finished loading
            }
        }
    }
}