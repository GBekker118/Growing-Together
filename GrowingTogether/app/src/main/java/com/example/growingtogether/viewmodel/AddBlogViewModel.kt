package com.example.growingtogether.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.model.Blog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.io.File
import java.io.IOException

// Add Blog (viewmodel/controller)
class AddBlogViewModel : ViewModel() {

    // Stores message from the add blog API
    private val _blogMessage = MutableStateFlow<String?>(null)
    val blogMessage: StateFlow<String?> = _blogMessage

    // Function to add a new blog
    fun addBlog(blog: Blog, imageFile: File) {
        viewModelScope.launch {
            try {
                // Convert text fields to RequestBody
                val id = blog.blogID.toRequestBody("text/plain".toMediaTypeOrNull())
                val title = blog.blogTitle.toRequestBody("text/plain".toMediaTypeOrNull())
                val content = blog.blogContent.toRequestBody("text/plain".toMediaTypeOrNull())
                val like = blog.likes.toString().toRequestBody("text/plain".toMediaTypeOrNull())
                val comment = blog.comments.toString().toRequestBody("text/plain".toMediaTypeOrNull())
                val date = blog.datePublished.toRequestBody("text/plain".toMediaTypeOrNull())
                val userUsername = blog.username.toRequestBody("text/plain".toMediaTypeOrNull())

                // Convert image file to MultipartBody.Part
                val requestFile = imageFile.asRequestBody("image/*".toMediaTypeOrNull())
                val imagePart = MultipartBody.Part.createFormData("imageFile", imageFile.name, requestFile)

                // Call the API
                val response = RetrofitClient.instance.addBlog(
                    blogID = id,
                    blogTitle = title,
                    blogContent = content,
                    likes = like,
                    comments = comment,
                    datePublished = date,
                    username = userUsername,
                    imageFile = imagePart
                )

                if (response.isSuccessful) {
                    _blogMessage.value = response.body()?.string()
                } else {
                    _blogMessage.value = "Error: ${response.code()} ${response.message()}"
                }
            } catch (e: IOException) {
                _blogMessage.value = "Network error: ${e.message}"
            } catch (e: HttpException) {
                _blogMessage.value = "HTTP error: ${e.message}"
            } catch (e: Exception) {
                _blogMessage.value = "Blog creation failed: ${e.message}"
            }
        }
    }
}