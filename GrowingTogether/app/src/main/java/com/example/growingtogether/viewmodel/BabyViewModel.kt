package com.example.growingtogether.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.model.Baby
import com.example.growingtogether.model.BabyWeightEntries
import com.example.growingtogether.model.Blog
import com.example.growingtogether.model.InviteCode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.io.IOException

// Add Baby (viewmodel/controller)
class BabyViewModel : ViewModel() {
    // Stores list of babies
    private val _baby = MutableStateFlow<List<Baby>>(emptyList())
    val babies: StateFlow<List<Baby>> = _baby

    // Loading state to track whether the API call is in progress
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // Function to get baby info
    fun getBaby(username: String) {
        viewModelScope.launch {
            _isLoading.value = true  // start loading
            try {
                // Call the API to get baby info
                val response = RetrofitClient.instance.getBabyInfo(username)
                _baby.value = response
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

    // Stores message from the add baby API
    private val _babyMessage = MutableStateFlow<String?>(null)
    val babyMessage: StateFlow<String?> = _babyMessage

    // Function to add a user's baby
    fun addBaby(baby: Baby) {
        // Update screen
        _baby.update { currentList -> currentList + baby }
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.addBaby(baby)
                _babyMessage.value = response.string()

            } catch (e: IOException) {
                _babyMessage.value = "Network error: ${e.message}"
            } catch (e: HttpException) {
                _babyMessage.value = "HTTP error: ${e.message}"
            } catch (e: Exception) {
                _babyMessage.value = "Adding of a baby failed: ${e.message}"
            }
        }
    }

    // Stores list of baby's weight
    private val _babyWeight = MutableStateFlow<List<BabyWeightEntries>>(emptyList())
    val babyWeightEntries: StateFlow<List<BabyWeightEntries>> = _babyWeight

    // Function to get baby weight entries
    fun getBabyWeightEntries(username: String, babyID: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = RetrofitClient.instance.getBabyWeights(username, babyID)
                _babyWeight.value = response
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Send an invite
    fun sendInvite(babyID: String, receiverEmail: String, senderUsername: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.sendBabyInvite(babyID, receiverEmail, senderUsername)
                if (response.isSuccessful) {
                    onResult("Invite sent successfully")
                } else {
                    onResult("Error: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                onResult("Error sending invite: ${e.message}")
            }
        }
    }

    private val _invite = MutableLiveData<InviteCode?>()
    val invite: LiveData<InviteCode?> = _invite

    // Get Invite Code
    fun fetchInvite(email: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getInvite(email)
                if (response.isSuccessful) {
                    _invite.value = response.body()
                } else {
                    _invite.value = null
                }
            } catch (e: Exception) {
                _invite.value = null
            }
        }
    }

    // Accept an invite
    fun acceptInvite(inviteCode: String, receiverEmail: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.acceptBabyInvite(inviteCode, receiverEmail)
                if (response.isSuccessful) {
                    onResult("Invite accepted successfully")
                } else {
                    onResult("Error: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                onResult("Error accepting invite: ${e.message}")
            }
        }
    }
    fun clearInvite(email: String) {
        viewModelScope.launch {
            _invite.value = null
        }
    }
}