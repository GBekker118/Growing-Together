package com.example.growingtogether.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.model.Users
import com.example.growingtogether.api.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.io.IOException

// Registration (viewmodel/controller)
class RegistrationViewModel : ViewModel() {

    // Stores message from the registration API
    private val _registrationMessage = MutableStateFlow<String?>(null)
    val registrationMessage: StateFlow<String?> = _registrationMessage

    // Function to register a new user
    fun register(user: Users) {
        viewModelScope.launch {
            try {
                val response: ResponseBody = RetrofitClient.instance.registerUser(user)
                // Success: read the response string
                _registrationMessage.value = response.string()
            } catch (e: HttpException) {
                val errorMsg = try {
                    e.response()?.errorBody()?.string() ?: "Unknown HTTP error"
                } catch (ex: Exception) {
                    "Unknown HTTP error"
                }
                _registrationMessage.value = errorMsg
            } catch (e: IOException) {
                _registrationMessage.value = "Network error: ${e.message}"
            } catch (e: Exception) {
                _registrationMessage.value = "Registration failed: ${e.message}"
            }
        }
    }
}