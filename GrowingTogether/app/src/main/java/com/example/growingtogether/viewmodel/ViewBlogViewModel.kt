package com.example.growingtogether.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.model.BlogView
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// View Blog (viewmodel/controller)
class ViewBlogViewModel : ViewModel() {

    // Stores message from the view blog API
    private val _viewBlog = MutableStateFlow<BlogView?>(null)
    val viewBlog: StateFlow<BlogView?> = _viewBlog

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    // Function to view blog
    fun viewBlog(blogID : String) {
        viewModelScope.launch {
            _errorMessage.value = null
            try {
                val response = RetrofitClient.instance.viewBlog(blogID)
                _viewBlog.value = response
            } catch (e: IOException) {
                _errorMessage.value = "Network error: ${e.message}"
            } catch (e: HttpException) {
                _errorMessage.value = "HTTP error: ${e.message}"
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
            }
        }
    }
}