package com.example.growingtogether.viewmodel

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkManager
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.model.Event
import com.example.growingtogether.notifications.NotificationWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class EventViewModel : ViewModel() {

    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events

    // Function to fetch events from API
    fun fetchEvents(username: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getEvents(username)
                if (response.isSuccessful) {
                    val list = response.body()?.toList() ?: emptyList()
                    _events.value = list
                    Log.d("EventViewModel", "Fetched events: $list")
                } else {
                    Log.d("EventViewModel", "Fetch failed: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Function to Add event
    @RequiresApi(Build.VERSION_CODES.O)
    fun addEvent(event: Event, context: Context) {
        // Update UI immediately
        _events.value = _events.value + event

        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.addEvent(event)
                if (response.isSuccessful) {
                    val body = response.body()?.string()
                    Log.d("EventViewModel", "Event added: $body")

                    // Schedule notification immediately
                    NotificationWorker.scheduleNotificationForEvent(context, event)
                } else {
                    Log.d("EventViewModel", "Failed to add event")
                }

            } catch (e: Exception) {
                Log.e("EventViewModel", "Error adding event", e)
            }
        }
    }

    // Function to delete event
    fun deleteEvent(username: String, eventId: String, context: Context, onResult: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.deleteEvent(username, eventId)
                if (response.isSuccessful) {
                    val message = response.body()?.string() ?: "Deleted successfully."
                    onResult(message)
                    // Cancel notification for this event
                    cancelNotification(context, eventId)

                    // Remove from local list after API success
                    _events.value = _events.value.filterNot { it.eventID == eventId }

                } else {
                    onResult("Failed to delete event: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                onResult("Error: ${e.message}")
                fetchEvents(username)
            }
        }
    }

    // Cancel scheduled notification using tag
    private fun cancelNotification(context: Context, eventId: String) {
        WorkManager.getInstance(context).cancelAllWorkByTag(eventId)
    }
}
