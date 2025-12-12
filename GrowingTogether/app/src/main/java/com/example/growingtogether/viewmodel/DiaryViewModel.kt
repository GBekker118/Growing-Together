package com.example.growingtogether.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.api.DiaryEntriesResponse
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.model.DiaryEntry
import com.example.growingtogether.model.Users
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.io.IOException

class DiaryViewModel : ViewModel() {

    private val _diaryEntries = MutableStateFlow<List<DiaryEntry>>(emptyList())
    val diaryEntries: StateFlow<List<DiaryEntry>> = _diaryEntries

    // Add loading and error states
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _isOperationSuccess = MutableStateFlow(false)
    val isOperationSuccess: StateFlow<Boolean> = _isOperationSuccess

    fun getDiaryEntries(username: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response: DiaryEntriesResponse = RetrofitClient.instance.getDiaryEntries(username)
                _diaryEntries.value = response.entries
                println("Diary entries fetched successfully: ${response.entries.size} entries")
            } catch (e: IOException) {
                // Network error
                _errorMessage.value = "Network error. Please check your connection."
                println("Network error fetching diary entries: ${e.message}")
                e.printStackTrace()
            } catch (e: HttpException) {
                // HTTP error
                _errorMessage.value = "Server error: ${e.code()}"
                println("HTTP error fetching diary entries: ${e.code()} - ${e.message()}")
                e.printStackTrace()
            } catch (e: Exception) {
                _errorMessage.value = "An unexpected error occurred: ${e.message}"
                println("Unexpected error fetching diary entries: ${e.message}")
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Stores message from the add Diary Entry API
    private val _diaryMessage = MutableStateFlow<String?>(null)
    val diaryMessage: StateFlow<String?> = _diaryMessage

    // Function to add a new diary entry
    fun addDiaryEntry(diary: DiaryEntry) {
        viewModelScope.launch {
            try {
                val response: ResponseBody = RetrofitClient.instance.addDiaryEntry(diary)
                // Success: read the response string
                _diaryMessage.value = response.string()

                // Update the local state list so the UI refreshes
                val updatedList = _diaryEntries.value.toMutableList()
                updatedList.add(diary)
                _diaryEntries.value = updatedList

            } catch (e: HttpException) {
                val errorMsg = try {
                    e.response()?.errorBody()?.string() ?: "Unknown HTTP error"
                } catch (ex: Exception) {
                    "Unknown HTTP error"
                }
                _diaryMessage.value = errorMsg
            } catch (e: IOException) {
                _diaryMessage.value = "Network error: ${e.message}"
            } catch (e: Exception) {
                _diaryMessage.value = "Dairy entry failed: ${e.message}"
            }
        }
    }

    fun updateDiaryEntry(diary: DiaryEntry, id: String, username: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _isOperationSuccess.value = false
            try {
                // Immediately update local list
                val updatedList = _diaryEntries.value.map {
                    if (it.id == id) diary.copy(id = id) else it
                }
                _diaryEntries.value = updatedList

                // Call API to persist changes
                val response = RetrofitClient.instance.updateDiaryEntry(id, diary)
                println("Update diary entry response: ${response.message()}")

                _isOperationSuccess.value = true
                println("Diary entry updated successfully!")

            } catch (e: IOException) {
                _errorMessage.value = "Network error. Entry not updated. Please check your connection."
                println("Network error updating diary entry: ${e.message}")
                e.printStackTrace()
            } catch (e: HttpException) {
                _errorMessage.value = "Server error: ${e.code()}. Entry not updated."
                println("HTTP error updating diary entry: ${e.code()} - ${e.message()}")
                e.printStackTrace()
            } catch (e: Exception) {
                _errorMessage.value = "Failed to update entry: ${e.message}"
                println("Unexpected error updating diary entry: ${e.message}")
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteDiaryEntry(entryId: String, username: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _isOperationSuccess.value = false
            try {
                println("Attempting to delete diary entry: $entryId")
                val response = RetrofitClient.instance.deleteDiaryEntry(entryId, username)
                println("Delete diary entry response: ${response.message}")

                getDiaryEntries(username) // Refetch list
                _isOperationSuccess.value = true
                println("Diary entry deleted successfully!")

            } catch (e: IOException) {
                _errorMessage.value = "Network error. Entry not deleted. Please check your connection."
                println("Network error deleting diary entry: ${e.message}")
                e.printStackTrace()
            } catch (e: HttpException) {
                _errorMessage.value = "Server error: ${e.code()}. Entry not deleted."
                println("HTTP error deleting diary entry: ${e.code()} - ${e.message()}")
                e.printStackTrace()
            } catch (e: Exception) {
                _errorMessage.value = "Failed to delete entry: ${e.message}"
                println("Unexpected error deleting diary entry: ${e.message}")
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Function to clear error messages
    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    // Function to clear success state
    fun clearSuccessState() {
        _isOperationSuccess.value = false
    }
}