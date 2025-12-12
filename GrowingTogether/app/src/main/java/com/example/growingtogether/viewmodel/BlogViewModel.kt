package com.example.growingtogether.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.model.AddComment
import com.example.growingtogether.model.Blog
import com.example.growingtogether.model.Comment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.io.IOException

// Blog (viewmodel/controller)
class BlogViewModel : ViewModel() {

    // Stores message from the get all blogs API
    private val _blogs = MutableStateFlow<List<Blog>>(emptyList())
    val blogs: StateFlow<List<Blog>> = _blogs

    // Function to get all blogs
    fun getAllBlog() {
        viewModelScope.launch {
            try {
                // Call the API to get all blogs
                val response = RetrofitClient.instance.getBlogs()
                // Read the API response as a string
                _blogs.value = response
            }  catch (e: IOException) {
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

    // Stores message from liking a blog API
    private val _likeMessage = MutableStateFlow<String?>(null)
    val likeMessage: StateFlow<String?> = _likeMessage

    // Function to like a blog
    fun likeBlog(blog: String) {
        viewModelScope.launch {
            try {
                // Call the API to like a blog
                RetrofitClient.instance.likeBlog(blog)
                // Update the local list after success
                _blogs.value = _blogs.value.map { b ->
                    if (b.blogID == blog) b.copy(likes = (b.likes ?: 0) + 1)
                    else b
                }

            } catch (e: IOException) {
                _likeMessage.value = "Network error: ${e.message}"
            } catch (e: HttpException) {
                _likeMessage.value = "HTTP error: ${e.message}"
            } catch (e: Exception) {
                _likeMessage.value = "Liking a Blog failed: ${e.message}"
            }
        }
    }

    // Function to search blogs
    fun blogSearch(search: String) {
        viewModelScope.launch {
            try {
                // Call the API to search blogs
                val response = RetrofitClient.instance.blogSearch(search)
                // Read the API response as a string
                _blogs.value = response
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

    // Stores message from the add comment API
    private val _commentMessage = MutableStateFlow<String?>(null)
    val commentMessage: StateFlow<String?> = _commentMessage

    // Function to add a new comment
    fun addComment(addComment: AddComment) {
        viewModelScope.launch {
            // reset before calling API method
            _commentMessage.value = null
            try {
                val response: ResponseBody = RetrofitClient.instance.addComment(addComment)
                _commentMessage.value = response.string()
            } catch (e: IOException) {
                _commentMessage.value = "Network error: ${e.message}"
            } catch (e: HttpException) {
                _commentMessage.value = "HTTP error: ${e.message}"
            } catch (e: Exception) {
                _commentMessage.value = "Add comment failed: ${e.message}"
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

    // Reload Comment Section
    fun clearBlogComments() {
        _blogComments.value = emptyList()
    }

}