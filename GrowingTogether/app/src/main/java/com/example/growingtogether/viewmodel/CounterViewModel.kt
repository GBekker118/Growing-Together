package com.example.growingtogether.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.model.AddComment
import com.example.growingtogether.model.BabyWeeklyUpdate
import com.example.growingtogether.model.Blog
import com.example.growingtogether.model.Comment
import com.example.growingtogether.model.Contraction
import com.example.growingtogether.model.ContractionSession
import com.example.growingtogether.model.ContractionSessionStats
import com.example.growingtogether.model.KickCounter
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException

// Counter (viewmodel/controller)
class CounterViewModel : ViewModel() {

    // ---------------------- Kick Counter ----------------------
    private var syncJob: Job? = null

    // Current kick entry
    private val _kick = MutableStateFlow<KickCounter?>(null)
    val kick: StateFlow<KickCounter?> = _kick

    // Message for errors
    private val _kickMessage = MutableStateFlow<String?>(null)
    val kickMessage: StateFlow<String?> = _kickMessage

    // Function to increment kick counter
    fun incrementKick(username: String) {
        val current = _kick.value?.totalKicks ?: 0
        val todayDate = SimpleDateFormat("d MMMM yyyy", Locale.getDefault()).format(Date())

        // Instant UI update
        _kick.value = _kick.value?.copy(
            totalKicks = current + 1,
            dateRecorded = todayDate
        ) ?: KickCounter(username, current + 1, todayDate)

        // Cancel previous pending sync
        syncJob?.cancel()

        // Debounce API sync
        syncJob = viewModelScope.launch {
            kotlinx.coroutines.delay(400)
            try {
                RetrofitClient.instance.incrementKick(username)
            } catch (e: CancellationException) {
                return@launch
            } catch (e: Exception) {
                _kickMessage.value = "Failed to sync: ${e.message}"
            }

        }
    }

    // Function to get Kick Counter
    fun getKickCounter(username: String, date: Date? = null) {
        viewModelScope.launch {
            try {
                // Format date to match API ("d MMMM yyyy")
                val dateStr = date?.let {
                    SimpleDateFormat("d MMMM yyyy", Locale.getDefault()).format(it)
                }

                val response = RetrofitClient.instance.getKickCounter(username, dateStr)
                _kick.value = response
                _kickMessage.value = null
            } catch (e: IOException) {
                _kickMessage.value = "Network error: ${e.message}"
            } catch (e: HttpException) {
                if(_kick.value == null) {
                }
                else {
                    _kickMessage.value = "HTTP error: ${e.message}"
                }
            } catch (e: Exception) {
                _kickMessage.value = "Error fetching kick counter: ${e.message}"
            }
        }
    }

    // ---------------------- Contraction Tracker ----------------------
    private val _session = MutableStateFlow<ContractionSession?>(null)
    val session: StateFlow<ContractionSession?> = _session

    private val _totalContractions = MutableStateFlow(0)
    val totalContractions: StateFlow<Int> = _totalContractions

    private val _currentContraction = MutableStateFlow<Contraction?>(null)
    val currentContraction: StateFlow<Contraction?> = _currentContraction

    private val _sessionStats = MutableStateFlow<ContractionSessionStats?>(null)
    val sessionStats: StateFlow<ContractionSessionStats?> = _sessionStats

    private val _contractionMessage = MutableStateFlow<String?>(null)
    val contractionMessage: StateFlow<String?> = _contractionMessage

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // Start a new contraction session
    fun startSession(username: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = RetrofitClient.instance.startContractionSession(username)
                Log.d("ContractionVM", "Session started: ${response.sessionId}")
                _session.value = response
                _totalContractions.value = response.contractions?.size ?: 0   // <-- safe null handling
                _currentContraction.value = null
                _contractionMessage.value = "Session started successfully."
            } catch (e: Exception) {
                Log.e("ContractionVM", "Error starting session", e)
                _contractionMessage.value = "Error starting session: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Start a single contraction
    fun startContraction(sessionId: String, username: String) {
        viewModelScope.launch {
            val now = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            _currentContraction.value = Contraction(startTime = now)

            try {
                val response = RetrofitClient.instance.startSingleContraction(sessionId, username)

                // Use API startTime if available, else fallback to current time
                val startTime = response.startTime ?: now
                _currentContraction.value = response.copy(startTime = startTime)

                _totalContractions.value += 1
                _contractionMessage.value = "Contraction started at $startTime"

            } catch (e: Exception) {
                _contractionMessage.value = "Error starting contraction: ${e.message}"
                _currentContraction.value = null
            }
        }
    }

    // End a single contraction
    fun endContraction(sessionId: String, username: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = RetrofitClient.instance.endSingleContraction(sessionId, username)
                _currentContraction.value = null
                _contractionMessage.value = "Contraction ended. Duration: ${response.durationSeconds ?: 0} seconds"
            } catch (e: Exception) {
                _contractionMessage.value = "Error ending contraction: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // End the contraction session
    fun endSession(sessionId: String, username: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = RetrofitClient.instance.endContractionSession(sessionId, username)
                Log.d("ContractionVM", "Session ended with ${response.totalContractions} contractions")
                _sessionStats.value = response
                _contractionMessage.value = "Session ended. Total contractions: ${response.totalContractions}"

                // Clear current session data to reset UI
                _session.value = null
                _currentContraction.value = null
                _totalContractions.value = 0
            } catch (e: Exception) {
                Log.e("ContractionVM", "Error ending session", e)
                _contractionMessage.value = "Error ending session: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Get the active session when screen loads
    fun getActiveSession(username: String) {
        viewModelScope.launch {
            try {
                val active = RetrofitClient.instance.getActiveSession(username)
                Log.d("ContractionVM", "Fetched active session: ${active.sessionId}")
                _session.value = active
                _totalContractions.value = active.contractions.size
            } catch (e: Exception) {
                Log.d("ContractionVM", "No active session for user: $username, ${e.message}")
                _session.value = null
                _totalContractions.value = 0
            }
        }
    }

}