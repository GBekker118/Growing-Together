package com.example.growingtogether.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.model.Blog
import com.example.growingtogether.model.Comment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// User Blogs (viewmodel/controller)
class UserBlogsViewModel : ViewModel() {

    // Stores message from the get all user blogs API
    private val _userBlogs = MutableStateFlow<List<Blog>>(emptyList())
    val blogs: StateFlow<List<Blog>> = _userBlogs

    // Function to get all user blogs
    fun getUserBlogs(username : String) {
        viewModelScope.launch {
            try {
                // Call the API to get all user blogs
                val response = RetrofitClient.instance.getUserBlogs(username)
                // Read the API response as a string
                _userBlogs.value = response
            } catch (e: IOException) {
                // Network error
                e.printStackTrace()
            } catch (e: HttpException) {
                // HTTP error
                e.printStackTrace()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Stores message from the get all blog comments API
    private val _blogComments = MutableStateFlow<List<Comment>>(emptyList())
    val blogComments: StateFlow<List<Comment>> = _blogComments

    // Function to get all blog comments
    fun getBlogComments(blogID: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getBlogComments(blogID)
                _blogComments.value = response
            } catch (e: IOException) {
                e.printStackTrace()
                // optionally handle error
            } catch (e: HttpException) {
                e.printStackTrace()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}